package com.ntmcursed.mixin.pwr;

import com.hbm.world.gen.NTMWorldGenerator;
import com.ntmcursed.hooks.pwr.PWRHooks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(value = NTMWorldGenerator.class, remap = false)
public class MixinNTMWorldGenerator {
	@Inject(
		method = "generateStructures(Lnet/minecraftforge/event/terraingen/PopulateChunkEvent$Pre;)V",
		at = @At("HEAD"),
		cancellable = true,
		require = 1
	)
	private void ntmcursed$onGenerateStructures(PopulateChunkEvent.Pre event, CallbackInfo ci) {
		if (event != null && PWRHooks.shouldSuppressStructures(event.world, event.chunkX, event.chunkZ)) {
			ci.cancel();
		}
	}

	@Inject(
		method = "generate(Ljava/util/Random;IILnet/minecraft/world/World;Lnet/minecraft/world/chunk/IChunkProvider;Lnet/minecraft/world/chunk/IChunkProvider;)V",
		at = @At("HEAD"),
		cancellable = true,
		require = 1
	)
	private void ntmcursed$onGenerate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider, CallbackInfo ci) {
		if (PWRHooks.shouldSuppressStructures(world, chunkX, chunkZ)) {
			ci.cancel();
		}
	}
}
