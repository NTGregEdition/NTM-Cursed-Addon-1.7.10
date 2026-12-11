package com.ntmcursed.controlpanel.instruments.types.graph;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.instruments.AddonControlType;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.dev.render.LeafiaBrush.BrushMode;
import com.ntmcursed.llib.math.LeafiaColor;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.nio.DoubleBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

public class Graph extends Control {

	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation SOLID_E = new ResourceLocation(CursedAddon.MODID, "textures/solid_emissive_e.png");
	private static final ResourceLocation NULL_RL = new ResourceLocation("null");

	public static class GraphSkin {
		public final String name;
		public final boolean emissive;
		public final boolean hasGrid;
		public final int bgColor;
		public final int gridColor;
		public final int textColor;

		static final List<GraphSkin> skins = new ArrayList<GraphSkin>();

		GraphSkin(String name, boolean emissive, boolean hasGrid, int bgColor, int gridColor, int textColor) {
			this.name = name;
			this.emissive = emissive;
			this.hasGrid = hasGrid;
			this.bgColor = bgColor;
			this.gridColor = gridColor;
			this.textColor = textColor;
		}

		public static GraphSkin registerOrGet(String name, boolean emissive, boolean hasGrid, int bgColor, int gridColor, int textColor) {
			for (GraphSkin skin : skins) {
				if (skin.name.equals(name)) return skin;
			}
			GraphSkin skin = new GraphSkin(name, emissive, hasGrid, bgColor, gridColor, textColor);
			skins.add(skin);
			return skin;
		}

		public static final GraphSkin CONSOLE = registerOrGet("Console", true, false, 0, 0, 0);
		public static final GraphSkin LIGHT = registerOrGet("Light", false, true, 0xFFFFFF, 0xCCCCCC, 0xAAAAAA);
		public static final GraphSkin DARK = registerOrGet("Dark", true, true, 0x1A1A1A, 0x3A3A3A, 0xCCCCCC);
	}

	float red = 0;
	float green = 255;
	float blue = 0;
	GraphSkin skin = GraphSkin.CONSOLE;
	int segments = 40;
	int verticalLineSpan = 1;
	int horizontalLineDivision = 10;
	int decimalLength = 2;
	float textOffset = 0.5F;
	float width = 6F;
	float height = 4F;
	float borderThickness = 0.15F;

	public double[] values = new double[segments];

	@SideOnly(Side.CLIENT)
	static DoubleBuffer dbuf;

	public Graph(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("minValue", new DataValueFloat(0));
		vars.put("maxValue", new DataValueFloat(1));
		configMap.put("red", new DataValueFloat(red));
		configMap.put("green", new DataValueFloat(green));
		configMap.put("blue", new DataValueFloat(blue));
		configMap.put("skin", new DataValueString(skin.name));
		configMap.put("segments", new DataValueFloat(segments));
		configMap.put("verticalLineSpan", new DataValueFloat(verticalLineSpan));
		configMap.put("horizontalLineDivision", new DataValueFloat(horizontalLineDivision));
		configMap.put("decimalLength", new DataValueFloat(decimalLength));
		configMap.put("textOffset", new DataValueFloat(textOffset));
		configMap.put("width", new DataValueFloat(width));
		configMap.put("height", new DataValueFloat(height));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new GraphCSE(gui, configs);
	}

	@Override
	protected void onConfigMapChanged() {
		for (Entry<String, DataValue> entry : configMap.entrySet()) {
			switch (entry.getKey()) {
				case "red":
					red = MathHelper.clamp_float(entry.getValue().getNumber(), 0, 255);
					break;
				case "green":
					green = MathHelper.clamp_float(entry.getValue().getNumber(), 0, 255);
					break;
				case "blue":
					blue = MathHelper.clamp_float(entry.getValue().getNumber(), 0, 255);
					break;
				case "skin":
					for (GraphSkin s : GraphSkin.skins) {
						if (s.name.equals(entry.getValue().toString())) {
							skin = s;
							break;
						}
					}
					break;
				case "segments":
					segments = Math.max(2, (int) entry.getValue().getNumber());
					rebuildArray();
					break;
				case "verticalLineSpan":
					verticalLineSpan = Math.max(1, (int) entry.getValue().getNumber());
					break;
				case "horizontalLineDivision":
					horizontalLineDivision = Math.max(0, (int) entry.getValue().getNumber());
					break;
				case "decimalLength":
					decimalLength = MathHelper.clamp_int((int) entry.getValue().getNumber(), 0, 5);
					break;
				case "textOffset":
					textOffset = entry.getValue().getNumber();
					break;
				case "width":
					width = Math.max(1.0F, entry.getValue().getNumber());
					break;
				case "height":
					height = Math.max(1.0F, entry.getValue().getNumber());
					break;
			}
		}
	}

