package com.ntmcursed.mixin.early;

import java.util.Random;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.ntmcursed.dev.firestorm.IFirestormBlock;

import net.minecraft.block.BlockFire;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Mixin(BlockFire.class)
public abstract class MixinBlockFire {

	@Inject(
		method = "getChanceOfNeighborsEncouragingFire(Lnet/minecraft/world/World;III)I",
		at = @At("HEAD")
	)
	private void leafia$igniteOnNeighborEncouragement(World world, int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
		IFirestormBlock.ignite(world, x, y, z);
	}

	@Inject(
		method = "tryCatchFire(Lnet/minecraft/world/World;IIIILjava/util/Random;ILnet/minecraftforge/common/util/ForgeDirection;)V",
		at = @At("HEAD"),
		remap = false
	)
	private void leafia$igniteOnTryCatchFire(World world, int x, int y, int z, int chance, Random random, int age, ForgeDirection face, CallbackInfo ci) {
		IFirestormBlock.ignite(world, x, y, z);
	}
}
