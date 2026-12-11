// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import com.hbm.main.ResourceManager;
import com.ntmcursed.dfc.Frame;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

/** Orb that arcs out of an Eye of Harmony core and falls back into it along a tilted orbit. */
final class ParticleEyeOfHarmony extends LitParticle {

	private final double centerX;
	private final double centerY;
	private final double centerZ;
	/** Right and front axes of the orbit's frame; the arc turns the front axis around the up axis. */
	private final double[] right;
	private final double[] front;
	private final float flyAngle;
	private final float flyHeight;
	private final float speed;
	private float percentage;

	ParticleEyeOfHarmony(World world, double x, double y, double z, float red, float green, float blue, float scale) {
		super(world, x, y, z);
		this.centerX = x;
		this.centerY = y;
		this.centerZ = z;
		this.particleRed = red;
		this.particleGreen = green;
		this.particleBlue = blue;
		this.flyHeight = (this.rand.nextFloat() * 0.5F + 0.75F) * scale;
		this.flyAngle = this.rand.nextFloat() * 180.0F + 90.0F;
		this.speed = 1.0F / (this.rand.nextFloat() * 20.0F + 20.0F);

		// Tilt the orbit: yaw first, then pitch and roll
		Frame frame = new Frame(x, y, z).rotateY(this.rand.nextDouble() * 360.0D).rotateX(this.rand.nextGaussian() * 15.0D).rotateZ(this.rand.nextGaussian() * 15.0D);
		this.right = frame.right;
		this.front = frame.front;
	}

	@Override
	public void onUpdate() {
		this.percentage += this.speed;
		if(this.percentage >= 1.0F) this.setDead();
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {

		resetInterp(partialTicks);

		float progress = this.percentage + partialTicks * this.speed;
		double turn = Math.toRadians(progress * this.flyAngle);
		double cos = Math.cos(turn);
		double sin = Math.sin(turn);
		double distance = this.flyHeight * Math.sin(progress * Math.PI);

		double x = this.centerX + (this.front[0] * cos - this.right[0] * sin) * distance;
		double y = this.centerY + (this.front[1] * cos - this.right[1] * sin) * distance;
		double z = this.centerZ + (this.front[2] * cos - this.right[2] * sin) * distance;

		Minecraft.getMinecraft().renderEngine.bindTexture(SOLID);
		begin(GL11.GL_ONE);
		GL11.glColor4f(this.particleRed, this.particleGreen, this.particleBlue, 1.0F);
		GL11.glPushMatrix();
		GL11.glTranslated(x - interpPosX, y - interpPosY, z - interpPosZ);
		GL11.glScalef(0.2F, 0.2F, 0.2F);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glPopMatrix();
		end();
	}
}
