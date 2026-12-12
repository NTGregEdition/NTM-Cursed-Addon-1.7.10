package com.ntmcursed.contents.bomb.chud;

import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class NukeChudRender extends TileEntitySpecialRenderer {

	public static final ResourceLocation TEX = new ResourceLocation(CursedAddon.MODID, "textures/models/fatchud.png");

	public static class NukeChudItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -3.5D, 0.0D);
			GL11.glScaled(5.0D, 5.0D, 5.0D);
		}

		@Override
		public void renderCommon() {
			GL11.glRotated(180.0D, 0.0D, 1.0D, 0.0D);
			GL11.glTranslated(-0.75D, 0.0D, 0.0D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			GL11.glDisable(GL11.GL_CULL_FACE);
			Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
			ResourceManager.fatman.renderAll();
			GL11.glEnable(GL11.GL_CULL_FACE);
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_CULL_FACE);

		switch (te.getBlockMetadata()) {
			case 3:
				GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 5:
				GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 2:
				GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 4:
				GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
				break;
			default:
				break;
		}

		GL11.glShadeModel(GL11.GL_SMOOTH);
		bindTexture(TEX);
		ResourceManager.fatman.renderAll();
		GL11.glShadeModel(GL11.GL_FLAT);

		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}
}
