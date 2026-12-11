package com.ntmcursed.mixin.controlpanel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;

import net.minecraft.tileentity.TileEntity;

@Mixin(value = TileEntityLoadedBase.class, remap = false)
public abstract class MixinTileEntityLoadedBase extends TileEntity {

	@Inject(method = {"invalidate", "func_145843_s"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onInvalidate(CallbackInfo ci) {
		if(this instanceof IControllable && this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).removeControllable((IControllable) this);
		}
	}

	@Inject(method = "onChunkUnload", at = @At("HEAD"), remap = false)
	private void ntmcursed$onChunkUnload(CallbackInfo ci) {
		if(this instanceof IControllable && this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).removeControllable((IControllable) this);
		}
	}
}
