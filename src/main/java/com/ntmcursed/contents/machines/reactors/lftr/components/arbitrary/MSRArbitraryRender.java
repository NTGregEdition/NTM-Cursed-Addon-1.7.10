package com.ntmcursed.contents.machines.reactors.lftr.components.arbitrary;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** TESR rendering the inset mimicked block face across all 6 sides of {@link MSRArbitraryBlock}. */
@SideOnly(Side.CLIENT)
public class MSRArbitraryRender extends TileEntitySpecialRenderer {
	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof MSRArbitraryTE)) {
			return;
		}
		MSRArbitraryTE te = (MSRArbitraryTE) tile;
		ItemStack slot0 = te.slots[0];
		if (slot0 == null || !(slot0.getItem() instanceof ItemBlock)) {
			return;
		}
		Block display = Block.getBlockFromItem(slot0.getItem());
		if (display == null) {
			return;
		}
		int meta = slot0.getItemDamage();

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);

		Tessellator tess = Tessellator.instance;
		double s = 6.0D / 16.0D;
		double d = 0.502D;

		for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
			IIcon icon = display.getIcon(facing.ordinal(), meta);
			if (icon == null) {
				icon = display.getBlockTextureFromSide(facing.ordinal());
			}
			if (icon == null) {
				continue;
			}
			if (te.getWorldObj() != null) {
				int light = te.getWorldObj().getLightBrightnessForSkyBlocks(
					te.xCoord + facing.offsetX,
					te.yCoord + facing.offsetY,
					te.zCoord + facing.offsetZ,
					0
				);
				int lx = light & 0xFFFF;
				int ly = light >> 16;
				OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) lx, (float) ly);
			}

			double u0 = icon.getMinU();
			double u1 = icon.getMaxU();
			double v0 = icon.getMinV();
			double v1 = icon.getMaxV();

			tess.startDrawingQuads();
			tess.setNormal(facing.offsetX, facing.offsetY, facing.offsetZ);
			switch (facing) {
				case DOWN:
					tess.addVertexWithUV(-s, -d, -s, u0, v0);
					tess.addVertexWithUV( s, -d, -s, u1, v0);
					tess.addVertexWithUV( s, -d,  s, u1, v1);
					tess.addVertexWithUV(-s, -d,  s, u0, v1);
					break;
				case UP:
					tess.addVertexWithUV(-s,  d,  s, u0, v1);
					tess.addVertexWithUV( s,  d,  s, u1, v1);
					tess.addVertexWithUV( s,  d, -s, u1, v0);
					tess.addVertexWithUV(-s,  d, -s, u0, v0);
					break;
				case NORTH:
					tess.addVertexWithUV( s, -s, -d, u0, v1);
					tess.addVertexWithUV(-s, -s, -d, u1, v1);
					tess.addVertexWithUV(-s,  s, -d, u1, v0);
					tess.addVertexWithUV( s,  s, -d, u0, v0);
					break;
				case SOUTH:
					tess.addVertexWithUV(-s, -s,  d, u0, v1);
					tess.addVertexWithUV( s, -s,  d, u1, v1);
					tess.addVertexWithUV( s,  s,  d, u1, v0);
					tess.addVertexWithUV(-s,  s,  d, u0, v0);
					break;
				case WEST:
					tess.addVertexWithUV(-d, -s, -s, u0, v1);
					tess.addVertexWithUV(-d, -s,  s, u1, v1);
					tess.addVertexWithUV(-d,  s,  s, u1, v0);
					tess.addVertexWithUV(-d,  s, -s, u0, v0);
					break;
				case EAST:
					tess.addVertexWithUV( d, -s,  s, u0, v1);
					tess.addVertexWithUV( d, -s, -s, u1, v1);
					tess.addVertexWithUV( d,  s, -s, u1, v0);
					tess.addVertexWithUV( d,  s,  s, u0, v0);
					break;
				default:
					break;
			}
			tess.draw();
		}

		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glPopMatrix();
	}
}
