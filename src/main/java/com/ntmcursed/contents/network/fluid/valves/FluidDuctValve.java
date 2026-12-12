package com.ntmcursed.contents.network.fluid.valves;

import com.hbm.main.NTMSounds;
import com.ntmcursed.contents.network.fluid.FluidDuctEquipmentBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class FluidDuctValve extends FluidDuctEquipmentBase {

	public FluidDuctValve(Material materialIn, String s) {
		super(materialIn, s);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new FluidDuctValveTE();
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ)) {
			return true;
		}
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof FluidDuctValveTE) {
				FluidDuctValveTE valve = (FluidDuctValveTE) te;
				valve.open = !valve.open;
				valve.markDirty();
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, NTMSounds.GUN_SCREW, 1.0F, 1.0F);
			}
		}
		return true;
	}
}
