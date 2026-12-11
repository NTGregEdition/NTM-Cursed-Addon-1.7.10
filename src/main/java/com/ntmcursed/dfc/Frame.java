// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc;

/** Right, up and front axes of a point in space. Every rotation acts on the frame's own axes, like Leafia's FiaMatrix. */
public final class Frame {

	public final double x;
	public final double y;
	public final double z;
	public final double[] right = {1.0D, 0.0D, 0.0D};
	public final double[] up = {0.0D, 1.0D, 0.0D};
	public final double[] front = {0.0D, 0.0D, -1.0D};

	public Frame(double x, double y, double z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}

	/** Frame whose front axis points along the given direction. */
	public Frame(double x, double y, double z, double dirX, double dirY, double dirZ) {
		this(x, y, z);
		rotateY(Math.toDegrees(Math.atan2(-dirX, -dirZ)));
		rotateX(Math.toDegrees(Math.atan2(dirY, Math.sqrt(dirX * dirX + dirZ * dirZ))));
	}

	public Frame rotateX(double degrees) {
		turn(this.front, this.up, degrees);
		return this;
	}

	public Frame rotateY(double degrees) {
		turn(this.right, this.front, degrees);
		return this;
	}

	public Frame rotateZ(double degrees) {
		turn(this.right, this.up, degrees);
		return this;
	}

	/** Turns axis a towards axis b: a becomes a*cos + b*sin and b becomes b*cos - a*sin. */
	private static void turn(double[] a, double[] b, double degrees) {

		double radians = Math.toRadians(degrees);
		double cos = Math.cos(radians);
		double sin = Math.sin(radians);

		for(int i = 0; i < 3; i++) {
			double first = a[i];
			double second = b[i];
			a[i] = first * cos + second * sin;
			b[i] = second * cos - first * sin;
		}
	}
}
