package com.ntmcursed.llib.math;

public class LeafiaColor {
	public double red = 1;
	public double green = 1;
	public double blue = 1;
	public double alpha = 1;

	public LeafiaColor() {}

	public LeafiaColor(double red, double green, double blue, double alpha) {
		this.red = red;
		this.green = green;
		this.blue = blue;
		this.alpha = alpha;
	}

	public LeafiaColor(double red, double green, double blue) {
		this(red, green, blue, 1);
	}

	/**
	 * Creates LeafiaColor from color code in Inverse-ARGB format (0x00 = opaque, 0xFF = invisible).
	 */
	public LeafiaColor(int code) {
		red = toDouble(code >>> 16 & 0xFF);
		green = toDouble(code >>> 8 & 0xFF);
		blue = toDouble(code & 0xFF);
		alpha = toDouble(0xFF - (code >>> 24));
	}

	public static LeafiaColor fromHSV(double h, double s, double v) {
		h = h % 360f;
		if (h < 0) h += 360f;

		double c = v * s;
		double x = c * (1 - Math.abs((h / 60f) % 2 - 1));
		double m = v - c;

		double r, g, b;
		if (h < 60) {
			r = c; g = x; b = 0;
		} else if (h < 120) {
			r = x; g = c; b = 0;
		} else if (h < 180) {
			r = 0; g = c; b = x;
		} else if (h < 240) {
			r = 0; g = x; b = c;
		} else if (h < 300) {
			r = x; g = 0; b = c;
		} else {
			r = c; g = 0; b = x;
		}
		return new LeafiaColor(r + m, g + m, b + m);
	}

	public LeafiaColor lerp(LeafiaColor other, double ratio) {
		LeafiaColor color = new LeafiaColor();
		color.red = red + (other.red - red) * ratio;
		color.green = green + (other.green - green) * ratio;
		color.blue = blue + (other.blue - blue) * ratio;
		color.alpha = alpha + (other.alpha - alpha) * ratio;
		return color;
	}

	public LeafiaColor(LeafiaColor other) {
		red = other.red;
		green = other.green;
		blue = other.blue;
		alpha = other.alpha;
	}

	public LeafiaColor(double brightness, double alpha) {
		this(brightness, brightness, brightness, alpha);
	}

	public LeafiaColor(double brightness) {
		this(brightness, 1);
	}

	@Override
	public boolean equals(Object obj) {
		if (obj instanceof LeafiaColor) {
			LeafiaColor color = (LeafiaColor) obj;
			return color.red == this.red && color.green == this.green && color.blue == this.blue && color.alpha == this.alpha;
		}
		return super.equals(obj);
	}

	public boolean equalsNoAlpha(Object obj) {
		if (obj instanceof LeafiaColor) {
			LeafiaColor color = (LeafiaColor) obj;
			return color.red == this.red && color.green == this.green && color.blue == this.blue;
		}
		return super.equals(obj);
	}

	public double toDouble(int integer) {
		return integer / 255d;
	}

	public LeafiaColor fry(double exponent) {
		LeafiaColor color = new LeafiaColor();
		double max = Math.max(Math.max(red, green), Math.max(blue, 0.001));
		color.red = Math.pow(red / max, exponent) * max;
		color.green = Math.pow(green / max, exponent) * max;
		color.blue = Math.pow(blue / max, exponent) * max;
		color.alpha = alpha;
		return color;
	}

	public LeafiaColor multiply(double mul) {
		return new LeafiaColor(red * mul, green * mul, blue * mul, alpha);
	}

	public LeafiaColor multiply(double mulRed, double mulGreen, double mulBlue) {
		return new LeafiaColor(red * mulRed, green * mulGreen, blue * mulBlue, alpha);
	}

	public LeafiaColor multiply(double mulRed, double mulGreen, double mulBlue, double mulAlpha) {
		return new LeafiaColor(red * mulRed, green * mulGreen, blue * mulBlue, alpha * mulAlpha);
	}

	public LeafiaColor multiplyAlpha(double mul) {
		return new LeafiaColor(red, green, blue, alpha * mul);
	}

	public int toInARGB() {
		return clamp(Math.round(red * 255)) << 16
			| clamp(Math.round(green * 255)) << 8
			| clamp(Math.round(blue * 255))
			| clamp(Math.round(255 - alpha * 255)) << 24;
	}

	public int toARGB() {
		return clamp(Math.round(red * 255)) << 16
			| clamp(Math.round(green * 255)) << 8
			| clamp(Math.round(blue * 255))
			| clamp(Math.round(alpha * 255)) << 24;
	}

	int clamp(long v) {
		return (int) Math.max(Math.min(v, 255), 0);
	}

	public float getRed() { return (float) red; }
	public float getGreen() { return (float) green; }
	public float getBlue() { return (float) blue; }
	public float getAlpha() { return (float) alpha; }
}
