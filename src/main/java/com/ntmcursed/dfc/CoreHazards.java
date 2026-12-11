package com.ntmcursed.dfc;

import java.util.List;

import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.util.ArmorUtil;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.net.FxSender;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/** Things a running DFC core does to its surroundings: burning nearby entities, lightning arcs and the collapse pull. */
public final class CoreHazards {

	public static final double PULL_RANGE = 150.0D;

	private static final int SHOCK_STEPS = 25;
	private static final double SHOCK_STEP_LENGTH = 0.5D;
	private static final double SHOCK_STEP_RANDOM = 1.0D;

	private CoreHazards() { }

	/** Pull acceleration at a distance from a collapsing core; the client uses the same curve for the local player. */
	public static double pullStrength(double distance, double collapsing) {
		if(distance > PULL_RANGE) return 0.0D;
		double pull = Math.min(Math.max(1.0D - distance / PULL_RANGE, 0.0D), 1.0D);
		pull = Math.pow(pull, 1.5D);
		return pull * 0.1D * Math.pow(Math.max(0.0D, collapsing / 0.666D - 1.0D) * 2.0D, 0.5D);
	}

	static void vaporization(TileEntityCore core, DfcCoreState s) {

		World world = core.getWorldObj();
		double cx = core.xCoord + 0.5D;
		double cy = core.yCoord + 0.5D;
		double cz = core.zCoord + 0.5D;

		double scale = (int) Math.log(s.temperature / 50.0D + 1.0D) * 1.25D / 4.0D + 0.5D;
		int range = (int) (scale * 4.0D);

		@SuppressWarnings("unchecked")
		List<Entity> list = world.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(cx - range, cy - range, cz - range, cx + range, cy + range, cz + range));

		for(int i = 0; i < list.size(); i++) {
			Entity e = list.get(i);
			if(e instanceof EntityFallingBlock) continue;

			// The addon skips the plain fix tool before anything else, so only the survival crucifix is ever consumed by the core
			if(isItem(e, CursedItems.fix_tool)) continue;

			boolean isPlayer = e instanceof EntityPlayer;
			if(isPlayer && isProtected((EntityPlayer) e)) continue;
			if(Library.isObstructed(world, cx, cy + 6, cz, e.posX, e.posY + e.getEyeHeight(), e.posZ)) continue;

			// Crucifixes are hit and set alight like everything else; they just do not die of it (ItemCrucifix keeps them invulnerable)
			if(!isPlayer || !((EntityPlayer) e).capabilities.isCreativeMode) e.attackEntityFrom(CursedDamage.DFC, (int) (s.temperature / 100.0D));
			e.setFire(3);

			if(s.collapsing > 0.0D && isItem(e, CursedItems.fix_survival)) useCrucifix(core, s, (EntityItem) e);
		}

		if(s.collapsing <= 0.0D) return;

