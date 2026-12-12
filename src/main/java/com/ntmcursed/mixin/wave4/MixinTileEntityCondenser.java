package com.ntmcursed.mixin.wave4;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.machine.TileEntityCondenser;
import com.ntmcursed.interfaces.wave1b.IFuzzyCompatible;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = TileEntityCondenser.class, remap = false)
public class MixinTileEntityCondenser implements IFuzzyCompatible {

	@Override
	public FluidType getOutputType() {
		return Fluids.WATER;
	}
}
