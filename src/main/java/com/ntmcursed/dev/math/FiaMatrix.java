package com.ntmcursed.dev.math;

import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import net.minecraft.util.Vec3;

/**
 * 3D orientation/position matrix using degrees (adapted for 1.7.10 Vec3).
 */
public class FiaMatrix {
	public Vec3 position = Vec3.createVectorHelper(0, 0, 0);
	public Vec3 frontVector = Vec3.createVectorHelper(0, 0, -1);
	public Vec3 upVector = Vec3.createVectorHelper(0, 1, 0);
	public Vec3 rightVector = Vec3.createVectorHelper(1, 0, 0);

	private static Vec3 vecAdd(Vec3 a, Vec3 b) {
		return Vec3.createVectorHelper(a.xCoord + b.xCoord, a.yCoord + b.yCoord, a.zCoord + b.zCoord);
	}

	private static Vec3 vecSub(Vec3 a, Vec3 b) {
		// Explicit component subtraction because MC 1.7.10 Vec3.subtract(b) computes (b - this).
		return Vec3.createVectorHelper(a.xCoord - b.xCoord, a.yCoord - b.yCoord, a.zCoord - b.zCoord);
	}

	private static Vec3 vecScale(Vec3 v, double s) {
		return Vec3.createVectorHelper(v.xCoord * s, v.yCoord * s, v.zCoord * s);
	}

	private static boolean vecEquals(Vec3 a, Vec3 b) {
		if (a == b) return true;
		if (a == null || b == null) return false;
		return Double.compare(a.xCoord, b.xCoord) == 0
			&& Double.compare(a.yCoord, b.yCoord) == 0
			&& Double.compare(a.zCoord, b.zCoord) == 0;
	}

	public FiaMatrix() {}

	public FiaMatrix(Vec3 pos) {
		position = pos;
	}

	public FiaMatrix(Vec3 position, Vec3 rightVector, Vec3 upVector, Vec3 frontVector) {
		this.position = position;
		this.frontVector = frontVector;
		this.upVector = upVector;
		this.rightVector = rightVector;
	}

	public FiaMatrix(FiaMatrix reflectFrom) {
		reflect(reflectFrom);
	}

	public enum RotationOrder {
		XYZ, XZY, YXZ, YZX, ZYX, ZXY;
		final int[] order = new int[]{0, 1, 2};

		RotationOrder() {
			int swap = Math.floorDiv(this.ordinal(), 2);
			order[0] = order[swap];
			order[swap] = 0;
			if (Math.floorMod(this.ordinal(), 2) == 1) {
				int axis = order[1];
				order[1] = order[2];
				order[2] = axis;
			}
		}
	}

