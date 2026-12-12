package com.ntmcursed.contents.machines.research.amsp.analyzer;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** TESR and item renderer for {@link AMSPAnalyzerBlock}. */
@SideOnly(Side.CLIENT)
public class AMSPAnalyzerRender extends TileEntitySpecialRenderer {

	private static final ResourceLocation MDL_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/research/ams/ams_emitter.obj");
	public static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/research/ams/ams_emitter_fus.png");
	private static HFRWavefrontObject mdl;

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = new HFRWavefrontObject(MDL_LOC);
		}
		return mdl;
	}

	public static class AMSPAnalyzerItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -3.5D, 0.0D);
			GL11.glScaled(1.6D, 1.6D, 1.6D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(0.3D, 0.3D, 0.3D);
		}

		@Override
		public void renderCommon() {
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			getModel().renderAll();
			GL11.glShadeModel(GL11.GL_FLAT);
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 1.0D - 7.0D, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		bindTexture(tex);
		getModel().renderAll();
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}
}
