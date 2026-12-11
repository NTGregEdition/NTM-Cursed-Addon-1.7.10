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

import com.ntmcursed.CursedConfig;

import cpw.mods.fml.common.FMLLog;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

/**
 * The screen blur and bloom of Leafia's nuclear.json shader group, run at the end of the frame with the original fragment
 * programs. The bloom pass runs first and the circular blur second, each on a copy of what is on screen; a pass whose strength
 * is zero is skipped, which gives the same picture as the original's always-on passes.
 */
final class PostFx {

	private static final String BASE = "shaders/postfx/";

	/** Constants from the original shader group definition. */
	private static final float BLOOM_EXPONENT = 0.2F;
	private static final float BLOOM_BRIGHTNESS = 12.5F;

	private static boolean failed;
	private static int bloomProgram;
	private static int blurProgram;
	private static int texture;
	private static int textureWidth;
	private static int textureHeight;

	private PostFx() { }

	/** Called at the end of the render tick, while the main framebuffer (or the back buffer) is still bound. */
	static void render() {

		if(failed || CursedConfig.disableLCAShaders) return;
		if(!Shakecam.active()) return;

		Minecraft mc = Minecraft.getMinecraft();
		int width = mc.displayWidth;
		int height = mc.displayHeight;
		if(width <= 0 || height <= 0) return;

		if(!ensureReady()) return;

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
		GL11.glDepthMask(false);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glEnable(GL11.GL_TEXTURE_2D);

		if(textureWidth != width || textureHeight != height) allocate(width, height);

		if(Shakecam.bloom > 0.0F) {
			GL20.glUseProgram(bloomProgram);
			GL20.glUniform1i(GL20.glGetUniformLocation(bloomProgram, "DiffuseSampler"), 0);
			GL20.glUniform1f(GL20.glGetUniformLocation(bloomProgram, "Intensity"), Shakecam.bloom);
			GL20.glUniform1f(GL20.glGetUniformLocation(bloomProgram, "Exponent"), BLOOM_EXPONENT);
			GL20.glUniform1f(GL20.glGetUniformLocation(bloomProgram, "Brightness"), BLOOM_BRIGHTNESS);
			pass(width, height);
		}

		if(Shakecam.blur > 0.0F) {
			GL20.glUseProgram(blurProgram);
			GL20.glUniform1i(GL20.glGetUniformLocation(blurProgram, "DiffuseSampler"), 0);
			GL20.glUniform2f(GL20.glGetUniformLocation(blurProgram, "InSize"), width, height);
			GL20.glUniform1f(GL20.glGetUniformLocation(blurProgram, "Size"), Shakecam.blur);
			pass(width, height);
		}

		GL20.glUseProgram(0);
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPopMatrix();
		GL11.glPopAttrib();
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

		if(bloomProgram != 0 && blurProgram != 0) return true;

		if(!GLContext.getCapabilities().OpenGL20) {
			FMLLog.warning("[ntmcursed] OpenGL 2.0 is not available, the screen blur and bloom are disabled.");
			failed = true;
			return false;
		}

		try {
			String vertex = read("blit.vsh");
			bloomProgram = link(vertex, read("leaf_bloom_shockwave.fsh"));
			blurProgram = link(vertex, read("leaf_circular_blur.fsh"));
		} catch(IOException e) {
			FMLLog.warning("[ntmcursed] Could not read the blur shaders: %s", e);
			failed = true;
			return false;
		} catch(IllegalStateException e) {
			FMLLog.warning("[ntmcursed] Could not build the blur shaders, they are disabled: %s", e.getMessage());
			failed = true;
			return false;
		}

		return true;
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
