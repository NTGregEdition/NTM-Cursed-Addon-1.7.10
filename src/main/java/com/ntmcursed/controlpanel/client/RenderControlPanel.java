package com.ntmcursed.controlpanel.client;

import com.hbm.render.item.ItemRenderBase;
import com.ntmcursed.ClientProxy;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.ControlPanel;
import com.ntmcursed.controlpanel.TileEntityControlPanel;
import com.ntmcursed.controlpanel.instruments.types.nixie.NixieDisplay;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@SideOnly(Side.CLIENT)
public class RenderControlPanel extends TileEntitySpecialRenderer {

	private static final ResourceLocation FRONT_PANEL_TEX = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/control_panel_front.png");

	@Override
	public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float partialTicks) {
		if (!(tileEntity instanceof TileEntityControlPanel)) {
			return;
		}
		TileEntityControlPanel te = (TileEntityControlPanel) tileEntity;

		GL11.glPushMatrix();

		renderControlsByInsetType(te, x, y, z, true);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		switch (te.panelType) {
			case CUSTOM_PANEL:
				renderCustomPanel(te, x, y, z, partialTicks);
				break;
			case FRONT_PANEL:
				renderFrontPanel(te, x, y, z, partialTicks);
				break;
		}

		renderControlsByInsetType(te, x, y, z, false);

		GL11.glPopMatrix();
	}

	private static void renderControlsByInsetType(TileEntityControlPanel te, double x, double y, double z, boolean insetPass) {
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		te.updateTransform();
		if (te.panel.transform != null) {
			ClientProxy.AUX_GL_BUFFER.rewind();
			te.panel.transform.store(ClientProxy.AUX_GL_BUFFER);
			ClientProxy.AUX_GL_BUFFER.rewind();
			GL11.glMultMatrix(ClientProxy.AUX_GL_BUFFER);
		}
		for (Control control : te.panel.controls) {
			if ((control instanceof NixieDisplay) != insetPass) {
				continue;
			}
			float width = control.getSize()[0];
			float length = control.getSize()[1];
			GL11.glPushMatrix();
			GL11.glTranslatef(((width > 1 ? Math.abs(1 - width) / 2 : (width - 1) / 2)), 0, ((length > 1) ? Math.abs(1 - length) / 2 : (length - 1) / 2));
			control.render();
			GL11.glPopMatrix();
		}
		GL11.glPopMatrix();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
	}

	public static class ItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(-2.5D, -1.0D, 0.0D);
			GL11.glScaled(12.0D, 12.0D, 12.0D);
		}

		@Override
		public void renderCommon() {
			GL11.glTranslated(1.5D, 1.0D, -1.0D);
			Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.control_panel_custom_tex);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			ControlPanelModels.control_panel_custom.renderAll();
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	public void renderCustomPanel(TileEntityControlPanel te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);

		int metadata = te.getBlockMetadata();
		switch ((metadata & 3) + 2) {
			case 4:
				GL11.glRotatef(-180.0F, 1.0F, 0.0F, 0.0F);
				break;
			case 2:
				GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
				break;
			case 5:
				break;
			case 3:
				GL11.glRotatef(-270.0F, 1.0F, 0.0F, 0.0F);
				break;
			default:
				break;
		}

		boolean isUp = ((metadata >> 3) & 1) > 0;
		boolean isDown = ((metadata >> 2) & 1) > 0;
		if (isDown) {
			GL11.glRotatef(-180.0F, 1.0F, 0.0F, 0.0F);
			GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
			GL11.glTranslatef(0.0F, -1.0F, 0.0F);
		} else if (isUp) {
			GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
		} else {
			GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
		}

		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glPushMatrix();
		GL11.glTranslatef(-0.5F, 0.0F, -0.5F);

		float a_off = te.panel.a_off;
		float b_off = te.panel.b_off;
		float c_off = te.panel.c_off;
		float d_off = te.panel.d_off;
		float height = te.panel.height;
		float angle = te.panel.angle;

		float height1 = ControlPanel.getSlopeHeightFromZ(1 - c_off, height, -angle);
		float height0 = ControlPanel.getSlopeHeightFromZ(a_off, height, -angle);

		if (height != 0) {
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

			float u0 = 0.0F;
			float v0 = 0.0F;
			float u1 = 1.0F;
			float v1 = 1.0F;

			Block skin = te.getSkin();
			if (skin != null) {
				IIcon icon = skin.getIcon(2, te.getSkinMeta());
				if (icon == null) {
					icon = skin.getIcon(0, te.getSkinMeta());
				}
				if (icon != null) {
					bindTexture(TextureMap.locationBlocksTexture);
					u0 = icon.getMinU();
					u1 = icon.getMaxU();
					v0 = icon.getMinV();
					v1 = icon.getMaxV();
				} else {
					bindTexture(ControlPanelModels.control_panel_custom_tex);
				}
			} else {
				bindTexture(ControlPanelModels.control_panel_custom_tex);
			}

			Tessellator tess = Tessellator.instance;
			tess.startDrawingQuads();
			// back
			tess.addVertexWithUV(a_off, 0, 1 - d_off, u1, v1);
			tess.addVertexWithUV(a_off, height0, 1 - d_off, u1, v0);
			tess.addVertexWithUV(a_off, height0, b_off, u0, v0);
			tess.addVertexWithUV(a_off, 0, b_off, u0, v1);
			// left
			tess.addVertexWithUV(1 - c_off, 0, 1 - d_off, u1, v1);
			tess.addVertexWithUV(1 - c_off, height1, 1 - d_off, u1, v0);
			tess.addVertexWithUV(a_off, height0, 1 - d_off, u0, v0);
			tess.addVertexWithUV(a_off, 0, 1 - d_off, u0, v1);
			// right
			tess.addVertexWithUV(a_off, 0, b_off, u1, v1);
			tess.addVertexWithUV(a_off, height0, b_off, u1, v0);
			tess.addVertexWithUV(1 - c_off, height1, b_off, u0, v0);
			tess.addVertexWithUV(1 - c_off, 0, b_off, u0, v1);
			// front
			tess.addVertexWithUV(1 - c_off, 0, b_off, u1, v1);
			tess.addVertexWithUV(1 - c_off, height1, b_off, u1, v0);
			tess.addVertexWithUV(1 - c_off, height1, 1 - d_off, u0, v0);
			tess.addVertexWithUV(1 - c_off, 0, 1 - d_off, u0, v1);
			// top
			tess.addVertexWithUV(1 - c_off, height1, b_off, u1, v1);
			tess.addVertexWithUV(a_off, height0, b_off, u1, v0);
			tess.addVertexWithUV(a_off, height0, 1 - d_off, u0, v0);
			tess.addVertexWithUV(1 - c_off, height1, 1 - d_off, u0, v1);
			// bottom
			tess.addVertexWithUV(1 - c_off, 0, 1 - d_off, u0, v1);
			tess.addVertexWithUV(a_off, 0, 1 - d_off, u0, v0);
			tess.addVertexWithUV(a_off, 0, b_off, u1, v0);
			tess.addVertexWithUV(1 - c_off, 0, b_off, u1, v1);
			tess.draw();

			GL11.glEnable(GL11.GL_LIGHTING);
		}

		GL11.glPopMatrix();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glPopMatrix();
	}

	public void renderFrontPanel(TileEntityControlPanel te, double x, double y, double z, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);

		switch (te.getBlockMetadata()) {
			case 2:
				GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 4:
				GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 3:
				GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 5:
			default:
				break;
		}

		bindTexture(FRONT_PANEL_TEX);
		ControlPanelModels.control_panel_front.renderAll();

		GL11.glPopMatrix();
	}
}
