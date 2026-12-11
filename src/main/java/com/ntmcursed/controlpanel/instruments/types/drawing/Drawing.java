package com.ntmcursed.controlpanel.instruments.types.drawing;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlPanel;
import com.ntmcursed.controlpanel.GuiControlEdit;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import com.ntmcursed.dev.render.LeafiaBrush;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class Drawing extends Control {

	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation NULL_RL = new ResourceLocation("null");

	public int red = 100;
	public int green = 100;
	public int blue = 100;
	public float width = 1.0F;
	public float height = 1.0F;
	public int scale = 25;
	public boolean whiteText = false;
	public String text = "";

	public Drawing(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		configMap.put("red", new DataValueFloat(red));
		configMap.put("green", new DataValueFloat(green));
		configMap.put("blue", new DataValueFloat(blue));
		configMap.put("width", new DataValueFloat(width));
		configMap.put("height", new DataValueFloat(height));
		configMap.put("scale", new DataValueFloat(scale));
		configMap.put("white", new DataValueFloat(0));
		configMap.put("text", new DataValueString(text));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new DrawingCSE(gui, configs);
	}

	@Override
	protected void onConfigMapChanged() {
		for (Entry<String, DataValue> entry : configMap.entrySet()) {
			String key = entry.getKey();
			if ("red".equals(key)) {
				red = MathHelper.clamp_int((int) entry.getValue().getNumber(), 0, 100);
			} else if ("green".equals(key)) {
				green = MathHelper.clamp_int((int) entry.getValue().getNumber(), 0, 100);
			} else if ("blue".equals(key)) {
				blue = MathHelper.clamp_int((int) entry.getValue().getNumber(), 0, 100);
			} else if ("width".equals(key)) {
				width = Math.max(0.1F, entry.getValue().getNumber());
			} else if ("height".equals(key)) {
				height = Math.max(0.1F, entry.getValue().getNumber());
			} else if ("scale".equals(key)) {
				scale = MathHelper.clamp_int((int) entry.getValue().getNumber(), 10, 100);
			} else if ("white".equals(key)) {
				whiteText = entry.getValue().getBoolean();
			} else if ("text".equals(key)) {
				text = entry.getValue().toString();
			}
		}
	}

	@Override
	public ControlType getControlType() {
		return ControlType.LABEL;
	}

	@Override
	public float[] getSize() {
		return new float[] { 1F, 1F, 0.01F };
	}

	@Override
	public void fillBox(float[] box) {
		box[0] = posX;
		box[1] = posY;
		box[2] = posX + width;
		box[3] = posY + height;
	}

	@SideOnly(Side.CLIENT)
	public void draw(float greenTint) {
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		texmg.bindTexture(SOLID);
		GL11.glColor4f(red / 100F, (green / 100F) * greenTint, blue / 100F, 1.0F);
		LeafiaBrush brush = LeafiaBrush.instance;
		brush.startDrawingQuads();
		brush.addVertexWithUV(0, height, 0, 0, 1);
		brush.addVertexWithUV(width, height, 0, 1, 1);
		brush.addVertexWithUV(width, 0, 0, 1, 0);
		brush.addVertexWithUV(0, 0, 0, 0, 0);
		brush.draw();

		if (text != null && !text.trim().isEmpty()) {
			GL11.glPushMatrix();
			float s = scale / 500F;
			GL11.glTranslatef(width / 2F, height / 2F, -0.002F);
			GL11.glScalef(s, s, s);
			GL11.glTranslatef(-font.getStringWidth(text) / 2.0F, 0F, 0F);
			font.drawString(text, 0, -7 / 2, whiteText ? 0xFFFFFF : 0, false);
			GL11.glPopMatrix();
		}
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPushMatrix();
		GL11.glTranslatef(posX - 0.5F, 0.002F, posY - 0.5F);
		GL11.glRotatef(90F, 1F, 0F, 0F);
		draw(1.0F);
		GL11.glPopMatrix();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void renderControl(float[] renderBox, Control selectedControl, GuiControlEdit gui) {
		GL11.glPushMatrix();
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glTranslatef(renderBox[0], renderBox[1], 0F);
		GL11.glScalef((renderBox[2] - renderBox[0]) / width, (renderBox[3] - renderBox[1]) / height, 1F);
		draw(selectedControl == this ? 0.8F : 1.0F);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glPopMatrix();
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
		return new Drawing(name, registryName, controlPanel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> list) {
	}
}
