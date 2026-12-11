package com.ntmcursed.contents.consumable;

import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import net.minecraft.item.ItemFood;

public class AddonFoodBase extends ItemFood {
	public AddonFoodBase(String s, int hunger, boolean isWolfFood) {
		this(s, s, hunger, isWolfFood);
	}

	public AddonFoodBase(String s, String texturePath, int hunger, boolean isWolfFood) {
		super(hunger, isWolfFood);
		this.setUnlocalizedName(s);
		this.setTextureName(CursedAddon.MODID + ":" + texturePath);
		this.setCreativeTab(MainRegistry.consumableTab);
	}
}
