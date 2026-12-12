package com.ntmcursed.contents.network.ff_duct.utility;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.network.ff_duct.utility.pump.FFPumpTE;
import com.ntmcursed.init.Wave1DRegistrar;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

/**
 * TileEntitySpecialRenderer and item renderer for {@link FFConverterBlock} and {@link FFPumpBlock}.
 */
@SideOnly(Side.CLIENT)
public class FFDuctUtilityRender extends TileEntitySpecialRenderer {

	public static final HFRWavefrontObject MDL_CONVERTER = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/lftr/converter.obj"));
	public static final HFRWavefrontObject MDL_PUMP = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/lftr/pump.obj"));
	public static final ResourceLocation TEX_FF = new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/lftr/pipe_silver.png");
	public static final ResourceLocation TEX_NTMF = new ResourceLocation("hbm", "textures/blocks/pipe_silver.png");
	public static final ResourceLocation TEX_BOX = new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/lftr/pipe_converter.png");
	public static final ResourceLocation TEX_ARROW = new ResourceLocation(CursedAddon.MODID, "textures/models/leafia/lftr/pipe_converter_arrow.png");

	public static class FFDuctUtilityItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -2.0D, 0.0D);
			GL11.glScaled(16.0D, 16.0D, 16.0D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(4.0D, 4.0D, 4.0D);
		}

		@Override
		public void renderCommonWithStack(ItemStack stack) {
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			if (stack != null && stack.getItem().equals(Item.getItemFromBlock(Wave1DRegistrar.ff_pump))) {
				Minecraft.getMinecraft().getTextureManager().bindTexture(TEX_FF);
				MDL_PUMP.renderPart("pZ");
				Minecraft.getMinecraft().getTextureManager().bindTexture(TEX_BOX);
				MDL_PUMP.renderPart("Cylinder");
				Minecraft.getMinecraft().getTextureManager().bindTexture(TEX_ARROW);
				MDL_PUMP.renderPart("Cylinder");
			} else {
				Minecraft.getMinecraft().getTextureManager().bindTexture(TEX_FF);
				MDL_CONVERTER.renderPart("pZ");
				Minecraft.getMinecraft().getTextureManager().bindTexture(TEX_NTMF);
				MDL_CONVERTER.renderPart("nZ");
				Minecraft.getMinecraft().getTextureManager().bindTexture(TEX_BOX);
				MDL_CONVERTER.renderPart("Cube");
				Minecraft.getMinecraft().getTextureManager().bindTexture(TEX_ARROW);
				MDL_CONVERTER.renderPart("Cube");
			}
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof FFDuctUtilityTEBase)) {
			return;
		}
		FFDuctUtilityTEBase te = (FFDuctUtilityTEBase) tile;
		LeafiaGls.pushMatrix();
		LeafiaGls.enableLighting();
		LeafiaGls.enableCull();
		LeafiaGls.translate(x + 0.5D, y + 0.5D, z + 0.5D);

		Block block = te.getBlockType();
		if (block instanceof FFDuctUtilityBase) {
			ForgeDirection facing = FFDuctUtilityBase.getFacing(te.getWorldObj().getBlockMetadata(te.xCoord, te.yCoord, te.zCoord));
			switch (facing) {
				case SOUTH:
					LeafiaGls.rotate(180.0F, 0.0F, 1.0F, 0.0F);
					break;
				case EAST:
					LeafiaGls.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
					break;
				case WEST:
					LeafiaGls.rotate(90.0F, 0.0F, 1.0F, 0.0F);
					break;
				case UP:
					LeafiaGls.rotate(90.0F, 1.0F, 0.0F, 0.0F);
					break;
				case DOWN:
					LeafiaGls.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
					break;
				default:
					break;
			}

			int code = te.getType().getColor();
			float max = 240.0F / 255.0F;
			float red = ((code >>> 16) & 0xFF) / 255.0F;
			float green = ((code >>> 8) & 0xFF) / 255.0F;
			float blue = (code & 0xFF) / 255.0F;
			LeafiaGls.color(red * max, green * max, blue * max);
			float lightColor = 0.65F;
			float darkColor = 0.4F;
			boolean isBright = (red + green + blue) / 3.0F > 0.5F;

			if (te instanceof FFPumpTE) {
				bindTexture(TEX_FF);
				MDL_PUMP.renderPart("pZ");
				bindTexture(TEX_BOX);
				if (isBright) {
					LeafiaGls.color(darkColor, darkColor, darkColor);
				} else {
					LeafiaGls.color(lightColor, lightColor, lightColor);
				}
				MDL_PUMP.renderPart("Cylinder");
				LeafiaGls.color(1.0F, 1.0F, 1.0F);
				bindTexture(TEX_ARROW);
				MDL_PUMP.renderPart("Cylinder");
			} else {
				bindTexture(TEX_FF);
				MDL_CONVERTER.renderPart("pZ");
				bindTexture(TEX_NTMF);
				MDL_CONVERTER.renderPart("nZ");
				bindTexture(TEX_BOX);
				if (isBright) {
					LeafiaGls.color(darkColor, darkColor, darkColor);
				} else {
					LeafiaGls.color(lightColor, lightColor, lightColor);
				}
				MDL_CONVERTER.renderPart("Cube");
				LeafiaGls.color(1.0F, 1.0F, 1.0F);
				bindTexture(TEX_ARROW);
				MDL_CONVERTER.renderPart("Cube");
			}
		}

		LeafiaGls.popMatrix();
	}
}
