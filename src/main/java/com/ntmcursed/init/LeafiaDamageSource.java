package com.ntmcursed.init;

import com.ntmcursed.dfc.CursedDamage;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;

public class LeafiaDamageSource extends DamageSource {

	public static final DamageSource fleija = CursedDamage.FLEIJA;
	public static final DamageSource back = CursedDamage.BACK;
	public static final DamageSource mine = CursedDamage.MINE;
	public static final DamageSource mine_player = CursedDamage.MINE_PLAYER;
	public static final DamageSource dfc = CursedDamage.DFC;
	public static final DamageSource dfcMeltdown = CursedDamage.DFC_MELTDOWN;
	public static final DamageSource pointed = CursedDamage.POINTED;
	public static final DamageSource poison = CursedDamage.POISON;
	public static final DamageSource drinkcryo = CursedDamage.DRINK_CRYO;
	public static final DamageSource drinkhot = CursedDamage.DRINK_HOT;
	public static final DamageSource drinkacid = CursedDamage.DRINK_ACID;
	public static final DamageSource flywheel = CursedDamage.FLYWHEEL;
	public static final DamageSource pillMeltdown = CursedDamage.PILL_MELTDOWN;
	public static final DamageSource cryo = CursedDamage.CRYO;
	public static final DamageSource endothermic = CursedDamage.ENDOTHERMIC;

	public static DamageSource amRifle(Entity beam, Entity shooter) {
		return CursedDamage.amRifle(beam, shooter);
	}

	public LeafiaDamageSource(String damageTypeIn) {
		super(damageTypeIn);
	}
}
