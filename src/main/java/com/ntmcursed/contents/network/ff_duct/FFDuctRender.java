package com.ntmcursed.contents.network.ff_duct;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.lib.Library;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.util.ObjUtil;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

/**
 * ISimpleBlockRenderingHandler for {@link FFDuctStandard}.
 */
@SideOnly(Side.CLIENT)
public class FFDuctRender implements ISimpleBlockRenderingHandler {

	private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(
		new ResourceLocation(CursedAddon.MODID, "models/leafia/lftr/pipe_ff_bright_flat.obj")
	);

	@Override
	public void renderInventoryBlock(Block block, int meta, int modelId, RenderBlocks renderer) {
		GL11.glPushMatrix();
		Tessellator tess = Tessellator.instance;
		IIcon icon = block.getIcon(0, meta);
		IIcon overlay = block.getIcon(1, meta);
		tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
		boolean override = renderer.hasOverrideBlockTexture();
		if (override) {
			icon = renderer.overrideBlockTexture;
		}
		GL11.glRotated(180.0D, 0.0D, 1.0D, 0.0D);
		GL11.glScaled(1.25D, 1.25D, 1.25D);

		tess.startDrawingQuads();
		ObjUtil.renderPartWithIcon(MODEL, "pX", icon, tess, 0.0F, false);
		ObjUtil.renderPartWithIcon(MODEL, "nX", icon, tess, 0.0F, false);
		ObjUtil.renderPartWithIcon(MODEL, "pZ", icon, tess, 0.0F, false);
		ObjUtil.renderPartWithIcon(MODEL, "nZ", icon, tess, 0.0F, false);
		tess.draw();

		if (!override) {
			tess.startDrawingQuads();
			ObjUtil.setColor(Fluids.NONE.getColor());
			ObjUtil.renderPartWithIcon(MODEL, "pX", overlay, tess, 0.0F, false);
			ObjUtil.renderPartWithIcon(MODEL, "nX", overlay, tess, 0.0F, false);
			ObjUtil.renderPartWithIcon(MODEL, "pZ", overlay, tess, 0.0F, false);
			ObjUtil.renderPartWithIcon(MODEL, "nZ", overlay, tess, 0.0F, false);
			ObjUtil.clearColor();
			tess.draw();
		}

		GL11.glPopMatrix();
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		Tessellator tess = Tessellator.instance;
		int meta = world.getBlockMetadata(x, y, z);
		IIcon icon = block.getIcon(0, meta);
		IIcon overlay = block.getIcon(1, meta);
		tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
		boolean override = renderer.hasOverrideBlockTexture();
		if (override) {
			icon = renderer.overrideBlockTexture;
		}

		int color = 0xFF00FF;
		FluidType type = Fluids.NONE;
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof FFDuctTE) {
			type = ((FFDuctTE) te).getType();
			color = type.getColor();
		}

		tess.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
		tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);

		FFDuctStandard duct = block instanceof FFDuctStandard ? (FFDuctStandard) block : null;
		boolean pX = duct != null && duct.canConnectTo(world, x, y, z, Library.POS_X, type);
		boolean nX = duct != null && duct.canConnectTo(world, x, y, z, Library.NEG_X, type);
		boolean pY = duct != null && duct.canConnectTo(world, x, y, z, Library.POS_Y, type);
		boolean nY = duct != null && duct.canConnectTo(world, x, y, z, Library.NEG_Y, type);
		boolean pZ = duct != null && duct.canConnectTo(world, x, y, z, Library.POS_Z, type);
		boolean nZ = duct != null && duct.canConnectTo(world, x, y, z, Library.NEG_Z, type);

		boolean epX = duct == null || duct.isEnd(world, x, y, z, Library.POS_X, type);
		boolean enX = duct == null || duct.isEnd(world, x, y, z, Library.NEG_X, type);
		boolean epY = duct == null || duct.isEnd(world, x, y, z, Library.POS_Y, type);
		boolean enY = duct == null || duct.isEnd(world, x, y, z, Library.NEG_Y, type);
		boolean epZ = duct == null || duct.isEnd(world, x, y, z, Library.POS_Z, type);
		boolean enZ = duct == null || duct.isEnd(world, x, y, z, Library.NEG_Z, type);

		int mask = (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);

		tess.addTranslation(x + 0.5F, y + 0.5F, z + 0.5F);

		if (mask == 0) {
			renderPart(icon, overlay, color, override, tess, "pX");
			renderPart(icon, overlay, color, override, tess, "nX");
			renderPart(icon, overlay, color, override, tess, "pY");
			renderPart(icon, overlay, color, override, tess, "nY");
			renderPart(icon, overlay, color, override, tess, "pZ");
			renderPart(icon, overlay, color, override, tess, "nZ");
		} else if (mask == 32 || mask == 16 || mask == 48) {
			renderPart(icon, overlay, color, override, tess, epX ? "pX" : "pXf");
			renderPart(icon, overlay, color, override, tess, enX ? "nX" : "nXf");
		} else if (mask == 8 || mask == 4 || mask == 12) {
			renderPart(icon, overlay, color, override, tess, epY ? "pY" : "pYf");
			renderPart(icon, overlay, color, override, tess, enY ? "nY" : "nYf");
		} else if (mask == 2 || mask == 1 || mask == 3) {
			renderPart(icon, overlay, color, override, tess, epZ ? "nZ" : "nZf");
			renderPart(icon, overlay, color, override, tess, enZ ? "pZ" : "pZf");
		} else {
			if (pX) renderPart(icon, overlay, color, override, tess, "pX");
			if (nX) renderPart(icon, overlay, color, override, tess, "nX");
			if (pY) renderPart(icon, overlay, color, override, tess, "pY");
			if (nY) renderPart(icon, overlay, color, override, tess, "nY");
			if (pZ) renderPart(icon, overlay, color, override, tess, "nZ");
			if (nZ) renderPart(icon, overlay, color, override, tess, "pZ");

			if (!pX && !pY && !pZ) renderPart(icon, overlay, color, override, tess, "ppn");
			if (!pX && !pY && !nZ) renderPart(icon, overlay, color, override, tess, "ppp");
			if (!nX && !pY && !pZ) renderPart(icon, overlay, color, override, tess, "npn");
			if (!nX && !pY && !nZ) renderPart(icon, overlay, color, override, tess, "npp");
			if (!pX && !nY && !pZ) renderPart(icon, overlay, color, override, tess, "pnn");
			if (!pX && !nY && !nZ) renderPart(icon, overlay, color, override, tess, "pnp");
			if (!nX && !nY && !pZ) renderPart(icon, overlay, color, override, tess, "nnn");
			if (!nX && !nY && !nZ) renderPart(icon, overlay, color, override, tess, "nnp");
		}

		tess.addTranslation(-x - 0.5F, -y - 0.5F, -z - 0.5F);
		return true;
	}

	private static void renderPart(IIcon icon, IIcon overlay, int color, boolean override, Tessellator tess, String part) {
		ObjUtil.renderPartWithIcon(MODEL, part, icon, tess, 0.0F, true);
		if (!override) {
			ObjUtil.setColor(color);
			ObjUtil.renderPartWithIcon(MODEL, part, overlay, tess, 0.0F, true);
			ObjUtil.clearColor();
		}
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId) {
		return true;
	}

	@Override
	public int getRenderId() {
		return FFDuctStandard.renderID;
	}
}
