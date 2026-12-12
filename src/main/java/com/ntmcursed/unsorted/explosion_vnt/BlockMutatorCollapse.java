package com.ntmcursed.unsorted.explosion_vnt;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IBlockMutator;
import com.ntmcursed.dev.LeafiaUtil;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public class BlockMutatorCollapse implements IBlockMutator {
	private final Map<Long, BlockMetaPair> map = new HashMap<>();

	private static long packPos(int x, int y, int z) {
		return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (long) (y & 0xFFF);
	}

	private static final class BlockMetaPair {
		final Block block;
		final int meta;

		BlockMetaPair(Block block, int meta) {
			this.block = block;
			this.meta = meta;
		}
	}

	@Override
	public void mutatePre(ExplosionVNT explosion, Block block, int meta, int x, int y, int z) {
		map.put(packPos(x, y, z), new BlockMetaPair(block, meta));
	}

	@Override
	public void mutatePost(ExplosionVNT explosion, int x, int y, int z) {
		BlockMetaPair pair = map.get(packPos(x, y, z));
		if (pair == null || pair.block == null) return;
		World worldObj = explosion.world;
		if (worldObj.rand.nextInt(5) != 0) return;

		boolean canFall = true;
		int checkY = y;
		while (true) {
			if (!worldObj.isAirBlock(x, checkY, z)) {
				canFall = false;
				break;
			}
			if (checkY <= 0 || worldObj.getBlock(x, checkY - 1, z).getMaterial().isReplaceable()) {
				break;
			}
			checkY--;
		}
		if (canFall) {
			Block bluk = pair.block;
			if (bluk.isOpaqueCube() && bluk.renderAsNormalBlock()) {
				if (!(bluk instanceof ITileEntityProvider)) {
					if (worldObj.rand.nextInt(5) > 0) {
						EntityFallingBlock fallingBlock = new EntityFallingBlock(worldObj, x + 0.5D, y, z + 0.5D, bluk, pair.meta);
						fallingBlock.field_145812_b = 1;
						worldObj.spawnEntityInWorld(fallingBlock);
					}
				}
			}
		}
	}
}
