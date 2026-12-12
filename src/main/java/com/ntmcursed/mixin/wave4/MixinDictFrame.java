package com.ntmcursed.mixin.wave4;

import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.material.MaterialShapes;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DictFrame.class, remap = false)
public class MixinDictFrame {

	@Shadow
	public String[] mats;

	@Shadow
	private float hazMult;

	@Inject(method = "makeObject", at = @At("RETURN"), require = 1)
	private void leafia$onMakeObject(MaterialShapes shape, Object[] objects, CallbackInfoReturnable<DictFrame> cir) {
		Wave4Hooks.onDictFrameMakeObject((DictFrame) (Object) this, shape, mats, hazMult);
	}
}
