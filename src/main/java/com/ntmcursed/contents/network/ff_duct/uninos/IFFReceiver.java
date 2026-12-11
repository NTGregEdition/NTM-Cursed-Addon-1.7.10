package com.ntmcursed.contents.network.ff_duct.uninos;

import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

/**
 * Forge Fluid network receiver subscribing to adjacent {@link FFNet} conductors.
 */
public interface IFFReceiver extends IFFHandler {

	default void trySubscribe(FluidTank tank, FluidStack defaultStack, World world, BlockPos pos, ForgeDirection dir) {
		if (world.isRemote) {
			throw new LeafiaDevFlaw("trySubscribe called on remote client world");
		}
		FluidStack stack = tank.getFluid() == null ? defaultStack : tank.getFluid();
		if (!this.canConnect(stack, dir)) {
			return;
		}
		TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (te instanceof TileEntityProxyBase) {
			te = ((TileEntityProxyBase) te).getTE();
		}
		if (te instanceof IFFConductor) {
			IFFConductor conductor = (IFFConductor) te;
			if (!conductor.canConnect(stack, dir.getOpposite())) {
				return;
			}
			GenNode genNode = UniNodespace.getNode(world, pos.getX(), pos.getY(), pos.getZ(), FFNet.PROVIDER);
			if (genNode instanceof FFNode) {
				FFNode node = (FFNode) genNode;
				if (node.net != null) {
					node.net.addReceiver(this);
				}
			}
		}
	}

	/**
	 * Returns the target tank matching the incoming fluid stack.
	 */
	FluidTank getCorrespondingTank(FluidStack stack);
}
