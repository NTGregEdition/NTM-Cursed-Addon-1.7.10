package com.ntmcursed.controlpanel.instruments.types.textindicator;

import com.hbm.render.loader.HFRWavefrontObjectVBO;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.instruments.AddonInstrumentModels;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

public class TextIndicator extends Control {

	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation TEX_BASE = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/textindicator.png");
	private static final ResourceLocation TEX_LIGHT = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/textindicator_light.png");

	float red = 255;
	float green = 180;
	float blue = 0;
	String text = "TEXT";

	public int current = 0;
	public static final int duration = 3;

	public TextIndicator(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("isLit", new DataValueFloat(0));
		configMap.put("red", new DataValueFloat(red));
		configMap.put("green", new DataValueFloat(green));
		configMap.put("blue", new DataValueFloat(blue));
		configMap.put("text", new DataValueString(text));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new TextIndicatorCSE(gui, configs);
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
				case "text":
					text = entry.getValue().toString();
					break;
			}
		}
	}

	@Override
	public ControlType getControlType() {
		return ControlType.INDICATOR;
	}

	@Override
	public float[] getSize() {
		return new float[] { 6.75F / 1.5F, 1.8F, 0.375F / 1.5F };
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		HFRWavefrontObjectVBO mdl = (HFRWavefrontObjectVBO) getModel();

		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0F, posY);
		GL11.glScalef(1F / 1.5F, 1F / 1.5F, 1F / 1.5F);

		texmg.bindTexture(SOLID);
		GL11.glColor4f(0.29F, 0.29F, 0.29F, 1F);
		mdl.renderAllExcept("Plane.001");

		float lX = OpenGlHelper.lastBrightnessX;
		float lY = OpenGlHelper.lastBrightnessY;
		texmg.bindTexture(TEX_LIGHT);
		float offset = 20F;
		GL11.glColor4f(
				red / (255F + offset) * 0.25F + offset / 255F,
				green / (255F + offset) * 0.25F + offset / 255F,
				blue / (255F + offset) * 0.25F + offset / 255F,
				1F
		);
		mdl.renderPart("Plane.001");

		offset = 80F;
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glTranslatef(0F, 0.001F, 0F);
		GL11.glColor4f(
				red / (255F + offset) + offset / 255F,
				green / (255F + offset) + offset / 255F,
				blue / (255F + offset) + offset / 255F,
				(float) Math.pow((float) current / duration, 0.5)
		);
		mdl.renderPart("Plane.001");
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX, lY);
		GL11.glDisable(GL11.GL_BLEND);

		GL11.glTranslatef(0F, 0.376F, 0F);
		GL11.glScalef(0.1F, 0.1F, 0.1F);
		GL11.glRotatef(90F, 1F, 0F, 0F);
		font.drawString(text, -font.getStringWidth(text) / 2, -7 / 2, 0x4a4a4a);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GL11.glPopMatrix();
		GL11.glShadeModel(GL11.GL_FLAT);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void renderControl(float[] renderBox, Control selectedControl, GuiControlEdit gui) {
		float boxMinX = renderBox[0];
		float boxMinY = renderBox[1];
		float boxMaxX = renderBox[2];
		float boxMaxY = renderBox[3];
		super.renderControl(renderBox, selectedControl, gui);
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		GL11.glPushMatrix();
		GL11.glTranslatef((boxMinX + boxMaxX) / 2F, (boxMinY + boxMaxY) / 2F, 0F);
		GL11.glScalef(0.075F, 0.075F, 0.075F);
		font.drawString(text, -font.getStringWidth(text) / 2, -7 / 2, 0x4a4a4a);
		GL11.glPopMatrix();
	}

	@Override
	public void receiveEvent(ControlEvent evt) {
		if ("tick".equals(evt.name) && panel != null && panel.parent != null) {
			World world = panel.parent.getControlWorld();
			if (world != null && !world.isRemote) {
				int target = vars.get("isLit").getBoolean() ? duration : 0;
				if (current != target) {
					if (current < target) current++;
					else current--;
				}
				BlockPos pos = panel.parent.getControlPos();
				CCPTextIndicatorSyncPacket packet = new CCPTextIndicatorSyncPacket(pos, panel.controls.indexOf(this), current);
				LeafiaCustomPacket.__start(packet).__sendToAllAround(world.provider.dimensionId, pos, 256);
			}
		}
		super.receiveEvent(evt);
	}

	public static class CCPTextIndicatorSyncPacket extends CCPSyncPacketBase {
		int value;

		public CCPTextIndicatorSyncPacket() {
		}

		public CCPTextIndicatorSyncPacket(BlockPos pos, int idx, int value) {
			super(pos, idx);
			this.value = value;
		}

		@Override
		public void encode(LeafiaBuf buf) {
			super.encode(buf);
			buf.writeByte(value);
		}

		@Override
		@Nullable
		public Consumer<MessageContext> decode(LeafiaBuf buf) {
			final BlockPos targetPos = buf.readPos();
			final int targetIdx = buf.readShort();
			final int value = buf.readByte();
			return new Consumer<MessageContext>() {
				@Override
				public void accept(MessageContext ctx) {
					Control instrument = resolveControl(targetPos, targetIdx);
					if (instrument instanceof TextIndicator) {
						((TextIndicator) instrument).current = value;
					}
				}
			};
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return AddonInstrumentModels.text_indicator;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return TEX_BASE;
	}

	@Override
	public Control newControl(ControlPanel controlPanel) {
		return new TextIndicator(name, registryName, controlPanel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> list) {
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}
}
