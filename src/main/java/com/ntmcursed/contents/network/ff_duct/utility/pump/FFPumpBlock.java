package com.ntmcursed.contents.network.ff_duct.utility.pump;

import com.hbm.main.MainRegistry;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityBase;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Directional Forge Fluid pump block bridging FF ducts and Forge {@link net.minecraftforge.fluids.IFluidHandler} inventories.
 */
public class FFPumpBlock extends FFDuctUtilityBase {

	public FFPumpBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setCreativeTab(MainRegistry.templateTab);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new FFPumpTE();
	}
}
