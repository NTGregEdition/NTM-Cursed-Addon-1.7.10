package com.ntmcursed.misc;

import com.ntmcursed.CursedAddon;
import net.minecraft.block.BlockAir;
import net.minecraft.world.World;

/** Air block variant preserving explicit 4-bit block metadata in 1.7.10. */
public class BlockMetaAir extends BlockAir {

	public BlockMetaAir(String name) {
		super();
		setBlockName(name);
		setBlockTextureName(CursedAddon.MODID + ":invisible");
	}

	public int getMeta(World world, int x, int y, int z) {
		return world.getBlockMetadata(x, y, z) & 15;
	}

	public boolean setMeta(World world, int x, int y, int z, int meta, int flags) {
		return world.setBlockMetadataWithNotify(x, y, z, meta & 15, flags);
	}
}
