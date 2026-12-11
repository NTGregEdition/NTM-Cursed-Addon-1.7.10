package com.ntmcursed.mixin.early;
import com.ntmcursed.hooks.EarlyMixinHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.EntityLivingBase;

@SideOnly(Side.CLIENT)
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal {

	@Inject(
		method = "renderEntities(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/client/renderer/culling/ICamera;F)V",
		at = @At("HEAD")
	)
	private void leafia$onRenderEntities(EntityLivingBase renderViewEntity, ICamera camera, float partialTicks, CallbackInfo ci) {
		EarlyMixinHooks.Client.onRenderEntities((RenderGlobal) (Object) this, renderViewEntity, camera, partialTicks);
	}
}
