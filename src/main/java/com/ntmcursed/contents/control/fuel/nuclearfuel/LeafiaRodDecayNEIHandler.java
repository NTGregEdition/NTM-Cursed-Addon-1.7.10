package com.ntmcursed.contents.control.fuel.nuclearfuel;

import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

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
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * NEI handler displaying breeding / decay conversions between Leafia nuclear fuel rods.
 */
@SideOnly(Side.CLIENT)
public class LeafiaRodDecayNEIHandler extends TemplateRecipeHandler {

	public static final String KEY = "ntmcursedGenericRodDecay";
	private static final ResourceLocation TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/gui/jei/gui_nei_fusion.png");
	private static final int PANEL_X = 28;
	private static final int PANEL_Y = 20;

	public class Recipe extends CachedRecipe {

		private final PositionedStack input;
		private final PositionedStack output;

		public Recipe(LeafiaRodItem rod) {
			this.input = new PositionedStack(new ItemStack(rod), PANEL_X + 1, PANEL_Y + 1);
			this.output = new PositionedStack(new ItemStack(rod.newFuel), PANEL_X + 91, PANEL_Y + 1);
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return Collections.singletonList(input);
		}

		@Override
		public PositionedStack getResult() {
			return output;
		}
	}

	@Override
	public String getRecipeName() {
		return I18nUtil.resolveKey("info.leafiarod.jei.decay");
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
		drawTexturedModalRect(PANEL_X, PANEL_Y, 33, 33, 109, 19);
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
		for (LeafiaRodItem rod : LeafiaRodItem.fromResourceMap.values()) {
			if (rod.newFuel == null) {
				continue;
			}
			ItemStack inStack = new ItemStack(rod);
			ItemStack outStack = new ItemStack(rod.newFuel);
			if (result != null && !NEIServerUtils.areStacksSameTypeCrafting(outStack, result)) {
				continue;
			}
			if (ingredient != null && !NEIServerUtils.areStacksSameTypeCrafting(inStack, ingredient)) {
				continue;
			}
			arecipes.add(new Recipe(rod));
		}
	}
}
