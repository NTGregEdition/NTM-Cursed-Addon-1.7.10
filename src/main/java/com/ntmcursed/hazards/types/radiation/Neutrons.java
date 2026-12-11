package com.ntmcursed.hazards.types.radiation;

import com.hbm.config.GeneralConfig;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.items.ModItems;
import com.hbm.util.BobMathUtil;
import com.hbm.util.ContaminationUtil;
import com.ntmcursed.hazards.types.LCERad;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.List;

public class Neutrons extends HazardTypeBase implements LCERad {
	public static final Neutrons INSTANCE = new Neutrons();

	private Neutrons() {}

	@Override
	public void onUpdate(EntityLivingBase target, float level, ItemStack stack) {
		boolean reacher = target instanceof EntityPlayer && ((EntityPlayer) target).inventory.hasItem(ModItems.reacher);
		double adjusted = level * stack.stackSize;
		if (GeneralConfig.enable528 && reacher) {
			adjusted = adjusted * 20.0D / 49.0D;
		} else if (reacher) {
			adjusted = BobMathUtil.squirt(adjusted * 20.0D) / 20.0D;
		}
		ContaminationUtil.contaminate(
			target,
			ContaminationUtil.HazardType.RADIATION,
			ContaminationUtil.ContaminationType.CREATIVE,
			(float) (adjusted * 1.3D)
		);
	}

	@Override
	public void updateEntity(EntityItem item, float level) {}

	@Override
	public void addHazardInformation(EntityPlayer player, List list, float level, ItemStack stack, List<HazardModifier> modifiers) {
		list.add("I am neutrons");
	}
}
