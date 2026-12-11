package com.ntmcursed.contents.building.catwalk.railing.types;

import com.ntmcursed.contents.building.catwalk.railing.CatwalkRailingBase;
import net.minecraft.block.material.Material;

public class CatwalkRailingCurved extends CatwalkRailingBase {
	public CatwalkRailingCurved(String s) {
		super(Material.iron, s);
		spritePath = "curved";
		modelPath = "curved";
	}
}
