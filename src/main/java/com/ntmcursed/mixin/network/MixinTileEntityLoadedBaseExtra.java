package com.ntmcursed.mixin.network;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.ntmcursed.interfaces.network.IAmatBarrelCleanup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ensures passthrough {@link com.ntmcursed.contents.network.pipe_amat.uninos.AmatNode}s created by barrels or tanks
 * are removed cleanly on invalidation, chunk unload, or port destruction.
 */
@Mixin(value = TileEntityLoadedBase.class, remap = false)
public abstract class MixinTileEntityLoadedBaseExtra {

	@Inject(method = {"invalidate", "func_145843_s"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onInvalidate(CallbackInfo ci) {
		if ((Object) this instanceof IAmatBarrelCleanup) {
			((IAmatBarrelCleanup) (Object) this).ntmcursed$destroyAmatNode();
		}
	}

	@Inject(method = "onChunkUnload", at = @At("HEAD"), remap = false)
	private void ntmcursed$onChunkUnload(CallbackInfo ci) {
		if ((Object) this instanceof IAmatBarrelCleanup) {
			((IAmatBarrelCleanup) (Object) this).ntmcursed$destroyAmatNode();
		}
	}

	@Inject(method = "destroyAllPorts", at = @At("HEAD"), remap = false)
	private void ntmcursed$onDestroyAllPorts(CallbackInfo ci) {
		if ((Object) this instanceof IAmatBarrelCleanup) {
			((IAmatBarrelCleanup) (Object) this).ntmcursed$destroyAmatNode();
		}
	}
}
