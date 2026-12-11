package com.ntmcursed.controlpanel.instruments.types.nixie;

import com.hbm.render.loader.HFRWavefrontObjectVBO;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlPanel;
import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.client.ControlRenderHelper;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.instruments.AddonInstrumentModels;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class NixieDisplay extends Control {

	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation INVISIBLE = new ResourceLocation(CursedAddon.MODID, "textures/invisible.png");
	private static final ResourceLocation GUI_RL = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/nixie.png");

	public int length = 1;

	public NixieDisplay(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("value", new DataValueString("0"));
		configMap.put("length", new DataValueFloat(length));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new NixieCSE(gui, configs);
	}

	@Override
	protected void onConfigMapChanged() {
		for (Entry<String, DataValue> entry : configMap.entrySet()) {
			if ("length".equals(entry.getKey())) {
				length = MathHelper.clamp_int((int) entry.getValue().getNumber(), 1, 8);
			}
		}
	}

	@Override
	public ControlType getControlType() {
		return ControlType.DISPLAY;
	}

	@Override
	public float[] getSize() {
		return new float[] { 1.75F, 1.388F, 0.4F };
	}

	@Override
	public void fillBox(float[] box) {
		float halfH = getSize()[1] / 2F;
		float padding = (1.75F - 1F) / 2F;
		box[0] = posX - 0.5F - padding;
		box[1] = posY - halfH;
		box[2] = posX + length - 0.5F + padding;
		box[3] = posY + halfH;
	}

	@SideOnly(Side.CLIENT)
	private void drawGlyph(FontRenderer font, float size, String s) {
		if (s == null || s.isEmpty()) return;
		float scale = size * 0.01F;
		float w = font.getStringWidth(s);
		float h = font.FONT_HEIGHT;
		int col = 0xFFFF6E14;
		float sc = 0.35F;

		GL11.glPushMatrix();
		GL11.glScalef(scale, scale, scale);
		GL11.glTranslatef(-w / 2F, -h / 2F, 0F);

		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		font.drawString(s, 0, 0, col);

		int haloCol = 0x44FF5A0A;
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

		GL11.glPushMatrix();
		GL11.glTranslatef(-sc, 0F, -0.01F);
		font.drawString(s, 0, 0, haloCol);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(sc, 0F, -0.02F);
		font.drawString(s, 0, 0, haloCol);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(0F, -sc, -0.03F);
		font.drawString(s, 0, 0, haloCol);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(0F, sc, -0.04F);
		font.drawString(s, 0, 0, haloCol);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(-sc * 2F, 0F, -0.05F);
		font.drawString(s, 0, 0, haloCol);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(sc * 2F, 0F, -0.06F);
		font.drawString(s, 0, 0, haloCol);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(0F, -sc * 2F, -0.07F);
		font.drawString(s, 0, 0, haloCol);
		GL11.glPopMatrix();

		GL11.glPushMatrix();
		GL11.glTranslatef(0F, sc * 2F, -0.08F);
		font.drawString(s, 0, 0, haloCol);
		GL11.glPopMatrix();

		GL11.glPopMatrix();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void renderControl(float[] renderBox, Control selectedControl, GuiControlEdit gui) {
		float boxMinX = renderBox[0];
		float boxMinY = renderBox[1];
		float boxMaxX = renderBox[2];
		float boxMaxY = renderBox[3];
		int count = Math.max(1, (int) getConfigs().get("length").getNumber());
		float g = this == selectedControl ? 0.8F : 1.0F;
		float padding = (1.75F - 1F) / 2F;
		Minecraft.getMinecraft().getTextureManager().bindTexture(getGuiTexture());
		ControlRenderHelper.startDrawingQuads();
		ControlRenderHelper.appendGuiQuad(boxMinX, boxMinY, boxMinX + padding, boxMaxY, 0.0F, 0.0F, 4F / 18F, 1.0F, 1.0F, g, 1.0F, 1.0F);
		ControlRenderHelper.appendGuiQuad(boxMaxX - padding, boxMinY, boxMaxX, boxMaxY, 1F - 4F / 18F, 0.0F, 1.0F, 1.0F, 1.0F, g, 1.0F, 1.0F);
		for (int i = 0; i < count; i++) {
			float start = count == 1 ? boxMinX + padding : lerp(boxMinX + padding, boxMaxX - padding - 1F, (float) i / (count - 1));
			ControlRenderHelper.appendGuiQuad(start, boxMinY, start + 1F, boxMaxY, 4F / 18F, 0.0F, 1F - 4F / 18F, 1.0F, 1.0F, g, 1.0F, 1.0F);
		}
		ControlRenderHelper.finishDrawing();
	}

	static float lerp(float a, float b, float t) {
		return a + (b - a) * t;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		boolean unicode = font.getUnicodeFlag();
		font.setUnicodeFlag(true);
		HFRWavefrontObjectVBO mdl = (HFRWavefrontObjectVBO) getModel();
		String text = getVar("value").toString();
		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;

		GL11.glEnable(GL11.GL_BLEND);
		texmg.bindTexture(SOLID);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		for (int i = 0; i < length; i++) {
			GL11.glPushMatrix();
			GL11.glColor4f(0.1F, 0.1F, 0.1F, 1.0F);
			GL11.glTranslatef(posX + i, 0F, posY);
			mdl.renderPart("Border");
			if (i == 0) {
				mdl.renderPart("BorderLeft");
			}
			if (i == length - 1) {
				GL11.glPushMatrix();
				GL11.glRotatef(180F, 0F, 1F, 0F);
				mdl.renderPart("BorderLeft");
				GL11.glPopMatrix();
			}
			GL11.glColor4f(0.5F, 0.5F, 0.5F, 1.0F);
			if (i == 0) {
				mdl.renderPart("Screws");
			}
			if (i == length - 1) {
				GL11.glPushMatrix();
				GL11.glRotatef(180F, 0F, 1F, 0F);
				mdl.renderPart("Screws");
				GL11.glPopMatrix();
			}
			GL11.glColor4f(0.02F, 0.02F, 0.02F, 1.0F);
			mdl.renderPart("Inside");
			if (i == 0) {
				mdl.renderPart("InsideLeft");
			}
			if (i == length - 1) {
				GL11.glPushMatrix();
				GL11.glRotatef(180F, 0F, 1F, 0F);
				mdl.renderPart("InsideLeft");
				GL11.glPopMatrix();
			}
			GL11.glPopMatrix();
		}

		for (int i = 0; i < length; i++) {
			GL11.glPushMatrix();
			GL11.glColor4f(0.1F, 0.1F, 0.1F, 1.0F);
			GL11.glTranslatef(posX + i, 0F, posY);

			String s = "";
			if (i < text.length()) {
				s = text.substring(i, i + 1);
			}

			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
			{
				OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
				GL11.glPushMatrix();
				GL11.glRotatef(90F, 1F, 0F, 0F);
				GL11.glTranslatef(0F, 0F, 0.562F);
				GL11.glTranslatef(0F, -0.1F, 0F);
				drawGlyph(font, 6.4F, s);
				GL11.glPopMatrix();
			}
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
			texmg.bindTexture(SOLID);
			GL11.glColor4f(1F, 0.462F, 0.076F, 0.2F);
			mdl.renderPart("Tube");
			GL11.glPopMatrix();
		}

		texmg.bindTexture(INVISIBLE);
		GL11.glAlphaFunc(GL11.GL_ALWAYS, 0F);
		for (int i = 0; i < length; i++) {
			GL11.glPushMatrix();
			GL11.glTranslatef(posX + i, 0F, posY);
			mdl.renderPart("ClipPlane");
			GL11.glPopMatrix();
		}
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		font.setUnicodeFlag(unicode);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return AddonInstrumentModels.nixie;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return GUI_RL;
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
		return new NixieDisplay(name, registryName, panel);
	}
}
