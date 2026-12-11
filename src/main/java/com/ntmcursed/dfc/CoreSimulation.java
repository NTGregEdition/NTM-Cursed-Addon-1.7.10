package com.ntmcursed.dfc;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.ItemCatalyst;
import com.hbm.tileentity.machine.TileEntityCore;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.net.FxSender;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Server tick of the reworked DFC core. Ported from Leafia's TileEntityCore mixin; units: containedEnergy and incomingSpk are in MSPK. */
public final class CoreSimulation {

	private static final double SHAKE_RANGE = 550.0D;

	private CoreSimulation() { }

	public static void tickServer(TileEntityCore core, DfcCoreState s) {

		World world = core.getWorldObj();
		double cx = core.xCoord + 0.5D;
		double cy = core.yCoord + 0.5D;
		double cz = core.zCoord + 0.5D;

		CoreExplosions.tickDetonation(core, s);
		if(s.detonationTimer >= DfcCoreState.DETONATION_TICKS) return;

		s.lastStabilizers = s.stabilizers;
		s.stabilizers = 0;

		ItemStack stackA = core.getStackInSlot(0);
		ItemStack stackB = core.getStackInSlot(2);
		CoreStats.Catalyst catA = CoreStats.catalyst(stackA);
		CoreStats.Catalyst catB = CoreStats.catalyst(stackB);
		NBTTagCompound tagA = null;
		NBTTagCompound tagB = null;
		double damageA = 100.0D;
		double damageB = 100.0D;
		int consumed = 0;

		if(catA != null && catB != null) {
			int avg = averageColor(((ItemCatalyst) stackA.getItem()).getColor(), ((ItemCatalyst) stackB.getItem()).getColor());
			s.colorCatalyst = avg;
			tagA = tag(stackA);
			tagB = tag(stackB);
			damageA = tagA.getDouble("damage");
			damageB = tagB.getDouble("damage");
			double wear = Math.pow(Math.max(damageA / 100.0D, damageB / 100.0D), 2);
			core.color = lerpColor(avg, world.rand.nextInt(0x1000000), wear);
			s.hasCore = true;
		} else {
			core.color = 0;
			s.hasCore = false;
		}

		s.expellingSpk = 0.0D;
		CoreStats.Core coreStats = CoreStats.core(core.getStackInSlot(1));
		s.coreType = coreStats == null ? -1 : coreStats.index;

		if(coreStats != null && tagA != null && tagB != null) {

			s.meltingPoint = Math.min(1500000, Math.min(catA.melting, catB.melting));

			double corePower = coreStats.power;
			double coreHeatMod = coreStats.heat;
			double coreFuel = coreStats.fuel;
			long catalystPower = catA.powerAbs + catB.powerAbs;
			float catalystPowerMod = catA.powerMod * catB.powerMod;
			float catalystHeatMod = catA.heatMod * catB.heatMod;
			float catalystFuelMod = catA.fuelMod * catB.fuelMod;
			FluidTank tank0 = core.tanks[0];
			FluidTank tank1 = core.tanks[1];
			double fillPct0 = tank0.getFill() / (double) tank0.getMaxFill();
			double fillPct1 = tank1.getFill() / (double) tank1.getMaxFill();
			double fuelPower = DfcFuels.efficiency(tank0.getTankType()) * DfcFuels.efficiency(tank1.getTankType());

			double tempRatio = s.temperature / s.meltingPoint;
			double energyRatio = s.containedEnergy / DfcCoreState.MAX_ENERGY;
			double stabDiv = CoreStats.stabilizationDiv(s.stabilization);
			double stabDivAlt = CoreStats.stabilizationDivAlt(s.stabilization);

			s.ticks++;
			s.potentialGain = s.energyMod;

			if(s.temperature >= DfcCoreState.IGNITION_TEMPERATURE) {
				if(!s.wasActive) {
					s.wasActive = true;
					if(s.detonationTimer < DfcCoreState.DETONATION_TICKS - 1) {
						world.playSoundEffect(cx, cy, cz, CursedSoundNames.DFC_IGNITE, 100.0F, 1.0F);
						FxSender.shake(world, cx, cy, cz, 400.0D, "type=smooth", "preset=RUPTURE", "duration/4", "blurDulling*2", "intensity/2", "range=350");
						FxSender.shake(world, cx, cy, cz, SHAKE_RANGE, "type=smooth", "preset=QUAKE", "intensity/2", "range=500");
						s.particleTicks = 20;
						FxSender.flash(world, cx, cy, cz, 5, 10, 10.0F, 500.0D);
					}
				}
				if(s.particleTicks > 0) {
					FxSender.blast(world, cx, cy, cz, s.colorCatalyst, 250, 200.0D);
					s.particleTicks--;
				}
				double randRange = Math.pow(tempRatio, 0.65D) * 10.0D;
				s.potentialGain += world.rand.nextDouble() * randRange / stabDivAlt / stabDiv + Math.pow(s.collapsing, 0.666D) * 66.0D;
			} else {
				s.wasActive = false;
			}

			consumed = (int) Math.ceil(Math.pow(s.incomingSpk * catalystFuelMod * coreFuel, 0.5D));
			tank0.setFill(Math.max(0, tank0.getFill() - consumed));
			tank1.setFill(Math.max(0, tank1.getFill() - consumed));

			double boost = catalystPowerMod * s.energyMod;
			double deltaEnergy = (Math.pow(Math.pow(s.incomingSpk, 0.666D / 2.0D) + 1.0D, 0.666D / 2.0D) - 1.0D) * 6.666D / 3.0D * Math.pow(1.2D, s.potentialGain);
			double addition0 = (deltaEnergy * corePower + Math.pow(Math.max(0.0D, s.incomingSpk - deltaEnergy), 0.9D)) * boost * fillPct0 * fillPct1 / 666.0D;
			double addition1 = Math.pow(Math.min(s.temperature, 10000.0D) / 100.0D, 0.75D) * corePower * s.potentialGain * boost * fillPct0 * fillPct1 * fuelPower / 20.0D * Math.pow(0.9D, s.potentialGain);
			addition0 = Math.max(addition0, 0.0D);
			addition1 = Math.max(addition1, 0.0D);
			s.containedEnergy = Math.min(Math.min(s.containedEnergy + addition0, DfcCoreState.FAILSAFE_LEVEL) + addition1, DfcCoreState.FAILSAFE_LEVEL);

			double tgtTemp = s.temperature;
			tgtTemp += Math.pow(deltaEnergy * 666.0D * catalystHeatMod, 2.0D / (1.0D + s.stabilization)) * (1.0D - tempRatio / 2.0D) * coreHeatMod * Math.pow(s.potentialGain, 0.25D);

			double absorbDiv = 0.001D;
			int absorberCount = s.absorbers.size();
			for(int i = 0; i < absorberCount; i++) absorbDiv += ((IDfcReceiver) s.absorbers.get(i)).dfcLevel();

			double collapseAddition = Math.pow(s.collapsing, 2) * 500000.0D;
			s.containedEnergy += Math.max(collapseAddition - addition0 - addition1, 0.0D);
			s.containedEnergy = Math.min(s.containedEnergy, DfcCoreState.FAILSAFE_LEVEL);

			s.gainedEnergy = s.containedEnergy;
			double absorbed = Math.pow(s.containedEnergy, 0.75D + 0.25D * (1.0D - 1.0D / (1.0D + absorbDiv))) * absorbDiv;
			double transferred = 0.0D;

			for(int i = 0; i < absorberCount; i++) {
				TileEntity absorber = s.absorbers.get(i);
				IDfcReceiver receiver = (IDfcReceiver) absorber;
				if(s.finalPhase) {
					receiver.dfcExplode();
					continue;
				}
				long absorb = (long) (absorbed / absorbDiv * receiver.dfcLevel() * 1000000.0D);
				s.containedEnergy -= absorb / 1000000.0D;
				transferred += absorb / 1000000.0D;
				double val = (catalystPower * Math.pow(tempRatio, 0.1D) + s.incomingSpk * 2000000.0D) / absorbDiv * receiver.dfcLevel();
				val = Math.min(val, Long.MAX_VALUE);
				receiver.dfcAddJoules(absorb + (long) val);
			}

			s.expellingSpk = transferred;
			s.expelTicks[Math.floorMod(s.ticks, 20)] = s.expellingSpk;
			s.containedEnergy = Math.max(s.containedEnergy, 0.0D);

			double rdc = 1.0D - energyRatio;
			tgtTemp -= Math.pow(Math.abs(rdc), 0.5D) * Math.signum(rdc) * tempRatio;
			tgtTemp -= Math.max(0.0D, Math.pow(s.temperature / s.meltingPoint, 4) * s.temperature * stabDivAlt) * (0.5D + (Math.pow(Math.abs(rdc), 0.01D) * Math.signum(rdc)) / 2.0D);
			tgtTemp = Math.min(Math.max(tgtTemp, 0.0D), 5000000.0D);
			double deltaTemp = tgtTemp - s.temperature;

			if(!s.finalPhase) {
				double limit = 1000 + world.rand.nextInt(1000) + world.rand.nextDouble();
				s.temperature += Math.min(Math.pow(Math.abs(deltaTemp), 0.5D) * Math.signum(deltaTemp), limit);
			} else {
				s.temperature = s.temperature + world.rand.nextInt(5000) + 10000 + world.rand.nextDouble();
			}
			s.temperature = Math.max(s.temperature, 0.0D);

			if(s.shockCooldown > 0) s.shockCooldown--;
			double energyPerShock = 300000.0D * 0.75D;
			if(s.containedEnergy >= 100000.0D * (world.rand.nextInt(150) + 6.66D) + 0.5D && s.shockCooldown <= 0) {
				double count = Math.ceil(s.containedEnergy / energyPerShock);
				int arcs = (int) Math.pow(count, 0.25D);
				for(int i = 0; i < arcs; i++) CoreHazards.shock(core);
				world.playSoundEffect(cx, cy, cz, CursedSoundNames.DFC_SHOCK, 6.66F, 1.0F + (float) world.rand.nextGaussian() * 0.1F);
				FxSender.shake(world, cx, cy, cz, 100.0D, "type=smooth", "preset=RUPTURE", "duration/4", "blurDulling*2", "intensity/2", "range=50");
				FxSender.shake(world, cx, cy, cz, 150.0D, "type=smooth", "preset=QUAKE", "duration/2", "intensity/4", "range=100");
				s.containedEnergy = Math.max(s.containedEnergy - count * energyPerShock, 0.0D);
				s.shockCooldown = 100 - (int) (90.0D * Math.pow(s.collapsing, 1.75D));
			}

			double timeToMeltdown = 10.0D;
			double timeToRegen = 30.0D;
			tagA.setDouble("damage", MathHelper.clamp_double(damageA + (s.temperature >= catA.melting ? 5.0D / timeToMeltdown : -5.0D / timeToRegen), 0.0D, 100.0D));
			tagB.setDouble("damage", MathHelper.clamp_double(damageB + (s.temperature >= catB.melting ? 5.0D / timeToMeltdown : -5.0D / timeToRegen), 0.0D, 100.0D));
		}

		CoreExplosions.tickOverload(core, s, damageA, damageB);

		s.expellingEnergy = 0.0D;
		for(int i = 0; i < s.expelTicks.length; i++) s.expellingEnergy += s.expelTicks[i];

		s.wasBoosted = s.incomingSpk > 0.0D;
		s.incomingSpk = 0.0D;
		s.energyMod = 1.0D;
		s.absorberCount = s.absorbers.size();
		s.absorbers.clear();

		if(s.temperature > 100.0D) CoreHazards.vaporization(core, s);

		((IDfcCore) core).dfcSetConsumption(consumed);
		// NTM's gui bars and core renderer read these three, so they mirror the reworked model (12.5% field per unit of stabilization)
		core.field = (int) Math.min(s.stabilization * 12.5D, 100.0D);
		core.heat = s.temperature >= 100.0D ? (int) Math.min(Math.max(s.temperature / s.meltingPoint * 100.0D, 1.0D), 100.0D) : 0;
		core.meltdownTick = s.collapsing > 0.0D;
		s.stabilization = 0.0D;

		if(s.collapsing > 0.0D) CoreHazards.pullEntities(core, s);

		core.markDirty();
		core.networkPackNT(250);
	}

	private static NBTTagCompound tag(ItemStack stack) {
		NBTTagCompound tag = stack.getTagCompound();
		if(tag == null) {
			tag = new NBTTagCompound();
			stack.setTagCompound(tag);
		}
		return tag;
	}

	static int averageColor(int a, int b) {
		int r = (((a >> 16 & 255) + (b >> 16 & 255)) / 2) << 16;
		int g = (((a >> 8 & 255) + (b >> 8 & 255)) / 2) << 8;
		int bl = ((a & 255) + (b & 255)) / 2;
		return r | g | bl;
	}

	static int lerpColor(int from, int to, double t) {
		int r = (int) ((from >> 16 & 255) + ((to >> 16 & 255) - (from >> 16 & 255)) * t);
		int g = (int) ((from >> 8 & 255) + ((to >> 8 & 255) - (from >> 8 & 255)) * t);
		int b = (int) ((from & 255) + ((to & 255) - (from & 255)) * t);
		return r << 16 | g << 8 | b;
	}
}
