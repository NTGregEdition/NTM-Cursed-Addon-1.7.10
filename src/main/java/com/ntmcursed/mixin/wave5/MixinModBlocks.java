package com.ntmcursed.mixin.wave5;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.bomb.Landmine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Scales {@link ModBlocks#mine_ap} trigger radius by 1/4, matching upstream {@code MixinModBlocks}.
 */
@Mixin(value = ModBlocks.class, remap = false)
public class MixinModBlocks {

	@Inject(method = "initializeBlock", at = @At("TAIL"), remap = false, require = 1)
	private static void leafia$adjustLandmineRange(CallbackInfo ci) {
		if (ModBlocks.mine_ap instanceof Landmine) {
			((Landmine) ModBlocks.mine_ap).range /= 4.0D;
		}
	}
}
