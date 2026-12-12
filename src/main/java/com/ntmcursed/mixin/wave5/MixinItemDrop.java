package com.ntmcursed.mixin.wave5;

import com.hbm.items.special.ItemDrop;
import com.ntmcursed.interfaces.bombs.IMixinEntityCloudFleija;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Marks {@code EntityCloudFleija} instances spawned by dropped {@code cell_anti_schrabidium}
 * as antischrab clouds (1.7.10 equivalent of upstream {@code MixinItemCell}).
 */
@Mixin(value = ItemDrop.class, remap = false)
public class MixinItemDrop {

	@Redirect(
		method = "onEntityItemUpdate",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z",
			ordinal = 1,
			remap = false
		),
		require = 0
	)
	private boolean leafia$markAntischrabCloudDev(World world, Entity entity) {
		return leafia$markAndSpawnCloud(world, entity);
	}

	@Redirect(
		method = "onEntityItemUpdate",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;func_72838_d(Lnet/minecraft/entity/Entity;)Z",
			ordinal = 1,
			remap = false
		),
		require = 0
	)
	private boolean leafia$markAntischrabCloudSrg(World world, Entity entity) {
		return leafia$markAndSpawnCloud(world, entity);
	}

	@Unique
	private static boolean leafia$markAndSpawnCloud(World world, Entity entity) {
		if (entity instanceof IMixinEntityCloudFleija) {
			((IMixinEntityCloudFleija) entity).setAntischrab();
		}
		return world.spawnEntityInWorld(entity);
	}
}
