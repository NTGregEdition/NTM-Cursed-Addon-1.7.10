// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.render;

import java.util.HashMap;
import java.util.Map;

import org.lwjgl.opengl.GL11;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.tileentity.machine.TileEntityCoreInjector;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.DfcAim;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcComponent;
import com.ntmcursed.dfc.IDfcCore;
import com.ntmcursed.dfc.IDfcReceiver;
import com.ntmcursed.dfc.IDfcStabilizer;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.tile.TileCEmitter;
import com.ntmcursed.dfc.tile.TileExchanger;
import com.ntmcursed.dfc.tile.TilePulser;

import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** Draws every DFC component with the addon's models: core part, frame on the open faces, arms on the front and the beam toward the core. Backport of DFCComponentRender. */
public class DfcComponentRender extends TileEntitySpecialRenderer {

	static final int KIND_CEMITTER = 0;
	static final int KIND_EMITTER = 1;
	static final int KIND_ABSORBER = 2;
	static final int KIND_REINFORCED = 3;
	static final int KIND_INJECTOR = 4;
	static final int KIND_STABILIZER = 5;
	static final int KIND_EXCHANGER = 6;
	static final int KIND_PULSER = 7;

	// Face order of EnumFacing: down, up, north, south, west, east
	private static final int DOWN = 0;
	private static final int UP = 1;
	private static final int NORTH = 2;
	private static final int SOUTH = 3;
	private static final int WEST = 4;
	private static final int EAST = 5;
	private static final int[][] NORMAL = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
	/** Face for each horizontal index: south, west, north, east. */
	private static final int[] HORIZONTAL = {SOUTH, WEST, NORTH, EAST};
	private static final int[] HORIZONTAL_INDEX = {-1, -1, 2, 0, 1, 3};

	private static final double FACE_THRESHOLD = 0.15D;
	private static final int PULSER_READY = DfcCoreState.DETONATION_TICKS - 1;
	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

	private static final ResourceLocation HADRON = new ResourceLocation("hbm", "textures/particle/hadron.png");
	private static final Map<Item, ResourceLocation> LENS_TEXTURES = new HashMap<Item, ResourceLocation>();

	/** NTM's renderer for its own components, used while the DFC rework is switched off; null for the addon's tiles. */
	private final TileEntitySpecialRenderer fallback;

	public DfcComponentRender(TileEntitySpecialRenderer fallback) {
		this.fallback = fallback;
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {

		if(!(te instanceof IDfcComponent)) return;

		if(fallback != null && CursedConfig.disableAddonDFC) {
			fallback.renderTileEntityAt(te, x, y, z, partialTicks);
			return;
		}

		int kind = kindOf(te);
		if(kind < 0) return;

		HFRWavefrontObject model = modelOf(kind);
		ResourceLocation texture = textureOf(kind);

		DfcAim aim = ((IDfcComponent) te).dfcAim();
		aim.resolve(te);
		double ux = aim.dirX;
		double uy = aim.dirY;
		double uz = aim.dirZ;

		World world = te.getWorldObj();
		long time = world.getTotalWorldTime();
		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;

		TileEntityCore core = aim.core;
		if(core != null && core.isInvalid()) core = null;
		DfcCoreState state = core == null ? null : ((IDfcCore) core).dfcState();
		double range = core == null ? 0.0D : Math.sqrt(sq(core.xCoord - te.xCoord) + sq(core.yCoord - te.yCoord) + sq(core.zCoord - te.zCoord));

		GL11.glPushAttrib(ATTRIB_BITS);
		DfcModels.bind(texture);
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);

		double yaw = ux == 0.0D && uz == 0.0D ? 0.0D : Math.toDegrees(Math.atan2(-ux, -uz));
		double pitch = Math.toDegrees(Math.atan2(uy, Math.sqrt(ux * ux + uz * uz)));
		GL11.glRotated(yaw, 0.0D, 1.0D, 0.0D);
		GL11.glRotated(pitch, 1.0D, 0.0D, 0.0D);
		model.renderPart("Core");
		renderGlow(model, kind, "Core");

		if(kind == KIND_REINFORCED) {
			GL11.glPushMatrix();
			GL11.glRotatef(-(time * 36L % 360L) - partialTicks * 720.0F, 0.0F, 0.0F, 1.0F);
			model.renderPart("Fan");
			GL11.glPopMatrix();
		}

		if(kind == KIND_STABILIZER) renderStabilizer(te, model, texture, range, time);

		if(kind == KIND_EMITTER || kind == KIND_CEMITTER) {
			if(aim.beamActive && aim.beamLength > 0.0F) renderEmitterBeam(te, kind, aim.beamLength, time);
		}

		if(kind == KIND_INJECTOR && range > 0.0D) renderInjectorBeams((TileEntityCoreInjector) te, range, time);

		if(kind == KIND_ABSORBER || kind == KIND_REINFORCED) {
			if(core != null && state != null) renderAbsorberBeams(te, core, state, world, partialTicks, time);
		}

		if(kind == KIND_EXCHANGER && range > 0.0D) renderExchangerBeams(range, time);

		if(kind == KIND_PULSER) renderPulser((TilePulser) te, model, texture, state, range, time, partialTicks, lightX, lightY);

		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glPopMatrix();

		renderFrames(model, kind, ux, uy, uz, lightX, lightY);

		if(kind == KIND_PULSER && state != null && ((TilePulser) te).isOn && state.detonationTimer >= PULSER_READY) renderHadron(ux, uy, uz);

		GL11.glPopMatrix();
		GL11.glPopAttrib();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}

