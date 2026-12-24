package com.ntmcursed.net;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class CursedNet {

	public static SimpleNetworkWrapper wrapper;

	private CursedNet() { }

	public static void register() {
		wrapper = NetworkRegistry.INSTANCE.newSimpleChannel(CursedAddon.MODID);
		wrapper.registerMessage(FxPacket.Handler.class, FxPacket.class, 0, Side.CLIENT);
		wrapper.registerMessage(LeafiaPacket.Handler.class, LeafiaPacket.class, 1, Side.CLIENT);
		wrapper.registerMessage(LeafiaPacket.Handler.class, LeafiaPacket.class, 2, Side.SERVER);
		wrapper.registerMessage(LeafiaCustomPacket.Handler.class, LeafiaCustomPacket.class, 3, Side.CLIENT);
		wrapper.registerMessage(LeafiaCustomPacket.Handler.class, LeafiaCustomPacket.class, 4, Side.SERVER);
		wrapper.registerMessage(com.ntmcursed.controlpanel.ControlPanelUpdatePacket.Handler.class, com.ntmcursed.controlpanel.ControlPanelUpdatePacket.class, 5, Side.CLIENT);
		wrapper.registerMessage(LeafiaParticlePacket.Handler.class, LeafiaParticlePacket.class, 6, Side.CLIENT);
		wrapper.registerMessage(ShakecamPacket.Handler.class, ShakecamPacket.class, 7, Side.CLIENT);
		wrapper.registerMessage(WorldGlobalSyncPacket.Handler.class, WorldGlobalSyncPacket.class, WorldGlobalSyncPacket.PACKET_ID, Side.CLIENT);
	}
}
