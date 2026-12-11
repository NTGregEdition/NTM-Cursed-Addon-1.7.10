package com.ntmcursed.contents.machines.reactors.lftr.processing.separator.container;

import com.hbm.inventory.gui.GUIScreenRecipeSelector;
import com.hbm.inventory.gui.GuiInfoContainer;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.SaltSeparatorTE;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.recipes.SaltSeparatorRecipes;
import com.ntmcursed.dev.LeafiaClientUtil;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.transformer.LeafiaGls;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.Collections;

/** Client GUI for the Salt Fuel Separation Plant. */
@SideOnly(Side.CLIENT)
public class SaltSeparatorGUI extends LCEGuiInfoContainer {
	private final SaltSeparatorTE separator;
	static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/gui/lftr/gui_separator.png");

	public SaltSeparatorGUI(InventoryPlayer invPlayer, SaltSeparatorTE separator) {
		super(new SaltSeparatorContainer(invPlayer, separator));
		this.separator = separator;
		this.xSize = 176;
		this.ySize = 256;
	}

	@Override
	protected boolean checkClick(int x, int y, int left, int top, int sizeX, int sizeY) {
		return guiLeft + left <= x
			&& guiLeft + left + sizeX > x
			&& guiTop + top < y
			&& guiTop + top + sizeY >= y;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		for (int i = 0; i < 2; i++) {
			LeafiaClientUtil.renderTankInfo(separator.inputTanks[i], this, mouseX, mouseY, guiLeft + 26 + i * 18, guiTop + 18, 16, 34);
		}
		for (int i = 0; i < 3; i++) {
			LeafiaClientUtil.renderTankInfo(separator.outputTanks[i], this, mouseX, mouseY, guiLeft + 80 + i * 18, guiTop + 18, 16, 34);
		}

		Fluid ffSalt = CursedFluidCompat.toFF(separator.saltType);
		LeafiaClientUtil.renderTankInfo(this, mouseX, mouseY, guiLeft + 8, guiTop + 18, 16, 70, separator.saltTank, ffSalt);
		LeafiaClientUtil.renderTankInfo(this, mouseX, mouseY, guiLeft + 8, guiTop + 99, 52, 7, separator.bufferIn, ffSalt);
		LeafiaClientUtil.renderTankInfo(this, mouseX, mouseY, guiLeft + 80, guiTop + 99, 52, 7, separator.bufferOut, ffSalt);

		LeafiaClientUtil.renderTankInfo(separator.concIn, this, mouseX, mouseY, guiLeft + 8, guiTop + 108, 52, 7);
		LeafiaClientUtil.renderTankInfo(separator.concOut, this, mouseX, mouseY, guiLeft + 80, guiTop + 108, 52, 7);

		this.drawElectricityInfo(this, mouseX, mouseY, guiLeft + 152, guiTop + 18, 16, 61, separator.power, separator.maxPower);

		String curRecipeKey = this.separator.module.getRecipeName();
		if (guiLeft + 7 <= mouseX && guiLeft + 7 + 18 > mouseX && guiTop + 125 < mouseY && guiTop + 125 + 18 >= mouseY) {
			if (curRecipeKey != null && SaltSeparatorRecipes.INSTANCE.recipeNameMap.containsKey(curRecipeKey)) {
				GenericRecipe recipe = SaltSeparatorRecipes.INSTANCE.recipeNameMap.get(curRecipeKey);
				this.func_146283_a(recipe.print(), mouseX, mouseY);
			} else {
				this.func_146283_a(Collections.singletonList(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("gui.recipe.setRecipe")), mouseX, mouseY);
			}
		}
	}

	@Override
	protected void mouseClicked(int x, int y, int button) {
		super.mouseClicked(x, y, button);
		if (this.checkClick(x, y, 7, 125, 18, 18)) {
			GUIScreenRecipeSelector.openSelector(
				SaltSeparatorRecipes.INSTANCE,
				separator,
				separator.module.getRecipeName(),
				0,
				ItemBlueprints.grabPool(separator.slots[1]),
				this
			);
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = this.separator.hasCustomInventoryName()
			? this.separator.getInventoryName()
			: I18n.format(this.separator.getInventoryName());

		this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	public void renderItem(ItemStack stack, int x, int y) {
		renderItem(stack, x, y, 100.0F);
	}

	@Override
	public void renderItem(ItemStack stack, int x, int y, float layer) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		RenderHelper.enableGUIStandardItemLighting();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		itemRender.zLevel = layer;
		itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, guiLeft + x, guiTop + y);
		itemRender.zLevel = 0.0F;
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_LIGHTING);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		this.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		int p = separator.maxPower > 0 ? (int) (separator.power * 61L / separator.maxPower) : 0;
		drawTexturedModalRect(guiLeft + 152, guiTop + 79 - p, 176, 61 - p, 16, p);

		if (separator.module.progress > 0.0D) {
			int j = (int) Math.ceil(70.0D * separator.module.progress);
			drawTexturedModalRect(guiLeft + 62, guiTop + 126, 176, 61, j, 16);
		}

		GenericRecipe recipe = SaltSeparatorRecipes.INSTANCE.recipeNameMap.get(separator.module.getRecipeName());

		// LEFT LED
		if (separator.didProcess) {
			drawTexturedModalRect(guiLeft + 51, guiTop + 121, 195, 0, 3, 6);
		} else if (recipe != null) {
			drawTexturedModalRect(guiLeft + 51, guiTop + 121, 192, 0, 3, 6);
		}

		// RIGHT LED
		if (separator.didProcess) {
			drawTexturedModalRect(guiLeft + 56, guiTop + 121, 195, 0, 3, 6);
		} else if (recipe != null && separator.power >= recipe.power) {
			drawTexturedModalRect(guiLeft + 56, guiTop + 121, 192, 0, 3, 6);
		}

		this.renderItem(recipe != null ? recipe.getIcon() : GuiInfoContainer.TEMPLATE_FOLDER, 8, 126);

		for (int i = 0; i < 2; i++) {
			separator.inputTanks[i].renderTank(guiLeft + 26 + i * 18, guiTop + 52, this.zLevel, 16, 34);
		}
		for (int i = 0; i < 3; i++) {
			separator.outputTanks[i].renderTank(guiLeft + 80 + i * 18, guiTop + 52, this.zLevel, 16, 34);
		}

		LeafiaClientUtil.drawLiquid(separator.saltTank, guiLeft + 8, guiTop + 88, zLevel, 16, 70, 0, 28);
		LeafiaGls.pushMatrix();
		{
			LeafiaGls.translate(guiLeft + 8, guiTop + 99, 0);
			LeafiaGls.rotate(90, 0, 0, 1);
			LeafiaClientUtil.drawLiquid(separator.bufferIn, 0, 0, zLevel, 7, 52, 0, 28);
		}
		LeafiaGls.popMatrix();
		LeafiaGls.pushMatrix();
		{
			LeafiaGls.translate(guiLeft + 80, guiTop + 99, 0);
			LeafiaGls.rotate(90, 0, 0, 1);
			LeafiaClientUtil.drawLiquid(separator.bufferOut, 0, 0, zLevel, 7, 52, 0, 28);
		}
		LeafiaGls.popMatrix();
		separator.concIn.renderTank(guiLeft + 8, guiTop + 108 + 7, zLevel, 52, 7, 1);
		separator.concOut.renderTank(guiLeft + 80, guiTop + 108 + 7, zLevel, 52, 7, 1);
	}
}
