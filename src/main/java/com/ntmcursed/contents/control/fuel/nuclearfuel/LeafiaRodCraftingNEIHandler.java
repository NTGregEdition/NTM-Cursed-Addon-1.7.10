package com.ntmcursed.contents.control.fuel.nuclearfuel;

import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.lwjgl.opengl.GL11;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * NEI handler displaying uncrafting recipes for Leafia nuclear fuel rods (when depletion &lt; 5%).
 */
@SideOnly(Side.CLIENT)
public class LeafiaRodCraftingNEIHandler extends TemplateRecipeHandler {

	public static final String KEY = "ntmcursedGenericRodUncrafting";
	private static final ResourceLocation TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/gui/jei/generic_fuel_uncrafting.png");
	private static final int PANEL_X = 35;
	private static final int PANEL_Y = 6;

	public class Recipe extends CachedRecipe {

		private final PositionedStack input;
		private final PositionedStack outputBase;
		private final PositionedStack outputRod;

		public Recipe(LeafiaRodItem rod) {
			this.input = new PositionedStack(new ItemStack(rod), PANEL_X + 2, PANEL_Y + 2);
			this.outputBase = new PositionedStack(new ItemStack(rod.baseItem, 1, rod.baseMeta), PANEL_X + 58, PANEL_Y + 12);
			this.outputRod = new PositionedStack(new ItemStack(LeafiaRodItem.emptyRodItem), PANEL_X + 76, PANEL_Y + 12);
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return Collections.singletonList(input);
		}

		@Override
		public PositionedStack getResult() {
			return outputBase;
		}

		@Override
		public List<PositionedStack> getOtherStacks() {
			return Arrays.asList(outputRod);
		}
	}

	@Override
	public String getRecipeName() {
		return I18nUtil.resolveKey("info.leafiarod.jei.name");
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
		drawTexturedModalRect(PANEL_X, PANEL_Y, 0, 0, 96, 56);
	}

	@Override
	public void drawExtras(int recipe) {
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		int ypos = PANEL_Y + 39;
		for (String s : I18nUtil.resolveKey("info.leafiarod.jei.message").split("\\$")) {
			font.drawString(s, PANEL_X + 96 / 2 - font.getStringWidth(s) / 2, ypos, 4210752);
			ypos += 9;
		}
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (KEY.equals(outputId)) {
			addMatching(null, null);
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		addMatching(result, null);
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (KEY.equals(inputId)) {
			addMatching(null, null);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		addMatching(null, ingredient);
	}

	private void addMatching(ItemStack result, ItemStack ingredient) {
		if (LeafiaRodItem.emptyRodItem == null) {
			return;
		}
		ItemStack emptyStack = new ItemStack(LeafiaRodItem.emptyRodItem);
		for (LeafiaRodItem rod : LeafiaRodItem.fromResourceMap.values()) {
			if (rod.baseItem == null) {
				continue;
			}
			ItemStack rodStack = new ItemStack(rod);
			ItemStack baseStack = new ItemStack(rod.baseItem, 1, rod.baseMeta);
			if (result != null
					&& !NEIServerUtils.areStacksSameTypeCrafting(baseStack, result)
					&& !NEIServerUtils.areStacksSameTypeCrafting(emptyStack, result)) {
				continue;
			}
			if (ingredient != null && !NEIServerUtils.areStacksSameTypeCrafting(rodStack, ingredient)) {
				continue;
			}
			arecipes.add(new Recipe(rod));
		}
	}
}
