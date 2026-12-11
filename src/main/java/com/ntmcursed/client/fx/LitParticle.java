// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Particle of the lit layer. The renderer binds no texture and starts no batch there, so every particle draws its own geometry. */
abstract class LitParticle extends EntityFX {

	static final ResourceLocation SOLID = new ResourceLocation("ntmcursed", "textures/solid.png");

	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

	private static float lightX;
	private static float lightY;

	LitParticle(World world, double x, double y, double z) {
		super(world, x, y, z);
		this.noClip = true;
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public void onUpdate() {

		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;

		if(this.particleAge++ >= this.particleMaxAge) this.setDead();
	}

	/** The lit layer is drawn before vanilla refreshes the shared camera position, so every particle sets it itself. */
	static void resetInterp(float partialTicks) {
		EntityLivingBase view = Minecraft.getMinecraft().renderViewEntity;
		interpPosX = view.lastTickPosX + (view.posX - view.lastTickPosX) * partialTicks;
		interpPosY = view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks;
		interpPosZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * partialTicks;
	}

	final float relX(float partialTicks) {
		return (float) (this.prevPosX + (this.posX - this.prevPosX) * partialTicks - interpPosX);
	}

	final float relY(float partialTicks) {
		return (float) (this.prevPosY + (this.posY - this.prevPosY) * partialTicks - interpPosY);
	}

	final float relZ(float partialTicks) {
		return (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * partialTicks - interpPosZ);
	}

	/** Unlit, depth-write off blending; the lightmap is forced to full brightness for untextured-light geometry such as models. */
	static void begin(int destinationFactor) {
		lightX = OpenGlHelper.lastBrightnessX;
		lightY = OpenGlHelper.lastBrightnessY;
		GL11.glPushAttrib(ATTRIB_BITS);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, destinationFactor);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDepthMask(false);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
	}

	static void end() {
		GL11.glPopAttrib();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}

	/** Camera-facing quad centred on x/y/z, laid out like vanilla's particle quad. */
	static void quad(Tessellator tess, float x, float y, float z, float size, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {
		tess.addVertexWithUV(x - rotX * size - rotYZ * size, y - rotXZ * size, z - rotZ * size - rotXY * size, 1.0D, 1.0D);
		tess.addVertexWithUV(x - rotX * size + rotYZ * size, y + rotXZ * size, z - rotZ * size + rotXY * size, 1.0D, 0.0D);
		tess.addVertexWithUV(x + rotX * size + rotYZ * size, y + rotXZ * size, z + rotZ * size + rotXY * size, 0.0D, 0.0D);
		tess.addVertexWithUV(x + rotX * size - rotYZ * size, y - rotXZ * size, z + rotZ * size - rotXY * size, 0.0D, 1.0D);
	}
}
