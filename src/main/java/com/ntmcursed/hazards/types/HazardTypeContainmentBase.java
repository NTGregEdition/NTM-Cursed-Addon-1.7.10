package com.ntmcursed.hazards.types;

import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

public abstract class HazardTypeContainmentBase extends HazardTypeBase {
	@Override
	public void onUpdate(EntityLivingBase entity, float level, ItemStack stack) {}

	@Override
	public void updateEntity(EntityItem item, float level) {}

	@Override
	public void addHazardInformation(EntityPlayer player, List list, float level, ItemStack stack, List<HazardModifier> modifiers) {
		list.add(EnumChatFormatting.GOLD + "[" + I18nUtil.resolveKey("trait._hazarditem.containment") + "]");
	}

	public abstract void onDestroyed(DamageSource source, World world, Vec3 pos, double level);
}
