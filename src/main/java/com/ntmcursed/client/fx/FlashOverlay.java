// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;

/** Full screen white that holds for the first stretch of its duration and then fades over the last 100 ticks. */
final class FlashOverlay {

	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

	private static int ticks;

	private FlashOverlay() { }

	static void trigger(int duration) {
		ticks = duration;
	}

	static void clear() {
		ticks = 0;
	}

	static void tick() {
		if(ticks > 0) ticks--;
	}

	static void render(ScaledResolution res, float partialTicks) {

		if(ticks <= 0) return;

		float alpha = Math.max(0.0F, Math.min(1.0F, (ticks - partialTicks) / 100.0F));
		Minecraft.getMinecraft().renderEngine.bindTexture(LitParticle.SOLID);

		GL11.glPushAttrib(ATTRIB_BITS);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);

		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuads();
		tess.addVertexWithUV(0.0D, res.getScaledHeight_double(), 0.0D, 0.0D, 1.0D);
		tess.addVertexWithUV(res.getScaledWidth_double(), res.getScaledHeight_double(), 0.0D, 1.0D, 1.0D);
		tess.addVertexWithUV(res.getScaledWidth_double(), 0.0D, 0.0D, 1.0D, 0.0D);
		tess.addVertexWithUV(0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
		tess.draw();

		GL11.glPopAttrib();
	}
}
