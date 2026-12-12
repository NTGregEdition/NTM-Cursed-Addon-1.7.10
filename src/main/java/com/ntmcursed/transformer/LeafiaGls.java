package com.ntmcursed.transformer;

import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * 1.7.10 OpenGL wrapper mirroring MC 1.12.2 GlStateManager + upstream LeafiaGls helpers.
 */
@SideOnly(Side.CLIENT)
public class LeafiaGls {
	protected static boolean preventStackSyncing = false;
	public static int activeShadeModel = GL11.GL_SMOOTH;
	private static final FloatBuffer COLOR_BUFFER = GLAllocation.createDirectFloatBuffer(16);

	public enum SourceFactor {
		CONSTANT_ALPHA(32771),
		CONSTANT_COLOR(32769),
		DST_ALPHA(772),
		DST_COLOR(774),
		ONE(1),
		ONE_MINUS_CONSTANT_ALPHA(32772),
		ONE_MINUS_CONSTANT_COLOR(32770),
		ONE_MINUS_DST_ALPHA(773),
		ONE_MINUS_DST_COLOR(775),
		ONE_MINUS_SRC_ALPHA(771),
		ONE_MINUS_SRC_COLOR(769),
		SRC_ALPHA(770),
		SRC_ALPHA_SATURATE(776),
		SRC_COLOR(768),
		ZERO(0);

		public final int factor;

		SourceFactor(int factorIn) {
			this.factor = factorIn;
		}
	}

	public enum DestFactor {
		CONSTANT_ALPHA(32771),
		CONSTANT_COLOR(32769),
		DST_ALPHA(772),
		DST_COLOR(774),
		ONE(1),
		ONE_MINUS_CONSTANT_ALPHA(32772),
		ONE_MINUS_CONSTANT_COLOR(32770),
		ONE_MINUS_DST_ALPHA(773),
		ONE_MINUS_DST_COLOR(775),
		ONE_MINUS_SRC_ALPHA(771),
		ONE_MINUS_SRC_COLOR(769),
		SRC_ALPHA(770),
		SRC_COLOR(768),
		ZERO(0);

		public final int factor;

		DestFactor(int factorIn) {
			this.factor = factorIn;
		}
	}

	public static class GlStates {
		public final float r;
		public final float g;
		public final float b;
		public final float a;
		public final boolean depth;
		public final boolean lighting;
		public final boolean alpha;
		public final int alphaFunc;
		public final float alphaRef;
		public final boolean blend;
		public final int blendSrc;
		public final int blendDst;
		public final boolean tex2d;
		public final boolean cull;
		public final boolean depthmask;
		public final int depthfunc;

		public GlStates() {
			COLOR_BUFFER.clear();
			GL11.glGetFloat(GL11.GL_CURRENT_COLOR, COLOR_BUFFER);
			this.r = COLOR_BUFFER.get(0);
			this.g = COLOR_BUFFER.get(1);
			this.b = COLOR_BUFFER.get(2);
			this.a = COLOR_BUFFER.get(3);
			this.depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
			this.lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
			this.alpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
			this.alphaFunc = GL11.glGetInteger(GL11.GL_ALPHA_TEST_FUNC);
			this.alphaRef = GL11.glGetFloat(GL11.GL_ALPHA_TEST_REF);
			this.blend = GL11.glIsEnabled(GL11.GL_BLEND);
			this.blendSrc = GL11.glGetInteger(GL11.GL_BLEND_SRC);
			this.blendDst = GL11.glGetInteger(GL11.GL_BLEND_DST);
			this.tex2d = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
			this.cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
			this.depthmask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
			this.depthfunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
		}

