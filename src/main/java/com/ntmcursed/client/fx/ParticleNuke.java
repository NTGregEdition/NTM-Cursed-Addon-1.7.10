// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import org.lwjgl.opengl.GL11;

import com.hbm.main.ResourceManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/** Expanding white sphere of a core detonation. It whites the screen out once its surface passes the player. */
final class ParticleNuke extends LitParticle {

	private static final int FADE_TICKS = 20;
	private static final int FLASH_FADE_TICKS = 100;

	private final int radius;
	private final int flashTime;
	private boolean reachedPlayer;

	ParticleNuke(World world, double x, double y, double z, int radius, int maxAge, int flashTime) {
		super(world, x, y, z);
		this.radius = radius;
		this.flashTime = flashTime;
		this.particleMaxAge = Math.max(maxAge, 1);
	}

	/** Diameter after the given age; fast at first, settling on the full size. */
	private float scale(float age) {
		float progress = Math.min(age / this.particleMaxAge, 1.0F);
		return (1.0F - (1.0F - progress) * (1.0F - progress)) * this.radius * 2.0F;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {

		resetInterp(partialTicks);
		Minecraft.getMinecraft().renderEngine.bindTexture(SOLID);
		begin(GL11.GL_ONE);
		// The sphere spans hundreds of blocks, so fog would swallow it, and the inside is left to the screen flash
		GL11.glDisable(GL11.GL_FOG);
		GL11.glEnable(GL11.GL_CULL_FACE);

		float fade = (this.particleAge - (this.particleMaxAge - FADE_TICKS)) / (float) FADE_TICKS;
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F - Math.max(fade, 0.0F));

		float scale = scale(this.particleAge + partialTicks);

		GL11.glPushMatrix();
		GL11.glTranslatef(relX(partialTicks), relY(partialTicks), relZ(partialTicks));
		GL11.glScalef(scale, scale, scale);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glPopMatrix();

		end();

		EntityPlayer player = Minecraft.getMinecraft().thePlayer;

		if(!this.reachedPlayer && player != null) {
			// The client player's posY is already at eye level in 1.7.10
			double dx = this.posX - player.posX;
			double dy = this.posY - player.posY;
			double dz = this.posZ - player.posZ;
			double half = scale / 2.0D;

			if(half * half >= dx * dx + dy * dy + dz * dz) {
				this.reachedPlayer = true;
				FlashOverlay.trigger(FLASH_FADE_TICKS + this.flashTime);
			}
		}
	}
}
