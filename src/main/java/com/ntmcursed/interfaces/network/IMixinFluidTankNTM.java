package com.ntmcursed.interfaces.network;

import net.minecraft.nbt.NBTTagCompound;

/**
 * Mixin accessor interface attached to HBM {@link com.hbm.inventory.fluid.tank.FluidTank} for addon NBT metadata.
 */
public interface IMixinFluidTankNTM {

	NBTTagCompound ntmcursed$getAddonNbt();

	void ntmcursed$setAddonNbt(NBTTagCompound nbt);
}
