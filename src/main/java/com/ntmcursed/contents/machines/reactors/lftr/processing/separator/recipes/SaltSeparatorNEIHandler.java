package com.ntmcursed.contents.machines.reactors.lftr.processing.separator.recipes;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.GuiRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.recipes.loader.GenericRecipes.IOutput;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.container.SaltSeparatorGUI;
import com.ntmcursed.init.Wave3LftrRegistrar;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;

/** NEI handler for {@link SaltSeparatorRecipes}, showing molten salt mixture inputs alongside HBM reagent & output fluids. */
@SideOnly(Side.CLIENT)
public class SaltSeparatorNEIHandler extends TemplateRecipeHandler implements ICompatNHNEI {
	public static final String KEY = "ntmSaltSeparator";
	private static final String TEXTURE = "hbm:textures/gui/nei/gui_nei.png";

	public class CachedSaltRecipe extends CachedRecipe {
		public final SaltSeparatorRecipe recipe;
		public final PositionedStack saltInput;
		public final PositionedStack[] inputs;
		public final PositionedStack[] outputs;
		public final PositionedStack machine;
		public final PositionedStack template;

		public CachedSaltRecipe(SaltSeparatorRecipe recipe) {
			this.recipe = recipe;

			List<Object> inObjects = new ArrayList<Object>();
			if (recipe.saltType != null && recipe.saltAmount > 0) {
				inObjects.add(ItemFluidIcon.make(recipe.saltType, recipe.saltAmount));
			}
			if (recipe.inputItem != null) {
				for (AStack a : recipe.inputItem) {
					inObjects.add(a.extractForNEI());
				}
			}
			if (recipe.inputFluid != null) {
				for (FluidStack f : recipe.inputFluid) {
					inObjects.add(ItemFluidIcon.make(f));
				}
			}

			List<Object> outObjects = new ArrayList<Object>();
			if (recipe.outputItem != null) {
				for (IOutput out : recipe.outputItem) {
					outObjects.add(out.getAllPossibilities());
				}
			}
			if (recipe.outputFluid != null) {
				for (FluidStack f : recipe.outputFluid) {
					outObjects.add(ItemFluidIcon.make(f));
				}
			}

			int[][] inPos = getSlotPositions(inObjects.size(), true);
			this.inputs = new PositionedStack[inPos.length];
			PositionedStack firstSalt = null;
			for (int i = 0; i < inPos.length; i++) {
				this.inputs[i] = new PositionedStack(inObjects.get(i), inPos[i][0], inPos[i][1]);
				if (i == 0 && recipe.saltType != null && recipe.saltAmount > 0) {
					firstSalt = this.inputs[i];
				}
			}
			this.saltInput = firstSalt;

			int[][] outPos = getSlotPositions(outObjects.size(), false);
			this.outputs = new PositionedStack[outPos.length];
			for (int i = 0; i < outPos.length; i++) {
				this.outputs[i] = new PositionedStack(outObjects.get(i), outPos[i][0], outPos[i][1]);
			}

			if (recipe.isPooled() && recipe.getPools().length > 0) {
				this.template = new PositionedStack(ItemBlueprints.make(recipe.getPools()[0]), 75, 10);
			} else {
				this.template = null;
			}
			this.machine = new PositionedStack(getMachinesForRecipe(), 75, this.template == null ? 31 : 38);
		}

		@Override
		public List<PositionedStack> getIngredients() {
			return getCycledIngredients(cycleticks / 20, Arrays.asList(inputs));
		}

		@Override
		public PositionedStack getResult() {
			return null;
		}

		@Override
		public List<PositionedStack> getOtherStacks() {
			List<PositionedStack> stacks = new ArrayList<PositionedStack>();
			stacks.addAll(Arrays.asList(outputs));
			stacks.add(machine);
			if (template != null) {
				stacks.add(template);
			}
			return getCycledIngredients(cycleticks / 20, stacks);
		}
	}

	private static int[][] getSlotPositions(int count, boolean isInput) {
		if (isInput) {
			if (count <= 1) return count == 0 ? new int[0][0] : new int[][] {{ 48, 24 }};
			if (count == 2) return new int[][] {{ 30, 24 }, { 48, 24 }};
			if (count == 3) return new int[][] {{ 12, 24 }, { 30, 24 }, { 48, 24 }};
			if (count == 4) return new int[][] {{ 30, 15 }, { 48, 15 }, { 30, 33 }, { 48, 33 }};
			int clamped = Math.min(count, 6);
			int[][] res = new int[clamped][2];
			for (int i = 0; i < clamped; i++) {
				res[i] = new int[] { 12 + (i % 3) * 18, 15 + (i / 3) * 18 };
			}
			return res;
		} else {
			if (count <= 1) return count == 0 ? new int[0][0] : new int[][] {{ 102, 24 }};
			if (count == 2) return new int[][] {{ 102, 24 }, { 120, 24 }};
			if (count == 3) return new int[][] {{ 102, 24 }, { 120, 24 }, { 138, 24 }};
			if (count == 4) return new int[][] {{ 102, 15 }, { 120, 15 }, { 102, 33 }, { 120, 33 }};
			int clamped = Math.min(count, 6);
			int[][] res = new int[clamped][2];
			for (int i = 0; i < clamped; i++) {
				res[i] = new int[] { 102 + (i % 3) * 18, 15 + (i / 3) * 18 };
			}
			return res;
		}
	}

