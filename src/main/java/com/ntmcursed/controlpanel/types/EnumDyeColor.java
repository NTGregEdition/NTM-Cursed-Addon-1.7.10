package com.ntmcursed.controlpanel.types;

import java.awt.Color;

/**
 * 1.12-compatible 16 dye colors (metadata indices match wool/dye meta 0..15).
 */
public enum EnumDyeColor {
	WHITE(0, 15, "white", 0xF9FFFE),
	ORANGE(1, 14, "orange", 0xF9801D),
	MAGENTA(2, 13, "magenta", 0xC74EBD),
	LIGHT_BLUE(3, 12, "light_blue", 0x3AB3DA),
	YELLOW(4, 11, "yellow", 0xFED83D),
	LIME(5, 10, "lime", 0x80C71F),
	PINK(6, 9, "pink", 0xF38BAA),
	GRAY(7, 8, "gray", 0x474F52),
	SILVER(8, 7, "silver", 0x9D9D97),
	CYAN(9, 6, "cyan", 0x169C9C),
	PURPLE(10, 5, "purple", 0x8932B8),
	BLUE(11, 4, "blue", 0x3C44AA),
	BROWN(12, 3, "brown", 0x835432),
	GREEN(13, 2, "green", 0x5E7C16),
	RED(14, 1, "red", 0xB02E26),
	BLACK(15, 0, "black", 0x1D1D21);

	private static final EnumDyeColor[] META_LOOKUP = new EnumDyeColor[values().length];

	static {
		for (EnumDyeColor c : values()) {
			META_LOOKUP[c.meta] = c;
		}
	}

	private final int meta;
	private final int dyeDamage;
	private final String name;
	private final int colorValue;
	private final float[] colorComponentValues;

	EnumDyeColor(int meta, int dyeDamage, String name, int colorValue) {
		this.meta = meta;
		this.dyeDamage = dyeDamage;
		this.name = name;
		this.colorValue = colorValue;
		int r = (colorValue & 0xFF0000) >> 16;
		int g = (colorValue & 0x00FF00) >> 8;
		int b = colorValue & 0x0000FF;
		this.colorComponentValues = new float[] { r / 255.0F, g / 255.0F, b / 255.0F };
	}

	public int getMetadata() {
		return meta;
	}

	public int getDyeDamage() {
		return dyeDamage;
	}

	public String getName() {
		return name;
	}

	public int getColorValue() {
		return colorValue;
	}

	public float[] getColorComponentValues() {
		return colorComponentValues;
	}

	public static EnumDyeColor byMetadata(int meta) {
		if (meta < 0 || meta >= META_LOOKUP.length) {
			meta = 0;
		}
		return META_LOOKUP[meta];
	}

	public Color toAwtColor() {
		return new Color(colorValue);
	}
}
