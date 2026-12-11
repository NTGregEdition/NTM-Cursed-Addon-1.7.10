package com.ntmcursed.contents.building.light;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.init.Wave1ERegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class LightRender extends TileEntitySpecialRenderer {

	public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/light.obj"));
	public static final ResourceLocation TEX = new ResourceLocation(CursedAddon.MODID, "textures/solid_emissive.png");

	public static class LightItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, 2.0D, 0.0D);
			GL11.glScaled(4.2D, 4.2D, 4.2D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(1.5D, 1.5D, 1.5D);
		}

		@Override
		public void renderCommon() {
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glColor4f(0.35F, 0.35F, 0.35F, 1.0F);
			MODEL.renderPart("Base");
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			MODEL.renderPart("Bulb");
			GL11.glEnable(GL11.GL_CULL_FACE);
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.99D, z + 0.5D);
		switch (te.getBlockMetadata() - BlockDummyable.offset) {
			case 2: GL11.glRotatef(180F, 0F, 1F, 0F); break;
			case 4: GL11.glRotatef(270F, 0F, 1F, 0F); break;
			case 3: GL11.glRotatef(0F, 0F, 1F, 0F); break;
			case 5: GL11.glRotatef(90F, 0F, 1F, 0F); break;
			default: break;
		}
		bindTexture(TEX);
		Block block = te.getWorldObj().getBlock(te.xCoord, te.yCoord, te.zCoord);
		GL11.glColor4f(0.35F, 0.35F, 0.35F, 1.0F);
		GL11.glDisable(GL11.GL_CULL_FACE);
		MODEL.renderPart("Base");
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		boolean lit = block == Wave1ERegistrar.lightLit;
		float prevLx = OpenGlHelper.lastBrightnessX;
		float prevLy = OpenGlHelper.lastBrightnessY;
		if (lit) {
			GL11.glDisable(GL11.GL_LIGHTING);
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		}
		MODEL.renderPart("Bulb");
		if (lit) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, prevLx, prevLy);
			GL11.glEnable(GL11.GL_LIGHTING);
		}
		GL11.glPopMatrix();
	}
}
