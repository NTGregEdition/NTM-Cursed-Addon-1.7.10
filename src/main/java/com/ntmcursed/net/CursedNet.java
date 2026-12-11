package com.ntmcursed.net;

import com.ntmcursed.CursedAddon;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class CursedNet {

	public static SimpleNetworkWrapper wrapper;

	private CursedNet() { }

	public static void register() {
		wrapper = NetworkRegistry.INSTANCE.newSimpleChannel(CursedAddon.MODID);
		wrapper.registerMessage(FxPacket.Handler.class, FxPacket.class, 0, Side.CLIENT);
	}
}
