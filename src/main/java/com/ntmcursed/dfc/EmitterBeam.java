package com.ntmcursed.dfc;

import java.util.List;

import com.hbm.lib.ModDamageSource;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.ntmcursed.spk.ISPKReceiver;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

/**
 * One emitter pulse: walks the aimed ray, burns what it crosses and delivers the energy to the first thing it hits.
 * Mirrors the addon's TileEntityCoreEmitter.leafia$raycast.
 */
public final class EmitterBeam implements DfcRay.Visitor {

	private static final double SPK_PER_MSPK = 1.0E6D;
	private static final float MAX_RESISTANCE = 10000.0F;

	private TileEntity source;
	private long out;
	private long damageJoules;
	private int watts;

	/**
	 * @param watts the emitter's output setting, 1..100; the energy handed to SPK receivers is scaled by it
	 * @param damageJoules the energy the entities on the way are burned with; the emitter passes what it fires, the booster passes what its base class holds, which is nothing
	 * @return the distance the beam travelled before it stopped, or the range when nothing stopped it
	 */
	public double fire(TileEntity source, DfcAim aim, long out, int watts, long damageJoules, int range) {

		this.source = source;
		this.out = out;
		this.watts = watts;
		this.damageJoules = damageJoules;

		double hit = DfcRay.march(source.getWorldObj(), source.xCoord, source.yCoord, source.zCoord, aim.dirX, aim.dirY, aim.dirZ, range, this);

		this.source = null;
		return hit < 0 ? range : hit;
	}

	@Override
	public boolean visit(World world, int x, int y, int z, DfcRay.Step step) {

		burnEntities(world, step);

		if(x == source.xCoord && y == source.yCoord && z == source.zCoord) return false;

		Block block = world.getBlock(x, y, z);
		MovingObjectPosition result = DfcRay.collide(world, x, y, z, block, step);
		if(result == null) return false;

		TileEntity te = world.getTileEntity(x, y, z);

		if(te instanceof ISPKReceiver) {
			ISPKReceiver receiver = (ISPKReceiver) te;
			if(receiver.isInputPreferrable(step.pivot)) {
				receiver.transferSPK(out * 100L * watts / 10000L, false);
				step.stopAt(result.hitVec.xCoord, result.hitVec.yCoord, result.hitVec.zCoord);
				return true;
			} else if(te instanceof TileEntityCoreReceiver) {
				// Wrong face: the absorber bursts, and the beam goes on to hit whatever is left of the block like any other
				((IDfcReceiver) te).dfcExplode();
			}
		}

		if(te instanceof TileEntityCore) {
			DfcCoreState state = ((IDfcCore) te).dfcState();
			state.incomingSpk += out / SPK_PER_MSPK;
			state.components.add(source.xCoord, source.yCoord, source.zCoord);
			// The beam is drawn to the middle of the core
			step.stopAt(te.xCoord + 0.5D, te.yCoord + 0.5D, te.zCoord + 0.5D);
			return true;
		}

		if(block != Blocks.air) {

			double hx = result.hitVec.xCoord;
			double hy = result.hitVec.yCoord;
			double hz = result.hitVec.zCoord;

			if(block.getMaterial().isLiquid()) {
				world.playSoundEffect(hx, hy, hz, "random.fizz", 1.0F, 1.0F);
				world.setBlockToAir(x, y, z);
				step.stopAt(hx, hy, hz);
				return true;
			}

			float resistance = block.getExplosionResistance(null);
			if(resistance < MAX_RESISTANCE && world.rand.nextDouble() / 20.0D < out * 1.0E-8D / resistance) {
				world.playSoundEffect(hx, hy, hz, "random.fizz", 1.0F, 1.0F);
				// Looked up again: a bursting absorber has just turned to air
				world.getBlock(x, y, z).onBlockExploded(world, x, y, z, new Explosion(world, null, x, y, z, 5.0F));
			}

			step.stopAt(hx, hy, hz);
			return true;
		}

		return false;
	}

	/** Entities inside the slab of the ray around this step. The addon runs this for every block of the step, so a diagonal beam can burn the same entity more than once a tick. */
	private void burnEntities(World world, DfcRay.Step step) {

		double cx = step.px + step.pivot.offsetX * 0.5D + step.sx * 0.5D;
		double cy = step.py + step.pivot.offsetY * 0.5D + step.sy * 0.5D;
		double cz = step.pz + step.pivot.offsetZ * 0.5D + step.sz * 0.5D;

		@SuppressWarnings("unchecked")
		List<Entity> list = world.getEntitiesWithinAABB(Entity.class, AxisAlignedBB.getBoundingBox(cx - 0.5D, cy - 0.5D, cz - 0.5D, cx + 0.5D, cy + 0.5D, cz + 0.5D));
		if(list.isEmpty()) return;

		float damage = damageJoules * 0.000001F;
		for(int i = 0; i < list.size(); i++) {
			Entity e = list.get(i);
			e.attackEntityFrom(ModDamageSource.amsCore, damage);
			e.setFire(10);
		}
	}
}
