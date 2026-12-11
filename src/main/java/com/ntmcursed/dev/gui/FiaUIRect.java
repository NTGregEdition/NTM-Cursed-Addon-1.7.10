package com.ntmcursed.dev.gui;

import com.hbm.inventory.gui.GuiInfoContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class FiaUIRect {
	public int guiLeft;
	public int guiTop;
	public int x;
	public int y;
	public int w;
	public int h;

	public FiaUIRect(int x, int y, int w, int h) {
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
	}

	public FiaUIRect(GuiInfoContainer gui, int x, int y, int w, int h) {
		this(x, y, w, h);
		updateGuiPosition(gui);
	}

	public FiaUIRect updateGuiPosition(GuiInfoContainer gui) {
		guiLeft = gui.getGuiLeft();
		guiTop = gui.getGuiTop();
		return this;
	}

	public FiaUIRect(GuiScreenLeafia gui, int x, int y, int w, int h) {
		this(x, y, w, h);
		updateGuiPosition(gui);
	}

	public FiaUIRect updateGuiPosition(GuiScreenLeafia gui) {
		guiLeft = gui.guiLeft;
		guiTop = gui.guiTop;
		return this;
	}

	public FiaUIRect updateGuiPosition(int guiLeft, int guiTop) {
		this.guiLeft = guiLeft;
		this.guiTop = guiTop;
		return this;
	}

	public boolean isMouseIn(int mouseX, int mouseY) {
		return guiLeft + x <= mouseX && mouseX < guiLeft + x + w && guiTop + y <= mouseY && mouseY < guiTop + y + h;
	}

	public int absX() {
		return guiLeft + x;
	}

	public int absY() {
		return guiTop + y;
	}
}
