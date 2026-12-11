package com.ntmcursed.controlpanel.instruments.types.meters.vertical;

import com.hbm.render.loader.HFRWavefrontObjectVBO;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.controls.configs.SubElementBaseConfig;
import com.ntmcursed.controlpanel.instruments.AddonInstrumentModels;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.render.LeafiaBrush;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.nio.DoubleBuffer;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

public class MeterVertical extends Control {

	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	private static final ResourceLocation[] guiRls = new ResourceLocation[7];
	private static final ResourceLocation failsafeRl = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/meter_vertical_0.png");

	static {
		for (int i = -3; i <= 3; i++) {
			guiRls[i + 3] = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/meter_vertical_" + i + ".png");
		}
	}

	@SideOnly(Side.CLIENT)
	static DoubleBuffer dbuf;

	int needleOffset = 0;
	float max = 1;
	float min = -1;
	int divisions = 20;
	int subdivisions = 3;
	int decimals = 1;
	boolean clamp = false;
	float curAngle = 0;

	public MeterVertical(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("value", new DataValueFloat(0));
		configMap.put("needleOffset", new DataValueFloat(needleOffset));
		configMap.put("minValue", new DataValueFloat(min));
		configMap.put("maxValue", new DataValueFloat(max));
		configMap.put("decimals", new DataValueFloat(decimals));
		configMap.put("divisions", new DataValueFloat(divisions));
		configMap.put("subdivisions", new DataValueFloat(subdivisions));
		configMap.put("clamp", new DataValueFloat(0));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public SubElementBaseConfig getConfigSubElement(GuiControlEdit gui, Map<String, DataValue> configs) {
		return new MeterVerticalCSE(gui, configs);
	}

	@Override
	protected void onConfigMapChanged() {
		for (Entry<String, DataValue> entry : configMap.entrySet()) {
			switch (entry.getKey()) {
				case "needleOffset":
					needleOffset = MathHelper.clamp_int((int) entry.getValue().getNumber(), -3, 3);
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
				case "clamp":
					clamp = entry.getValue().getBoolean();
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
		return new float[] { 1.7F, 5F, 1.25F };
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return AddonInstrumentModels.meter_v;
	}

	@Override
	public void receiveEvent(ControlEvent evt) {
		if ("tick".equals(evt.name) && panel != null && panel.parent != null) {
			World world = panel.parent.getControlWorld();
			if (world != null && !world.isRemote) {
				float val = vars.get("value").getNumber();
				if (clamp) {
					if (min < max) val = Math.min(Math.max(val, min), max);
					else val = Math.min(Math.max(val, max), min);
				}
				float desiredAngle = -getAngleForRatio(ratio(min, max, val));
				float delta = desiredAngle - curAngle;
				float threshold = 2F;
				if (Math.abs(delta) <= threshold) {
					curAngle = desiredAngle;
				} else {
					float move = Math.max(Math.abs(delta / 2.5F), threshold) * Math.signum(delta);
					curAngle += move;
				}
				BlockPos pos = panel.parent.getControlPos();
				CCPMeterVerticalSyncPacket packet = new CCPMeterVerticalSyncPacket(pos, panel.controls.indexOf(this), curAngle);
				LeafiaCustomPacket.__start(packet).__sendToAllAround(world.provider.dimensionId, pos, 256);
			}
		}
		super.receiveEvent(evt);
	}

	public static class CCPMeterVerticalSyncPacket extends CCPSyncPacketBase {
		float value;

		public CCPMeterVerticalSyncPacket() {
		}

		public CCPMeterVerticalSyncPacket(BlockPos pos, int idx, float value) {
			super(pos, idx);
			this.value = value;
		}

		@Override
		public void encode(LeafiaBuf buf) {
			super.encode(buf);
			buf.writeFloat(value);
		}

		@Override
		@Nullable
		public Consumer<MessageContext> decode(LeafiaBuf buf) {
			final BlockPos targetPos = buf.readPos();
			final int targetIdx = buf.readShort();
			final float value = buf.readFloat();
			return new Consumer<MessageContext>() {
				@Override
				public void accept(MessageContext ctx) {
					Control instrument = resolveControl(targetPos, targetIdx);
					if (instrument instanceof MeterVertical) {
						((MeterVertical) instrument).curAngle = value;
					}
				}
			};
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		if (dbuf == null) {
			dbuf = GLAllocation.createDirectByteBuffer(16 * 4).asDoubleBuffer();
		}
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		HFRWavefrontObjectVBO mdl = (HFRWavefrontObjectVBO) getModel();
		texmg.bindTexture(SOLID);
		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0F, posY);
		boolean uni = font.getUnicodeFlag();
		font.setUnicodeFlag(false);
		{
			GL11.glColor4f(0.1F, 0.1F, 0.1F, 1.0F);
			mdl.renderPart("Base");
			{
				GL11.glEnable(GL11.GL_CLIP_PLANE0);
				dbuf.put(new double[] { 0, 1, 0, 0 });
				dbuf.rewind();
				GL11.glClipPlane(GL11.GL_CLIP_PLANE0, dbuf);
			}
			GL11.glColor4f(1F, 1F, 1F, 1F);

			GL11.glTranslated(0, -1.75, 0);
			GL11.glRotatef(-needleOffset * (360F / 32F), 1F, 0F, 0F);
			GL11.glTranslated(0, 1.75, 0);
			mdl.renderPart("Needle");

			GL11.glTranslated(0, -1.75, 0);
			GL11.glRotatef(curAngle, 1F, 0F, 0F);
			GL11.glTranslated(0, 1.75, 0);
			mdl.renderPart("Meter");

			LeafiaBrush brush = LeafiaBrush.instance;
			for (int i0 = 0; i0 <= divisions; i0++) {
				float i = i0 / (float) divisions;
				GL11.glPushMatrix();
				GL11.glTranslated(0, -1.75, 0);
				GL11.glRotatef(getAngleForRatio(i), 1F, 0F, 0F);
				texmg.bindTexture(SOLID);
				GL11.glColor4f(0F, 0F, 0F, 1.0F);
				int offset = 5;
				int startX = 26 - offset + 1;
				int endX = 18 - offset - 3;
				if (subdivisions > 0 && i0 < divisions) {
					for (int j = 1; j <= subdivisions; j++) {
						GL11.glPushMatrix();
						int endX2 = 22 - offset - 3;
						float increment = 1F / divisions / (subdivisions + 1);
						GL11.glRotatef(getAngleForRatio(increment * j + 0.5F), 1F, 0F, 0F);
						GL11.glTranslated(0, 2.9, 0);
						GL11.glRotatef(90F, 1F, 0F, 0F);
						GL11.glScalef(0.025F, 0.025F, 0.025F);
						GL11.glTranslated(0, -0.5, 0);
						brush.startDrawingQuads();
						brush.addVertexWithUV(endX2, 1, 0, 0, 1);
						brush.addVertexWithUV(startX, 1, 0, 1, 1);
						brush.addVertexWithUV(startX, 0, 0, 1, 0);
						brush.addVertexWithUV(endX2, 0, 0, 0, 0);
						brush.draw();
						GL11.glPopMatrix();
					}
				}
				GL11.glTranslated(0, 2.9, 0);
				{
					GL11.glRotatef(90F, 1F, 0F, 0F);
					GL11.glScalef(0.025F, 0.025F, 0.025F);
					GL11.glTranslated(0, -0.5, 0);

					brush.startDrawingQuads();
					brush.addVertexWithUV(endX, 1, 0, 0, 1);
					brush.addVertexWithUV(startX, 1, 0, 1, 1);
					brush.addVertexWithUV(startX, 0, 0, 1, 0);
					brush.addVertexWithUV(endX, 0, 0, 0, 0);
					brush.draw();

					String s = String.format("%01." + decimals + "f", lerp(min, max, i));
					font.drawString(s, 15 - 3 - font.getStringWidth(s), -7 / 2, 0);
				}
				GL11.glPopMatrix();
			}
		}
		font.setUnicodeFlag(uni);
		GL11.glDisable(GL11.GL_CLIP_PLANE0);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GL11.glPopMatrix();
		GL11.glShadeModel(GL11.GL_FLAT);
	}

	float getAngleForRatio(float ratio) {
		ratio -= 0.5F;
		return -360F / (divisions + 1F) * ratio * divisions;
	}

	static float lerp(float a, float b, float t) {
		return a + (b - a) * t;
	}

	static float ratio(float a, float b, float t) {
		float delta = b - a;
		if (delta == 0) return 0.5F;
		return (t - a) / delta;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		if (needleOffset >= -3 && needleOffset <= 3) {
			return guiRls[needleOffset + 3];
		}
		return failsafeRl;
	}

	@Override
	public Control newControl(ControlPanel controlPanel) {
		return new MeterVertical(name, registryName, controlPanel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> list) {
	}
}
