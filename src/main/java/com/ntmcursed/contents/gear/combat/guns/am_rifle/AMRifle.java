package com.ntmcursed.contents.gear.combat.guns.am_rifle;

import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.MainRegistry;
import com.hbm.render.anim.AnimationEnums.GunAnimation;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe.IType;
import com.hbm.render.anim.BusAnimationSequence;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.gear.ILockonWeapon;
import com.ntmcursed.contents.gear.combat.guns.GunInit;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.passive.EntityAttachedSounds.AttachedSoundPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.function.BiFunction;

/**
 * Anti-Mass Rifle ("Cazahna") built on HBM-NTM 1.7.10 Sedna {@link ItemGunBaseNT}.
 */
public class AMRifle extends ItemGunBaseNT implements ILockonWeapon {
	public static int fanDuration = 50;
	public static int fanDiv = 5;
	public static double fanRPS = 360.0D;
	public static boolean isADS = false;

	public static final BiFunction<ItemStack, GunAnimation, BusAnimation> LAMBDA_AMRIFLE = new BiFunction<ItemStack, GunAnimation, BusAnimation>() {
		@Override
		public BusAnimation apply(ItemStack stack, GunAnimation type) {
			int amount = ((ItemGunBaseNT) stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, MainRegistry.proxy.me().inventory);
			switch (type) {
				case EQUIP:
					return new BusAnimation()
							.addBus("EQUIP", new BusAnimationSequence().addPos(60, 0, 0, 0).addPos(0, 0, 0, 500, IType.SIN_DOWN));
				case CYCLE:
					return new BusAnimation()
							.addBus("RECOIL", new BusAnimationSequence().addPos(0, 0, 0, 550).addPos(0, 0, -0.5, 50, IType.SIN_DOWN).addPos(0, 0, 0, 150, IType.SIN_FULL))
							.addBus("CYCLE", new BusAnimationSequence().addPos(0, 0, 0, 550).addPos(0, 0, 0, 150).addPos(0, 0, 22.5, 350))
							.addBus("COUNT", new BusAnimationSequence().addPos(0, 0, 0, 550).addPos(amount, 0, 0, 0))
							.addBus("CHARGE", new BusAnimationSequence().addPos(0, 0, -0.5, 550, IType.SIN_UP).addPos(0, 0, 0, 30, IType.SIN_DOWN));
				default:
					return null;
			}
		}
	};

	public AMRifle(WeaponQuality quality, String s, GunConfig... cfg) {
		super(quality, cfg);
		this.setUnlocalizedName(s);
	}

	public static NBTTagCompound getNBT(ItemStack stack) {
		if (!stack.hasTagCompound()) {
			stack.setTagCompound(new NBTTagCompound());
		}
		return stack.getTagCompound();
	}

