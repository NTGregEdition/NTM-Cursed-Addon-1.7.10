package com.ntmcursed.mixin.early;
import com.ntmcursed.hooks.EarlyMixinHooks;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

@Mixin(World.class)
public abstract class MixinWorld {

	@Inject(
		method = "notifyBlocksOfNeighborChange(IIILnet/minecraft/block/Block;)V",
		at = @At("HEAD")
	)
	private void leafia$onNotifyBlocksOfNeighborChange(int x, int y, int z, Block block, CallbackInfo ci) {
		World world = (World) (Object) this;
		if (!world.isRemote) {
			EarlyMixinHooks.onNeighborNotify(world, x, y, z, block);
		}
	}

	@Inject(
		method = "notifyBlocksOfNeighborChange(IIILnet/minecraft/block/Block;I)V",
		at = @At("HEAD")
	)
	private void leafia$onNotifyBlocksOfNeighborChangeExcept(int x, int y, int z, Block block, int skipSide, CallbackInfo ci) {
		World world = (World) (Object) this;
		if (!world.isRemote) {
			EarlyMixinHooks.onNeighborNotify(world, x, y, z, block, skipSide);
		}
	}

	@SuppressWarnings("rawtypes")
	@Inject(
		method = "getCollidingBoundingBoxes(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;",
		at = @At("RETURN")
	)
	private void leafia$onGetCollidingBoundingBoxes(Entity entity, AxisAlignedBB queryBox, CallbackInfoReturnable<List> cir) {
		EarlyMixinHooks.onGetCollidingBoundingBoxes((World) (Object) this, entity, queryBox, cir.getReturnValue());
	}

	@Inject(
		method = "onEntityRemoved(Lnet/minecraft/entity/Entity;)V",
		at = @At("HEAD")
	)
	private void leafia$onEntityRemoved(Entity entity, CallbackInfo ci) {
		EarlyMixinHooks.onEntityRemoved((World) (Object) this, entity);
	}

	/**
	 * Note: In MC 1.7.10, jukebox record playback/stop AuxSFX is event ID 1005
	 * (ItemRecord/BlockJukebox/RenderGlobal), whereas 1010 is zombie door knock.
	 */
	@Inject(
		method = "playAuxSFXAtEntity(Lnet/minecraft/entity/player/EntityPlayer;IIIII)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void leafia$onPlayAuxSFXAtEntity(EntityPlayer player, int type, int x, int y, int z, int data, CallbackInfo ci) {
		if (type == 1005 && EarlyMixinHooks.onJukeboxPlay((World) (Object) this, player, x, y, z, data)) {
			ci.cancel();
		}
	}
}
