package com.ntmcursed.dfc;

import java.util.Iterator;
import java.util.Map;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.hbm.entity.logic.EntityBalefire;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.logic.EntityNukeExplosionMK3.ATEntry;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.tileentity.machine.TileEntityCore;
import com.ntmcursed.dfc.explosion.DfcExplosion;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.net.FxSender;

import net.minecraft.world.World;

/** Pulser detonations and the overload / jammed-meltdown sequence of a DFC core. */
final class CoreExplosions {

	private static final double JAMMER_RANGE = 300.0D;

	private CoreExplosions() { }

	static void tickDetonation(TileEntityCore core, DfcCoreState s) {

		World world = core.getWorldObj();
		double cx = core.xCoord + 0.5D;
		double cy = core.yCoord + 0.5D;
		double cz = core.zCoord + 0.5D;
		int pulserCount = s.pulsers.size();

		if(pulserCount == 0) s.detonation = false;
		if(s.lastPulserCount != pulserCount) s.detonationTimer = 0;
		s.lastPulserCount = pulserCount;

		if(!s.detonation) {
			s.detonationTimer = 0;
		} else {
			s.detonationTimer++;

			if(s.detonationTimer == 20 * (30 - 6)) FxSender.coreSound(world, core.xCoord, core.yCoord, core.zCoord, FxSender.SOUND_OVERLOAD, 300.0D);
			if(s.detonationTimer >= 20 * (30 - 6) && s.detonationTimer % 5 == 0) FxSender.shake(world, cx, cy, cz, 250.0D, "type=smooth", "preset=RUPTURE", "blurDulling*20", "bloomDulling*20", "duration/4", "speed*8", "intensity/16", "range=100");
			if(s.detonationTimer == DfcCoreState.DETONATION_TICKS - 1) s.temperature += 25000.0D;

			if(s.detonationTimer == DfcCoreState.DETONATION_TICKS) {
				world.setBlockToAir(core.xCoord, core.yCoord, core.zCoord);
				detonate(world, core, s, pulserCount);
			}
		}

		s.pulsers.clear();
	}

