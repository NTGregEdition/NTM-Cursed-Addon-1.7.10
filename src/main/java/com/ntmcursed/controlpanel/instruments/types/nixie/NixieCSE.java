package com.ntmcursed.controlpanel.instruments.types.nixie;

import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.types.DataValue;
import cpw.mods.fml.client.config.GuiSlider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.Map;

@SideOnly(Side.CLIENT)
public class NixieCSE extends SubElementBaseConfig {

	private static final int[] TRANSFORM = { 132, 112, 88, 88 };
	private int length;

	GuiSlider slide_length;

	public NixieCSE(GuiControlEdit gui, Map<String, DataValue> map) {
		super(gui, map);
		this.length = Math.max(1, (int) map.get("length").getNumber());
	}

	@Override
	public void fillConfigs(Map<String, DataValue> configs) {
		putFloatConfig(configs, "length", length);
	}

	@Override
	public void initGui() {
		int cX = gui.width / 2;
		slide_length = gui.addButton(new GuiSlider(gui.currentButtonId(), cX + 10, gui.getGuiTop() + 70, 75, 15, "Digits ", "", 1, 8, length, false, true));
		super.initGui();
	}

	@Override
	protected void drawScreen() {
		GL11.glDisable(GL11.GL_LIGHTING);
		gui.mc.getTextureManager().bindTexture(ControlPanelModels.white);
		GL11.glEnable(GL11.GL_LIGHTING);
	}

	@Override
	protected void mouseReleased(int mouseX, int mouseY, int state) {
		length = Math.max(1, slide_length.getValueInt());
	}

	@Override
	protected void enableButtons(boolean enable) {
		slide_length.visible = enable;
		slide_length.enabled = enable;
	}

	@Override
	public int[] getPreviewTransform() {
		return TRANSFORM;
	}
}
