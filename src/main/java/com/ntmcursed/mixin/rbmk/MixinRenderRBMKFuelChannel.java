package com.ntmcursed.mixin.rbmk;

import com.hbm.render.tileentity.RenderRBMKFuelChannel;
import com.ntmcursed.hooks.rbmk.RBMKRenderHooks;
import com.ntmcursed.interfaces.rbmk.IMixinTileEntityRBMKBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(value = RenderRBMKFuelChannel.class, remap = false)
public class MixinRenderRBMKFuelChannel {

	@Inject(method = {"renderTileEntityAt", "func_147500_a"}, at = @At("HEAD"), require = 1, remap = false, cancellable = true)
	private void leafia$onRenderHead(TileEntity te, double x, double y, double z, float partialTicks, CallbackInfo ci) {
		if (!RBMKRenderHooks.isRenderingJumping()
			&& te instanceof IMixinTileEntityRBMKBase
			&& ((IMixinTileEntityRBMKBase) te).leafia$jumpHeight() > 0.0D) {
			ci.cancel();
			return;
		}
		RBMKRenderHooks.setCurrentFuelChannelTE(te);
	}

	@Inject(method = {"renderTileEntityAt", "func_147500_a"}, at = @At("RETURN"), require = 1, remap = false)
	private void leafia$onRenderReturn(TileEntity te, double x, double y, double z, float partialTicks, CallbackInfo ci) {
		RBMKRenderHooks.setCurrentFuelChannelTE(null);
	}

	@Redirect(
		method = {"renderTileEntityAt", "func_147500_a"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/Tessellator;setColorRGBA_F(FFFF)V",
			remap = false
		),
		require = 0,
		remap = false
	)
	private void leafia$colorCherenkovDev(Tessellator instance, float r, float g, float b, float a) {
		RBMKRenderHooks.applyCherenkovColor(instance, r, g, b, a);
	}

	@Redirect(
		method = {"renderTileEntityAt", "func_147500_a"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/Tessellator;func_78369_a(FFFF)V",
			remap = false
		),
		require = 0,
		remap = false
	)
	private void leafia$colorCherenkovObf(Tessellator instance, float r, float g, float b, float a) {
		RBMKRenderHooks.applyCherenkovColor(instance, r, g, b, a);
	}
}
