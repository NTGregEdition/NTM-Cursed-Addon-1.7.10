package com.ntmcursed.controlpanel.controls;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.nodes.*;
import com.ntmcursed.controlpanel.types.DataValueEnum;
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
import java.util.List;

public class ButtonPush extends Control {

	public ButtonPush(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("isPushed", new DataValueFloat(0));
		vars.put("isLit", new DataValueFloat(0));
		vars.put("color", new DataValueEnum<EnumDyeColor>(EnumDyeColor.RED));
	}

	@Override
	public ControlType getControlType() {
		return ControlType.BUTTON;
	}

	@Override
	public float[] getSize() {
		return new float[] { 1, 1, .4F };
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.ctrl_button_push_tex);
		IModelCustom model = getModel();
		boolean isPushed = getVar("isPushed").getBoolean();
		boolean isLit = getVar("isLit").getBoolean();
		float[] color = getVar("color").getEnum(EnumDyeColor.class).getColorComponentValues();
		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.0F, posY);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		model.renderPart("base");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.0F, posY);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		model.renderPart("btn_base");
		GL11.glPopMatrix();

		if (isLit) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		}

		float cMul = isLit ? 1.0F : 0.6F;

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, isPushed ? -0.1F : 0.0F, posY);
		GL11.glColor4f(color[0] * cMul, color[1] * cMul, color[2] * cMul, 1.0F);
		model.renderPart("btn_top");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, isPushed ? -0.1F : 0.0F, posY);
		GL11.glColor4f(color[0] * cMul, color[1] * cMul, color[2] * cMul, 1.0F);
		model.renderPart("btn_top_top");
		GL11.glPopMatrix();

		if (isLit) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		}

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return ControlPanelModels.ctrl_button_push;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return ControlPanelModels.ctrl_button_push_gui_tex;
	}

	@Override
	public List<String> getOutEvents() {
		return Collections.singletonList("ctrl_press");
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
		NodeSystem ctrl_press = new NodeSystem(this);
		{
			NodeGetVar node0 = new NodeGetVar(170, 100, this).setData("isPushed", false);
			ctrl_press.addNode(node0);
			NodeBoolean node1 = new NodeBoolean(230, 120).setData(NodeBoolean.BoolOperation.NOT);
			node1.inputs.get(0).setData(node0, 0, true);
			ctrl_press.addNode(node1);
			NodeSetVar node2 = new NodeSetVar(290, 140, this).setData("isLit", false);
			node2.inputs.get(0).setData(node1, 0, true);
			ctrl_press.addNode(node2);
			NodeSetVar node3 = new NodeSetVar(290, 90, this).setData("isPushed", false);
			node3.inputs.get(0).setData(node1, 0, true);
			ctrl_press.addNode(node3);
		}
		receiveNodeMap.put("ctrl_press", ctrl_press);
		NodeSystem tick = new NodeSystem(this);
		{
			NodeGetVar node0 = new NodeGetVar(170, 100, this).setData("isPushed", false);
			tick.addNode(node0);
			NodeBuffer node1 = new NodeBuffer(230, 120);
			node1.inputs.get(0).setData(node0, 0, true);
			node1.inputs.get(1).setDefault(new DataValueFloat(10));
			tick.addNode(node1);
			NodeFunction node2 = new NodeFunction(290, 130);
			NodeSystem node2_subsystem = new NodeSystem(this);
			{
				node2_subsystem.addNode(new NodeSetVar(290, 90, this).setData("isPushed", false));
				node2_subsystem.addNode(new NodeSetVar(290, 140, this).setData("isLit", false));
			}
			node2.inputs.get(0).setData(node1, 0, true);
			tick.subSystems.put(node2, node2_subsystem);
			tick.addNode(node2);
		}
		receiveNodeMap.put("tick", tick);
	}

	@Override
	public Control newControl(ControlPanel panel) {
		return new ButtonPush(name, registryName, panel);
	}
}
