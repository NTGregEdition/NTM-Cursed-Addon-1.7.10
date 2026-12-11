package com.ntmcursed.mixin.bombs;

import com.hbm.blocks.gas.BlockGasExplosive;
import net.minecraft.entity.Entity;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = BlockGasExplosive.class, remap = false)
public class MixinBlockGasExplosive {
	@Redirect(
			method = "combust",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;newExplosion(Lnet/minecraft/entity/Entity;DDDFZZ)Lnet/minecraft/world/Explosion;", remap = false),
			require = 0
	)
	private Explosion leafia$onCombustDev(World world, Entity entity, double x, double y, double z, float strength, boolean flaming, boolean damagesTerrain) {
		return world.newExplosion(entity, x, y, z, 2.0F, true, true);
	}

	@Redirect(
			method = "combust",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_72885_a(Lnet/minecraft/entity/Entity;DDDFZZ)Lnet/minecraft/world/Explosion;", remap = false),
			require = 0
	)
	private Explosion leafia$onCombustSrg(World world, Entity entity, double x, double y, double z, float strength, boolean flaming, boolean damagesTerrain) {
		return world.newExplosion(entity, x, y, z, 2.0F, true, true);
	}
}
