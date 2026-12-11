package com.ntmcursed.client.fx.particles;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityCloudFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleArcWelder extends EntityCloudFX {
	public float scale = 0.5F;
	public float increaseAmt = 0.05F;
	public float particleAngle;
	public float prevParticleAngle;

	public ParticleArcWelder(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn) {
		super(worldIn, xCoordIn, yCoordIn, zCoordIn, 0.0D, 0.0D, 0.0D);
		this.particleMaxAge = 40;
		this.noClip = true;
		this.motionX = worldIn.rand.nextGaussian() / 20.0D * 0.25D;
		this.motionZ = worldIn.rand.nextGaussian() / 20.0D * 0.25D;
		this.particleAngle = worldIn.rand.nextFloat() * 360.0F;
		this.prevParticleAngle = this.particleAngle;
		updateColor();
	}

	private void updateColor() {
		this.particleAlpha = 0.5F - 0.5F * (float) Math.pow((double) this.particleAge / (double) this.particleMaxAge, 2.0D);
		this.particleRed = 0.8F * this.particleAlpha;
		this.particleGreen = 0.925F * this.particleAlpha;
		this.particleBlue = 0.95F * this.particleAlpha;
	}

	@Override
	public void onUpdate() {
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		this.motionY += 0.3D / 20.0D;
		this.motionY *= 0.8D;
		this.increaseAmt += 0.005F;
		this.scale += this.increaseAmt;
		this.setParticleTextureIndex(7 - this.particleAge * 4 / this.particleMaxAge);
		this.moveEntity(this.motionX, this.motionY, this.motionZ);
		updateColor();
		this.particleAge++;
		if (this.particleAge >= this.particleMaxAge) {
			this.setDead();
		}
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
		tess.draw();

		float f = ((float) this.particleAge + partialTicks) / (float) this.particleMaxAge * 32.0F;
		f = MathHelper.clamp_float(f, 0.0F, 1.0F);
		this.particleScale = this.scale * f;

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE);
		tess.startDrawingQuads();
		tess.setBrightness(this.getBrightnessForRender(partialTicks));
		renderRotatedQuad(tess, partialTicks, rotX, rotXZ, rotZ, rotYZ, rotXY);
		tess.draw();

		GL11.glPopAttrib();
		tess.startDrawingQuads();
	}

	private void renderRotatedQuad(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) {
		float u0 = (float) this.particleTextureIndexX / 16.0F;
		float u1 = u0 + 0.0624375F;
		float v0 = (float) this.particleTextureIndexY / 16.0F;
		float v1 = v0 + 0.0624375F;
		float size = 0.1F * this.particleScale;

		if (this.particleIcon != null) {
			u0 = this.particleIcon.getMinU();
			u1 = this.particleIcon.getMaxU();
			v0 = this.particleIcon.getMinV();
			v1 = this.particleIcon.getMaxV();
		}

		float px = (float) (this.prevPosX + (this.posX - this.prevPosX) * (double) partialTicks - interpPosX);
		float py = (float) (this.prevPosY + (this.posY - this.prevPosY) * (double) partialTicks - interpPosY);
		float pz = (float) (this.prevPosZ + (this.posZ - this.prevPosZ) * (double) partialTicks - interpPosZ);

		Vec3[] corners = new Vec3[] {
			Vec3.createVectorHelper((double) (-rotX * size - rotYZ * size), (double) (-rotXZ * size), (double) (-rotZ * size - rotXY * size)),
			Vec3.createVectorHelper((double) (-rotX * size + rotYZ * size), (double) (rotXZ * size), (double) (-rotZ * size + rotXY * size)),
			Vec3.createVectorHelper((double) (rotX * size + rotYZ * size), (double) (rotXZ * size), (double) (rotZ * size + rotXY * size)),
			Vec3.createVectorHelper((double) (rotX * size - rotYZ * size), (double) (-rotXZ * size), (double) (rotZ * size - rotXY * size))
		};

		EntityLivingBase view = Minecraft.getMinecraft().renderViewEntity;
		if (this.particleAngle != 0.0F && view != null) {
			Vec3 camDir = view.getLook(partialTicks);
			float angle = this.particleAngle + (this.particleAngle - this.prevParticleAngle) * partialTicks;
			float cosHalf = MathHelper.cos(angle * 0.5F);
			float sinHalf = MathHelper.sin(angle * 0.5F);
			Vec3 axis = Vec3.createVectorHelper(sinHalf * camDir.xCoord, sinHalf * camDir.yCoord, sinHalf * camDir.zCoord);
			double axisDot = axis.dotProduct(axis);
			double cosSqMinusAxis = (double) (cosHalf * cosHalf) - axisDot;
			for (int l = 0; l < 4; l++) {
				Vec3 c = corners[l];
				double twoDot = 2.0D * c.dotProduct(axis);
				Vec3 cross = axis.crossProduct(c);
				corners[l] = Vec3.createVectorHelper(
					axis.xCoord * twoDot + c.xCoord * cosSqMinusAxis + cross.xCoord * (2.0D * cosHalf),
					axis.yCoord * twoDot + c.yCoord * cosSqMinusAxis + cross.yCoord * (2.0D * cosHalf),
					axis.zCoord * twoDot + c.zCoord * cosSqMinusAxis + cross.zCoord * (2.0D * cosHalf)
				);
			}
		}

		tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
		tess.addVertexWithUV((double) px + corners[0].xCoord, (double) py + corners[0].yCoord, (double) pz + corners[0].zCoord, (double) u1, (double) v1);
		tess.addVertexWithUV((double) px + corners[1].xCoord, (double) py + corners[1].yCoord, (double) pz + corners[1].zCoord, (double) u1, (double) v0);
		tess.addVertexWithUV((double) px + corners[2].xCoord, (double) py + corners[2].yCoord, (double) pz + corners[2].zCoord, (double) u0, (double) v0);
		tess.addVertexWithUV((double) px + corners[3].xCoord, (double) py + corners[3].yCoord, (double) pz + corners[3].zCoord, (double) u0, (double) v1);
	}
}
