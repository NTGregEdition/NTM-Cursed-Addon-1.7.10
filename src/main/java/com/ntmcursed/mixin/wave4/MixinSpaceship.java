package com.ntmcursed.mixin.wave4;

import com.hbm.world.dungeon.Spaceship;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import net.minecraft.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Spaceship.class, remap = false)
public class MixinSpaceship {

	@Shadow
	Block Block6;

	@Inject(method = "<init>", at = @At("TAIL"), require = 1)
	private void leafia$replacePwrFuel(CallbackInfo ci) {
		if (Wave2PwrCoreRegistrar.PWR.element != null) {
			this.Block6 = Wave2PwrCoreRegistrar.PWR.element;
		}
	}
}
