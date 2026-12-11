package com.ntmcursed.controlpanel.controls;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.nodes.*;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.EnumDyeColor;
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

public class ButtonEncasedPush extends Control {

	public ButtonEncasedPush(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("isPushed", new DataValueFloat(0));
		vars.put("isLit", new DataValueFloat(0));
		vars.put("isCoverOpen", new DataValueFloat(0));
	}

	@Override
	public ControlType getControlType() {
		return ControlType.BUTTON;
	}

	@Override
	public float[] getSize() {
		return new float[] { 1.5F, 1.5F, 1F };
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.ctrl_button_encased_push_tex);
		IModelCustom model = getModel();

		boolean isPushed = getVar("isPushed").getBoolean();
		boolean isLit = getVar("isLit").getBoolean();
		boolean isCoverOpen = getVar("isCoverOpen").getBoolean();

		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0, posY);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		model.renderPart("base");
		GL11.glPopMatrix();

		float[] color = EnumDyeColor.RED.getColorComponentValues();
		float cMul = isLit ? 1F : 0.6F;

		if (isLit) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		}

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, isPushed ? -0.1F : 0F, posY);
		GL11.glColor4f(color[0] * cMul, color[1] * cMul, color[2] * cMul, 1F);
		model.renderPart("btn_top");
		model.renderPart("btn_top_top");
		GL11.glPopMatrix();

		if (isLit) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		}

		GL11.glColor4f(1F, 1F, 1F, 1F);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.625F, posY - 0.75F);
		if (isCoverOpen) {
			GL11.glRotatef(-75F, 1F, 0F, 0F);
		}
		model.renderPart("cover");
		model.renderPart("cover2");
		GL11.glPopMatrix();

		GL11.glDisable(GL11.GL_BLEND);
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return ControlPanelModels.ctrl_button_encased_push;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return ControlPanelModels.ctrl_button_encased_push_gui_tex;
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
			NodeFunction node1 = new NodeFunction(230, 80);
			NodeSystem node1_subsystem = new NodeSystem(this);
			{
				NodeGetVar node1_0 = new NodeGetVar(170, 100, this).setData("isCoverOpen", false);
				node1_subsystem.addNode(node1_0);
				NodeBoolean node1_1 = new NodeBoolean(230, 120).setData(NodeBoolean.BoolOperation.NOT);
				node1_1.inputs.get(0).setData(node1_0, 0, true);
				node1_subsystem.addNode(node1_1);
				NodeSetVar node1_2 = new NodeSetVar(290, 140, this).setData("isCoverOpen", false);
				node1_2.inputs.get(0).setData(node1_1, 0, true);
				node1_subsystem.addNode(node1_2);
			}
			node1.inputs.get(0).setData(node0, 1, true);
			ctrl_press.subSystems.put(node1, node1_subsystem);
			ctrl_press.addNode(node1);
			NodeBoolean node2 = new NodeBoolean(230, 120).setData(NodeBoolean.BoolOperation.NOT);
			node2.inputs.get(0).setData(node0, 1, true);
			ctrl_press.addNode(node2);
			NodeGetVar node3 = new NodeGetVar(170, 160, this).setData("isCoverOpen", false);
			ctrl_press.addNode(node3);
			NodeBoolean node4 = new NodeBoolean(290, 130).setData(NodeBoolean.BoolOperation.AND);
			node4.inputs.get(0).setData(node2, 0, true);
			node4.inputs.get(1).setData(node3, 0, true);
			ctrl_press.addNode(node4);
			NodeFunction node5 = new NodeFunction(350, 140);
			NodeSystem node5_subsystem = new NodeSystem(this);
			{
				NodeGetVar node5_0 = new NodeGetVar(170, 100, this).setData("isPushed", false);
				node5_subsystem.addNode(node5_0);
				NodeBoolean node5_1 = new NodeBoolean(230, 120).setData(NodeBoolean.BoolOperation.NOT);
				node5_1.inputs.get(0).setData(node5_0, 0, true);
				node5_subsystem.addNode(node5_1);
				NodeSetVar node5_2 = new NodeSetVar(290, 140, this).setData("isPushed", false);
				node5_2.inputs.get(0).setData(node5_1, 0, true);
				node5_subsystem.addNode(node5_2);
				NodeSetVar node5_3 = new NodeSetVar(290, 100, this).setData("isLit", false);
				node5_3.inputs.get(0).setDefault(new DataValueFloat(1));
				node5_subsystem.addNode(node5_3);
			}
			node5.inputs.get(0).setData(node4, 0, true);
			ctrl_press.subSystems.put(node5, node5_subsystem);
			ctrl_press.addNode(node5);
		}
		receiveNodeMap.put("ctrl_press", ctrl_press);
		NodeSystem tick = new NodeSystem(this);
		{
			NodeGetVar node0 = new NodeGetVar(170, 100, this).setData("isPushed", false);
			tick.addNode(node0);
			NodeBuffer node1 = new NodeBuffer(230, 120);
			node1.inputs.get(0).setData(node0, 0, true);
			node1.inputs.get(1).setDefault(new DataValueFloat(15));
			tick.addNode(node1);
			NodeFunction node2 = new NodeFunction(290, 140);
			NodeSystem node2_subsystem = new NodeSystem(this);
			{
				NodeSetVar node2_0 = new NodeSetVar(290, 100, this).setData("isPushed", false);
				node2_subsystem.addNode(node2_0);
				NodeSetVar node2_1 = new NodeSetVar(290, 140, this).setData("isLit", false);
				node2_subsystem.addNode(node2_1);
			}
			node2.inputs.get(0).setData(node1, 0, true);
			tick.subSystems.put(node2, node2_subsystem);
			tick.addNode(node2);
		}
		receiveNodeMap.put("tick", tick);
	}

	@Override
	public Control newControl(ControlPanel panel) {
		return new ButtonEncasedPush(name, registryName, panel);
	}
}
