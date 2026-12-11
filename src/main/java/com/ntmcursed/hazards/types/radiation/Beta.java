package com.ntmcursed.hazards.types.radiation;

import com.hbm.config.GeneralConfig;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.items.ModItems;
import com.hbm.util.BobMathUtil;
import com.hbm.util.ContaminationUtil;
import com.ntmcursed.contents.potion.LeafiaPotion;
import com.ntmcursed.hazards.types.HazardTypeHelper;
import com.ntmcursed.hazards.types.LCERad;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.List;

public class Beta extends HazardTypeBase implements LCERad {
	public static final Beta INSTANCE = new Beta();

	private Beta() {}

	@Override
	public void onUpdate(EntityLivingBase target, float level, ItemStack stack) {
		if (level <= 0.0F) return;
		boolean reacher = target instanceof EntityPlayer && ((EntityPlayer) target).inventory.hasItem(ModItems.reacher);
		double adjusted = level * stack.stackSize;
		if (GeneralConfig.enable528 && reacher) {
			adjusted = adjusted * 20.0D / 49.0D;
		} else if (reacher) {
			adjusted = BobMathUtil.squirt(adjusted * 20.0D) / 20.0D;
		}
		int amp = LeafiaPotion.getSkinDamage(target);
		float health = target.getHealth() / target.getMaxHealth();
		if (target.getRNG().nextInt(2000) == 0) {
			LeafiaPotion.hurtSkin(target, 2);
		}
		double factor = amp >= 2 ? (health < 0.5F ? 0.9D : 0.6D) : (amp + 1) * (amp + 1) * 0.01D;
		ContaminationUtil.contaminate(
			target,
			ContaminationUtil.HazardType.RADIATION,
			ContaminationUtil.ContaminationType.CREATIVE,
			(float) (adjusted * HazardTypeHelper.accountConfig(factor))
		);
	}

	@Override
	public void updateEntity(EntityItem item, float level) {}

	@Override
	public void addHazardInformation(EntityPlayer player, List list, float level, ItemStack stack, List<HazardModifier> modifiers) {
		list.add("I am beta");
	}
}
