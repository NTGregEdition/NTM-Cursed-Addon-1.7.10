package com.ntmcursed.fluids.traits;

import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.util.EnumChatFormatting;

import java.util.List;

public class FT_Magnetic extends FluidTrait {
	public FT_Magnetic() {}

	@Override
	public void addInfoHidden(List<String> info) {
		info.add(EnumChatFormatting.GOLD + "[" + I18nUtil.resolveKey("trait.leafia.magnetic") + "]");
	}
}
