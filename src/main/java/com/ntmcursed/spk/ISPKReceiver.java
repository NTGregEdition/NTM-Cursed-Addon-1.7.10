package com.ntmcursed.spk;

import com.hbm.uninos.UniNodespace;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public interface ISPKReceiver extends ISPKHandler {

	/** @return the energy that could not be absorbed */
	default long transferSPK(long power, boolean simulate) {
		if(power + this.getSPK() <= this.getMaxSPK()) {
			if(!simulate) this.setSPK(power + this.getSPK());
			return 0;
		}
		long capacity = this.getMaxSPK() - this.getSPK();
		long overshoot = power - capacity;
		if(!simulate) this.setSPK(this.getMaxSPK());
		return overshoot;
	}

	default boolean isInputPreferrable(ForgeDirection dir) {
		return true;
	}

	default long getSPKReceiverSpeed() {
		return this.getMaxSPK();
	}

	default void trySubscribeSPK(World world, int x, int y, int z, ForgeDirection dir) {

		TileEntity te = world.getTileEntity(x, y, z);

		if(te instanceof ISPKConductor) {
			if(!((ISPKConductor) te).canConnectSPK(dir.getOpposite())) return;

			SPKNode node = (SPKNode) UniNodespace.getNode(world, x, y, z, SPKNet.THE_NETWORK_PROVIDER);

			if(node != null && node.net != null) {
				node.net.addReceiver(this);
			}
		}
	}
}
