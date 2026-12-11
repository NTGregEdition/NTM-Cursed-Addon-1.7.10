package com.ntmcursed.contents.effects.folkvangr.particles;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleFleijaAntischrabA extends EntityFX {

	private static final ResourceLocation TEXTURE = new ResourceLocation("hbm:textures/particle/particle_base.png");
	int angle;
	double originX;
	double originY;
	double originZ;
	double position = 1.0D;

	void updatePosition() {
		position = position + 2.0D / Math.pow(position, 0.35D);
		angle = angle + (int) (10.0D / Math.pow(particleAge + 1, 0.5D)) * 2;
		double theta = angle / 180.0D * Math.PI;
		this.posX = originX + Math.cos(theta) * position * 4.0D;
		this.posZ = originZ + Math.sin(theta) * position * 4.0D;
		this.posY = worldObj.getHeightValue(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posZ));
	}

	public ParticleFleijaAntischrabA(World world, double x, double y, double z, int angle) {
		super(world, x, y, z);
		this.originX = x;
		this.originY = y;
		this.originZ = z;
		this.particleScale = 2.0F;
		this.particleRed = 1.0F;
		this.particleGreen = 0.149F;
		this.particleBlue = 0.0F;
		this.angle = angle;
		this.noClip = true;
		this.motionX = 0.0D;
		this.motionY = 0.0D;
		this.motionZ = 0.0D;
		updatePosition();
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
	}

	@Override
	public void onUpdate() {
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		updatePosition();
		if (this.particleAge >= 10) {
			this.particleAlpha = (float) Math.pow(1.0F - Math.min((this.particleAge - 10) / 40.0F, 1.0F), 2.0D);
		}
		if (++this.particleAge >= 50) {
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
