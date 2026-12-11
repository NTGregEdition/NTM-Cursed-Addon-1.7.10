package com.ntmcursed.controlpanel.controls;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class IndicatorLampRGB extends Control {

	public IndicatorLampRGB(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("red", new DataValueFloat(0));
		vars.put("green", new DataValueFloat(0));
		vars.put("blue", new DataValueFloat(0));
	}

	@Override
	public ControlType getControlType() {
		return ControlType.INDICATOR;
	}

	@Override
	public float[] getSize() {
		return new float[] { .5F, .5F, .18F };
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ControlPanelModels.ctrl_button_push_tex);

		IModelCustom model = getModel();
		float red = getVar("red").getNumber() / 255F;
		float green = getVar("green").getNumber() / 255F;
		float blue = getVar("blue").getNumber() / 255F;

		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;

		GL11.glPushMatrix();
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glTranslatef(posX, 0.0F, posY);
		GL11.glColor4f(0.3F, 0.3F, 0.3F, 1.0F);
		model.renderPart("base");
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0.0F, posY);
		GL11.glColor4f(0.25F, 0.25F, 0.25F, 1.0F);
		model.renderPart("lamp");

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		GL11.glScalef(1.01F, 1.01F, 1.01F);
		boolean blendEnabled = ControlRenderHelper.isBlendEnabled();
		int srcFactor = ControlRenderHelper.getBlendSrcFactor();
		int dstFactor = ControlRenderHelper.getBlendDstFactor();
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glColor4f(red, green, blue, 1.0F);
		model.renderPart("lamp");
		GL11.glBlendFunc(srcFactor, dstFactor);
		if (!blendEnabled) {
			GL11.glDisable(GL11.GL_BLEND);
		}
		GL11.glPopMatrix();

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return ControlPanelModels.ctrl_indicator_lamp;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return ControlPanelModels.ctrl_indicator_lamp_gui_tex;
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
	}

	@Override
	public Control newControl(ControlPanel panel) {
		return new IndicatorLampRGB(name, registryName, panel);
	}
}
