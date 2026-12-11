package com.ntmcursed.controlpanel.instruments.types.starbound;

import com.hbm.render.loader.HFRWavefrontObjectVBO;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.addon.nodes.NodeSounder;
import com.ntmcursed.controlpanel.addon.nodes.NodeSounder.NodeSnd;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.instruments.AddonInstrumentModels;
import com.ntmcursed.controlpanel.nodes.*;
import com.ntmcursed.controlpanel.nodes.NodeMath.Operation;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.Collections;
import java.util.List;

public class LargeButton extends Control {

	private static final ResourceLocation PALETTE = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/largeswitch_palette.png");
	private static final ResourceLocation GUI_RL = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/starboundbuttonlol.png");

	public LargeButton(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("isPushed", new DataValueFloat(0));
		vars.put("isLit", new DataValueFloat(0));
	}

	@Override
	public ControlType getControlType() {
		return ControlType.BUTTON;
	}

	@Override
	public float[] getSize() {
		return new float[] { 6F, 6F, 0.5F };
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return AddonInstrumentModels.large_button;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		HFRWavefrontObjectVBO mdl = (HFRWavefrontObjectVBO) getModel();
		texmg.bindTexture(PALETTE);
		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0F, posY);
		GL11.glScalef(3F, 3F, 3F);
		mdl.renderAllExcept("Circle.001");
		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;
		if (!vars.get("isLit").getBoolean()) {
			GL11.glColor4f(0.5F, 0.5F, 0.5F, 1F);
		} else {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		}
		if (vars.get("isPushed").getBoolean()) {
			GL11.glTranslatef(0F, -0.125F, 0F);
		}
		mdl.renderPart("Circle.001");
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		GL11.glPopMatrix();
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	@Override
	public List<String> getOutEvents() {
		return Collections.singletonList("ctrl_press");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return GUI_RL;
	}

	@Override
	public Control newControl(ControlPanel controlPanel) {
		return new LargeButton(name, registryName, controlPanel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
		NodeSystem ctrl_press = new NodeSystem(this);
		{
			NodeSounder node0 = new NodeSounder(230, 90 - (140 - 90));
			node0.snd = NodeSnd.BUTTON;
			ctrl_press.addNode(node0);

			NodeMath nodeBruh = new NodeMath(170, 100).setData(Operation.ADD);
			nodeBruh.inputs.get(0).setDefault(new DataValueFloat(1));
			ctrl_press.addNode(nodeBruh);

			NodeSetVar node2 = new NodeSetVar(230, 140, this).setData("isLit", false);
			node2.inputs.get(0).setData(nodeBruh, 0, true);
			ctrl_press.addNode(node2);

			NodeSetVar node3 = new NodeSetVar(230, 90, this).setData("isPushed", false);
			node3.inputs.get(0).setData(nodeBruh, 0, true);
			ctrl_press.addNode(node3);
		}
		receiveNodeMap.put("ctrl_press", ctrl_press);

		NodeSystem tick = new NodeSystem(this);
		{
			NodeGetVar node0 = new NodeGetVar(170, 100, this).setData("isPushed", false);
			tick.addNode(node0);
			NodeBuffer node1 = new NodeBuffer(230, 120);
			node1.inputs.get(0).setData(node0, 0, true);
			node1.inputs.get(1).setDefault(new DataValueFloat(45));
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
}
