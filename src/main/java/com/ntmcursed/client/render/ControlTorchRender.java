package com.ntmcursed.client.render;

import com.ntmcursed.controlpanel.ControlTorchBlock;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

/**
 * Draws {@link ControlTorchBlock} using LCA's {@code radio_torch.json} and {@code radio_torch_wall.json} geometry,
 * with a fullbright emissive bulb cap when lit and a flat item sprite via {@code ItemBlockControlTorch}.
 */
public class ControlTorchRender implements ISimpleBlockRenderingHandler {

	private static final int FULLBRIGHT = 0xF000F0;
	private static final double WALL_COS = Math.cos(Math.toRadians(-22.5D));
	private static final double WALL_SIN = Math.sin(Math.toRadians(-22.5D));

	@Override
	public int getRenderId() {
		return ControlTorchBlock.renderID;
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		return false;
	}

	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
		if (!(block instanceof ControlTorchBlock)) {
			return;
		}
		ControlTorchBlock torch = (ControlTorchBlock) block;
		IIcon icon = torch.getModelIcon();
		if (icon == null) {
			return;
		}

		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		Tessellator tess = Tessellator.instance;
		GL11.glPushMatrix();
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		tess.startDrawingQuads();
		model(tess, icon, 5, 0, 0, 0, FULLBRIGHT, torch.isOn());
		tess.draw();
		GL11.glPopMatrix();
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		if (!(block instanceof ControlTorchBlock)) {
			return false;
		}
		ControlTorchBlock torch = (ControlTorchBlock) block;
		boolean override = renderer.hasOverrideBlockTexture();
		IIcon icon = override ? renderer.overrideBlockTexture : torch.getModelIcon();
		if (icon == null) {
			return false;
		}

		int meta = world.getBlockMetadata(x, y, z) & 7;
		int worldBright = block.getMixedBrightnessForBlock(world, x, y, z);
		boolean emissive = torch.isOn() && !override;

