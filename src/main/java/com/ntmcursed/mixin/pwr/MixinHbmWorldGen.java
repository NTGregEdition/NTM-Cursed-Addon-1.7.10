package com.ntmcursed.mixin.pwr;

import com.hbm.lib.HbmWorldGen;
import com.ntmcursed.hooks.pwr.PWRHooks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(value = HbmWorldGen.class, remap = false)
public class MixinHbmWorldGen {
	@Inject(
		method = "generateSurface(Lnet/minecraft/world/World;Ljava/util/Random;II)V",
		at = @At("HEAD"),
		require = 1
	)
	private void ntmcursed$onGenerateSurface(World world, Random rand, int blockX, int blockZ, CallbackInfo ci) {
		PWRHooks.onGenerateSurface(world, rand, blockX, blockZ);
	}
}
