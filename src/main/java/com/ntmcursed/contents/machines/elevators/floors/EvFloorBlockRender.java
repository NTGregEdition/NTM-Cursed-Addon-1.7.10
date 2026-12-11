package com.ntmcursed.contents.machines.elevators.floors;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * 1.7.10 ISimpleBlockRenderingHandler replacing upstream's EvFloorBakedModel.
 * Renders the painted front face on the 7 surrounding outer dummy wall blocks (meta &lt; extra).
 */
@SideOnly(Side.CLIENT)
public class EvFloorBlockRender implements ISimpleBlockRenderingHandler {
	@Override
	public int getRenderId() {
		return EvFloor.renderID;
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		return false;
	}

	@Override
	public void renderInventoryBlock(Block block, int meta, int modelId, RenderBlocks renderer) {
		// Handled by EvFloorRender.EvFloorItemRender
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		if (!(block instanceof EvFloor)) return false;
		int meta = world.getBlockMetadata(x, y, z);
		if (meta >= BlockDummyable.extra) {
			return false;
		}
		EvFloor floor = (EvFloor) block;
		int[] core = floor.findCore(world, x, y, z);
		if (core == null) return false;

		int coreMeta = world.getBlockMetadata(core[0], core[1], core[2]);
		int frontSide = coreMeta - 10;
		if (frontSide < 2 || frontSide > 5) return false;

		Block paintBlock = ModBlocks.block_steel;
		int paintMeta = 0;
		TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
		if (te instanceof EvFloorTE && ((EvFloorTE) te).paintBlock != null) {
			paintBlock = ((EvFloorTE) te).paintBlock;
			paintMeta = ((EvFloorTE) te).paintMeta;
		}

		IIcon icon = renderer.hasOverrideBlockTexture()
				? renderer.overrideBlockTexture
				: paintBlock.getIcon(frontSide, paintMeta);
		if (icon == null) {
			icon = block.getIcon(frontSide, 0);
		}
		if (icon == null) return false;

		int color = paintBlock.colorMultiplier(world, x, y, z);
		float r = ((color >> 16) & 0xFF) / 255.0F;
		float g = ((color >> 8) & 0xFF) / 255.0F;
		float b = (color & 0xFF) / 255.0F;

		ForgeDirection dir = ForgeDirection.getOrientation(frontSide);
		int brightness = block.getMixedBrightnessForBlock(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
		Tessellator tess = Tessellator.instance;
		tess.setBrightness(brightness);

		switch (frontSide) {
			case 2: // NORTH (-Z)
				renderer.setRenderBounds(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 2.0D / 16.0D);
				tess.setColorOpaque_F(0.8F * r, 0.8F * g, 0.8F * b);
				renderer.renderFaceZNeg(paintBlock, x, y, z, icon);
				break;
			case 3: // SOUTH (+Z)
				renderer.setRenderBounds(0.0D, 0.0D, 14.0D / 16.0D, 1.0D, 1.0D, 1.0D);
				tess.setColorOpaque_F(0.8F * r, 0.8F * g, 0.8F * b);
				renderer.renderFaceZPos(paintBlock, x, y, z, icon);
				break;
			case 4: // WEST (-X)
				renderer.setRenderBounds(0.0D, 0.0D, 0.0D, 2.0D / 16.0D, 1.0D, 1.0D);
				tess.setColorOpaque_F(0.6F * r, 0.6F * g, 0.6F * b);
				renderer.renderFaceXNeg(paintBlock, x, y, z, icon);
				break;
			case 5: // EAST (+X)
				renderer.setRenderBounds(14.0D / 16.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
				tess.setColorOpaque_F(0.6F * r, 0.6F * g, 0.6F * b);
				renderer.renderFaceXPos(paintBlock, x, y, z, icon);
				break;
			default:
				break;
		}
		return true;
	}
}
