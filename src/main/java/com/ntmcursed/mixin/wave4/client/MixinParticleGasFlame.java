package com.ntmcursed.mixin.wave4.client;

import com.hbm.particle.ParticleGasFlame;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;

@SideOnly(Side.CLIENT)
@Mixin(value = ParticleGasFlame.class, remap = false)
public class MixinParticleGasFlame extends EntitySmokeFX {

	protected MixinParticleGasFlame(World world, double x, double y, double z, double vx, double vy, double vz, float scale) {
		super(world, x, y, z, vx, vy, vz, scale);
	}

	@Override
	public void renderParticle(Tessellator tes, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {
		tes.draw();
		boolean prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		tes.startDrawingQuads();
		super.renderParticle(tes, partialTicks, rotX, rotXZ, rotZ, rotYZ, rotXY);
		tes.draw();
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.003921569F);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		if (!prevBlend) {
			GL11.glDisable(GL11.GL_BLEND);
		}
		tes.startDrawingQuads();
	}
}
