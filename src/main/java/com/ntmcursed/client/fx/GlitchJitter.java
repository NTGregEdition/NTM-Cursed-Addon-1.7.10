// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
import net.minecraft.client.Minecraft;

/** The glitch core's texture jitter: a texture-matrix offset set while the core renders and consumed at the end of the frame. */
public final class GlitchJitter {

	private static float x;
	private static float y;
	private static float z;

	public static void set(float jitterX, float jitterY, float jitterZ) {
		x = jitterX;
		y = jitterY;
		z = jitterZ;
	}

	@SubscribeEvent
	public void onRenderTick(RenderTickEvent event) {

		if(event.phase != Phase.END || Minecraft.getMinecraft().thePlayer == null) return;

		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glLoadIdentity();
		GL11.glTranslatef(x, y, z);
		x = 0.0F;
		y = 0.0F;
		z = 0.0F;
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
	}
}
