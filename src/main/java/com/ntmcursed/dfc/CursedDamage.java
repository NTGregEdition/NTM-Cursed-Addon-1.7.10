package com.ntmcursed.dfc;

import net.minecraft.util.DamageSource;

public final class CursedDamage {

	public static final DamageSource DFC = new DamageSource("dfc").setDamageIsAbsolute().setDamageBypassesArmor();
	public static final DamageSource DFC_MELTDOWN = new DamageSource("dfcMeltdown").setDamageIsAbsolute().setDamageBypassesArmor().setDamageAllowedInCreativeMode();

	private CursedDamage() { }
}
