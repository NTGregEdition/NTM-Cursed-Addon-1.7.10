package com.ntmcursed.contents.machines.powercores.ams.base;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** TESR and item renderer for {@link AMSBaseBlock}. */
@SideOnly(Side.CLIENT)
public class AMSBaseRender extends TileEntitySpecialRenderer {

	private static final ResourceLocation MDL0_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_base.obj");
	public static final ResourceLocation tex0 = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/ams_base.png");
	public static final ResourceLocation tex1 = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/ams/balefire/ams_base.png");
	private static final ResourceLocation TEX_SOLID_E = new ResourceLocation(CursedAddon.MODID, "textures/solid_emissive.png");
	private static HFRWavefrontObject mdl0;

	public static HFRWavefrontObject getModel() {
		if (mdl0 == null) {
			mdl0 = new HFRWavefrontObject(MDL0_LOC);
		}
		return mdl0;
	}

	public static class AMSBaseItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -1.5D, 0.0D);
			GL11.glScaled(3.5D, 3.5D, 3.5D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(0.6D, 0.6D, 0.6D);
		}

		@Override
		public void renderCommon() {
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex0);
			getModel().renderAll();
			GL11.glShadeModel(GL11.GL_FLAT);
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float partialTicks) {
		AMSBaseTE base = (AMSBaseTE) tileEntity;

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glRotatef(180F, 0F, 1F, 0F);

		if ((base.tanks[2].getTankType() == Fluids.ASCHRAB && base.tanks[3].getTankType() == Fluids.BALEFIRE)
				|| (base.tanks[2].getTankType() == Fluids.BALEFIRE && base.tanks[3].getTankType() == Fluids.ASCHRAB)) {
			bindTexture(tex1);
		} else {
			bindTexture(tex0);
		}
		getModel().renderAll();

		GL11.glPopMatrix();

		if (base.color > -1) {
			renderTileEntityAt2(base, x, y, z, partialTicks);
		}
		GL11.glEnable(GL11.GL_CULL_FACE);
	}

	public void renderTileEntityAt2(AMSBaseTE base, double x, double y, double z, float f) {
		float prevLX = OpenGlHelper.lastBrightnessX;
		float prevLY = OpenGlHelper.lastBrightnessY;

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 5.5D, z + 0.5D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glRotatef(180F, 0F, 1F, 0F);

		int rot = (int) ((System.nanoTime() / 100000000L) % 360L) * 3;

		double maxSize = 5;
		double minSize = 0.5;
		double scale = minSize;
		scale += ((((double) base.tanks[2].getFill()) / ((double) base.tanks[2].getMaxFill()))
				+ (((double) base.tanks[3].getFill()) / ((double) base.tanks[3].getMaxFill()))) * ((maxSize - minSize) / 2);
		GL11.glScaled(scale, scale, scale);

		bindTexture(TEX_SOLID_E);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);

		GL11.glRotatef(rot, 0F, 1F, 0F);
		GL11.glScalef(1.1F, 1.1F, 1.1F);
		GL11.glColor3f(0x20 / 255.0F, 0x20 / 255.0F, 0x40 / 255.0F);
		ResourceManager.sphere_ruv.renderAll();

		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();

		renderTileEntityAt3(base, x, y, z, f);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, prevLX, prevLY);
	}

	public void renderTileEntityAt3(AMSBaseTE base, double x, double y, double z, float f) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 5.5D, z + 0.5D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glRotatef(180F, 0F, 1F, 0F);

		double maxSize = 5;
		double minSize = 0.5;
		double scale = minSize;
		scale += ((((double) base.tanks[2].getFill()) / ((double) base.tanks[2].getMaxFill()))
				+ (((double) base.tanks[3].getFill()) / ((double) base.tanks[3].getMaxFill()))) * ((maxSize - minSize) / 2);
		GL11.glScaled(scale, scale, scale);

		GL11.glColor3f(((base.color & 0xFF0000) >> 16) / 255.0F, ((base.color & 0x00FF00) >> 8) / 255.0F, (base.color & 0x0000FF) / 255.0F);
		bindTexture(TEX_SOLID_E);

		int rot = (int) ((System.nanoTime() / 100000000L) % 360L) * 3;

		GL11.glRotatef(rot, 0F, 1F, 0F);
		GL11.glScalef(0.5F, 0.5F, 0.5F);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glScalef(1 / 0.5F, 1 / 0.5F, 1 / 0.5F);

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

		GL11.glRotatef(-rot * 2, 0F, 1F, 0F);
		GL11.glScalef(0.6F, 0.6F, 0.6F);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glScalef(1 / 0.6F, 1 / 0.6F, 1 / 0.6F);

		GL11.glRotatef(rot * 2, 0F, 1F, 0F);
		GL11.glScalef(0.7F, 0.7F, 0.7F);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glScalef(1 / 0.7F, 1 / 0.7F, 1 / 0.7F);

		GL11.glRotatef(-rot * 2, 0F, 1F, 0F);
		GL11.glScalef(0.8F, 0.8F, 0.8F);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glScalef(1 / 0.8F, 1 / 0.8F, 1 / 0.8F);

		GL11.glRotatef(rot * 2, 0F, 1F, 0F);
		GL11.glScalef(0.9F, 0.9F, 0.9F);
		ResourceManager.sphere_ruv.renderAll();
		GL11.glScalef(1 / 0.9F, 1 / 0.9F, 1 / 0.9F);

		GL11.glRotatef(-rot * 2, 0F, 1F, 0F);
		ResourceManager.sphere_ruv.renderAll();

		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		GL11.glPopMatrix();
	}
}
