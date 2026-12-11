package com.ntmcursed.spk;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class SPKCableBlock extends BlockContainer {

	public SPKCableBlock(Material material) {
		super(material);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new SPKCableTE();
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
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {

		boolean pX = world.getTileEntity(x + 1, y, z) instanceof ISPKConnector;
		boolean nX = world.getTileEntity(x - 1, y, z) instanceof ISPKConnector;
		boolean pY = world.getTileEntity(x, y + 1, z) instanceof ISPKConnector;
		boolean nY = world.getTileEntity(x, y - 1, z) instanceof ISPKConnector;
		boolean pZ = world.getTileEntity(x, y, z + 1) instanceof ISPKConnector;
		boolean nZ = world.getTileEntity(x, y, z - 1) instanceof ISPKConnector;

		float min = 0.0625F * 5.5F;
		float max = 0.0625F * 10.5F;

		this.setBlockBounds(nX ? 0F : min, nY ? 0F : min, nZ ? 0F : min, pX ? 1F : max, pY ? 1F : max, pZ ? 1F : max);
	}
}
