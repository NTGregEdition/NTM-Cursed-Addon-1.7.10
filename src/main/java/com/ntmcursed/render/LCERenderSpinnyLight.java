package com.ntmcursed.render;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

/**
 * 1.7.10 adaptation of upstream {@code LCERenderSpinnyLight}.
 * 1.7.10 HBM lacks {@code ModBlocks.spinny_light} / {@code TileEntitySpinnyLight}, so this exposes the
 * lazily-compiled cone display lists and TESR rendering hook for standalone or optionally-bound beacons.
 */
@SideOnly(Side.CLIENT)
public class LCERenderSpinnyLight extends TileEntitySpecialRenderer {

	public static int[] coneMeshes = null;

	private static final Object MISSING_FIELD = new Object();
	private static final Map<Class<?>, Object> COLOR_FIELDS = new ConcurrentHashMap<Class<?>, Object>();
	private static final Map<Class<?>, Object> TIME_FIELDS = new ConcurrentHashMap<Class<?>, Object>();

	public static void ensureConeMeshes() {
		if (coneMeshes != null) {
			return;
		}
		float[][] table = EntitySheep.fleeceColorTable;
		coneMeshes = new int[table.length];
		for (int i = 0; i < coneMeshes.length; i++) {
			float[] color = table[i];
			if (i == 14) { // red wool index in 1.7.10
				color = new float[]{1.0F, 0.0F, 0.0F};
			}
			coneMeshes[i] = generateConeMesh(5.0F, 3.0F, 12, color[0] * color[0], color[1] * color[1], color[2] * color[2]);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		if (te == null || te.getWorldObj() == null) {
			return;
		}
		int meta = te.getBlockMetadata();
		boolean powered = (meta & 8) > 0;
		if (!powered) {
			return;
		}
		long timeAdded = readTimeAdded(te);
		int colorIndex = readColorIndex(te);
		float time = ((te.getWorldObj().getTotalWorldTime() - timeAdded) % 10000L) + partialTicks;
		renderLightBeam(x, y, z, meta & 7, colorIndex, time);
	}

	private static long readTimeAdded(TileEntity te) {
		Field f = resolveField(TIME_FIELDS, te.getClass(), "timeAdded");
		if (f != null) {
			try {
				return f.getLong(te);
			} catch (Exception ignored) {
			}
		}
		return 0L;
	}

	private static int readColorIndex(TileEntity te) {
		Field f = resolveField(COLOR_FIELDS, te.getClass(), "color");
		if (f != null) {
			try {
				Object val = f.get(te);
				if (val instanceof Number) {
					return ((Number) val).intValue();
				}
				if (val instanceof Enum<?>) {
					return ((Enum<?>) val).ordinal();
				}
			} catch (Exception ignored) {
			}
		}
		return 14;
	}

	private static Field resolveField(Map<Class<?>, Object> cache, Class<?> cls, String name) {
		Object cached = cache.get(cls);
		if (cached == MISSING_FIELD) {
			return null;
		}
		if (cached instanceof Field) {
			return (Field) cached;
		}
		try {
			Field f = cls.getField(name);
			cache.put(cls, f);
			return f;
		} catch (Exception ignored) {
			cache.put(cls, MISSING_FIELD);
			return null;
		}
	}

	public static void renderLightBeam(double x, double y, double z, int facingMeta, int colorIndex, float time) {
		ensureConeMeshes();
		int safeColor = Math.max(0, Math.min(colorIndex, coneMeshes.length - 1));

		float prevLightX = OpenGlHelper.lastBrightnessX;
		float prevLightY = OpenGlHelper.lastBrightnessY;

		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		switch (facingMeta) {
			case 0:
				GL11.glRotated(180.0D, 1.0D, 0.0D, 0.0D);
				break;
			case 1:
				break;
			case 2:
				GL11.glRotated(180.0D, 0.0D, 1.0D, 0.0D);
				GL11.glRotated(90.0D, 1.0D, 0.0D, 0.0D);
				break;
			case 3:
				GL11.glRotated(90.0D, 1.0D, 0.0D, 0.0D);
				break;
			case 4:
				GL11.glRotated(270.0D, 0.0D, 1.0D, 0.0D);
				GL11.glRotated(90.0D, 1.0D, 0.0D, 0.0D);
				break;
			case 5:
				GL11.glRotated(90.0D, 0.0D, 1.0D, 0.0D);
				GL11.glRotated(90.0D, 1.0D, 0.0D, 0.0D);
				break;
			default:
				break;
		}
		GL11.glTranslated(0.0D, -0.5D, 0.0D);

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glDepthMask(false);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

		GL11.glRotated((time * 12.0D) % 360.0D, 0.0D, 1.0D, 0.0D);
		GL11.glCallList(coneMeshes[safeColor]);

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, prevLightX, prevLightY);
		GL11.glPopMatrix();
		GL11.glPopAttrib();
	}

	public static int generateConeMesh(float length, float radius, int sides, float r, float g, float b) {
		int list = GL11.glGenLists(1);
		GL11.glNewList(list, GL11.GL_COMPILE);

		float oX = 0.0F;
		float oY = 0.1708F;
		float oZ = 0.0F;

		float[] vertices = new float[(1 + sides) * 3];
		vertices[0] = oX;
		vertices[1] = oY;
		vertices[2] = oZ;

		Vec3 vertex = Vec3.createVectorHelper(0.0D, radius, 0.0D);
		for (int i = 0; i < sides; i++) {
			vertex.rotateAroundX((float) (2.0D * Math.PI * (1.0F / sides)));
			vertices[(i + 1) * 3] = (float) vertex.xCoord + oX + length;
			vertices[(i + 1) * 3 + 1] = (float) vertex.yCoord + oY;
			vertices[(i + 1) * 3 + 2] = (float) vertex.zCoord + oZ;
		}

		Tessellator tes = Tessellator.instance;
		tes.startDrawing(GL11.GL_TRIANGLES);
		float alpha = 1.0F;
		for (int m = -1; m <= 1; m += 2) {
			for (int i = 2; i <= sides; i++) {
				tes.setColorRGBA_F(r, g, b, alpha);
				tes.addVertex(vertices[0], vertices[1], vertices[2]);
				tes.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.0F);
				tes.addVertex(vertices[(i - 1) * 3] * m, vertices[(i - 1) * 3 + 1], vertices[(i - 1) * 3 + 2]);
				tes.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.0F);
				tes.addVertex(vertices[i * 3] * m, vertices[i * 3 + 1], vertices[i * 3 + 2]);
			}
			tes.setColorRGBA_F(r, g, b, alpha);
			tes.addVertex(vertices[0], vertices[1], vertices[2]);
			tes.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.0F);
			tes.addVertex(vertices[sides * 3] * m, vertices[sides * 3 + 1], vertices[sides * 3 + 2]);
			tes.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.0F);
			tes.addVertex(vertices[3] * m, vertices[4], vertices[5]);
		}
		tes.draw();

		GL11.glEndList();
		return list;
	}
}
