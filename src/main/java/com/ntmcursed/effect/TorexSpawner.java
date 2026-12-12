package com.ntmcursed.effect;

import com.hbm.entity.effect.EntityNukeTorex;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.effects.torex.LCETorex;
import net.minecraft.world.World;

/**
 * Compatibility facade for spawning Torex clouds in 1.7.10 without registering duplicate Torex network packets
 * (already handled by {@link LCETorex.TorexPacket} ID 8 and {@link LCETorex.TorexFinishPacket} ID 9).
 */
public final class TorexSpawner {

	private TorexSpawner() { }

	public static void spawnTorex(World world, LCETorex torex) {
		if (world == null || torex == null) return;
		LCETorex.spawnTorex(world, torex);
	}

	public static void spawnTorex(World world, EntityNukeTorex torex) {
		if (world == null || torex == null) return;
		if (CursedConfig.useLeafiaTorex) {
			float scale = (float) Math.max(0.25D, torex.getScale()) * 100.0F;
			int type = torex.getDataWatcher().getWatchableObjectInt(11);
			if (type == 1) {
				LCETorex.statFacBale(world, torex.posX, torex.posY, torex.posZ, scale);
			} else {
				LCETorex.statFac(world, torex.posX, torex.posY, torex.posZ, scale);
			}
		} else {
			world.weatherEffects.add(torex);
		}
	}
}
