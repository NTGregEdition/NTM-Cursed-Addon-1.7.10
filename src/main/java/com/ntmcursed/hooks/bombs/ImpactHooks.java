package com.ntmcursed.hooks.bombs;

import com.ntmcursed.database.ImpactSeismic;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public final class ImpactHooks {
	private ImpactHooks() {
	}

	public static void onChunkImpactEffects(Chunk chunk) {
		if (chunk == null) return;
		World world = chunk.worldObj;
		if (world == null || world.isRemote) return;
		int baseX = chunk.xPosition << 4;
		int baseZ = chunk.zPosition << 4;
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				for (int y = 0; y < 256; y++) {
					Block block = chunk.getBlock(x, y, z);
					ImpactSeismic.tryCollapseBlock(world, baseX + x, y, baseZ + z, block);
				}
			}
		}
	}
}
