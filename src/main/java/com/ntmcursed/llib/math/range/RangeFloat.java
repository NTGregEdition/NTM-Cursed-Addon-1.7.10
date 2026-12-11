package com.ntmcursed.llib.math.range;

public class RangeFloat extends RangeBase {
	public float min;
	public float max;

	public RangeFloat(float min, float max) {
		this.min = min;
		this.max = max;
	}

	public boolean isInRange(int x) { return x >= min && x <= max; }
	public boolean isInRange(long x) { return x >= min && x <= max; }
	public boolean isInRange(float x) { return x >= min && x <= max; }
	public boolean isInRange(double x) { return x >= min && x <= max; }

	@Override
	public double lerp(double t) {
		return min + (max - min) * t;
	}

	@Override
	public float lerp(float t) {
		return min + (max - min) * t;
	}

	@Override
	public double ratio(double x) {
		return (x - min) / (max - min);
	}

	@Override
	public float ratio(float x) {
		return (x - min) / (max - min);
	}

	@Override
	public double doubleMin() {
		return this.min;
	}

	@Override
	public double doubleMax() {
		return this.max;
	}

	@Override
	public RangeFloat clone() {
		try {
			RangeFloat clone = (RangeFloat) super.clone();
			clone.min = this.min;
			clone.max = this.max;
			return clone;
		} catch (CloneNotSupportedException e) {
			throw new AssertionError();
		}
	}
}
