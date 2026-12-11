package com.ntmcursed.dev.blocks.blockbase;

import com.hbm.blocks.IRadResistantBlock;
import net.minecraft.block.material.Material;

public class AddonRadResistantBlockBase extends AddonBlockBase implements IRadResistantBlock {
	public AddonRadResistantBlockBase(Material m, String s) {
		super(m, s);
	}

	public AddonRadResistantBlockBase(Material m, SoundType sound, String s) {
		super(m, sound, s);
	}

	@Override
	public int getResistance() {
		return 100;
	}
}
