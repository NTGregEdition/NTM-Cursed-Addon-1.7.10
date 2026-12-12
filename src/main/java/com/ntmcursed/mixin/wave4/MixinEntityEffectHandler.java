package com.ntmcursed.mixin.wave4;

import com.hbm.handler.EntityEffectHandler;
import com.hbm.main.MainRegistry;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.ntmcursed.dev.rad_correction.RadCorrection;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityEffectHandler.class, remap = false)
public class MixinEntityEffectHandler {

	@Redirect(
		method = "onUpdate",
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/util/ContaminationUtil;contaminate(Lnet/minecraft/entity/EntityLivingBase;Lcom/hbm/util/ContaminationUtil$HazardType;Lcom/hbm/util/ContaminationUtil$ContaminationType;F)Z",
			ordinal = 0,
			remap = false
		),
		require = 1
	)
	private static boolean leafia$correctCraterRad(EntityLivingBase entity, HazardType hazardType, ContaminationType contaminationType, float value) {
		if (RadCorrection.isUnderground(entity)) {
			return false;
		}
		return ContaminationUtil.contaminate(entity, hazardType, contaminationType, value);
	}

	@Redirect(
		method = "onUpdate",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;spawnParticle(Ljava/lang/String;DDDDDD)V",
			ordinal = 0,
			remap = false
		),
		require = 0
	)
	private static void leafia$suppressUndergroundCraterFxDev(World world, String name, double x, double y, double z, double vx, double vy, double vz) {
		leafia$spawnParticleIfSurface(world, name, x, y, z, vx, vy, vz);
	}

	@Redirect(
		method = "onUpdate",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;func_72869_a(Ljava/lang/String;DDDDDD)V",
			ordinal = 0,
			remap = false
		),
		require = 0
	)
	private static void leafia$suppressUndergroundCraterFxSrg(World world, String name, double x, double y, double z, double vx, double vy, double vz) {
		leafia$spawnParticleIfSurface(world, name, x, y, z, vx, vy, vz);
	}

	@Unique
	private static void leafia$spawnParticleIfSurface(World world, String name, double x, double y, double z, double vx, double vy, double vz) {
		EntityPlayer me = MainRegistry.proxy.me();
		if (me != null && RadCorrection.isUnderground(me)) {
			return;
		}
		world.spawnParticle(name, x, y, z, vx, vy, vz);
	}
}
