package com.ntmcursed.contents.miscellanous.regex_filter.pneumatic;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RegexFilterRender implements ISimpleBlockRenderingHandler {
	private static final int FULLBRIGHT = 0xF000F0;

	@Override
	public int getRenderId() {
		return RegexFilterBlock.renderID;
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		return true;
	}

	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
		if (!(block instanceof RegexFilterBlock)) {
			return;
		}
		IIcon icon = block.getIcon(0, 0);
		if (icon == null) {
			return;
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		Tessellator tess = Tessellator.instance;
		GL11.glPushMatrix();
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		tess.startDrawingQuads();
		tess.setBrightness(FULLBRIGHT);
		drawModel(tess, icon, 0, 0, 0, 0, true);
		tess.draw();
		GL11.glPopMatrix();
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		if (!(block instanceof RegexFilterBlock)) {
			return false;
		}
		IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, 0);
		if (icon == null) {
			return false;
		}
		int meta = world.getBlockMetadata(x, y, z) & 7;
		Tessellator tess = Tessellator.instance;
		tess.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
		drawModel(tess, icon, meta, x, y, z, false);
		return true;
	}

	private static void drawModel(Tessellator tess, IIcon icon, int meta, double ox, double oy, double oz, boolean inv) {
		int rx;
		int ry;
		switch (meta) {
			case 1: // UP
				rx = 180;
				ry = 0;
				break;
			case 2: // NORTH
				rx = 270;
				ry = 0;
				break;
			case 3: // SOUTH
				rx = 90;
				ry = 0;
				break;
			case 4: // WEST
				rx = 90;
				ry = 90;
				break;
			case 5: // EAST
				rx = 90;
				ry = 270;
				break;
			case 0: // DOWN
			default:
				rx = 0;
				ry = 0;
				break;
		}

		// Element 1: output flange [4, 0, 4] -> [12, 5, 12]
		quadNorth(tess, icon, ox, oy, oz, 4, 0, 4, 12, 5, 2.5, 2.5, 6.5, 0.0, false, rx, ry, inv);
		quadEast(tess, icon, ox, oy, oz, 12, 0, 4, 5, 12, 6.5, 2.5, 9.0, 6.5, true, rx, ry, inv);
		quadSouth(tess, icon, ox, oy, oz, 4, 0, 12, 12, 5, 6.5, 6.5, 2.5, 9.0, false, rx, ry, inv);
		quadWest(tess, icon, ox, oy, oz, 4, 0, 4, 5, 12, 2.5, 6.5, 0.0, 2.5, true, rx, ry, inv);
		quadUp(tess, icon, ox, oy, oz, 4, 5, 4, 12, 12, 2.5, 2.5, 6.5, 6.5, rx, ry, inv);
		quadDown(tess, icon, ox, oy, oz, 4, 0, 4, 12, 12, 2.5, 2.5, 6.5, 6.5, rx, ry, inv);

		// Element 2: input flange [4, 11, 4] -> [12, 16, 12]
		quadNorth(tess, icon, ox, oy, oz, 4, 11, 4, 12, 16, 9.5, 2.5, 13.5, 0.0, false, rx, ry, inv);
		quadEast(tess, icon, ox, oy, oz, 12, 11, 4, 16, 12, 11.5, 2.5, 14.0, 6.5, true, rx, ry, inv);
		quadSouth(tess, icon, ox, oy, oz, 4, 11, 12, 12, 16, 13.5, 6.5, 9.5, 9.0, false, rx, ry, inv);
		quadWest(tess, icon, ox, oy, oz, 4, 11, 4, 16, 12, 11.5, 6.5, 9.0, 2.5, true, rx, ry, inv);
		quadUp(tess, icon, ox, oy, oz, 4, 16, 4, 12, 12, 2.5, 2.5, 6.5, 6.5, rx, ry, inv);
		quadDown(tess, icon, ox, oy, oz, 4, 11, 4, 12, 12, 2.5, 2.5, 6.5, 6.5, rx, ry, inv);

		// Element 3: middle body [4.5, 5, 4.5] -> [11.5, 11, 11.5]
		quadNorth(tess, icon, ox, oy, oz, 4.5, 5, 4.5, 11.5, 11, 0.0, 9.0, 3.5, 12.0, false, rx, ry, inv);
		quadEast(tess, icon, ox, oy, oz, 11.5, 5, 4.5, 11, 11.5, 3.5, 9.0, 7.0, 12.0, false, rx, ry, inv);
		quadSouth(tess, icon, ox, oy, oz, 4.5, 5, 11.5, 11.5, 11, 7.0, 9.0, 10.5, 12.0, false, rx, ry, inv);
		quadWest(tess, icon, ox, oy, oz, 4.5, 5, 4.5, 11, 11.5, 10.5, 9.0, 14.0, 12.0, false, rx, ry, inv);
	}

	private static void applyShade(Tessellator tess, int nx, int ny, int nz, int rx, int ry, boolean inv) {
		double[] n = rotateVec(nx, ny, nz, rx, ry);
		float s = 1.0F;
		if (n[1] > 0.5D) s = 1.0F;
		else if (n[1] < -0.5D) s = 0.5F;
		else if (Math.abs(n[2]) > 0.5D) s = 0.8F;
		else if (Math.abs(n[0]) > 0.5D) s = 0.6F;
		tess.setColorOpaque_F(s, s, s);
		if (inv) {
			tess.setNormal((float) n[0], (float) n[1], (float) n[2]);
		}
	}

	private static double[] rotateVec(double x, double y, double z, int rx, int ry) {
		double x1 = x, y1 = y, z1 = z;
		int sx = ((rx % 360) + 360) % 360 / 90;
		for (int i = 0; i < sx; i++) {
			double ny = z1;
			double nz = -y1;
			y1 = ny;
			z1 = nz;
		}
		int sy = ((ry % 360) + 360) % 360 / 90;
		for (int i = 0; i < sy; i++) {
			double nx = -z1;
			double nz = x1;
			x1 = nx;
			z1 = nz;
		}
		return new double[]{x1, y1, z1};
	}

	private static void emitRotVert(Tessellator tess, IIcon icon, double ox, double oy, double oz, double px, double py, double pz, double u, double v, int rx, int ry) {
		double[] r = rotateVec(px - 8.0D, py - 8.0D, pz - 8.0D, rx, ry);
		tess.addVertexWithUV(
			ox + (r[0] + 8.0D) / 16.0D,
			oy + (r[1] + 8.0D) / 16.0D,
			oz + (r[2] + 8.0D) / 16.0D,
			icon.getInterpolatedU(u),
			icon.getInterpolatedV(v)
		);
	}

	private static void emitFace(Tessellator t, IIcon icon, double ox, double oy, double oz,
		double[] p0, double[] p1, double[] p2, double[] p3,
		double u1, double v1, double u2, double v2, boolean rot90,
		int nx, int ny, int nz, int rx, int ry, boolean inv) {
		applyShade(t, nx, ny, nz, rx, ry, inv);
		double[] uvs = rot90
			? new double[]{u1, v2, u2, v2, u2, v1, u1, v1}
			: new double[]{u1, v1, u1, v2, u2, v2, u2, v1};
		emitRotVert(t, icon, ox, oy, oz, p0[0], p0[1], p0[2], uvs[0], uvs[1], rx, ry);
		emitRotVert(t, icon, ox, oy, oz, p1[0], p1[1], p1[2], uvs[2], uvs[3], rx, ry);
		emitRotVert(t, icon, ox, oy, oz, p2[0], p2[1], p2[2], uvs[4], uvs[5], rx, ry);
		emitRotVert(t, icon, ox, oy, oz, p3[0], p3[1], p3[2], uvs[6], uvs[7], rx, ry);
	}

	private static void quadNorth(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y0, double z, double x1, double y1, double u1, double v1, double u2, double v2, boolean rot90, int rx, int ry, boolean inv) {
		emitFace(t, i, ox, oy, oz, new double[]{x1, y1, z}, new double[]{x1, y0, z}, new double[]{x0, y0, z}, new double[]{x0, y1, z}, u1, v1, u2, v2, rot90, 0, 0, -1, rx, ry, inv);
	}

	private static void quadSouth(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y0, double z, double x1, double y1, double u1, double v1, double u2, double v2, boolean rot90, int rx, int ry, boolean inv) {
		emitFace(t, i, ox, oy, oz, new double[]{x0, y1, z}, new double[]{x0, y0, z}, new double[]{x1, y0, z}, new double[]{x1, y1, z}, u1, v1, u2, v2, rot90, 0, 0, 1, rx, ry, inv);
	}

	private static void quadEast(Tessellator t, IIcon i, double ox, double oy, double oz, double x, double y0, double z0, double y1, double z1, double u1, double v1, double u2, double v2, boolean rot90, int rx, int ry, boolean inv) {
		emitFace(t, i, ox, oy, oz, new double[]{x, y1, z1}, new double[]{x, y0, z1}, new double[]{x, y0, z0}, new double[]{x, y1, z0}, u1, v1, u2, v2, rot90, 1, 0, 0, rx, ry, inv);
	}

	private static void quadWest(Tessellator t, IIcon i, double ox, double oy, double oz, double x, double y0, double z0, double y1, double z1, double u1, double v1, double u2, double v2, boolean rot90, int rx, int ry, boolean inv) {
		emitFace(t, i, ox, oy, oz, new double[]{x, y1, z0}, new double[]{x, y0, z0}, new double[]{x, y0, z1}, new double[]{x, y1, z1}, u1, v1, u2, v2, rot90, -1, 0, 0, rx, ry, inv);
	}

	private static void quadUp(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y, double z0, double x1, double z1, double u1, double v1, double u2, double v2, int rx, int ry, boolean inv) {
		emitFace(t, i, ox, oy, oz, new double[]{x0, y, z0}, new double[]{x0, y, z1}, new double[]{x1, y, z1}, new double[]{x1, y, z0}, u1, v1, u2, v2, false, 0, 1, 0, rx, ry, inv);
	}

	private static void quadDown(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y, double z0, double x1, double z1, double u1, double v1, double u2, double v2, int rx, int ry, boolean inv) {
		emitFace(t, i, ox, oy, oz, new double[]{x0, y, z1}, new double[]{x0, y, z0}, new double[]{x1, y, z0}, new double[]{x1, y, z1}, u1, v1, u2, v2, false, 0, -1, 0, rx, ry, inv);
	}
}
