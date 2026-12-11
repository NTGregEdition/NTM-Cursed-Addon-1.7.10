package com.ntmcursed.contents.effects.torex;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.client.fx.CursedFxClient;
import com.ntmcursed.contents.effects.torex.LCETorex.Cloudlet;
import com.ntmcursed.contents.effects.torex.LCETorex.TorexType;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.llib.technical.LeafiaEase;
import com.ntmcursed.llib.technical.LeafiaEase.Direction;
import com.ntmcursed.llib.technical.LeafiaEase.Ease;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.net.FxPacket;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;

@SideOnly(Side.CLIENT)
public class LCETorexRender extends Render {

	private static final ResourceLocation CLOUDLET = new ResourceLocation("hbm:textures/particle/particle_base.png");
	private static final ResourceLocation FLARE = new ResourceLocation("hbm:textures/particle/flare.png");
	private static final ResourceLocation SOLID_E = new ResourceLocation(CursedAddon.MODID, "textures/solid_emissive.png");

	public static final int flashBaseDuration = 15;
	public static final int flareBaseDuration = 600;

	public LCETorexRender() {
	}

	@Override
	public void doRender(Entity entityIn, double x, double y, double z, float entityYaw, float partialTicks) {
		if (!(entityIn instanceof LCETorex)) return;
		LCETorex cloud = (LCETorex) entityIn;
		if (!cloud.isValid()) return;

		float scale = (float) cloud.getScale();
		float flashDuration = scale * flashBaseDuration;
		float flareDuration = scale * flareBaseDuration;

		EntityLivingBase view = Minecraft.getMinecraft().renderViewEntity;
		if (view != null) {
			double d3 = view.lastTickPosX + (view.posX - view.lastTickPosX) * (double) partialTicks;
			double d4 = view.lastTickPosY + (view.posY - view.lastTickPosY) * (double) partialTicks;
			double d5 = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * (double) partialTicks;
			x = cloud.initPosX - d3;
			y = cloud.initPosY - d4;
			z = cloud.initPosZ - d5;
		}

		doScreenShake(cloud, x, y, z, scale * 100.0F);

		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);

		boolean fog = GL11.glIsEnabled(GL11.GL_FOG);
		if (fog) {
			GL11.glDisable(GL11.GL_FOG);
		}

		cloudletWrapper(cloud, partialTicks);

		if (cloud.ticksExisted < flareDuration + 1) {
			flareWrapper(cloud, partialTicks, flareDuration);
		}

		flashWrapper(cloud, partialTicks, flashDuration);

		if (fog) {
			GL11.glEnable(GL11.GL_FOG);
		}

