package com.ntmcursed.controlpanel.ic10;

import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.SubElement;
import com.ntmcursed.controlpanel.ic10.IC10GuiHook.IC10Screens;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;

import java.util.ArrayList;

@SideOnly(Side.CLIENT)
public class SubElementIC10Warning extends SubElement {

	public ArrayList<ArrayList<Object>> instruction;
	public GuiButton back;
	public GuiButton proceed;

	public SubElementIC10Warning(GuiControlEdit gui) {
		super(gui);
	}

	@Override
	public void initGui() {
		int cX = gui.width / 2;
		int cY = gui.height / 2;
		proceed = gui.addButton(new GuiButton(gui.currentButtonId(), cX - 62, cY - 15, 170, 20, "Proceed"));
		back = gui.addButton(new GuiButton(gui.currentButtonId(), cX - 62, cY + 15, 170, 20, "Wait no"));
		super.initGui();
	}

	@Override
	protected void enableButtons(boolean enable) {
		proceed.enabled = enable;
		proceed.visible = enable;
		back.enabled = enable;
		back.visible = enable;
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		IC10Screens screens = IC10GuiHook.get(gui);
		gui.popElement();
		gui.popElement();
		if (button == proceed && screens != null && screens.editor != null && instruction != null) {
			screens.editor.instructions.clear();
			screens.editor.instructions.addAll(instruction);
			instruction = null;
			screens.editor.resetHistoryAfterReplace();
		}
	}

	@Override
	protected void drawScreen() {
		int cX = gui.width / 2;
		int cY = gui.height / 2;
		String text = "The current code will be lost!";
		gui.getFontRenderer().drawString(text, (int) (cX - gui.getFontRenderer().getStringWidth(text) / 2F + 22), cY - 40, 0xFF777777, false);
		text = "Are you sure want to continue?";
		gui.getFontRenderer().drawString(text, (int) (cX - gui.getFontRenderer().getStringWidth(text) / 2F + 22), cY - 50, 0xFF777777, false);
	}
}
