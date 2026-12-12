package com.ntmcursed.contents.effects.nuke;

import com.hbm.config.BombConfig;
import com.hbm.config.GeneralConfig;
import com.hbm.entity.effect.EntityFalloutRain;
import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.entity.logic.EntityExplosionChunkloading;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBaseNT;
import com.hbm.explosion.ExplosionNukeRayBatched;
import com.hbm.explosion.ExplosionNukeRayParallelized;
import com.hbm.interfaces.IExplosionRay;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.particle.helper.AshesCreator;
import com.hbm.saveddata.satellites.SatelliteDetector;
import com.hbm.saveddata.satellites.SatelliteDetector.BurstIntensity;
import com.hbm.util.EntityDamageUtil;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.init.LeafiaDamageSource;
import com.ntmcursed.interfaces.bombs.IMixinEntityFalloutRain;
import com.ntmcursed.interfaces.bombs.IMixinExplosionRay;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;

import java.util.List;
import java.util.UUID;

public class NukeLCA extends EntityExplosionChunkloading {
	private int strength;
	private int speed;
	private int radius;

	private boolean fallout = true;
	private IExplosionRay explosion;
	private boolean initialized = false;
	private int falloutAdd = 0;
	private int algorithm;
	private long explosionStart = 0;
	public ExplosionType type;

	public enum ExplosionType {
		ENDOTHERMIC
	}

	public NukeLCA setExplosionType(ExplosionType type) {
		this.type = type;
		return this;
	}

	public UUID detonator;
	public int lowestHeight = 0;

	public NukeLCA(World world) {
		super(world);
	}

	public NukeLCA(World world, int strength, int speed, int radius) {
		super(world);
		this.strength = strength;
		this.speed = speed;
		this.radius = radius;
		this.algorithm = BombConfig.explosionAlgorithm;
	}

	public static NukeLCA statFac(World world, int r, double x, double y, double z) {
		if (GeneralConfig.enableExtendedLogging && !world.isRemote) {
			MainRegistry.logger.log(Level.INFO, "[NUKE] Initialized explosion at " + x + " / " + y + " / " + z + " with radius " + r + "!");
		}

		if (r == 0) r = 25;

		NukeLCA mk5 = new NukeLCA(world);
		mk5.strength = 2 * r;
		mk5.speed = BombConfig.blastSpeed;
		mk5.radius = r;
		mk5.algorithm = BombConfig.explosionAlgorithm;
		mk5.setPosition(x, y, z);
		return mk5;
	}

