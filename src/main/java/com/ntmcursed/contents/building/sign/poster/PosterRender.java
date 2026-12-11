package com.ntmcursed.contents.building.sign.poster;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

@SideOnly(Side.CLIENT)
public class PosterRender implements ISimpleBlockRenderingHandler {

	private static final double P0 = 1.0D / 16.0D;
	private static final double P1 = 15.0D / 16.0D;
	private static final double EPS = 0.1D / 16.0D;

	@Override
	public int getRenderId() {
		return PosterBlock.renderID;
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		return false;
	}

	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) { }

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, 0);
		if (icon == null) return false;

		int meta = world.getBlockMetadata(x, y, z);
		Tessellator tess = Tessellator.instance;
		tess.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
		tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);

		double u0 = icon.getMinU();
		double u1 = icon.getMaxU();
		double v0 = icon.getMinV();
		double v1 = icon.getMaxV();

		switch (meta) {
			case 3: // SOUTH: attached to z=0 face, facing +Z
				tess.addVertexWithUV(x + P0, y + P1, z + EPS, u0, v0);
				tess.addVertexWithUV(x + P0, y + P0, z + EPS, u0, v1);
				tess.addVertexWithUV(x + P1, y + P0, z + EPS, u1, v1);
				tess.addVertexWithUV(x + P1, y + P1, z + EPS, u1, v0);
				break;
			case 4: // WEST: attached to x=1 face, facing -X
				tess.addVertexWithUV(x + 1.0D - EPS, y + P1, z + P0, u0, v0);
				tess.addVertexWithUV(x + 1.0D - EPS, y + P0, z + P0, u0, v1);
				tess.addVertexWithUV(x + 1.0D - EPS, y + P0, z + P1, u1, v1);
				tess.addVertexWithUV(x + 1.0D - EPS, y + P1, z + P1, u1, v0);
				break;
			case 5: // EAST: attached to x=0 face, facing +X
				tess.addVertexWithUV(x + EPS, y + P1, z + P1, u0, v0);
				tess.addVertexWithUV(x + EPS, y + P0, z + P1, u0, v1);
				tess.addVertexWithUV(x + EPS, y + P0, z + P0, u1, v1);
				tess.addVertexWithUV(x + EPS, y + P1, z + P0, u1, v0);
				break;
			case 2: // NORTH: attached to z=1 face, facing -Z
			default:
				tess.addVertexWithUV(x + P1, y + P1, z + 1.0D - EPS, u0, v0);
				tess.addVertexWithUV(x + P1, y + P0, z + 1.0D - EPS, u0, v1);
				tess.addVertexWithUV(x + P0, y + P0, z + 1.0D - EPS, u1, v1);
				tess.addVertexWithUV(x + P0, y + P1, z + 1.0D - EPS, u1, v0);
				break;
		}
		return true;
	}
}
