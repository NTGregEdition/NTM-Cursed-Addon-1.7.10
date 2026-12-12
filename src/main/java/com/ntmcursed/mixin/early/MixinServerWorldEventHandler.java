package com.ntmcursed.mixin.early;
import com.ntmcursed.hooks.EarlyMixinHooks;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.WorldManager;
import net.minecraft.world.WorldServer;

@Mixin(WorldManager.class)
public abstract class MixinServerWorldEventHandler {

	@Shadow
	@Final
	private WorldServer theWorldServer;

	@Inject(
		method = "destroyBlockPartially(IIIII)V",
		at = @At("HEAD")
	)
	private void leafia$onDestroyBlockPartially(int breakerId, int x, int y, int z, int progress, CallbackInfo ci) {
		EarlyMixinHooks.onBlockBreakProgress(this.theWorldServer, breakerId, x, y, z, progress);
	}
}
