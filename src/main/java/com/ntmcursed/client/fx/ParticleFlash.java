// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import com.ntmcursed.client.render.FlashMesh;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

/** Burst of light rays that swells over ticksIn and fades over ticksOut. */
final class ParticleFlash extends LitParticle {

	private final float maxScale;
	private final int ticksIn;
	private final int ticksOut;

	ParticleFlash(World world, double x, double y, double z, float maxScale, int ticksIn, int ticksOut) {
		super(world, x, y, z);
		this.maxScale = maxScale;
		this.ticksIn = Math.max(ticksIn, 1);
		this.ticksOut = Math.max(ticksOut, 1);
		this.particleMaxAge = this.ticksIn + this.ticksOut;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {

		resetInterp(partialTicks);

		float elapsed = this.particleAge + partialTicks;
		float envelope = elapsed < this.ticksIn ? elapsed / this.ticksIn : 1.0F - (elapsed - this.ticksIn) / this.ticksOut;
		envelope = Math.max(envelope, 0.0F);

		GL11.glPushMatrix();
		GL11.glTranslatef(relX(partialTicks), relY(partialTicks), relZ(partialTicks));
		float scale = 0.05F * this.maxScale * (float) Math.pow(envelope, 0.75D);
		GL11.glScalef(scale, scale, scale);
		FlashMesh.draw(1.0F, 20.0D, 1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPopMatrix();
	}
}
