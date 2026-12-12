package com.ntmcursed.hooks.wave4;

import com.hbm.main.ResourceManager;
import com.hbm.particle.ParticleCoolingTower;
import com.hbm.render.util.EnumSymbol;
import com.hbm.render.util.RenderInfoSystem.InfoEntry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacketEncoder;
import com.ntmcursed.eventbuses.LeafiaClientListener.Digamma;
import com.ntmcursed.hooks.EarlyMixinHooks;
import com.ntmcursed.init.LeafiaKeybinds;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.math.LeafiaColor;
import com.ntmcursed.interfaces.wave4.IMixinItemLaserDetonator.RequestLaserPointPacket;
import com.ntmcursed.passive.Wind;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Client-only static helpers called by Wave 4F client mixins.
 */
@SideOnly(Side.CLIENT)
public final class Wave4ClientHooks {

	private static final ResourceLocation DIAMOND_NUMBERS_TEX = new ResourceLocation(CursedAddon.MODID, "textures/numbers.png");
	private static boolean loggedMissingLaserPacket = false;

	private Wave4ClientHooks() {
	}

	public static MusicTicker.MusicType getDigammaSilenceMusicType() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc != null && mc.theWorld != null && mc.thePlayer != null && Digamma.silence != null) {
			int px = MathHelper.floor_double(mc.thePlayer.posX);
			int pz = MathHelper.floor_double(mc.thePlayer.posZ);
			if (EarlyMixinHooks.isDigammaBiome(mc.theWorld.getBiomeGenForCoords(px, pz))) {
				return Digamma.silence;
			}
		}
		return null;
	}

	public static int transformSellafieldColor(int rgb, double temperature) {
		LeafiaColor col = new LeafiaColor(rgb);
		double delta = col.green - col.blue;
		LeafiaColor shifted = new LeafiaColor(
				col.green,
				col.blue + delta * Math.pow(temperature, 0.75D) * 0.65D,
				col.blue
		);
		return shifted.toInARGB();
	}

	public static float getLaserDetonatorADS() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc != null && mc.thePlayer != null && mc.thePlayer.isSneaking()) {
			return 0.3F;
		}
		return 1.0F;
	}

	public static boolean isLaserKeyDown() {
		try {
			return LeafiaKeybinds.Local.laserKey != null && LeafiaKeybinds.Local.laserKey.getIsKeyPressed();
		} catch (Throwable ignored) {
			return false;
		}
	}

	public static boolean pollLaserDetonator(boolean lastKeyDown) {
		if (isLaserKeyDown()) {
			if (!lastKeyDown) {
				sendLaserPointPacket();
			}
			return true;
		}
		return false;
	}

	public static void sendLaserPointPacket() {
		try {
			LeafiaCustomPacketEncoder pkt = new RequestLaserPointPacket();
			LeafiaCustomPacket.__start(pkt).__sendToServer();
		} catch (LeafiaDevFlaw e) {
			if (!loggedMissingLaserPacket) {
				loggedMissingLaserPacket = true;
				LogManager.getLogger(CursedAddon.MODID).warn("[ntmcursed] RequestLaserPointPacket is not registered in LeafiaCustomPacket.CustomPacketType", e);
			}
		}
	}

	public static void renderLaserDetonator(ItemRenderType type) {
		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		Minecraft mc = Minecraft.getMinecraft();
		mc.renderEngine.bindTexture(ResourceManager.detonator_laser_tex);

		EntityPlayer player = mc.thePlayer;
		boolean ads = player != null && player.isSneaking();

		if (type == ItemRenderType.EQUIPPED) {
			double scale = 0.25D;
			GL11.glScaled(scale, scale, scale);
			GL11.glRotatef(80.0F, 0.0F, 1.0F, 0.0F);
			GL11.glRotatef(-20.0F, 1.0F, 0.0F, 0.0F);
			GL11.glTranslatef(1.0F, 0.5F, 3.0F);
		} else if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			double scale = 0.125D;
			if (ads) {
				// First-person ADS center alignment adapted for 1.7.10 equipped-first-person frame.
				GL11.glScaled(-scale, -scale, -scale);
				GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
				GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
				GL11.glTranslatef(-0.5625F, -1.65F, 2.25F);
			} else {
				GL11.glScaled(-scale, -scale, -scale);
				GL11.glRotatef(85.0F, 0.0F, 1.0F, 0.0F);
				GL11.glRotatef(145.0F, 1.0F, 0.0F, 0.0F);
				GL11.glTranslatef(-0.5F, -1.0F, 6.5F);
			}
		} else if (type == ItemRenderType.ENTITY) {
			double scale = 0.25D;
			GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
			GL11.glScaled(scale, scale, scale);
		} else if (type == ItemRenderType.INVENTORY) {
			GL11.glEnable(GL11.GL_LIGHTING);
			double scale = 3.5D;
			GL11.glScaled(scale, scale, -scale);
			GL11.glTranslatef(1.5F, 2.75F, 0.0F);
			GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
			GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
			GL11.glRotatef(-45.0F, 1.0F, 0.0F, 0.0F);
		}

		ResourceManager.detonator_laser.renderPart("Main");

		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_LIGHTING_BIT);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glDisable(GL11.GL_TEXTURE_2D);

		GL11.glColor3f(1.0F, 0.0F, 0.0F);
		ResourceManager.detonator_laser.renderPart("Lights");
		GL11.glColor3f(1.0F, 1.0F, 1.0F);

		GL11.glPushMatrix();
		float px = 0.0625F;
		GL11.glTranslatef(0.5626F, px * 18.0F, -px * 14.0F);

		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(GL11.GL_QUADS);
		int sub = 32;
		double width = px * 8.0F;
		double len = width / sub;
		double time = System.currentTimeMillis() / -100.0D;
		double amplitude = 0.075D;
		tessellator.setColorOpaque_I(0xFFFF00);

		for (int i = 0; i < sub; i++) {
			double h0 = Math.sin(i * 0.5D + time) * amplitude;
			double h1 = Math.sin((i + 1) * 0.5D + time) * amplitude;
			tessellator.addVertex(0.0D, -px * 0.25D + h1, len * (i + 1));
			tessellator.addVertex(0.0D, px * 0.25D + h1, len * (i + 1));
			tessellator.addVertex(0.0D, px * 0.25D + h0, len * i);
			tessellator.addVertex(0.0D, -px * 0.25D + h0, len * i);
		}
		tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
		tessellator.draw();
		GL11.glPopMatrix();

		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glPushMatrix();
		Random rand = new Random(System.currentTimeMillis() / 500L);
		FontRenderer font = mc.fontRenderer;
		float f3 = 0.01F;
		GL11.glTranslatef(0.5625F, 1.3125F, 0.875F);
		GL11.glScalef(f3, -f3, f3);
		GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
		GL11.glNormal3f(0.0F, 0.0F, -1.0F * f3);
		GL11.glTranslatef(3.0F, -2.0F, 0.2F);

		for (int i = 0; i < 3; i++) {
			String s = (rand.nextInt(900000) + 100000) + "";
			font.drawString(s, 0, 0, 0xFF0000);
			GL11.glTranslatef(0.0F, 12.5F, 0.0F);
		}
		GL11.glPopMatrix();

		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glPopAttrib();
		GL11.glPopMatrix();

		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glPopMatrix();
	}

	private static void drawDiamondNumber(float oX, float oY, float s, int value, ResourceLocation baseTexture) {
		float p = 1.0F / 64.0F;
		float width = 11.2F * s;
		float height = 14.0F * s;
		Tessellator tes = Tessellator.instance;

		Minecraft.getMinecraft().renderEngine.bindTexture(DIAMOND_NUMBERS_TEX);
		GL11.glColor3f(0.0F, 0.0F, 0.0F);

		int length = value > 0 ? (int) Math.log10(value) + 1 : 1;
		float startOffset = width * (length - 1);
		for (int i = 0; i < length; i++) {
			int v = (value / (int) Math.pow(10.0D, i)) % 10;
			int x = v * 5;
			int y = 0;
			float localOffset = -startOffset + i * width * 2.0F;
			tes.startDrawingQuads();
			tes.addVertexWithUV(0.002D, height + oY, -width + oX + localOffset, (x + 4) * p, y * p);
			tes.addVertexWithUV(0.002D, height + oY, width + oX + localOffset, x * p, y * p);
			tes.addVertexWithUV(0.002D, -height + oY, width + oX + localOffset, x * p, (y + 5) * p);
			tes.addVertexWithUV(0.002D, -height + oY, -width + oX + localOffset, (x + 4) * p, (y + 5) * p);
			tes.draw();
		}

		GL11.glColor3f(1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().renderEngine.bindTexture(baseTexture);
	}

	public static void prontDiamond(int poison, int flammability, int reactivity, EnumSymbol symbol, ResourceLocation texture) {
		GL11.glPushMatrix();
		Minecraft.getMinecraft().renderEngine.bindTexture(texture);

		float p = 1.0F / 256.0F;
		float s = 1.0F / 139.0F;
		Tessellator tes = Tessellator.instance;
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(770, 771, 1, 0);

		tes.startDrawingQuads();
		tes.addVertexWithUV(0.0D, 0.5D, -0.5D, p * 144.0F, p * 45.0F);
		tes.addVertexWithUV(0.0D, 0.5D, 0.5D, p * 5.0F, p * 45.0F);
		tes.addVertexWithUV(0.0D, -0.5D, 0.5D, p * 5.0F, p * 184.0F);
		tes.addVertexWithUV(0.0D, -0.5D, -0.5D, p * 144.0F, p * 184.0F);
		tes.draw();

		if (poison >= 0) {
			drawDiamondNumber(33.0F * s, 0.0F, s, poison, texture);
		}
		if (flammability >= 0) {
			drawDiamondNumber(0.0F, 33.0F * s, s, flammability, texture);
		}
		if (reactivity >= 0) {
			drawDiamondNumber(-33.0F * s, 0.0F, s, reactivity, texture);
		}

		float symSize = 59.0F / 2.0F * s;
		if (symbol != null && symbol != EnumSymbol.NONE) {
			float oY = -33.0F * s;
			int x = symbol.x;
			int y = symbol.y;
			tes.startDrawingQuads();
			tes.addVertexWithUV(0.002D, symSize + oY, -symSize, (x + 59) * p, y * p);
			tes.addVertexWithUV(0.002D, symSize + oY, symSize, x * p, y * p);
			tes.addVertexWithUV(0.002D, -symSize + oY, symSize, x * p, (y + 59) * p);
			tes.addVertexWithUV(0.002D, -symSize + oY, -symSize, (x + 59) * p, (y + 59) * p);
			tes.draw();
		}

		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}

	public static void sortInfoEntriesById(Map<Integer, InfoEntry> messages, List<InfoEntry> entries) {
		if (messages == null || entries == null) {
			return;
		}
		entries.clear();
		List<Map.Entry<Integer, InfoEntry>> sortedList = new ArrayList<Map.Entry<Integer, InfoEntry>>(messages.entrySet());
		Collections.sort(sortedList, new Comparator<Map.Entry<Integer, InfoEntry>>() {
			@Override
			public int compare(Map.Entry<Integer, InfoEntry> a, Map.Entry<Integer, InfoEntry> b) {
				return Integer.compare(a.getKey().intValue(), b.getKey().intValue());
			}
		});
		for (int i = 0; i < sortedList.size(); i++) {
			entries.add(sortedList.get(i).getValue());
		}
	}

	public static void applyCoolingTowerWind(ParticleCoolingTower particle) {
		if (particle == null || particle.worldObj == null || particle.worldObj.provider == null) {
			return;
		}
		Double multObj = Wind.dimensionWindMultiplier.get(Integer.valueOf(particle.worldObj.provider.dimensionId));
		double multiplier = multObj != null ? multObj.doubleValue() : 0.0D;
		if (multiplier > 0.0D) {
			double acceleration = 0.0025D * Math.pow(Wind.power / 100.0D, 0.65D) * multiplier;
			particle.motionZ += Math.cos((Wind.angle / 180.0D) * Math.PI) * acceleration;
			particle.motionX -= Math.sin((Wind.angle / 180.0D) * Math.PI) * acceleration;
		}
	}
}
