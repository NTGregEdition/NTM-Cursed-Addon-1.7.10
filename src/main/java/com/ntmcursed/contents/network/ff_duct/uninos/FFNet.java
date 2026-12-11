package com.ntmcursed.contents.network.ff_duct.uninos;

import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.NodeNet;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.network.FFNBT;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.passive.LeafiaPassiveServer;
import net.minecraftforge.fluids.FluidTank;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * UniNodespace network distributing Forge Fluids between {@link IFFProvider} and {@link IFFReceiver} tiles.
 */
public class FFNet extends NodeNet<IFFReceiver, IFFProvider, FFNode> {

	public static final INetworkProvider<FFNet> PROVIDER = new INetworkProvider<FFNet>() {
		@Override
		public FFNet provideNetwork() {
			return new FFNet();
		}

		@Override
		public GenNode<FFNet> provideNode(BlockPos... positions) {
			return new FFNode(positions);
		}
	};

	private final Map<IFFProvider, Set<FluidTank>> tankMap = new HashMap<IFFProvider, Set<FluidTank>>();
	public boolean scheduled = false;

	public void addTank(IFFProvider prov, FluidTank tank) {
		Set<FluidTank> tanks = tankMap.get(prov);
		if (tanks == null) {
			tanks = new HashSet<FluidTank>();
			tankMap.put(prov, tanks);
		}
		tanks.add(tank);
	}

	@Override
	public void update() {
		if (scheduled) {
			return;
		}
		LeafiaPassiveServer.queueFunction(new Runnable() {
			@Override
			public void run() {
				scheduled = false;
				if (providerEntries.isEmpty() || receiverEntries.isEmpty()) {
					tankMap.clear();
					return;
				}
				Iterator<IFFProvider> provIt = providerEntries.iterator();
				while (provIt.hasNext()) {
					IFFProvider prov = provIt.next();
					if (isBadLink(prov)) {
						provIt.remove();
						continue;
					}
					Set<FluidTank> tanks = tankMap.get(prov);
					if (tanks == null) {
						continue;
					}
					for (FluidTank tank : tanks) {
						if (tank == null || tank.getFluid() == null || tank.getFluidAmount() <= 0) {
							continue;
						}
						List<IFFReceiver> receivers = new ArrayList<IFFReceiver>();
						Iterator<IFFReceiver> recIt = receiverEntries.iterator();
						int totalDemand = 0;
						while (recIt.hasNext()) {
							IFFReceiver rec = recIt.next();
							if (isBadLink(rec)) {
								recIt.remove();
								continue;
							}
							if (rec.equals(prov)) {
								continue;
							}
							FluidTank receiving = rec.getCorrespondingTank(tank.getFluid());
							if (receiving == null || receiving.equals(tank)) {
								continue;
							}
							if (receiving.getFluid() != null && !receiving.getFluid().getFluid().equals(tank.getFluid().getFluid())) {
								continue;
							}
							if (FFNBT.areTagsCompatible(tank.getFluid(), receiving)) {
								int demand = receiving.getCapacity() - receiving.getFluidAmount();
								totalDemand += demand;
								if (demand > 0) {
									receivers.add(rec);
								}
							}
						}
						if (totalDemand <= 0) {
							continue;
						}
						int totalAmt = tank.getFluidAmount();
						for (IFFReceiver rec : receivers) {
							FluidTank receiving = rec.getCorrespondingTank(tank.getFluid());
							if (receiving == null) {
								continue;
							}
							int demand = receiving.getCapacity() - receiving.getFluidAmount();
							float ratio = demand / (float) totalDemand;
							int toTransfer = Math.min(demand, (int) Math.ceil(totalAmt * ratio));
							if (toTransfer > 0) {
								LeafiaUtil.fillFF(tank, receiving, toTransfer);
							}
						}
					}
				}
				tankMap.clear();
			}
		});
	}
}
