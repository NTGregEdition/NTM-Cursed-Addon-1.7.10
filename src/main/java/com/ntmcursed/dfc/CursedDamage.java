package com.ntmcursed.dfc;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;

public final class CursedDamage {

	public static final DamageSource DFC = new DamageSource("dfc").setDamageIsAbsolute().setDamageBypassesArmor();
	public static final DamageSource DFC_MELTDOWN = new DamageSource("dfcMeltdown").setDamageIsAbsolute().setDamageBypassesArmor().setDamageAllowedInCreativeMode();
	public static final DamageSource FLEIJA = new DamageSource("fleija").setDamageBypassesArmor();
	public static final DamageSource BACK = new DamageSource("back").setDamageBypassesArmor().setDamageIsAbsolute().setDamageAllowedInCreativeMode();
	public static final DamageSource MINE = new DamageSource("mine").setExplosion().setDamageBypassesArmor();
	public static final DamageSource POINTED = new DamageSource("pointed").setDifficultyScaled();
	public static final DamageSource POISON = new DamageSource("poison").setDamageAllowedInCreativeMode().setDamageIsAbsolute().setDamageBypassesArmor();
	public static final DamageSource DRINK_CRYO = new DamageSource("drinkcryo").setDamageAllowedInCreativeMode().setDamageIsAbsolute().setDamageBypassesArmor();
	public static final DamageSource DRINK_HOT = new DamageSource("drinkhot").setDamageAllowedInCreativeMode().setDamageIsAbsolute().setDamageBypassesArmor().setFireDamage();
	public static final DamageSource DRINK_ACID = new DamageSource("drinkacid").setDamageAllowedInCreativeMode().setDamageIsAbsolute().setDamageBypassesArmor().setFireDamage();
	public static final DamageSource FLYWHEEL = new DamageSource("flywheel").setDamageIsAbsolute().setDamageBypassesArmor();
	public static final DamageSource MINE_PLAYER = new DamageSource("mine_player").setDamageIsAbsolute();
	public static final DamageSource PILL_MELTDOWN = new DamageSource("pillMeltdown").setDamageAllowedInCreativeMode().setDamageIsAbsolute().setDamageBypassesArmor();
	public static final DamageSource CRYO = new DamageSource("cryo");
	public static final DamageSource ENDOTHERMIC = new DamageSource("endothermic").setMagicDamage().setDamageBypassesArmor().setExplosion();

	public static DamageSource amRifle(Entity beam, Entity shooter) {
		return new EntityDamageSourceIndirect("am_rifle", beam, shooter).setDamageIsAbsolute().setDamageAllowedInCreativeMode().setDamageBypassesArmor().setMagicDamage();
	}

	private CursedDamage() { }
}
