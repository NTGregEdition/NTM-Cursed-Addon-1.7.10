package com.ntmcursed.contents.worldgen.biomes.artificial;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.worldgen.biomes.artificial.DigammaCrater.NullEntity;
import com.ntmcursed.transformer.LeafiaGls;
import com.ntmcursed.transformer.LeafiaGls.DestFactor;
import com.ntmcursed.transformer.LeafiaGls.SourceFactor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

/**
 * Client-only renderer for {@link NullEntity}, drawing fullbright eyes and flickering body alpha.
 */
@SideOnly(Side.CLIENT)
public class NullRender extends RenderBiped {
	public static final ResourceLocation TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/omfgitsnullminecraft.png");
	public static final ResourceLocation EYES = new ResourceLocation(CursedAddon.MODID, "textures/omfgitsnullminecraft_e.png");
	private boolean renderOnlyEyes = false;

	public NullRender() {
		super(new ModelBiped(), 0.0F);
	}

	@Override
	protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (player == null || entity == null || entity.worldObj == null) {
			super.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
			return;
		}
		LeafiaGls.pushMatrix();
		double dist = Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ)
			.distanceTo(Vec3.createVectorHelper(player.posX, player.posY, player.posZ));
		float brightness = (float) Math.min(Math.pow((dist - 20.0D) / 20.0D, 2.0D), 1.0D);
		LeafiaGls.translate(
			entity.worldObj.rand.nextGaussian() * 0.05D * (1.0F - brightness),
			entity.worldObj.rand.nextGaussian() * 0.05D * (1.0F - brightness),
			entity.worldObj.rand.nextGaussian() * 0.05D * (1.0F - brightness)
		);

		renderOnlyEyes = true;
		int light = entity.getBrightnessForRender(0.0F);
		int lx = light & 0xFFFF;
		int ly = (light >>> 16) & 0xFFFF;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		LeafiaGls.disableLighting();
		LeafiaGls.color(1.0F, brightness, brightness);
		super.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);

		renderOnlyEyes = false;
		LeafiaGls.enableLighting();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) lx, (float) ly);
		boolean lastBlend = GL11.glIsEnabled(GL11.GL_BLEND);
		LeafiaGls.enableBlend();
		LeafiaGls.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F - entity.worldObj.rand.nextFloat() * 0.95F * (brightness * 0.75F + 0.25F));
		super.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
		if (!lastBlend) {
			LeafiaGls.disableBlend();
		}
		LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
		LeafiaGls.popMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityLiving entity) {
		return renderOnlyEyes ? EYES : TEXTURE;
	}
}
