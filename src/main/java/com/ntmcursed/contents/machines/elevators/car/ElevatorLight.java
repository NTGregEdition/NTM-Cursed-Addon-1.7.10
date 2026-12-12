package com.ntmcursed.contents.machines.elevators.car;

import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class ElevatorLight extends AddonBlockBase {
	public ElevatorLight(Material m, String s) {
		super(m, s);
		setBlockTextureName("glass");
		setLightLevel(1.0F);
		setCreativeTab(null);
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
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public boolean canCollideCheck(int meta, boolean hitIfLiquid) {
		return false;
	}

	@Override
	public boolean isCollidable() {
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
	public boolean isBlockNormalCube() {
		return false;
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		return true;
	}
}
