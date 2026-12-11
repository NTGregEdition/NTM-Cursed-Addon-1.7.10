package com.ntmcursed.contents.network.pipe_amat.uninos;

import api.hbm.energymk2.IEnergyReceiverMK2.ConnectionPriority;
import api.hbm.fluidmk2.IFluidProviderMK2;
import api.hbm.fluidmk2.IFluidReceiverMK2;
import api.hbm.fluidmk2.IFluidUserMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Amat;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.NodeNet;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.fluids.traits.FT_Magnetic;
import net.minecraft.tileentity.TileEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Electromagnetic fluid duct network requiring active power to contain magnetic/antimatter fluids. */
public class AmatNet extends NodeNet<IFluidReceiverMK2, IFluidProviderMK2, AmatNode> {

	public static long consumption = 1000L / 20L;
	public static long maxPower = consumption * 20L;
	public long power = maxPower;
	public static final Map<Integer, INetworkProvider<AmatNet>> PROVIDERS = new HashMap<Integer, INetworkProvider<AmatNet>>();

	public static INetworkProvider<AmatNet> getProvider(final FluidType type) {
		int id = type.getID();
		if (PROVIDERS.containsKey(id)) {
			return PROVIDERS.get(id);
		}
		INetworkProvider<AmatNet> provider = new INetworkProvider<AmatNet>() {
			@Override
			public AmatNet provideNetwork() {
				return new AmatNet(type);
			}

			@Override
			public GenNode<AmatNet> provideNode(BlockPos... positions) {
				return new AmatNode(this, positions);
			}
		};
		PROVIDERS.put(id, provider);
		return provider;
	}

	private boolean isConnectedToAnywhere(IFluidProviderMK2 provider) {
		for (IFluidReceiverMK2 rec : receiverEntries) {
			if (rec != provider) {
				return true;
			}
		}
		return false;
	}

	public boolean checkExplode(IFluidProviderMK2 provider) {
		if (!type.hasTrait(FT_Amat.class)) {
			if (power <= 0L || !type.hasTrait(FT_Magnetic.class)) {
				return true;
			}
		}
		if (!isConnectedToAnywhere(provider)) {
			return false;
		}
		if (power > 0L && type.hasTrait(FT_Magnetic.class)) {
			return false;
		}
		if (provider instanceof TileEntity) {
			return true;
		}
		return false;
	}

	public long fluidTracker = 0L;
	protected FluidType type;

	public long[] fluidAvailable = new long[IFluidUserMK2.HIGHEST_VALID_PRESSURE + 1];
	@SuppressWarnings("unchecked")
	public List<Pair<IFluidProviderMK2, Long>>[] providers = new ArrayList[IFluidUserMK2.HIGHEST_VALID_PRESSURE + 1];
	public long[][] fluidDemand = new long[IFluidUserMK2.HIGHEST_VALID_PRESSURE + 1][ConnectionPriority.values().length];
	@SuppressWarnings("unchecked")
	public List<Pair<IFluidReceiverMK2, Long>>[][] receivers = new ArrayList[IFluidUserMK2.HIGHEST_VALID_PRESSURE + 1][ConnectionPriority.values().length];
	public long[] transfered = new long[IFluidUserMK2.HIGHEST_VALID_PRESSURE + 1];

	public AmatNet(FluidType type) {
		this.type = type;
		for (int i = 0; i < IFluidUserMK2.HIGHEST_VALID_PRESSURE + 1; i++) {
			providers[i] = new ArrayList<Pair<IFluidProviderMK2, Long>>();
			for (int j = 0; j < ConnectionPriority.values().length; j++) {
				receivers[i][j] = new ArrayList<Pair<IFluidReceiverMK2, Long>>();
			}
		}
	}

	@Override
	public void resetTrackers() {
		this.fluidTracker = 0L;
	}

	@Override
	public void update() {
		power = Math.max(power - consumption, 0L);

		if (providerEntries.isEmpty()) {
			return;
		}
		if (receiverEntries.isEmpty()) {
			return;
		}

		setupFluidProviders();
		setupFluidReceivers();
		transferFluid();
		cleanUp();
	}

