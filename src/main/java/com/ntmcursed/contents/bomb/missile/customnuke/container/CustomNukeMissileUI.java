package com.ntmcursed.contents.bomb.missile.customnuke.container;

import com.hbm.blocks.bomb.NukeCustom;
import com.hbm.inventory.gui.GuiInfoContainer;
import com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItem.CustomNukeMissileInventory;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Client GUI for configuring a Custom Nuke Missile payload.
 */
@SideOnly(Side.CLIENT)
public class CustomNukeMissileUI extends GuiInfoContainer {
	private static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/gunBombSchematic.png");
	private final CustomNukeMissileInventory inventory;

	public CustomNukeMissileUI(InventoryPlayer invPlayer, CustomNukeMissileInventory inventory) {
		super(new CustomNukeMissileContainer(invPlayer, inventory));
		this.inventory = inventory;
		this.xSize = 176;
		this.ySize = 222;
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = (inventory.box != null && inventory.box.hasDisplayName())
				? inventory.box.getDisplayName()
				: I18n.format("item.missile_customnuke.name");

		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		String[] text;

		text = new String[] {
				EnumChatFormatting.YELLOW + "Conventional Explosives (Level " + inventory.tnt + "/" + Math.min(inventory.tnt, NukeCustom.maxTnt) + ")",
				"Caps at " + NukeCustom.maxTnt,
				"N\u00B2-like above level 75",
				EnumChatFormatting.ITALIC + "\"Goes boom\""
		};
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 16, guiTop + 89, 18, 18, mouseX, mouseY, text);

		text = new String[] {
				EnumChatFormatting.YELLOW + "Nuclear (Level " + inventory.nuke + "/" + inventory.getNukeAdj() + ")",
				"Requires TNT level 16",
				"Caps at " + NukeCustom.maxNuke,
				"Has fallout",
				EnumChatFormatting.ITALIC + "\"Now I am become death, destroyer of worlds.\""
		};
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 34, guiTop + 89, 18, 18, mouseX, mouseY, text);

		text = new String[] {
				EnumChatFormatting.YELLOW + "Thermonuclear (Level " + inventory.hydro + "/" + inventory.getHydroAdj() + ")",
				"Requires nuclear level 100",
				"Caps at " + NukeCustom.maxHydro,
				"Reduces added fallout by salted stage by 75%",
				EnumChatFormatting.ITALIC + "\"And for my next trick, I'll make",
				EnumChatFormatting.ITALIC + "the island of Elugelab disappear!\""
		};
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 52, guiTop + 89, 18, 18, mouseX, mouseY, text);

		text = new String[] {
				EnumChatFormatting.YELLOW + "Antimatter (Level " + inventory.amat + "/" + inventory.getAmatAdj() + ")",
				"Requires nuclear level 50",
				"Caps at " + NukeCustom.maxAmat,
				EnumChatFormatting.ITALIC + "\"Antimatter, Balefire, whatever.\""
		};
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 70, guiTop + 89, 18, 18, mouseX, mouseY, text);

		text = new String[] {
				EnumChatFormatting.YELLOW + "Salted (Level " + inventory.dirty + "/" + Math.min(inventory.dirty, 100.0F) + ")",
				"Extends fallout of nuclear and",
				"thermonuclear stages",
				"Caps at 100",
				EnumChatFormatting.ITALIC + "\"Not to be confused with tablesalt.\""
		};
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 88, guiTop + 89, 18, 18, mouseX, mouseY, text);

		text = new String[] {
				EnumChatFormatting.YELLOW + "Schrabidium (Level " + inventory.schrab + "/" + inventory.getSchrabAdj() + ")",
				"Requires nuclear level 50",
				"Caps at " + NukeCustom.maxSchrab,
				EnumChatFormatting.ITALIC + "\"For the hundredth time,",
				EnumChatFormatting.ITALIC + "you can't bypass these caps!\""
		};
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 106, guiTop + 89, 18, 18, mouseX, mouseY, text);

		text = new String[] {
				EnumChatFormatting.YELLOW + "Ice cream (Level unknown)",
				EnumChatFormatting.ITALIC + "\"Probably not ice cream but the label came off.\""
		};
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 142, guiTop + 89, 18, 18, mouseX, mouseY, text);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (this.inventory.euph > 0.0F) {
			drawTexturedModalRect(guiLeft + 142, guiTop + 89, 176, 108, 18, 18);
		} else if (this.inventory.schrab > 0.0F) {
			drawTexturedModalRect(guiLeft + 106, guiTop + 89, 176, 90, 18, 18);
		} else if (this.inventory.amat > 0.0F) {
			drawTexturedModalRect(guiLeft + 70, guiTop + 89, 176, 54, 18, 18);
		} else if (this.inventory.hydro > 0.0F) {
			drawTexturedModalRect(guiLeft + 52, guiTop + 89, 176, 36, 18, 18);
		} else if (this.inventory.nuke > 0.0F) {
			drawTexturedModalRect(guiLeft + 34, guiTop + 89, 176, 18, 18, 18);
		} else if (this.inventory.tnt > 0.0F) {
			drawTexturedModalRect(guiLeft + 16, guiTop + 89, 176, 0, 18, 18);
		}

		if (this.inventory.dirty > 0.0F
				&& this.inventory.nuke > 0.0F
				&& this.inventory.amat == 0.0F
				&& this.inventory.schrab == 0.0F
				&& this.inventory.euph == 0.0F) {
			drawTexturedModalRect(guiLeft + 88, guiTop + 89, 176, 72, 18, 18);
		}
	}
}
