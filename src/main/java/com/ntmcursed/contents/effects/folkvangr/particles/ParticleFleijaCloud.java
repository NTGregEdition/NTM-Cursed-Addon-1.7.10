package com.ntmcursed.contents.effects.folkvangr.particles;

import com.ntmcursed.interfaces.bombs.IMixinEntityCloudFleija;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleFleijaCloud extends EntityFX {

	private static final ResourceLocation TEXTURE = new ResourceLocation("hbm:textures/particle/particle_base.png");
	final IMixinEntityCloudFleija cloud;
	final Vec3 lookVector;
	final Vec3 rightVector;

	void updatePosition() {
		double s = cloud.getScale() * 1.4D;
		Entity cloudEnt = (Entity) cloud;
		this.posX = cloudEnt.posX + lookVector.xCoord * s + rightVector.xCoord * s;
		this.posY = cloudEnt.posY + lookVector.yCoord * s + rightVector.yCoord * s;
		this.posZ = cloudEnt.posZ + lookVector.zCoord * s + rightVector.zCoord * s;
	}

	public ParticleFleijaCloud(World world, Vec3 forward, Vec3 right, IMixinEntityCloudFleija cloud) {
		super(world, ((Entity) cloud).posX, ((Entity) cloud).posY, ((Entity) cloud).posZ);
		this.particleScale = 3.0F;
		this.particleRed = this.particleGreen = this.particleBlue = 0.9F + world.rand.nextFloat() * 0.05F;
		this.noClip = true;
		this.motionX = 0.0D;
		this.motionY = 0.0D;
		this.motionZ = 0.0D;
		this.cloud = cloud;
		this.lookVector = forward;
		this.rightVector = right;
		updatePosition();
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		this.particleAlpha = 0.0F;
	}

	@Override
	public void onUpdate() {
		if (((Entity) cloud).isDead) {
			this.setDead();
			return;
		}
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		updatePosition();
		if (this.particleAge <= 10) {
			this.particleAlpha = this.particleAge / 10.0F;
		}
		if (this.particleAge >= 20 * 2) {
			this.particleAlpha = (float) Math.pow(1.0F - Math.min((this.particleAge - 40) / 20.0F, 1.0F), 1.5D);
		}
		if (++this.particleAge >= 20 * 3) {
			this.setDead();
		}
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {
		EntityLivingBase view = Minecraft.getMinecraft().renderViewEntity;
		if (view != null) {
			interpPosX = view.lastTickPosX + (view.posX - view.lastTickPosX) * (double) partialTicks;
			interpPosY = view.lastTickPosY + (view.posY - view.lastTickPosY) * (double) partialTicks;
			interpPosZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * (double) partialTicks;
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);

		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glDepthMask(false);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		RenderHelper.disableStandardItemLighting();

		GL11.glNormal3f(0.0F, 1.0F, 0.0F);
		tess.startDrawingQuads();
		tess.setBrightness(this.getBrightnessForRender(partialTicks));
		tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);

		float scale = this.particleScale;
		float pX = (float) (this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks - interpPosX);
		float pY = (float) (this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks - interpPosY);
		float pZ = (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks - interpPosZ);

		tess.addVertexWithUV(pX - rotX * scale - rotYZ * scale, pY - rotXZ * scale, pZ - rotZ * scale - rotXY * scale, 1.0D, 1.0D);
		tess.addVertexWithUV(pX - rotX * scale + rotYZ * scale, pY + rotXZ * scale, pZ - rotZ * scale + rotXY * scale, 1.0D, 0.0D);
		tess.addVertexWithUV(pX + rotX * scale + rotYZ * scale, pY + rotXZ * scale, pZ + rotZ * scale + rotXY * scale, 0.0D, 0.0D);
		tess.addVertexWithUV(pX + rotX * scale - rotYZ * scale, pY - rotXZ * scale, pZ + rotZ * scale - rotXY * scale, 0.0D, 1.0D);
		tess.draw();

		GL11.glPopAttrib();
	}
}
