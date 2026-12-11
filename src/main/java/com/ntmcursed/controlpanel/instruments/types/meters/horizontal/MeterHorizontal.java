package com.ntmcursed.controlpanel.instruments.types.meters.horizontal;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlPanel;
import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.dev.render.LeafiaBrush.BrushMode;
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

public class MeterHorizontal extends Control {

	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation SOLID_E = new ResourceLocation(CursedAddon.MODID, "textures/solid_emissive_e.png");
	private static final ResourceLocation NULL_RL = new ResourceLocation("null");

	int length = 5;
	int r = 255;
	int g = 153;
	int b = 0;
	float min = 0;
	float max = 5;
	int divisions = 6;
	int subdivisions = 5;
	int decimals = 0;

	public MeterHorizontal(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("value", new DataValueFloat(0));
		configMap.put("length", new DataValueFloat(length));
		configMap.put("r", new DataValueFloat(r));
		configMap.put("g", new DataValueFloat(g));
		configMap.put("b", new DataValueFloat(b));
		configMap.put("minValue", new DataValueFloat(min));
		configMap.put("maxValue", new DataValueFloat(max));
		configMap.put("divisions", new DataValueFloat(divisions));
		configMap.put("subdivisions", new DataValueFloat(subdivisions));
		configMap.put("decimals", new DataValueFloat(decimals));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new MeterHorizontalCSE(gui, configs);
	}

	@Override
	protected void onConfigMapChanged() {
		for (Entry<String, DataValue> entry : configMap.entrySet()) {
			switch (entry.getKey()) {
				case "length":
					length = Math.max(2, (int) entry.getValue().getNumber());
					break;
				case "r":
					r = MathHelper.clamp_int((int) entry.getValue().getNumber(), 0, 255);
					break;
				case "g":
					g = MathHelper.clamp_int((int) entry.getValue().getNumber(), 0, 255);
					break;
				case "b":
					b = MathHelper.clamp_int((int) entry.getValue().getNumber(), 0, 255);
					break;
				case "minValue":
					min = entry.getValue().getNumber();
					break;
				case "maxValue":
					max = entry.getValue().getNumber();
					break;
				case "decimals":
					decimals = MathHelper.clamp_int((int) entry.getValue().getNumber(), 0, 3);
					break;
				case "divisions":
					divisions = Math.max(2, (int) entry.getValue().getNumber());
					break;
				case "subdivisions":
					subdivisions = Math.max(0, (int) entry.getValue().getNumber());
					break;
			}
		}
	}

	@Override
	public ControlType getControlType() {
		return ControlType.METER;
	}

