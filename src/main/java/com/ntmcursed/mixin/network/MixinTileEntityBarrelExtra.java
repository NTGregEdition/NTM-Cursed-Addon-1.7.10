package com.ntmcursed.mixin.network;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.machine.BlockFluidBarrel;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.lib.Library;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort.PortDef;
import com.hbm.tileentity.machine.storage.TileEntityBarrel;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.network.pipe_amat.uninos.AmatNet;
import com.ntmcursed.contents.network.pipe_amat.uninos.AmatNode;
import com.ntmcursed.interfaces.network.IAmatBarrelCleanup;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds {@link CursedConfig#enableBarrelSidePorts} enforcement and {@link AmatNet} passthrough/transceiver support
 * to {@link TileEntityBarrel} and its subclass {@link com.hbm.tileentity.machine.storage.TileEntityMachineFluidTank}.
 */
@Mixin(value = TileEntityBarrel.class, remap = false)
public abstract class MixinTileEntityBarrelExtra extends TileEntityMachineBase implements IFluidStandardTransceiverMK2, IAmatBarrelCleanup {

	@Shadow
	public FluidTank tank;

	@Shadow
	public short mode;

	@Shadow
	protected PortDef[] cachedPorts;

	@Shadow
	public abstract PortDef[] getPorts();

	@Shadow
	public abstract boolean canConnect(FluidType type, ForgeDirection dir);

	@Unique
	protected FluidType ntmcursed$lastTypeAmat;

	@Unique
	protected AmatNode ntmcursed$amat;

	public MixinTileEntityBarrelExtra(int scount) {
		super(scount);
	}

	@Inject(method = "getPorts", at = @At("HEAD"), cancellable = true, remap = false)
	private void ntmcursed$onGetPorts(CallbackInfoReturnable<PortDef[]> cir) {
		if (!CursedConfig.enableBarrelSidePorts && (Object) this.getBlockType() instanceof BlockFluidBarrel) {
			if (cachedPorts == null || (cachedPorts.length > 0 && cachedPorts[0].portConnections.length > 2)) {
				cachedPorts = new PortDef[]{
					PortDef.make(xCoord, yCoord, zCoord, Library.POS_Y, Library.NEG_Y)
				};
			}
			cir.setReturnValue(cachedPorts);
		}
	}

	@Inject(method = "canConnect", at = @At("HEAD"), cancellable = true, remap = false)
	private void ntmcursed$onCanConnect(FluidType type, ForgeDirection dir, CallbackInfoReturnable<Boolean> cir) {
		if (!CursedConfig.enableBarrelSidePorts && (Object) this.getBlockType() instanceof BlockFluidBarrel) {
			if (dir != ForgeDirection.UP && dir != ForgeDirection.DOWN && dir != ForgeDirection.UNKNOWN) {
				cir.setReturnValue(false);
			}
		}
	}

	@Unique
	protected AmatNode ntmcursed$createAmatNode(FluidType ft) {
		PortDef combined = PortDef.combine(this.getPorts());
		return new AmatNode(AmatNet.getProvider(ft), combined.portPositions).setConnections(combined.portConnections);
	}

	@Override
	public void ntmcursed$destroyAmatNode() {
		if (ntmcursed$amat != null && worldObj != null && !worldObj.isRemote) {
			UniNodespace.destroyNode(worldObj, ntmcursed$amat);
			ntmcursed$amat = null;
		}
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("TAIL"), remap = false)
	private void ntmcursed$onUpdateAmat(CallbackInfo ci) {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		FluidType ft = tank.getTankType();
		if (mode == 1) {
			PortDef combined = PortDef.combine(this.getPorts());
			if (ntmcursed$amat == null || ntmcursed$amat.expired || ft != ntmcursed$lastTypeAmat) {
				if (ntmcursed$amat != null) {
					UniNodespace.destroyNode(worldObj, ntmcursed$amat);
				}
				int checkX = combined.portPositions.length > 0 ? combined.portPositions[0].getX() : xCoord;
				int checkY = combined.portPositions.length > 0 ? combined.portPositions[0].getY() : yCoord;
				int checkZ = combined.portPositions.length > 0 ? combined.portPositions[0].getZ() : zCoord;
				GenNode existing = UniNodespace.getNode(worldObj, checkX, checkY, checkZ, AmatNet.getProvider(ft));
				if (existing instanceof AmatNode && !existing.expired && ft == ntmcursed$lastTypeAmat) {
					ntmcursed$amat = (AmatNode) existing;
				} else {
					ntmcursed$amat = new AmatNode(AmatNet.getProvider(ft), combined.portPositions).setConnections(combined.portConnections);
					UniNodespace.createNode(worldObj, ntmcursed$amat);
					ntmcursed$lastTypeAmat = ft;
				}
			}
			if (ntmcursed$amat != null && ntmcursed$amat.hasValidNet()) {
				ntmcursed$amat.net.addProvider(this);
				ntmcursed$amat.net.addReceiver(this);
			}
		} else {
			if (ntmcursed$amat != null) {
				UniNodespace.destroyNode(worldObj, ntmcursed$amat);
				ntmcursed$amat = null;
			}
			for (PortDef def : this.getPorts()) {
				for (DirPos dirPos : def.portConnections) {
					GenNode genNode = UniNodespace.getNode(worldObj, dirPos.getX(), dirPos.getY(), dirPos.getZ(), AmatNet.getProvider(ft));
					if (!(genNode instanceof AmatNode) || !genNode.hasValidNet()) {
						continue;
					}
					AmatNode dirNode = (AmatNode) genNode;
					if (mode == 2 && this.canConnect(ft, dirPos.getDir())) {
						dirNode.net.addProvider(this);
					} else {
						dirNode.net.removeProvider(this);
					}
					if (mode == 0 && this.canConnect(ft, dirPos.getDir())) {
						dirNode.net.addReceiver(this);
					} else {
						dirNode.net.removeReceiver(this);
					}
				}
			}
		}
	}
}
