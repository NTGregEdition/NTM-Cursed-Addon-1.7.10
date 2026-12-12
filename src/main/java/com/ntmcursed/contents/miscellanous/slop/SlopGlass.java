package com.ntmcursed.contents.miscellanous.slop;

import com.hbm.blocks.generic.BlockNTMGlass;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import net.minecraft.block.material.Material;

public class SlopGlass extends BlockNTMGlass {
	public SlopGlass(Material materialIn, int renderLayer, String s) {
		super(renderLayer, CursedAddon.MODID + ":" + s, materialIn, true);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
	}
}
