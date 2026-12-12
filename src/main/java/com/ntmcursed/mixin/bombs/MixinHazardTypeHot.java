package com.ntmcursed.mixin.bombs;

import com.hbm.hazard.type.HazardTypeHot;
import com.ntmcursed.hooks.bombs.HazardHooks;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HazardTypeHot.class, remap = false)
public class MixinHazardTypeHot {
	@Inject(method = "onUpdate", at = @At("TAIL"), require = 1)
	private void leafia$onUpdate(EntityLivingBase target, float level, ItemStack stack, CallbackInfo ci) {
		if (target instanceof EntityPlayer && HazardHooks.hotWarningCallback != null) {
			HazardHooks.hotWarningCallback.accept((EntityPlayer) target);
		}
	}
}
