package com.ntmcursed.mixin.wave4;

import com.hbm.handler.radiation.ChunkRadiationHandlerSimple;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChunkRadiationHandlerSimple.class, remap = false)
public class MixinChunkRadiationHandlerSimple {

	@Inject(method = "incrementRad", at = @At("HEAD"), require = 1)
	private void leafia$onIncrementRad(World world, int x, int y, int z, float amount, CallbackInfo ci) {
		Wave4Hooks.onChunkRadiationIncrement(world, x, y, z, amount);
	}
}
