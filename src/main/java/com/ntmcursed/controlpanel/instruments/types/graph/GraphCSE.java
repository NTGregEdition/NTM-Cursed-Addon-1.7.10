package com.ntmcursed.controlpanel.instruments.types.graph;

import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.instruments.types.graph.Graph.GraphSkin;
import com.ntmcursed.controlpanel.types.DataValue;
import cpw.mods.fml.client.config.GuiSlider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class GraphCSE extends SubElementBaseConfig {

	private static final int[] TRANSFORM = { 60, 172 - 5, 44, 44 };
	static final int spacing = 95;
	static final int startXOffset = 85;

	double width = 6;
	double height = 4;
	int verticalLineSpan = 1;
	int horizontalLineDivision = 10;
	int segments = 40;
	int decimalLength = 2;
	double textOffset = 0.5F;
	float red = 0;
	float green = 255;
	float blue = 0;
	String skin = "Console";

	GuiSlider slider_red;
	GuiSlider slider_green;
	GuiSlider slider_blue;
	GuiSlider slider_width;
	GuiSlider slider_height;
	GuiSlider slider_segments;
	GuiSlider slider_vspan;
	GuiSlider slider_hdiv;
	GuiSlider slider_decimals;
	GuiSlider slider_textOffset;
	GuiButton button_skin;

	List<GuiButton> buttons = new ArrayList<GuiButton>();

	public GraphCSE(GuiControlEdit gui, Map<String, DataValue> map) {
		super(gui, map);
		red = map.get("red").getNumber();
		green = map.get("green").getNumber();
		blue = map.get("blue").getNumber();
		skin = map.get("skin").toString();
		segments = (int) map.get("segments").getNumber();
		verticalLineSpan = (int) map.get("verticalLineSpan").getNumber();
		horizontalLineDivision = (int) map.get("horizontalLineDivision").getNumber();
		decimalLength = (int) map.get("decimalLength").getNumber();
		textOffset = Math.round(map.get("textOffset").getNumber() * 10) / 10d;
		width = Math.round(map.get("width").getNumber() * 10) / 10d;
		height = Math.round(map.get("height").getNumber() * 10) / 10d;
	}

	<T extends GuiButton> T addButton(T buttonIn) {
		gui.addButton(buttonIn);
		buttons.add(buttonIn);
		return buttonIn;
	}

	@Override
	protected void drawScreen() {
		GL11.glDisable(GL11.GL_LIGHTING);
		gui.mc.getTextureManager().bindTexture(ControlPanelModels.white);
		ControlRenderHelper.drawGuiRectColor(gui.getGuiLeft() + 20, gui.getGuiTop() + 70, 0, 0, 15, 15, 1, 1, red / 255F, green / 255F, blue / 255F, 1F);
		GL11.glEnable(GL11.GL_LIGHTING);
	}

	@Override
	protected void mouseReleased(int mouseX, int mouseY, int state) {
		red = slider_red.getValueInt();
		green = slider_green.getValueInt();
		blue = slider_blue.getValueInt();
		width = Math.round((float) slider_width.getValue() * 10) / 10f;
		height = Math.round((float) slider_height.getValue() * 10) / 10f;
		segments = slider_segments.getValueInt();
		verticalLineSpan = slider_vspan.getValueInt();
		horizontalLineDivision = slider_hdiv.getValueInt();
		decimalLength = slider_decimals.getValueInt();
		textOffset = Math.round((float) slider_textOffset.getValue() * 10) / 10f;
	}

	@Override
	public void fillConfigs(Map<String, DataValue> configs) {
		putFloatConfig(configs, "red", red);
		putFloatConfig(configs, "green", green);
		putFloatConfig(configs, "blue", blue);
		putStringConfig(configs, "skin", skin);
		putFloatConfig(configs, "segments", segments);
		putFloatConfig(configs, "verticalLineSpan", verticalLineSpan);
		putFloatConfig(configs, "horizontalLineDivision", horizontalLineDivision);
		putFloatConfig(configs, "decimalLength", decimalLength);
		putFloatConfig(configs, "textOffset", (float) textOffset);
		putFloatConfig(configs, "width", (float) width);
		putFloatConfig(configs, "height", (float) height);
	}

	@Override
	public void initGui() {
		int cx = gui.width / 2;
		buttons.clear();
		slider_red = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset, gui.getGuiTop() + 70,
				80, 15, EnumChatFormatting.RED + "R ", "",
				0, 255, red, false, true
		));
		slider_green = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset, gui.getGuiTop() + 70 + 20,
				80, 15, EnumChatFormatting.GREEN + "G ", "",
				0, 255, green, false, true
		));
		slider_blue = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset, gui.getGuiTop() + 70 + 40,
				80, 15, EnumChatFormatting.BLUE + "B ", "",
				0, 255, blue, false, true
		));
		slider_width = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset, gui.getGuiTop() + 70 + 60,
				80, 15, "Width ", "",
				1, 10, width, true, true
		));
		slider_height = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset, gui.getGuiTop() + 70 + 80,
				80, 15, "Height ", "",
				1, 10, height, true, true
		));
		slider_segments = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset + spacing, gui.getGuiTop() + 70,
				80, 15, "Segments ", "",
				1, 200, segments, false, true
		));
		slider_vspan = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset + spacing, gui.getGuiTop() + 70 + 20,
				80, 15, "X Line Span ", "",
				1, 20, verticalLineSpan, false, true
		));
		slider_hdiv = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset + spacing, gui.getGuiTop() + 70 + 40,
				80, 15, "Y Line Div ", "",
				0, 20, horizontalLineDivision, false, true
		));
		slider_decimals = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset + spacing, gui.getGuiTop() + 70 + 60,
				80, 15, "Decimals ", "",
				0, 5, decimalLength, false, true
		));
		slider_textOffset = addButton(new GuiSlider(
				gui.currentButtonId(),
				cx - startXOffset + spacing, gui.getGuiTop() + 70 + 80,
				80, 15, "Txt Offs. ", "",
				0, 1, textOffset, true, true
		));
		button_skin = addButton(new GuiButton(
				gui.currentButtonId(),
				cx - startXOffset + spacing, gui.getGuiTop() + 70 + 100,
				80, 20,
				"Theme: " + skin
		));
		super.initGui();
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button == button_skin && !GraphSkin.skins.isEmpty()) {
			int index = -1;
			for (int i = 0; i < GraphSkin.skins.size(); i++) {
				if (GraphSkin.skins.get(i).name.equals(skin)) {
					index = i;
					break;
				}
			}
			index = (index + 1) % GraphSkin.skins.size();
			skin = GraphSkin.skins.get(index).name;
			button_skin.displayString = "Theme: " + skin;
		}
	}

	@Override
	protected void enableButtons(boolean enable) {
		for (GuiButton button : buttons) {
			button.visible = enable;
			button.enabled = enable;
		}
	}

	@Override
	public int[] getPreviewTransform() {
		return TRANSFORM;
	}
}
