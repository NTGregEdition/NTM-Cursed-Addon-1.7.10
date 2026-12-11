package com.ntmcursed.dev.machine;

import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.EnumChatFormatting;

import java.util.List;

@SideOnly(Side.CLIENT)
public class MachineTooltip {
	public static void append(List<String> tooltip, String s) {
		if (tooltip.isEmpty()) {
			tooltip.add(s);
		} else {
			tooltip.set(tooltip.size() - 1, tooltip.get(tooltip.size() - 1) + s);
		}
	}

	public static void addGenerator(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.AQUA + "< " + I18nUtil.resolveKey("trait._machine.power") + " >");
	}

	public static void addBoiler(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.GOLD + "< " + I18nUtil.resolveKey("trait._machine.steam") + " >");
	}

	public static void addCondenser(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.LIGHT_PURPLE + "< " + I18nUtil.resolveKey("trait._machine.condenser") + " >");
	}

	public static void addNuclear(List<String> tooltip) {
		append(tooltip, EnumChatFormatting.DARK_GREEN + " -" + I18nUtil.resolveKey("trait._machine.nuclear"));
	}

	public static void addMultiblock(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.GRAY + "< " + I18nUtil.resolveKey("trait._machine.multiblock") + " >");
	}

	public static void addModular(List<String> tooltip) {
		append(tooltip, EnumChatFormatting.GREEN + " -" + I18nUtil.resolveKey("trait._machine.modular"));
	}

	public static void addCore(List<String> tooltip) {
		append(tooltip, EnumChatFormatting.RED + " -" + I18nUtil.resolveKey("trait._machine.multiblock.core"));
	}

	public static void addShit(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.DARK_RED + "< Obsolete >");
	}

	public static void addWIP(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.DARK_RED + "< Unfinished / Extremely buggy >");
	}

	public static void addBeta(List<String> tooltip) {
		tooltip.add(EnumChatFormatting.LIGHT_PURPLE + "< Beta Feature >");
	}

	public static void addUpdate(List<String> tooltip, String... oldKeys) {
		StringBuilder buffer = new StringBuilder(I18nUtil.resolveKey(oldKeys[0]));
		for (int i = 1; i < oldKeys.length; i++) {
			if (i >= oldKeys.length - 1)
				buffer.append(" and ");
			else
				buffer.append(", ");
			buffer.append(I18nUtil.resolveKey(oldKeys[i]));
		}
		tooltip.add(EnumChatFormatting.DARK_PURPLE + "(Formerly " + buffer + ")");
	}
}
