package com.ntmcursed.passive;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class CursedTickHandler {
	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.START) {
			LeafiaPassiveServer.priorTick();
		} else if (event.phase == TickEvent.Phase.END) {
			LeafiaPassiveServer.onTick();
		}
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		if (event.world == null || event.world.isRemote) return;
		if (event.phase == TickEvent.Phase.START) {
			LeafiaPassiveServer.priorTickWorld(event.world);
		} else if (event.phase == TickEvent.Phase.END) {
			LeafiaPassiveServer.onTickWorld(event.world);
		}
	}
}
