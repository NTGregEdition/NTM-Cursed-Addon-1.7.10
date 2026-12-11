package com.ntmcursed.dev.blocks.blockbase;

import com.hbm.blocks.BlockDummyable;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.dev.math.FiaMatrix;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public abstract class AddonBlockDummyable extends BlockDummyable {
	public AddonBlockDummyable(Material materialIn, String s) {
		super(materialIn);
		this.setBlockName(s);
	}

	@Nullable
	public FiaMatrix getRotationMat(World world, BlockPos pos) {
		if (world.getBlock(pos.getX(), pos.getY(), pos.getZ()) != this)
			return null;
		int meta = world.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ());
		if (meta < 12) return null;
		switch (meta) {
			case 12: return new FiaMatrix().rotateY(180);
			case 14: return new FiaMatrix().rotateY(270);
			case 13: return new FiaMatrix().rotateY(0);
			case 15: return new FiaMatrix().rotateY(90);
			default: return null;
		}
	}

	public void makeExtra(World world, BlockPos pos) {
		makeExtra(world, pos.getX(), pos.getY(), pos.getZ());
	}

	@Override
	public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	public abstract int[] getDimensions();
}
