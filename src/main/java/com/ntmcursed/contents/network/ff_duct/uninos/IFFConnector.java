package com.ntmcursed.contents.network.ff_duct.uninos;

import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Connector contract for Forge Fluid ducts and fluid-handling utility blocks.
 */
public interface IFFConnector {

	/**
	 * Returns whether the given side can connect for the supplied fluid stack.
	 */
	default boolean canConnect(FluidStack stack, ForgeDirection dir) {
		if (this instanceof TileEntity) {
			return this instanceof IFluidHandler;
		}
		return dir != ForgeDirection.UNKNOWN;
	}
}
