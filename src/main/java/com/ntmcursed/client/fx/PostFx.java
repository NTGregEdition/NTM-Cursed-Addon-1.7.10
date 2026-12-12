// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

import com.google.gson.JsonObject;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.ImpactWorldHandler;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.worldgen.biomes.artificial.DigammaCrater;
import com.ntmcursed.eventbuses.LeafiaClientListener;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Full-screen post-processing pipeline for Leafia's shader groups:
 * nuclear shockwave bloom + circular blur, Tom dust desaturation ({@code leaf_desat}),
 * and Digamma distortion/desaturation ({@code leaf_drx}).
 * All passes share a single scratch copy texture of the active framebuffer; passes whose strength is zero are skipped.
 */
@SideOnly(Side.CLIENT)
public final class PostFx {

	private static final String BASE = "shaders/postfx/";

	/** Constants from the original nuclear.json shader group definition. */
	private static final float BLOOM_EXPONENT = 0.2F;
	private static final float BLOOM_BRIGHTNESS = 12.5F;

	private static boolean failed;
	private static int bloomProgram;
	private static int blurProgram;
	private static int drxProgram;
	private static int desatProgram;
	private static int texture;
	private static int textureWidth;
	private static int textureHeight;

	private static boolean hasTestNuclearOverride;
	private static float testNuclearBloomOverride;
	private static float testNuclearBlurOverride;
	private static boolean hasTestDigammaOverride;
	private static float testDigammaOverride;
	private static boolean hasTestDesatOverride;
	private static float testDesatOverride;

	private static String lastError = "";
	private static float lastBloomIntensity;
	private static float lastBlurSize;
	private static float lastDigammaIntensity;
	private static float lastDesatIntensity;
	private static long renderCalls;
	private static long bloomPasses;
	private static long blurPasses;
	private static long drxPasses;
	private static long desatPasses;

	private PostFx() { }

	/** Overrides nuclear bloom and blur intensities for deterministic integration tests. */
	public static void setTestNuclearIntensity(float intensity) {
		float clamped = sanitizeNonNegative(intensity);
		float blur = clamped > 0.0F ? Math.min(clamped * 0.05F, 0.15F) : 0.0F;
		setTestNuclearIntensity(clamped, blur);
	}

	/** Overrides nuclear bloom intensity and circular blur size independently for tests. */
	public static void setTestNuclearIntensity(float bloomIntensity, float blurSize) {
		hasTestNuclearOverride = true;
		testNuclearBloomOverride = sanitizeNonNegative(bloomIntensity);
		testNuclearBlurOverride = sanitizeNonNegative(blurSize);
	}

	/** Overrides Digamma ({@code leaf_drx}) intensity for deterministic integration tests. */
	public static void setTestDigammaIntensity(float intensity) {
		hasTestDigammaOverride = true;
		testDigammaOverride = sanitizeNonNegative(intensity);
	}

	/** Overrides Tom desaturation ({@code leaf_desat}) intensity for deterministic integration tests. */
	public static void setTestDesatIntensity(float intensity) {
		hasTestDesatOverride = true;
		testDesatOverride = sanitizeNonNegative(intensity);
	}

	/** Clears all test overrides so live game state drives all post-processing passes again. */
	public static void clearTestOverrides() {
		hasTestNuclearOverride = false;
		testNuclearBloomOverride = 0.0F;
		testNuclearBlurOverride = 0.0F;
		hasTestDigammaOverride = false;
		testDigammaOverride = 0.0F;
		hasTestDesatOverride = false;
		testDesatOverride = 0.0F;
	}

