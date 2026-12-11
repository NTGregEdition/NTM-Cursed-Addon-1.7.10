package com.ntmcursed.mixin.bombs;

import com.hbm.handler.ImpactWorldHandler;
import com.ntmcursed.hooks.bombs.ImpactHooks;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ImpactWorldHandler.class, remap = false)
public class MixinImpactWorldHandler {
	@Redirect(
			method = "impactEffects",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;getChunkCoordIntPair()Lnet/minecraft/world/ChunkCoordIntPair;", remap = false),
			require = 0
	)
	private static ChunkCoordIntPair leafia$onImpactChunkDev(Chunk chunk) {
		ImpactHooks.onChunkImpactEffects(chunk);
		return chunk.getChunkCoordIntPair();
	}

	@Redirect(
			method = "impactEffects",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;func_76632_l()Lnet/minecraft/world/ChunkCoordIntPair;", remap = false),
			require = 0
	)
	private static ChunkCoordIntPair leafia$onImpactChunkSrg(Chunk chunk) {
		ImpactHooks.onChunkImpactEffects(chunk);
		return chunk.getChunkCoordIntPair();
	}
}
