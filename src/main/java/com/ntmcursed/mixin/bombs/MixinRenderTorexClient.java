package com.ntmcursed.mixin.bombs;

import com.hbm.render.entity.effect.RenderTorex;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SideOnly(Side.CLIENT)
@Mixin(value = RenderTorex.class, remap = false)
public abstract class MixinRenderTorexClient extends Render {
	@Redirect(
			method = {"doRender", "func_76986_a"},
			at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslated(DDD)V", remap = false),
			require = 1
	)
	private void leafia$onDoRenderTranslate(double x, double y, double z) {
		GL11.glTranslated(x, y, z);
	}
}
