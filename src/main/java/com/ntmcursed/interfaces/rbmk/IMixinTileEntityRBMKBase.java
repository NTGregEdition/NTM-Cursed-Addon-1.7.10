package com.ntmcursed.interfaces.rbmk;

public interface IMixinTileEntityRBMKBase {
	int dmgIncrement = 2;
	int maxDamage = 30 * 20 * dmgIncrement;

	int leafia$getDamage();

	double leafia$jumpHeight();
}
