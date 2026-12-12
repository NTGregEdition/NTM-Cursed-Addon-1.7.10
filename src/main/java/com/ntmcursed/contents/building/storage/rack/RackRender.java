package com.ntmcursed.contents.building.storage.rack;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RackRender extends TileEntitySpecialRenderer {

	private static final String BASE_PATH = "decoration/sellacity/storagerack/";
	public static final HFRWavefrontObject MODEL = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/" + BASE_PATH + "rackfinal.obj"));
	public static final ResourceLocation TEX = new ResourceLocation(CursedAddon.MODID, "textures/models/" + BASE_PATH + "rack.png");
	private static final ResourceLocation PALLET = new ResourceLocation("textures/blocks/planks_spruce.png");
	private static final RenderBlocks BLOCK_RENDERER = new RenderBlocks();

	public static class RackItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -3.5D, 0.0D);
			GL11.glScaled(3.5D, 3.5D, 3.5D);
		}

		@Override
		public void renderCommon() {
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
			MODEL.renderPart("rack");
			MODEL.renderPart("poles");
			MODEL.renderPart("support");
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	private void renderCrateBlock(Block block, int meta, double cx, double cy, double cz) {
		GL11.glPushMatrix();
		GL11.glTranslated(cx, cy, cz);
		GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
		bindTexture(TextureMap.locationBlocksTexture);
		BLOCK_RENDERER.renderBlockAsItem(block, meta, 1.0F);
		GL11.glPopMatrix();
	}

	@Override
	public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
		if (!(te instanceof RackTE)) return;
		RackTE rack = (RackTE) te;

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		switch (te.getBlockMetadata() - 10) {
			case 2: GL11.glRotatef(180F, 0F, 1F, 0F); break;
			case 3: GL11.glRotatef(0F, 0F, 1F, 0F); break;
			case 4: GL11.glRotatef(270F, 0F, 1F, 0F); break;
			case 5: GL11.glRotatef(90F, 0F, 1F, 0F); break;
			default: break;
		}
		GL11.glTranslated(0.0D, 0.0D, -0.5D);

		bindTexture(TEX);
		MODEL.renderPart("rack");
		MODEL.renderPart("poles");
		MODEL.renderPart("support");

		boolean palletLower = false;
		boolean palletUpper = false;
		if (rack.crates[0] != null) {
			palletLower = true;
			renderCrateBlock(rack.crates[0], rack.metas[0], -0.625D, 0.875D, -0.125D);
		}
		if (rack.crates[1] != null) {
			palletLower = true;
			renderCrateBlock(rack.crates[1], rack.metas[1], 0.625D, 0.875D, -0.125D);
		}
		if (rack.crates[2] != null) {
			palletUpper = true;
			renderCrateBlock(rack.crates[2], rack.metas[2], -0.625D, 2.25D, -0.125D);
		}
		if (rack.crates[3] != null) {
			palletUpper = true;
			renderCrateBlock(rack.crates[3], rack.metas[3], 0.625D, 2.25D, -0.125D);
		}

		bindTexture(PALLET);
		if (palletLower) {
			MODEL.renderPart("palletLower");
		}
		if (palletUpper) {
			MODEL.renderPart("palletUpper");
		}
		GL11.glPopMatrix();
	}
}
