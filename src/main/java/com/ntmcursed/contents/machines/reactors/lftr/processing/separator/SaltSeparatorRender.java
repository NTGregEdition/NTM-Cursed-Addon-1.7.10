package com.ntmcursed.contents.machines.reactors.lftr.processing.separator;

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

/** TESR and item renderer for {@link SaltSeparatorBlock} ({@code vacuum_distill.obj}). */
@SideOnly(Side.CLIENT)
public class SaltSeparatorRender extends TileEntitySpecialRenderer {
	private static final ResourceLocation MODEL_LOC = new ResourceLocation(CursedAddon.MODID, "models/leafia/lftr/vacuum_distill.obj");
	public static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/lftr/vacuum_distill.png");
	private static HFRWavefrontObject mdl;

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = new HFRWavefrontObject(MODEL_LOC);
		}
		return mdl;
	}

	public static class SaltSeparatorItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -2.5D, 0.0D);
			GL11.glScaled(3.2D, 3.2D, 3.2D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(0.5D, 0.5D, 0.5D);
		}

		@Override
		public void renderCommon() {
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
			getModel().renderAll();
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		bindTexture(tex);
		getModel().renderAll();
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glPopMatrix();
	}
}
