package com.ntmcursed.controlpanel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;

@SideOnly(Side.CLIENT)
public class GuiLinkerButton extends GuiButton {

	public int actualX;
	public int actualWidth;
	public GuiTextField field;
	FontRenderer font;

	public GuiLinkerButton(FontRenderer font, int buttonId, int x, int y, int widthIn, int heightIn, String buttonText) {
		super(buttonId, x + widthIn - 20, y, 20, heightIn, "X");
		this.actualX = x;
		this.actualWidth = widthIn;
		this.font = font;
		this.field = new GuiTextField(font, x + 1, y + 1, widthIn - 20 - 2, heightIn - 2);
		this.field.setText(buttonText);
	}

	public void update() {
		field.updateCursorCounter();
	}

	@Override
	public void drawButton(Minecraft mc, int mouseX, int mouseY) {
		super.drawButton(mc, mouseX, mouseY);
		field.drawTextBox();
	}

	public void keyTyped(char key, int code) {
		if (enabled) {
			field.textboxKeyTyped(key, code);
		}
	}

	public void mouseClicked(int x, int y, int button) {
		if (enabled) {
			field.mouseClicked(x, y, button);
		}
	}

	public void setVisible(boolean visible) {
		this.visible = visible;
		field.setVisible(visible);
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
		field.setVisible(enabled);
		if (!enabled) {
			field.setFocused(false);
		}
	}
}
