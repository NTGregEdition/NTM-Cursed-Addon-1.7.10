package com.ntmcursed.dev.blocks.blockbase;

import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class AddonBlockBase extends Block {
	public AddonBlockBase(Material m, String s) {
		super(m);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
		this.setHarvestLevel("pickaxe", 0);
		this.setCreativeTab(MainRegistry.controlTab);
	}

	public AddonBlockBase(Material material) {
		super(material);
	}

	public AddonBlockBase() {
		super(Material.rock);
	}

	public AddonBlockBase(Material m, SoundType sound, String s) {
		super(m);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
		this.setStepSound(sound);
		this.setHarvestLevel("pickaxe", 0);
		this.setCreativeTab(MainRegistry.controlTab);
	}
}