	public void setupFluidProviders() {
		Iterator<IFluidProviderMK2> iterator = providerEntries.iterator();
		while (iterator.hasNext()) {
			IFluidProviderMK2 provider = iterator.next();
			if (isBadLink(provider) || checkExplode(provider)) {
				iterator.remove();
				continue;
			}
			int[] pressureRange = provider.getProvidingPressureRange(type);
			for (int p = pressureRange[0]; p <= pressureRange[1]; p++) {
				long available = Math.min(provider.getFluidAvailable(type, p), provider.getProviderSpeed(type, p));
				providers[p].add(new Pair<IFluidProviderMK2, Long>(provider, Long.valueOf(available)));
				fluidAvailable[p] += available;
			}
		}
	}

	public void setupFluidReceivers() {
		Iterator<IFluidReceiverMK2> iterator = receiverEntries.iterator();
		while (iterator.hasNext()) {
			IFluidReceiverMK2 receiver = iterator.next();
			if (isBadLink(receiver)) {
				iterator.remove();
				continue;
			}
			int[] pressureRange = receiver.getReceivingPressureRange(type);
			for (int p = pressureRange[0]; p <= pressureRange[1]; p++) {
				long required = Math.min(receiver.getDemand(type, p), receiver.getReceiverSpeed(type, p));
				int priority = receiver.getFluidPriority().ordinal();
				receivers[p][priority].add(new Pair<IFluidReceiverMK2, Long>(receiver, Long.valueOf(required)));
				fluidDemand[p][priority] += required;
			}
		}
	}

	public void transferFluid() {
		long[] received = new long[IFluidUserMK2.HIGHEST_VALID_PRESSURE + 1];
		long[] notAccountedFor = new long[IFluidUserMK2.HIGHEST_VALID_PRESSURE + 1];

		for (int p = 0; p <= IFluidUserMK2.HIGHEST_VALID_PRESSURE; p++) {
			long totalAvailable = fluidAvailable[p];
			for (int i = ConnectionPriority.values().length - 1; i >= 0; i--) {
				long toTransfer = Math.min(fluidDemand[p][i], totalAvailable);
				if (toTransfer <= 0L) {
					continue;
				}
				long priorityDemand = fluidDemand[p][i];
				for (Pair<IFluidReceiverMK2, Long> entry : receivers[p][i]) {
					double weight = (double) entry.getValue().longValue() / (double) priorityDemand;
					long toSend = (long) Math.max(toTransfer * weight, 0.0D);
					toSend -= entry.getKey().transferFluid(type, p, toSend);
					received[p] += toSend;
					fluidTracker += toSend;
				}
				totalAvailable -= received[p];
			}
			notAccountedFor[p] = received[p];
		}

		for (int p = 0; p <= IFluidUserMK2.HIGHEST_VALID_PRESSURE; p++) {
			for (Pair<IFluidProviderMK2, Long> entry : providers[p]) {
				double weight = fluidAvailable[p] > 0 ? (double) entry.getValue().longValue() / (double) fluidAvailable[p] : 0.0D;
				long toUse = (long) Math.max(received[p] * weight, 0.0D);
				entry.getKey().useUpFluid(type, p, toUse);
				notAccountedFor[p] -= toUse;
			}
		}

		for (int p = 0; p <= IFluidUserMK2.HIGHEST_VALID_PRESSURE; p++) {
			int iterationsLeft = 100;
			while (iterationsLeft > 0 && notAccountedFor[p] > 0L && !providers[p].isEmpty()) {
				iterationsLeft--;
				Pair<IFluidProviderMK2, Long> selected = providers[p].get(rand.nextInt(providers[p].size()));
				IFluidProviderMK2 scapegoat = selected.getKey();
				long toUse = Math.min(notAccountedFor[p], scapegoat.getFluidAvailable(type, p));
				scapegoat.useUpFluid(type, p, toUse);
				notAccountedFor[p] -= toUse;
			}
		}
	}

	public void cleanUp() {
		for (int i = 0; i < IFluidUserMK2.HIGHEST_VALID_PRESSURE + 1; i++) {
			fluidAvailable[i] = 0L;
			providers[i].clear();
			transfered[i] = 0L;
			for (int j = 0; j < ConnectionPriority.values().length; j++) {
				fluidDemand[i][j] = 0L;
				receivers[i][j].clear();
			}
		}
	}
}
