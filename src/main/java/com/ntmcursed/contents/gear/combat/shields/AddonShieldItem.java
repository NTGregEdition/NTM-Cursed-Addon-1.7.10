package com.ntmcursed.contents.gear.combat.shields;

import com.hbm.entity.projectile.EntityBullet;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBaseMK4CL;
import com.hbm.entity.projectile.EntityBulletBaseNT;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.entity.projectile.IBulletBase;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.gear.combat.guns.am_rifle.AMRifleBeam;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket.SyncVelocityPacket;
import com.ntmcursed.init.Wave4CombatRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 1.7.10 shield item supporting blocking, bullet reflection, counter-hazards, and sneak-charge dashes.
 */
public class AddonShieldItem extends Item {
	public static final int CHARGE_COOLDOWN_TICKS = 60;
	public static final int CHARGE_ACTIVE_TICKS = 15;

	public static final Map<UUID, Integer> chargePrepare = new HashMap<UUID, Integer>();
	public static final Map<UUID, Integer> chargeCooldown = new HashMap<UUID, Integer>();
	public static final Map<UUID, Long> chargeCooldownUntil = new HashMap<UUID, Long>();

	private final String materialOreDict;
	private final String itemKey;

	public AddonShieldItem(String matOd, ToolMaterial material, String s, String texPath) {
		this(matOd, material.getMaxUses(), s, texPath);
	}

	public AddonShieldItem(String matOd, int dmg, String s, String texPath) {
		this.materialOreDict = matOd;
		this.itemKey = s;
		this.setUnlocalizedName(s);
		this.setTextureName(CursedAddon.MODID + ":" + texPath);
		this.setMaxStackSize(1);
		this.setMaxDamage(dmg);
		this.setCreativeTab(CreativeTabs.tabCombat);
	}

	@Override
	public EnumAction getItemUseAction(ItemStack stack) {
		return EnumAction.block;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return 72000;
	}

	public static boolean isOnChargeCooldown(World world, UUID id) {
		Integer cd = chargeCooldown.get(id);
		if (cd != null && cd.intValue() > 0) {
			return true;
		}
		Long cooldownEnd = chargeCooldownUntil.get(id);
		return cooldownEnd != null && world != null && world.getTotalWorldTime() < cooldownEnd.longValue();
	}

