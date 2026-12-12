package com.ntmcursed.contents.debug.blackhole_test;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class DebugBHBlock extends AddonBlockContainer {
	public DebugBHBlock(Material m, String s) {
		super(m, s);
		this.setBlockTextureName(CursedAddon.MODID + ":missing");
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
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new DebugBHTE();
	}
}