		public void apply() {
			LeafiaGls.color(r, g, b, a);
			if (GL11.glIsEnabled(GL11.GL_DEPTH_TEST) != depth) {
				if (depth) LeafiaGls.enableDepth();
				else LeafiaGls.disableDepth();
			}
			if (GL11.glIsEnabled(GL11.GL_LIGHTING) != lighting) {
				if (lighting) LeafiaGls.enableLighting();
				else LeafiaGls.disableLighting();
			}
			if (GL11.glIsEnabled(GL11.GL_ALPHA_TEST) != alpha) {
				if (alpha) LeafiaGls.enableAlpha();
				else LeafiaGls.disableAlpha();
			}
			if (GL11.glGetInteger(GL11.GL_ALPHA_TEST_FUNC) != alphaFunc || GL11.glGetFloat(GL11.GL_ALPHA_TEST_REF) != alphaRef) {
				LeafiaGls.alphaFunc(alphaFunc, alphaRef);
			}
			if (GL11.glIsEnabled(GL11.GL_BLEND) != blend) {
				if (blend) LeafiaGls.enableBlend();
				else LeafiaGls.disableBlend();
			}
			if (GL11.glGetInteger(GL11.GL_BLEND_SRC) != blendSrc || GL11.glGetInteger(GL11.GL_BLEND_DST) != blendDst) {
				LeafiaGls.blendFunc(blendSrc, blendDst);
			}
			if (GL11.glIsEnabled(GL11.GL_TEXTURE_2D) != tex2d) {
				if (tex2d) LeafiaGls.enableTexture2D();
				else LeafiaGls.disableTexture2D();
			}
			if (GL11.glIsEnabled(GL11.GL_CULL_FACE) != cull) {
				if (cull) LeafiaGls.enableCull();
				else LeafiaGls.disableCull();
			}
			if (GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK) != depthmask) {
				LeafiaGls.depthMask(depthmask);
			}
			if (GL11.glGetInteger(GL11.GL_DEPTH_FUNC) != depthfunc) {
				LeafiaGls.depthFunc(depthfunc);
			}
		}
	}

	public static void resetEffects() {
		LeafiaGls.color(1, 1, 1, 1);
		LeafiaGls.disableDepth();
		LeafiaGls.disableLighting();
		LeafiaGls.enableAlpha();
		LeafiaGls.alphaFunc(GL11.GL_ALWAYS, 0);
		LeafiaGls.enableBlend();
		LeafiaGls.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
	}

	public static void color(float r, float g, float b, float a) {
		GL11.glColor4f(r, g, b, a);
	}

	public static void color(float r, float g, float b) {
		GL11.glColor4f(r, g, b, 1.0F);
	}

	public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
		GL11.glColorMask(red, green, blue, alpha);
	}

	public static void enableDepth() {
		GL11.glEnable(GL11.GL_DEPTH_TEST);
	}

	public static void disableDepth() {
		GL11.glDisable(GL11.GL_DEPTH_TEST);
	}

	public static void depthFunc(int func) {
		GL11.glDepthFunc(func);
	}

	public static void depthMask(boolean flag) {
		GL11.glDepthMask(flag);
	}

	public static void enableLighting() {
		GL11.glEnable(GL11.GL_LIGHTING);
	}

	public static void disableLighting() {
		GL11.glDisable(GL11.GL_LIGHTING);
	}

	public static void enableLight(int light) {
		GL11.glEnable(GL11.GL_LIGHT0 + light);
	}

	public static void disableLight(int light) {
		GL11.glDisable(GL11.GL_LIGHT0 + light);
	}

	public static void enableColorMaterial() {
		GL11.glEnable(GL11.GL_COLOR_MATERIAL);
	}

	public static void disableColorMaterial() {
		GL11.glDisable(GL11.GL_COLOR_MATERIAL);
	}

	public static void enableAlpha() {
		GL11.glEnable(GL11.GL_ALPHA_TEST);
	}

	public static void disableAlpha() {
		GL11.glDisable(GL11.GL_ALPHA_TEST);
	}

	public static void alphaFunc(int func, float ref) {
		GL11.glAlphaFunc(func, ref);
	}

	public static void enableBlend() {
		GL11.glEnable(GL11.GL_BLEND);
	}

	public static void disableBlend() {
		GL11.glDisable(GL11.GL_BLEND);
	}

	public static void blendFunc(SourceFactor src, DestFactor dst) {
		GL11.glBlendFunc(src.factor, dst.factor);
	}

	public static void blendFunc(int src, int dst) {
		GL11.glBlendFunc(src, dst);
	}

	public static void tryBlendFuncSeparate(SourceFactor src, DestFactor dst, SourceFactor srcAlpha, DestFactor dstAlpha) {
		OpenGlHelper.glBlendFunc(src.factor, dst.factor, srcAlpha.factor, dstAlpha.factor);
	}

	public static void tryBlendFuncSeparate(int src, int dst, int srcAlpha, int dstAlpha) {
		OpenGlHelper.glBlendFunc(src, dst, srcAlpha, dstAlpha);
	}

	public static void enableTexture2D() {
		GL11.glEnable(GL11.GL_TEXTURE_2D);
	}

	public static void disableTexture2D() {
		GL11.glDisable(GL11.GL_TEXTURE_2D);
	}

	public static void bindTexture(int texture) {
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
	}

	public static void enableCull() {
		GL11.glEnable(GL11.GL_CULL_FACE);
	}

	public static void disableCull() {
		GL11.glDisable(GL11.GL_CULL_FACE);
	}

	public static void enableRescaleNormal() {
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
	}

	public static void disableRescaleNormal() {
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
	}

	public static void enableFog() {
		GL11.glEnable(GL11.GL_FOG);
	}

	public static void disableFog() {
		GL11.glDisable(GL11.GL_FOG);
	}

	public static void setFogStart(float param) {
		GL11.glFogf(GL11.GL_FOG_START, param);
	}

	public static void setFogEnd(float param) {
		GL11.glFogf(GL11.GL_FOG_END, param);
	}

	public static void setFogDensity(float param) {
		GL11.glFogf(GL11.GL_FOG_DENSITY, param);
	}

	public static void matrixMode(int mode) {
		GL11.glMatrixMode(mode);
	}

	public static void loadIdentity() {
		GL11.glLoadIdentity();
	}

	public static void pushMatrix() {
		GL11.glPushMatrix();
	}

	public static void popMatrix() {
		GL11.glPopMatrix();
	}

	public static void translate(float x, float y, float z) {
		GL11.glTranslatef(x, y, z);
	}

	public static void translate(double x, double y, double z) {
		GL11.glTranslated(x, y, z);
	}

	public static void translate(Vec3 vector) {
		LeafiaGls.translate(vector.xCoord, vector.yCoord, vector.zCoord);
	}

	public static void rotate(float angle, float x, float y, float z) {
		GL11.glRotatef(angle, x, y, z);
	}

	public static void rotate(double angle, double x, double y, double z) {
		GL11.glRotated(angle, x, y, z);
	}

	public static void rotate(double angle, Vec3 normal) {
		GL11.glRotated(angle, normal.xCoord, normal.yCoord, normal.zCoord);
	}

	public static void scale(float x, float y, float z) {
		GL11.glScalef(x, y, z);
	}

	public static void scale(double x, double y, double z) {
		GL11.glScaled(x, y, z);
	}

	public static void scale(double factor) {
		LeafiaGls.scale(factor, factor, factor);
	}

	public static void scale(double x, double y) {
		LeafiaGls.scale(x, y, 1);
	}

	public static void inLocalSpace(Runnable callback) {
		LeafiaGls.pushMatrix();
		callback.run();
		LeafiaGls.popMatrix();
	}

	public static void shadeModel(int mode) {
		if (activeShadeModel != mode) {
			activeShadeModel = mode;
			GL11.glShadeModel(mode);
		}
	}

	public static void setGradient(boolean smooth) {
		LeafiaGls.shadeModel(smooth ? GL11.GL_SMOOTH : GL11.GL_FLAT);
	}

	public static void viewport(int x, int y, int width, int height) {
		GL11.glViewport(x, y, width, height);
	}

	public static void ortho(double left, double right, double bottom, double top, double zNear, double zFar) {
		GL11.glOrtho(left, right, bottom, top, zNear, zFar);
	}

	public static void clear(int mask) {
		GL11.glClear(mask);
	}

	public static void clearColor(float r, float g, float b, float a) {
		GL11.glClearColor(r, g, b, a);
	}

	public static class Tools {
		public static Tessellator getTessellator() {
			return Tessellator.instance;
		}

		public static LeafiaBrush getBrush() {
			return LeafiaBrush.instance;
		}

		public static FontRenderer getFontRenderer() {
			return Minecraft.getMinecraft().fontRenderer;
		}
	}

	public static class Util3D {
		public static void rotateToCamera() {
			LeafiaGls.rotate(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
			LeafiaGls.rotate(RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
		}
	}

	static final List<GlStates> stacks = new ArrayList<>();

	public static void _push() {
		stacks.add(new GlStates());
	}

	public static void _pop() {
		if (stacks.isEmpty()) {
			throw new LeafiaDevFlaw("GlStates stack underflow");
		}
		stacks.remove(stacks.size() - 1).apply();
	}

	public static void inStack(Runnable callback) {
		LeafiaGls._push();
		callback.run();
		LeafiaGls._pop();
	}
}
