package com.ntmcursed.mixin.wave4;

import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.bomb.TileEntityLaunchPadBase;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityLaunchPadBase.class, remap = false)
public abstract class MixinTileEntityLaunchPadBase extends TileEntityMachineBase {

	@Shadow
	public abstract double getLaunchOffset();

	protected MixinTileEntityLaunchPadBase(int scount) {
		super(scount);
	}

	@Inject(method = "instantiateMissile", at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$instantiateCustomNukeMissile(int targetX, int targetZ, CallbackInfoReturnable<Entity> cir) {
		TileEntityLaunchPadBase pad = (TileEntityLaunchPadBase) (Object) this;
		if (Wave4Hooks.isCustomNukeMissileSlot(pad)) {
			cir.setReturnValue(Wave4Hooks.instantiateCustomNukeMissile(pad, targetX, targetZ, getLaunchOffset()));
		}
	}
}
