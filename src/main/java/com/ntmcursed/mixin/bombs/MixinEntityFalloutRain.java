package com.ntmcursed.mixin.bombs;

import com.hbm.entity.effect.EntityFalloutRain;
import com.hbm.entity.logic.EntityExplosionChunkloading;
import com.ntmcursed.hooks.bombs.FalloutHooks;
import com.ntmcursed.interfaces.bombs.IMixinEntityFalloutRain;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityFalloutRain.class, remap = false)
public abstract class MixinEntityFalloutRain extends EntityExplosionChunkloading implements IMixinEntityFalloutRain {
	@Shadow
	public abstract int getScale();

	@Unique
	private boolean leafia$digammaFallout;
	@Unique
	private boolean leafia$endothermicFallout;
	@Unique
	private int leafia$floodHeight;

	protected MixinEntityFalloutRain(World world) {
		super(world);
	}

	@Override
	public void leafia$setDigammaFallout() {
		this.leafia$digammaFallout = true;
	}

	@Override
	public void leafia$setEndothermic() {
		this.leafia$endothermicFallout = true;
	}

	@Override
	public void leafia$setFloodHeight(int height) {
		this.leafia$floodHeight = height;
	}

	@Inject(method = {"readEntityFromNBT", "func_70037_a"}, at = @At("HEAD"), require = 1)
	private void leafia$onReadEntityFromNBT(NBTTagCompound nbt, CallbackInfo ci) {
		this.leafia$digammaFallout = nbt.getBoolean("digammaFallout");
		this.leafia$endothermicFallout = nbt.getBoolean("endothermic");
		this.leafia$floodHeight = nbt.getInteger("floodHeight");
	}

	@Inject(method = {"writeEntityToNBT", "func_70014_b"}, at = @At("HEAD"), require = 1)
	private void leafia$onWriteEntityToNBT(NBTTagCompound nbt, CallbackInfo ci) {
		nbt.setBoolean("digammaFallout", this.leafia$digammaFallout);
		nbt.setBoolean("endothermic", this.leafia$endothermicFallout);
		nbt.setInteger("floodHeight", this.leafia$floodHeight);
	}

	@Inject(
			method = {"onUpdate", "func_70071_h_"},
			at = @At(value = "INVOKE", target = "Lcom/hbm/entity/effect/EntityFalloutRain;setDead()V", remap = false),
			require = 0
	)
	private void leafia$onFinishDev(CallbackInfo ci) {
		FalloutHooks.onFalloutFinished((EntityFalloutRain) (Object) this, this.leafia$digammaFallout, this.leafia$endothermicFallout);
	}

	@Inject(
			method = {"onUpdate", "func_70071_h_"},
			at = @At(value = "INVOKE", target = "Lcom/hbm/entity/effect/EntityFalloutRain;func_70106_y()V", remap = false),
			require = 0
	)
	private void leafia$onFinishSrg(CallbackInfo ci) {
		FalloutHooks.onFalloutFinished((EntityFalloutRain) (Object) this, this.leafia$digammaFallout, this.leafia$endothermicFallout);
	}

	@Inject(method = "stomp", at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onStomp(int x, int z, double dist, CallbackInfo ci) {
		if (this.leafia$digammaFallout) {
			ci.cancel();
			FalloutHooks.stompDigamma(this.worldObj, this.rand, x, z, dist);
		} else if (this.leafia$endothermicFallout) {
			ci.cancel();
			FalloutHooks.stompEndothermic(this.worldObj, this.rand, x, z, dist, this.leafia$floodHeight);
		}
	}

	@Redirect(
			method = {"onUpdate", "func_70071_h_"},
			at = @At(value = "INVOKE", target = "Lcom/hbm/entity/effect/EntityFalloutRain;getBiomeChange(DILnet/minecraft/world/biome/BiomeGenBase;)Lnet/minecraft/world/biome/BiomeGenBase;", remap = false),
			require = 1
	)
	private BiomeGenBase leafia$onGetBiomeChange(double distPercent, int scale, BiomeGenBase original) {
		return FalloutHooks.getBiomeChange(distPercent, scale, original, this.leafia$digammaFallout, this.leafia$endothermicFallout);
	}
}
