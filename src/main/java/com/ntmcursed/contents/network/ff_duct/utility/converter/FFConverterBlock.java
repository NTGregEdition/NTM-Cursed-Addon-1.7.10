package com.ntmcursed.contents.network.ff_duct.utility.converter;

import com.hbm.main.MainRegistry;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityBase;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Block converting HBM FluidNetMK2 fluids into Forge Fluids for {@link com.ntmcursed.contents.network.ff_duct.uninos.FFNet}.
 */
public class FFConverterBlock extends FFDuctUtilityBase {

	public FFConverterBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setCreativeTab(MainRegistry.templateTab);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new FFConverterTE();
	}
}
