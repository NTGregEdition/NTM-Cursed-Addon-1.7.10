package com.ntmcursed.contents.consumable;

public class AddonFoodBaked extends AddonFoodBase {
	protected final String texturePath;

	public AddonFoodBaked(String s, String texturePath, int hunger, boolean isWolfFood) {
		super(s, texturePath, hunger, isWolfFood);
		this.texturePath = texturePath;
	}

	public AddonFoodBaked(String s, int hunger, boolean isWolfFood) {
		super(s, s, hunger, isWolfFood);
		this.texturePath = s;
	}
}
