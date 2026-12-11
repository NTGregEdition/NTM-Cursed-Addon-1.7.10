package com.ntmcursed.client.fx.particles;

import com.hbm.render.util.BeamPronter;
import com.hbm.render.util.BeamPronter.EnumBeamType;
import com.hbm.render.util.BeamPronter.EnumWaveType;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.dev.math.FiaMatrix.RotationOrder;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleSpark extends EntityFX {

	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

	private final Vec3[] positions;
	private final int length;
	private int curIndex = 0;
	private final int color;
	public float thickness = 0.02F;
	public float segmentsPerTick = 3.0F;
	private final long startTick;
	private double lastTick = -65535.0D;

	public ParticleSpark(World world, FiaMatrix mat, int color, int length, double speed, double spread) {
		super(world, mat.getX(), mat.getY(), mat.getZ());
		mat = mat.rotate(
			RotationOrder.XYZ,
			(world.rand.nextDouble() * 2.0D - 1.0D) * spread,
			(world.rand.nextDouble() * 2.0D - 1.0D) * spread,
			(world.rand.nextDouble() * 2.0D - 1.0D) * spread
		);
		this.motionX = mat.frontVector.xCoord * speed;
		this.motionY = mat.frontVector.yCoord * speed;
		this.motionZ = mat.frontVector.zCoord * speed;
		this.color = color;
		this.particleMaxAge = (int) (16.0D / (Math.random() * 0.8D + 0.2D));
		this.noClip = false;
		this.length = length;
		this.startTick = world.getTotalWorldTime();
		this.positions = new Vec3[length];
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public void onUpdate() {
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;

		if (this.particleAge++ >= this.particleMaxAge) {
			this.setDead();
		}

		this.motionY -= 0.03D * 2.0D;
		this.moveEntity(this.motionX, this.motionY, this.motionZ);
		this.motionX *= 0.9990000128746033D;
		this.motionY *= 0.9990000128746033D;
		this.motionZ *= 0.9990000128746033D;

		if (this.onGround) {
			this.motionX *= 0.699999988079071D;
			this.motionZ *= 0.699999988079071D;
		}
	}

	@Override
	public int getBrightnessForRender(float partialTick) {
		return 240;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {
		EntityLivingBase view = Minecraft.getMinecraft().renderViewEntity;
		if (view != null) {
			interpPosX = view.lastTickPosX + (view.posX - view.lastTickPosX) * (double) partialTicks;
			interpPosY = view.lastTickPosY + (view.posY - view.lastTickPosY) * (double) partialTicks;
			interpPosZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * (double) partialTicks;
		}

		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

		double curTime = (double) (this.worldObj.getTotalWorldTime() - this.startTick) + (double) partialTicks;
		double targetTime = this.lastTick + 20.0D / (double) this.segmentsPerTick;
		if (curTime >= targetTime) {
			this.lastTick = targetTime;
			this.positions[this.curIndex] = Vec3.createVectorHelper(
				this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks,
				this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks,
				this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks
			);
			this.curIndex = Math.floorMod(this.curIndex + 1, this.length);
		}

		GL11.glPushAttrib(ATTRIB_BITS);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
		GL11.glDepthMask(false);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

		Vec3 prevPos = null;
		for (int z = 0; z < this.length; z++) {
			int i = Math.floorMod(this.curIndex - z, this.length);
			Vec3 curPos = this.positions[i];
			if (prevPos != null && curPos != null) {
				GL11.glPushMatrix();
				if (z == this.length - 1) {
					double rdx = curPos.xCoord - prevPos.xCoord;
					double rdy = curPos.yCoord - prevPos.yCoord;
					double rdz = curPos.zCoord - prevPos.zCoord;
					prevPos = Vec3.createVectorHelper(
						prevPos.xCoord + rdx * (double) partialTicks,
						prevPos.yCoord + rdy * (double) partialTicks,
						prevPos.zCoord + rdz * (double) partialTicks
					);
				}
				GL11.glTranslated(prevPos.xCoord - interpPosX, prevPos.yCoord - interpPosY, prevPos.zCoord - interpPosZ);
				double dx = curPos.xCoord - prevPos.xCoord;
				double dy = curPos.yCoord - prevPos.yCoord;
				double dz = curPos.zCoord - prevPos.zCoord;
				if (z <= 1) {
					dx *= (double) partialTicks;
					dy *= (double) partialTicks;
					dz *= (double) partialTicks;
				}
				BeamPronter.prontBeam(
					Vec3.createVectorHelper(dx, dy, dz),
					EnumWaveType.SPIRAL,
					EnumBeamType.SOLID,
					this.color,
					this.color,
					0,
					1,
					0.0F,
					1,
					this.thickness * (1.0F - (float) z / (float) this.length)
				);
				GL11.glPopMatrix();
			}
			prevPos = curPos;
		}

		GL11.glPopAttrib();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}
}
