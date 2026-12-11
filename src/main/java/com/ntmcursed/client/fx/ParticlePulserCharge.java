// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Glow that is drawn into the front of a charging pulser, shrinking back onto a point just ahead of it. */
final class ParticlePulserCharge extends LitParticle {

	private static final ResourceLocation TEXTURE = new ResourceLocation("ntmcursed", "textures/particle/glow.png");
	private static final float BASE_SCALE = 0.25F;

	private final double startX;
	private final double startY;
	private final double startZ;
	private final double startDistance;
	private final double dirX;
	private final double dirY;
	private final double dirZ;

	ParticlePulserCharge(World world, double x, double y, double z) {
		super(world, x, y, z);
		this.startX = x;
		this.startY = y;
		this.startZ = z;
		this.particleRed = 1.0F;
		this.particleGreen = 1.0F;
		this.particleBlue = 1.0F;
		this.particleAlpha = 1.0F;
		this.startDistance = this.rand.nextDouble() * 0.25D + 0.35D;
		this.particleMaxAge = 3 + this.rand.nextInt(3);

		// Unit +Z turned by a random yaw and then a random pitch
		double yaw = this.rand.nextDouble() * Math.PI * 2.0D;
		double pitch = this.rand.nextDouble() * Math.PI * 2.0D;
		this.dirX = Math.sin(yaw);
		this.dirY = Math.cos(yaw) * Math.sin(pitch);
		this.dirZ = Math.cos(yaw) * Math.cos(pitch);

		move(1.0D);
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
	}

	private void move(double ratio) {
		double ease = Math.sin(ratio * Math.PI / 2.0D);
		this.posX = this.startX + this.dirX * ease * this.startDistance;
		this.posY = this.startY + this.dirY * ease * this.startDistance;
		this.posZ = this.startZ + this.dirZ * ease * this.startDistance;
		this.particleScale = (float) (ease * BASE_SCALE);
	}

	@Override
	public void onUpdate() {

		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		this.particleAge += 2;

		if(this.particleAge >= this.particleMaxAge) this.setDead();
		else move(1.0D - this.particleAge / (double) this.particleMaxAge);
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {

		resetInterp(partialTicks);
		Minecraft.getMinecraft().renderEngine.bindTexture(TEXTURE);
		begin(GL11.GL_ONE);

		tess.startDrawingQuads();
		tess.setBrightness(0xF000F0);
		tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
		quad(tess, relX(partialTicks), relY(partialTicks), relZ(partialTicks), this.particleScale, rotX, rotXZ, rotZ, rotYZ, rotXY);
		tess.draw();

		end();
	}
}