		GL11.glPopMatrix();
	}

	private static void enqueueShake(double x, double y, double z, String[] args) {
		FxPacket fx = new FxPacket(FxPacket.SHAKE, x, y, z);
		fx.args = args;
		CursedFxClient.enqueue(fx);
	}

	private void doScreenShake(LCETorex cloud, double x, double y, double z, float amplitude) {
		if (cloud.ticksExisted > 300) return;
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (player == null) return;

		double dist = player.getDistanceToEntity(cloud);
		double shockwaveDistance = dist - cloud.ticksExisted * 1.5D * LCETorex.animationSpeedShk + cloud.getScale() * flashBaseDuration * 6.0D * LCETorex.animationSpeedShk;
		if (shockwaveDistance > 10.0D) return;

		if (!cloud.reachedPlayer && cloud.sound) {
			cloud.reachedPlayer = true;
			if (amplitude > 48.0F) {
				String sound = CursedSoundNames.NUKE;
				if (amplitude > 128.0F) {
					if (dist <= 100.0D + Math.pow(amplitude, 0.95D)) {
						sound = CursedSoundNames.NUKE_NEAR;
					} else if (dist > 300.0D + amplitude + Math.pow(amplitude, 0.8D) * 2.0D) {
						sound = CursedSoundNames.NUKE_FAR;
					}
				} else {
					sound = CursedSoundNames.NUKE_SMOL;
				}
				cloud.worldObj.playSound(cloud.initPosX, cloud.initPosY, cloud.initPosZ, sound, amplitude * 15.0F, 0.8F + cloud.worldObj.rand.nextFloat() * 0.2F, false);
				enqueueShake(cloud.initPosX, cloud.initPosY, cloud.initPosZ, new String[]{
					"type=simple",
					"duration=" + (8.0F * (amplitude / 100.0F)),
					"range=" + (amplitude * 12.0F),
					"intensity=24",
					"curve=0.5"
				});
				enqueueShake(cloud.initPosX, cloud.initPosY, cloud.initPosZ, new String[]{
					"type=smooth",
					"duration=" + (15.0F * (amplitude / 100.0F)),
					"range=" + (amplitude * 5.0F),
					"intensity=12",
					"curve=1.8",
					"speed=8"
				});
				enqueueShake(cloud.initPosX, cloud.initPosY, cloud.initPosZ, new String[]{
					"type=smooth",
					"duration=" + (30.0F * (amplitude / 100.0F)),
					"range=" + (amplitude * 4.0F),
					"intensity=2",
					"curve=1.5",
					"speed=3.5"
				});
				enqueueShake(cloud.initPosX, cloud.initPosY, cloud.initPosZ, new String[]{
					"type=smooth",
					"duration=" + (60.0F * (amplitude / 100.0F)),
					"range=" + (amplitude * 4.0F),
					"intensity=0.5",
					"curve=0.5",
					"speed=2"
				});
			} else {
				cloud.worldObj.playSound(cloud.initPosX, cloud.initPosY, cloud.initPosZ, CursedSoundNames.MUKE_EXPLOSION, 15.0F, 1.0F, false);
			}

			Vec3 force = LeafiaUtil.getKnockback(
				Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ),
				Vec3.createVectorHelper(cloud.initPosX, cloud.initPosY, cloud.initPosZ),
				amplitude
			);
			player.motionX += force.xCoord;
			player.motionY += force.yCoord;
			player.motionZ += force.zCoord;
		}
		if (shockwaveDistance < 0.0D) return;

		int duration = (int) (amplitude * Math.min(1.0D, (amplitude * amplitude) / Math.max(1.0D, dist * dist)));
		int swingTimer = duration << 1;
		cloud.worldObj.playSound(cloud.initPosX, cloud.initPosY, cloud.initPosZ, "ambient.weather.thunder", amplitude * 10.0F, 0.8F + cloud.worldObj.rand.nextFloat() * 0.2F, false);

		if ("Vic4Games".equals(player.getDisplayName())) {
			player.hurtTime = swingTimer << 1;
			player.maxHurtTime = duration << 1;
		} else {
			player.hurtTime = swingTimer;
			player.maxHurtTime = duration;
		}
		player.attackedAtYaw = 0.0F;
	}

	private final Comparator<Cloudlet> cloudSorter = new Comparator<Cloudlet>() {
		@Override
		public int compare(Cloudlet first, Cloudlet second) {
			EntityPlayer player = Minecraft.getMinecraft().thePlayer;
			if (player == null) return 0;
			double dist1 = player.getDistanceSq(first.initPosX, first.initPosY, first.initPosZ);
			double dist2 = player.getDistanceSq(second.initPosX, second.initPosY, second.initPosZ);
			return dist1 > dist2 ? -1 : (dist1 == dist2 ? 0 : 1);
		}
	};

	private void cloudletWrapper(LCETorex cloud, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDepthMask(false);
		RenderHelper.disableStandardItemLighting();

		bindTexture(CLOUDLET);

		Tessellator tess = Tessellator.instance;
		ArrayList<Cloudlet> cloudlets = new ArrayList<>(cloud.cloudlets);
		Collections.sort(cloudlets, cloudSorter);

		for (Cloudlet cl : cloudlets) {
			if (cl.type != TorexType.CONDENSATION) {
				Vec3 vec = cl.getInterpPos(partialTicks);

				LeafiaGls.blendFunc(LeafiaGls.SourceFactor.SRC_ALPHA, LeafiaGls.DestFactor.ONE);
				tess.startDrawingQuads();
				tessellateCloudlet(tess, 0.0F, vec.xCoord - cloud.initPosX, vec.yCoord - cloud.initPosY, vec.zCoord - cloud.initPosZ, cl, partialTicks, true);
				tess.draw();

				LeafiaGls.tryBlendFuncSeparate(LeafiaGls.SourceFactor.SRC_ALPHA, LeafiaGls.DestFactor.ONE_MINUS_SRC_ALPHA, LeafiaGls.SourceFactor.ONE, LeafiaGls.DestFactor.ZERO);
				tess.startDrawingQuads();
				tessellateCloudlet(tess, 0.35F, vec.xCoord - cloud.initPosX, vec.yCoord - cloud.initPosY, vec.zCoord - cloud.initPosZ, cl, partialTicks, false);
				tess.draw();
			}
		}

		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		RenderHelper.enableStandardItemLighting();
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}

	private void flareWrapper(LCETorex cloud, float partialTicks, float flareDuration) {
		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDepthMask(false);
		RenderHelper.disableStandardItemLighting();

		bindTexture(FLARE);

		Tessellator tess = Tessellator.instance;
		tess.startDrawingQuads();

		double age = Math.min(cloud.ticksExisted + partialTicks, flareDuration);
		float alpha = flareDuration > 0.0F ? (float) Math.min(1.0D, (flareDuration - age) / flareDuration) : 0.0F;

		Random rand = new Random(cloud.getEntityId());
		for (int i = 0; i < 3; i++) {
			float x = (float) (rand.nextGaussian() * 0.5F * cloud.rollerSize);
			float y = (float) (rand.nextGaussian() * 0.5F * cloud.rollerSize);
			float z = (float) (rand.nextGaussian() * 0.5F * cloud.rollerSize);
			tessellateFlare(tess, x, y + cloud.coreHeight, z, (float) (10.0D * cloud.rollerSize), alpha);
		}

		tess.draw();

		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		RenderHelper.enableStandardItemLighting();
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopMatrix();
	}

	private void tessellateCloudlet(Tessellator tess, float minBrightness, double posX, double posY, double posZ, Cloudlet cloud, float partialTicks, boolean additive) {
		float a = cloud.getAlpha();
		float scale = cloud.getScale();

		float f1 = ActiveRenderInfo.rotationX;
		float f2 = ActiveRenderInfo.rotationZ;
		float f3 = ActiveRenderInfo.rotationYZ;
		float f4 = ActiveRenderInfo.rotationXY;
		float f5 = ActiveRenderInfo.rotationXZ;

		float brightness = cloud.type == TorexType.CONDENSATION ? 0.9F : 0.75F * cloud.colorMod;
		Vec3 color = cloud.getInterpColor(partialTicks);
		float r = Math.max(minBrightness, (float) color.xCoord * brightness);
		float g = Math.max(minBrightness, (float) color.yCoord * brightness);
		float b = Math.max(minBrightness, (float) color.zCoord * brightness);

		int br = (int) Math.max(48.0D, Math.min((r + g + b) / 3.0D, 1.0D) * 240.0D);
		r = Math.min(1.0F, r);
		g = Math.min(1.0F, g);
		b = Math.min(1.0F, b);

		if (additive) {
			r = Math.max(r * 1.2F - 0.2F, 0.0F);
			g = Math.max(g * 1.2F - 0.2F, 0.0F);
			b = Math.max(b * 1.2F - 0.2F, 0.0F);
		} else {
			float br2 = ((r + g + b) / 3.0F - 0.25F) * 1.5F;
			a *= Math.max(0.0F, 1.0F - Math.max(br2, 0.0F));
		}

		tess.setBrightness((br << 16) | br);
		tess.setColorRGBA_F(r, g, b, a);
		tess.addVertexWithUV(posX - f1 * scale - f3 * scale, posY - f5 * scale, posZ - f2 * scale - f4 * scale, 1.0D, 1.0D);
		tess.addVertexWithUV(posX - f1 * scale + f3 * scale, posY + f5 * scale, posZ - f2 * scale + f4 * scale, 1.0D, 0.0D);
		tess.addVertexWithUV(posX + f1 * scale + f3 * scale, posY + f5 * scale, posZ + f2 * scale + f4 * scale, 0.0D, 0.0D);
		tess.addVertexWithUV(posX + f1 * scale - f3 * scale, posY - f5 * scale, posZ + f2 * scale - f4 * scale, 0.0D, 1.0D);
	}

	private void tessellateFlare(Tessellator tess, double posX, double posY, double posZ, float scale, float a) {
		float f1 = ActiveRenderInfo.rotationX;
		float f2 = ActiveRenderInfo.rotationZ;
		float f3 = ActiveRenderInfo.rotationYZ;
		float f4 = ActiveRenderInfo.rotationXY;
		float f5 = ActiveRenderInfo.rotationXZ;
		int br = (int) (a * 240.0F);

		tess.setBrightness((br << 16) | br);
		tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, a);
		tess.addVertexWithUV(posX - f1 * scale - f3 * scale, posY - f5 * scale, posZ - f2 * scale - f4 * scale, 1.0D, 1.0D);
		tess.addVertexWithUV(posX - f1 * scale + f3 * scale, posY + f5 * scale, posZ - f2 * scale + f4 * scale, 1.0D, 0.0D);
		tess.addVertexWithUV(posX + f1 * scale + f3 * scale, posY + f5 * scale, posZ + f2 * scale + f4 * scale, 0.0D, 0.0D);
		tess.addVertexWithUV(posX + f1 * scale - f3 * scale, posY - f5 * scale, posZ + f2 * scale - f4 * scale, 0.0D, 1.0D);
	}

	private void flashWrapper(LCETorex cloud, float interp, float flashDuration) {
		if (cloud.ticksExisted + interp > flashDuration * 12.0F / 2.0F) return;
		float scale = (float) cloud.getScale();
		double intensity = (cloud.ticksExisted + interp) / Math.max(0.01F, flashDuration) * 2.0D;

		LeafiaGls.alphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glPushMatrix();
		bindTexture(SOLID_E);
		if (intensity < 1.0D) {
			LeafiaEase ease = new LeafiaEase(Ease.QUAD, Direction.O);
			intensity = ease.get(intensity);
			renderFlash(scale * (float) intensity, 50.0D, cloud.coreHeight, 1.0D);
		} else {
			double size = Math.pow(Math.min(intensity, 20.0D), 0.5D);
			renderFlash(scale * (float) size, 50.0D, cloud.coreHeight, Math.max(1.0D - Math.pow((intensity - 1.0D) / 8.0D, 0.5D), 0.0D));
		}
		LeafiaGls.alphaFunc(GL11.GL_GREATER, 0.1F);
		GL11.glPopMatrix();
	}

	private void renderFlash(float scale, double intensity, double height, double alpha) {
		GL11.glScalef(0.2F, 0.2F, 0.2F);
		GL11.glTranslated(0.0D, height * 4.0D, 0.0D);

		Tessellator tessellator = Tessellator.instance;
		RenderHelper.disableStandardItemLighting();

		Random random = new Random(432L);
		LeafiaGls.disableTexture2D();
		GL11.glShadeModel(GL11.GL_SMOOTH);
		LeafiaGls.enableBlend();
		LeafiaGls.blendFunc(LeafiaGls.SourceFactor.SRC_ALPHA, LeafiaGls.DestFactor.ONE);
		LeafiaGls.disableAlpha();
		LeafiaGls.enableCull();
		LeafiaGls.depthMask(false);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

		GL11.glPushMatrix();
		for (int i = 0; i < 300; i++) {
			GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
			GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
			GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
			GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
			GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);

			float vert1 = (random.nextFloat() * 20.0F + 5.0F + 10.0F) * (float) (intensity * scale);
			float vert2 = (random.nextFloat() * 2.0F + 1.0F + 2.0F) * (float) (intensity * scale);

			tessellator.startDrawing(GL11.GL_TRIANGLE_FAN);
			tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, (float) alpha);
			tessellator.addVertex(0.0D, 0.0D, 0.0D);
			tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
			tessellator.addVertex(-0.866D * vert2, vert1, -0.5D * vert2);
			tessellator.addVertex(0.866D * vert2, vert1, -0.5D * vert2);
			tessellator.addVertex(0.0D, vert1, 1.0D * vert2);
			tessellator.addVertex(-0.866D * vert2, vert1, -0.5D * vert2);
			tessellator.draw();
		}
		GL11.glPopMatrix();

		LeafiaGls.depthMask(true);
		LeafiaGls.disableCull();
		LeafiaGls.disableBlend();
		GL11.glShadeModel(GL11.GL_FLAT);
		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		LeafiaGls.enableTexture2D();
		LeafiaGls.enableAlpha();
		RenderHelper.enableStandardItemLighting();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return null;
	}
}
