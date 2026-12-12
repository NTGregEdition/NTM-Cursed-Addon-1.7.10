package com.ntmcursed.contents.network.ff_duct.uninos;

import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.network.FFNBT;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

/**
 * Forge Fluid network provider capable of pushing fluid into {@link FFNet} conductors or adjacent {@link IFFReceiver}s.
 */
public interface IFFProvider extends IFFHandler {

	default void tryProvide(FluidTank sending, World world, BlockPos pos, ForgeDirection dir) {
		if (world.isRemote) {
			throw new LeafiaDevFlaw("tryProvide called on remote client world");
		}
		if (sending == null || sending.getFluid() == null) {
			return;
		}
		if (!this.canConnect(sending.getFluid(), dir)) {
			return;
		}
		TileEntity rawTE = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (rawTE == null) {
			return;
		}
		TileEntity targetTE = rawTE instanceof TileEntityProxyBase ? ((TileEntityProxyBase) rawTE).getTE() : rawTE;
		ForgeDirection dirOpposite = dir.getOpposite();
		if (targetTE instanceof IFFConductor) {
			IFFConductor conductor = (IFFConductor) targetTE;
			if (conductor.canConnect(sending.getFluid(), dirOpposite)) {
				GenNode genNode = UniNodespace.getNode(world, pos.getX(), pos.getY(), pos.getZ(), FFNet.PROVIDER);
				if (genNode instanceof FFNode) {
					FFNode node = (FFNode) genNode;
					if (node.net != null) {
						node.net.addTank(this, sending);
						node.net.addProvider(this);
					}
				}
			}
		}
		if (targetTE instanceof IFFReceiver && targetTE != this) {
			IFFReceiver rec = (IFFReceiver) targetTE;
			if (rec.canConnect(sending.getFluid(), dirOpposite)) {
				FluidTank receiving = rec.getCorrespondingTank(sending.getFluid());
				if (receiving != null && FFNBT.areTagsCompatible(sending.getFluid(), receiving)) {
					int demand = receiving.getCapacity() - receiving.getFluidAmount();
					int toTransfer = Math.min(demand, sending.getFluidAmount());
					if (toTransfer > 0) {
						int sent = LeafiaUtil.fillFF(sending, receiving, toTransfer);
						if (sent != toTransfer) {
							throw new LeafiaDevFlaw("prov: confirmed transfer amount (" + toTransfer + "mB) and actual amount transferred (" + sent + "mB) doesn't match");
						}
					}
				}
			}
		}
	}

	/**
	 * Returns the sending tank for the supplied fluid stack.
	 */
	FluidTank getSendingTank(FluidStack stack);
}
