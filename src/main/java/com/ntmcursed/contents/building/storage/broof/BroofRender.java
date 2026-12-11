package com.ntmcursed.contents.building.storage.broof;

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

@SideOnly(Side.CLIENT)
public class BroofRender extends TileEntitySpecialRenderer {

	public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/decoration/broof/broof.obj"));
	public static final ResourceLocation TEX = new ResourceLocation(CursedAddon.MODID, "textures/models/decoration/broof/broof.png");

	public static class BroofItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -2.5D, 0.0D);
			GL11.glScaled(3.5D, 3.5D, 3.5D);
		}

		@Override
		public void renderCommon() {
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glAlphaFunc(GL11.GL_ALWAYS, 0.0F);
			Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
			MODEL.renderAll();
			GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
			GL11.glDisable(GL11.GL_BLEND);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		bindTexture(TEX);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glAlphaFunc(GL11.GL_ALWAYS, 0.0F);
		MODEL.renderAll();
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}
}
