package com.ntmcursed.shit;

import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import java.util.Random;

public class BlockFallingLeafia extends BlockFallingBase {

	public BlockFallingLeafia(Material m, String s, SoundType type) {
		super(m, s, type);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if (!world.isRemote) {
			this.checkFallable(world, x, y, z);
		}
	}

	public void blockLanded(World world, BlockPos pos, Block block, int meta, Bruh entity, Random rand) {
	}

	public boolean spaceBelow(World world, int x, int y, int z) {
		return world.isAirBlock(x, y - 1, z);
	}

	public boolean spaceBelow(World world, BlockPos pos) {
		return spaceBelow(world, pos.getX(), pos.getY(), pos.getZ());
	}

	public boolean shouldFall(World world, int x, int y, int z) {
		return this.spaceBelow(world, x, y, z) || func_149831_e(world, x, y - 1, z);
	}

	public boolean shouldFall(World world, BlockPos pos) {
		return shouldFall(world, pos.getX(), pos.getY(), pos.getZ());
	}

	public void checkFallable(World world, BlockPos pos) {
		checkFallable(world, pos.getX(), pos.getY(), pos.getZ());
	}

	public void checkFallable(World world, int x, int y, int z) {
		if (this.shouldFall(world, x, y, z) && y >= 0) {
			byte range = 32;
			if (!fallInstantly && world.checkChunksExist(x - range, y - range, z - range, x + range, y + range, z + range)) {
				if (!world.isRemote) {
					Bruh entityfallingblock = new Bruh(
						world,
						(double) x + 0.5D,
						(double) y + 0.5D,
						(double) z + 0.5D,
						this,
						world.getBlockMetadata(x, y, z)
					);
					this.func_149829_a(entityfallingblock);
					world.spawnEntityInWorld(entityfallingblock);
				}
			} else {
				Block block = world.getBlock(x, y, z);
				int meta = world.getBlockMetadata(x, y, z);
				world.setBlockToAir(x, y, z);
				int curY = y;
				while (curY > 0 && (world.isAirBlock(x, curY - 1, z) || func_149831_e(world, x, curY - 1, z))) {
					curY--;
				}
				if (curY > 0) {
					world.setBlock(x, curY, z, block, meta, 3);
				}
			}
		}
	}
}
