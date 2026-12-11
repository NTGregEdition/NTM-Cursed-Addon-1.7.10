// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.render;

import java.util.Random;

import org.lwjgl.opengl.GL11;

import com.hbm.main.ResourceManager;
import com.hbm.render.util.RenderSparks;
import com.hbm.tileentity.machine.TileEntityCore;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.client.fx.CoreAnim;
import com.ntmcursed.client.fx.CoreClientLogic;
import com.ntmcursed.client.fx.GlitchJitter;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcCore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * The core itself: standby sphere, the orb that shrinks while the core collapses, the instability ring of the final phase,
 * the per-core effects and the jammer beam. Backport of DFCCoreRender.
 */
public class DfcCoreRender extends TileEntitySpecialRenderer {

	private static final int CORE_SINGULARITY = 0;
	private static final int CORE_WORMHOLE = 1;
	private static final int CORE_EYE_OF_HARMONY = 2;
	private static final int CORE_GLITCH = 3;

	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

	private static final double DRACONIC_START = 2.0D;
	private static final int DRACONIC_SEGMENTS = 6;
	private static final int DRACONIC_RESOLUTION = 8;
	private static final double DRACONIC_END_RADIUS = 0.3D;

	/** NTM's renderer, used while the DFC rework is switched off. */
	private final TileEntitySpecialRenderer fallback;

	public DfcCoreRender(TileEntitySpecialRenderer fallback) {
		this.fallback = fallback;
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {

		if(fallback != null && CursedConfig.disableAddonDFC) {
			fallback.renderTileEntityAt(te, x, y, z, partialTicks);
			return;
		}

		TileEntityCore core = (TileEntityCore) te;
		DfcCoreState s = ((IDfcCore) core).dfcState();
		World world = core.getWorldObj();

		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;

		GL11.glPushAttrib(ATTRIB_BITS);

		if(s.destroyed || s.temperature < 100.0D) {
			renderStandby(core, world, s, x, y, z);
		} else {

			GL11.glPushMatrix();
			GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
			renderOrb(core, s, world, partialTicks);
			GL11.glPopMatrix();

			if(s.coreType == CORE_GLITCH) shakeNearGlitch(core, world);
		}

		if(s.hasJammer) renderJammer(core, s, x, y, z, world);

		GL11.glPopAttrib();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}

	/** Jitters textures for the frame and, until the matrix is reset, everything drawn after the core. Deliberate, it is the glitch core's effect. */
	private static void shakeNearGlitch(TileEntityCore core, World world) {

		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		double dx = core.xCoord + 0.5D - player.posX;
		double dy = core.yCoord + 0.5D - player.posY;
		double dz = core.zCoord + 0.5D - player.posZ;
		double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

		float closeness = (float) MathHelper.clamp_double(1.0D - (distance - 3.0D) / 125.0D, 0.0D, 1.0D);
		float modifier = closeness * closeness * closeness;
		float modifier2 = (float) Math.pow(closeness, 12.0D);

		float mul = 0.05F;
		Random random = world.rand;
		GlitchJitter.set((float) random.nextGaussian() * mul * modifier2, (float) random.nextGaussian() * mul * modifier2, (float) random.nextGaussian() * mul * modifier2);

		GL11.glTranslatef((random.nextFloat() - 0.5F) * modifier, (random.nextFloat() - 0.5F) * modifier, (random.nextFloat() - 0.5F) * modifier);
	}

	private static void renderJammer(TileEntityCore core, DfcCoreState s, double x, double y, double z, World world) {

		double vx = s.jammerX - core.xCoord;
		double vy = s.jammerY - core.yCoord;
		double vz = s.jammerZ - core.zCoord;
		int segments = (int) Math.sqrt(vx * vx + vy * vy + vz * vz);
		long time = world.getTotalWorldTime();

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		DfcBeam.draw(vx, vy, vz, DfcBeam.Wave.RANDOM, DfcBeam.Type.SOLID, 0xFF8000, 0xFF8000, (int) (time % 1000L), segments, 0.5F, 1, 0.2F);
		DfcBeam.draw(vx, vy, vz, DfcBeam.Wave.RANDOM, DfcBeam.Type.SOLID, 0x00BFFF, 0x00BFFF, (int) ((time + 500L) % 1000L), segments, 0.5F, 1, 0.2F);
		GL11.glPopMatrix();
	}

	private static void renderStandby(TileEntityCore core, World world, DfcCoreState s, double x, double y, double z) {

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_CULL_FACE);
		DfcModels.bind(DfcModels.TEX_SOLID);
		GL11.glScalef(0.25F, 0.25F, 0.25F);

		double temperature = s.temperature;
		float brightness = (float) Math.pow(temperature / 100.0D, 1.5D);
		float normalized = (float) temperature / 100.0F;
		float red = 0.1F + brightness * 0.9F;
		GL11.glColor3f(red, red, red);
		ResourceManager.sphere_uv.renderAll();

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glScalef(1.25F, 1.25F, 1.25F);
		GL11.glColor3f(red, 0.2F + (normalized * 0.25F + brightness * 0.75F) * 0.8F, 0.4F + normalized * 0.6F);
		ResourceManager.sphere_uv.renderAll();
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_LIGHTING);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

