package com.ntmcursed.controlpanel.controls.configs;

import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.types.DataValue;
import cpw.mods.fml.client.config.GuiSlider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

import java.util.Map;

@SideOnly(Side.CLIENT)
public class SubElementLabel extends SubElementBaseConfig {

	private static final int[] TRANSFORM = { 137, 116, 8, 88 };
	private float colorR;
	private float colorG;
	private float colorB;
	private String text;
	private int scale;

	GuiSlider slideColorR;
	GuiSlider slideColorG;
	GuiSlider slideColorB;
	GuiTextField textField;
	GuiSlider slideScale;

	public SubElementLabel(GuiControlEdit gui, Map<String, DataValue> map) {
		super(gui, map);
		this.colorR = map.get("colorR").getNumber();
		this.colorG = map.get("colorG").getNumber();
		this.colorB = map.get("colorB").getNumber();
		this.text = map.get("text").toString();
		this.scale = (int) map.get("scale").getNumber();
	}

	@Override
	public void fillConfigs(Map<String, DataValue> configs) {
		putFloatConfig(configs, "colorR", colorR);
		putFloatConfig(configs, "colorG", colorG);
		putFloatConfig(configs, "colorB", colorB);
		putStringConfig(configs, "text", text);
		putFloatConfig(configs, "scale", scale);
	}

	@Override
	public void initGui() {
		int cX = gui.width / 2;

		slideColorR = gui.addButton(new GuiSlider(gui.currentButtonId(), cX - 85, gui.getGuiTop() + 70, 80, 15, EnumChatFormatting.RED + "R ", "", 0, 100, colorR * 100, false, true));
		slideColorG = gui.addButton(new GuiSlider(gui.currentButtonId(), cX - 85, gui.getGuiTop() + 90, 80, 15, EnumChatFormatting.GREEN + "G ", "", 0, 100, colorG * 100, false, true));
		slideColorB = gui.addButton(new GuiSlider(gui.currentButtonId(), cX - 85, gui.getGuiTop() + 110, 80, 15, EnumChatFormatting.BLUE + "B ", "", 0, 100, colorB * 100, false, true));
		slideScale = gui.addButton(new GuiSlider(gui.currentButtonId(), cX - 85, gui.getGuiTop() + 140, 80, 15, "Scale ", "", 10, 100, scale, false, true));
		textField = new GuiTextField(Minecraft.getMinecraft().fontRenderer, cX + 10, gui.getGuiTop() + 70, 100, 30);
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
		GL11.glDisable(GL11.GL_LIGHTING);
		gui.mc.getTextureManager().bindTexture(ControlPanelModels.white);
		ControlRenderHelper.drawGuiRectColor(gui.getGuiLeft() + 20, gui.getGuiTop() + 70, 0, 0, 15, 15, 1, 1, colorR, colorG, colorB, 1F);
		GL11.glEnable(GL11.GL_LIGHTING);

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
	public void mouseReleased(int mouseX, int mouseY, int state) {
		colorR = (float) slideColorR.sliderValue;
		colorG = (float) slideColorG.sliderValue;
		colorB = (float) slideColorB.sliderValue;
		scale = slideScale.getValueInt();
	}

	@Override
	public void enableButtons(boolean enable) {
		slideColorR.visible = enable;
		slideColorR.enabled = enable;
		slideColorG.visible = enable;
		slideColorG.enabled = enable;
		slideColorB.visible = enable;
		slideColorB.enabled = enable;
		textField.setEnabled(enable);
		textField.setVisible(enable);
		slideScale.visible = enable;
		slideScale.enabled = enable;
	}

	@Override
	public int[] getPreviewTransform() {
		return TRANSFORM;
	}
}
