package com.ntmcursed.contents.machines.processing.solblaster.recipes;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import com.hbm.util.Tuple.Pair;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.processing.solblaster.container.SolBlasterGUI;
import com.ntmcursed.contents.machines.processing.solblaster.recipes.SolBlasterRecipes.ItemOrOreDict;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.opengl.GL11;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static codechicken.lib.gui.GuiDraw.drawTexturedModalRect;

@SideOnly(Side.CLIENT)
public class SolBlasterNEIHandler extends TemplateRecipeHandler {
	public static final String KEY = "ntmSolBlaster";
	private static final ResourceLocation TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/gui/nei/blaster.png");
	private static final int PANEL_X = 28;
	private static final int PANEL_Y = 24;

	public class Recipe extends CachedRecipe {
		private final PositionedStack input;
		private final PositionedStack output;

		Recipe(List<ItemStack> inputs, ItemStack output) {
			this.input = new PositionedStack(inputs, PANEL_X + 1, PANEL_Y + 1);
			this.output = new PositionedStack(output, PANEL_X + 91, PANEL_Y + 1);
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
		return StatCollector.translateToLocal("tile.sol_blaster.name");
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
	public Class<? extends GuiContainer> getGuiClass() {
		return SolBlasterGUI.class;
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(PANEL_X + 20, PANEL_Y, 68, 19), KEY));
	}

	@Override
	public void drawBackground(int recipe) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(PANEL_X, PANEL_Y, 33, 33, 109, 19);
	}

	private List<Recipe> buildAllRecipes() {
		List<Recipe> list = new ArrayList<Recipe>();
		for (Map.Entry<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>> entryItem : SolBlasterRecipes.recipes.entrySet()) {
			for (Map.Entry<Integer, Pair<Item, Integer>> entryMeta : entryItem.getValue().entrySet()) {
				if (entryMeta.getValue() == null) continue;
				List<ItemStack> inputs = new ArrayList<ItemStack>();
				if (!entryItem.getKey().isOreDict) {
					if (entryItem.getKey().item != null) {
						inputs.add(new ItemStack(entryItem.getKey().item, 1, entryMeta.getKey()));
					}
				} else {
					inputs.addAll(OreDictionary.getOres(entryItem.getKey().dict));
				}
				if (!inputs.isEmpty()) {
					ItemStack out = new ItemStack(entryMeta.getValue().getKey(), 1, entryMeta.getValue().getValue());
					list.add(new Recipe(inputs, out));
				}
			}
		}
		return list;
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (KEY.equals(outputId) && getClass() == SolBlasterNEIHandler.class) {
			arecipes.addAll(buildAllRecipes());
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		for (Recipe rec : buildAllRecipes()) {
			if (NEIServerUtils.areStacksSameTypeCrafting(rec.output.item, result)) {
				arecipes.add(rec);
			}
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		for (Recipe rec : buildAllRecipes()) {
			if (rec.input.contains(ingredient)) {
				arecipes.add(rec);
			}
		}
	}
}