		if(world.rand.nextInt(50) == 0) {
			for(int spark = 0; spark < 6; spark++) {
				boolean wide = (spark & 1) != 0;
				int seed = (int) System.currentTimeMillis() / (wide ? 50 : 100) + (spark / 2) * 10000;
				RenderSparks.renderSpark(seed, 0.0D, 0.0D, 0.0D, wide ? 3.0F : 1.5F, 5, 10, 0x00FFFF, 0xFFFFFF);
			}
		}

		GL11.glPopMatrix();
	}

	private static void renderOrb(TileEntityCore core, DfcCoreState s, World world, float partialTicks) {

		CoreAnim anim = CoreClientLogic.anim(s);

		int color = core.color;
		float r = (color >> 16 & 255) / 255.0F;
		float g = (color >> 8 & 255) / 255.0F;
		float b = (color & 255) / 255.0F;

		int colorCatalyst = s.colorCatalyst;
		float rC = (colorCatalyst >> 16 & 255) / 255.0F;
		float gC = (colorCatalyst >> 8 & 255) / 255.0F;
		float bC = (colorCatalyst & 255) / 255.0F;

		float scale = (float) Math.log(s.temperature / 50.0D + 1.0D) + 0.5F;
		double rot = 0.0D;

		if(s.collapsing > 0.97D) {
			double percent = (s.collapsing - 0.97D) / 0.03D;
			double eased = expoIn(percent);
			scale *= (float) (1.0D - eased);
			rot = eased * 1000.0D;
		}

		boolean deformed = s.coreType == CORE_EYE_OF_HARMONY || s.coreType == CORE_GLITCH;

		GL11.glPushMatrix();
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glDisable(GL11.GL_LIGHTING);

		GL11.glPushMatrix();
		GL11.glScalef(scale, scale, scale);
		GL11.glEnable(GL11.GL_CULL_FACE);
		DfcModels.bind(DfcModels.TEX_SOLID_EMISSIVE);

		if(anim.ringAlpha > 0.0F) {
			GL11.glPushMatrix();
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glScalef(0.025F, 0.025F, 0.025F);
			GL11.glColor4f(rC, gC, bC, anim.ringAlpha);
			float ringTurn = anim.ringAngle + anim.ringSpin * partialTicks;
			GL11.glPushMatrix();
			GL11.glRotatef(ringTurn, 0.0F, 1.0F, 0.0F);
			DfcModels.INSTABILITY_RING.renderPart("InstabilityInnerRing");
			GL11.glPopMatrix();
			GL11.glRotatef(ringTurn, 0.0F, -1.0F, 0.0F);
			DfcModels.INSTABILITY_RING.renderPart("InstabilityRing");
			GL11.glEnable(GL11.GL_CULL_FACE);
			GL11.glPopMatrix();
		}

		GL11.glColor4f(r, g, b, 1.0F);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

		GL11.glRotatef((float) rot, 1.0F, 1.0F, 1.0F);
		GL11.glScalef(0.5F, 0.5F, 0.5F);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glScalef(2.0F, 2.0F, 2.0F);

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

		if(deformed) GL11.glScalef(0.5F, 0.5F, 0.5F);

		for(int i = 6; i <= 10; i++) {
			GL11.glPushMatrix();
			GL11.glScalef(i * 0.1F, i * 0.1F, i * 0.1F);
			if(deformed) DfcModels.DEFORMED_SPHERE[world.rand.nextInt(10)].renderAll();
			else ResourceManager.sphere_ruv.renderAll();
			GL11.glPopMatrix();
		}

		GL11.glPopMatrix();

		GL11.glPushMatrix();
		if(s.coreType == CORE_SINGULARITY) {
			renderSingularity(scale);
		} else if(s.coreType == CORE_EYE_OF_HARMONY) {
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glPushMatrix();
			GL11.glRotatef(anim.angle + partialTicks * anim.lightRotateSpeed, 1.0F, 1.0F, 1.0F);
			FlashMesh.draw(0.024F + world.rand.nextFloat() * 0.001F, 20.0D, 1.0F, r, g, b);
			GL11.glEnable(GL11.GL_CULL_FACE);
			GL11.glPopMatrix();
		}
		GL11.glPopMatrix();

		if(s.coreType == CORE_WORMHOLE) renderWormhole(core, s, rC, gC, bC, scale, partialTicks);

		GL11.glPopMatrix();
	}

	private static void renderSingularity(float scale) {

		GL11.glPushMatrix();
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glColor3f(0.11F, 0.11F, 0.11F);
		float hole = -scale * 1.15F;
		GL11.glScalef(hole, hole, hole);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glPopMatrix();

		GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glColor4f(0.529F, 0.722F, 1.0F, 0.5F);
		double tr = positiveModulo(System.currentTimeMillis() / 1000.0D, 3000.0D) / 2.0D * Math.PI;
		double add = 0.4D;
		GL11.glRotatef((float) (tr / 3.0D * (180.0D / Math.PI)), 0.0F, 1.0F, 2.0F);

		for(int d = 0; d < 16; d++) {
			GL11.glPushMatrix();
			double t = tr + add * d;
			GL11.glRotatef((float) (-smoothLinear(Math.abs(positiveModulo(t / 3.0D / Math.PI, 2.0D) - 1.0D), 0.5D) * 180.0D * 3.0D), 0.0F, 0.0F, 1.0F);
			GL11.glRotatef((float) (Math.sin(t / 3.0D) * 135.0D), 0.0F, 1.0F, 0.0F);
			GL11.glTranslated(0.0D, 0.0D, -scale * 1.4D / 2.0D);
			GL11.glScalef(-0.25F, -0.25F, -0.25F);
			ResourceManager.sphere_ruv.renderAll();
			GL11.glPopMatrix();
		}
	}

	private static void renderWormhole(TileEntityCore core, DfcCoreState s, float rC, float gC, float bC, float scale, float partialTicks) {

		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glColor4f(rC, gC, bC, 1.0F);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDepthMask(false);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

		DfcCoreState.PosBuffer previous = s.prevComponents;

		for(int i = 0; i < previous.count; i++) {
			double rx = previous.x(i) - core.xCoord;
			double ry = previous.y(i) - core.yCoord;
			double rz = previous.z(i) - core.zCoord;
			double length = Math.sqrt(rx * rx + ry * ry + rz * rz);
			if(length < 1.0E-4D) continue;
			renderDraconic(rx / length, ry / length, rz / length, scale, length - 2.5D, partialTicks);
		}

		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDepthMask(true);
	}

	/** Funnel of scrolling noise from the core toward a component, wide at the core and thin at the component. */
	private static void renderDraconic(double fx, double fy, double fz, double scale, double distance, float partialTicks) {

		double startRadius = scale * 0.5D;

		// Orthonormal basis around the beam axis f: right = f x up(0,1,0), up = right x f
		double horizontal = Math.sqrt(fx * fx + fz * fz);
		double rx = 1.0D;
		double ry = 0.0D;
		double rz = 0.0D;
		if(horizontal > 1.0E-6D) {
			rx = -fz / horizontal;
			rz = fx / horizontal;
		}
		double ux = ry * fz - rz * fy;
		double uy = rz * fx - rx * fz;
		double uz = rx * fy - ry * fx;

		DfcModels.bind(DfcModels.TEX_NOISE);
		GL11.glShadeModel(GL11.GL_SMOOTH);

		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		float movement = (Minecraft.getMinecraft().thePlayer.ticksExisted + partialTicks) * 0.005F * 10.0F;
		GL11.glTranslatef(0.0F, movement, 0.0F);
		GL11.glMatrixMode(GL11.GL_MODELVIEW);

		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();

		for(int i = 0; i < DRACONIC_SEGMENTS; i++) {

			double ratio0 = i / (double) DRACONIC_SEGMENTS;
			double ratio1 = (i + 1) / (double) DRACONIC_SEGMENTS;
			double along0 = DRACONIC_START + distance * ratio0;
			double along1 = DRACONIC_START + distance * ratio1;
			double radius0 = startRadius + (DRACONIC_END_RADIUS - startRadius) * Math.sqrt(ratio0);
			double radius1 = startRadius + (DRACONIC_END_RADIUS - startRadius) * Math.sqrt(ratio1);

			for(int j = 0; j < DRACONIC_RESOLUTION; j++) {

				double angle0 = j / (double) DRACONIC_RESOLUTION * Math.PI * 2.0D;
				double angle1 = (j + 1) / (double) DRACONIC_RESOLUTION * Math.PI * 2.0D;
				double cos0 = Math.cos(angle0);
				double sin0 = Math.sin(angle0);
				double cos1 = Math.cos(angle1);
				double sin1 = Math.sin(angle1);

				tessellator.setColorRGBA_F(0.173F, 0.549F, 0.788F, (float) ratio1);
				tessellator.addVertexWithUV(fx * along1 + radius1 * (ux * cos0 + rx * sin0), fy * along1 + radius1 * (uy * cos0 + ry * sin0), fz * along1 + radius1 * (uz * cos0 + rz * sin0), 0.0D, 1.0D);
				tessellator.addVertexWithUV(fx * along1 + radius1 * (ux * cos1 + rx * sin1), fy * along1 + radius1 * (uy * cos1 + ry * sin1), fz * along1 + radius1 * (uz * cos1 + rz * sin1), 1.0D, 1.0D);
				tessellator.setColorRGBA_F(0.173F, 0.549F, 0.788F, (float) ratio0);
				tessellator.addVertexWithUV(fx * along0 + radius0 * (ux * cos1 + rx * sin1), fy * along0 + radius0 * (uy * cos1 + ry * sin1), fz * along0 + radius0 * (uz * cos1 + rz * sin1), 1.0D, 0.0D);
				tessellator.addVertexWithUV(fx * along0 + radius0 * (ux * cos0 + rx * sin0), fy * along0 + radius0 * (uy * cos0 + ry * sin0), fz * along0 + radius0 * (uz * cos0 + rz * sin0), 0.0D, 0.0D);
			}
		}

		tessellator.draw();

		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glLoadIdentity();
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
	}

	private static double expoIn(double x) {
		return x <= 0.0D ? 0.0D : Math.pow(2.0D, (x - 1.0D) * 10.0D);
	}

	private static double positiveModulo(double numerator, double denominator) {
		return (numerator % denominator + denominator) % denominator;
	}

	/** Sine-smoothed linear ramp from the addon's MathLeafia. */
	private static double smoothLinear(double x, double scale) {

		if(x > 1.0D) x = 1.0D;
		else if(x < 0.0D) x = 0.0D;
		if(scale < 1.0E-6D) return x;

		double smoothingStartOffset = 0.5D - scale / 2.0D;
		double initialInclination = Math.PI / (scale * 2.0D);
		double peak = smoothingStartOffset * 2.0D * initialInclination + 1.0D;
		double waveHeight = 0.5D / peak;

		if(x <= 0.5D - smoothingStartOffset) return (1.0D - Math.cos(2.0D * x * initialInclination)) * waveHeight;
		if(x >= 0.5D + smoothingStartOffset) return Math.sin(2.0D * (x - (0.5D + smoothingStartOffset)) * initialInclination) * waveHeight + (1.0D - waveHeight);
		return (x - 0.5D) * initialInclination / peak + 0.5D;
	}
}
