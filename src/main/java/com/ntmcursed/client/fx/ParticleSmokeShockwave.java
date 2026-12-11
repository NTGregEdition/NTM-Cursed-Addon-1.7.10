package com.ntmcursed.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

/**
 * Expanding rings of smoke hugging the ground, a port of Leafia's ParticleSmokeShockwave.
 * The smoke is NTM's contrail sprite in flat grey, like the original's.
 */
final class ParticleSmokeShockwave extends EntityFX {

	private final double increment;
	private final float particleScaleBase;
	private final double maxRadius;
	private final int smokeLifetime;

	ParticleSmokeShockwave(World world, double x, double y, double z, double increment, float scale, double maxRadius, int lifetime) {
		super(world, x, y, z, 0.0D, 0.0D, 0.0D);
		this.noClip = true;
		this.increment = increment;
		this.particleScaleBase = scale;
		this.maxRadius = maxRadius;
		this.smokeLifetime = lifetime;
		this.particleMaxAge = Integer.MAX_VALUE;
	}

	private void circleParticles(double radius, int amount, float scale, int lifetime, float alpha) {

		double angleIncrement = Math.PI * 2.0D / amount;
		Minecraft mc = Minecraft.getMinecraft();

		for(int i = 0; i < amount; i++) {

			double angle = angleIncrement * i;
			double ox = Math.cos(angle) * radius;
			double oz = Math.sin(angle) * radius;
			int y = this.worldObj.getHeightValue((int) Math.floor(this.posX + ox), (int) Math.floor(this.posZ + oz));

			ParticleBasicSmoke smoke = new ParticleBasicSmoke(this.worldObj,
					this.posX + ox + this.rand.nextGaussian() * 0.2D,
					y + this.rand.nextGaussian() * 0.2D,
					this.posZ + oz + this.rand.nextGaussian() * 0.2D);
			smoke.scale = scale;
			smoke.maxAge = lifetime;
			smoke.alphaMultiplier = alpha;
			mc.effectRenderer.addEffect(smoke);
		}
	}

	@Override
	public void onUpdate() {

		double radius = this.particleAge * this.increment;
		double perc = radius / this.maxRadius;
		float sc = (float) Math.pow(Math.max(1.0D - perc, 0.0D), 0.5D);
		int amount = 8 + (int) (Math.pow(radius, 0.4D) * 20.0D);

		circleParticles(radius, amount, this.particleScaleBase * (0.3F + sc * 0.7F), this.smokeLifetime, sc * 0.8F);

		if(radius >= this.maxRadius) this.setDead();
		this.particleAge++;
	}

	/** Only a spawner, it draws nothing itself. */
	@Override
	public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY) { }
}
