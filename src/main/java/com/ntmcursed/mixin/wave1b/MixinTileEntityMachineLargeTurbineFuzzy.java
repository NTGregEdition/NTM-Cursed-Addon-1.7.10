package com.ntmcursed.mixin.wave1b;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.machine.TileEntityMachineLargeTurbine;
import com.ntmcursed.interfaces.wave1b.IFuzzyCompatible;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = TileEntityMachineLargeTurbine.class, remap = false)
public class MixinTileEntityMachineLargeTurbineFuzzy implements IFuzzyCompatible {
	@Shadow
	public FluidTank[] tanks;

	@Override
	public FluidType getOutputType() {
		return tanks != null && tanks.length > 1 && tanks[1] != null ? tanks[1].getTankType() : Fluids.NONE;
	}
}
