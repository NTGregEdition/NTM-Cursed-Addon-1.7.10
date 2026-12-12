package com.ntmcursed.contents.gear;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Legacy ADS FOV multiplier interface for weapons.
 */
public interface IADSWeapon {
	@SideOnly(Side.CLIENT)
	default float getADS() {
		return 1.0F;
	}
}
