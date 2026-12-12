package com.ntmcursed.contents.debug.render_test;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class DebugRenderTestBlock extends AddonBlockContainer {
	public DebugRenderTestBlock(Material m, String s) {
		super(m, s);
		this.setBlockTextureName(CursedAddon.MODID + ":missing");
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new DebugRenderTestTE();
	}

	@Override
	public int getRenderType() {
		return -1;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}
}