	public static void fire(ItemStack stack, LambdaContext ctx) {
		EntityLivingBase entity = ctx.entity;
		EntityPlayer player = ctx.getPlayer();
		int index = ctx.configIndex;
		Receiver primary = ctx.config.getReceivers(stack)[0];
		BulletConfig config = GunInit.am_beam;

		Vec3 offset = ItemGunBaseNT.getIsAiming(stack) ? primary.getProjectileOffsetScoped(stack) : primary.getProjectileOffset(stack);
		double forwardOffset = offset.xCoord;
		double heightOffset = offset.yCoord;
		double sideOffset = offset.zCoord;
		World world = entity.worldObj;

		getNBT(stack).setByte("leafia_state", (byte) 2);
		getNBT(stack).setInteger("leafia_timer", 0);

		float dmg = 200.0F;
		if (XWeaponModManager.hasUpgrade(stack, 0, XWeaponModManager.ID_LAS_SHOTGUN)) {
			dmg /= 2.0F;
		}
		AMRifleBeam beam = new AMRifleBeam(entity, ILockonWeapon.getLoadedLockon(player), config, dmg, sideOffset, heightOffset, forwardOffset);
		world.spawnEntityInWorld(beam);

		ItemGunBaseNT.setWear(stack, index, Math.min(ItemGunBaseNT.getWear(stack, index) + config.wear, ctx.config.getDurability(stack)));
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
		super.onUpdate(stack, world, entity, slot, isHeld);
		if (!world.isRemote) {
			NBTTagCompound tag = getNBT(stack);
			if (!tag.hasKey("leafia_soundId")) {
				tag.setLong("leafia_soundId", world.rand.nextLong());
			}
			long soundId = tag.getLong("leafia_soundId");
			if (tag.getByte("leafia_state") == 2) {
				if (tag.getInteger("leafia_fan") < fanDuration) {
					tag.setInteger("leafia_fan", tag.getInteger("leafia_fan") + 1);
				}
				int timestamp = tag.getInteger("leafia_timer");
				if (timestamp > 200) {
					tag.removeTag("leafia_timer");
					tag.setByte("leafia_state", (byte) 0);
				} else {
					tag.setInteger("leafia_timer", timestamp + 1);
				}
			} else {
				if (tag.getInteger("leafia_fan") > 0) {
					tag.setInteger("leafia_fan", tag.getInteger("leafia_fan") - 1);
					if (tag.getInteger("leafia_fan") == fanDuration / fanDiv) {
						LeafiaCustomPacket.__start(new AttachedSoundPacket(entity, soundId)).__sendToAllInDimension(entity.dimension);
					}
				}
			}
			if (tag.getInteger("leafia_fan") > 0) {
				double rot = tag.getDouble("leafia_rot") + fanRPS / 20.0D * (tag.getInteger("leafia_fan") / (double) fanDuration);
				double subt = 0.0D;
				if (rot >= 360.0D) {
					subt = 360.0D;
				}
				tag.setDouble("leafia_prev_rot", tag.getDouble("leafia_rot") - subt);
				tag.setDouble("leafia_rot", rot - subt);
				int offset = fanDuration / fanDiv;
				float pitch = (tag.getInteger("leafia_fan") - offset) / (float) (fanDuration - offset) * 1.5F + 0.5F;
				if (tag.getInteger("leafia_fan") > offset) {
					LeafiaCustomPacket.__start(
							new AttachedSoundPacket(
									entity,
									soundId,
									CursedSoundNames.FAN,
									0.35F * pitch,
									pitch
							)
					).__sendToAllAround(entity.dimension, Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ), 128);
				}
			}
		}
	}

	public static void primary(ItemStack stack, LambdaContext ctx) {
		EntityPlayer player = ctx.getPlayer();
		int index = ctx.configIndex;
		GunState state = ItemGunBaseNT.getState(stack, index);
		if (state == GunState.IDLE && getNBT(stack).getByte("leafia_state") == 0) {
			ItemGunBaseNT.playAnimation(player, stack, GunAnimation.CYCLE, ctx.configIndex);
			ItemGunBaseNT.setState(stack, index, GunState.COOLDOWN);
			ItemGunBaseNT.setTimer(stack, index, 11);
			getNBT(stack).setByte("leafia_state", (byte) 1);
			if (player instanceof EntityPlayerMP) {
				CursedNet.wrapper.sendTo(new ILockonWeapon.GetLockonRequestPacket(), (EntityPlayerMP) player);
			}
		}
	}

	public static void orchestra(ItemStack stack, LambdaContext ctx) {
		EntityLivingBase entity = ctx.entity;
		if (entity.worldObj.isRemote) {
			return;
		}
		GunAnimation type = ItemGunBaseNT.getLastAnim(stack, ctx.configIndex);
		int timer = ItemGunBaseNT.getAnimTimer(stack, ctx.configIndex);
		if (type == GunAnimation.EQUIP) {
			if (getNBT(stack).getByte("leafia_state") == 1) {
				getNBT(stack).setByte("leafia_state", (byte) 0);
			}
		}
		if (type == GunAnimation.CYCLE) {
			if (timer == 0) {
				entity.worldObj.playSoundAtEntity(entity, CursedSoundNames.AM_RIFLE_CHARGE, 10.0F, 1.0F);
			}
			if (timer == 11) {
				entity.worldObj.playSoundAtEntity(entity, CursedSoundNames.AM_RIFLE_FIRE, 10.0F, 1.0F);
				Receiver rec = ctx.config.getReceivers(stack)[0];
				rec.getOnFire(stack).accept(stack, ctx);
			}
		}
	}

	@Override
	public boolean canLockon(ItemStack stack) {
		return XWeaponModManager.hasUpgrade(stack, 0, XWeaponModManager.ID_LAS_SHOTGUN)
				&& getNBT(stack).getByte("leafia_state") != 2;
	}

	@Override
	public double maxInclination(ItemStack stack) {
		return isADS ? 0.1D : 0.45D;
	}

	@Override
	public boolean freezeTick(ItemStack stack) {
		return getNBT(stack).getByte("leafia_state") == 1;
	}
}
