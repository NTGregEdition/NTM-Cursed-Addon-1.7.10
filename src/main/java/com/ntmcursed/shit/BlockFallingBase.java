package com.ntmcursed.shit;

import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;

public class BlockFallingBase extends BlockFalling {

	public BlockFallingBase(Material m, String s, SoundType type) {
		super(m);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
		this.setCreativeTab(MainRegistry.controlTab);
		this.setHarvestLevel("shovel", 0);
		this.setStepSound(type);
	}
}
