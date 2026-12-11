package com.ntmcursed.dev.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class LeafiaBrush {
	public static final LeafiaBrush instance = new LeafiaBrush();
	public final Tessellator tessellator = Tessellator.instance;

	public void draw() {
		tessellator.draw();
	}

	public void startDrawingQuads() {
		tessellator.startDrawingQuads();
	}

	public void startDrawing(BrushMode mode) {
		tessellator.startDrawing(mode.value);
	}

	public void startDrawing(int glMode) {
		tessellator.startDrawing(glMode);
	}

	public enum BrushMode {
		QUADS(GL11.GL_QUADS),
		TRIANGLE_FAN(GL11.GL_TRIANGLE_FAN),
		LINES(GL11.GL_LINES);

		public final int value;

		BrushMode(int value) {
			this.value = value;
		}
	}

	public void addVertex(double x, double y, double z) {
		tessellator.addVertex(x, y, z);
	}

	public void addVertexWithUV(double x, double y, double z, double u, double v) {
		tessellator.addVertexWithUV(x, y, z, u, v);
	}

	public void addVertexWithUVAndColor(double x, double y, double z, double u, double v, float r, float g, float b, float a) {
		tessellator.setColorRGBA_F(r, g, b, a);
		tessellator.addVertexWithUV(x, y, z, u, v);
	}

	public void addVertexWithColor(double x, double y, double z, float r, float g, float b, float a) {
		tessellator.setColorRGBA_F(r, g, b, a);
		tessellator.addVertex(x, y, z);
	}
}
