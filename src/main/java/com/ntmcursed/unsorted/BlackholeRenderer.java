package com.ntmcursed.unsorted;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.dev.render.LeafiaBrush.BrushMode;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class BlackholeRenderer {
	private static final ResourceLocation MODEL_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/miscellaneous/blackhole/blackhole.obj");
	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation SOLID_E = new ResourceLocation(CursedAddon.MODID, "textures/solid_emissive.png");
	private static final ResourceLocation DISK_01 = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/miscellaneous/blackhole/disk_01.png");
	private static final ResourceLocation DISK_02 = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/miscellaneous/blackhole/disk_02.png");

	private static HFRWavefrontObject mdl;

	private static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = new HFRWavefrontObject(MODEL_LOC);
		}
		return mdl;
	}

	static float getRotation(float speed) {
		double mod = (System.currentTimeMillis() / 1000.0D * 360.0D) % (360.0D / speed);
		if (mod < 0.0D) {
			mod += (360.0D / speed);
		}
		return (float) (mod * speed);
	}

	private static void bind(ResourceLocation loc) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
	}

	public static void draw(boolean large) {
		HFRWavefrontObject model = getModel();
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glEnable(GL11.GL_CULL_FACE);

		bind(SOLID);
		GL11.glColor3f(0.0F, 0.0F, 0.0F);
		model.renderPart("Core");
		GL11.glColor3f(1.0F, 1.0F, 1.0F);

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

		bind(SOLID_E);
		GL11.glColor3f(1.0F, 0.35F, 0.127F);
		GL11.glPushMatrix();
		GL11.glRotatef(getRotation(0.75F), 0.0F, 1.0F, 0.0F);
		model.renderPart("Lens");
		GL11.glPushMatrix();
		GL11.glScaled(0.875D, 0.875D, 0.875D);
		model.renderPart("Lens");
		GL11.glPopMatrix();
		GL11.glPushMatrix();
		GL11.glScaled(0.75D, 0.75D, 0.75D);
		model.renderPart("Lens");
		GL11.glPopMatrix();
		GL11.glPopMatrix();
		GL11.glColor3f(1.0F, 1.0F, 1.0F);

		GL11.glDisable(GL11.GL_CULL_FACE);
		if (large) {
			LeafiaBrush brush = LeafiaBrush.instance;
			bind(SOLID_E);
			for (int y = -1; y <= 1; y += 2) {
				brush.startDrawing(BrushMode.TRIANGLE_FAN);
				brush.addVertexWithUVAndColor(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 1.0F, 1.0F, 1.0F, 0.35F);
				for (int i = 0; i <= 8; i++) {
					double rad = Math.PI * 2.0D / 8.0D * i;
					brush.addVertexWithUVAndColor(0.4D * Math.cos(rad), y * 8.0D, 0.4D * Math.sin(rad), 0.0D, 0.0D, 1.0F, 1.0F, 1.0F, 0.0F);
				}
				brush.draw();
			}
		}
		if (large) {
			GL11.glPushMatrix();
			GL11.glRotatef(getRotation(0.25F), 0.0F, 1.0F, 0.0F);
			GL11.glColor3f(0.75F, 0.75F, 0.75F);
			bind(DISK_02);
			model.renderPart("DiskOuter");
			GL11.glColor3f(1.0F, 1.0F, 1.0F);
			GL11.glPopMatrix();
		}

		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPushMatrix();
		GL11.glRotatef(getRotation(0.5F), 0.0F, 1.0F, 0.0F);
		if (large) {
			GL11.glColor3f(0.75F, 0.75F, 0.75F);
		}
		bind(DISK_01);
		model.renderPart("DiskInner");
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
		GL11.glPopMatrix();

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}
}
