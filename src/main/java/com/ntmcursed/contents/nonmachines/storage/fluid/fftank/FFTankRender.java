package com.ntmcursed.contents.nonmachines.storage.fluid.fftank;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * TileEntitySpecialRenderer and item renderer for {@link FFTankBlock}.
 */
@SideOnly(Side.CLIENT)
public class FFTankRender extends TileEntitySpecialRenderer {

	public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
		new ResourceLocation(CursedAddon.MODID, "textures/_integrated/fluids/ff/ngf_fftank/fftank.obj")
	);
	public static final ResourceLocation TEX = new ResourceLocation(
		CursedAddon.MODID, "textures/_integrated/fluids/ff/ngf_fftank/fftank.png"
	);

	public static class FFTankItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -1.5D, 0.0D);
			GL11.glScaled(4.0D, 4.0D, 4.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(1.5D, 1.5D, 1.5D);
		}

		@Override
		public void renderCommon() {
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
			MODEL.renderPart("Body");
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof FFTankTE)) {
			return;
		}
		FFTankTE te = (FFTankTE) tile;
		GL11.glPushMatrix();
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		switch (te.getBlockMetadata() - BlockDummyable.offset) {
			case 2:
				GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 4:
				GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 3:
				GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 5:
				GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
				break;
			default:
				break;
		}
		bindTexture(TEX);
		MODEL.renderPart("Body");
		GL11.glShadeModel(GL11.GL_FLAT);
		Block above = te.getWorldObj().getBlock(te.xCoord, te.yCoord + 3, te.zCoord);
		if (above.isOpaqueCube() && above.getMaterial() != Material.air) {
			MODEL.renderPart("Frame");
		}
		GL11.glPopMatrix();
	}
}
