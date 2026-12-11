package com.ntmcursed.contents.parts.depleteds;

import com.hbm.items.machine.ItemDepletedFuel;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;

public class AddonDepletedFuelItem extends ItemDepletedFuel {
	protected final String texturePath;
	protected final String domain;

	public AddonDepletedFuelItem(String s) {
		this(s, CursedAddon.MODID, "depleted_fuel/" + s);
	}

	public AddonDepletedFuelItem(String s, String texturePath) {
		this(s, CursedAddon.MODID, texturePath);
	}

	public AddonDepletedFuelItem(String s, String domain, String texturePath) {
		super();
		this.domain = "leafia".equals(domain) ? CursedAddon.MODID : domain;
		this.texturePath = texturePath;
		this.setUnlocalizedName(s);
		this.setTextureName(this.domain + ":" + this.texturePath);
		this.setCreativeTab(MainRegistry.partsTab);
	}
}
