package com.ntmcursed.controlpanel.controls;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.controls.configs.SubElementDialSquare;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Map;

public class DialSquare extends Control {

	private String label = "POWER    (RS/10)";

	public DialSquare(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("value", new DataValueFloat(0));
		configMap.put("label", new DataValueString(label));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new SubElementDialSquare(gui, configs);
	}

	@Override
	public ControlType getControlType() {
		return ControlType.DIAL;
	}

	@Override
	public float[] getSize() {
		return new float[] { 2.25F, 2.25F, .4F };
	}

	@Override
	protected void onConfigMapChanged() {
		for (Map.Entry<String, DataValue> e : configMap.entrySet()) {
			if ("label".equals(e.getKey())) {
				label = e.getValue().toString();
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.ctrl_dial_square_tex);

		IModelCustom model = getModel();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;

		int value = (int) getVar("value").getNumber();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.0F, posY);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		model.renderPart("base");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX + 0.77F, 0.0F, posY + 0.77F);
		GL11.glRotatef(-MathHelper.clamp_float(value * (90F / 100F), 0F, 90F), 0F, 1F, 0F);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		model.renderPart("dial");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.07F, posY);
		GL11.glScalef(0.023F, 0.023F, 0.023F);
		GL11.glRotatef(90F, 1F, 0F, 0F);
		GL11.glNormal3f(0F, 0F, -1F);

		for (int i = 0; i < 11; i++) {
			double angle = (Math.PI / 1.8) / 11F * i;
			float r = 68F;

			double x = r * Math.cos(angle - Math.PI);
			double y = r * Math.sin(angle - Math.PI);

			String txt = (i % 2 != 0) ? "\u00B7" : Integer.toString(i);
			ControlRenderHelper.drawString(font, txt, (float) (28 + x), (float) (29.5F + y), 0x303030, false);
		}

		font.drawSplitString(label, -8, -5, 50, 0x303030);

		GL11.glPopMatrix();

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return ControlPanelModels.ctrl_dial_square;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return ControlPanelModels.ctrl_dial_square_gui_tex;
	}

	@Override
	public Control newControl(ControlPanel panel) {
		return new DialSquare(name, registryName, panel);
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
	}
}
