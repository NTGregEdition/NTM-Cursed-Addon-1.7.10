package com.ntmcursed.contents.machines.reactors.rbmk.debris;

import com.hbm.particle.ParticleCoolingTower;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

import java.util.Random;

@SideOnly(Side.CLIENT)
public class ParticleRBMKSmoke extends ParticleCoolingTower {

	private static final ResourceLocation TEXTURE = new ResourceLocation("hbm:textures/particle/contrail.png");

	private float baseScale = 1.0F;
	private float maxScale = 1.0F;

	public ParticleRBMKSmoke(World world, double x, double y, double z) {
		super(Minecraft.getMinecraft().getTextureManager(), world, x, y, z);
	}

	@Override
	public void setBaseScale(float f) {
		this.baseScale = f;
	}

	@Override
	public void setMaxScale(float f) {
		this.maxScale = f;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (this.particleMaxAge > 0) {
			this.particleScale = baseScale + (maxScale - baseScale) * (float) Math.pow((float) this.particleAge / this.particleMaxAge, 1.5D);
		}
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public void renderParticle(Tessellator tes, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);

		GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_ENABLE_BIT);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
		GL11.glDepthMask(true);
		RenderHelper.disableStandardItemLighting();

		float scale = 0.75F * this.particleScale;
		Random urandom = new Random(this.hashCode());

		tes.startDrawingQuads();
		for (int ii = 0; ii < 6; ii++) {
			float pX = (float) ((this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks - interpPosX) + urandom.nextGaussian() * 0.5D);
			float pY = (float) ((this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks - interpPosY) + urandom.nextGaussian() * 0.5D);
			float pZ = (float) ((this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks - interpPosZ) + urandom.nextGaussian() * 0.5D);

			float shade = urandom.nextFloat() * 0.4F;
			this.particleRed = shade;
			this.particleGreen = shade;
			this.particleBlue = shade;

			tes.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
			tes.setNormal(0.0F, 1.0F, 0.0F);
			tes.setBrightness(this.getBrightnessForRender(partialTicks));

			tes.addVertexWithUV(pX - rotationX * scale - rotationXY * scale, pY - rotationZ * scale, pZ - rotationYZ * scale - rotationXZ * scale, 1.0D, 1.0D);
			tes.addVertexWithUV(pX - rotationX * scale + rotationXY * scale, pY + rotationZ * scale, pZ - rotationYZ * scale + rotationXZ * scale, 1.0D, 0.0D);
			tes.addVertexWithUV(pX + rotationX * scale + rotationXY * scale, pY + rotationZ * scale, pZ + rotationYZ * scale + rotationXZ * scale, 0.0D, 0.0D);
			tes.addVertexWithUV(pX + rotationX * scale - rotationXY * scale, pY - rotationZ * scale, pZ + rotationYZ * scale - rotationXZ * scale, 0.0D, 1.0D);
		}
		tes.draw();

		GL11.glPopAttrib();
	}
}
