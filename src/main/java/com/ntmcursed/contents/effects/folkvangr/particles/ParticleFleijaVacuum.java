package com.ntmcursed.contents.effects.folkvangr.particles;

import com.ntmcursed.contents.effects.folkvangr.EntityNukeFolkvangr;
import com.ntmcursed.contents.effects.folkvangr.EntityNukeFolkvangr.VacuumInstance;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleFleijaVacuum extends EntityFX {

	private static final ResourceLocation TEXTURE = new ResourceLocation("hbm:textures/particle/particle_base.png");
	private final float baseScale;
	final VacuumInstance instance;
	final double startDistance;
	final float baseAlpha;

	public ParticleFleijaVacuum(World worldIn, double posXIn, double posYIn, double posZIn, float scale, float alpha, VacuumInstance instance) {
		super(worldIn, posXIn, posYIn, posZIn);
		this.particleScale = scale;
		this.baseScale = scale;
		this.particleRed = this.particleGreen = this.particleBlue = 0.9F + worldIn.rand.nextFloat() * 0.05F;
		this.noClip = true;
		this.particleAlpha = alpha;
		this.baseAlpha = alpha;
		this.instance = instance;
		this.motionX = 0.0D;
		this.motionY = 0.0D;
		this.motionZ = 0.0D;
		this.startDistance = Vec3.createVectorHelper(this.posX, this.posY, this.posZ).distanceTo(instance.pos);
	}

	@Override
	public void onUpdate() {
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;

		Vec3 posVec = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
		double distance = posVec.distanceTo(instance.pos);
		double denom = startDistance - instance.vacuumStart / 2.0D;
		double ratio = denom > 1.0E-6D ? Math.max(0.0D, (distance - instance.vacuumStart / 2.0D) / denom) : 0.0D;

		this.particleScale = baseScale * (float) Math.pow(ratio, 0.1D);
		this.particleAlpha = baseAlpha * (float) Math.pow(Math.max(0.0D, 1.0D - ratio), 0.5D);

		double range = instance.vacuumEnd - instance.vacuumStart;
		double force = range > 1.0E-6D
			? EntityNukeFolkvangr.vacuumEase.get((distance - instance.vacuumStart) / range, 1.0D, 0.0D, true)
			: 0.0D;
		Vec3 pullVec = Vec3.createVectorHelper(
			instance.pos.xCoord - posVec.xCoord,
			instance.pos.yCoord - posVec.yCoord,
			instance.pos.zCoord - posVec.zCoord
		).normalize();
		this.motionX += pullVec.xCoord * instance.vacuumForce * EntityNukeFolkvangr.vacuumForceMultiplier * force;
		this.motionY += pullVec.yCoord * instance.vacuumForce * EntityNukeFolkvangr.vacuumForceMultiplier * force;
		this.motionZ += pullVec.zCoord * instance.vacuumForce * EntityNukeFolkvangr.vacuumForceMultiplier * force;
		this.moveEntity(this.motionX, this.motionY, this.motionZ);

		if (++this.particleAge >= 20 * 10 || (distance < instance.vacuumStart / 2.0D)) {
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
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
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
