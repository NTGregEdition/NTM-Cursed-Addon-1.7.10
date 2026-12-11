package com.ntmcursed.dev.items.itembase;

import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import net.minecraft.item.Item;

public class AddonItemBase extends Item {
	public AddonItemBase(String s) {
		this(s, s);
	}

	public AddonItemBase(String s, String texturePath) {
		this.setUnlocalizedName(s);
		this.setTextureName(CursedAddon.MODID + ":" + texturePath);
		this.setCreativeTab(MainRegistry.controlTab);
	}
}
