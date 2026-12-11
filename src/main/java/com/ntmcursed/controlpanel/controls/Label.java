package com.ntmcursed.controlpanel.controls;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.controls.configs.SubElementLabel;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Map;

public class Label extends Control {

	private final float[] color = new float[] { 1, 1, 1 };
	private String text = "label";
	private int scale = 25;

	float width = 30;
	float height = 9;

	public Label(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("isLit", new DataValueFloat(0));
		configMap.put("colorR", new DataValueFloat(color[0]));
		configMap.put("colorG", new DataValueFloat(color[1]));
		configMap.put("colorB", new DataValueFloat(color[2]));
		configMap.put("text", new DataValueString(text));
		configMap.put("scale", new DataValueFloat(scale));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new SubElementLabel(gui, configs);
	}

	@Override
	public ControlType getControlType() {
		return ControlType.LABEL;
	}

	@Override
	public float[] getSize() {
		return new float[] { 0, 0, 0 };
	}

	@Override
	public void fillBox(float[] box) {
		box[0] = posX;
		box[1] = posY;
		box[2] = posX + (width * scale / 500F);
		box[3] = posY + (height * scale / 500F);
	}

	@Override
	protected void onConfigMapChanged() {
		for (Map.Entry<String, DataValue> e : configMap.entrySet()) {
			String key = e.getKey();
			if ("colorR".equals(key)) {
				color[0] = e.getValue().getNumber();
			} else if ("colorG".equals(key)) {
				color[1] = e.getValue().getNumber();
			} else if ("colorB".equals(key)) {
				color[2] = e.getValue().getNumber();
			} else if ("text".equals(key)) {
				text = e.getValue().toString();
				width = Math.max(6, text.length() * 6);
			} else if ("scale".equals(key)) {
				scale = (int) e.getValue().getNumber();
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;

		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0, posY);
		GL11.glDepthMask(false);

		boolean isLit = getVar("isLit").getBoolean();
		width = font.getStringWidth(text);
		height = font.FONT_HEIGHT;

		float s = scale / 500F;
		GL11.glTranslatef(0, .03F, 0);
		GL11.glScalef(s, -s, s);
		GL11.glColor3f(0.0F, 0.0F, -1.0F);
		GL11.glRotatef(90, 1, 0, 0);

		int r = (int) (color[0] * 255);
		int g = (int) (color[1] * 255);
		int b = (int) (color[2] * 255);
		int rgb = (r << 16) | (g << 8) | b;

		if (isLit) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		}

		GL11.glDisable(GL11.GL_LIGHTING);
		font.drawString(text, 0, 0, rgb, false);
		GL11.glEnable(GL11.GL_LIGHTING);

		if (isLit) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		}

		GL11.glDepthMask(true);
		GL11.glPopMatrix();
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return ControlPanelModels.ctrl_display_seven_seg;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return ControlPanelModels.ctrl_display_seven_seg_gui_tex;
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void renderControl(float[] renderBox, Control selectedControl, GuiControlEdit gui) {
		String lblText = getConfigs().get("text").toString();
		float sc = getConfigs().get("scale").getNumber() / 500F;
		width = gui.getFontRenderer().getStringWidth(lblText);
		height = gui.getFontRenderer().FONT_HEIGHT;

		int r = (int) (getConfigs().get("colorR").getNumber() * 255);
		int g = (int) (getConfigs().get("colorG").getNumber() * 255 * ((this == selectedControl) ? .5F : 1F));
		int b = (int) (getConfigs().get("colorB").getNumber() * 255);
		int rgb2 = (r << 16) | (g << 8) | b;

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, posY, 0);
		GL11.glScalef(sc, sc, sc);
		gui.getFontRenderer().drawString(lblText, 0, 0, rgb2, false);
		GL11.glPopMatrix();
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	public Control newControl(ControlPanel panel) {
		return new Label(name, registryName, panel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
	}
}
