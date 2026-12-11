package com.ntmcursed.contents.potion;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.function.BiConsumer;

public class LeafiaPotion extends Potion {
	public static LeafiaPotion skindamage;
	public static LeafiaPotion frigid;
	public static LeafiaPotion overdose;

	/** Optional hook wired by Wave 3 AdvisorItem for skin damage warning packets. */
	public static BiConsumer<EntityPlayer, Integer> advisorWarningHook;

	public LeafiaPotion(int id, boolean isBad, int color, String name, int iconX, int iconY) {
		super(id, isBad, color);
		this.setPotionName(name);
		this.setIconIndex(iconX, iconY);
		if ("frigid".equals(name)) {
			this.func_111184_a(
				SharedMonsterAttributes.movementSpeed,
				"4086080f-0097-44d3-b54a-ef6a618e8889",
				-0.15D,
				2
			);
		}
	}

	/**
	 * Add Damaged Skin status effect to an entity. Starting from Damaged Skin I,
	 * multiple calls will increase its amplifier until it hits the specified maximum.
	 * @param entity The entity to be affected
	 * @param maxLevel A number ranging from 1 to 3
	 */
	public static void hurtSkin(EntityLivingBase entity, int maxLevel) {
		if (entity == null || entity.worldObj.isRemote || skindamage == null) {
			return;
		}
		maxLevel -= 1;
		if (maxLevel < 0) {
			return;
		}
		int level = 0;
		PotionEffect effect = entity.getActivePotionEffect(skindamage);
		if (effect != null) {
			if (effect.getAmplifier() > maxLevel) {
				return;
			}
			level = Math.min(effect.getAmplifier() + 1, maxLevel);
		}
		entity.addPotionEffect(new PotionEffect(skindamage.id, 450 * 20, level, false));
		if (entity instanceof EntityPlayer && level > 0 && advisorWarningHook != null) {
			advisorWarningHook.accept((EntityPlayer) entity, level);
		}
	}

	/**
	 * Retrieves the amplifier of Damaged Skin status effect added by 1,
	 * or 0 if entity does not have the effect.
	 * @param entity Target entity
	 * @return A number ranging from 0 to 3
	 */
	public static int getSkinDamage(EntityLivingBase entity) {
		if (entity == null || skindamage == null) {
			return 0;
		}
		PotionEffect effect = entity.getActivePotionEffect(skindamage);
		if (effect != null) {
			return effect.getAmplifier() + 1;
		}
		return 0;
	}

	public static void init() {
		if (skindamage != null) {
			return;
		}
		ensurePotionArrayCapacity(256);
		skindamage = registerPotion(true, 0xE11313, "skindamage", 4, 1);
		frigid = registerPotion(true, 0xFFFFFF, "frigid", 0, 2);
		overdose = registerPotion(true, 0x692681, "overdose", 2, 1);
	}

	public static LeafiaPotion registerPotion(boolean isBad, int color, String name, int x, int y) {
		int id = allocateFreePotionId();
		return new LeafiaPotion(id, isBad, color, name, x, y);
	}

	private static void ensurePotionArrayCapacity(int minLength) {
		if (Potion.potionTypes.length >= minLength) {
			return;
		}
		try {
			Field potionTypesField = ReflectionHelper.findField(Potion.class, "potionTypes", "field_76425_a");
			potionTypesField.setAccessible(true);
			Field modifiersField = Field.class.getDeclaredField("modifiers");
			modifiersField.setAccessible(true);
			modifiersField.setInt(potionTypesField, potionTypesField.getModifiers() & ~Modifier.FINAL);

			Potion[] current = (Potion[]) potionTypesField.get(null);
			if (current.length < minLength) {
				potionTypesField.set(null, Arrays.copyOf(current, minLength));
			}
		} catch (Exception e) {
			throw new RuntimeException("Failed to expand Potion.potionTypes array for ntmcursed potions", e);
		}
	}

	private static int allocateFreePotionId() {
		// Prefer byte-safe IDs (1..127) to avoid signed-byte truncation in 1.7.10 packets/NBT.
		for (int id = 90; id <= 127 && id < Potion.potionTypes.length; id++) {
			if (Potion.potionTypes[id] == null) {
				return id;
			}
		}
		for (int id = 24; id < 90 && id < Potion.potionTypes.length; id++) {
			if (Potion.potionTypes[id] == null) {
				return id;
			}
		}
		for (int id = 128; id < Potion.potionTypes.length; id++) {
			if (Potion.potionTypes[id] == null) {
				return id;
			}
		}
		int expandedIndex = Potion.potionTypes.length;
		ensurePotionArrayCapacity(expandedIndex + 32);
		return expandedIndex;
	}

	@Override
	public String getName() {
		if (this == frigid) {
			return Potion.moveSlowdown.getName();
		}
		return "potion." + super.getName();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getStatusIconIndex() {
		ResourceLocation loc = new ResourceLocation(CursedAddon.MODID, "textures/gui/potions.png");
		Minecraft mc = Minecraft.getMinecraft();
		mc.getTextureManager().bindTexture(loc);
		if (this == skindamage && mc.thePlayer != null) {
			PotionEffect active = mc.thePlayer.getActivePotionEffect(this);
			if (active != null) {
				return 8 + 5 + Math.min(active.getAmplifier(), 2);
			}
		}
		return super.getStatusIconIndex();
	}

	@Override
	public void removeAttributesModifiersFromEntity(EntityLivingBase entity, BaseAttributeMap attr, int amplifier) {
		super.removeAttributesModifiersFromEntity(entity, attr, amplifier);
		if (this == skindamage && !entity.worldObj.isRemote && amplifier > 0) {
			final int nextAmp = amplifier - 1;
			LeafiaPassiveServer.queueFunction(new Runnable() {
				@Override
				public void run() {
					if (entity.isEntityAlive() && skindamage != null) {
						entity.addPotionEffect(new PotionEffect(skindamage.id, 300 * 20, nextAmp, false));
					}
				}
			});
		}
	}

	@Override
	public void performEffect(EntityLivingBase entity, int level) {
		if (this == skindamage && !entity.worldObj.isRemote) {
			int clampedLevel = level > 2 ? 2 : Math.max(level, 0);
			int bound = Math.max(1, 50 - clampedLevel * 20);
			if (entity.getRNG().nextInt(bound) == 0) {
				new LeafiaParticlePacket.Sweat(entity, Blocks.redstone_block, 1).emit(
					Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ),
					Vec3.createVectorHelper(0.0D, 0.0D, 0.0D),
					entity.worldObj.provider.dimensionId
				);
			}
		}
	}

	@Override
	public boolean isReady(int duration, int amplifier) {
		return this == skindamage;
	}
}
