package com.ntmcursed.contents.effects.folkvangr.visual;

import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.interfaces.bombs.IMixinEntityCloudFleija;
import com.ntmcursed.llib.technical.LeafiaEase;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class LCERenderCloudFleija extends Render {
	private static final ResourceLocation BLAST_TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/solid_emissive.png");
	private static HFRWavefrontObject cloudFleijaModel;

	public static HFRWavefrontObject getSphereModel() {
		if (cloudFleijaModel == null) {
			cloudFleijaModel = new HFRWavefrontObject(new ResourceLocation("hbm", "models/Sphere.obj"));
		}
		return cloudFleijaModel;
	}

	public float scale = 0.0F;
	public float ring = 0.0F;
	private final LeafiaEase shrinkEase = new LeafiaEase(LeafiaEase.Ease.EXPO, LeafiaEase.Direction.I);
	private float lastTicks = 0.0F;

	public LCERenderCloudFleija() {
		this.scale = 0.0F;
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
		if (!(entity instanceof EntityCloudFleija)) return;
		EntityCloudFleija cloud = (EntityCloudFleija) entity;
		IMixinEntityCloudFleija mixin = (IMixinEntityCloudFleija) cloud;

		GL11.glPushMatrix();
		GL11.glTranslatef((float) x, (float) y, (float) z);
		LeafiaGls.disableLighting();
		LeafiaGls.enableCull();

		float s = cloud.scale + partialTicks * mixin.getTickrate();
		GL11.glScalef(s, s, s);

		boolean prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
		boolean prevCull = GL11.glIsEnabled(GL11.GL_CULL_FACE);

		bindTexture(BLAST_TEXTURE);
		LeafiaGls.enableBlend();
		LeafiaGls.disableCull();
		LeafiaGls.blendFunc(LeafiaGls.SourceFactor.SRC_ALPHA, LeafiaGls.DestFactor.ONE_MINUS_SRC_ALPHA);

		float alpha = 1.0F;
		if (mixin.isFinished()) {
			LeafiaGls.pushMatrix();
			float s3 = (float) shrinkEase.get((cloud.ticksExisted + partialTicks - lastTicks) / (10.0D + Math.pow(cloud.getMaxAge(), 0.5D)), 1.0D, 0.0D, true);
			double lerpT = MathHelper.clamp_double((cloud.ticksExisted + partialTicks - lastTicks) / 20.0D, 0.0D, 1.0D);
			double lerpAlpha = 1.0D - lerpT;
			alpha = (float) (lerpAlpha * lerpAlpha);
			LeafiaGls.color(
				(float) (Math.pow(0.20D, 1.0D - Math.pow(alpha, 2.0D) * 0.75D) * Math.pow(alpha, 2.0D)),
				(float) (Math.pow(0.92D, 1.0D - Math.pow(alpha, 2.0D) * 0.75D) * Math.pow(alpha, 2.0D)),
				(float) (Math.pow(0.83D, 1.0D - Math.pow(alpha, 2.0D) * 0.75D) * Math.pow(alpha, 2.0D))
			);
			GL11.glScalef(s3, s3, s3);
			getSphereModel().renderAll();
			LeafiaGls.popMatrix();
		} else {
			lastTicks = cloud.ticksExisted + partialTicks;
			LeafiaGls.color((float) Math.pow(0.20D, 0.25D), (float) Math.pow(0.92D, 0.25D), (float) Math.pow(0.83D, 0.25D));
			getSphereModel().renderAll();
		}

		LeafiaGls.blendFunc(LeafiaGls.SourceFactor.SRC_ALPHA, LeafiaGls.DestFactor.ONE);
		for (int i = 1; i <= 3; i++) {
			LeafiaGls.color(0.20F, 0.92F, 0.83F, (float) Math.pow(1.0F - i / 3.0F, 1.5D) * alpha);
			float s2 = 1.0F + i * 0.1F;
			GL11.glScalef(s2, s2, s2);
			getSphereModel().renderAll();
			GL11.glScalef(1.0F / s2, 1.0F / s2, 1.0F / s2);
		}
		if (alpha >= 1.0F) {
			GL11.glScalef(-1.0F, -1.0F, -1.0F);
			LeafiaGls.color((float) Math.pow(0.20D, 0.5D), (float) Math.pow(0.92D, 0.5D), (float) Math.pow(0.83D, 0.5D));
			GL11.glScalef(-1.0F, -1.0F, -1.0F);
			getSphereModel().renderAll();
		}
		if (mixin.getIsAntischrab()) {
			LeafiaGls.blendFunc(LeafiaGls.SourceFactor.SRC_ALPHA, LeafiaGls.DestFactor.ONE);
			float t = cloud.ticksExisted + partialTicks;
			float antiAlpha = (float) Math.pow(1.0D - MathHelper.clamp_double((t - 5.0D) / 20.0D, 0.0D, 1.0D), 2.0D);
			LeafiaGls.color(1.0F, 0.149F, 0.0F, antiAlpha);
			GL11.glScalef(4.0F, 4.0F, 4.0F);
			GL11.glScalef(-1.0F, -1.0F, -1.0F);
			getSphereModel().renderAll();
			GL11.glScalef(-1.0F, -1.0F, -1.0F);
			GL11.glScalef(0.25F, 0.25F, 0.25F);
		}

		LeafiaGls.disableBlend();
		LeafiaGls.enableTexture2D();
		if (!prevBlend) LeafiaGls.disableBlend();
		if (prevCull) LeafiaGls.enableCull();

		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		LeafiaGls.enableLighting();
		GL11.glPopMatrix();
	}

	@Override
	public void doRenderShadowAndFire(Entity entityIn, double x, double y, double z, float yaw, float partialTicks) {
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return BLAST_TEXTURE;
	}
}
