package com.ntmcursed.contents.network.fluid.valves;

import com.ntmcursed.contents.network.fluid.FluidDuctEquipmentBase;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class FluidDuctValveRS extends FluidDuctEquipmentBase {

	public FluidDuctValveRS(Material materialIn, String s) {
		super(materialIn, s);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new FluidDuctValveTE();
	}

	@Override
	public boolean canConnectRedstone(IBlockAccess world, int x, int y, int z, int side) {
		return true;
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		super.onBlockAdded(world, x, y, z);
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof FluidDuctValveTE) {
				((FluidDuctValveTE) te).open = world.isBlockIndirectlyGettingPowered(x, y, z);
			}
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighborBlock) {
		super.onNeighborBlockChange(world, x, y, z, neighborBlock);
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof FluidDuctValveTE) {
				FluidDuctValveTE valve = (FluidDuctValveTE) te;
				valve.open = world.isBlockIndirectlyGettingPowered(x, y, z);
				valve.markDirty();
			}
		}
	}
}
