package com.ntmcursed.llib.math.range;

import java.util.Iterator;

public class RangeInt extends RangeBase implements Iterable<Integer> {
	public int min;
	public int max;

	public RangeInt(int min, int max) {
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
	public Iterator<Integer> iterator() {
		return new Iterator<Integer>() {
			int cursor = min;

			@Override
			public boolean hasNext() {
				return cursor <= max;
			}

			@Override
			public Integer next() {
				return cursor++;
			}
		};
	}

	@Override
	public RangeInt clone() {
		try {
			RangeInt clone = (RangeInt) super.clone();
			clone.min = this.min;
			clone.max = this.max;
			return clone;
		} catch (CloneNotSupportedException e) {
			throw new AssertionError();
		}
	}
}