	@Override
	public ItemStack[] getMachinesForRecipe() {
		return new ItemStack[] { new ItemStack(Wave3LftrRegistrar.salt_separator) };
	}

	@Override
	public String getRecipeID() {
		return KEY;
	}

	@Override
	public String getRecipeName() {
		return StatCollector.translateToLocal("tile.salt_separator.name");
	}

	@Override
	public String getGuiTexture() {
		return TEXTURE;
	}

	@Override
	public String getOverlayIdentifier() {
		return KEY;
	}

	@Override
	public Class<? extends GuiContainer> getGuiClass() {
		return SaltSeparatorGUI.class;
	}

	@Override
	public void loadTransferRects() {
		transferRects.add(new RecipeTransferRect(new Rectangle(62, 126, 70, 16), KEY));
	}

	@Override
	public void loadCraftingRecipes(String outputId, Object... results) {
		if (KEY.equals(outputId) && getClass() == SaltSeparatorNEIHandler.class) {
			for (SaltSeparatorRecipe rec : SaltSeparatorRecipes.INSTANCE.recipeOrderedList) {
				arecipes.add(new CachedSaltRecipe(rec));
			}
		} else {
			super.loadCraftingRecipes(outputId, results);
		}
	}

	@Override
	public void loadCraftingRecipes(ItemStack result) {
		if (result == null) {
			return;
		}
		for (SaltSeparatorRecipe rec : SaltSeparatorRecipes.INSTANCE.recipeOrderedList) {
			CachedSaltRecipe cached = new CachedSaltRecipe(rec);
			for (PositionedStack out : cached.outputs) {
				boolean match = false;
				for (ItemStack item : out.items) {
					if (NEIServerUtils.areStacksSameTypeCrafting(item, result)) {
						match = true;
						break;
					}
				}
				if (match) {
					arecipes.add(cached);
					break;
				}
			}
		}
	}

	@Override
	public void loadUsageRecipes(String inputId, Object... ingredients) {
		if (KEY.equals(inputId) && getClass() == SaltSeparatorNEIHandler.class) {
			loadCraftingRecipes(KEY);
		} else {
			super.loadUsageRecipes(inputId, ingredients);
		}
	}

	@Override
	public void loadUsageRecipes(ItemStack ingredient) {
		if (ingredient == null) {
			return;
		}
		for (SaltSeparatorRecipe rec : SaltSeparatorRecipes.INSTANCE.recipeOrderedList) {
			CachedSaltRecipe cached = new CachedSaltRecipe(rec);
			boolean matched = false;
			for (PositionedStack in : cached.inputs) {
				if (in.contains(ingredient)) {
					matched = true;
					break;
				}
			}
			if (!matched && cached.template != null && cached.template.contains(ingredient)) {
				matched = true;
			}
			if (matched) {
				arecipes.add(cached);
			}
		}
	}

	@Override
	public void drawBackground(int recipe) {
		super.drawBackground(recipe);
		CachedSaltRecipe rec = (CachedSaltRecipe) arecipes.get(recipe);
		for (PositionedStack in : rec.inputs) {
			GuiDraw.drawTexturedModalRect(in.relx - 1, in.rely - 1, 5, 87, 18, 18);
		}
		for (PositionedStack out : rec.outputs) {
			GuiDraw.drawTexturedModalRect(out.relx - 1, out.rely - 1, 5, 87, 18, 18);
		}
		if (rec.template == null) {
			GuiDraw.drawTexturedModalRect(74, 14, 59, 87, 18, 36);
		} else {
			GuiDraw.drawTexturedModalRect(74, 7, 77, 87, 18, 50);
		}
	}

	@Override
	public void drawExtras(int recipe) {
		CachedSaltRecipe rec = (CachedSaltRecipe) arecipes.get(recipe);
		rec.recipe.printNEIExtras();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		if (!rec.recipe.mixture.isEmpty()) {
			int y = 4;
			for (Entry<MSRFuel, Double> entry : rec.recipe.mixture.entrySet()) {
				String line = EnumChatFormatting.DARK_PURPLE + "" + entry.getValue() + "/B "
					+ I18nUtil.resolveKey("tile.msr.fuel." + entry.getKey().name());
				font.drawString(line, 4, y, 0x404040);
				y += 9;
			}
		}
	}

	@Override
	public List<String> handleTooltip(GuiRecipe gui, List<String> currenttip, int recipe) {
		List<String> tip = super.handleTooltip(gui, currenttip, recipe);
		CachedSaltRecipe rec = (CachedSaltRecipe) arecipes.get(recipe);
		if (rec.saltInput != null && gui.isMouseOver(rec.saltInput, recipe) && !rec.recipe.mixture.isEmpty()) {
			tip.add(EnumChatFormatting.BOLD + I18nUtil.resolveKey("gui.recipe.inputMix") + ":");
			for (Entry<MSRFuel, Double> entry : rec.recipe.mixture.entrySet()) {
				tip.add("  " + EnumChatFormatting.LIGHT_PURPLE + entry.getValue() + "/B "
					+ I18nUtil.resolveKey("tile.msr.fuel." + entry.getKey().name()));
			}
		}
		return tip;
	}
}
