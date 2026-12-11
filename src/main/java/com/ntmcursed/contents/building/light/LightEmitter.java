package com.ntmcursed.contents.building.light;

import com.ntmcursed.init.Wave1ERegistrar;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class LightEmitter extends BlockAir {

	public static final int LIGHT_RANGE = 8;

	public LightEmitter(String name) {
		this.setLightLevel(1.0F);
		this.setBlockName(name);
		this.setCreativeTab(null);
	}

	public void update(World world, int x, int y, int z) {
		int curY = y;
		boolean invalid = true;
		for (int i = 0; i < LIGHT_RANGE; i++) {
			curY++;
			Block b = world.getBlock(x, curY, z);
			if (b instanceof LightBlock) {
				LightBlock light = (LightBlock) b;
				int[] core = light.findCore(world, x, curY, z);
				if (core != null && world.getBlock(core[0], core[1], core[2]) == Wave1ERegistrar.lightLit) {
					invalid = false;
				}
				break;
			}
		}
		if (invalid && world.getBlock(x, y, z) == this) {
			world.setBlock(x, y, z, Blocks.air, 0, 2);
		}
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		super.onBlockAdded(world, x, y, z);
		if (!world.isRemote) {
			update(world, x, y, z);
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		super.onNeighborBlockChange(world, x, y, z, neighbor);
		if (!world.isRemote) {
			update(world, x, y, z);
		}
	}

	@Override
	public int getRenderType() {
		return -1;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean canCollideCheck(int meta, boolean hitIfLiquid) {
		return false;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return null;
	}

	@Override
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
		return false;
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		return true;
	}
}
