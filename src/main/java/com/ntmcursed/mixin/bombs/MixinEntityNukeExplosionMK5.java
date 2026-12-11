package com.ntmcursed.mixin.bombs;

import com.hbm.entity.effect.EntityFalloutRain;
import com.hbm.entity.logic.EntityExplosionChunkloading;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.ntmcursed.interfaces.bombs.IMixinEntityFalloutRain;
import com.ntmcursed.interfaces.bombs.IMixinEntityNukeExplosionMK5;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityNukeExplosionMK5.class, remap = false)
public abstract class MixinEntityNukeExplosionMK5 extends EntityExplosionChunkloading implements IMixinEntityNukeExplosionMK5 {
	@Shadow
	public boolean fallout;

	@Unique
	private boolean leafia$digammaFallout = false;
	@Unique
	private EntityFalloutRain leafia$falloutRain = null;
	@Unique
	private EntityLivingBase leafia$detonator = null;

	protected MixinEntityNukeExplosionMK5(World world) {
		super(world);
	}

	@Override
	public boolean leafia$isFallouting() {
		return this.fallout;
	}

	@Override
	public void leafia$setFallouting(boolean value) {
		this.fallout = value;
	}

	@Override
	public void leafia$setFalloutRain(EntityFalloutRain rain) {
		this.leafia$falloutRain = rain;
	}

	@Override
	public EntityFalloutRain leafia$getFalloutRain() {
		return this.leafia$falloutRain;
	}

	@Override
	public void leafia$setDetonator(EntityLivingBase entity) {
		this.leafia$detonator = entity;
	}

	@Override
	public EntityLivingBase leafia$getDetonator() {
		return this.leafia$detonator;
	}

	@Override
	public void leafia$setDigammaFallout() {
		this.leafia$digammaFallout = true;
	}

	@Override
	public boolean leafia$isDigammaFallout() {
		return this.leafia$digammaFallout;
	}

	@Inject(method = {"readEntityFromNBT", "func_70037_a"}, at = @At("HEAD"), require = 1)
	private void leafia$onReadEntityFromNBT(NBTTagCompound nbt, CallbackInfo ci) {
		this.leafia$digammaFallout = nbt.getBoolean("digammaFallout");
	}

	@Inject(method = {"writeEntityToNBT", "func_70014_b"}, at = @At("HEAD"), require = 1)
	private void leafia$onWriteEntityToNBT(NBTTagCompound nbt, CallbackInfo ci) {
		nbt.setBoolean("digammaFallout", this.leafia$digammaFallout);
	}

	@Redirect(
			method = {"onUpdate", "func_70071_h_"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z", remap = false),
			require = 0
	)
	private boolean leafia$onSpawnFalloutDev(World world, Entity entity) {
		return leafia$handleSpawnFallout(world, entity);
	}

	@Redirect(
			method = {"onUpdate", "func_70071_h_"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_72838_d(Lnet/minecraft/entity/Entity;)Z", remap = false),
			require = 0
	)
	private boolean leafia$onSpawnFalloutSrg(World world, Entity entity) {
		return leafia$handleSpawnFallout(world, entity);
	}

	@Unique
	private boolean leafia$handleSpawnFallout(World world, Entity entity) {
		if (entity instanceof EntityFalloutRain) {
			EntityFalloutRain rain = (EntityFalloutRain) entity;
			this.leafia$falloutRain = rain;
			if (this.leafia$digammaFallout) {
				((IMixinEntityFalloutRain) rain).leafia$setDigammaFallout();
				rain.setScale(rain.getScale() * 5);
			}
		}
		return world.spawnEntityInWorld(entity);
	}
}