	/** Returns current shader compilation, intensity, override, and pass-counter status as JSON. */
	public static String getShaderStatusJson() {
		Minecraft mc = Minecraft.getMinecraft();
		float resolvedBloom = resolveBloom(mc);
		float resolvedBlur = resolveBlur(mc);
		float resolvedDigamma = resolveDigamma(mc);
		float resolvedDesat = resolveDesat(mc);

		JsonObject out = new JsonObject();
		out.addProperty("failed", failed);
		out.addProperty("disabledByConfig", CursedConfig.disableLCAShaders);
		out.addProperty("programsReady", bloomProgram != 0 && blurProgram != 0 && drxProgram != 0 && desatProgram != 0);
		out.addProperty("bloomProgram", bloomProgram);
		out.addProperty("blurProgram", blurProgram);
		out.addProperty("drxProgram", drxProgram);
		out.addProperty("desatProgram", desatProgram);
		out.addProperty("texture", texture);
		out.addProperty("textureWidth", textureWidth);
		out.addProperty("textureHeight", textureHeight);
		out.addProperty("lastBloomIntensity", lastBloomIntensity);
		out.addProperty("lastBlurSize", lastBlurSize);
		out.addProperty("lastDigammaIntensity", lastDigammaIntensity);
		out.addProperty("lastDesatIntensity", lastDesatIntensity);
		out.addProperty("resolvedBloomIntensity", resolvedBloom);
		out.addProperty("resolvedBlurSize", resolvedBlur);
		out.addProperty("resolvedDigammaIntensity", resolvedDigamma);
		out.addProperty("resolvedDesatIntensity", resolvedDesat);
		out.addProperty("hasTestNuclearOverride", hasTestNuclearOverride);
		out.addProperty("hasTestDigammaOverride", hasTestDigammaOverride);
		out.addProperty("hasTestDesatOverride", hasTestDesatOverride);
		out.addProperty("renderCalls", renderCalls);
		out.addProperty("bloomPasses", bloomPasses);
		out.addProperty("blurPasses", blurPasses);
		out.addProperty("drxPasses", drxPasses);
		out.addProperty("desatPasses", desatPasses);
		out.addProperty("lastError", lastError == null ? "" : lastError);
		return out.toString();
	}

	/** Called at the end of the render tick, while the main framebuffer (or the back buffer) is still bound. */
	public static void render() {

		if(failed || CursedConfig.disableLCAShaders) {
			lastBloomIntensity = 0.0F;
			lastBlurSize = 0.0F;
			lastDigammaIntensity = 0.0F;
			lastDesatIntensity = 0.0F;
			return;
		}

		Minecraft mc = Minecraft.getMinecraft();
		float bloom = resolveBloom(mc);
		float blur = resolveBlur(mc);
		float digamma = resolveDigamma(mc);
		float desat = resolveDesat(mc);

		lastBloomIntensity = bloom;
		lastBlurSize = blur;
		lastDigammaIntensity = digamma;
		lastDesatIntensity = desat;

		if(bloom <= 0.0F && blur <= 0.0F && digamma <= 0.0F && desat <= 0.0F) return;

		if(mc == null) return;
		int width = mc.displayWidth;
		int height = mc.displayHeight;
		if(width <= 0 || height <= 0) return;

		if(!ensureReady()) return;

		renderCalls++;

		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		GL11.glOrtho(0.0D, 1.0D, 0.0D, 1.0D, -1.0D, 1.0D);
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();

		GL11.glViewport(0, 0, width, height);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
		GL11.glDepthMask(false);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glEnable(GL11.GL_TEXTURE_2D);

		if(textureWidth != width || textureHeight != height) allocate(width, height);

		if(bloom > 0.0F) {
			GL20.glUseProgram(bloomProgram);
			setUniform1i(bloomProgram, "DiffuseSampler", 0);
			setUniform1f(bloomProgram, "Intensity", bloom);
			setUniform1f(bloomProgram, "Exponent", BLOOM_EXPONENT);
			setUniform1f(bloomProgram, "Brightness", BLOOM_BRIGHTNESS);
			pass(width, height);
			bloomPasses++;
		}

		if(blur > 0.0F) {
			GL20.glUseProgram(blurProgram);
			setUniform1i(blurProgram, "DiffuseSampler", 0);
			setUniform2f(blurProgram, "InSize", width, height);
			setUniform1f(blurProgram, "Size", blur);
			pass(width, height);
			blurPasses++;
		}

		if(desat > 0.0F) {
			GL20.glUseProgram(desatProgram);
			setUniform1i(desatProgram, "DiffuseSampler", 0);
			setUniform1f(desatProgram, "Intensity", desat);
			pass(width, height);
			desatPasses++;
		}

		if(digamma > 0.0F) {
			GL20.glUseProgram(drxProgram);
			setUniform1i(drxProgram, "DiffuseSampler", 0);
			setUniform1f(drxProgram, "Intensity", digamma);
			pass(width, height);
			drxPasses++;
		}

		GL20.glUseProgram(0);
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPopMatrix();
		GL11.glPopAttrib();
	}

