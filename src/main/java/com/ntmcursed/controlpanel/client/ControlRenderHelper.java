package com.ntmcursed.controlpanel.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public final class ControlRenderHelper {

	private ControlRenderHelper() {
	}

	public static void drawGuiRect(float x, float y, float u, float v, float width, float height, float uMax, float vMax) {
		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuads();
		tess.addVertexWithUV(x, y + height, 0.0D, u, vMax);
		tess.addVertexWithUV(x + width, y + height, 0.0D, uMax, vMax);
		tess.addVertexWithUV(x + width, y, 0.0D, uMax, v);
		tess.addVertexWithUV(x, y, 0.0D, u, v);
		tess.draw();
	}

	public static void drawGuiRectColor(float x, float y, float u, float v, float width, float height, float uMax, float vMax, float r, float g, float b, float a) {
		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuads();
		tess.setColorRGBA_F(r, g, b, a);
		tess.addVertexWithUV(x, y + height, 0.0D, u, vMax);
		tess.addVertexWithUV(x + width, y + height, 0.0D, uMax, vMax);
		tess.addVertexWithUV(x + width, y, 0.0D, uMax, v);
		tess.addVertexWithUV(x, y, 0.0D, u, v);
		tess.draw();
	}

	public static void startDrawingQuads() {
		Tessellator.instance.startDrawingQuads();
	}

	public static void drawGuiRectBatchedColor(float x, float y, float u, float v, float width, float height, float uMax, float vMax, float r, float g, float b, float a) {
		Tessellator tess = Tessellator.instance;
		tess.setColorRGBA_F(r, g, b, a);
		tess.addVertexWithUV(x, y + height, 0.0D, u, vMax);
		tess.addVertexWithUV(x + width, y + height, 0.0D, uMax, vMax);
		tess.addVertexWithUV(x + width, y, 0.0D, uMax, v);
		tess.addVertexWithUV(x, y, 0.0D, u, v);
	}

	public static void drawGuiRectBatchedColor(float x, float y, float u, float v, float width, float height, float uMax, float vMax, float[] rgb, float a) {
		drawGuiRectBatchedColor(x, y, u, v, width, height, uMax, vMax, rgb[0], rgb[1], rgb[2], a);
	}

	public static void finishDrawing() {
		Tessellator.instance.draw();
	}

	public static void appendGuiQuad(float minX, float minY, float maxX, float maxY, float minU, float minV, float maxU, float maxV, float r, float g, float b, float a) {
		Tessellator tess = Tessellator.instance;
		tess.setColorRGBA_F(r, g, b, a);
		tess.addVertexWithUV(minX, maxY, 0.0D, minU, maxV);
		tess.addVertexWithUV(maxX, maxY, 0.0D, maxU, maxV);
		tess.addVertexWithUV(maxX, minY, 0.0D, maxU, minV);
		tess.addVertexWithUV(minX, minY, 0.0D, minU, minV);
	}

	public static void drawColoredLine(float x1, float y1, float x2, float y2, float r, float g, float b, float a) {
		Tessellator tess = Tessellator.instance;
		tess.startDrawing(GL11.GL_LINES);
		tess.setColorRGBA_F(r, g, b, a);
		tess.addVertex(x1, y1, 0.0D);
		tess.addVertex(x2, y2, 0.0D);
		tess.draw();
	}

	public static void drawRect(float minX, float minY, float maxX, float maxY, float r, float g, float b, float a) {
		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuads();
		tess.setColorRGBA_F(r, g, b, a);
		tess.addVertex(minX, maxY, 0.0D);
		tess.addVertex(maxX, maxY, 0.0D);
		tess.addVertex(maxX, minY, 0.0D);
		tess.addVertex(minX, minY, 0.0D);
		tess.draw();
	}

	public static boolean isBlendEnabled() {
		return GL11.glIsEnabled(GL11.GL_BLEND);
	}

	public static int getBlendSrcFactor() {
		return GL11.glGetInteger(GL11.GL_BLEND_SRC);
	}

	public static int getBlendDstFactor() {
		return GL11.glGetInteger(GL11.GL_BLEND_DST);
	}

	public static int drawString(FontRenderer font, String text, float x, float y, int color, boolean dropShadow) {
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 0.0F);
		int width = font.drawString(text, 0, 0, color, dropShadow);
		GL11.glPopMatrix();
		return width;
	}
}
