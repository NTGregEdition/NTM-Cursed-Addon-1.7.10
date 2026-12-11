// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2025-2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.render;

import java.util.Random;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;

/** Layered square-section beams along the +Y axis of the current matrix, turned to face a skeleton vector. Backport of the addon's LCEBeamPronter. */
public final class DfcBeam {

	public enum Wave { RANDOM, SPIRAL, STRAIGHT }

	public enum Type { SOLID, LINE }

	private static final Random RANDOM = new Random();
	private static final int[] COLUMN = {0, 2, 2, 0, 1, 3, 3, 1, 0, 1, 1, 0, 2, 3, 3, 2};
	private static final int MAX_LAYERS = 16;
	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT;

	private static final int[] COLORS = new int[MAX_LAYERS];
	private static final float[] RADII = new float[MAX_LAYERS];

	private DfcBeam() { }

	/** Fullbright additive beam toward (sx, sy, sz); the caller owns the matrix and the bound texture state is restored afterwards. */
	public static void draw(double sx, double sy, double sz, Wave wave, Type type, int outerColor, int innerColor, int start, int segments, float spinRadius, int layers, float thickness) {

		if(segments < 1) return;
		int usedLayers = Math.min(Math.max(layers, 1), MAX_LAYERS);

		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;

		GL11.glPushAttrib(ATTRIB_BITS);
		GL11.glPushMatrix();

		float yaw = (float) (Math.atan2(sx, sz) * 180.0D / Math.PI);
		float horizontal = MathHelper.sqrt_double(sx * sx + sz * sz);
		float pitch = (float) (Math.atan2(sy, horizontal) * 180.0D / Math.PI);
		GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
		GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
		GL11.glRotatef(pitch - 90.0F, 1.0F, 0.0F, 0.0F);

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDepthMask(type != Type.SOLID);

		if(type == Type.SOLID) {
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
			GL11.glDisable(GL11.GL_CULL_FACE);
			prepareLayers(usedLayers, thickness, innerColor, outerColor);
		}

		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(type == Type.LINE ? GL11.GL_LINES : GL11.GL_QUADS);

		double length = Math.sqrt(sx * sx + sy * sy + sz * sz);
		double step = length / segments;
		double previousX = 0.0D;
		double previousY = 0.0D;
		double previousZ = 0.0D;
		float angle = (float) Math.PI * start / 180.0F;
		float startCosine = MathHelper.cos(angle);
		float startSine = MathHelper.sin(angle);
		RANDOM.setSeed(start);

		for(int index = 0; index <= segments; index++) {

			double x = 0.0D;
			double y = step * index;
			double z = 0.0D;

			if(wave == Wave.SPIRAL) {
				float turn = (float) Math.PI * 45.0F / 180.0F * index;
				float cosine = MathHelper.cos(turn);
				float sine = MathHelper.sin(turn);
				double firstX = spinRadius * (double) startCosine;
				double firstZ = -spinRadius * (double) startSine;
				x = firstX * cosine + firstZ * sine;
				z = firstZ * cosine - firstX * sine;
			} else if(wave == Wave.RANDOM && index != 0 && index != segments) {
				double radius = spinRadius * (double) RANDOM.nextFloat();
				float turn = (float) (Math.PI * 2.0D * RANDOM.nextFloat());
				x = radius * MathHelper.cos(turn);
				z = -radius * MathHelper.sin(turn);
				if(RANDOM.nextInt(3) == 0) continue;
			}

			if(index > 0 && type == Type.LINE) {
				tessellator.setColorOpaque_I(outerColor);
				tessellator.addVertex(x, y, z);
				tessellator.addVertex(previousX, previousY, previousZ);
			} else if(index > 0) {
				for(int layer = 0; layer < usedLayers; layer++) column(tessellator, previousX, previousZ, x, z, previousY, y, RADII[layer], COLORS[layer]);
			}

			previousX = x;
			previousY = y;
			previousZ = z;
		}

		if(type == Type.LINE) {
			tessellator.setColorOpaque_I(innerColor);
			tessellator.addVertex(0.0D, 0.0D, 0.0D);
			tessellator.addVertex(0.0D, length, 0.0D);
		}

		tessellator.draw();

		GL11.glPopMatrix();
		GL11.glPopAttrib();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}

	private static void column(Tessellator tessellator, double firstX, double firstZ, double secondX, double secondZ, double top, double bottom, float radius, int color) {

		tessellator.setColorOpaque_I(color);

		for(int i = 0; i < COLUMN.length; i++) {
			int corner = COLUMN[i];
			boolean first = (i & 3) < 2;
			tessellator.addVertex((first ? firstX : secondX) + ((corner & 1) == 0 ? radius : -radius), first ? top : bottom, (first ? firstZ : secondZ) + ((corner & 2) == 0 ? radius : -radius));
		}
	}

	private static void prepareLayers(int layers, float thickness, int innerColor, int outerColor) {

		float radius = thickness / layers;

		for(int i = 0; i < layers; i++) {
			COLORS[i] = layers == 1 ? outerColor : mix(innerColor, outerColor, i / (float) (layers - 1));
			RADII[i] = radius * (i + 1);
		}
	}

	private static int mix(int from, int to, float t) {

		int r = (int) ((from >> 16 & 255) + ((to >> 16 & 255) - (from >> 16 & 255)) * t);
		int g = (int) ((from >> 8 & 255) + ((to >> 8 & 255) - (from >> 8 & 255)) * t);
		int b = (int) ((from & 255) + ((to & 255) - (from & 255)) * t);
		return r << 16 | g << 8 | b;
	}
}