	public static NukeLCA statFacNoRad(World world, int r, double x, double y, double z) {
		NukeLCA mk5 = statFac(world, r, x, y, z);
		mk5.fallout = false;
		return mk5;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void onUpdate() {
		if (worldObj.isRemote) return;

		if (strength == 0) {
			this.clearChunkLoader();
			this.setDead();
			return;
		}
		loadChunk((int) Math.floor(posX / 16.0D), (int) Math.floor(posZ / 16.0D));

		if (type == ExplosionType.ENDOTHERMIC) {
			List<Entity> list = worldObj.getEntitiesWithinAABB(
				Entity.class,
				LeafiaUtil.getAABBRadius(Vec3.createVectorHelper(posX, posY, posZ), this.radius * 2.0D)
			);
			dealDamageEndothermic(worldObj, list, posX, posY, posZ, radius, 250.0F);
		}

		if (!initialized) {
			explosionStart = System.currentTimeMillis();
			if (type == ExplosionType.ENDOTHERMIC) {
				explosion = new ExplosionNukeRayBatched(worldObj, (int) posX, (int) posY, (int) posZ, strength, speed, radius);
			} else {
				if (algorithm == 1 || algorithm == 2) {
					explosion = new ExplosionNukeRayParallelized(worldObj, posX, posY, posZ, strength, speed, radius);
				} else {
					explosion = new ExplosionNukeRayBatched(worldObj, (int) posX, (int) posY, (int) posZ, strength, speed, radius);
				}
			}
			SatelliteDetector.reportEvent(worldObj, SatelliteDetector.DURATION_HIGH, BurstIntensity.HIGH, posX, posZ);
			initialized = true;
		}

		if (!explosion.isComplete()) {
			explosion.cacheChunksTick(BombConfig.mk5);
			explosion.destructionTick(BombConfig.mk5);
			if (explosion instanceof IMixinExplosionRay) {
				lowestHeight = ((IMixinExplosionRay) explosion).leafia$getLowestHeight();
			}
		} else {
			if (GeneralConfig.enableExtendedLogging && explosionStart != 0) {
				MainRegistry.logger.log(Level.INFO, "[NUKE] Explosion complete. Time elapsed: {}ms", (System.currentTimeMillis() - explosionStart));
			}
			if (fallout) {
				EntityFalloutRain falloutEntity = new EntityFalloutRain(this.worldObj);
				falloutEntity.posX = this.posX;
				falloutEntity.posY = this.posY;
				falloutEntity.posZ = this.posZ;
				falloutEntity.setScale((int) (this.radius * 2.5D + falloutAdd) * BombConfig.falloutRange / 100);
				IMixinEntityFalloutRain mixin = (IMixinEntityFalloutRain) falloutEntity;
				if (type == ExplosionType.ENDOTHERMIC) {
					mixin.leafia$setEndothermic();
					mixin.leafia$setFloodHeight(lowestHeight + 1 + (int) Math.round(Math.pow(radius, 0.65D) / 2.5D));
				}
				this.worldObj.spawnEntityInWorld(falloutEntity);
			}
			this.clearChunkLoader();
			this.setDead();
		}
	}

	public NukeLCA setDetonator(Entity detonator) {
		if (detonator instanceof EntityPlayerMP) {
			this.detonator = detonator.getUniqueID();
		}
		return this;
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		radius = nbt.getInteger("radius");
		strength = nbt.getInteger("strength");
		speed = nbt.hasKey("speed") ? nbt.getInteger("speed") : BombConfig.blastSpeed;
		falloutAdd = nbt.getInteger("falloutAdd");
		fallout = nbt.getBoolean("fallout");
		algorithm = nbt.getInteger("algorithm");
		if (nbt.hasKey("detonatorMost") && nbt.hasKey("detonatorLeast")) {
			detonator = new UUID(nbt.getLong("detonatorMost"), nbt.getLong("detonatorLeast"));
		}
		if (nbt.hasKey("type")) {
			String typeName = nbt.getString("type");
			if ("ENDOTHERMIC".equals(typeName)) {
				type = ExplosionType.ENDOTHERMIC;
			}
		}
		lowestHeight = nbt.getInteger("lowestHeight");
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		nbt.setInteger("radius", radius);
		nbt.setInteger("strength", strength);
		nbt.setInteger("speed", speed);
		nbt.setInteger("falloutAdd", falloutAdd);
		nbt.setBoolean("fallout", fallout);
		nbt.setInteger("algorithm", algorithm);
		nbt.setInteger("lowestHeight", lowestHeight);
		if (type != null) {
			nbt.setString("type", type.name());
		}
		if (detonator != null) {
			nbt.setLong("detonatorMost", detonator.getMostSignificantBits());
			nbt.setLong("detonatorLeast", detonator.getLeastSignificantBits());
		}
	}

	@Override
	public void setDead() {
		if (explosion != null) explosion.cancel();
		clearChunkLoader();
		super.setDead();
	}

	public NukeLCA moreFallout(int fallout) {
		falloutAdd = fallout;
		return this;
	}

	public NukeLCA forceSpawn() {
		this.forceSpawn = true;
		return this;
	}

	private static boolean isExplosionExempt(Entity e) {
		return e instanceof EntityOcelot
			|| e instanceof EntityBulletBaseNT
			|| e instanceof EntityBulletBaseMK4
			|| e instanceof EntityGrenadeUniversal;
	}

	public static void dealDamageEndothermic(World world, List<Entity> list, double x, double y, double z, double radius, float maxDamage) {
		for (Entity e : list) {
			double dist = e.getDistance(x, y, z);
			if (dist <= radius) {
				double entX = e.posX;
				double entY = e.posY + e.getEyeHeight();
				double entZ = e.posZ;
				if (!isExplosionExempt(e) && !Library.isObstructed(world, x, y, z, entX, entY, entZ)) {
					boolean doKnockback = true;
					double damage = maxDamage * (radius - dist) / radius;
					if (e instanceof EntityLivingBase && e.isEntityAlive()) {
						EntityLivingBase living = (EntityLivingBase) e;
						doKnockback = EntityDamageUtil.attackEntityFromNT(
							living, LeafiaDamageSource.endothermic, (float) damage, true, true, 0.0D, 100.0F, 0.0F
						);
						if (!e.isEntityAlive()) {
							pulverize(living);
						}
					} else {
						e.attackEntityFrom(LeafiaDamageSource.endothermic, (float) damage);
					}
					e.setFire(5);
					if (doKnockback) {
						Vec3 knock = Vec3.createVectorHelper(e.posX - x, e.posY + e.getEyeHeight() - y, e.posZ - z).normalize();
						e.motionX += knock.xCoord * 0.2D;
						e.motionY += knock.yCoord * 0.2D;
						e.motionZ += knock.zCoord * 0.2D;
					}
				}
			}
		}
	}

	public static void pulverize(EntityLivingBase entity) {
		int amount = MathHelper.clamp_int((int) (entity.width * entity.height * entity.width * 25.0F), 5, 50);
		AshesCreator.composeEffect(entity.worldObj, entity, amount, 0.25F);
		entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, "hbm:weapon.fire.disintegration", 2.0F, 0.9F + entity.getRNG().nextFloat() * 0.2F);
	}
}
