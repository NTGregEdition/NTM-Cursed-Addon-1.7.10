package com.ntmcursed.client.nei;

import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

import java.util.Arrays;
import java.util.List;

import org.lwjgl.opengl.GL11;

import com.hbm.blocks.ModBlocks;
import com.hbm.util.BobMathUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dfc.DfcRecipes;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

/** Spark conversions of the tungsten crate, laid out like the 1.12 community edition's DFC recipe page. */
public class DfcCrateRecipeHandler extends TemplateRecipeHandler {

	private static final String KEY = "ntmDfcCrate";
	private static final ResourceLocation TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/gui/nei/gui_nei_dfc.png");
	private static final int PANEL_X = 16;
	private static final int PANEL_Y = 6;

	public class Recipe extends CachedRecipe {

		private final PositionedStack input;
		private final PositionedStack output;
		private final long flux;

		Recipe(DfcRecipes.View view) {
			input = new PositionedStack(view.inputs, PANEL_X + 60, PANEL_Y + 31);
			output = new PositionedStack(view.output, PANEL_X + 96, PANEL_Y + 31);
			flux = view.flux;
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(cycleticks / 20, Arrays.asList(input));
		}

		@Override
		public PositionedStack getResult() {
			return output;
		}
	}

	@Override
	public String getRecipeName() {
		return StatCollector.translateToLocal("nei.dfc.crate");
	}

	@Override
	public String getGuiTexture() {
		return TEXTURE.toString();
	}

	@Override
	public String getOverlayIdentifier() {
		return KEY;
	}

	@Override
	public void drawBackground(int recipe) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(PANEL_X, PANEL_Y, 0, 0, 134, 52);
	}

	@Override
	public void drawExtras(int recipe) {

		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		String flux = BobMathUtil.getShortNumber(((Recipe) arecipes.get(recipe)).flux);

		font.drawString(StatCollector.translateToLocal("nei.dfc.spark"), PANEL_X + 8, PANEL_Y + 8, 0x404040);
		font.drawString(flux, PANEL_X + 80 - font.getStringWidth(flux), PANEL_Y + 8, 0xA82A0E);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if(outputId.equals(KEY)) addMatching(null, null);
		else super.loadCraftingRecipes(outputId, results);
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		addMatching(result, null);
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if(inputId.equals(KEY)) addMatching(null, null);
		else super.loadUsageRecipes(inputId, ingredients);
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if(ingredient.getItem() == Item.getItemFromBlock(ModBlocks.crate_tungsten)) addMatching(null, null);
		else addMatching(null, ingredient);
	}

	/** With neither filter every recipe is listed. */
	private void addMatching(ItemStack result, ItemStack ingredient) {

		for(DfcRecipes.View view : DfcRecipes.view()) {

			if(result != null && !NEIServerUtils.areStacksSameTypeCrafting(view.output, result)) continue;

			if(ingredient != null) {
				boolean found = false;
				for(ItemStack stack : view.inputs) found |= NEIServerUtils.areStacksSameTypeCrafting(stack, ingredient);
				if(!found) continue;
			}

			arecipes.add(new Recipe(view));
		}
	}
}