	private static void renderStabilizer(TileEntity te, HFRWavefrontObject model, ResourceLocation texture, double range, long time) {

		IDfcStabilizer stabilizer = (IDfcStabilizer) te;

		if(stabilizer.dfcHasLens()) {

			int outer = stabilizer.dfcLensOuter();
			int inner = stabilizer.dfcLensInner();

			GL11.glEnable(GL11.GL_BLEND);
			DfcModels.bind(lensTexture(stabilizer.dfcLensItemId()));
			GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_SRC_COLOR);
			model.renderPart("lens");
			DfcModels.bind(texture);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glDisable(GL11.GL_BLEND);

			if(range > 0.0D && stabilizer.dfcActive()) {
				int spin = (int) time * -8 % 360;
				int segments = (int) Math.round(range * 3.0D);
				DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.STRAIGHT, DfcBeam.Type.SOLID, outer, inner, 0, 1, 0.0F, 2, 0.125F);
				DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.SPIRAL, DfcBeam.Type.SOLID, outer, inner, spin, segments, 0.125F, 2, 0.04F);
				DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.SPIRAL, DfcBeam.Type.SOLID, outer, inner, spin + 180, segments, 0.125F, 2, 0.04F);
			}
		}

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glAlphaFunc(GL11.GL_ALWAYS, 0.0F);
		model.renderPart("Glass");
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		GL11.glDisable(GL11.GL_BLEND);
		renderGlow(model, KIND_STABILIZER, "Glass");
	}

	/** Fullbright copy of the part in the addon's "_e" texture, which the original leaves to OptiFine's emissive suffix. */
	static void renderGlow(HFRWavefrontObject model, int kind, String part) {

		ResourceLocation glow = glowOf(kind, part);
		if(glow == null) return;

		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;

		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
		DfcModels.bind(glow);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		model.renderPart(part);
		GL11.glPopAttrib();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
		DfcModels.bind(textureOf(kind));
	}

	private static ResourceLocation glowOf(int kind, String part) {

		switch(kind) {
		case KIND_EMITTER: return part.equals("Core") ? DfcModels.TEX_EMITTER_E : null;
		case KIND_CEMITTER: return part.equals("Core") ? DfcModels.TEX_CEMITTER_E : null;
		case KIND_INJECTOR: return part.equals("Arm") ? DfcModels.TEX_INJECTOR_E : null;
		case KIND_STABILIZER: return part.equals("Core") || part.equals("Glass") ? DfcModels.TEX_STABILIZER_E : null;
		default: return null;
		}
	}

	private static void renderEmitterBeam(TileEntity te, int kind, double range, long time) {

		float width;
		int colorA = 0x401500;
		int colorB = 0x5B1D00;

		if(kind == KIND_CEMITTER) {
			width = (float) Math.max(1.0D, Math.log10(((TileCEmitter) te).output()) - 6.0D) / 8.0F;
			colorA = 0x281332;
			colorB = 0x110165;
		} else {
			width = (float) Math.max(1.0D, Math.log10(((TileEntityCoreEmitter) te).prev) - 6.0D) / 8.0F;
		}

		int seed = (int) time % 1000;
		int segments = (int) (0.3F * range / width);
		DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.STRAIGHT, DfcBeam.Type.SOLID, colorA, 0x7F7F7F, 0, 1, 0.0F, 2, width);
		DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.RANDOM, DfcBeam.Type.SOLID, colorA, 0x7F7F7F, seed, segments, width * 0.75F, 2, width * 0.5F);
		DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.RANDOM, DfcBeam.Type.SOLID, colorB, 0x7F7F7F, seed + 1, segments, width * 0.75F, 2, width * 0.5F);
	}

	private static void renderInjectorBeams(TileEntityCoreInjector injector, double range, long time) {

		int spin = (int) time * -2 % 360;
		int segments = (int) Math.round(range);

		if(injector.tanks[0].getFill() > 0) {
			DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.SPIRAL, DfcBeam.Type.SOLID, injector.tanks[0].getTankType().getColor(), 0x7F7F7F, spin, segments, 0.09F, 3, 0.0625F);
		}

		if(injector.tanks[1].getFill() > 0) {
			DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.SPIRAL, DfcBeam.Type.SOLID, injector.tanks[1].getTankType().getColor(), 0x7F7F7F, spin + 180, segments, 0.09F, 3, 0.0625F);
		}
	}

	private static void renderAbsorberBeams(TileEntity te, TileEntityCore core, DfcCoreState state, World world, float partialTicks, long time) {

		IDfcReceiver receiver = (IDfcReceiver) te;

		double mspk = state.expellingSpk * 20.0D / Math.max(state.absorberCount, 1) * receiver.dfcLevel();
		// The beam flickers with a random factor so the spikes do not repeat
		mspk *= world.rand.nextDouble() * 99.0D + 1.0D;
		mspk = Math.min(100000.0D, mspk);

		int distance = (int) Math.round(Math.sqrt(sq(te.xCoord - core.xCoord) + sq(te.yCoord - core.yCoord) + sq(te.zCoord - core.zCoord)));
		GL11.glTranslated(0.0D, 0.0D, -distance);

		if(mspk <= 0.0D) return;

		int beams = (int) Math.pow(mspk / 200.0D, 0.5D) + 1;
		float growth = (float) (Math.pow(mspk / 1000.0D, 0.25D) - 1.0D);

		for(int i = 0; i < beams; i++) {
			int seed = (int) Math.floorMod(time * 3L + (int) (partialTicks / 7.0F) + i + 33L, 1500L);
			DfcBeam.draw(0.0D, 0.0D, distance - 0.5D, DfcBeam.Wave.RANDOM, DfcBeam.Type.SOLID, 0x5B1D00, 0x7F7F7F, seed, distance * (i + 1), 0.2F + growth * 0.025F, 3, 0.1F + 0.0666F * growth);
		}
	}

	private static void renderExchangerBeams(double range, long time) {

		int segments = (int) (range * 3.0D);
		float spinRadius = 0.125F / 1.5F;
		DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.SPIRAL, DfcBeam.Type.SOLID, 0x9B4100, 0x9B4100, (int) time * -25 % 360, segments, spinRadius, 1, 0.01F);
		DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.SPIRAL, DfcBeam.Type.SOLID, 0x9B4100, 0x9B4100, (int) time * -15 % 360 + 180, segments, spinRadius, 1, 0.01F);
		DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.SPIRAL, DfcBeam.Type.SOLID, 0x9B4100, 0x9B4100, (int) time * -5 % 360 + 180, segments, spinRadius, 1, 0.01F);
		DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.STRAIGHT, DfcBeam.Type.SOLID, 0xFFD000, 0xFFD000, 0, 1, 0.0F, 1, 0.01F);
		DfcModels.bind(DfcModels.TEX_EXCHANGER);
	}

	private static void renderPulser(TilePulser pulser, HFRWavefrontObject model, ResourceLocation texture, DfcCoreState state, double range, long time, float partialTicks, float lightX, float lightY) {

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glDisable(GL11.GL_LIGHTING);

		if(pulser.isOn && state != null && state.detonationTimer >= PULSER_READY) {
			float width = 0.35F;
			int seed = (int) time % 1000;
			int segments = (int) (0.3F * range / width);
			DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.STRAIGHT, DfcBeam.Type.SOLID, 0xFF0000, 0x7F7F7F, 0, 1, 0.0F, 2, width / 2.0F);
			DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.RANDOM, DfcBeam.Type.SOLID, 0xFF0000, 0x7F7F7F, seed, segments, width * 0.75F, 2, width * 0.5F);
			DfcBeam.draw(0.0D, 0.0D, -range, DfcBeam.Wave.RANDOM, DfcBeam.Type.SOLID, 0xFF0000, 0x7F7F7F, seed + 1, segments, width * 0.75F, 2, width * 0.5F);
		}

		DfcModels.bind(DfcModels.TEX_SOLID);
		GL11.glColor3f(0.0F, 0.0F, 0.0F);
		if(state != null) {
			if(state.detonation) GL11.glColor3f(1.0F, 0.0F, 0.0F);
			if(state.detonationTimer >= 20 * (30 - 6)) GL11.glColor3f(1.0F, 1.0F, 1.0F);
		}
		model.renderPart("Neon");
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
		DfcModels.bind(texture);

		if(pulser.isOn) {
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
			GL11.glPushMatrix();
			GL11.glRotatef((time + partialTicks) * 2.0F % 360.0F, 0.0F, 0.0F, 1.0F);
			model.renderPart("EnergyRingOuter");
			GL11.glRotatef((time + partialTicks) * 3.0F % 360.0F, 0.0F, 0.0F, 1.0F);
			model.renderPart("EnergyRingInner");
			GL11.glPopMatrix();
		}

		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_LIGHTING);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}

	/** Frame on every face the beam does not leave through, and the arms on the face it does. Unrotated: the matrix is only translated to the block centre. */
	private static void renderFrames(HFRWavefrontObject model, int kind, double ux, double uy, double uz, float lightX, float lightY) {

		double maxAbs = Math.max(Math.abs(ux), Math.max(Math.abs(uy), Math.abs(uz)));

		for(int face = 0; face < 6; face++) {

			GL11.glPushMatrix();

			if(face == UP) GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
			else if(face == DOWN) GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
			else GL11.glRotatef(90 * (2 - HORIZONTAL_INDEX[face]), 0.0F, 1.0F, 0.0F);

			if(!isFace(face ^ 1, ux, uy, uz)) model.renderPart("Frame");

			double component = NORMAL[face][0] * ux + NORMAL[face][1] * uy + NORMAL[face][2] * uz;

			if(component == maxAbs) {
				for(int i = 0; i < 4; i++) {

					int check;
					if(face == UP) check = HORIZONTAL[Math.floorMod(-i, 4)];
					else if(face == DOWN) check = HORIZONTAL[Math.floorMod(2 - i, 4)];
					else if(i == 0) check = UP;
					else if(i == 1) check = rotateY(face) ^ 1;
					else if(i == 2) check = DOWN;
					else check = rotateY(face);

					if(!isFace(check, ux, uy, uz)) {
						model.renderPart("Arm");
						renderGlow(model, kind, "Arm");
						if(kind == KIND_PULSER) renderArmLaser(model, lightX, lightY);
					}

					GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
				}
			}

			GL11.glPopMatrix();
		}
	}

	private static void renderArmLaser(HFRWavefrontObject model, float lightX, float lightY) {

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		model.renderPart("ArmLaser");
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_LIGHTING);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}

	private static void renderHadron(double ux, double uy, double uz) {

		GL11.glPushMatrix();
		GL11.glTranslated(ux, uy, uz);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		DfcModels.bind(HADRON);

		float scale = 4.0F;
		float f1 = ActiveRenderInfo.rotationX;
		float f2 = ActiveRenderInfo.rotationZ;
		float f3 = ActiveRenderInfo.rotationYZ;
		float f4 = ActiveRenderInfo.rotationXY;
		float f5 = ActiveRenderInfo.rotationXZ;

		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setBrightness(0xF000F0);
		tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
		tessellator.addVertexWithUV(-f1 * scale - f3 * scale, -f5 * scale, -f2 * scale - f4 * scale, 1.0D, 1.0D);
		tessellator.addVertexWithUV(-f1 * scale + f3 * scale, f5 * scale, -f2 * scale + f4 * scale, 1.0D, 0.0D);
		tessellator.addVertexWithUV(f1 * scale + f3 * scale, f5 * scale, f2 * scale + f4 * scale, 0.0D, 0.0D);
		tessellator.addVertexWithUV(f1 * scale - f3 * scale, -f5 * scale, f2 * scale - f4 * scale, 0.0D, 1.0D);
		tessellator.draw();

		GL11.glPopMatrix();
	}

	private static boolean isFace(int face, double ux, double uy, double uz) {
		return NORMAL[face][0] * ux + NORMAL[face][1] * uy + NORMAL[face][2] * uz > FACE_THRESHOLD;
	}

	private static int rotateY(int face) {
		return HORIZONTAL[(HORIZONTAL_INDEX[face] + 1) & 3];
	}

	private static double sq(int value) {
		return (double) value * value;
	}

	static int kindOf(TileEntity te) {

		if(te instanceof TileCEmitter) return KIND_CEMITTER;
		if(te instanceof TileEntityCoreEmitter) return KIND_EMITTER;
		if(te instanceof IDfcReceiver) return te.getWorldObj().getBlock(te.xCoord, te.yCoord, te.zCoord) == CursedBlocks.dfc_reinforced ? KIND_REINFORCED : KIND_ABSORBER;
		if(te instanceof TileEntityCoreInjector) return KIND_INJECTOR;
		if(te instanceof IDfcStabilizer) return KIND_STABILIZER;
		if(te instanceof TileExchanger) return KIND_EXCHANGER;
		if(te instanceof TilePulser) return KIND_PULSER;
		return -1;
	}

	static HFRWavefrontObject modelOf(int kind) {

		switch(kind) {
		case KIND_CEMITTER:
		case KIND_EMITTER: return DfcModels.BOOSTER;
		case KIND_ABSORBER: return DfcModels.ABSORBER;
		case KIND_REINFORCED: return DfcModels.REINFORCED;
		case KIND_INJECTOR: return DfcModels.INJECTOR;
		case KIND_STABILIZER: return DfcModels.STABILIZER;
		case KIND_EXCHANGER: return DfcModels.EXCHANGER;
		default: return DfcModels.PULSER;
		}
	}

	static ResourceLocation textureOf(int kind) {

		switch(kind) {
		case KIND_CEMITTER: return DfcModels.TEX_CEMITTER;
		case KIND_EMITTER: return DfcModels.TEX_EMITTER;
		case KIND_ABSORBER:
		case KIND_REINFORCED: return DfcModels.TEX_ABSORBER;
		case KIND_INJECTOR: return DfcModels.TEX_INJECTOR;
		case KIND_STABILIZER: return DfcModels.TEX_STABILIZER;
		case KIND_EXCHANGER: return DfcModels.TEX_EXCHANGER;
		default: return DfcModels.TEX_PULSER;
		}
	}

	/** The lens model is textured with the lens item's own icon file, the way the addon does it. */
	private static ResourceLocation lensTexture(int itemId) {

		Item item = Item.getItemById(itemId);
		if(item == null) return DfcModels.TEX_STABILIZER;

		ResourceLocation cached = LENS_TEXTURES.get(item);
		if(cached != null) return cached;

		IIcon icon = item.getIconFromDamage(0);
		String name = icon == null ? "" : icon.getIconName();
		int colon = name.indexOf(':');
		String domain = colon < 0 ? "minecraft" : name.substring(0, colon);
		String path = colon < 0 ? name : name.substring(colon + 1);
		cached = new ResourceLocation(domain, "textures/items/" + path + ".png");
		LENS_TEXTURES.put(item, cached);
		return cached;
	}
}
