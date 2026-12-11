package com.ntmcursed.controlpanel.controls;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.nodes.NodeBoolean;
import com.ntmcursed.controlpanel.nodes.NodeGetVar;
import com.ntmcursed.controlpanel.nodes.NodeSetVar;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.Collections;
import java.util.List;

public class SwitchToggle extends Control {

	public SwitchToggle(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("isOn", new DataValueFloat(0));
	}

	@Override
	public ControlType getControlType() {
		return ControlType.SWITCH;
	}

	@Override
	public float[] getSize() {
		return new float[] { 1, 1, .62F };
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		boolean isOn = getVar("isOn").getBoolean();
		IModelCustom model = getModel();

		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.ctrl_switch_toggle_tex);

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0, posY);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		model.renderPart("base");
		GL11.glPopMatrix();

		GL11.glDisable(GL11.GL_TEXTURE_2D);
		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;
		float onCMul = isOn ? 3F : .4F;
		float offCMul = isOn ? .4F : 3F;

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, isOn ? 240 : lX, isOn ? 240 : lY);
		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0, posY);
		GL11.glColor4f(0.031F * onCMul, 0.17F * onCMul, 0.024F * onCMul, 1F);
		model.renderPart("lamp_on");
		GL11.glPopMatrix();

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, !isOn ? 240 : lX, !isOn ? 240 : lY);
		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0, posY);
		GL11.glColor4f(0.25F * offCMul, 0.04F * offCMul, 0.04F * offCMul, 1F);
		model.renderPart("lamp_off");
		GL11.glPopMatrix();

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		GL11.glEnable(GL11.GL_TEXTURE_2D);

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0, posY);
		GL11.glRotatef(isOn ? -60F : 0F, 1F, 0F, 0F);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		model.renderPart("lever");
		GL11.glPopMatrix();

		GL11.glShadeModel(GL11.GL_FLAT);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return ControlPanelModels.ctrl_switch_toggle;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return ControlPanelModels.ctrl_switch_toggle_gui_tex;
	}

	@Override
	public List<String> getOutEvents() {
		return Collections.singletonList("ctrl_press");
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
		NodeSystem ctrl_press = new NodeSystem(this);
		{
			NodeGetVar node0 = new NodeGetVar(170, 100, this).setData("isOn", false);
			ctrl_press.addNode(node0);
			NodeBoolean node1 = new NodeBoolean(230, 120).setData(NodeBoolean.BoolOperation.NOT);
			node1.inputs.get(0).setData(node0, 0, true);
			ctrl_press.addNode(node1);
			NodeSetVar node2 = new NodeSetVar(290, 140, this).setData("isOn", false);
			node2.inputs.get(0).setData(node1, 0, true);
			ctrl_press.addNode(node2);
		}
		receiveNodeMap.put("ctrl_press", ctrl_press);
	}

	@Override
	public Control newControl(ControlPanel panel) {
		return new SwitchToggle(name, registryName, panel);
	}
}
