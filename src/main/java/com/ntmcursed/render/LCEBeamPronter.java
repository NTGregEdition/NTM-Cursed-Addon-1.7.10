package com.ntmcursed.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.Random;

/** 1.7.10 backport of upstream {@code LCEBeamPronter} with improved RANDOM beam skipping. */
@SideOnly(Side.CLIENT)
public class LCEBeamPronter {

	public enum EnumWaveType {
		RANDOM, SPIRAL, STRAIGHT
	}

	public enum EnumBeamType {
		SOLID, LINE
	}

	@Deprecated
	public static void prontBeam(Vec3 skeleton, EnumWaveType wave, EnumBeamType beam, int outerColor, int innerColor, int start, int segments, float spinRadius, int layers, float thickness) {
		prontBeam(true, skeleton, wave, beam, outerColor, innerColor, start, segments, spinRadius, layers, thickness);
	}

	public static void prontBeam(boolean shouldDisableTexture2D, Vec3 skeleton, EnumWaveType wave, EnumBeamType beam, int outerColor, int innerColor, int start, int segments, float spinRadius, int layers, float thickness) {
		if (skeleton == null || segments < 1) {
			return;
		}
		int usedLayers = Math.max(layers, 1);

		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT);
		GL11.glPushMatrix();

		double sx = skeleton.xCoord;
		double sy = skeleton.yCoord;
		double sz = skeleton.zCoord;

		float sYaw = (float) (Math.atan2(sx, sz) * 180.0D / Math.PI);
		float sqrt = MathHelper.sqrt_double(sx * sx + sz * sz);
		float sPitch = (float) (Math.atan2(sy, sqrt) * 180.0D / Math.PI);

		GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
		GL11.glRotatef(sYaw, 0.0F, 1.0F, 0.0F);
		GL11.glRotatef(sPitch - 90.0F, 1.0F, 0.0F, 0.0F);

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		if (shouldDisableTexture2D) {
			GL11.glDisable(GL11.GL_TEXTURE_2D);
		}
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDepthMask(beam != EnumBeamType.SOLID);

		if (beam == EnumBeamType.SOLID) {
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
			GL11.glDisable(GL11.GL_CULL_FACE);
		}

		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(beam == EnumBeamType.LINE ? GL11.GL_LINES : GL11.GL_QUADS);

		Random rand = new Random(start);
		double length = skeleton.lengthVector();
		double segLength = length / segments;
		double lastX = 0.0D;
		double lastY = 0.0D;
		double lastZ = 0.0D;

