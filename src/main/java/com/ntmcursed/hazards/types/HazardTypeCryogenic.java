package com.ntmcursed.hazards.types;

import com.hbm.config.GeneralConfig;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.items.ModItems;
import com.hbm.util.ArmorUtil;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.dfc.CursedDamage;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import java.util.List;

public class HazardTypeCryogenic extends HazardTypeBase {
	public static final HazardTypeCryogenic INSTANCE = new HazardTypeCryogenic();

	@Override
	public void onUpdate(EntityLivingBase entity, float level, ItemStack stack) {
		if (level <= 0 || entity.worldObj.isRemote) return;
		boolean reacher = false;
		if (entity instanceof EntityPlayer && !GeneralConfig.enable528) {
			reacher = ((EntityPlayer) entity).inventory.hasItem(ModItems.reacher);
		}
		if (reacher || ArmorUtil.checkForHazmat(entity) || ArmorUtil.checkForHaz2(entity))
			return;
		if (entity.ticksExisted % 20 == 0) {
			entity.attackEntityFrom(CursedDamage.CRYO, Math.max(1.0F, level * 0.5F));
		}
	}

	@Override
	public void updateEntity(EntityItem item, float level) {}

	@Override
	public void addHazardInformation(EntityPlayer player, List list, float level, ItemStack stack, List<HazardModifier> modifiers) {
		list.add(EnumChatFormatting.AQUA + "[" + I18nUtil.resolveKey("trait._hazarditem.cryo") + "]");
	}
}
