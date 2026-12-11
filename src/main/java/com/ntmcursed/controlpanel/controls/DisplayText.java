package com.ntmcursed.controlpanel.controls;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.controls.configs.SubElementDisplayText;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueEnum;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import com.ntmcursed.controlpanel.types.EnumDyeColor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Map;

public class DisplayText extends Control {

	private int scale = 25;
	private float width = 20;
	private float textWidth = 0;
	private float height = 0;

	public DisplayText(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("isLit", new DataValueFloat(0));
		vars.put("text", new DataValueString("text"));
		vars.put("color", new DataValueEnum<EnumDyeColor>(EnumDyeColor.WHITE));
		configMap.put("scale", new DataValueFloat(scale));
		configMap.put("width", new DataValueFloat(width));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new SubElementDisplayText(gui, configs);
	}

	@Override
	public ControlType getControlType() {
		return ControlType.DISPLAY;
	}

	@Override
	public float[] getSize() {
		return new float[] { 0, 0, 0 };
	}

	@Override
	public void fillBox(float[] box) {
		float d = .1F;
		box[0] = posX - d;
		box[1] = posY - d;
		box[2] = posX + (width * 1.5F * scale / 500F) + d;
		box[3] = posY + (height * scale / 500F) + d;
	}

	@Override
	protected void onConfigMapChanged() {
		for (Map.Entry<String, DataValue> e : configMap.entrySet()) {
			if ("scale".equals(e.getKey())) {
				scale = (int) e.getValue().getNumber();
			} else if ("width".equals(e.getKey())) {
				width = (int) e.getValue().getNumber();
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;

		String text = getVar("text").toString();
		boolean isLit = getVar("isLit").getBoolean();
		EnumDyeColor dyeColor = getVar("color").getEnum(EnumDyeColor.class);
		int color = dyeColor.getColorValue();

		textWidth = font.getStringWidth(text);
		height = font.FONT_HEIGHT;
		float s = scale / 500F;

		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0, posY);

		GL11.glTranslatef(0, .03F, 0);
		GL11.glScalef(s, -s, s);
		GL11.glColor3f(0.0F, 0.0F, -1.0F);
		GL11.glRotatef(90, 1, 0, 0);

		if (isLit) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		}

		GL11.glDisable(GL11.GL_LIGHTING);
		font.drawString(text, 0, 0, color, false);
		GL11.glEnable(GL11.GL_LIGHTING);

		if (isLit) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		}

		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glRotatef(90, 1, 0, 0);
		GL11.glTranslatef(0, 0, -.01F);

		GL11.glDisable(GL11.GL_TEXTURE_2D);
		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuads();
		float[] box = getBox();
		float d = 0;
		tess.setColorRGBA_F(0, 0, 0, 1);
		tess.addVertex(box[0] - d, box[1] - d, -0.01F);
		tess.addVertex(box[0] - d, box[3], -0.01F);
		tess.addVertex(box[2] + d, box[3], -0.01F);
		tess.addVertex(box[2] + d, box[1] - d, -0.01F);

		d = .05F;
		tess.setColorRGBA_F(.3F, .3F, .3F, 1);
		tess.addVertex(box[0] - d, box[1] - d, 0);
		tess.addVertex(box[0] - d, box[3] + d, 0);
		tess.addVertex(box[2] + d, box[3] + d, 0);
		tess.addVertex(box[2] + d, box[1] - d, 0);
		tess.draw();

		GL11.glEnable(GL11.GL_TEXTURE_2D);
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
		String text = getVar("text").toString();
		float sc = getConfigs().get("scale").getNumber() / 500F;

		Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.white);
		ControlRenderHelper.startDrawingQuads();
		ControlRenderHelper.appendGuiQuad(renderBox[0], renderBox[1], renderBox[2], renderBox[3], 0.0F, 0.0F, 1.0F, 1.0F, 0.2F, this == selectedControl ? 0.1F : 0.2F, 0.2F, 1.0F);
		ControlRenderHelper.finishDrawing();

		EnumDyeColor dyeColor = getVar("color").getEnum(EnumDyeColor.class);
		int color = dyeColor.getColorValue();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, posY, 0);
		GL11.glScalef(sc, sc, sc);
		gui.getFontRenderer().drawString(text, 0, 0, color, false);
		GL11.glPopMatrix();
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	public Control newControl(ControlPanel panel) {
		return new DisplayText(name, registryName, panel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
	}
}
