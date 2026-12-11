package com.ntmcursed.contents.building.doors;

import com.hbm.blocks.IRadResistantBlock;
import com.hbm.blocks.generic.BlockDoorGeneric;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.DoorDecl;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class AddonDoorGeneric extends BlockDoorGeneric implements IRadResistantBlock {

	private final boolean radResistant;

	public AddonDoorGeneric(Material material, DoorDecl type, boolean isRadResistant, String name) {
		super(material, type);
		this.radResistant = isRadResistant;
		this.setBlockName(name);
		this.setBlockTextureName("iron_block");
		this.setCreativeTab(MainRegistry.machineTab);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return meta >= 12 ? new AddonDoorTE() : null;
	}

	@Override
	public int getResistance() {
		return radResistant ? 100 : 0;
	}
}
