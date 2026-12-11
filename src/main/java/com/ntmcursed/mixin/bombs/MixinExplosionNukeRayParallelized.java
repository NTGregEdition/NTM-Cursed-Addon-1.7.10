package com.ntmcursed.mixin.bombs;

import com.hbm.explosion.ExplosionNukeRayParallelized;
import com.ntmcursed.interfaces.bombs.IMixinExplosionRay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ExplosionNukeRayParallelized.class, remap = false)
public class MixinExplosionNukeRayParallelized implements IMixinExplosionRay {
	@Unique
	private int leafia$lowestHeight = Integer.MAX_VALUE;

	@Override
	public int leafia$getLowestHeight() {
		return this.leafia$lowestHeight;
	}
}
