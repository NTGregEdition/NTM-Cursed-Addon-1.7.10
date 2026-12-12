package com.ntmcursed.contents.machines.elevators;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Common-safe client bridge implemented by {@code Wave3ElevatorClient} on the client side.
 * Keeps common elevator classes completely decoupled from client-only Minecraft classes.
 */
public interface ElevatorClientHooks {
	EntityPlayer getClientPlayer();

	void openRadioUI();

	void handleRadioSync(int upOrdinal, int downOrdinal, int idleOrdinal);

	Object startLoopingMusic(World world, String loopSound, String endSound, float x, float y, float z);

	void updateMusicPosition(Object wrapper, float x, float y, float z);

	void stopMusic(Object wrapper);
}