	/**
	 * Server-side per-world-tick update for active shield charge dashes:
	 * ticks down {@link #chargeCooldown} and damages/slows entities collided with during the first 15 ticks.
	 */
	public static void tickChargeDash(World world, EntityPlayer plr) {
		if (world == null || world.isRemote || plr == null) {
			return;
		}
		UUID id = plr.getUniqueID();
		Integer cdObj = chargeCooldown.get(id);
		int cooldown = cdObj != null ? cdObj.intValue() : 0;
		if (cooldown <= 0) {
			Long until = chargeCooldownUntil.get(id);
			if (until != null && world.getTotalWorldTime() >= until.longValue()) {
				chargeCooldownUntil.remove(id);
			}
			return;
		}
		if (cooldown > CHARGE_COOLDOWN_TICKS - CHARGE_ACTIVE_TICKS) {
			double minY = plr.boundingBox != null ? plr.boundingBox.minY : plr.posY;
			double maxY = plr.boundingBox != null ? plr.boundingBox.maxY : (plr.posY + plr.getEyeHeight());
			double halfWidth = plr.width * 0.5D + 0.35D;
			AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
				plr.posX - halfWidth,
				minY - 0.5D,
				plr.posZ - halfWidth,
				plr.posX + halfWidth,
				maxY + 0.05D,
				plr.posZ + halfWidth
			);
			@SuppressWarnings("unchecked")
			List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(plr, box);
			for (int i = 0; i < entities.size(); i++) {
				Entity entity = entities.get(i);
				if (entity instanceof EntityLivingBase && !entity.isDead) {
					EntityLivingBase living = (EntityLivingBase) entity;
					living.attackEntityFrom(DamageSource.causePlayerDamage(plr), 8.0F);
					living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 20 * 8, 0));
				}
			}
		}
		int next = cooldown - 1;
		if (next > 0) {
			chargeCooldown.put(id, Integer.valueOf(next));
		} else {
			chargeCooldown.remove(id);
			chargeCooldownUntil.remove(id);
		}
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote && (this == Wave4CombatRegistrar.mysticite_shield || this == Wave4CombatRegistrar.fissite_shield)) {
			if (isOnChargeCooldown(world, player.getUniqueID())) {
				return stack;
			}
		}
		player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
		return stack;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean flag) {
		tooltip.addAll(Arrays.asList(I18nUtil.resolveKey("item." + itemKey + ".desc").split("\\$")));
		super.addInformation(stack, player, tooltip, flag);
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
		if (world.isRemote || !(entity instanceof EntityPlayer)) {
			return;
		}
		EntityPlayer plr = (EntityPlayer) entity;
		UUID id = plr.getUniqueID();
		ItemStack held = plr.getHeldItem();
		if (held != stack) {
			if (held == null || !(held.getItem() instanceof AddonShieldItem)) {
				chargePrepare.remove(id);
			}
			return;
		}
		if (this == Wave4CombatRegistrar.mysticite_shield || this == Wave4CombatRegistrar.fissite_shield) {
			if (plr.isBlocking() && plr.isSneaking()) {
				if (!isOnChargeCooldown(world, id)) {
					Integer cur = chargePrepare.get(id);
					int value = (cur != null ? cur.intValue() : 0) + 1;
					if (value < 20) {
						chargePrepare.put(id, Integer.valueOf(value));
					} else {
						chargePrepare.remove(id);
						chargeCooldown.put(id, Integer.valueOf(CHARGE_COOLDOWN_TICKS));
						chargeCooldownUntil.put(id, Long.valueOf(world.getTotalWorldTime() + CHARGE_COOLDOWN_TICKS));
						plr.clearItemInUse();
						Vec3 fwd = getVectorForRotation(0.0F, plr.rotationYaw);
						Vec3 dash = Vec3.createVectorHelper(fwd.xCoord * 1.75D, fwd.yCoord * 1.75D + 0.4D, fwd.zCoord * 1.75D);
						plr.motionX = dash.xCoord;
						plr.motionY = dash.yCoord;
						plr.motionZ = dash.zCoord;
						LeafiaCustomPacket.__start(new SyncVelocityPacket(dash)).__sendToClient(plr);
					}
				}
			} else {
				chargePrepare.remove(id);
			}
		}
	}

	private static Vec3 getVectorForRotation(float pitch, float yaw) {
		float f = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
		float f1 = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
		float f2 = -MathHelper.cos(-pitch * 0.017453292F);
		float f3 = MathHelper.sin(-pitch * 0.017453292F);
		return Vec3.createVectorHelper(f1 * f2, f3, f * f2);
	}

	public double calBulletDamage(float dmg) {
		return Math.sqrt(dmg);
	}

	public boolean canBlockBullets() {
		return this == Wave4CombatRegistrar.mysticite_shield || this == Wave4CombatRegistrar.elec_shield;
	}

	public boolean handleImpact(EntityPlayer player, ItemStack stack, Entity attacker, float amount) {
		if (canBlockBullets()) {
			if (attacker instanceof AMRifleBeam) {
				return false;
			}
			if (attacker instanceof IBulletBase
					|| attacker instanceof EntityBullet
					|| attacker instanceof EntityBulletBaseMK4
					|| attacker instanceof EntityBulletBaseNT
					|| attacker instanceof EntityBulletBaseMK4CL
					|| attacker instanceof EntityBulletBeamBase) {
				if (stack.getMaxDamage() > 0) {
					int duraCost = Math.max(1, (int) calBulletDamage(amount));
					stack.damageItem(duraCost, player);
					if (stack.stackSize <= 0) {
						player.destroyCurrentEquippedItem();
					}
				}
				return true;
			}
		}
		if (this == Wave4CombatRegistrar.fissite_shield) {
			if (attacker instanceof EntityLivingBase) {
				ContaminationUtil.contaminate((EntityLivingBase) attacker, HazardType.RADIATION, ContaminationType.CREATIVE, 70.0F);
			}
		}
		if (this == Wave4CombatRegistrar.pu238_shield) {
			attacker.setFire(5);
			if (attacker instanceof EntityLivingBase) {
				ContaminationUtil.contaminate((EntityLivingBase) attacker, HazardType.RADIATION, ContaminationType.CREATIVE, 10.0F);
			}
		}
		return false;
	}

	@Override
	public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
		if (repair == null) {
			return false;
		}
		for (int id : OreDictionary.getOreIDs(repair)) {
			if (OreDictionary.getOreName(id).equals(materialOreDict)) {
				return true;
			}
		}
		return super.getIsRepairable(toRepair, repair);
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		return StatCollector.translateToLocal(this.getUnlocalizedName(stack) + ".name").trim();
	}
}