	private static float resolveBloom(Minecraft mc) {
		if(hasTestNuclearOverride) return testNuclearBloomOverride;
		if(mc == null || mc.theWorld == null) return 0.0F;
		return sanitizeNonNegative(Shakecam.bloom);
	}

	private static float resolveBlur(Minecraft mc) {
		if(hasTestNuclearOverride) return testNuclearBlurOverride;
		if(mc == null || mc.theWorld == null) return 0.0F;
		return sanitizeNonNegative(Shakecam.blur);
	}

	private static float resolveDigamma(Minecraft mc) {
		if(hasTestDigammaOverride) return testDigammaOverride;
		if(mc == null || mc.theWorld == null || mc.thePlayer == null) return 0.0F;

		float intensity = sanitizeNonNegative(LeafiaClientListener.Digamma.digammaDose);
		float rawDigamma = sanitizeNonNegative(HbmLivingProps.getDigamma(mc.thePlayer));
		if(rawDigamma > 0.0F) {
			float computedDose = sanitizeNonNegative((float) Math.pow(rawDigamma / 10.0F, 0.666D));
			if(computedDose > intensity) intensity = computedDose;
		}

		if(CursedConfig.schizoMode) {
			intensity = Math.max(intensity, 0.35F);
		} else {
			int px = MathHelper.floor_double(mc.thePlayer.posX);
			int pz = MathHelper.floor_double(mc.thePlayer.posZ);
			BiomeGenBase biome = mc.theWorld.getBiomeGenForCoords(px, pz);
			if(biome != null && (DigammaCrater.isDigammaBiome(biome)
					|| (LeafiaClientListener.Digamma.isDigammaBiome != null && LeafiaClientListener.Digamma.isDigammaBiome.test(biome)))) {
				float ambienceFloor = (float) Math.max(0.25D, Math.min(0.5D, LeafiaClientListener.Digamma.ambienceVolume * 0.5D));
				intensity = Math.max(intensity, ambienceFloor);
			}
		}

		return intensity;
	}

	private static float resolveDesat(Minecraft mc) {
		if(hasTestDesatOverride) return testDesatOverride;
		if(mc == null || mc.theWorld == null || mc.thePlayer == null) return 0.0F;

		float dust = (ImpactWorldHandler.lastSyncWorld == null || ImpactWorldHandler.lastSyncWorld == mc.theWorld)
				? sanitizeNonNegative(ImpactWorldHandler.dust)
				: 0.0F;
		float tickFactor = Math.min(Math.max(LeafiaClientListener.Tom.dustDisplayTicks, 0), 30) / 30.0F;
		return dust * tickFactor * 0.5F;
	}

	private static float sanitizeNonNegative(float value) {
		if(Float.isNaN(value) || Float.isInfinite(value) || value <= 0.0F) return 0.0F;
		return value;
	}

	private static void setUniform1i(int program, String name, int value) {
		int loc = GL20.glGetUniformLocation(program, name);
		if(loc >= 0) GL20.glUniform1i(loc, value);
	}

	private static void setUniform1f(int program, String name, float value) {
		int loc = GL20.glGetUniformLocation(program, name);
		if(loc >= 0) GL20.glUniform1f(loc, value);
	}

	private static void setUniform2f(int program, String name, float x, float y) {
		int loc = GL20.glGetUniformLocation(program, name);
		if(loc >= 0) GL20.glUniform2f(loc, x, y);
	}

	/** Copies the screen into the scratch texture, then draws it back through the active program. */
	private static void pass(int width, int height) {

		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);

