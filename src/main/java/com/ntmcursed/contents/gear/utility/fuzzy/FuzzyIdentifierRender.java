package com.ntmcursed.contents.gear.utility.fuzzy;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.render.util.EnumSymbol;
import com.ntmcursed.init.Wave4GearRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class FuzzyIdentifierRender implements IItemRenderer {
	public static final FuzzyIdentifierRender INSTANCE = new FuzzyIdentifierRender();

	private float getDisplayAlpha(long offset) {
		return 1.0F - (float) Math.pow(Math.floorMod(System.currentTimeMillis() - offset, 100L) / 200.0F, 2.0D) * 2.0F;
	}

	@Override
	public boolean handleRenderType(ItemStack item, ItemRenderType type) {
		return type == ItemRenderType.ENTITY
				|| type == ItemRenderType.EQUIPPED
				|| type == ItemRenderType.EQUIPPED_FIRST_PERSON
				|| type == ItemRenderType.INVENTORY;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
		if (type == ItemRenderType.ENTITY) {
			return helper == ItemRendererHelper.ENTITY_ROTATION || helper == ItemRendererHelper.ENTITY_BOBBING;
		}
		return false;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack itemStackIn, Object... data) {
		if (itemStackIn == null || itemStackIn.getItem() != Wave4GearRegistrar.fuzzy_identifier) {
			return;
		}
		IIcon baseIcon = itemStackIn.getIconIndex();
		FluidType fluid = FuzzyIdentifierItem.getType(itemStackIn);
		if (fluid == null) {
			fluid = Fluids.NONE;
		}

		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		if (type == ItemRenderType.INVENTORY) {
			renderInventoryItem(baseIcon, fluid);
		} else {
			if (type == ItemRenderType.ENTITY) {
				GL11.glTranslated(-0.5D, -0.25D, 0.03125D);
			}
			Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationItemsTexture);
			if (baseIcon != null) {
				ItemRenderer.renderItemIn2D(
						Tessellator.instance,
						baseIcon.getMaxU(),
						baseIcon.getMinV(),
						baseIcon.getMinU(),
						baseIcon.getMaxV(),
						baseIcon.getIconWidth(),
						baseIcon.getIconHeight(),
						0.0625F
				);
			}
			renderWorldOverlays(fluid);
		}

		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}

	private void renderInventoryItem(IIcon baseIcon, FluidType fluid) {
		Minecraft mc = Minecraft.getMinecraft();
		Tessellator tess = Tessellator.instance;
		mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		if (baseIcon != null) {
			tess.startDrawingQuads();
			tess.addVertexWithUV(0.0D, 16.0D, 0.0D, baseIcon.getMinU(), baseIcon.getMaxV());
			tess.addVertexWithUV(16.0D, 16.0D, 0.0D, baseIcon.getMaxU(), baseIcon.getMaxV());
			tess.addVertexWithUV(16.0D, 0.0D, 0.0D, baseIcon.getMaxU(), baseIcon.getMinV());
			tess.addVertexWithUV(0.0D, 0.0D, 0.0D, baseIcon.getMinU(), baseIcon.getMinV());
			tess.draw();
		}

		ResourceLocation fluidTex = fluid.getTexture();
		int hex = fluid.getColor();
		float r1 = ((hex >>> 16) & 0xFF) / 255.0F;
		float g1 = ((hex >>> 8) & 0xFF) / 255.0F;
		float b1 = (hex & 0xFF) / 255.0F;

		if (fluid != Fluids.NONE && fluidTex != null) {
			mc.getTextureManager().bindTexture(fluidTex);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
			tess.startDrawingQuads();
			drawInvDroplet(tess, 9, 14, 13, 15, getDisplayAlpha(0L), r1, g1, b1);
			drawInvDroplet(tess, 5, 13, 13, 14, getDisplayAlpha(15L), r1, g1, b1);
			drawInvDroplet(tess, 7, 12, 13, 13, getDisplayAlpha(30L), r1, g1, b1);
			drawInvDroplet(tess, 8, 11, 10, 12, getDisplayAlpha(45L), r1, g1, b1);
			tess.draw();
		}

		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		tess.startDrawingQuads();
		for (int t = 0; t < 4; t++) {
			int px = 3;
			int py = 10;
			float r = 0.0F;
			float g = 0.0F;
			float b = 0.0F;
			switch (t) {
				case 0:
					px += 1;
					r = fluid.flammability / 4.0F;
					break;
				case 1:
					py -= 1;
					b = fluid.poison / 4.0F;
					break;
				case 2:
					px += 2;
					py -= 1;
					r = fluid.reactivity / 4.0F;
					g = fluid.reactivity / 4.0F;
					break;
				case 3:
					px += 1;
					py -= 2;
					if (fluid.symbol != EnumSymbol.NONE) {
						r = 1.0F;
						g = 1.0F;
						b = 1.0F;
					}
					break;
				default:
					break;
			}
			r = (float) Math.pow(r, 0.65D);
			g = (float) Math.pow(g, 0.65D);
			b = (float) Math.pow(b, 0.65D);
			double x0 = px;
			double x1 = px + 1;
			double yTop = 16.0D - (py + 1);
			double yBot = 16.0D - py;
			tess.setColorRGBA_F(r, g, b, 1.0F);
			tess.addVertex(x0, yBot, 0.01D);
			tess.addVertex(x1, yBot, 0.01D);
			tess.addVertex(x1, yTop, 0.01D);
			tess.addVertex(x0, yTop, 0.01D);
		}
		tess.draw();
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
	}

	private static double clampUV(double v) {
		return Math.max(0.0D, Math.min(1.0D, v));
	}

	private void drawInvDroplet(Tessellator tess, int px0, int py0, int px1, int py1, float alpha, float r, float g, float b) {
		double minU = clampUV((px0 * 1.5D - 8.0D) / 16.0D);
		double maxU = clampUV((px1 * 1.5D - 8.0D) / 16.0D);
		double minV = clampUV((py0 * 1.5D - 8.0D) / 16.0D);
		double maxV = clampUV((py1 * 1.5D - 8.0D) / 16.0D);
		double yTop = 16.0D - py1;
		double yBot = 16.0D - py0;
		tess.setColorRGBA_F(r, g, b, alpha);
		tess.addVertexWithUV(px0, yBot, 0.01D, minU, minV);
		tess.addVertexWithUV(px1, yBot, 0.01D, maxU, minV);
		tess.addVertexWithUV(px1, yTop, 0.01D, maxU, maxV);
		tess.addVertexWithUV(px0, yTop, 0.01D, minU, maxV);
	}

	private void renderWorldOverlays(FluidType fluid) {
		final double HALF_A_PIXEL = 0.03125D;
		final double PIX = 0.0625D;
		Minecraft mc = Minecraft.getMinecraft();
		Tessellator tess = Tessellator.instance;

		GL11.glPushMatrix();
		GL11.glTranslated(0.0D, 0.0D, 0.0D);

		int hex = fluid.getColor();
		float r1 = ((hex >>> 16) & 0xFF) / 255.0F;
		float g1 = ((hex >>> 8) & 0xFF) / 255.0F;
		float b1 = (hex & 0xFF) / 255.0F;

		ResourceLocation fluidTex = fluid.getTexture();
		if (fluid != Fluids.NONE && fluidTex != null) {
			mc.getTextureManager().bindTexture(fluidTex);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
			tess.startDrawingQuads();
			drawWorldDroplet(tess, PIX, HALF_A_PIXEL, 9, 14, 13, 15, r1, g1, b1, getDisplayAlpha(0L));
			drawWorldDroplet(tess, PIX, HALF_A_PIXEL, 5, 13, 13, 14, r1, g1, b1, getDisplayAlpha(15L));
			drawWorldDroplet(tess, PIX, HALF_A_PIXEL, 7, 12, 13, 13, r1, g1, b1, getDisplayAlpha(30L));
			drawWorldDroplet(tess, PIX, HALF_A_PIXEL, 8, 11, 10, 12, r1, g1, b1, getDisplayAlpha(45L));
			tess.draw();
		}

		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		tess.startDrawingQuads();
		for (int t = 0; t < 4; t++) {
			int x = 3;
			int y = 10;
			float r = 0.0F;
			float g = 0.0F;
			float b = 0.0F;
			switch (t) {
				case 0:
					x++;
					r = fluid.flammability / 4.0F;
					break;
				case 1:
					y--;
					b = fluid.poison / 4.0F;
					break;
				case 2:
					x += 2;
					y--;
					r = fluid.reactivity / 4.0F;
					g = fluid.reactivity / 4.0F;
					break;
				case 3:
					x++;
					y -= 2;
					if (fluid.symbol != EnumSymbol.NONE) {
						r = 1.0F;
						g = 1.0F;
						b = 1.0F;
					}
					break;
				default:
					break;
			}
			r = (float) Math.pow(r, 0.65D);
			g = (float) Math.pow(g, 0.65D);
			b = (float) Math.pow(b, 0.65D);
			tess.setColorRGBA_F(r, g, b, 1.0F);
			tess.addVertex(x * PIX, y * PIX, 0.001D);
			tess.addVertex((x + 1) * PIX, y * PIX, 0.001D);
			tess.addVertex((x + 1) * PIX, (y + 1) * PIX, 0.001D);
			tess.addVertex(x * PIX, (y + 1) * PIX, 0.001D);

			tess.addVertex((x + 1) * PIX, y * PIX, -PIX - 0.001D);
			tess.addVertex(x * PIX, y * PIX, -PIX - 0.001D);
			tess.addVertex(x * PIX, (y + 1) * PIX, -PIX - 0.001D);
			tess.addVertex((x + 1) * PIX, (y + 1) * PIX, -PIX - 0.001D);
		}
		tess.draw();
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glPopMatrix();
		mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
	}

	private void drawWorldDroplet(Tessellator tess, double pix, double halfPix, int x0, int y0, int x1, int y1,
			float r, float g, float b, float alpha) {
		double minU = clampUV((x0 * 1.5D - 8.0D) / 16.0D);
		double minV = clampUV((y0 * 1.5D - 8.0D) / 16.0D);
		double maxU = clampUV((x1 * 1.5D - 8.0D) / 16.0D);
		double maxV = clampUV((y1 * 1.5D - 8.0D) / 16.0D);
		double zFront = 0.001D;
		double zBack = -pix - 0.001D;

		tess.setColorRGBA_F(r, g, b, alpha);
		tess.addVertexWithUV(x0 * pix, y0 * pix, zFront, minU, minV);
		tess.addVertexWithUV(x1 * pix, y0 * pix, zFront, maxU, minV);
		tess.addVertexWithUV(x1 * pix, y1 * pix, zFront, maxU, maxV);
		tess.addVertexWithUV(x0 * pix, y1 * pix, zFront, minU, maxV);

		tess.addVertexWithUV(x1 * pix, y0 * pix, zBack, maxU, minV);
		tess.addVertexWithUV(x0 * pix, y0 * pix, zBack, minU, minV);
		tess.addVertexWithUV(x0 * pix, y1 * pix, zBack, minU, maxV);
		tess.addVertexWithUV(x1 * pix, y1 * pix, zBack, maxU, maxV);
	}
}
