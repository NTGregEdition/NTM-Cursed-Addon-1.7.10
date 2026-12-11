package com.ntmcursed.contents.machines.elevators;

import com.hbm.main.MainRegistry;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class EvBuffer extends AddonBlockDummyable {
	public EvBuffer(Material materialIn, String s) {
		super(materialIn, s);
		setBlockTextureName("hbm:block_steel");
		setCreativeTab(MainRegistry.machineTab);
	}

	@Override
	public int[] getDimensions() {
		return new int[]{2, 0, 0, 0, 0, 0};
	}

	@Override
	public int getOffset() {
		return 0;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		if (meta >= 12) return new EvBufferTE();
		return null;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		this.setBlockBounds(0.2F, 0.0F, 0.2F, 0.8F, 1.0F, 0.8F);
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
}
