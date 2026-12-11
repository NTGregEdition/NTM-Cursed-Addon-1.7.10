package com.ntmcursed.dfc.debris;

import com.ntmcursed.CursedAddon;

import cpw.mods.fml.common.registry.EntityRegistry;

public final class CursedEntities {

	private static final int TRACKING_RANGE = 128;

	private CursedEntities() { }

	public static void register() {
		EntityRegistry.registerModEntity(AbsorberShrapnelEntity.class, "dfc_absorber_shrapnel", 0, CursedAddon.instance, TRACKING_RANGE, 3, true);
	}
}
