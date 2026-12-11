package com.ntmcursed.contents.building.generic;

import com.hbm.blocks.IRadResistantBlock;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockMeta;
import net.minecraft.block.material.Material;

/** Dark concrete bricks with 4 damage states (normal, mossy, cracked, broken). */
public class ConcreteBricks extends AddonBlockMeta implements IRadResistantBlock {

	public static final String DIR = "building/concrete/";

	public enum ConcreteBrickType {
		NORMAL,
		MOSSY,
		CRACKED,
		BROKEN;

		public String getName() {
			return name().toLowerCase();
		}

		public static ConcreteBrickType byMeta(int meta) {
			ConcreteBrickType[] values = values();
			return values[Math.floorMod(meta, values.length)];
		}
	}

	public ConcreteBricks(Material material, String name, String tex) {
		super(
				material,
				soundTypeStone,
				name,
				CursedAddon.MODID + ":" + DIR + tex,
				CursedAddon.MODID + ":" + DIR + tex + "_mossy",
				CursedAddon.MODID + ":" + DIR + tex + "_cracked",
				CursedAddon.MODID + ":" + DIR + tex + "_broken"
		);
		this.setCreativeTab(MainRegistry.blockTab);
	}

	@Override
	public String getTranslationKey(int meta) {
		return getUnlocalizedName() + "." + ConcreteBrickType.byMeta(meta).getName();
	}

	@Override
	public int getResistance() {
		return 100;
	}
}
