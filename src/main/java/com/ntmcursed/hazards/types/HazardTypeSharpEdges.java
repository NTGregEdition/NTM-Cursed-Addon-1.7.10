package com.ntmcursed.hazards.types;

import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import java.util.List;

public class HazardTypeSharpEdges extends HazardTypeBase {
	public static final HazardTypeSharpEdges INSTANCE = new HazardTypeSharpEdges();
	public static float sharpStackNerf = 0.75F;

	@Override
	public void onUpdate(EntityLivingBase entity, float level, ItemStack stack) {}

	@Override
	public void updateEntity(EntityItem item, float level) {}

	@Override
	public void addHazardInformation(EntityPlayer player, List list, float level, ItemStack stack, List<HazardModifier> modifiers) {
		list.add(EnumChatFormatting.DARK_RED + "[" + I18nUtil.resolveKey("trait._hazarditem.sharp") + "]");
		list.add(EnumChatFormatting.DARK_RED + " -::" + EnumChatFormatting.RED + I18nUtil.resolveKey("trait._hazarditem.sharp.add", Math.round(level) + "%"));
		if (stack != null && stack.stackSize > 1) {
			list.add(EnumChatFormatting.DARK_RED + " -::" + EnumChatFormatting.RED + I18nUtil.resolveKey("desc.stack") + " "
				+ Math.round(level * stack.stackSize * (1 - sharpStackNerf) + level * sharpStackNerf) + "%");
		}
	}
}
