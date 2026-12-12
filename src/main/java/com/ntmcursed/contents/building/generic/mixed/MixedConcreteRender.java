package com.ntmcursed.contents.building.generic.mixed;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class MixedConcreteRender implements ISimpleBlockRenderingHandler, IItemRenderer {

	private static final int FULLBRIGHT = 0xF000F0;

	@Override
	public int getRenderId() {
		return BlockMixedConcrete.renderID;
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		return true;
	}

	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
		if (!(block instanceof BlockMixedConcrete)) return;
		BlockMixedConcrete mixed = (BlockMixedConcrete) block;
		renderCubeWithPair(mixed, 0, 5, 2);
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		if (!(block instanceof BlockMixedConcrete)) return false;
		BlockMixedConcrete mixed = (BlockMixedConcrete) block;

		int indexA = 0;
		int indexB = 5;
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof MixedConcreteTE) {
			indexA = ((MixedConcreteTE) te).indexA;
			indexB = ((MixedConcreteTE) te).indexB;
		}

		boolean hasOverride = renderer.hasOverrideBlockTexture();
		IIcon iconA = hasOverride ? renderer.overrideBlockTexture : mixed.getPaletteIcon(indexA);
		IIcon iconB = hasOverride ? renderer.overrideBlockTexture : mixed.getPaletteIcon(indexB);
		if (iconA == null || iconB == null) return false;

		int facingMeta = world.getBlockMetadata(x, y, z);
		ForgeDirection facing = ForgeDirection.getOrientation(facingMeta);
		if (facing == ForgeDirection.UNKNOWN) facing = ForgeDirection.NORTH;
		ForgeDirection opposite = facing.getOpposite();

		Tessellator tess = Tessellator.instance;
		boolean anyRendered = false;

		for (int side = 0; side < 6; side++) {
			ForgeDirection dir = ForgeDirection.getOrientation(side);
			int nx = x + dir.offsetX;
			int ny = y + dir.offsetY;
			int nz = z + dir.offsetZ;
			if (!renderer.renderAllFaces && !block.shouldSideBeRendered(world, nx, ny, nz, side)) {
				continue;
			}
			anyRendered = true;
			int brightness = block.getMixedBrightnessForBlock(world, nx, ny, nz);
			float shade = faceShade(side);
			tess.setBrightness(brightness);
			tess.setColorOpaque_F(shade, shade, shade);

			if (dir == facing) {
				drawFullFace(tess, side, x, y, z, iconA);
			} else if (dir == opposite) {
				drawFullFace(tess, side, x, y, z, iconB);
			} else {
				drawSplitFace(tess, side, x, y, z, facing, iconA, iconB);
			}
		}
		return anyRendered;
	}

	@Override
	public boolean handleRenderType(ItemStack item, ItemRenderType type) {
		return type == ItemRenderType.ENTITY || type == ItemRenderType.EQUIPPED
				|| type == ItemRenderType.EQUIPPED_FIRST_PERSON || type == ItemRenderType.INVENTORY;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
		return true;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
		Block block = Block.getBlockFromItem(item.getItem());
		if (!(block instanceof BlockMixedConcrete)) return;
		BlockMixedConcrete mixed = (BlockMixedConcrete) block;
		int[] pair = BlockMixedConcrete.pairFromStack(item);

		GL11.glPushMatrix();
		if (type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY) {
			GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		renderCubeWithPair(mixed, pair[0], pair[1], 2);
		GL11.glPopMatrix();
	}

	private static void renderCubeWithPair(BlockMixedConcrete mixed, int indexA, int indexB, int facingMeta) {
		IIcon iconA = mixed.getPaletteIcon(indexA);
		IIcon iconB = mixed.getPaletteIcon(indexB);
		if (iconA == null || iconB == null) return;

		ForgeDirection facing = ForgeDirection.getOrientation(facingMeta);
		ForgeDirection opposite = facing.getOpposite();

		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuads();
		for (int side = 0; side < 6; side++) {
			ForgeDirection dir = ForgeDirection.getOrientation(side);
			float shade = faceShade(side);
			tess.setBrightness(FULLBRIGHT);
			tess.setColorOpaque_F(shade, shade, shade);
			tess.setNormal(dir.offsetX, dir.offsetY, dir.offsetZ);
			if (dir == facing) {
				drawFullFace(tess, side, 0.0D, 0.0D, 0.0D, iconA);
			} else if (dir == opposite) {
				drawFullFace(tess, side, 0.0D, 0.0D, 0.0D, iconB);
			} else {
				drawSplitFace(tess, side, 0.0D, 0.0D, 0.0D, facing, iconA, iconB);
			}
		}
		tess.draw();
	}

	private static float faceShade(int side) {
		switch (side) {
			case 0: return 0.5F;
			case 1: return 1.0F;
			case 2:
			case 3: return 0.8F;
			case 4:
			case 5: return 0.6F;
			default: return 1.0F;
		}
	}

	private static void drawFullFace(Tessellator tess, int side, double ox, double oy, double oz, IIcon icon) {
		drawSubFace(tess, side, ox, oy, oz, 0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D, icon);
	}

	private static void drawSplitFace(Tessellator tess, int side, double ox, double oy, double oz, ForgeDirection facing, IIcon iconA, IIcon iconB) {
		boolean posFacing = facing.offsetX > 0 || facing.offsetY > 0 || facing.offsetZ > 0;
		IIcon lowHalf = posFacing ? iconB : iconA;
		IIcon highHalf = posFacing ? iconA : iconB;

		if (facing.offsetX != 0) {
			drawSubFace(tess, side, ox, oy, oz, 0.0D, 0.0D, 0.0D, 0.5D, 1.0D, 1.0D, lowHalf);
			drawSubFace(tess, side, ox, oy, oz, 0.5D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D, highHalf);
		} else if (facing.offsetY != 0) {
			drawSubFace(tess, side, ox, oy, oz, 0.0D, 0.0D, 0.0D, 1.0D, 0.5D, 1.0D, lowHalf);
			drawSubFace(tess, side, ox, oy, oz, 0.0D, 0.5D, 0.0D, 1.0D, 1.0D, 1.0D, highHalf);
		} else {
			drawSubFace(tess, side, ox, oy, oz, 0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 0.5D, lowHalf);
			drawSubFace(tess, side, ox, oy, oz, 0.0D, 0.0D, 0.5D, 1.0D, 1.0D, 1.0D, highHalf);
		}
	}

	private static void drawSubFace(
			Tessellator tess, int side, double ox, double oy, double oz,
			double minX, double minY, double minZ, double maxX, double maxY, double maxZ,
			IIcon icon
	) {
		switch (side) {
			case 0: // DOWN (y=0)
				vtx(tess, side, ox, oy, oz, minX, 0.0D, maxZ, icon);
				vtx(tess, side, ox, oy, oz, minX, 0.0D, minZ, icon);
				vtx(tess, side, ox, oy, oz, maxX, 0.0D, minZ, icon);
				vtx(tess, side, ox, oy, oz, maxX, 0.0D, maxZ, icon);
				break;
			case 1: // UP (y=1)
				vtx(tess, side, ox, oy, oz, minX, 1.0D, minZ, icon);
				vtx(tess, side, ox, oy, oz, minX, 1.0D, maxZ, icon);
				vtx(tess, side, ox, oy, oz, maxX, 1.0D, maxZ, icon);
				vtx(tess, side, ox, oy, oz, maxX, 1.0D, minZ, icon);
				break;
			case 2: // NORTH (z=0)
				vtx(tess, side, ox, oy, oz, maxX, maxY, 0.0D, icon);
				vtx(tess, side, ox, oy, oz, maxX, minY, 0.0D, icon);
				vtx(tess, side, ox, oy, oz, minX, minY, 0.0D, icon);
				vtx(tess, side, ox, oy, oz, minX, maxY, 0.0D, icon);
				break;
			case 3: // SOUTH (z=1)
				vtx(tess, side, ox, oy, oz, minX, maxY, 1.0D, icon);
				vtx(tess, side, ox, oy, oz, minX, minY, 1.0D, icon);
				vtx(tess, side, ox, oy, oz, maxX, minY, 1.0D, icon);
				vtx(tess, side, ox, oy, oz, maxX, maxY, 1.0D, icon);
				break;
			case 4: // WEST (x=0)
				vtx(tess, side, ox, oy, oz, 0.0D, maxY, minZ, icon);
				vtx(tess, side, ox, oy, oz, 0.0D, minY, minZ, icon);
				vtx(tess, side, ox, oy, oz, 0.0D, minY, maxZ, icon);
				vtx(tess, side, ox, oy, oz, 0.0D, maxY, maxZ, icon);
				break;
			case 5: // EAST (x=1)
				vtx(tess, side, ox, oy, oz, 1.0D, maxY, maxZ, icon);
				vtx(tess, side, ox, oy, oz, 1.0D, minY, maxZ, icon);
				vtx(tess, side, ox, oy, oz, 1.0D, minY, minZ, icon);
				vtx(tess, side, ox, oy, oz, 1.0D, maxY, minZ, icon);
				break;
			default:
				break;
		}
	}

	private static void vtx(Tessellator tess, int side, double ox, double oy, double oz, double lx, double ly, double lz, IIcon icon) {
		double su;
		double sv;
		switch (side) {
			case 0:
			case 1:
				su = lx;
				sv = lz;
				break;
			case 2:
				su = 1.0D - lx;
				sv = 1.0D - ly;
				break;
			case 3:
				su = lx;
				sv = 1.0D - ly;
				break;
			case 4:
				su = lz;
				sv = 1.0D - ly;
				break;
			case 5:
				su = 1.0D - lz;
				sv = 1.0D - ly;
				break;
			default:
				su = 0.0D;
				sv = 0.0D;
				break;
		}
		double u = icon.getInterpolatedU(su * 16.0D);
		double v = icon.getInterpolatedV(sv * 16.0D);
		tess.addVertexWithUV(ox + lx, oy + ly, oz + lz, u, v);
	}
}
