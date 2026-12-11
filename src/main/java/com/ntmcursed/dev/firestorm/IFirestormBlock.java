package com.ntmcursed.dev.firestorm;

import com.hbm.blocks.BlockDummyable;
import com.ntmcursed.CursedConfig;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public interface IFirestormBlock {
	static void ignite(World world, int x, int y, int z) {
		if (!CursedConfig.enableFirestorm) return;
		Block block = world.getBlock(x, y, z);
		if (block instanceof IFirestormBlock) {
			IFirestormBlock firestormBlock = (IFirestormBlock) block;
			if (firestormBlock.canCatchFire(world, x, y, z))
				firestormBlock.catchFire(world, x, y, z);
		}
	}

	default void catchFire(World world, int x, int y, int z) {
		int[] core = resolveCore(world, x, y, z);
		if (core == null) return;
		TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
		if (te instanceof IFirestormTE)
			((IFirestormTE) te).catchFire();
	}

	default boolean canCatchFire(World world, int x, int y, int z) {
		int[] core = resolveCore(world, x, y, z);
		if (core == null) return false;
		TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
		if (te instanceof IFirestormTE)
			return ((IFirestormTE) te).canCatchFire();
		return false;
	}

	default boolean isDestroyed(World world, int x, int y, int z) {
		int[] core = resolveCore(world, x, y, z);
		if (core == null) return false;
		TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
		if (te instanceof IFirestormTE)
			return ((IFirestormTE) te).isDestroyed();
		return false;
	}

	default int[] resolveCore(World world, int x, int y, int z) {
		if (this instanceof BlockDummyable) {
			return ((BlockDummyable) this).findCore(world, x, y, z);
		}
		return new int[]{x, y, z};
	}
}
