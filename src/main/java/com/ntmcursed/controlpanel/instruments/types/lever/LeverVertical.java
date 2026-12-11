package com.ntmcursed.controlpanel.instruments.types.lever;

import com.hbm.render.loader.HFRWavefrontObjectVBO;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.ControlPanel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class LeverVertical extends LeverBase {

	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation GUI_RL = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/lever_vertical.png");

	public LeverVertical(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
	}

	@Override
	public float[] getSize() {
		return new float[] { 1F, 2F, 1.25F };
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		HFRWavefrontObjectVBO mdl = (HFRWavefrontObjectVBO) getModel();
		texmg.bindTexture(SOLID);
		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0F, posY);
		GL11.glScalef(0.5F, 0.5F, 0.5F);
		GL11.glColor4f(0.306F, 0.306F, 0.306F, 1F);
		mdl.renderPart("Base");
		GL11.glColor4f(0.765F, 0.765F, 0.765F, 1F);
		mdl.renderPart("Base.001");
		GL11.glTranslatef(0F, 0.1F, 0F);
		GL11.glRotatef(-50F * (curLevel / 50F - 1F), 1F, 0F, 0F);
		GL11.glTranslatef(0F, -0.1F, 0F);
		GL11.glColor4f(0.533F, 0.533F, 0.533F, 1F);
		mdl.renderPart("Lever");
		GL11.glPopMatrix();
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GL11.glShadeModel(GL11.GL_FLAT);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return GUI_RL;
	}

	@Override
	public Control newControl(ControlPanel controlPanel) {
		return new LeverVertical(name, registryName, controlPanel);
	}
}
