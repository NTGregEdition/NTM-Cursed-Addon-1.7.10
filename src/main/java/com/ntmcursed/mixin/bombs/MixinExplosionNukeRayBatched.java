package com.ntmcursed.mixin.bombs;

import com.hbm.explosion.ExplosionNukeRayBatched;
import com.ntmcursed.interfaces.bombs.IMixinExplosionRay;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ExplosionNukeRayBatched.class, remap = false)
public class MixinExplosionNukeRayBatched implements IMixinExplosionRay {
	@Unique
	private int leafia$lowestHeight = Integer.MAX_VALUE;

	@Override
	public int leafia$getLowestHeight() {
		return this.leafia$lowestHeight;
	}

	@Inject(method = "handleTip", at = @At("HEAD"), require = 1)
	private void leafia$onHandleTip(int x, int y, int z, CallbackInfo ci) {
		if (y < this.leafia$lowestHeight) {
			this.leafia$lowestHeight = y;
		}
	}

	@Redirect(
			method = "processChunk",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;II)Z", remap = false),
			require = 0
	)
	private boolean leafia$onProcessChunkSetBlockDev(World world, int x, int y, int z, Block block, int meta, int flags) {
		if (y < this.leafia$lowestHeight) {
			this.leafia$lowestHeight = y;
		}
		return world.setBlock(x, y, z, block, meta, flags);
	}

	@Redirect(
			method = "processChunk",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_147465_d(IIILnet/minecraft/block/Block;II)Z", remap = false),
			require = 0
	)
	private boolean leafia$onProcessChunkSetBlockSrg(World world, int x, int y, int z, Block block, int meta, int flags) {
		if (y < this.leafia$lowestHeight) {
			this.leafia$lowestHeight = y;
		}
		return world.setBlock(x, y, z, block, meta, flags);
	}
}
