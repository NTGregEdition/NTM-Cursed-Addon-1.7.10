package com.ntmcursed.mixin.rbmk;

import com.hbm.entity.projectile.EntityDebrisBase;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.ntmcursed.contents.machines.reactors.rbmk.debris.RBMKDebrisSmoke;
import com.ntmcursed.hooks.rbmk.RBMKServerHooks;
import com.ntmcursed.interfaces.rbmk.IMixinDebrisBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityRBMKDebris.class, remap = false)
public abstract class MixinEntityRBMKDebris extends EntityDebrisBase implements IMixinDebrisBase {

	protected MixinEntityRBMKDebris(World world) {
		super(world);
	}

	@Override
	public boolean leafia$destroysBlocks() {
		return true;
	}

	@Redirect(
		method = {"onUpdate", "func_70071_h_"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;func_147447_a(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/Vec3;ZZZ)Lnet/minecraft/util/MovingObjectPosition;",
			remap = false
		),
		require = 1,
		remap = false
	)
	private MovingObjectPosition leafia$onRayTraceBlocks(World instance, Vec3 pos, Vec3 next, boolean stopOnLiquid, boolean ignoreNoBox, boolean lastUncollidable) {
		if (this.leafia$destroysBlocks()) {
			return instance.func_147447_a(pos, next, stopOnLiquid, ignoreNoBox, lastUncollidable);
		}
		return null;
	}

	@Redirect(
		method = {"onUpdate", "func_70071_h_"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;setBlockToAir(III)Z",
			remap = false
		),
		require = 0,
		remap = false
	)
	private boolean leafia$onSetBlockToAirDev(World instance, int x, int y, int z) {
		return leafia$handleSetBlockToAir(instance, x, y, z);
	}

	@Redirect(
		method = {"onUpdate", "func_70071_h_"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;func_147468_f(III)Z",
			remap = false
		),
		require = 0,
		remap = false
	)
	private boolean leafia$onSetBlockToAirObf(World instance, int x, int y, int z) {
		return leafia$handleSetBlockToAir(instance, x, y, z);
	}

	@Unique
	private boolean leafia$handleSetBlockToAir(World instance, int x, int y, int z) {
		if (instance.getBlock(x, y, z) instanceof RBMKDebrisSmoke) {
			return false;
		}
		RBMKServerHooks.onDebrisBreakBlock(instance, x, y, z, motionX, motionY, motionZ);
		return instance.setBlockToAir(x, y, z);
	}
}
