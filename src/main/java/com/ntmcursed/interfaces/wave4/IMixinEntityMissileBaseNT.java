package com.ntmcursed.interfaces.wave4;

import com.hbm.entity.missile.EntityMissileBaseNT;
import com.ntmcursed.contents.bomb.missile.AirburstLogic;

public interface IMixinEntityMissileBaseNT {

	default boolean shouldDetonateInAir() {
		return AirburstLogic.shouldDetonateInAir((EntityMissileBaseNT) (Object) this);
	}

	/**
	 * Handles anti-ballistic missile interception behavior.
	 *
	 * @return true if standard debris should drop, false if overridden by payload detonation.
	 */
	default boolean interactABMissile() {
		if (shouldDetonateInAir()) {
			return true;
		}
		explodeAB();
		return false;
	}

	default void explodeAB() {
		EntityMissileBaseNT missile = (EntityMissileBaseNT) (Object) this;
		missile.onMissileImpact(AirburstLogic.generateFakeMOP(missile));
	}

	void leafia$killMissile();
}
