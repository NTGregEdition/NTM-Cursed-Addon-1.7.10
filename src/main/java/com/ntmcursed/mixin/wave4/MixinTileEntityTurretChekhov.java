package com.ntmcursed.mixin.wave4;

import com.hbm.tileentity.turret.TileEntityTurretBaseNT;
import com.hbm.tileentity.turret.TileEntityTurretChekhov;
import com.ntmcursed.interfaces.wave4.IMixinTileEntityTurretBaseNT;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityTurretChekhov.class, remap = false)
public abstract class MixinTileEntityTurretChekhov {

	@Inject(
		method = "updateFiringTick",
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/tileentity/turret/TileEntityTurretChekhov;getFirstConfigLoaded()Lcom/hbm/items/weapon/sedna/BulletConfig;",
			shift = Shift.AFTER
		),
		cancellable = true,
		require = 1
	)
	private void leafia$onUpdateFiringTick(CallbackInfo ci) {
		TileEntityTurretBaseNT self = (TileEntityTurretBaseNT) (Object) this;
		if (self.target != null && ((IMixinTileEntityTurretBaseNT) self).leafia$detectFriendlyFire(self.target)) {
			ci.cancel();
		}
	}
}
