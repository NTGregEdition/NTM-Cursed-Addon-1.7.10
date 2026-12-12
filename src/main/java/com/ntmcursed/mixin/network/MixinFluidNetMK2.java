package com.ntmcursed.mixin.network;

import api.hbm.fluidmk2.FluidNetMK2;
import api.hbm.fluidmk2.FluidNode;
import api.hbm.fluidmk2.IFluidProviderMK2;
import api.hbm.fluidmk2.IFluidReceiverMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Amat;
import com.hbm.uninos.NodeNet;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;

/**
 * Detonates normal (non-electromagnetic) fluid networks carrying antimatter when connected to a receiver.
 */
@Mixin(value = FluidNetMK2.class, remap = false)
public abstract class MixinFluidNetMK2 extends NodeNet<IFluidReceiverMK2, IFluidProviderMK2, FluidNode> {

	@Shadow
	protected FluidType type;

	@Unique
	private boolean ntmcursed$isConnectedToAnywhere(IFluidProviderMK2 provider) {
		for (IFluidReceiverMK2 receiver : receiverEntries) {
			if (receiver != provider && !isBadLink(receiver)) {
				return true;
			}
		}
		return false;
	}

	@Unique
	private boolean ntmcursed$checkExplode(IFluidProviderMK2 provider) {
		if (type == null || !type.hasTrait(FT_Amat.class)) {
			return false;
		}
		if (!ntmcursed$isConnectedToAnywhere(provider)) {
			return false;
		}
		if (provider instanceof TileEntity) {
			TileEntity te = (TileEntity) provider;
			if (te.getWorldObj() != null) {
				te.getWorldObj().newExplosion(null, te.xCoord + 0.5D, te.yCoord + 0.5D, te.zCoord + 0.5D, 5.0F, true, true);
				return true;
			}
		}
		return false;
	}

	@Inject(method = "setupFluidProviders", at = @At("HEAD"), remap = false)
	private void ntmcursed$onSetupFluidProviders(CallbackInfo ci) {
		if (type == null || !type.hasTrait(FT_Amat.class)) {
			return;
		}
		Iterator<IFluidProviderMK2> iterator = providerEntries.iterator();
		while (iterator.hasNext()) {
			IFluidProviderMK2 provider = iterator.next();
			if (isBadLink(provider) || ntmcursed$checkExplode(provider)) {
				iterator.remove();
			}
		}
	}
}
