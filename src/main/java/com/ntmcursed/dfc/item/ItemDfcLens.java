package com.ntmcursed.dfc.item;

import java.util.List;

import com.hbm.items.machine.ItemLens;
import com.ntmcursed.dfc.LensStats;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** Stabilizer focus lens with its own field, power drain and energy modifiers. */
public class ItemDfcLens extends ItemLens {

	public final LensStats stats;

	public ItemDfcLens(long maxDamage, LensStats stats) {
		super(maxDamage);
		this.stats = stats;
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		super.addInformation(stack, player, list, advanced);
		addModifiers(list, stats);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void addModifiers(List list, LensStats stats) {
		list.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocal("desc.lens.fieldmodifier") + " " + (stats.fieldMod >= 1 ? EnumChatFormatting.GREEN + "+" : EnumChatFormatting.RED) + percent(stats.fieldMod) + "%");
		list.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocal("desc.lens.powdrainmodifier") + " " + (stats.drainMod >= 1 ? EnumChatFormatting.RED + "+" : EnumChatFormatting.GREEN) + percent(stats.drainMod) + "%");
		list.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocal("desc.lens.energymodifier") + " " + (stats.energyMod > 1 ? EnumChatFormatting.GOLD + "+" : EnumChatFormatting.DARK_GRAY + (stats.energyMod == 1 ? "+" : "")) + percent(stats.energyMod) + "%");
	}

	private static double percent(float mod) {
		return Math.round(mod * 1000) * .10 - 100;
	}
}
