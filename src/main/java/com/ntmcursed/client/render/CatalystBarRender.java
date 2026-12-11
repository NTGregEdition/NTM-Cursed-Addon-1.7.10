package com.ntmcursed.client.render;

import org.lwjgl.opengl.GL11;

import com.hbm.items.machine.ItemCatalyst;
import com.ntmcursed.CursedConfig;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;

/** Inventory icon of a catalyst with the melt bar tinted by the catalyst colour, as in the 1.12 addon. */
public class CatalystBarRender implements IItemRenderer {

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type == ItemRenderType.INVENTORY;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return false;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {

		IIcon icon = stack.getIconIndex();
		Tessellator tess = Tessellator.instance;

		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		tess.startDrawingQuads();
		tess.addVertexWithUV(0.0D, 16.0D, 0.0D, icon.getMinU(), icon.getMaxV());
		tess.addVertexWithUV(16.0D, 16.0D, 0.0D, icon.getMaxU(), icon.getMaxV());
		tess.addVertexWithUV(16.0D, 0.0D, 0.0D, icon.getMaxU(), icon.getMinV());
		tess.addVertexWithUV(0.0D, 0.0D, 0.0D, icon.getMinU(), icon.getMinV());
		tess.draw();

		if(!CursedConfig.disableAddonDFC) drawBar(tess, (ItemCatalyst) stack.getItem(), stack);

		GL11.glPopAttrib();
	}

	private static void drawBar(Tessellator tess, ItemCatalyst item, ItemStack stack) {

		double damage = item.getDurabilityForDisplay(stack);
		int color = item.getColor();
		float r = (color >> 16 & 255) / 255.0F;
		float g = (color >> 8 & 255) / 255.0F;
		float b = (color & 255) / 255.0F;

		if(damage > 0.666D && Math.floorMod(System.currentTimeMillis(), 400L) >= 200L) {
			r = 1.0F;
			g = 0.0F;
			b = 0.0F;
		} else {
			r += (0.1F - r) * (float) damage;
			g += (0.1F - g) * (float) damage;
			b += (0.1F - b) * (float) damage;
		}

		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		quad(tess, 2, 13, 13, 2, 0.0F, 0.0F, 0.0F);
		quad(tess, 2, 13, (int) Math.round(13.0D - damage * 13.0D), 1, r, g, b);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
	}

	private static void quad(Tessellator tess, int x, int y, int w, int h, float r, float g, float b) {
		tess.startDrawingQuads();
		tess.setColorOpaque_F(r, g, b);
		tess.addVertex(x, y, 0.0D);
		tess.addVertex(x, y + h, 0.0D);
		tess.addVertex(x + w, y + h, 0.0D);
		tess.addVertex(x + w, y, 0.0D);
		tess.draw();
	}
}
