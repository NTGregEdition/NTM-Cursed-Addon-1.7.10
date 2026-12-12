package com.ntmcursed.mixin.rbmk;

import com.hbm.particle.ParticleRBMKMush;
import com.ntmcursed.interfaces.rbmk.IMixinParticleRBMKMush;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(value = ParticleRBMKMush.class, remap = false)
public abstract class MixinParticleRBMKMush extends EntityFX implements IMixinParticleRBMKMush {

	@Unique private boolean leafia$isPink = false;

	protected MixinParticleRBMKMush(World world, double x, double y, double z) {
		super(world, x, y, z);
	}

	@Redirect(
		method = {"renderParticle", "func_70539_a"},
		at = @At(
			value = "INVOKE",
			target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
			ordinal = 0,
			remap = false
		),
		require = 1,
		remap = false
	)
	private void leafia$tintPink(float r, float g, float b, float a) {
		GL11.glColor4f(1.0F, leafia$isPink ? 0.0F : 1.0F, 1.0F, 1.0F);
	}

	@Inject(method = {"renderParticle", "func_70539_a"}, at = @At("RETURN"), remap = false)
	private void leafia$resetState(Tessellator tes, float partialTicks, float f2, float f3, float f4, float f5, float f6, CallbackInfo ci) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glDepthMask(true);
		GL11.glDisable(GL11.GL_BLEND);
	}

	@Override
	public boolean isPink() {
		return leafia$isPink;
	}

	@Override
	public void setPink(boolean value) {
		leafia$isPink = value;
	}
}
