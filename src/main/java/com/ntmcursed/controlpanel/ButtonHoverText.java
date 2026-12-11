package com.ntmcursed.controlpanel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

@SideOnly(Side.CLIENT)
public class ButtonHoverText extends GuiButton {

	public String hoverText;

	public ButtonHoverText(int buttonId, int x, int y, int widthIn, int heightIn, String buttonText, String hoverText) {
		super(buttonId, x, y, widthIn, heightIn, buttonText);
		this.hoverText = hoverText;
	}

	@Override
	public void drawButton(Minecraft mc, int mouseX, int mouseY) {
		String prev = this.displayString;
		boolean hovered = this.visible && mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
		if (hovered) {
			this.displayString = this.hoverText;
		}
		super.drawButton(mc, mouseX, mouseY);
		this.displayString = prev;
	}
}
