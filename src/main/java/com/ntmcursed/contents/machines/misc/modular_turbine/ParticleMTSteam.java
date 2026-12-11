package com.ntmcursed.contents.machines.misc.modular_turbine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityCloudFX;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class ParticleMTSteam extends EntityCloudFX {
	int travelDistance;
	double distanceTravelled = 0;
	int actualParticleAge = 0;

	public ParticleMTSteam(World world, double x, double y, double z, double mx, double my, double mz, int travelDistance) {
		super(world, x, y, z, mx, my, mz);
		this.travelDistance = travelDistance;
		this.noClip = true;
		this.particleMaxAge = 200;
		this.motionX = mx;
		this.motionY = my;
		this.motionZ = mz;
	}

	@Override
	public void onUpdate() {
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		distanceTravelled += Math.abs(motionX) + Math.abs(motionY) + Math.abs(motionZ);
		double progress = travelDistance <= 0 ? 1.0 : distanceTravelled / travelDistance;
		actualParticleAge++;
		if (progress >= 1 || actualParticleAge > particleMaxAge) {
			setDead();
		}
		this.setParticleTextureIndex(7 - (int) Math.min(progress * 8, 7));
		// trick the renderer so the scale becomes the way we want
		this.particleAge = (int) (distanceTravelled * particleMaxAge / 32.0);
		this.moveEntity(this.motionX, this.motionY, this.motionZ);
	}
}
