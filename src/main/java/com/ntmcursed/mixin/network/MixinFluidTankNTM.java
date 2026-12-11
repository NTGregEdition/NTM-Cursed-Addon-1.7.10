package com.ntmcursed.mixin.network;

import com.hbm.inventory.fluid.tank.FluidLoadingHandler;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.ntmcursed.interfaces.network.IMixinFluidTankNTM;
import com.ntmcursed.unsorted.fluids.FluidLoaderBottle;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Registers glass-bottle loading support and addon tank NBT storage on HBM {@link FluidTank}.
 */
@Mixin(value = FluidTank.class, remap = false)
public class MixinFluidTankNTM implements IMixinFluidTankNTM {

	@Shadow
	@Final
	public static List<FluidLoadingHandler> loadingHandlers;

	@Unique
	private NBTTagCompound ntmcursed$addonNbt;

	@Override
	public NBTTagCompound ntmcursed$getAddonNbt() {
		return ntmcursed$addonNbt;
	}

	@Override
	public void ntmcursed$setAddonNbt(NBTTagCompound nbt) {
		ntmcursed$addonNbt = nbt;
	}

	@Inject(method = "<clinit>", at = @At("TAIL"), remap = false, require = 1)
	private static void ntmcursed$onClInit(CallbackInfo ci) {
		loadingHandlers.add(0, new FluidLoaderBottle());
	}
}
