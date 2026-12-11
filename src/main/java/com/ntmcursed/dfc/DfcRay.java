package com.ntmcursed.dfc;

import net.minecraft.block.Block;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Block walk along an arbitrary direction, used by every aimed DFC component.
 * Port of the addon's own ray trace (LeafiaUtil.leafiaRayTraceBlocksCustom): it steps along the dominant axis one block at a time
 * and visits every block the two other axes touch inside that step, so a diagonal beam is several blocks thick.
 */
public final class DfcRay {

	/** What the walk knows about the current step, shared with the visitor. Mutable and reused between visits. */
	public static final class Step {

		/** Step along the dominant axis, 0 is the origin block. */
		public int index;
		/** The point on the ideal line this step is centred on. */
		public double px, py, pz;
		/** Unit direction of the whole ray. */
		public double ux, uy, uz;
		/** Offset per step along the two non-dominant axes (zero on the dominant one). */
		public double sx, sy, sz;
		/** Dominant axis of the ray, signed. */
		public ForgeDirection pivot;
		/** Distance from the ray origin that is reported when the visitor stops the walk; preset to the distance of the step itself. */
		public double stopDistance;
		/** Ray origin, the centre of the first block. */
		public double ox, oy, oz;

		public void stopAt(double x, double y, double z) {
			double dx = x - ox;
			double dy = y - oy;
			double dz = z - oz;
			stopDistance = Math.sqrt(dx * dx + dy * dy + dz * dz);
		}
	}

	public interface Visitor {

		/** @return true to stop the walk at this block. */
		boolean visit(World world, int x, int y, int z, Step step);
	}

	private DfcRay() { }

	/**
	 * The addon's per block test: a block takes part only when it can be collided with (source liquids included, flowing ones not)
	 * and the ray segment through its bounding box is not empty.
	 * @return the hit, or null when the beam passes through
	 */
	public static MovingObjectPosition collide(World world, int x, int y, int z, Block block, Step step) {

		if(!block.canCollideCheck(world.getBlockMetadata(x, y, z), true)) return null;

		Vec3 from = Vec3.createVectorHelper(step.px - step.ux * 2.0D, step.py - step.uy * 2.0D, step.pz - step.uz * 2.0D);
		Vec3 to = Vec3.createVectorHelper(step.px + step.ux * 2.0D, step.py + step.uy * 2.0D, step.pz + step.uz * 2.0D);
		return block.collisionRayTrace(world, x, y, z, from, to);
	}

	/**
	 * Walks the blocks crossed by a ray leaving the centre of (ox, oy, oz) along the unit vector (dx, dy, dz).
	 * The origin block is reported as step 0, the visitor is expected to ignore it.
	 * @return the distance (in blocks) at which the visitor stopped the walk, or -1 when the range ran out
	 */
	public static double march(World world, int ox, int oy, int oz, double dx, double dy, double dz, double range, Visitor visitor) {

		double[] start = {ox + 0.5D, oy + 0.5D, oz + 0.5D};
		double[] end = {start[0] + dx * range, start[1] + dy * range, start[2] + dz * range};
		double[] dir = {end[0] - start[0], end[1] - start[1], end[2] - start[2]};
		double[] abs = {Math.abs(dir[0]), Math.abs(dir[1]), Math.abs(dir[2])};

		double length = Math.sqrt(dir[0] * dir[0] + dir[1] * dir[1] + dir[2] * dir[2]);
		if(length < 1.0E-4D) return -1;
		double[] unit = {dir[0] / length, dir[1] / length, dir[2] / length};

		// Dominant axis, ties resolved x, then y, then z
		int major;
		int a;
		int b;
		if(abs[0] >= abs[1] && abs[0] >= abs[2]) {
			major = 0;
			a = 1;
			b = 2;
		} else if(abs[1] >= abs[0] && abs[1] >= abs[2]) {
			major = 1;
			a = 0;
			b = 2;
		} else {
			major = 2;
			a = 0;
			b = 1;
		}

		double maxAxisValue = dir[major];
		double incA = dir[a] / abs[major];
		double incB = dir[b] / abs[major];
		double signMajor = Math.signum(maxAxisValue);
		int signA = (int) Math.signum(incA);
		int signB = (int) Math.signum(incB);

		Step step = new Step();
		step.ox = start[0];
		step.oy = start[1];
		step.oz = start[2];
		step.ux = unit[0];
		step.uy = unit[1];
		step.uz = unit[2];
		double[] sec = new double[3];
		sec[a] = incA;
		sec[b] = incB;
		step.sx = sec[0];
		step.sy = sec[1];
		step.sz = sec[2];

		switch(major) {
		case 0: step.pivot = maxAxisValue > 0 ? ForgeDirection.EAST : ForgeDirection.WEST; break;
		case 1: step.pivot = maxAxisValue > 0 ? ForgeDirection.UP : ForgeDirection.DOWN; break;
		default: step.pivot = maxAxisValue > 0 ? ForgeDirection.SOUTH : ForgeDirection.NORTH; break;
		}

		int[] origin = {ox, oy, oz};
		int[] cell = new int[3];
		double[] point = new double[3];

		for(int m = 0; m <= Math.abs(maxAxisValue); m++) {

			point[major] = start[major] + m * signMajor;
			point[a] = start[a] + m * incA;
			point[b] = start[b] + m * incB;

			step.index = m;
			step.px = point[0];
			step.py = point[1];
			step.pz = point[2];
			double ex = point[0] - start[0];
			double ey = point[1] - start[1];
			double ez = point[2] - start[2];

			for(int ia = (int) Math.floor(Math.abs(incA * m)); ia <= (int) Math.ceil(Math.abs(incA * m)); ia++) {
				for(int ib = (int) Math.floor(Math.abs(incB * m)); ib <= (int) Math.ceil(Math.abs(incB * m)); ib++) {

					cell[major] = origin[major] + (int) (m * signMajor);
					cell[a] = origin[a] + ia * signA;
					cell[b] = origin[b] + ib * signB;

					if(cell[1] < 0 || cell[1] > 255) continue;

					step.stopDistance = Math.sqrt(ex * ex + ey * ey + ez * ez);
					if(visitor.visit(world, cell[0], cell[1], cell[2], step)) return step.stopDistance;
				}
			}
		}

		return -1;
	}
}
