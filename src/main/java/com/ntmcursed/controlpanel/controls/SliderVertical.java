package com.ntmcursed.controlpanel.controls;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.nodes.*;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SliderVertical extends Control {

	public SliderVertical(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("value", new DataValueFloat(0));
	}

	@Override
	public ControlType getControlType() {
		return ControlType.SLIDER;
	}

	@Override
	public float[] getSize() {
		return new float[] { 0.8125F, 2.3125F, .31F };
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.ctrl_slider_vertical_tex);

		IModelCustom model = getModel();
		int position = (int) Math.abs(getVar("value").getNumber()) % 6;

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.0F, posY);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		model.renderPart("base");
		GL11.glPopMatrix();

		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.0F, posY - (0.3125F * position));
		GL11.glColor4f(51 / 255F, 51 / 255F, 51 / 255F, 1.0F);
		model.renderPart("slider");
		GL11.glPopMatrix();

		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);

		GL11.glColor4f(0.0F, 1.0F, 0.0F, 1.0F);
		for (int i = 0; i <= position; i++) {
			GL11.glPushMatrix();
			GL11.glTranslatef(posX, 0.0F, posY);
			model.renderPart("light" + i);
			GL11.glPopMatrix();
		}

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);

		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return ControlPanelModels.ctrl_slider_vertical;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return ControlPanelModels.ctrl_slider_vertical_gui_tex;
	}

	@Override
	public List<String> getOutEvents() {
		return Collections.singletonList("ctrl_press");
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
		NodeSystem ctrl_press = new NodeSystem(this);
		{
			Map<String, DataValue> vars = new HashMap<String, DataValue>(receiveEvents.get(0).vars);
			vars.put("from index", new DataValueFloat(0));
			NodeInput node0 = new NodeInput(170, 100, "Event Data").setVars(vars);
			ctrl_press.addNode(node0);
			NodeGetVar node1 = new NodeGetVar(170, 150, this).setData("value", false);
			ctrl_press.addNode(node1);
			NodeConditional node2 = new NodeConditional(230, 110);
			node2.inputs.get(0).setData(node0, 1, true);
			node2.inputs.get(1).setDefault(new DataValueFloat(-1));
			node2.inputs.get(2).setDefault(new DataValueFloat(1));
			ctrl_press.addNode(node2);
			NodeMath node3 = new NodeMath(290, 130).setData(NodeMath.Operation.ADD);
			node3.inputs.get(0).setData(node2, 0, true);
			node3.inputs.get(1).setData(node1, 0, true);
			ctrl_press.addNode(node3);
			NodeMath node4 = new NodeMath(350, 130).setData(NodeMath.Operation.CLAMP);
			node4.inputs.get(0).setData(node3, 0, true);
			node4.inputs.get(1).setDefault(new DataValueFloat(0));
			node4.inputs.get(2).setDefault(new DataValueFloat(5));
			ctrl_press.addNode(node4);
			NodeSetVar node5 = new NodeSetVar(410, 110, this).setData("value", false);
			node5.inputs.get(0).setData(node4, 0, true);
			ctrl_press.addNode(node5);
		}
		receiveNodeMap.put("ctrl_press", ctrl_press);
	}

	@Override
	public Control newControl(ControlPanel panel) {
		return new SliderVertical(name, registryName, panel);
	}
}
