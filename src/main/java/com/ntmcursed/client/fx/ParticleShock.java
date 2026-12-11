// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import com.hbm.render.util.BeamPronter;
import com.hbm.render.util.BeamPronter.EnumBeamType;
import com.hbm.render.util.BeamPronter.EnumWaveType;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/** Lightning bolt thrown by an overloaded core: a polyline of beams that flickers for four ticks. */
final class ParticleShock extends LitParticle {

	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;
	private static final int OUTER_COLOR = 0x5B1D00;
	private static final int INNER_COLOR = 0x7F7F7F;

	/** Flat xyz triples in world coordinates. */
	private final float[] points;

	ParticleShock(World world, double x, double y, double z, float[] points) {
		super(world, x, y, z);
		this.points = points;
		this.particleMaxAge = 4;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {

		// A quarter of the frames are skipped, which makes the bolt flicker
		if(this.rand.nextInt(4) < 1) return;

		resetInterp(partialTicks);

		GL11.glPushAttrib(ATTRIB_BITS);
		int last = -1;

		for(int i = 0; i + 2 < this.points.length; i += 3) {

			if(last >= 0) {
				double dx = this.points[i] - this.points[last];
				double dy = this.points[i + 1] - this.points[last + 1];
				double dz = this.points[i + 2] - this.points[last + 2];
				if(dx * dx + dy * dy + dz * dz < 0.01D) continue;

				GL11.glPushMatrix();
				GL11.glTranslated(this.points[last] - interpPosX, this.points[last + 1] - interpPosY, this.points[last + 2] - interpPosZ);
				BeamPronter.prontBeam(Vec3.createVectorHelper(dx, dy, dz), EnumWaveType.SPIRAL, EnumBeamType.SOLID, OUTER_COLOR, INNER_COLOR, 0, 1, 0.0F, 2, 0.25F);
				GL11.glPopMatrix();
			}

			last = i;
		}

		GL11.glPopAttrib();
	}
}