		Tessellator tess = Tessellator.instance;
		model(tess, icon, meta, x, y, z, worldBright, emissive);
		return true;
	}

	private static void model(Tessellator tess, IIcon icon, int meta, double ox, double oy, double oz, int worldBright, boolean emissive) {
		boolean isWall = meta >= 1 && meta <= 4;
		int bulbBright = emissive ? FULLBRIGHT : worldBright;

		// Element 1: post, top and bottom caps (shade false)
		up(tess, icon, meta, ox, oy, oz, 7, 10, 7, 9, 9, 1, 1, 3, 3, 1.0F, bulbBright);
		down(tess, icon, meta, ox, oy, oz, 7, 0, 7, 9, 9, 1, 9, 3, 11, 1.0F, worldBright);

		// Element 2: panel along X (east at x=9, west at x=7; z=6..10)
		if (emissive) {
			east(tess, icon, meta, ox, oy, oz, 9, 7, 6, 10, 11, 0, 0, 4, 4, 1.0F, FULLBRIGHT);
			east(tess, icon, meta, ox, oy, oz, 9, 0, 6, 10, 7, 0, 4, 4, 11, 1.0F, worldBright);
			west(tess, icon, meta, ox, oy, oz, 7, 7, 6, 10, 11, 0, 0, 4, 4, 1.0F, FULLBRIGHT);
			west(tess, icon, meta, ox, oy, oz, 7, 0, 6, 10, 7, 0, 4, 4, 11, 1.0F, worldBright);
		} else {
			east(tess, icon, meta, ox, oy, oz, 9, 0, 6, 10, 11, 0, 0, 4, 11, 1.0F, worldBright);
			west(tess, icon, meta, ox, oy, oz, 7, 0, 6, 10, 11, 0, 0, 4, 11, 1.0F, worldBright);
		}

		// Element 3: panel along Z (north at z=7, south at z=9; x=6..10)
		if (emissive) {
			north(tess, icon, meta, ox, oy, oz, 6, 7, 7, 10, 11, 0, 0, 4, 4, 1.0F, FULLBRIGHT);
			north(tess, icon, meta, ox, oy, oz, 6, 0, 7, 10, 7, 0, 4, 4, 11, 1.0F, worldBright);
			south(tess, icon, meta, ox, oy, oz, 6, 7, 9, 10, 11, 0, 0, 4, 4, 1.0F, FULLBRIGHT);
			south(tess, icon, meta, ox, oy, oz, 6, 0, 9, 10, 7, 0, 4, 4, 11, 1.0F, worldBright);
		} else {
			north(tess, icon, meta, ox, oy, oz, 6, 0, 7, 10, 11, 0, 0, 4, 11, 1.0F, worldBright);
			south(tess, icon, meta, ox, oy, oz, 6, 0, 9, 10, 11, 0, 0, 4, 11, 1.0F, worldBright);
		}

		// Element 4: flat collar plate at y=6
		up(tess, icon, meta, ox, oy, oz, 5, 6, 5, 11, 11, 10, 6, 4, 0, 1.0F, worldBright);
		down(tess, icon, meta, ox, oy, oz, 5, 6, 5, 11, 11, 10, 0, 4, 6, isWall ? 1.0F : 0.5F, worldBright);
	}

	private static void vert(Tessellator tess, IIcon icon, int meta, double ox, double oy, double oz, double px, double py, double pz, double u, double v) {
		double wx;
		double wy;
		double wz;
		if (meta >= 1 && meta <= 4) {
			double dx = px - 8.0D;
			double dy = py;
			double dz = pz - 8.0D;
			double tx = dx * WALL_COS - dy * WALL_SIN;
			double ty = dx * WALL_SIN + dy * WALL_COS + 3.5D;
			double rx = tx - 8.0D;
			double rz = dz;
			switch (meta) {
				case 1: // east (attached to x=0 wall)
					wx = 8.0D + rx;
					wz = 8.0D + rz;
					break;
				case 3: // south (attached to z=0 wall)
					wx = 8.0D - rz;
					wz = 8.0D + rx;
					break;
				case 2: // west (attached to x=16 wall)
					wx = 8.0D - rx;
					wz = 8.0D - rz;
					break;
				case 4: // north (attached to z=16 wall)
				default:
					wx = 8.0D + rz;
					wz = 8.0D - rx;
					break;
			}
			wy = ty;
		} else {
			wx = px;
			wy = py;
			wz = pz;
		}
		tess.addVertexWithUV(ox + wx / 16.0D, oy + wy / 16.0D, oz + wz / 16.0D, icon.getInterpolatedU(u), icon.getInterpolatedV(v));
	}

	private static void setupQuad(Tessellator tess, float s, int brightness) {
		tess.setBrightness(brightness);
		tess.setColorOpaque_F(s, s, s);
	}

	private static void up(Tessellator t, IIcon i, int m, double ox, double oy, double oz, double x0, double y, double z0, double x1, double z1, double u1, double v1, double u2, double v2, float s, int b) {
		setupQuad(t, s, b);
		vert(t, i, m, ox, oy, oz, x0, y, z0, u1, v1);
		vert(t, i, m, ox, oy, oz, x0, y, z1, u1, v2);
		vert(t, i, m, ox, oy, oz, x1, y, z1, u2, v2);
		vert(t, i, m, ox, oy, oz, x1, y, z0, u2, v1);
	}

	private static void down(Tessellator t, IIcon i, int m, double ox, double oy, double oz, double x0, double y, double z0, double x1, double z1, double u1, double v1, double u2, double v2, float s, int b) {
		setupQuad(t, s, b);
		vert(t, i, m, ox, oy, oz, x0, y, z1, u1, v1);
		vert(t, i, m, ox, oy, oz, x0, y, z0, u1, v2);
		vert(t, i, m, ox, oy, oz, x1, y, z0, u2, v2);
		vert(t, i, m, ox, oy, oz, x1, y, z1, u2, v1);
	}

	private static void north(Tessellator t, IIcon i, int m, double ox, double oy, double oz, double x0, double y0, double z0, double x1, double y1, double u1, double v1, double u2, double v2, float s, int b) {
		setupQuad(t, s, b);
		vert(t, i, m, ox, oy, oz, x1, y1, z0, u1, v1);
		vert(t, i, m, ox, oy, oz, x1, y0, z0, u1, v2);
		vert(t, i, m, ox, oy, oz, x0, y0, z0, u2, v2);
		vert(t, i, m, ox, oy, oz, x0, y1, z0, u2, v1);
	}

	private static void south(Tessellator t, IIcon i, int m, double ox, double oy, double oz, double x0, double y0, double z0, double x1, double y1, double u1, double v1, double u2, double v2, float s, int b) {
		setupQuad(t, s, b);
		vert(t, i, m, ox, oy, oz, x0, y1, z0, u1, v1);
		vert(t, i, m, ox, oy, oz, x0, y0, z0, u1, v2);
		vert(t, i, m, ox, oy, oz, x1, y0, z0, u2, v2);
		vert(t, i, m, ox, oy, oz, x1, y1, z0, u2, v1);
	}

	private static void west(Tessellator t, IIcon i, int m, double ox, double oy, double oz, double x0, double y0, double z0, double z1, double y1, double u1, double v1, double u2, double v2, float s, int b) {
		setupQuad(t, s, b);
		vert(t, i, m, ox, oy, oz, x0, y1, z0, u1, v1);
		vert(t, i, m, ox, oy, oz, x0, y0, z0, u1, v2);
		vert(t, i, m, ox, oy, oz, x0, y0, z1, u2, v2);
		vert(t, i, m, ox, oy, oz, x0, y1, z1, u2, v1);
	}

	private static void east(Tessellator t, IIcon i, int m, double ox, double oy, double oz, double x0, double y0, double z0, double z1, double y1, double u1, double v1, double u2, double v2, float s, int b) {
		setupQuad(t, s, b);
		vert(t, i, m, ox, oy, oz, x0, y1, z1, u1, v1);
		vert(t, i, m, ox, oy, oz, x0, y0, z1, u1, v2);
		vert(t, i, m, ox, oy, oz, x0, y0, z0, u2, v2);
		vert(t, i, m, ox, oy, oz, x0, y1, z0, u2, v1);
	}
}