	@Override
	public float[] getSize() {
		return new float[] { length, 1F, 0.01F };
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	public void fillBox(float[] box) {
		float halfW = length / 2F;
		float halfH = getSize()[1] / 2F;
		box[0] = posX - halfW;
		box[1] = posY - halfH;
		box[2] = posX + halfW;
		box[3] = posY + halfH;
	}

	@SideOnly(Side.CLIENT)
	public void draw(float greenTint, float value) {
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		texmg.bindTexture(SOLID);
		boolean uni = font.getUnicodeFlag();
		font.setUnicodeFlag(false);
		LeafiaBrush brush = LeafiaBrush.instance;
		GL11.glTranslated(0, 0, -0.002);
		{
			GL11.glColor4f(0.1F, 0.1F * greenTint, 0.1F, 1.0F);
			brush.startDrawingQuads();
			brush.addVertexWithUV(0, 1, 0, 0, 1);
			brush.addVertexWithUV(length, 1, 0, 1, 1);
			brush.addVertexWithUV(length, 0, 0, 1, 0);
			brush.addVertexWithUV(0, 0, 0, 0, 0);
			brush.draw();
		}
		GL11.glTranslated(0, 0, -0.002);
		float length1 = length - 0.2F;
		{
			GL11.glPushMatrix();
			GL11.glTranslated(0.1, 0.1, 0);
			GL11.glScaled(1, 0.8, 1);
			GL11.glColor4f(1F, greenTint, 1F, 1.0F);
			brush.startDrawingQuads();
			brush.addVertexWithUV(0, 1, 0, 0, 1);
			brush.addVertexWithUV(length1, 1, 0, 1, 1);
			brush.addVertexWithUV(length1, 0, 0, 1, 0);
			brush.addVertexWithUV(0, 0, 0, 0, 0);
			brush.draw();
			GL11.glPopMatrix();
		}
		GL11.glTranslated(0, 0, -0.002);
		GL11.glColor4f(0F, 0F, 0F, 1.0F);
		float padding = 0.4F;
		float endpoint = length - padding;
		GL11.glTranslated(0, 0.1, 0);
		int startY = 22;
		for (int i0 = 0; i0 < divisions; i0++) {
			float i = i0 / (float) (divisions - 1);
			GL11.glPushMatrix();
			if (subdivisions > 0 && i0 < divisions - 1) {
				boolean isOdd = subdivisions % 2 == 1;
				for (int j = 1; j <= subdivisions; j++) {
					float increment = 1F / (divisions - 1) / (subdivisions + 1);
					GL11.glPushMatrix();
					GL11.glTranslated(lerp(padding, endpoint, i + increment * j), 0, 0);
					GL11.glScalef(0.025F, 0.025F, 0.025F);
					GL11.glTranslated(-0.5, 0, 0);
					int h = 3;
					if (isOdd && j - 1 == subdivisions / 2) {
						h = 5;
					}
					brush.startDrawingQuads();
					brush.addVertexWithUV(0, startY + 3, 0, 0, 1);
					brush.addVertexWithUV(1, startY + 3, 0, 1, 1);
					brush.addVertexWithUV(1, startY - h, 0, 1, 0);
					brush.addVertexWithUV(0, startY - h, 0, 0, 0);
					brush.draw();
					GL11.glPopMatrix();
				}
			}
			GL11.glTranslated(lerp(padding, endpoint, i), 0, 0);
			GL11.glScalef(0.025F, 0.025F, 0.025F);
			GL11.glTranslated(-0.5, 0, 0);
			brush.startDrawingQuads();
			brush.addVertexWithUV(0, startY + 3, 0, 0, 1);
			brush.addVertexWithUV(1, startY + 3, 0, 1, 1);
			brush.addVertexWithUV(1, startY - 7, 0, 1, 0);
			brush.addVertexWithUV(0, startY - 7, 0, 0, 0);
			brush.draw();
			String s = String.format("%01." + decimals + "f", lerp(min, max, i));
			font.drawString(s, -(font.getStringWidth(s) - 1) / 2, startY - 8 - 7, 0);
			texmg.bindTexture(SOLID);
			GL11.glPopMatrix();
		}
		font.setUnicodeFlag(uni);
		float needleWidth = 0.05F;
		GL11.glTranslated(0, 0, -0.002);
		float needleHeight = 0.7F;
		GL11.glColor4f(0F, 0F, 0F, 1.0F);
		brush.startDrawingQuads();
		brush.addVertexWithUV(padding - needleWidth, needleHeight, 0, 0, 1);
		brush.addVertexWithUV(endpoint + needleWidth, needleHeight, 0, 1, 1);
		brush.addVertexWithUV(endpoint + needleWidth, needleHeight - needleWidth * 2, 0, 1, 0);
		brush.addVertexWithUV(padding - needleWidth, needleHeight - needleWidth * 2, 0, 0, 0);
		brush.draw();

		GL11.glTranslated(0, 0, -0.002);
		float needleOutline = needleWidth / 3F;
		float needleX = lerp(padding, endpoint, value);
		brush.startDrawing(BrushMode.TRIANGLE_FAN);
		brush.addVertexWithUV(needleX - needleWidth - needleOutline, needleHeight - needleWidth * 2 - needleOutline, 0, 0, 0);
		brush.addVertexWithUV(needleX - needleWidth - needleOutline, needleHeight + needleOutline, 0, 0, 1);
		brush.addVertexWithUV(needleX + needleWidth + needleOutline, needleHeight + needleOutline, 0, 1, 1);
		brush.addVertexWithUV(needleX + needleWidth + needleOutline, needleHeight - needleWidth * 2 - needleOutline, 0, 1, 0);
		brush.addVertexWithUV(needleX, needleHeight - needleWidth * 3 - needleOutline, 0, 0, 0);
		brush.draw();

		GL11.glTranslated(0, 0, -0.002);
		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;
		texmg.bindTexture(SOLID_E);
		GL11.glColor4f(r / 255F, (g / 255F) * greenTint, b / 255F, 1.0F);
		GL11.glDisable(GL11.GL_LIGHTING);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		brush.startDrawing(BrushMode.TRIANGLE_FAN);
		brush.addVertexWithUV(needleX - needleWidth, needleHeight - needleWidth * 2, 0, 0, 0);
		brush.addVertexWithUV(needleX - needleWidth, needleHeight, 0, 0, 1);
		brush.addVertexWithUV(needleX + needleWidth, needleHeight, 0, 1, 1);
		brush.addVertexWithUV(needleX + needleWidth, needleHeight - needleWidth * 2, 0, 1, 0);
		brush.addVertexWithUV(needleX, needleHeight - needleWidth * 3, 0, 0, 0);
		brush.draw();
		GL11.glEnable(GL11.GL_LIGHTING);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GL11.glPushMatrix();
		GL11.glTranslated(posX - length / 2.0D, 0.002D, posY - 0.5D);
		GL11.glRotatef(90F, 1F, 0F, 0F);
		draw(1F, MathHelper.clamp_float(ratio(min, max, vars.get("value").getNumber()), 0F, 1F));
		GL11.glPopMatrix();
		GL11.glShadeModel(GL11.GL_FLAT);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void renderControl(float[] renderBox, Control selectedControl, GuiControlEdit gui) {
		GL11.glPushMatrix();
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glTranslatef(renderBox[0], renderBox[1], 0F);
		GL11.glScalef((renderBox[2] - renderBox[0]) / length, renderBox[3] - renderBox[1], 1F);
		draw(selectedControl == this ? 0.8F : 1F, 0F);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glPopMatrix();
	}

	static float lerp(float a, float b, float t) {
		return a + (b - a) * t;
	}

	static float ratio(float a, float b, float t) {
		float delta = b - a;
		if (delta == 0) return 0F;
		return (t - a) / delta;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return NULL_RL;
	}

	@Override
	public Control newControl(ControlPanel controlPanel) {
		return new MeterHorizontal(name, registryName, controlPanel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> list) {
	}
}
