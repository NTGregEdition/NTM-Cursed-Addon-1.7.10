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

public class Alpha extends HazardTypeBase implements LCERad {
	public static final Alpha INSTANCE = new Alpha();

	private Alpha() {}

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
		double div = health / 4.0D * 3.0D + 0.25D;
		if (amp >= 2) {
			int bound = Math.max(1, 2000 - Math.min((int) Math.floor(Math.pow(adjusted / 10.0D, 0.8D)) * 100, 950));
			if (target.getRNG().nextInt(bound) == 0) {
				LeafiaPotion.hurtSkin(target, 3);
			}
		}
		ContaminationUtil.contaminate(
			target,
			ContaminationUtil.HazardType.RADIATION,
			ContaminationUtil.ContaminationType.CREATIVE,
			(float) (adjusted * HazardTypeHelper.accountConfig(amp >= 3 ? 1.5D / div : 0.0D))
		);
	}

	@Override
	public void updateEntity(EntityItem item, float level) {}

	@Override
	public void addHazardInformation(EntityPlayer player, List list, float level, ItemStack stack, List<HazardModifier> modifiers) {
		list.add("I am alpha");
	}
}
