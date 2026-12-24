// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.fx;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Port of Leafia's LeafiaShakecam. Instances rotate or offset the world view, and the same strengths drive the blur and bloom
 * passes of PostFx. 1.7.10 Forge has no camera setup event, so the shake is applied from the first fog event of the frame,
 * right after vanilla has built the camera matrix; the shake is multiplied in front of it so the view rotates around the eye.
 * Everything here runs on the client thread.
 */
@SideOnly(Side.CLIENT)
final class Shakecam {

	private static final List<Instance> INSTANCES = new ArrayList<Instance>();
	private static final SimplexNoise NOISE = new SimplexNoise(new Random());
	private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
	private static final String[] NUMERICS = {"range", "intensity", "curve", "speed", "duration", "blurDulling", "blurExponent", "bloomDulling", "bloomExponent"};

	private static boolean armed;

	/** Combined strengths for PostFx, refreshed every frame the camera is set up. */
	static float blur;
	static float bloom;

	private Shakecam() { }

	static boolean active() {
		return blur > 0.0F || bloom > 0.0F;
	}

	static void clear() {
		INSTANCES.clear();
		blur = 0.0F;
		bloom = 0.0F;
	}

	/** Once per client tick: ages the instances and drops the finished ones. */
	static void tick() {
		for(int i = INSTANCES.size() - 1; i >= 0; i--) {
			if(!INSTANCES.get(i).tick()) INSTANCES.remove(i);
		}
	}

	/** Called at the start of each render frame so the camera hook fires once per frame. */
	static void arm() {
		armed = true;
	}

	private static boolean hasGlContext() {
		try {
			return GLContext.getCapabilities() != null;
		} catch (Throwable ignored) {
			return false;
		}
	}

	/** Camera hook: runs for the first fog event after the camera matrix has been built. */
	static void applyCamera() {

		if(!armed) return;
		armed = false;

		if(INSTANCES.isEmpty()) {
			blur = 0.0F;
			bloom = 0.0F;
			return;
		}

		Minecraft mc = Minecraft.getMinecraft();
		EntityPlayer player = mc != null ? mc.thePlayer : null;
		double sumBlur = 0.0D;
		double sumBloom = 0.0D;
		boolean applyGl = hasGlContext();

		if(applyGl) {
			MATRIX.clear();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MATRIX);
			GL11.glLoadIdentity();
		}

		for(int i = 0; i < INSTANCES.size(); i++) {
			Instance instance = INSTANCES.get(i);
			double distance = 0.0D;

			if(instance.positioned && player != null) {
				double py = player.boundingBox != null ? player.boundingBox.minY : player.posY;
				double dx = instance.x - player.posX;
				double dy = instance.y - py;
				double dz = instance.z - player.posZ;
				distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
			}

			double n = instance.render(distance, applyGl);
			sumBlur += Math.pow(n / instance.blurDulling, instance.blurExponent) * 0.005D;
			sumBloom += Math.pow(n / instance.bloomDulling / 5.0D, instance.bloomExponent) * 0.25D;
		}

		if(applyGl) {
			GL11.glMultMatrix(MATRIX);
		}

