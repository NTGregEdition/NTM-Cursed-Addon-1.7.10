package com.ntmcursed.client.render;

import org.lwjgl.opengl.GL11;

import com.ntmcursed.meteor.DiverterBlock;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

/**
 * Draws the meteor beacon with the same four boxes as Cursed's {@code radio_torch.json} model:
 * a narrow post, two crossed side panels and a flat plate at y = 6. Pixel coordinates and UVs are the ones from the
 * model, and the faces are emitted in the vertex order of the 1.8+ model baker so the mirrored UVs come out the same.
 */
public class DiverterRender implements ISimpleBlockRenderingHandler {

	@Override
	public int getRenderId() {
		return DiverterBlock.renderID;
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		// the item uses the flat diverter_icon sprite, like Cursed's item/generated model
		return false;
	}

	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
		if(!(block instanceof DiverterBlock)) return;
		IIcon icon = ((DiverterBlock) block).getModelIcon();
		if(icon == null) return;

		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		Tessellator tess = Tessellator.instance;
		GL11.glPushMatrix();
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		tess.startDrawingQuads();
		tess.setColorOpaque_F(1F, 1F, 1F);
		tess.setBrightness(0xF000F0);
		model(tess, icon, 0, 0, 0);
		tess.draw();
		GL11.glPopMatrix();
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		if(!(block instanceof DiverterBlock)) return false;
		IIcon icon = ((DiverterBlock) block).getModelIcon();
		if(icon == null) return false;

		Tessellator tess = Tessellator.instance;
		tess.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
		tess.setColorOpaque_F(1F, 1F, 1F);
		model(tess, icon, x, y, z);
		return true;
	}

	private static void model(Tessellator tess, IIcon icon, double ox, double oy, double oz) {

		// element 1: post, only top and bottom (shade false)
		up(tess, icon, ox, oy, oz, 7, 10, 7, 9, 9, 1, 1, 3, 3, 1F);
		down(tess, icon, ox, oy, oz, 7, 0, 7, 9, 9, 1, 9, 3, 11, 1F);

		// element 2: panel along X, east and west (shade false)
		east(tess, icon, ox, oy, oz, 9, 0, 6, 10, 11, 0, 0, 4, 11, 1F);
		west(tess, icon, ox, oy, oz, 7, 0, 6, 10, 11, 0, 0, 4, 11, 1F);

		// element 3: panel along Z, north and south (shade false)
		north(tess, icon, ox, oy, oz, 6, 0, 7, 10, 11, 0, 0, 4, 11, 1F);
		south(tess, icon, ox, oy, oz, 6, 0, 9, 10, 11, 0, 0, 4, 11, 1F);

		// element 4: flat plate, this one keeps the default shading (down face is darker)
		up(tess, icon, ox, oy, oz, 5, 6, 5, 11, 11, 10, 6, 4, 0, 1F);
		down(tess, icon, ox, oy, oz, 5, 6, 5, 11, 11, 10, 0, 4, 6, 0.5F);
	}

	/* All coordinates and UVs are in sixteenths of a block / texture. u1,v1 is the first vertex of the 1.8 face order. */

	private static void vert(Tessellator tess, IIcon icon, double ox, double oy, double oz, double x, double y, double z, double u, double v) {
		tess.addVertexWithUV(ox + x / 16D, oy + y / 16D, oz + z / 16D, icon.getInterpolatedU(u), icon.getInterpolatedV(v));
	}

	private static void shade(Tessellator tess, float s) {
		tess.setColorOpaque_F(s, s, s);
	}

	private static void up(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y, double z0, double x1, double z1, double u1, double v1, double u2, double v2, float s) {
		shade(t, s);
		vert(t, i, ox, oy, oz, x0, y, z0, u1, v1);
		vert(t, i, ox, oy, oz, x0, y, z1, u1, v2);
		vert(t, i, ox, oy, oz, x1, y, z1, u2, v2);
		vert(t, i, ox, oy, oz, x1, y, z0, u2, v1);
	}

	private static void down(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y, double z0, double x1, double z1, double u1, double v1, double u2, double v2, float s) {
		shade(t, s);
		vert(t, i, ox, oy, oz, x0, y, z1, u1, v1);
		vert(t, i, ox, oy, oz, x0, y, z0, u1, v2);
		vert(t, i, ox, oy, oz, x1, y, z0, u2, v2);
		vert(t, i, ox, oy, oz, x1, y, z1, u2, v1);
	}

	/** Face at z = z0, spanning x0..x1 and y0..y1 (the model's {@code north}). */
	private static void north(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y0, double z0, double x1, double y1, double u1, double v1, double u2, double v2, float s) {
		shade(t, s);
		vert(t, i, ox, oy, oz, x1, y1, z0, u1, v1);
		vert(t, i, ox, oy, oz, x1, y0, z0, u1, v2);
		vert(t, i, ox, oy, oz, x0, y0, z0, u2, v2);
		vert(t, i, ox, oy, oz, x0, y1, z0, u2, v1);
	}

	/** Face at z = z0, spanning x0..x1 and y0..y1 (the model's {@code south}). */
	private static void south(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y0, double z0, double x1, double y1, double u1, double v1, double u2, double v2, float s) {
		shade(t, s);
		vert(t, i, ox, oy, oz, x0, y1, z0, u1, v1);
		vert(t, i, ox, oy, oz, x0, y0, z0, u1, v2);
		vert(t, i, ox, oy, oz, x1, y0, z0, u2, v2);
		vert(t, i, ox, oy, oz, x1, y1, z0, u2, v1);
	}

	/** Face at x = x0, spanning z0..z1 and y0..y1 (the model's {@code west}). */
	private static void west(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y0, double z0, double z1, double y1, double u1, double v1, double u2, double v2, float s) {
		shade(t, s);
		vert(t, i, ox, oy, oz, x0, y1, z0, u1, v1);
		vert(t, i, ox, oy, oz, x0, y0, z0, u1, v2);
		vert(t, i, ox, oy, oz, x0, y0, z1, u2, v2);
		vert(t, i, ox, oy, oz, x0, y1, z1, u2, v1);
	}

	/** Face at x = x0, spanning z0..z1 and y0..y1 (the model's {@code east}). */
	private static void east(Tessellator t, IIcon i, double ox, double oy, double oz, double x0, double y0, double z0, double z1, double y1, double u1, double v1, double u2, double v2, float s) {
		shade(t, s);
		vert(t, i, ox, oy, oz, x0, y1, z1, u1, v1);
		vert(t, i, ox, oy, oz, x0, y0, z1, u1, v2);
		vert(t, i, ox, oy, oz, x0, y0, z0, u2, v2);
		vert(t, i, ox, oy, oz, x0, y1, z0, u2, v1);
	}
}