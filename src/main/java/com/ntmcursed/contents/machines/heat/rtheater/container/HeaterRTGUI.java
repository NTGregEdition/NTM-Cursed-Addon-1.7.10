package com.ntmcursed.contents.machines.heat.rtheater.container;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.heat.rtheater.HeaterRTGTE;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class HeaterRTGUI extends LCEGuiInfoContainer {

	private static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/heat/gui_heater_rtg.png");
	private final HeaterRTGTE heater;

	public HeaterRTGUI(InventoryPlayer invPlayer, HeaterRTGTE tedf) {
		super(new HeaterRTGContainer(invPlayer, tedf));
		this.heater = tedf;
		this.xSize = 176;
		this.ySize = 176;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float f) {
		super.drawScreen(mouseX, mouseY, f);

		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 152, guiTop + 69 + 4 - 52, 16, 52, mouseX, mouseY,
				new String[]{String.format("%,d", Math.min(heater.heatEnergy, HeaterRTGTE.maxHeatEnergy)) + " / " + String.format("%,d", HeaterRTGTE.maxHeatEnergy) + " TU"});
		this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 134, guiTop + 69 + 4 - 52, 16, 52, mouseX, mouseY,
				new String[]{String.format("%,d", heater.heatGen) + " TU/t"});

		super.renderHoveredToolTip(mouseX, mouseY);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int i, int j) {
		String name = this.heater.hasCustomInventoryName() ? this.heater.getInventoryName() : I18n.format(this.heater.getName());
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (heater.hasHeatGen()) {
			int scaled = heater.getHeatGenScaled(52);
			if (scaled > 0) {
				drawTexturedModalRect(guiLeft + 134, guiTop + 74 - scaled, 176, 52 - scaled, 16, scaled);
			}
		}
		if (heater.hasHeat()) {
			int scaled = heater.getHeatScaled(52);
			if (scaled > 0) {
				drawTexturedModalRect(guiLeft + 152, guiTop + 74 - scaled, 192, 52 - scaled, 16, scaled);
			}
		}
	}
}
