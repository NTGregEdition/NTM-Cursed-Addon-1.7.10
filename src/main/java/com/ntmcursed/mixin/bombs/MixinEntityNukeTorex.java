package com.ntmcursed.mixin.bombs;

import com.hbm.entity.effect.EntityNukeTorex;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.effects.torex.LCETorex;
import com.ntmcursed.interfaces.bombs.IMixinEntityNukeTorex;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityNukeTorex.class, remap = false)
public abstract class MixinEntityNukeTorex extends Entity implements IMixinEntityNukeTorex {
	@Unique
	private double leafia$initPosX;
	@Unique
	private double leafia$initPosY;
	@Unique
	private double leafia$initPosZ;
	@Unique
	private boolean leafia$valid = false;
	@Unique
	private Entity leafia$boundEntity;
	@Unique
	private boolean leafia$calculationFinished;

	protected MixinEntityNukeTorex(World world) {
		super(world);
	}

	@Override
	public double getInitPosX() {
		return leafia$initPosX;
	}

	@Override
	public void setInitPosX(double value) {
		leafia$initPosX = value;
	}

	@Override
	public double getInitPosY() {
		return leafia$initPosY;
	}

	@Override
	public void setInitPosY(double value) {
		leafia$initPosY = value;
	}

	@Override
	public double getInitPosZ() {
		return leafia$initPosZ;
	}

	@Override
	public void setInitPosZ(double value) {
		leafia$initPosZ = value;
	}

	@Override
	public boolean getValid() {
		return leafia$valid;
	}

	@Override
	public void setValid(boolean value) {
		leafia$valid = value;
	}

	@Override
	public Entity getBoundEntity() {
		return leafia$boundEntity;
	}

	@Override
	public void setBoundEntity(Entity entity) {
		leafia$boundEntity = entity;
	}

	@Override
	public boolean getCalculationFinished() {
		return leafia$calculationFinished;
	}

	@Override
	public void setCalculationFinished(boolean value) {
		leafia$calculationFinished = value;
	}

	@Inject(method = "statFacStandard", at = @At("HEAD"), cancellable = true, require = 1)
	private static void leafia$onTorexStatFacStandard(World world, double x, double y, double z, float scale, CallbackInfo ci) {
		if (CursedConfig.useLeafiaTorex) {
			LCETorex.statFac(world, x, y, z, scale);
			ci.cancel();
		}
	}

	@Inject(method = "statFacBale", at = @At("HEAD"), cancellable = true, require = 1)
	private static void leafia$onTorexStatFacBale(World world, double x, double y, double z, float scale, CallbackInfo ci) {
		if (CursedConfig.useLeafiaTorex) {
			LCETorex.statFacBale(world, x, y, z, scale);
			ci.cancel();
		}
	}
}
