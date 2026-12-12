package com.ntmcursed.mixin.bombs;

import com.hbm.entity.effect.EntityCloudFleija;
import com.ntmcursed.contents.effects.folkvangr.EntityNukeFolkvangr;
import com.ntmcursed.hooks.bombs.FolkvangrHooks;
import com.ntmcursed.hooks.bombs.FolkvangrHooks.CloudState;
import com.ntmcursed.interfaces.bombs.IMixinEntityCloudFleija;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityCloudFleija.class, remap = false)
public abstract class MixinEntityCloudFleija extends Entity implements IMixinEntityCloudFleija, FolkvangrHooks.CloudStateProvider {
	@Shadow
	public float scale;

	@Shadow
	public abstract int getMaxAge();

	@Unique
	private final CloudState leafia$state = new CloudState();

	protected MixinEntityCloudFleija(World world) {
		super(world);
	}

	@Inject(method = "<init>*", at = @At("TAIL"), require = 1)
	private void leafia$onInit(CallbackInfo ci) {
		if (!this.worldObj.isRemote) {
			FolkvangrHooks.tryBindAuto(this, this, leafia$state);
		}
	}

	@Inject(method = {"entityInit", "func_70088_a"}, at = @At("TAIL"), require = 1)
	private void leafia$onEntityInit(CallbackInfo ci) {
		FolkvangrHooks.onEntityInit(this, leafia$state);
	}

	@Inject(method = {"onUpdate", "func_70071_h_"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onUpdate(CallbackInfo ci) {
		super.onUpdate();
		this.scale = FolkvangrHooks.onCloudUpdate(this, this, leafia$state, this.scale, this.getMaxAge(), false);
		ci.cancel();
	}

	@Override
	public boolean getIsAntischrab() {
		return leafia$state.isAntischrab;
	}

	@Override
	public IMixinEntityCloudFleija setAntischrab() {
		leafia$state.isAntischrab = true;
		this.dataWatcher.updateObject(FolkvangrHooks.DW_ANTISCHRAB, Byte.valueOf((byte) 1));
		return this;
	}

	@Override
	public float getScale() {
		return this.scale;
	}

	@Override
	public void setScale(float value) {
		this.scale = value;
	}

	@Override
	public EntityNukeFolkvangr getBound() {
		return leafia$state.bound;
	}

	@Override
	public void setBound(EntityNukeFolkvangr value) {
		leafia$state.bound = value;
	}

	@Override
	public float getTickrate() {
		return leafia$state.tickrate;
	}

	@Override
	public boolean isFinished() {
		return this.dataWatcher.getWatchableObjectByte(FolkvangrHooks.DW_FINISHED) != 0;
	}

	@Override
	public int getMaxSize() {
		return this.getMaxAge();
	}

	@Override
	public CloudState leafia$getCloudState() {
		return leafia$state;
	}
}
