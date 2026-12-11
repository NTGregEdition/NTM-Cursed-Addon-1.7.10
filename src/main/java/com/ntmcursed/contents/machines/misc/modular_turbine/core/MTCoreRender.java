package com.ntmcursed.contents.machines.misc.modular_turbine.core;

import com.hbm.render.item.ItemRenderBase;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentRender;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class MTCoreRender extends TileEntitySpecialRenderer {
	@SideOnly(Side.CLIENT)
	public static class MTCoreItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, 2.0D, 0.0D);
			GL11.glScaled(18.0D, 18.0D, 18.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(4.0D, 4.0D, 4.0D);
		}

		@Override
		public void renderCommon() {
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(ModularTurbineComponentRender.tex1);
			ModularTurbineComponentRender.getMdl().renderPart("Core");
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(x + 0.5D, y, z + 0.5D);
		switch (te.getBlockMetadata() - 10) {
			case 2: LeafiaGls.rotate(180.0F, 0.0F, 1.0F, 0.0F); break;
			case 3: LeafiaGls.rotate(0.0F, 0.0F, 1.0F, 0.0F); break;
			case 4: LeafiaGls.rotate(270.0F, 0.0F, 1.0F, 0.0F); break;
			case 5: LeafiaGls.rotate(90.0F, 0.0F, 1.0F, 0.0F); break;
			default: break;
		}
		LeafiaGls.shadeModel(GL11.GL_SMOOTH);
		bindTexture(ModularTurbineComponentRender.tex1);
		ModularTurbineComponentRender.getMdl().renderPart("Core");
		LeafiaGls.shadeModel(GL11.GL_FLAT);
		LeafiaGls.popMatrix();
	}
}
