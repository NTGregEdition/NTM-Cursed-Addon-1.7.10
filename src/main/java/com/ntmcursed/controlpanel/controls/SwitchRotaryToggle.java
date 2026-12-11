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
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.Collections;
import java.util.List;

public class SwitchRotaryToggle extends Control {

	public SwitchRotaryToggle(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("isOn", new DataValueFloat(0));
	}

	@Override
	public ControlType getControlType() {
		return ControlType.SWITCH;
	}

	@Override
	public float[] getSize() {
		return new float[] { 1, 1, .68F };
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		boolean isFlipped = getVar("isOn").getBoolean();

		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.ctrl_switch_rotary_toggle_tex);

		IModelCustom model = getModel();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0F, posY);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		model.renderPart("base");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0F, posY);
		if (isFlipped) {
			GL11.glRotatef(-90F, 0F, 1F, 0F);
		}
		GL11.glColor4f(1F, 1F, 1F, 1F);
		model.renderPart("lever");
		GL11.glPopMatrix();

		GL11.glShadeModel(GL11.GL_FLAT);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return ControlPanelModels.ctrl_switch_rotary_toggle;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return ControlPanelModels.ctrl_switch_rotary_toggle_gui_tex;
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
		return new SwitchRotaryToggle(name, registryName, panel);
	}
}
