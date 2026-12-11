package com.ntmcursed.mixin.network;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.uninos.networkproviders.FluidNetProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor exposing {@link FluidType} from HBM {@link FluidNetProvider}.
 */
@Mixin(value = FluidNetProvider.class, remap = false)
public interface AccessorFluidNetProvider {

	@Accessor("type")
	FluidType ntmcursed$getFluidType();
}
