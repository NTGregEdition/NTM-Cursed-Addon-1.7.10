package com.ntmcursed.controlpanel;

import com.hbm.util.fauxpointtwelve.BlockPos;

/**
 * Pure math & shared constants safe to load on both client and dedicated server.
 */
public final class ControlGeometry {

	public static final BlockPos BLOCKPOS_ORIGIN = new BlockPos(0, 0, 0);

	private ControlGeometry() {
	}

	public static boolean intersects2DBox(float x, float y, float[] box) {
		return x > box[0] && x < box[2] && y > box[1] && y < box[3];
	}

	public static boolean boxesOverlap(float[] box1, float[] box2) {
		return box1[0] < box2[2] && box1[2] > box2[0] && box1[1] < box2[3] && box1[3] > box2[1];
	}

	public static boolean boxContainsOther(float[] box, float[] other) {
		return box[0] <= other[0] && box[1] <= other[1] && box[2] >= other[2] && box[3] >= other[3];
	}

	public static float[] getBoxCenter(float[] box) {
		return new float[] { box[0] + (box[2] - box[0]) * 0.5F, box[1] + (box[3] - box[1]) * 0.5F };
	}
}
