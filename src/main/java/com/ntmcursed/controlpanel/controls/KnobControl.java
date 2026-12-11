package com.ntmcursed.controlpanel.controls;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.controls.configs.SubElementKnobControl;
import com.ntmcursed.controlpanel.nodes.*;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KnobControl extends Control {

	private int positions = 2;

	public KnobControl(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("value", new DataValueFloat(0));
		configMap.put("positions", new DataValueFloat(positions));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new SubElementKnobControl(gui, configs);
	}

	@Override
	public ControlType getControlType() {
		return ControlType.KNOB;
	}

	@Override
	public float[] getSize() {
		return new float[] { 2, 2, .4F };
	}

	@Override
	protected void onConfigMapChanged() {
		for (Map.Entry<String, DataValue> e : configMap.entrySet()) {
			if ("positions".equals(e.getKey())) {
				positions = (int) e.getValue().getNumber();
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.ctrl_knob_control_tex);

		IModelCustom model = getModel();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;

		int value = (int) getVar("value").getNumber();
		int posCount = Math.max(2, this.positions);

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.0F, posY);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		model.renderPart("base");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, -0.04F, posY);
		GL11.glRotatef(-(value * (360F / (float) posCount)), 0.0F, 1.0F, 0.0F);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		model.renderPart("knob");
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.07F, posY);
		GL11.glScalef(0.028F, 0.028F, 0.028F);
		GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
		GL11.glColor3f(0.0F, 0.0F, -1.0F);

		for (int i = 0; i < posCount; i++) {
			double angle = (Math.PI * 2) / posCount * i;
			float r = 28.0F;
			double x = r * Math.cos(angle - Math.PI / 2);
			double y = r * Math.sin(angle - Math.PI / 2);
			float xOffset = (i >= 10 ? -6.5F : -2.5F);
			ControlRenderHelper.drawString(font, Integer.toString(i), (float) (xOffset + x), (float) (-3.0F + y), 0x282828, false);
		}

		GL11.glPopMatrix();

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return ControlPanelModels.ctrl_knob_control;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return ControlPanelModels.ctrl_knob_control_gui_tex;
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
			NodeConditional node1 = new NodeConditional(230, 120);
			node1.inputs.get(0).setData(node0, 1, true);
			node1.inputs.get(1).setDefault(new DataValueFloat(-1));
			node1.inputs.get(2).setDefault(new DataValueFloat(1));
			ctrl_press.addNode(node1);
			NodeGetVar node2 = new NodeGetVar(170, 160, this).setData("value", false);
			ctrl_press.addNode(node2);
			NodeMath node3 = new NodeMath(290, 140).setData(NodeMath.Operation.ADD);
			node3.inputs.get(0).setData(node1, 0, true);
			node3.inputs.get(1).setData(node2, 0, true);
			ctrl_press.addNode(node3);
			NodeMath node4 = new NodeMath(350, 140).setData(NodeMath.Operation.CLAMP);
			node4.inputs.get(0).setData(node3, 0, true);
			node4.inputs.get(1).setDefault(new DataValueFloat(0));
			node4.inputs.get(2).setDefault(new DataValueFloat(10));
			ctrl_press.addNode(node4);
			NodeSetVar node5 = new NodeSetVar(410, 145, this).setData("value", false);
			node5.inputs.get(0).setData(node4, 0, true);
			ctrl_press.addNode(node5);
		}
		receiveNodeMap.put("ctrl_press", ctrl_press);
	}

	@Override
	public Control newControl(ControlPanel panel) {
		return new KnobControl(name, registryName, panel);
	}
}