	private static void detonate(World world, TileEntityCore core, DfcCoreState s, int power) {

		double cx = core.xCoord + 0.5D;
		double cy = core.yCoord + 0.5D;
		double cz = core.zCoord + 0.5D;

		if(power <= 1) {
			world.playSoundEffect(cx, cy, cz, CursedSoundNames.MACHINE_EXPLODE, 30.0F, 1.0F);
			ExplosionLarge.spawnParticles(world, cx, cy, cz, 25);
			new DfcExplosion(world, cx, cy, cz, 150.0F).ignore(core.xCoord, core.yCoord, core.zCoord).resolution(24)
					.flags(DfcExplosion.FIRE | DfcExplosion.DFC_FALL).explode();
			return;
		}

		int radius = 130 * (power - 1);

		if(power <= 4) {
			world.playSoundEffect(cx, cy, cz, CursedSoundNames.DFC_DETONATE, 300.0F, 1.0F);
			int maxAge = 60;
			int flashTime = 50;
			if(power == 2) maxAge = 20;
			if(power == 3) {
				flashTime = 200;
				maxAge = 20 * 2 + 10;
			}
			if(power == 4) {
				flashTime = 500;
				maxAge = 20 * 4;
			}
			FxSender.nuke(world, cx, cy, cz, radius, maxAge, flashTime, radius * 5.0D);
			world.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(world, radius, cx, cy, cz));
		} else if(power <= 7) {
			radius += 30 * (power - 8);
			world.playSoundEffect(cx, cy, cz, CursedSoundNames.DFC_DETONATE, 300.0F, 1.0F);
			FxSender.nuke(world, cx, cy, cz, radius, 60, 50, radius * 5.0D);
			EntityBalefire balefire = new EntityBalefire(world);
			balefire.posX = cx;
			balefire.posY = cy;
			balefire.posZ = cz;
			balefire.destructionRange = radius;
			world.spawnEntityInWorld(balefire);
		} else {
			radius += 30 * (power - 8);
			radius += 100 * (power - 8);
			EntityNukeExplosionMK3 exp = createBlast(core, radius);
			FxSender.shake(world, cx, cy, cz, 300.0D, "type=smooth", "preset=PWR_NEAR", "duration*2", "intensity*1.5", "range=200");
			world.playSoundEffect(cx, cy, cz, CursedSoundNames.DFC_EXPLODE, 100.0F, 1.0F);
			spawnBlast(world, core, s, exp);
		}
	}

	static void tickOverload(TileEntityCore core, DfcCoreState s, double damageA, double damageB) {

		World world = core.getWorldObj();
		double cx = core.xCoord + 0.5D;
		double cy = core.yCoord + 0.5D;
		double cz = core.zCoord + 0.5D;

		boolean overloaded = (damageA >= 100.0D || damageB >= 100.0D) && s.temperature > 100.0D || s.finalPhase;

		if(!overloaded) {
			if(s.explosionIn >= 0.0D) {
				s.hasJammer = false;
				s.explosionIn = -1.0D;
				s.collapsing = 0.0D;
				FxSender.coreSound(world, core.xCoord, core.yCoord, core.zCoord, FxSender.SOUND_STOP, 300.0D);
			} else if(s.overloadTimer > 0) {
				FxSender.coreSound(world, core.xCoord, core.yCoord, core.zCoord, FxSender.SOUND_STOP, 300.0D);
				s.overloadTimer = 0;
			}
			return;
		}

		if(s.hasJammer && world.getBlock(s.jammerX, s.jammerY, s.jammerZ) != ModBlocks.field_disturber) s.hasJammer = false;

		EntityNukeExplosionMK3 exp = null;
		if(s.explosionIn < 10.0D || !s.hasJammer) exp = createBlast(core, 20 + (int) Math.pow(s.temperature, 0.4D));

		if(!s.hasJammer) {
			if(s.overloadTimer <= 20 * 6) {
				if(s.overloadTimer == 0) FxSender.coreSound(world, core.xCoord, core.yCoord, core.zCoord, FxSender.SOUND_OVERLOAD, 300.0D);
				s.overloadTimer++;
			} else {
				world.playSoundEffect(cx, cy, cz, "random.explode", 100000.0F, 1.0F);
				world.playSoundEffect(cx, cy, cz, CursedSoundNames.DFC_ACTUAL_EXPLOSION, 50.0F, 1.0F);
				FxSender.shake(world, cx, cy, cz, 400.0D, "type=smooth", "preset=RUPTURE", "blurDulling*2", "speed*1.5", "duration/2", "range=300");
				FxSender.blast(world, cx, cy, cz, s.colorCatalyst, 250, 200.0D);
				new DfcExplosion(world, cx, cy, cz, 50.0F).maxResistance(28.0F).ignore(core.xCoord, core.yCoord, core.zCoord).explode();

				if(!detectJammer(world, core, s)) {
					spawnBlast(world, core, s, exp);
				} else if(s.explosionIn < 0.0D) {
					s.explosionIn = DfcCoreState.COUNTDOWN_SECONDS;
					s.explosionClock = System.currentTimeMillis();
					FxSender.coreSound(world, core.xCoord, core.yCoord, core.zCoord, FxSender.SOUND_MELTDOWN, 300.0D);
				}
			}
		}

		if(!s.hasJammer) return;

		long now = System.currentTimeMillis();
		double elapsed = Math.max(now - s.explosionClock, 0L);
		s.explosionClock = now;
		s.explosionIn = Math.max(s.explosionIn - elapsed / 1000.0D, 0.0D);
		s.collapsing = Math.min(Math.max(1.0D - s.explosionIn / DfcCoreState.COUNTDOWN_SECONDS, 0.0D), 1.0D);

		if(s.explosionIn <= DfcCoreState.FINAL_PHASE_SECONDS && !s.finalPhase) {
			s.finalPhase = true;
			FxSender.shake(world, cx, cy, cz, 400.0D, "type=smooth", "preset=RUPTURE", "blurDulling*2", "speed*1.5", "duration/2", "range=300");
			FxSender.shake(world, cx, cy, cz, 400.0D, "type=smooth", "preset=QUAKE", "blurDulling*4", "speed*3", "duration=40", "range=300");
			FxSender.coreSound(world, core.xCoord, core.yCoord, core.zCoord, FxSender.SOUND_EXPLOSIONS, 300.0D);
			new DfcExplosion(world, cx, cy, cz, 150.0F).iterationLimit(150).resolution(24).ignore(core.xCoord, core.yCoord, core.zCoord)
					.flags(DfcExplosion.FIRE | DfcExplosion.DFC_FALL).explode();
			FxSender.blast(world, cx, cy, cz, s.colorCatalyst, 250, 200.0D);
		}

		if(s.finalPhase) FxSender.blast(world, cx, cy, cz, s.colorCatalyst, 20, 200.0D);

		if(s.explosionIn <= 0.0D && exp != null) {
			FxSender.shake(world, cx, cy, cz, 300.0D, "type=smooth", "preset=PWR_NEAR", "duration*2", "intensity*1.5", "range=200");
			world.playSoundEffect(cx, cy, cz, CursedSoundNames.DFC_EXPLODE, 100.0F, 1.0F);
			spawnBlast(world, core, s, exp);
		}
	}

	private static EntityNukeExplosionMK3 createBlast(TileEntityCore core, int range) {
		EntityNukeExplosionMK3 exp = new EntityNukeExplosionMK3(core.getWorldObj());
		exp.posX = core.xCoord;
		exp.posY = core.yCoord;
		exp.posZ = core.zCoord;
		exp.destructionRange = range;
		exp.speed = 25;
		exp.coefficient = 1.0F;
		exp.waste = false;
		return exp;
	}

	private static void spawnBlast(World world, TileEntityCore core, DfcCoreState s, EntityNukeExplosionMK3 exp) {
		s.destroyed = true;
		world.spawnEntityInWorld(exp);
		EntityCloudFleijaRainbow cloud = new EntityCloudFleijaRainbow(world, exp.destructionRange);
		cloud.posX = core.xCoord;
		cloud.posY = core.yCoord;
		cloud.posZ = core.zCoord;
		world.spawnEntityInWorld(cloud);
	}

	/** Field disturbers announce themselves through NTM's ATEntry map; the nearest one in range keeps the meltdown from detonating. */
	private static boolean detectJammer(World world, TileEntityCore core, DfcCoreState s) {

		long time = world.getTotalWorldTime();
		Iterator<Map.Entry<ATEntry, Long>> it = EntityNukeExplosionMK3.at.entrySet().iterator();

		while(it.hasNext()) {
			Map.Entry<ATEntry, Long> next = it.next();
			if(next.getValue() < time) {
				it.remove();
				continue;
			}
			ATEntry entry = next.getKey();
			if(entry.dim != world.provider.dimensionId) continue;
			double dx = core.xCoord + 0.5D - entry.x;
			double dy = core.yCoord + 0.5D - entry.y;
			double dz = core.zCoord + 0.5D - entry.z;
			if(Math.sqrt(dx * dx + dy * dy + dz * dz) < JAMMER_RANGE) {
				s.hasJammer = true;
				s.jammerX = entry.x;
				s.jammerY = entry.y;
				s.jammerZ = entry.z;
				return true;
			}
		}

		return false;
	}
}
