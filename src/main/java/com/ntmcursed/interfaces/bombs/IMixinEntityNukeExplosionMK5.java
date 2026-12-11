package com.ntmcursed.interfaces.bombs;

import com.hbm.entity.effect.EntityFalloutRain;
import net.minecraft.entity.EntityLivingBase;

public interface IMixinEntityNukeExplosionMK5 {
	boolean leafia$isFallouting();

	void leafia$setFallouting(boolean value);

	void leafia$setFalloutRain(EntityFalloutRain rain);

	EntityFalloutRain leafia$getFalloutRain();

	void leafia$setDetonator(EntityLivingBase entity);

	EntityLivingBase leafia$getDetonator();

	void leafia$setDigammaFallout();

	boolean leafia$isDigammaFallout();
}
