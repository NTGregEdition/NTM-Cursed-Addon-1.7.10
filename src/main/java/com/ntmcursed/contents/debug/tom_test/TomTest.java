package com.ntmcursed.contents.debug.tom_test;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class TomTest extends AddonBlockBase {
	public TomTest(Material m, String s) {
		super(m, s);
		this.setBlockTextureName(CursedAddon.MODID + ":missing");
	}

	@Override
	public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer playerIn, int side, float hitX, float hitY, float hitZ) {
		if (!worldIn.isRemote) {
			worldIn.setBlockToAir(x, y, z);
		}
		return true;
	}
}
