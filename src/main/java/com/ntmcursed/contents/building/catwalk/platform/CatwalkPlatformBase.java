package com.ntmcursed.contents.building.catwalk.platform;

import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import net.minecraft.block.material.Material;

public abstract class CatwalkPlatformBase extends AddonBlockBase {

	public static final int MASK_SUPPORT_POS_X = 0b1;
	public static final int MASK_SUPPORT_POS_Z = 0b10;
	public static final int MASK_SUPPORT_NEG_X = 0b100;
	public static final int MASK_SUPPORT_NEG_Z = 0b1000;

	public static final int MASK_PX = 0b1_0000;
	public static final int MASK_NX = 0b10_0000;
	public static final int MASK_PZ = 0b100_0000;
	public static final int MASK_NZ = 0b1000_0000;
	public static final int MASK_PX_PZ = 0b1_00000000;
	public static final int MASK_PX_NZ = 0b10_00000000;
	public static final int MASK_NX_PZ = 0b100_00000000;
	public static final int MASK_NX_NZ = 0b1000_00000000;

	protected final String reg;

	public CatwalkPlatformBase(Material m, String s) {
		super(m, s);
		this.reg = s;
	}

	public CatwalkPlatformBase(Material m, SoundType sound, String s) {
		super(m, sound, s);
		this.reg = s;
	}

	public abstract CatwalkPlatformBase copy(CatwalkPlatformBase base, String suffix);
}
