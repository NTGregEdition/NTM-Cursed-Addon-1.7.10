package com.ntmcursed.hazards.types;

import com.hbm.config.GeneralConfig;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.items.ModItems;
import com.hbm.util.ArmorUtil;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;

import java.util.List;

/**
 * 1.7.10 backport of Leafia's reworked {@code HazardTypeToxic} (from 1.12.2 CE {@code MixinHazardTypeToxic}).
 */
public class HazardTypeToxic extends HazardTypeBase {

	public static final HazardTypeToxic INSTANCE = new HazardTypeToxic();

	@Override
	public void onUpdate(EntityLivingBase target, float level, ItemStack stack) {
		if (level <= 0.0F || target == null || target.worldObj == null || target.worldObj.isRemote) {
			return;
		}

		boolean reacher = false;
		boolean hasHazmat = false;
		if (target instanceof EntityPlayer) {
			EntityPlayer player = (EntityPlayer) target;
			if (!GeneralConfig.enable528) {
				reacher = player.inventory.hasItem(ModItems.reacher);
			}
			hasHazmat = ArmorUtil.checkForHazmat(player);
		}

		boolean isUnprotected = !(hasHazmat || reacher);
		if (isUnprotected) {
			applyEffect(target, Potion.weakness, 110, Math.max(0, (int) (level - 1.0F)));
			if (level > 2.0F) {
				applyEffect(target, Potion.moveSlowdown, 110, Math.max(0, (int) Math.min(4.0F, level - 4.0F)));
			}
			if (level > 4.0F) {
				applyEffect(target, Potion.hunger, 110, Math.max(0, (int) level));
			}
			if (target instanceof EntityPlayer) {
				Wave4GearPackets.sendAdvisorWarning((EntityPlayer) target, 3);
			}
		}

		if (!hasHazmat || !reacher) {
			if (level > 6.0F) {
				if (target instanceof EntityPlayer) {
					Wave4GearPackets.sendAdvisorWarning((EntityPlayer) target, 4);
				}
				int chance = Math.max(1, (int) (2000.0F / level));
				if (target.worldObj.rand.nextInt(chance) == 0) {
					applyEffect(target, Potion.poison, 110, Math.max(0, (int) (level - 4.0F)));
				}
			}
			if (level > 8.0F) {
				applyEffect(target, Potion.digSlowdown, 110, Math.max(0, (int) (level - 8.0F)));
			}
			if (level > 16.0F) {
				applyEffect(target, Potion.harm, 110, Math.max(0, (int) (level - 16.0F)));
			}
		}
	}

	private static void applyEffect(EntityLivingBase target, Potion potion, int duration, int amplifier) {
		if (potion == null) {
			return;
		}
		target.addPotionEffect(new PotionEffect(potion.id, duration, Math.max(0, amplifier)));
	}

	@Override
	public void updateEntity(EntityItem item, float level) {
	}

	@Override
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addHazardInformation(EntityPlayer player, List list, float level, ItemStack stack, List<HazardModifier> modifiers) {
		float effective = HazardModifier.evalAllModifiers(stack, player, level, modifiers);
		if (effective <= 0.0F) {
			return;
		}
		String label = I18nUtil.resolveKey("trait.toxic");
		if (effective > 6.0F) {
			list.add(EnumChatFormatting.DARK_GREEN + "[" + label + " " + formatLevel(effective) + "]");
		} else {
			list.add(EnumChatFormatting.GREEN + "[" + label + " " + formatLevel(effective) + "]");
		}
	}

	private static String formatLevel(float value) {
		if (value == (int) value) {
			return Integer.toString((int) value);
		}
		return String.format(java.util.Locale.ROOT, "%.2f", value);
	}
}
