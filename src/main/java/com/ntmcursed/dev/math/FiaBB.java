package com.ntmcursed.dev.math;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

public class FiaBB {
	public FiaMatrix mat;
	public double x0;
	public double y0;
	public double x1;
	public double y1;
	double depth;

	public FiaBB(FiaMatrix mat, double x0, double y0, double x1, double y1, double depth) {
		this.mat = mat;
		this.x0 = x0;
		this.y0 = y0;
		this.x1 = x1;
		this.y1 = y1;
		this.depth = depth;
	}

	public FiaBB(FiaBB bb) {
		this.mat = bb.mat;
		this.x0 = bb.x0;
		this.x1 = bb.x1;
		this.y0 = bb.y0;
		this.y1 = bb.y1;
		this.depth = bb.depth;
	}

	public AxisAlignedBB toAABB() {
		Vec3 a = mat.translate(x0, y0, 0).position;
		Vec3 b = mat.translate(x1, y1, depth).position;
		return AxisAlignedBB.getBoundingBox(
			Math.min(a.xCoord, b.xCoord), Math.min(a.yCoord, b.yCoord), Math.min(a.zCoord, b.zCoord),
			Math.max(a.xCoord, b.xCoord), Math.max(a.yCoord, b.yCoord), Math.max(a.zCoord, b.zCoord)
		);
	}
}