		GL11.glBegin(GL11.GL_QUADS);
		GL11.glTexCoord2f(0.0F, 0.0F);
		GL11.glVertex2f(0.0F, 0.0F);
		GL11.glTexCoord2f(1.0F, 0.0F);
		GL11.glVertex2f(1.0F, 0.0F);
		GL11.glTexCoord2f(1.0F, 1.0F);
		GL11.glVertex2f(1.0F, 1.0F);
		GL11.glTexCoord2f(0.0F, 1.0F);
		GL11.glVertex2f(0.0F, 1.0F);
		GL11.glEnd();
	}

	private static void allocate(int width, int height) {

		if(texture == 0) texture = GL11.glGenTextures();

		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
		GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);

		textureWidth = width;
		textureHeight = height;
	}

	private static boolean ensureReady() {

		if(bloomProgram != 0 && blurProgram != 0 && drxProgram != 0 && desatProgram != 0) return true;

		if(!GLContext.getCapabilities().OpenGL20) {
			lastError = "OpenGL 2.0 is not available";
			FMLLog.warning("[ntmcursed] OpenGL 2.0 is not available, post-fx shaders are disabled.");
			failed = true;
			return false;
		}

		try {
			String vertex = read("blit.vsh");
			bloomProgram = link(vertex, read("leaf_bloom_shockwave.fsh"));
			blurProgram = link(vertex, read("leaf_circular_blur.fsh"));
			drxProgram = link(vertex, read("leaf_drx.fsh"));
			desatProgram = link(vertex, read("leaf_desat.fsh"));
			lastError = "";
		} catch(IOException e) {
			cleanupPrograms();
			lastError = String.valueOf(e);
			FMLLog.warning("[ntmcursed] Could not read the post-fx shaders: %s", e);
			failed = true;
			return false;
		} catch(IllegalStateException e) {
			cleanupPrograms();
			lastError = e.getMessage() != null ? e.getMessage() : "Shader build failure";
			FMLLog.warning("[ntmcursed] Could not build the post-fx shaders, they are disabled: %s", lastError);
			failed = true;
			return false;
		}

		return true;
	}

	private static void cleanupPrograms() {
		if(bloomProgram != 0) {
			GL20.glDeleteProgram(bloomProgram);
			bloomProgram = 0;
		}
		if(blurProgram != 0) {
			GL20.glDeleteProgram(blurProgram);
			blurProgram = 0;
		}
		if(drxProgram != 0) {
			GL20.glDeleteProgram(drxProgram);
			drxProgram = 0;
		}
		if(desatProgram != 0) {
			GL20.glDeleteProgram(desatProgram);
			desatProgram = 0;
		}
	}

	private static String read(String name) throws IOException {
		InputStream stream = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation("ntmcursed", BASE + name)).getInputStream();
		try {
			return IOUtils.toString(stream, "UTF-8");
		} finally {
			IOUtils.closeQuietly(stream);
		}
	}

	private static int link(String vertexSource, String fragmentSource) {

		int vertex = compile(GL20.GL_VERTEX_SHADER, vertexSource);
		int fragment = compile(GL20.GL_FRAGMENT_SHADER, fragmentSource);

		int program = GL20.glCreateProgram();
		GL20.glAttachShader(program, vertex);
		GL20.glAttachShader(program, fragment);
		GL20.glLinkProgram(program);
		GL20.glDeleteShader(vertex);
		GL20.glDeleteShader(fragment);

		if(GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == 0) {
			String log = GL20.glGetProgramInfoLog(program, 2048);
			GL20.glDeleteProgram(program);
			throw new IllegalStateException(log);
		}

		return program;
	}

	private static int compile(int type, String source) {

		int shader = GL20.glCreateShader(type);
		GL20.glShaderSource(shader, source);
		GL20.glCompileShader(shader);

		if(GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == 0) {
			String log = GL20.glGetShaderInfoLog(shader, 2048);
			GL20.glDeleteShader(shader);
			throw new IllegalStateException(log);
		}

		return shader;
	}
}
