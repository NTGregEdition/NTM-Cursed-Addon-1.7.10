package com.ntmcursed.spk;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.hbm.uninos.NodeNet;
import com.hbm.uninos.UniNodespace;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public interface ISPKProvider extends ISPKHandler {

	/** Uses up power; make sure it is not more than the current power. */
	default void setTransferredSpk(long power) {
		this.setSPK(this.getSPK() - power);
	}

	default long getSPKProviderSpeed() {
		return this.getMaxSPK();
	}

	long getSendable();

	/** Provides SPK to the cable network or receiver at the given position, dir pointing from this provider to it. */
	default void tryProvideSPK(World world, int x, int y, int z, ForgeDirection dir) {

		TileEntity targetTE = world.getTileEntity(x, y, z);

		if(targetTE == null) return;

		ForgeDirection dirOpposite = dir.getOpposite();
		if(targetTE instanceof ISPKConductor) {
			if(((ISPKConductor) targetTE).canConnectSPK(dirOpposite)) {
				SPKNode node = (SPKNode) UniNodespace.getNode(world, x, y, z, SPKNet.THE_NETWORK_PROVIDER);
				if(node != null && node.net != null) {

					List<ISPKReceiver> receivers = new ArrayList<ISPKReceiver>();
					List<Long> wants = new ArrayList<Long>();
					long totalDemand = 0;

					Iterator<ISPKReceiver> recIt = node.net.receiverEntries.iterator();
					while(recIt.hasNext()) {
						ISPKReceiver rec = recIt.next();

						if(NodeNet.isBadLink(rec)) {
							recIt.remove();
							continue;
						}

						long need = Math.min(rec.getMaxSPK() - rec.getSPK(), rec.getSPKReceiverSpeed());
						if(need > 0) {
							receivers.add(rec);
							wants.add(need);
							totalDemand = totalDemand > Long.MAX_VALUE - need ? Long.MAX_VALUE : totalDemand + need;
						}
					}
					if(totalDemand <= 0) return;

					long powerAvailable = Math.min(this.getSendable(), this.getSPKProviderSpeed());
					final long toTransfer = Math.min(powerAvailable, totalDemand);
					long energyUsed = 0L;

					for(int i = 0; i < receivers.size(); i++) {
						long want = wants.get(i);
						long toSend = (long) Math.max(((double) toTransfer) * ((double) want / (double) totalDemand), 0D);

						long leftoverFromRecv = receivers.get(i).transferSPK(toSend, false);
						energyUsed += (toSend - leftoverFromRecv);
					}
					this.setTransferredSpk(energyUsed);

					return;
				}
			}
		}

		if(targetTE instanceof ISPKReceiver && targetTE != this) {
			ISPKReceiver rec = (ISPKReceiver) targetTE;
			if(rec.canConnectSPK(dirOpposite) && rec.isInputPreferrable(dirOpposite)) {
				long canProvide = Math.min(this.getSendable(), this.getSPKProviderSpeed());
				long canReceive = Math.min(rec.getMaxSPK() - rec.getSPK(), rec.getSPKReceiverSpeed());
				long toTransfer = Math.min(canProvide, canReceive);

				if(toTransfer > 0L) {
					long rejected = rec.transferSPK(toTransfer, false);
					long accepted = toTransfer - rejected;
					if(accepted > 0L) {
						this.setTransferredSpk(accepted);
					}
				}
			}
		}
	}
}
