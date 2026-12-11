// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Big flickering flare around a pulser that is charging; it lives two ticks and is only drawn in the first half of each. */
final class ParticlePulserOvercharge extends LitParticle {

	private static final ResourceLocation TEXTURE = new ResourceLocation("ntmcursed", "textures/particle/overcharge.png");

	private final float cos;
	private final float sin;

	ParticlePulserOvercharge(World world, double x, double y, double z) {
		super(world, x, y, z);
		this.particleScale = 7.0F + this.rand.nextFloat() * 3.0F;
		this.particleRed = 1.0F;
		this.particleGreen = 1.0F;
		this.particleBlue = 1.0F;
		this.particleAlpha = 1.0F;
		this.particleMaxAge = 1;

		double angle = this.rand.nextDouble() * Math.PI * 4.0D;
		this.cos = (float) Math.cos(angle);
		this.sin = (float) Math.sin(angle);
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {

		if(partialTicks >= 0.5F) return;

		resetInterp(partialTicks);
		Minecraft.getMinecraft().renderEngine.bindTexture(TEXTURE);
		begin(GL11.GL_ONE);

		float size = 0.1F * this.particleScale;

		// Camera right (rotX, 0, rotZ) and up (rotYZ, rotXZ, rotXY) axes, turned around the view direction
		float rightX = (rotX * this.cos + rotYZ * this.sin) * size;
		float rightY = rotXZ * this.sin * size;
		float rightZ = (rotZ * this.cos + rotXY * this.sin) * size;
		float upX = (rotYZ * this.cos - rotX * this.sin) * size;
		float upY = rotXZ * this.cos * size;
		float upZ = (rotXY * this.cos - rotZ * this.sin) * size;

		float x = relX(partialTicks);
		float y = relY(partialTicks);
		float z = relZ(partialTicks);

		tess.startDrawingQuads();
		tess.setBrightness(0xF000F0);
		tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
		tess.addVertexWithUV(x - rightX - upX, y - rightY - upY, z - rightZ - upZ, 0.0D, 1.0D);
		tess.addVertexWithUV(x - rightX + upX, y - rightY + upY, z - rightZ + upZ, 1.0D, 1.0D);
		tess.addVertexWithUV(x + rightX + upX, y + rightY + upY, z + rightZ + upZ, 1.0D, 0.0D);
		tess.addVertexWithUV(x + rightX - upX, y + rightY - upY, z + rightZ - upZ, 0.0D, 0.0D);
		tess.draw();

		end();
	}
}
