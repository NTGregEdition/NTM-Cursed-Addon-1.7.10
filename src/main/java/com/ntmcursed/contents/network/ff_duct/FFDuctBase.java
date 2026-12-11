package com.ntmcursed.contents.network.ff_duct;

import com.hbm.blocks.network.FluidDuctBase;
import com.hbm.blocks.network.IBlockFluidDuct;
import com.hbm.inventory.fluid.FluidType;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Shared base block for Forge Fluid ducts.
 */
public class FFDuctBase extends BlockContainer implements IBlockFluidDuct {

	public FFDuctBase(Material materialIn) {
		super(materialIn);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new FFDuctTE();
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		return FluidDuctBase.handleActivation(world, x, y, z, player, this);
	}

	@Override
	public void changeTypeRecursively(World world, int x, int y, int z, FluidType type, FluidType newType, int loops) {
		if (loops <= 0) {
			return;
		}
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof FFDuctTE) {
			FFDuctTE duct = (FFDuctTE) te;
			if (duct.getType() == type && duct.getType() != newType) {
				duct.setType(newType);
				for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
					changeTypeRecursively(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, type, newType, loops - 1);
				}
			}
		}
	}
}
