package com.ntmcursed.mixin.wave1b;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.machine.TileEntityHeatBoilerIndustrial;
import com.ntmcursed.interfaces.wave1b.IFuzzyCompatible;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityHeatBoilerIndustrial.class, remap = false)
public class MixinTileEntityHeatBoilerIndustrialTweaks implements IFuzzyCompatible {
	@Shadow
	public FluidTank[] tanks;

	@Inject(method = "<init>", at = @At(value = "TAIL"), require = 1)
	private void leafia$onInit(CallbackInfo ci) {
		this.tanks[0] = new FluidTank(Fluids.WATER, 64000 * 5);
		this.tanks[1] = new FluidTank(Fluids.STEAM, 64000 * 5 * 100);
	}

	@Override
	public FluidType getOutputType() {
		return tanks != null && tanks.length > 1 && tanks[1] != null ? tanks[1].getTankType() : Fluids.NONE;
	}
}
