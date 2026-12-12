package com.ntmcursed.contents.machines.reactors.rbmk.debris;

import com.hbm.blocks.machine.rbmk.RBMKDebris;
import com.hbm.main.MainRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class RBMKDebrisSmoke extends RBMKDebris implements ITileEntityProvider {

	public RBMKDebrisSmoke(String name) {
		super();
		this.isBlockContainer = true;
		this.setBlockName(name);
		this.setBlockTextureName("hbm:rbmk/rbmk_debris");
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(50.0F);
		this.setResistance(60000000000.0F);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new RBMKDebrisSmokeTE();
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		super.breakBlock(world, x, y, z, block, meta);
		world.removeTileEntity(x, y, z);
	}
}
