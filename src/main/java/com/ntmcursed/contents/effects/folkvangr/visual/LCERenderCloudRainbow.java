package com.ntmcursed.contents.effects.folkvangr.visual;

import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.interfaces.bombs.IMixinEntityCloudFleija;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class LCERenderCloudRainbow extends Render {
	private static final ResourceLocation BLAST_TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/solid_emissive.png");

	public float scale = 0.0F;
	public float ring = 0.0F;

	public LCERenderCloudRainbow() {
		this.scale = 0.0F;
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
		if (!(entity instanceof EntityCloudFleijaRainbow)) return;
		EntityCloudFleijaRainbow cloud = (EntityCloudFleijaRainbow) entity;
		IMixinEntityCloudFleija mixin = (IMixinEntityCloudFleija) cloud;

		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
		GL11.glTranslated(x, y, z);
		LeafiaGls.disableLighting();
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_TEXTURE_2D);

		float s = cloud.scale + partialTicks * mixin.getTickrate();
		GL11.glScalef(s, s, s);

		GL11.glColor3ub((byte) cloud.worldObj.rand.nextInt(0x100), (byte) cloud.worldObj.rand.nextInt(0x100), (byte) cloud.worldObj.rand.nextInt(0x100));

		GL11.glScalef(0.5F, 0.5F, 0.5F);
		LCERenderCloudFleija.getSphereModel().renderAll();
		GL11.glScalef(2.0F, 2.0F, 2.0F);

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

		for (float i = 0.6F; i <= 1.0F; i += 0.1F) {
			GL11.glColor3ub((byte) cloud.worldObj.rand.nextInt(0x100), (byte) cloud.worldObj.rand.nextInt(0x100), (byte) cloud.worldObj.rand.nextInt(0x100));
			GL11.glScalef(i, i, i);
			LCERenderCloudFleija.getSphereModel().renderAll();
			GL11.glScalef(1.0F / i, 1.0F / i, 1.0F / i);
		}

		GL11.glDisable(GL11.GL_BLEND);
		LeafiaGls.enableLighting();
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_CULL_FACE);

		GL11.glPopAttrib();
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
