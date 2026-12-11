package com.ntmcursed.contents.machines.reactors.pwr;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Decouples PWR core simulation/meltdown logic from wreckage blocks and debris entities
 * owned by Worker 2C ({@code pwr/blocks/wreckage/*} and {@code pwr/debris/*}).
 */
public interface IPWRWreckBridge {

	enum WreckErosion {
		NONE,
		SLIGHT,
		NORMAL,
		RUBBLE
	}

	/**
	 * Places a wreckage block ({@code wreck_metal} or {@code wreck_stone}) and configures its TE.
	 */
	void createWreck(World world, int x, int y, int z, boolean metal, int faceOrdinal, Block originalBlock, int originalMeta, WreckErosion erosion, int scorchHeat);

	/**
	 * Creates a flying PWR debris entity (without spawning it yet so callers can defer spawning).
	 */
	@Nullable
	Entity createDebris(World world, double x, double y, double z, Block block, int meta, double motionX, double motionY, double motionZ);
}