	public static class TupleRotation {
		public RotationOrder order;
		public double angleX;
		public double angleY;
		public double angleZ;

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof TupleRotation) {
				TupleRotation tuple = (TupleRotation) obj;
				return tuple.order == this.order && tuple.angleX == this.angleX
					&& tuple.angleY == this.angleY && tuple.angleZ == this.angleZ;
			}
			return super.equals(obj);
		}

		@Override
		public String toString() {
			return String.format("([" + order.name() + "]% 01.3f°,% 01.3f°,% 01.3f°)", angleX, angleY, angleZ);
		}
	}

	public FiaMatrix(RotationOrder order, double angleX, double angleY, double angleZ) {
		this.reflect(rotate(order, angleX, angleY, angleZ));
	}

	public FiaMatrix(TupleRotation rotation) {
		this.reflect(this.rotate(rotation));
	}

	public FiaMatrix(Vec3 position, Vec3 lookAt) {
		this.position = position;
		Vec3 relative = vecSub(lookAt, position);
		this.reflect(
			this.rotateY(Math.toDegrees(Math.atan2(-relative.xCoord, -relative.zCoord)))
				.rotateX(Math.toDegrees(Math.atan2(relative.yCoord, Math.sqrt(relative.xCoord * relative.xCoord + relative.zCoord * relative.zCoord))))
		);
	}

	public double getX() { return position.xCoord; }
	public double getY() { return position.yCoord; }
	public double getZ() { return position.zCoord; }

	public FiaMatrix add(Vec3 vector) {
		FiaMatrix matrix = new FiaMatrix(this);
		matrix.position = vecAdd(this.position, vector);
		return matrix;
	}

	public FiaMatrix subtract(Vec3 vector) {
		FiaMatrix matrix = new FiaMatrix(this);
		matrix.position = vecSub(this.position, vector);
		return matrix;
	}

	public FiaMatrix scale(double factor) {
		FiaMatrix matrix = new FiaMatrix(this);
		matrix.position = vecScale(this.position, factor);
		return matrix;
	}

	public FiaMatrix translateWorld(double x, double y, double z) {
		return add(Vec3.createVectorHelper(x, y, z));
	}

	public FiaMatrix translate(double x, double y, double z) {
		FiaMatrix matrix = new FiaMatrix(this);
		matrix.position = vecAdd(
			vecAdd(
				vecAdd(position, vecScale(frontVector, -z)),
				vecScale(rightVector, x)
			),
			vecScale(upVector, y)
		);
		return matrix;
	}

	public FiaMatrix translateWorld(Vec3 vector) {
		return add(vector);
	}

	public FiaMatrix translate(Vec3 vector) {
		return translate(vector.xCoord, vector.yCoord, vector.zCoord);
	}

	public FiaMatrix rotate(RotationOrder order, double angleX, double angleY, double angleZ) {
		FiaMatrix matrix = this;
		for (int axis : order.order) {
			if (axis == 0) matrix = matrix.rotateX(angleX);
			else if (axis == 1) matrix = matrix.rotateY(angleY);
			else matrix = matrix.rotateZ(angleZ);
		}
		return matrix;
	}

	public FiaMatrix rotate(RotationOrder order, Vec3 vector) {
		return rotate(order, vector.xCoord, vector.yCoord, vector.zCoord);
	}

	public FiaMatrix rotate(TupleRotation rotation) {
		return rotate(rotation.order, rotation.angleX, rotation.angleY, rotation.angleZ);
	}

	private Vec3 transformAxis(Vec3 localAxis) {
		return vecSub(
			vecAdd(vecScale(rightVector, localAxis.xCoord), vecScale(upVector, localAxis.yCoord)),
			vecScale(frontVector, localAxis.zCoord)
		);
	}

	public FiaMatrix travel(FiaMatrix offset) {
		return new FiaMatrix(
			vecAdd(
				vecAdd(
					vecAdd(position, vecScale(frontVector, -offset.position.zCoord)),
					vecScale(rightVector, offset.position.xCoord)
				),
				vecScale(upVector, offset.position.yCoord)
			),
			transformAxis(offset.rightVector),
			transformAxis(offset.upVector),
			transformAxis(offset.frontVector)
		);
	}

	public FiaMatrix rotateAlong(FiaMatrix other) {
		return new FiaMatrix(
			position,
			transformAxis(other.rightVector),
			transformAxis(other.upVector),
			transformAxis(other.frontVector)
		);
	}

	public FiaMatrix reflect(FiaMatrix template) {
		position = template.position;
		frontVector = template.frontVector;
		upVector = template.upVector;
		rightVector = template.rightVector;
		return this;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj instanceof FiaMatrix) {
			FiaMatrix other = (FiaMatrix) obj;
			return vecEquals(position, other.position) && vecEquals(frontVector, other.frontVector)
				&& vecEquals(upVector, other.upVector) && vecEquals(rightVector, other.rightVector);
		}
		return super.equals(obj);
	}

	public FiaMatrix radian_rotateX(double rad) {
		double cos = Math.cos(rad);
		double sin = Math.sin(rad);
		return new FiaMatrix(position,
			rightVector,
			vecSub(vecScale(upVector, cos), vecScale(frontVector, sin)),
			vecAdd(vecScale(frontVector, cos), vecScale(upVector, sin))
		);
	}

	public FiaMatrix radian_rotateY(double rad) {
		double cos = Math.cos(rad);
		double sin = Math.sin(rad);
		return new FiaMatrix(position,
			vecAdd(vecScale(rightVector, cos), vecScale(frontVector, sin)),
			upVector,
			vecSub(vecScale(frontVector, cos), vecScale(rightVector, sin))
		);
	}

	public FiaMatrix radian_rotateZ(double rad) {
		double cos = Math.cos(rad);
		double sin = Math.sin(rad);
		return new FiaMatrix(position,
			vecAdd(vecScale(rightVector, cos), vecScale(upVector, sin)),
			vecSub(vecScale(upVector, cos), vecScale(rightVector, sin)),
			frontVector
		);
	}

	public FiaMatrix rotateX(double angle) { return radian_rotateX(Math.toRadians(angle)); }
	public FiaMatrix rotateY(double angle) { return radian_rotateY(Math.toRadians(angle)); }
	public FiaMatrix rotateZ(double angle) { return radian_rotateZ(Math.toRadians(angle)); }

	public FiaMatrix inverse() {
		return new FiaMatrix(Vec3.createVectorHelper(0, 0, 0),
			Vec3.createVectorHelper(rightVector.xCoord, upVector.xCoord, -frontVector.xCoord),
			Vec3.createVectorHelper(rightVector.yCoord, upVector.yCoord, -frontVector.yCoord),
			Vec3.createVectorHelper(-rightVector.zCoord, -upVector.zCoord, frontVector.zCoord)
		).travel(new FiaMatrix(vecScale(position, -1)));
	}

	enum AxesHelper {
		X, Y, Z, _X, _Y, _Z;
		final int sign;

		AxesHelper() {
			sign = this.ordinal() >= 3 ? -1 : 1;
		}

		AxesHelper getAbsolute() {
			return AxesHelper.values()[Math.floorMod(this.ordinal(), 3)];
		}

		AxesHelper getOpposite() {
			return AxesHelper.values()[Math.floorMod(this.ordinal() + 3, 6)];
		}

		AxesHelper getAtanPrimary() {
			switch (getAbsolute()) {
				case X: return AxesHelper._Z;
				case Y:
				case Z: return AxesHelper.X;
				default: throw new LeafiaDevFlaw("how");
			}
		}

		AxesHelper getAtanSecondary() {
			switch (getAbsolute()) {
				case X:
				case Z: return AxesHelper.Y;
				case Y: return AxesHelper._Z;
				default: throw new LeafiaDevFlaw("how");
			}
		}

		Vec3 getCorrespondingVector(FiaMatrix matrix) {
			switch (getAbsolute()) {
				case X: return matrix.rightVector;
				case Y: return matrix.upVector;
				case Z: return matrix.frontVector;
				default: throw new LeafiaDevFlaw("how");
			}
		}

		double getValue(Vec3 vector) {
			switch (getAbsolute()) {
				case X: return vector.xCoord * sign;
				case Y: return vector.yCoord * sign;
				case Z: return vector.zCoord * sign;
				default: throw new LeafiaDevFlaw("how");
			}
		}
	}

	double getAngle(AxesHelper demandedAxis, AxesHelper pivotAxis) {
		AxesHelper atanPrimary = demandedAxis.getAtanPrimary();
		AxesHelper atanSecondary;
		if (atanPrimary.getAbsolute() == pivotAxis) {
			atanSecondary = demandedAxis.getAtanSecondary();
		} else {
			atanPrimary = demandedAxis.getAtanSecondary();
			atanSecondary = demandedAxis.getAtanPrimary().getOpposite();
		}
		return Math.atan2(
			atanSecondary.getValue(pivotAxis.getCorrespondingVector(this)),
			atanPrimary.getValue(pivotAxis.getCorrespondingVector(this))
		);
	}

	public TupleRotation getRotation(RotationOrder order) {
		TupleRotation tuple = new TupleRotation();
		tuple.order = order;
		FiaMatrix copy = new FiaMatrix(this);
		for (int i : order.order) {
			AxesHelper axis = AxesHelper.values()[i];
			AxesHelper pivot = AxesHelper.values()[order.order[2]];
			if (pivot == axis) pivot = AxesHelper.values()[order.order[0]];
			double angle = copy.getAngle(axis, pivot);
			switch (i) {
				case 0:
					copy = new FiaMatrix().radian_rotateX(-angle).travel(copy);
					tuple.angleX = Math.toDegrees(angle);
					break;
				case 1:
					copy = new FiaMatrix().radian_rotateY(-angle).travel(copy);
					tuple.angleY = Math.toDegrees(angle);
					break;
				case 2:
					copy = new FiaMatrix().radian_rotateZ(-angle).travel(copy);
					tuple.angleZ = Math.toDegrees(angle);
					break;
				default:
					throw new LeafiaDevFlaw("how!!!!!!");
			}
		}
		return tuple;
	}

	public FiaMatrix toWorldSpace(FiaMatrix other) {
		return travel(other);
	}

	public FiaMatrix toObjectSpace(FiaMatrix other) {
		return inverse().travel(other);
	}
}
