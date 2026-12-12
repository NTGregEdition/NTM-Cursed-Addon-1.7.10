package com.ntmcursed.mixin.wave5;

import com.hbm.handler.radiation.ChunkRadiationHandler3D;
import com.hbm.handler.radiation.ChunkRadiationHandlerNT;
import com.hbm.handler.radiation.ChunkRadiationHandlerPRISM;
import com.hbm.handler.radiation.ChunkRadiationHandlerSimple;
import com.ntmcursed.hooks.wave5.RadGlassesTrackerHooks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Broadcasts {@code LeafiaTrackerPacket} ({@code SHOW_BOX}) directly to nearby wearers of
 * {@code radglasses} on all 1.7.10 chunk radiation handlers (including {@link ChunkRadiationHandlerNT}).
 */
@Mixin(value = {
	ChunkRadiationHandler3D.class,
	ChunkRadiationHandlerPRISM.class,
	ChunkRadiationHandlerSimple.class,
	ChunkRadiationHandlerNT.class
}, remap = false)
public class MixinChunkRadiationRadGlasses {

	@Inject(method = "incrementRad", at = @At("HEAD"), remap = false, require = 1)
	private void leafia$notifyRadGlasses(World world, int x, int y, int z, float amount, CallbackInfo ci) {
		RadGlassesTrackerHooks.onChunkRadiationIncrement(world, x, y, z, amount);
	}
}
