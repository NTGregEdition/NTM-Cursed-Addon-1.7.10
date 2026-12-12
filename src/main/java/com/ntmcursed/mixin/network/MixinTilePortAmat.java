package com.ntmcursed.mixin.network;

import api.hbm.fluidmk2.IFluidConnectorMK2;
import api.hbm.fluidmk2.IFluidProviderMK2;
import api.hbm.fluidmk2.IFluidReceiverMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.machine.storage.TileEntityBarrel;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.FluidNetProvider;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.contents.network.pipe_amat.uninos.AmatNet;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Enables HBM {@link TilePort} fluid ports to subscribe and provide fluids across electromagnetic {@link AmatNet} ducts.
 */
@Mixin(value = TilePort.class, remap = false)
public class MixinTilePortAmat {

	@Shadow
	protected INetworkProvider type;

	@Shadow
	public DirPos[] connections;

	@Shadow
	protected Object owner;

	@Unique
	private AmatNet ntmcursed$prevAmatNet;

	@Unique
	private boolean ntmcursed$shouldRelayAmat() {
		return this.type instanceof FluidNetProvider
			&& !(this.owner instanceof TileEntityBarrel)
			&& this.connections != null
			&& this.owner != null;
	}

	@Unique
	private void ntmcursed$detachPrevAmatNet() {
		if (ntmcursed$prevAmatNet != null) {
			if (this.owner instanceof IFluidReceiverMK2) {
				ntmcursed$prevAmatNet.removeReceiver((IFluidReceiverMK2) this.owner);
			}
			if (this.owner instanceof IFluidProviderMK2) {
				ntmcursed$prevAmatNet.removeProvider((IFluidProviderMK2) this.owner);
			}
			ntmcursed$prevAmatNet = null;
		}
	}

	@Inject(method = "setupType", at = @At("HEAD"), remap = false)
	private void ntmcursed$onSetupType(INetworkProvider newType, CallbackInfoReturnable<TilePort> cir) {
		if (newType != this.type) {
			ntmcursed$detachPrevAmatNet();
		}
	}

	@Inject(method = "disableIfPresent", at = @At("HEAD"), remap = false)
	private void ntmcursed$onDisableIfPresent(World world, CallbackInfo ci) {
		ntmcursed$detachPrevAmatNet();
	}

	@Inject(method = "checkSubscribe", at = @At("TAIL"), remap = false)
	private void ntmcursed$onCheckSubscribe(World world, CallbackInfo ci) {
		if (!ntmcursed$shouldRelayAmat() || !(this.owner instanceof IFluidReceiverMK2)) {
			return;
		}
		FluidType fluidType = ((AccessorFluidNetProvider) this.type).ntmcursed$getFluidType();
		INetworkProvider<AmatNet> amatProvider = AmatNet.getProvider(fluidType);
		IFluidReceiverMK2 receiver = (IFluidReceiverMK2) this.owner;
		for (DirPos con : this.connections) {
			TileEntity te = Compat.getTileStandard(world, con.getX(), con.getY(), con.getZ());
			if (te instanceof IFluidConnectorMK2 && ((IFluidConnectorMK2) te).canConnect(fluidType, con.getDir().getOpposite())) {
				GenNode node = UniNodespace.getNode(world, con.getX(), con.getY(), con.getZ(), amatProvider);
				if (node != null && node.net instanceof AmatNet) {
					AmatNet net = (AmatNet) node.net;
					net.addReceiver(receiver);
					ntmcursed$prevAmatNet = net;
				}
			}
		}
	}

	@Inject(method = "checkProvide", at = @At("TAIL"), remap = false)
	private void ntmcursed$onCheckProvide(World world, CallbackInfo ci) {
		if (!ntmcursed$shouldRelayAmat() || !(this.owner instanceof IFluidProviderMK2)) {
			return;
		}
		FluidType fluidType = ((AccessorFluidNetProvider) this.type).ntmcursed$getFluidType();
		INetworkProvider<AmatNet> amatProvider = AmatNet.getProvider(fluidType);
		IFluidProviderMK2 provider = (IFluidProviderMK2) this.owner;
		for (DirPos con : this.connections) {
			TileEntity te = Compat.getTileStandard(world, con.getX(), con.getY(), con.getZ());
			if (te instanceof IFluidConnectorMK2 && ((IFluidConnectorMK2) te).canConnect(fluidType, con.getDir().getOpposite())) {
				GenNode node = UniNodespace.getNode(world, con.getX(), con.getY(), con.getZ(), amatProvider);
				if (node != null && node.net instanceof AmatNet) {
					AmatNet net = (AmatNet) node.net;
					net.addProvider(provider);
					ntmcursed$prevAmatNet = net;
				}
			}
		}
	}
}
