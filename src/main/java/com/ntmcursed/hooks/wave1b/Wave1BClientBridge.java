package com.ntmcursed.hooks.wave1b;

import com.ntmcursed.sound.LCEAudioWrapper;
import net.minecraft.world.World;

public final class Wave1BClientBridge {

	public interface IWave1BClientHook {
		LCEAudioWrapper createStartStopLoop(World world, String loop, String start, String stop, float x, float y, float z, float vol, float pitch);
		void spawnArcWelderParticles(World world, int x, int y, int z, int meta);
		void spawnSolderingParticles(World world, int x, int y, int z, int meta);
		void renderChemDestroyed();
	}

	private static final class NoopClientHook implements IWave1BClientHook {
		@Override
		public LCEAudioWrapper createStartStopLoop(World world, String loop, String start, String stop, float x, float y, float z, float vol, float pitch) {
			return new LCEAudioWrapper();
		}

		@Override
		public void spawnArcWelderParticles(World world, int x, int y, int z, int meta) {
		}

		@Override
		public void spawnSolderingParticles(World world, int x, int y, int z, int meta) {
		}

		@Override
		public void renderChemDestroyed() {
		}
	}

	public static IWave1BClientHook INSTANCE = new NoopClientHook();

	private Wave1BClientBridge() {
	}
}
