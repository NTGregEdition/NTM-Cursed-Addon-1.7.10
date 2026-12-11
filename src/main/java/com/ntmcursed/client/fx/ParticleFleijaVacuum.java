// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Haze that is sucked into a collapsing core. It thins out and shrinks as it nears the centre. */
final class ParticleFleijaVacuum extends LitParticle {

	private static final ResourceLocation TEXTURE = new ResourceLocation("hbm", "textures/particle/particle_base.png");

	private static final double VACUUM_START = 10.0D;
	private static final double VACUUM_FORCE = 0.1D;
	private static final double FORCE_MULTIPLIER = 1.75D;
	private static final int LIFETIME = 20 * 10;

	private final double centerX;
	private final double centerY;
	private final double centerZ;
	private final double vacuumEnd;
	private final float baseScale;
	private final float baseAlpha;
	private final double startDistance;

	ParticleFleijaVacuum(World world, double x, double y, double z, float scale, float alpha, double centerX, double centerY, double centerZ, double range) {
		super(world, x, y, z);
		this.centerX = centerX;
		this.centerY = centerY;
		this.centerZ = centerZ;
		this.vacuumEnd = range;
		this.particleScale = scale;
		this.baseScale = scale;
		this.particleRed = this.particleGreen = this.particleBlue = 0.9F + this.rand.nextFloat() * 0.05F;
		this.particleAlpha = alpha;
		this.baseAlpha = alpha;
		this.motionX = 0.0D;
		this.motionY = 0.0D;
		this.motionZ = 0.0D;
		this.startDistance = distanceToCenter();
	}

	private double distanceToCenter() {
		double dx = this.posX - this.centerX;
		double dy = this.posY - this.centerY;
		double dz = this.posZ - this.centerZ;
		return Math.sqrt(dx * dx + dy * dy + dz * dz);
	}

	@Override
	public void onUpdate() {

		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;

		double distance = distanceToCenter();
		double inner = VACUUM_START / 2.0D;
		double ratio = MathHelper.clamp_double((distance - inner) / Math.max(this.startDistance - inner, 1.0E-4D), 0.0D, 1.0D);
		this.particleScale = this.baseScale * (float) Math.pow(ratio, 0.1D);
		this.particleAlpha = this.baseAlpha * (float) Math.pow(1.0D - ratio, 0.5D);

		if(distance >= 1.0E-4D) {
			double force = 1.0D - MathHelper.clamp_double((distance - VACUUM_START) / (this.vacuumEnd - VACUUM_START), 0.0D, 1.0D);
			double pull = VACUUM_FORCE * FORCE_MULTIPLIER * force / distance;
			this.motionX += (this.centerX - this.posX) * pull;
			this.motionY += (this.centerY - this.posY) * pull;
			this.motionZ += (this.centerZ - this.posZ) * pull;
		}

		this.posX += this.motionX;
		this.posY += this.motionY;
		this.posZ += this.motionZ;

		if(++this.particleAge >= LIFETIME || distance < inner) this.setDead();
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {

		resetInterp(partialTicks);
		Minecraft.getMinecraft().renderEngine.bindTexture(TEXTURE);
		begin(GL11.GL_ONE_MINUS_SRC_ALPHA);

		tess.startDrawingQuads();
		tess.setBrightness(getBrightnessForRender(partialTicks));
		tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
		quad(tess, relX(partialTicks), relY(partialTicks), relZ(partialTicks), this.particleScale, rotX, rotXZ, rotZ, rotYZ, rotXY);
		tess.draw();

		end();
	}
}
