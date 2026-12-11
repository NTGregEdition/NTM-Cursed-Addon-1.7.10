// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import com.hbm.main.ResourceManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

/** Glowing sphere thrown out in the colour of the catalyst when a core ignites or collapses. */
final class ParticleDfc extends LitParticle {

	ParticleDfc(World world, double x, double y, double z, float red, float green, float blue) {
		super(world, x, y, z);
		this.motionX = (this.rand.nextFloat() - 0.5F) * 3.0D;
		this.motionY = (this.rand.nextFloat() - 0.5F) * 3.0D;
		this.motionZ = (this.rand.nextFloat() - 0.5F) * 3.0D;
		this.particleRed = red;
		this.particleGreen = green;
		this.particleBlue = blue;
		this.particleMaxAge = (int) (8.0D / (this.rand.nextDouble() * 0.8D + 0.2D)) + 4;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		this.posX += this.motionX;
		this.posY += this.motionY;
		this.posZ += this.motionZ;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {

		resetInterp(partialTicks);
		Minecraft.getMinecraft().renderEngine.bindTexture(SOLID);
		begin(GL11.GL_ONE);
		GL11.glColor4f(this.particleRed, this.particleGreen, this.particleBlue, 1.0F);
		GL11.glPushMatrix();
		GL11.glTranslatef(relX(partialTicks), relY(partialTicks), relZ(partialTicks));
		GL11.glScalef(0.2F, 0.2F, 0.2F);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glPopMatrix();
		end();
	}
}