		blur = (float) sumBlur;
		bloom = (float) sumBloom;
	}

	/**
	 * @param args the original packet syntax: type=smooth|simple, preset=NAME, and per-parameter operations such as
	 *             range=100, intensity/2, speed*1.5, duration+1 for range, intensity, curve, speed, duration, blurDulling,
	 *             blurExponent, bloomDulling and bloomExponent
	 */
	static void add(double x, double y, double z, String[] args) {

		if(args == null) return;

		Float[] params = new Float[NUMERICS.length];
		float[] adds = new float[NUMERICS.length];
		float[] multipliers = new float[NUMERICS.length];
		for(int i = 0; i < multipliers.length; i++) multipliers[i] = 1.0F;

		String type = "simple";
		Preset preset = null;

		for(String arg : args) {

			if(arg.startsWith("type=")) type = arg.substring(5);

			if(arg.startsWith("preset=")) {
				try {
					preset = Preset.valueOf(arg.substring(7));
				} catch(IllegalArgumentException e) {
					FMLLog.warning("[ntmcursed] Unknown shake preset: %s", arg);
				}
			}

			for(int i = 0; i < NUMERICS.length; i++) {

				if(!arg.startsWith(NUMERICS[i])) continue;

				String rest = arg.substring(NUMERICS[i].length());
				if(rest.length() < 2) continue;

				try {
					float value = Float.parseFloat(rest.substring(1));
					switch(rest.charAt(0)) {
					case '=': params[i] = value; break;
					case '+': adds[i] = value; break;
					case '-': adds[i] = -value; break;
					case '*': multipliers[i] = value; break;
					case '/': multipliers[i] = 1.0F / value; break;
					default: FMLLog.warning("[ntmcursed] Invalid shake operator: %s", arg); break;
					}
				} catch(NumberFormatException e) {
					FMLLog.warning("[ntmcursed] Invalid shake number: %s", arg);
				}
				break;
			}
		}

		Instance instance;
		if("simple".equals(type)) instance = new Simple();
		else if("smooth".equals(type)) instance = new Smooth();
		else {
			FMLLog.warning("[ntmcursed] Invalid shake type: %s", type);
			return;
		}

		instance.positioned = true;
		instance.x = x;
		instance.y = y;
		instance.z = z;

		if(params[4] != null) instance.duration = params[4];
		if(preset != null) preset.apply(instance);

		if(params[0] != null) instance.range = params[0];
		if(params[1] != null) instance.intensity = params[1];
		if(params[2] != null) instance.curve = params[2];
		if(params[3] != null) instance.speed = params[3];
		if(params[5] != null) instance.blurDulling = params[5];
		if(params[6] != null) instance.blurExponent = params[6];
		if(params[7] != null) instance.bloomDulling = params[7];
		if(params[8] != null) instance.bloomExponent = params[8];

		instance.range *= multipliers[0];
		instance.intensity *= multipliers[1];
		instance.curve *= multipliers[2];
		instance.speed *= multipliers[3];
		instance.duration *= multipliers[4];
		instance.blurDulling *= multipliers[5];
		instance.blurExponent *= multipliers[6];
		instance.bloomDulling *= multipliers[7];
		instance.bloomExponent *= multipliers[8];

		instance.range += adds[0];
		instance.intensity += adds[1];
		instance.curve += adds[2];
		instance.speed += adds[3];
		instance.duration += adds[4];
		instance.blurDulling += adds[5];
		instance.blurExponent += adds[6];
		instance.bloomDulling += adds[7];
		instance.bloomExponent += adds[8];

		INSTANCES.add(instance);
	}

	private enum Preset {
		RUPTURE, EXPLOSION, QUAKE, PWR_NEAR, PWR_FAR;

		void apply(Instance i) {
			switch(this) {
			case RUPTURE: set(i, 25.0F, 8.0F, 2.0F, 8.0F); break;
			case EXPLOSION: set(i, 62.5F, 12.0F, 3.0F, 8.0F); break;
			case QUAKE: set(i, 350.0F, 4.0F, 3.0F, 4.0F); break;
			case PWR_NEAR:
				i.intensity *= 2.0F;
				i.speed *= 2.0F;
				i.duration /= 1.5F;
				i.bloomDulling *= 0.75D;
				break;
			case PWR_FAR:
				i.intensity /= 2.0F;
				i.speed /= 2.0F;
				i.blurDulling *= 2.0D;
				break;
			}
		}

		private static void set(Instance i, float range, float intensity, float curve, float speed) {
			i.range = range;
			i.intensity = intensity;
			i.curve = curve;
			i.speed = speed;
		}
	}

	private abstract static class Instance {

		boolean positioned;
		double x;
		double y;
		double z;
		float range = 25.0F;
		float intensity = 4.0F;
		float curve = 2.0F;
		float speed = 4.0F;
		float duration = 5.0F;
		double blurExponent = 2.0D;
		double blurDulling = 16.0D;
		double bloomExponent = 6.0D;
		double bloomDulling = 16.0D;

		/** The original's ease argument was never applied by its clamped overload, so the fade is linear. */
		double timeMultiplier(double time) {
			return 1.0D - Math.min(Math.max(time / duration, 0.0D), 1.0D);
		}

		double intensityAt(double distance) {
			return intensity * Math.pow(Math.min(Math.max(1.0D - distance / range, 0.0D), 1.0D), curve);
		}

		abstract boolean tick();

		/** Applies the view change to the current matrix (when GL is active) and returns the strength used for blur and bloom. */
		abstract double render(double distance, boolean applyGl);
	}

	/** Random per-tick offset of the view. */
	private static final class Simple extends Instance {

		private final Random rand = new Random();
		private int ticks;
		private float offsetX;
		private float offsetY;

		@Override
		boolean tick() {
			ticks++;
			offsetX = rand.nextFloat() - 0.5F;
			offsetY = rand.nextFloat() - 0.5F;
			return !(ticks / 20.0D >= duration);
		}

		@Override
		double render(double distance, boolean applyGl) {
			double strength = intensityAt(distance) * timeMultiplier(ticks / 20.0D);
			if(applyGl) {
				GL11.glTranslated(0.04D * offsetX * strength * 2.0D, 0.04D * offsetY * strength * 2.0D, 0.0D);
			}
			return strength * 4.0D;
		}
	}

	/** Noise driven rotation about all three axes, timed in real seconds. */
	private static final class Smooth extends Instance {

		private long lastMillis = Math.floorMod(System.currentTimeMillis(), 10000L);
		private double timer;

		@Override
		boolean tick() {
			return !(timer >= duration);
		}

		@Override
		double render(double distance, boolean applyGl) {

			long now = Math.floorMod(System.currentTimeMillis(), 10000L);
			timer += Math.floorMod(now - lastMillis, 10000L) / 1.0E3D;
			lastMillis = now;

			double strength = intensityAt(distance) * timeMultiplier(timer);
			if(applyGl) {
				GL11.glRotated(NOISE.get(timer * speed, 0.0D) * strength, 1.0D, 0.0D, 0.0D);
				GL11.glRotated(NOISE.get(0.0D, timer * speed) * strength, 0.0D, 1.0D, 0.0D);
				GL11.glRotated(NOISE.get(timer * speed, timer * speed) * strength, 0.0D, 0.0D, 1.0D);
			}
			return strength * speed;
		}
	}

	/** 2D simplex noise, the same algorithm vanilla's perlin generator builds on; roughly -1 to 1. */
	private static final class SimplexNoise {

		private static final int[][] GRAD = {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}, {1, 0}, {-1, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {0, 1}, {0, -1}};
		private static final double F2 = 0.5D * (Math.sqrt(3.0D) - 1.0D);
		private static final double G2 = (3.0D - Math.sqrt(3.0D)) / 6.0D;

		private final int[] perm = new int[512];

		SimplexNoise(Random rand) {
			int[] base = new int[256];
			for(int i = 0; i < 256; i++) base[i] = i;
			for(int i = 255; i > 0; i--) {
				int j = rand.nextInt(i + 1);
				int swap = base[i];
				base[i] = base[j];
				base[j] = swap;
			}
			for(int i = 0; i < 512; i++) perm[i] = base[i & 255];
		}

		private static double corner(int[] grad, double x, double y) {
			double t = 0.5D - x * x - y * y;
			if(t < 0.0D) return 0.0D;
			t *= t;
			return t * t * (grad[0] * x + grad[1] * y);
		}

		double get(double xin, double yin) {

			double s = (xin + yin) * F2;
			int i = (int) Math.floor(xin + s);
			int j = (int) Math.floor(yin + s);
			double t = (i + j) * G2;
			double x0 = xin - (i - t);
			double y0 = yin - (j - t);

			int i1 = x0 > y0 ? 1 : 0;
			int j1 = x0 > y0 ? 0 : 1;

			double x1 = x0 - i1 + G2;
			double y1 = y0 - j1 + G2;
			double x2 = x0 - 1.0D + 2.0D * G2;
			double y2 = y0 - 1.0D + 2.0D * G2;

			int ii = i & 255;
			int jj = j & 255;
			int g0 = perm[ii + perm[jj]] % 12;
			int g1 = perm[ii + i1 + perm[jj + j1]] % 12;
			int g2 = perm[ii + 1 + perm[jj + 1]] % 12;

			return 70.0D * (corner(GRAD[g0], x0, y0) + corner(GRAD[g1], x1, y1) + corner(GRAD[g2], x2, y2));
		}
	}
}
