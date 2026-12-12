package com.ntmcursed.contents.machines.misc.modular_turbine.generator;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreData.MachineUpgradeSummary;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import java.util.List;

public abstract class MTGeneratorBase extends ModularTurbineBlockBase implements IMTGeneratorBlock {
	public MTGeneratorBase(String s) {
		super(s);
	}

	@Override
	public void contributeMachineUpgradeOffsets(MachineUpgradeSummary summary, MTCoreTE core, ModularTurbineComponentTE component) {
		summary.addGeneratorLoadCoefficientOffset(generatorPower());
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		super.addInformation(stack, player, list, ext);
		list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("info.turbine._tooltip.power", generatorPower()));
	}
}
