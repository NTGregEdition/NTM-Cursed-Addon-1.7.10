package com.ntmcursed.dev.blocks.blockbase;

import com.ntmcursed.CursedAddon;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;

public abstract class AddonBlockContainer extends BlockContainer {
	public AddonBlockContainer(Material materialIn, String s) {
		super(materialIn);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
	}
}
