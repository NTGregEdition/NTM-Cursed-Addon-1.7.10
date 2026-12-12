package com.ntmcursed.mixin.rbmk;

import com.hbm.render.tileentity.RenderRBMKControlRod;
import com.ntmcursed.hooks.rbmk.RBMKRenderHooks;
import com.ntmcursed.interfaces.rbmk.IMixinTileEntityRBMKBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(value = RenderRBMKControlRod.class, remap = false)
public class MixinRenderRBMKControlRod {

	@Inject(method = {"renderTileEntityAt", "func_147500_a"}, at = @At("HEAD"), require = 1, remap = false, cancellable = true)
	private void leafia$onRender(TileEntity te, double x, double y, double z, float partialTicks, CallbackInfo ci) {
		if (!RBMKRenderHooks.isRenderingJumping()
			&& te instanceof IMixinTileEntityRBMKBase
			&& ((IMixinTileEntityRBMKBase) te).leafia$jumpHeight() > 0.0D) {
			ci.cancel();
		}
	}
}