	public double getMinValue() {
		return vars.get("minValue").getNumber();
	}

	public double getMaxValue() {
		return vars.get("maxValue").getNumber();
	}

	@Override
	public ControlType getControlType() {
		return AddonControlType.GRAPH;
	}

	@Override
	public float[] getSize() {
		return new float[] { width + borderThickness * 2, height + borderThickness * 2, 0.1F };
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	public void receiveEvent(ControlEvent evt) {
		if ("tick".equals(evt.name) && panel != null && panel.parent != null) {
			World world = panel.parent.getControlWorld();
			if (world != null && !world.isRemote) {
				BlockPos pos = panel.parent.getControlPos();
				CCPGraphSyncPacket packet = new CCPGraphSyncPacket(pos, panel.controls.indexOf(this), this);
				LeafiaCustomPacket.__start(packet).__sendToAllAround(world.provider.dimensionId, pos, 256);
			}
		}
		super.receiveEvent(evt);
	}

	public static class CCPGraphSyncPacket extends CCPSyncPacketBase {
		Graph graph;

		public CCPGraphSyncPacket() {
		}

		public CCPGraphSyncPacket(BlockPos pos, int idx, Graph graph) {
			super(pos, idx);
			this.graph = graph;
		}

		@Override
		public void encode(LeafiaBuf buf) {
			super.encode(buf);
			buf.writeShort(graph.values.length);
			for (int i = 0; i < graph.values.length; i++) {
				buf.writeFloat((float) graph.values[i]);
			}
		}

		@Override
		@Nullable
		public Consumer<MessageContext> decode(LeafiaBuf buf) {
			final BlockPos targetPos = buf.readPos();
			final int targetIdx = buf.readShort();
			int len = Math.max(0, buf.readShort());
			final double[] values = new double[len];
			for (int i = 0; i < len; i++) {
				values[i] = buf.readFloat();
			}
			return new Consumer<MessageContext>() {
				@Override
				public void accept(MessageContext ctx) {
					Control instrument = resolveControl(targetPos, targetIdx);
					if (instrument instanceof Graph) {
						((Graph) instrument).values = values;
					}
				}
			};
		}
	}

	public void pushValue(double value) {
		if (values.length == 0) return;
		for (int i = 0; i < values.length - 1; i++) {
			values[i] = values[i + 1];
		}
		values[values.length - 1] = value;
	}

	public double scaleValue(double value) {
		double minValue = getMinValue();
		double maxValue = getMaxValue();
		if (maxValue == minValue) {
			return 0.5D;
		}
		return (value - minValue) / (maxValue - minValue);
	}

	public void rebuildArray() {
		if (values.length != segments) {
			values = new double[segments];
		}
	}

	@SideOnly(Side.CLIENT)
	public void drawPreview(float greenTint) {
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		texmg.bindTexture(SOLID);
		LeafiaBrush brush = LeafiaBrush.instance;
		{
			LeafiaColor bgColor = new LeafiaColor(skin.bgColor);
			GL11.glColor4f(bgColor.getRed(), bgColor.getGreen() * greenTint, bgColor.getBlue(), 1.0F);
			brush.startDrawingQuads();
			brush.addVertexWithUV(0, 1, 0, 0, 1);
			brush.addVertexWithUV(1, 1, 0, 1, 1);
			brush.addVertexWithUV(1, 0, 0, 1, 0);
			brush.addVertexWithUV(0, 0, 0, 0, 0);
			brush.draw();
		}
		GL11.glPushMatrix();
		double areaWidth = Math.max(0.1D, width - textOffset);
		GL11.glScaled(areaWidth / width, 1, 1);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		if (skin.hasGrid) {
			LeafiaColor gridColor = new LeafiaColor(skin.gridColor);
			GL11.glColor4f(gridColor.getRed(), gridColor.getGreen() * greenTint, gridColor.getBlue(), 1.0F);
			brush.startDrawing(BrushMode.LINES);
			for (int i = 0; i < segments; i += verticalLineSpan) {
				double x = i / (double) Math.max(1, segments - 1);
				brush.addVertex(x, 0, 0);
				brush.addVertex(x, 1, 0);
			}
			if (horizontalLineDivision > 0) {
				for (int i = 0; i <= horizontalLineDivision; i++) {
					double y = i / (double) horizontalLineDivision;
					brush.addVertex(0, y, 0);
					brush.addVertex(1, y, 0);
				}
			}
			brush.draw();
		}
		{
			GL11.glColor4f(red / 255F, (green / 255F) * greenTint, blue / 255F, 1.0F);
			GL11.glLineWidth(2.0F);
			brush.startDrawing(BrushMode.LINES);
			brush.addVertex(0, 0.5, 0);
			brush.addVertex(1 / 5d, 0.5, 0);
			brush.addVertex(1 / 5d, 0.5, 0);
			brush.addVertex(2 / 5d, 1, 0);
			brush.addVertex(2 / 5d, 1, 0);
			brush.addVertex(3 / 5d, 0, 0);
			brush.addVertex(3 / 5d, 0, 0);
			brush.addVertex(4 / 5d, 0.5, 0);
			brush.addVertex(4 / 5d, 0.5, 0);
			brush.addVertex(5 / 5d, 0.5, 0);
			brush.draw();
			GL11.glLineWidth(1.0F);
		}
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glPopMatrix();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void renderControl(float[] renderBox, Control selectedControl, GuiControlEdit gui) {
		GL11.glPushMatrix();
		GL11.glTranslatef(renderBox[0], renderBox[1], 0F);
		GL11.glScalef(renderBox[2] - renderBox[0], renderBox[3] - renderBox[1], 1F);
		drawPreview(selectedControl == this ? 0.8F : 1F);
		GL11.glPopMatrix();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		if (dbuf == null) {
			dbuf = GLAllocation.createDirectByteBuffer(16 * 4).asDoubleBuffer();
		}
		GL11.glShadeModel(GL11.GL_SMOOTH);
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		GL11.glPushMatrix();
		GL11.glTranslated(posX - width / 2, 0.002, posY - height / 2);
		LeafiaBrush brush = LeafiaBrush.instance;
		texmg.bindTexture(SOLID);
		{
			GL11.glColor4f(0.25F, 0.25F, 0.25F, 1.0F);
			brush.startDrawingQuads();
			brush.addVertexWithUV(-borderThickness, 0, height + borderThickness, 0, 1);
			brush.addVertexWithUV(width + borderThickness, 0, height + borderThickness, 1, 1);
			brush.addVertexWithUV(width + borderThickness, 0, -borderThickness, 1, 0);
			brush.addVertexWithUV(-borderThickness, 0, -borderThickness, 0, 0);
			brush.draw();
		}
		GL11.glTranslated(0, 0.001, 0);
		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;
		{
			GL11.glEnable(GL11.GL_CLIP_PLANE0);
			dbuf.put(new double[] { 1, 0, 0, 0 });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE0, dbuf);

			GL11.glEnable(GL11.GL_CLIP_PLANE1);
			dbuf.put(new double[] { -1, 0, 0, width });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE1, dbuf);

			GL11.glEnable(GL11.GL_CLIP_PLANE2);
			dbuf.put(new double[] { 0, 0, 1, 0 });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE2, dbuf);

			GL11.glEnable(GL11.GL_CLIP_PLANE3);
			dbuf.put(new double[] { 0, 0, -1, height });
			dbuf.rewind();
			GL11.glClipPlane(GL11.GL_CLIP_PLANE3, dbuf);
		}
		double minValue = getMinValue();
		double maxValue = getMaxValue();
		if (skin.emissive) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		}
		{
			LeafiaColor bgColor = new LeafiaColor(skin.bgColor);
			GL11.glColor4f(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), 1.0F);
			brush.startDrawingQuads();
			brush.addVertexWithUV(0, 0, height, 0, 1);
			brush.addVertexWithUV(width, 0, height, 1, 1);
			brush.addVertexWithUV(width, 0, 0, 1, 0);
			brush.addVertexWithUV(0, 0, 0, 0, 0);
			brush.draw();
		}
		double areaWidth = Math.max(0.1D, width - textOffset);
		if (skin.hasGrid) {
			GL11.glTranslated(0, 0.001, 0);
			LeafiaColor gridColor = new LeafiaColor(skin.gridColor);
			GL11.glColor4f(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue(), 1.0F);
			double thickness = 0.01;
			brush.startDrawingQuads();
			for (int i = 0; i < values.length; i += verticalLineSpan) {
				double x = i / (double) Math.max(1, values.length - 1);
				brush.addVertexWithUV(x * areaWidth - thickness, 0, height, 0, 1);
				brush.addVertexWithUV(x * areaWidth + thickness, 0, height, 1, 1);
				brush.addVertexWithUV(x * areaWidth + thickness, 0, 0, 1, 0);
				brush.addVertexWithUV(x * areaWidth - thickness, 0, 0, 0, 0);
			}
			brush.draw();
			if (horizontalLineDivision > 0) {
				for (int i = 0; i <= horizontalLineDivision; i++) {
					brush.startDrawingQuads();
					double y = i / (double) horizontalLineDivision;
					brush.addVertexWithUV(0, 0, y * height + thickness, 0, 1);
					brush.addVertexWithUV(areaWidth, 0, y * height + thickness, 1, 1);
					brush.addVertexWithUV(areaWidth, 0, y * height - thickness, 1, 0);
					brush.addVertexWithUV(0, 0, y * height - thickness, 0, 0);
					brush.draw();

					double labelVal = maxValue + (minValue - maxValue) / horizontalLineDivision * i;
					GL11.glPushMatrix();
					GL11.glTranslated(areaWidth, 0, y * height);
					GL11.glScalef(0.02F, 0.02F, 0.02F);
					GL11.glRotatef(90F, 1F, 0F, 0F);
					int ypos = -7 / 2;
					if (i == 0) ypos = 0;
					if (i == horizontalLineDivision) ypos = -7;
					font.drawString(String.format("%01." + decimalLength + "f", labelVal), 1, ypos, skin.textColor);
					GL11.glColor4f(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue(), 1.0F);
					GL11.glPopMatrix();
					texmg.bindTexture(SOLID);
				}
			}
		}
		{
			GL11.glTranslated(0, 0.001, 0);
			texmg.bindTexture(skin.emissive ? SOLID_E : SOLID);
			if (skin.emissive) {
				GL11.glDisable(GL11.GL_LIGHTING);
				OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
			}
			GL11.glDisable(GL11.GL_TEXTURE_2D);
			GL11.glColor4f(red / 255F, green / 255F, blue / 255F, 1.0F);
			GL11.glLineWidth(2.5F);
			brush.startDrawing(BrushMode.LINES);
			for (int i = 0; i < values.length - 1; i++) {
				double x0 = (i / (double) Math.max(1, values.length - 1)) * areaWidth;
				double x1 = ((i + 1) / (double) Math.max(1, values.length - 1)) * areaWidth;
				double y0 = (1.0D - MathHelper.clamp_double(scaleValue(values[i]), 0.0D, 1.0D)) * height;
				double y1 = (1.0D - MathHelper.clamp_double(scaleValue(values[i + 1]), 0.0D, 1.0D)) * height;
				brush.addVertex(x0, 0, y0);
				brush.addVertex(x1, 0, y1);
			}
			brush.draw();
			GL11.glLineWidth(1.0F);
			GL11.glEnable(GL11.GL_TEXTURE_2D);
			if (skin.emissive) {
				GL11.glEnable(GL11.GL_LIGHTING);
			}
		}
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		GL11.glDisable(GL11.GL_CLIP_PLANE0);
		GL11.glDisable(GL11.GL_CLIP_PLANE1);
		GL11.glDisable(GL11.GL_CLIP_PLANE2);
		GL11.glDisable(GL11.GL_CLIP_PLANE3);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glPopMatrix();
		GL11.glShadeModel(GL11.GL_FLAT);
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
	public Control newControl(ControlPanel panel) {
		return new Graph(name, registryName, panel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
	}

	@Override
	public void readFromNBT(NBTTagCompound tag) {
		super.readFromNBT(tag);
		if (tag.hasKey("graphData")) {
			NBTTagList list = tag.getTagList("graphData", 5);
			if (list.tagCount() != segments) {
				return;
			}
			rebuildArray();
			for (int i = 0; i < list.tagCount(); i++) {
				values[i] = list.func_150308_e(i);
			}
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag) {
		NBTTagList list = new NBTTagList();
		for (double value : values) {
			list.appendTag(new NBTTagFloat((float) value));
		}
		tag.setTag("graphData", list);
		return super.writeToNBT(tag);
	}
}
