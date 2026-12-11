package com.ntmcursed.controlpanel.controls.configs;

import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.types.DataValue;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;

import java.util.Map;

@SideOnly(Side.CLIENT)
public class SubElementDialSquare extends SubElementBaseConfig {

	private String text;
	GuiTextField textField;
	private static final int[] TRANSFORM = { 18, 69, 88, 88 };

	public SubElementDialSquare(GuiControlEdit gui, Map<String, DataValue> map) {
		super(gui, map);
		this.text = map.get("label").toString();
	}

	@Override
	public void fillConfigs(Map<String, DataValue> configs) {
		putStringConfig(configs, "label", text);
	}

	@Override
	public void initGui() {
		int cX = gui.width / 2;

		textField = new GuiTextField(Minecraft.getMinecraft().fontRenderer, cX - 10, gui.getGuiTop() + 70, 120, 20);
		textField.setText(text);

		super.initGui();
	}

	@Override
	protected void update() {
		super.update();
		textField.updateCursorCounter();
		text = textField.getText();
	}

	@Override
	protected void drawScreen() {
		textField.drawTextBox();
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		this.textField.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		super.keyTyped(typedChar, keyCode);
		this.textField.textboxKeyTyped(typedChar, keyCode);
	}

	@Override
	public void enableButtons(boolean enable) {
		textField.setEnabled(enable);
		textField.setVisible(enable);
	}

	@Override
	public int[] getPreviewTransform() {
		return TRANSFORM;
	}
}