		for (int i = 0; i <= segments; i++) {
			boolean firstSegment = i == 0;
			boolean lastSegment = i == segments;
			double pX = 0.0D;
			double pY = segLength * i;
			double pZ = 0.0D;

			if (wave != EnumWaveType.STRAIGHT && !(wave == EnumWaveType.RANDOM && (firstSegment || lastSegment))) {
				Vec3 spinner = Vec3.createVectorHelper(spinRadius, 0.0D, 0.0D);
				if (wave == EnumWaveType.SPIRAL) {
					float angle1 = (float) Math.PI * start / 180.0F;
					float angle2 = (float) Math.PI * 45.0F / 180.0F * i;
					spinner.rotateAroundY(angle1);
					spinner.rotateAroundY(angle2);
				} else {
					float mult = rand.nextFloat();
					spinner = Vec3.createVectorHelper(spinner.xCoord * mult, spinner.yCoord * mult, spinner.zCoord * mult);
					spinner.rotateAroundY((float) (Math.PI * 2.0D * rand.nextFloat()));
					if (rand.nextInt(3) == 0) {
						continue;
					}
				}
				pX += spinner.xCoord;
				pY += spinner.yCoord;
				pZ += spinner.zCoord;
			}

			if (beam == EnumBeamType.LINE && i > 0) {
				tessellator.setColorRGBA((outerColor >> 16) & 0xFF, (outerColor >> 8) & 0xFF, outerColor & 0xFF, 255);
				tessellator.addVertex(pX, pY, pZ);
				tessellator.addVertex(lastX, lastY, lastZ);
			}

			if (beam == EnumBeamType.SOLID && i > 0) {
				float radius = thickness / usedLayers;
				for (int j = 1; j <= usedLayers; j++) {
					int color = usedLayers == 1 ? outerColor : interpolateColor(innerColor, outerColor, (float) (j - 1) / (usedLayers - 1));
					int r = (color >> 16) & 0xFF;
					int g = (color >> 8) & 0xFF;
					int b = color & 0xFF;
					tessellator.setColorRGBA(r, g, b, 255);

					float radJ = radius * j;

					tessellator.addVertex(lastX + radJ, lastY, lastZ + radJ);
					tessellator.addVertex(lastX + radJ, lastY, lastZ - radJ);
					tessellator.addVertex(pX + radJ, pY, pZ - radJ);
					tessellator.addVertex(pX + radJ, pY, pZ + radJ);

					tessellator.addVertex(lastX - radJ, lastY, lastZ + radJ);
					tessellator.addVertex(lastX - radJ, lastY, lastZ - radJ);
					tessellator.addVertex(pX - radJ, pY, pZ - radJ);
					tessellator.addVertex(pX - radJ, pY, pZ + radJ);

					tessellator.addVertex(lastX + radJ, lastY, lastZ + radJ);
					tessellator.addVertex(lastX - radJ, lastY, lastZ + radJ);
					tessellator.addVertex(pX - radJ, pY, pZ + radJ);
					tessellator.addVertex(pX + radJ, pY, pZ + radJ);

					tessellator.addVertex(lastX + radJ, lastY, lastZ - radJ);
					tessellator.addVertex(lastX - radJ, lastY, lastZ - radJ);
					tessellator.addVertex(pX - radJ, pY, pZ - radJ);
					tessellator.addVertex(pX + radJ, pY, pZ - radJ);
				}
			}

			lastX = pX;
			lastY = pY;
			lastZ = pZ;
		}

		if (beam == EnumBeamType.LINE) {
			tessellator.setColorRGBA((innerColor >> 16) & 0xFF, (innerColor >> 8) & 0xFF, innerColor & 0xFF, 255);
			tessellator.addVertex(0.0D, 0.0D, 0.0D);
			tessellator.addVertex(0.0D, length, 0.0D);
		}

		tessellator.draw();

		GL11.glPopMatrix();
		GL11.glPopAttrib();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}

	public static void gluonBeam(Vec3 pos1, Vec3 pos2, float size) {
		if (pos1 == null || pos2 == null) {
			return;
		}
		GL11.glPushMatrix();
		GL11.glTranslated(pos1.xCoord, pos1.yCoord, pos1.zCoord);
		Vec3 diff = Vec3.createVectorHelper(pos2.xCoord - pos1.xCoord, pos2.yCoord - pos1.yCoord, pos2.zCoord - pos1.zCoord);
		prontBeam(true, diff, EnumWaveType.STRAIGHT, EnumBeamType.SOLID, 0x66B2FF, 0xFFFFFF, 0, 1, 0.0F, 3, Math.max(0.05F, size * 0.1F));
		GL11.glPopMatrix();
	}

	private static int interpolateColor(int innerColor, int outerColor, float t) {
		int r1 = (innerColor >> 16) & 0xFF;
		int g1 = (innerColor >> 8) & 0xFF;
		int b1 = innerColor & 0xFF;
		int r2 = (outerColor >> 16) & 0xFF;
		int g2 = (outerColor >> 8) & 0xFF;
		int b2 = outerColor & 0xFF;
		int r = MathHelper.clamp_int((int) (r1 + (r2 - r1) * t), 0, 255);
		int g = MathHelper.clamp_int((int) (g1 + (g2 - g1) * t), 0, 255);
		int b = MathHelper.clamp_int((int) (b1 + (b2 - b1) * t), 0, 255);
		return (r << 16) | (g << 8) | b;
	}
}
