package com.ntmcursed.contents.worldgen.biomes.effects;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Small rising smoke/cloud particle spawned where acidic rain hits solid blocks.
 */
@SideOnly(Side.CLIENT)
public class ParticleCloudSmall extends EntityFX {
	float oSize;

	public ParticleCloudSmall(World world, double x, double y, double z) {
		this(world, x, y, z, 0.0D, 0.0D, 0.0D, 0.75F);
	}

	public ParticleCloudSmall(World world, double x, double y, double z, float scale) {
		this(world, x, y, z, 0.0D, 0.0D, 0.0D, scale);
	}

	public ParticleCloudSmall(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double mx, double my, double mz, float scale) {
		super(worldIn, xCoordIn, yCoordIn, zCoordIn, 0.0D, 0.0D, 0.0D);
		this.motionX *= 0.10000000149011612D;
		this.motionY *= 0.10000000149011612D;
		this.motionZ *= 0.10000000149011612D;
		this.motionX += mx;
		this.motionY += my;
		this.motionZ += mz;
		float f = 1.0F - (float) (Math.random() * 0.30000001192092896D);
		this.particleRed = f;
		this.particleGreen = f;
		this.particleBlue = f;
		this.particleScale *= scale;
		this.oSize = this.particleScale;
		this.particleMaxAge = (int) (8.0D / (Math.random() * 0.8D + 0.3D));
		this.particleMaxAge = (int) ((float) this.particleMaxAge * 2.5F);
		this.noClip = false;
	}

	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotationX, float rotationXZ, float rotationZ, float rotationYZ, float rotationXY) {
		float f = ((float) this.particleAge + partialTicks) / (float) Math.max(1, this.particleMaxAge) * 32.0F;
		f = MathHelper.clamp_float(f, 0.0F, 1.0F);
		this.particleScale = this.oSize * f;
		super.renderParticle(tess, partialTicks, rotationX, rotationXZ, rotationZ, rotationYZ, rotationXY);
	}

	@Override
	public void onUpdate() {
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;

		if (this.particleAge++ >= this.particleMaxAge) {
			this.setDead();
			return;
		}

		this.setParticleTextureIndex(7 - this.particleAge * 8 / Math.max(1, this.particleMaxAge));
		this.moveEntity(this.motionX, this.motionY, this.motionZ);
		this.motionX *= 0.9599999785423279D;
		this.motionY *= 0.9599999785423279D;
		this.motionZ *= 0.9599999785423279D;
		EntityPlayer entityplayer = this.worldObj.getClosestPlayer(this.posX, this.posY, this.posZ, 2.0D);

		if (entityplayer != null && entityplayer.boundingBox != null) {
			AxisAlignedBB axisalignedbb = entityplayer.boundingBox;
			if (this.posY > axisalignedbb.minY) {
				this.posY += (axisalignedbb.minY - this.posY) * 0.2D;
				this.motionY += (entityplayer.motionY - this.motionY) * 0.2D;
				this.setPosition(this.posX, this.posY, this.posZ);
			}
		}

		if (this.onGround) {
			this.motionX *= 0.699999988079071D;
			this.motionZ *= 0.699999988079071D;
		}
	}
}