		@SuppressWarnings("unchecked")
		List<Entity> inner = world.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(cx - 0.1D, cy - 0.1D, cz - 0.1D, cx + 0.1D, cy + 0.1D, cz + 0.1D));

		for(int i = 0; i < inner.size(); i++) {
			Entity e = inner.get(i);
			e.attackEntityFrom(CursedDamage.DFC_MELTDOWN, (int) (s.temperature / 10.0D));
			if(!(e instanceof EntityLivingBase)) e.setDead();
		}
	}

	private static boolean isProtected(EntityPlayer player) {
		return ArmorUtil.checkForHazmat(player)
				|| ArmorUtil.checkArmor(player, ModItems.hev_helmet, ModItems.hev_plate, ModItems.hev_legs, ModItems.hev_boots);
	}

	private static boolean isItem(Entity e, Item item) {
		if(!(e instanceof EntityItem)) return false;
		ItemStack stack = ((EntityItem) e).getEntityItem();
		return stack != null && stack.getItem() == item;
	}

	private static void useCrucifix(TileEntityCore core, DfcCoreState s, EntityItem entity) {

		World world = core.getWorldObj();
		double cx = core.xCoord + 0.5D;
		double cy = core.yCoord + 0.5D;
		double cz = core.zCoord + 0.5D;

		entity.setDead();
		world.createExplosion(null, cx, cy, cz, 20.0F, false);

		if(s.finalPhase || s.wasBoosted || world.rand.nextInt(100) < 80 - s.lastStabilizers * 10) {
			world.playSoundEffect(cx, cy, cz, CursedSoundNames.CRUCIFIX_FAIL, 20.0F, 1.0F);
			return;
		}

		s.temperature = 0.0D;
		s.containedEnergy = 0.0D;
		core.tanks[0].setFill(0);
		core.tanks[1].setFill(0);
		world.playSoundEffect(cx, cy, cz, CursedSoundNames.CRUCIFIX, 20.0F, 1.0F);
	}

	/** Spawns one lightning arc that walks away from the core and detonates where it hits a block. */
	static void shock(TileEntityCore core) {

		World world = core.getWorldObj();
		double cx = core.xCoord + 0.5D;
		double cy = core.yCoord + 0.5D;
		double cz = core.zCoord + 0.5D;

		float[] points = new float[(SHOCK_STEPS + 2) * 3];
		int count = 0;

		double px = cx;
		double py = cy;
		double pz = cz;
		points[count++] = (float) px;
		points[count++] = (float) py;
		points[count++] = (float) pz;

		double dx = world.rand.nextGaussian();
		double dy = world.rand.nextGaussian();
		double dz = world.rand.nextGaussian();
		double len = Math.max(Math.sqrt(dx * dx + dy * dy + dz * dz), 1.0E-4D);
		double step = SHOCK_STEP_LENGTH + world.rand.nextDouble() * SHOCK_STEP_RANDOM;
		px += dx / len * step;
		py += dy / len * step;
		pz += dz / len * step;
		points[count++] = (float) px;
		points[count++] = (float) py;
		points[count++] = (float) pz;

		for(int i = 0; i < SHOCK_STEPS; i++) {

			double ax = px - cx;
			double ay = py - cy;
			double az = pz - cz;
			double alen = Math.max(Math.sqrt(ax * ax + ay * ay + az * az), 1.0E-4D);
			ax /= alen;
			ay /= alen;
			az /= alen;

			// Right and up vectors of the frame looking back at the core
			double rx = -az;
			double rz = ax;
			double rlen = Math.sqrt(rx * rx + rz * rz);
			if(rlen < 1.0E-4D) {
				rx = 1.0D;
				rz = 0.0D;
			} else {
				rx /= rlen;
				rz /= rlen;
			}
			double ux = ay * rz;
			double uy = az * rx - ax * rz;
			double uz = -ay * rx;

			double sideA = world.rand.nextGaussian() * 2.0D;
			double sideB = world.rand.nextGaussian() * 2.0D;
			double forward = SHOCK_STEP_LENGTH + world.rand.nextDouble() * SHOCK_STEP_RANDOM;

			double nx = px + rx * sideA + ux * sideB + ax * forward;
			double ny = py + uy * sideB + ay * forward;
			double nz = pz + rz * sideA + uz * sideB + az * forward;

			MovingObjectPosition hit = world.func_147447_a(Vec3.createVectorHelper(px, py, pz), Vec3.createVectorHelper(nx, ny, nz), false, true, false);
			if(hit != null && hit.hitVec != null) {
				points[count++] = (float) hit.hitVec.xCoord;
				points[count++] = (float) hit.hitVec.yCoord;
				points[count++] = (float) hit.hitVec.zCoord;
				world.newExplosion(null, hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord, world.rand.nextFloat() * 5.0F + 2.0F, true, true);
				break;
			}

			px = nx;
			py = ny;
			pz = nz;
			points[count++] = (float) px;
			points[count++] = (float) py;
			points[count++] = (float) pz;
		}

		float[] trimmed = new float[count];
		System.arraycopy(points, 0, trimmed, 0, count);
		FxSender.shock(world, cx, cy, cz, trimmed, 300.0D);
	}

	static void pullEntities(TileEntityCore core, DfcCoreState s) {

		World world = core.getWorldObj();
		double cx = core.xCoord + 0.5D;
		double cy = core.yCoord + 0.5D;
		double cz = core.zCoord + 0.5D;

		@SuppressWarnings("unchecked")
		List<Entity> list = world.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(cx - PULL_RANGE, cy - PULL_RANGE, cz - PULL_RANGE, cx + PULL_RANGE, cy + PULL_RANGE, cz + PULL_RANGE));

		for(int i = 0; i < list.size(); i++) {
			Entity e = list.get(i);
			if(e instanceof EntityFallingBlock) continue;

			double dx = cx - e.posX;
			double dy = cy - e.posY;
			double dz = cz - e.posZ;
			double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
			if(distance < 1.0E-4D) continue;

			double pull = pullStrength(distance, s.collapsing);
			if(pull <= 0.0D) continue;
			e.addVelocity(dx / distance * pull, dy / distance * pull, dz / distance * pull);
		}
	}
}
