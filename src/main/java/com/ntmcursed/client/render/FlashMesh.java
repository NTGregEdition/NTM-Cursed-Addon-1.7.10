// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.render;

import java.util.Random;

import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;

/** Burst of three-sided rays with fixed seeded orientations, drawn as one batch. Backport of the addon's SeededFlashMesh. */
public final class FlashMesh {

	private static final int COUNT = 300;
	private static final int STRIDE = 11;
	private static final double[] X = {-0.866D, 0.866D, 0.0D};
	private static final double[] Z = {-0.5D, -0.5D, 1.0D};
	private static final int[] EDGES = {0, 1, 1, 2, 2, 0};
	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;
	private static final float[] RAYS = create();

	private FlashMesh() { }

	private static float[] create() {

		float[] rays = new float[COUNT * STRIDE];
		Random random = new Random(432L);
		Matrix4f orientation = new Matrix4f();
		Vector3f[] axes = {new Vector3f(1, 0, 0), new Vector3f(0, 1, 0), new Vector3f(0, 0, 1)};
		int[] order = {0, 1, 2, 0, 1};

		for(int ray = 0; ray < COUNT; ray++) {
			for(int axis : order) Matrix4f.rotate((float) Math.toRadians(random.nextFloat() * 360.0F), axes[axis], orientation, orientation);

			int offset = ray * STRIDE;
			rays[offset] = orientation.m00;
			rays[offset + 1] = orientation.m01;
			rays[offset + 2] = orientation.m02;
			rays[offset + 3] = orientation.m10;
			rays[offset + 4] = orientation.m11;
			rays[offset + 5] = orientation.m12;
			rays[offset + 6] = orientation.m20;
			rays[offset + 7] = orientation.m21;
			rays[offset + 8] = orientation.m22;
			rays[offset + 9] = random.nextFloat() * 20.0F + 5.0F + 10.0F;
			rays[offset + 10] = random.nextFloat() * 2.0F + 1.0F + 2.0F;
		}

		return rays;
	}

	/** Draws around the current origin, additive and fullbright; GL state is restored afterwards. */
	public static void draw(float scale, double intensity, float alpha, float red, float green, float blue) {

		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;

		GL11.glPushAttrib(ATTRIB_BITS);
		GL11.glPushMatrix();
		GL11.glScalef(0.2F, 0.2F, 0.2F);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glDepthMask(false);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(GL11.GL_TRIANGLES);

		float multiplier = (float) (intensity * scale);

		for(int ray = 0; ray < COUNT; ray++) {

			int offset = ray * STRIDE;
			float length = RAYS[offset + 9] * multiplier;
			float width = RAYS[offset + 10] * multiplier;

			for(int vertex = 0; vertex < EDGES.length; vertex++) {

				if((vertex & 1) == 0) {
					tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, alpha);
					tessellator.addVertex(0.0D, 0.0D, 0.0D);
				}

				int corner = EDGES[vertex];
				double x = X[corner] * width;
				double z = Z[corner] * width;
				tessellator.setColorRGBA_F(red, green, blue, 0.0F);
				tessellator.addVertex(RAYS[offset] * x + RAYS[offset + 3] * length + RAYS[offset + 6] * z,
						RAYS[offset + 1] * x + RAYS[offset + 4] * length + RAYS[offset + 7] * z,
						RAYS[offset + 2] * x + RAYS[offset + 5] * length + RAYS[offset + 8] * z);
			}
		}

		tessellator.draw();

		GL11.glPopMatrix();
		GL11.glPopAttrib();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}
}
