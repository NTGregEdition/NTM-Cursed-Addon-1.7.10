package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Flat grey smoke puff drawn with NTM's contrail sprite, a port of Leafia's ParticleBasicSmoke. Drawn through everything, like the original. */
final class ParticleBasicSmoke extends LitParticle {

	private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/particle/contrail.png");

	/** Half the width of the quad, in blocks. */
	float scale = 1.0F;
	float alphaMultiplier = 1.0F;
	int maxAge;
	private int age;

	ParticleBasicSmoke(World world, double x, double y, double z) {
		super(world, x, y, z);
		this.maxAge = 100 + this.rand.nextInt(40);
		this.particleRed = 0.25F;
		this.particleGreen = 0.25F;
		this.particleBlue = 0.25F;
		this.motionX = 0.0D;
		this.motionY = 0.0D;
		this.motionZ = 0.0D;
	}

	@Override
	public void onUpdate() {

		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;

		this.particleAlpha = (1.0F - (float) this.age / (float) this.maxAge) * this.alphaMultiplier;
		this.age++;
		if(this.age >= this.maxAge) this.setDead();

		this.motionX *= 0.7599999785423279D;
		this.motionY *= 0.7599999785423279D;
		this.motionZ *= 0.7599999785423279D;
		this.posX += this.motionX;
		this.posY += this.motionY;
		this.posZ += this.motionZ;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {

		resetInterp(partialTicks);
		Minecraft.getMinecraft().renderEngine.bindTexture(TEXTURE);
		begin(GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDisable(GL11.GL_DEPTH_TEST);

		tess.startDrawingQuads();
		tess.setBrightness(0xF000F0);
		tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
		quad(tess, relX(partialTicks), relY(partialTicks), relZ(partialTicks), this.scale, rotX, rotXZ, rotZ, rotYZ, rotXY);
		tess.draw();

		end();
	}
}
