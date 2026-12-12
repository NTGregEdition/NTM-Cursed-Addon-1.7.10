package com.ntmcursed.contents.minerals.legacy;

import com.hbm.blocks.ModBlocks;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.init.Wave2BombsRegistrar;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlockCoalOil extends BlockOre {

	public BlockCoalOil(String s) {
		super();
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (world.isRemote) return;
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			int nx = x + dir.offsetX;
			int ny = y + dir.offsetY;
			int nz = z + dir.offsetZ;
			if (!world.blockExists(nx, ny, nz)) continue;
			Block n = world.getBlock(nx, ny, nz);
			if (n == Wave2BombsRegistrar.LegacyBlocks.ore_coal_oil_burning
				|| n == ModBlocks.balefire
				|| n == Blocks.fire
				|| n.getMaterial() == Material.lava) {
				world.scheduleBlockUpdate(x, y, z, this, world.rand.nextInt(20) + 2);
				break;
			}
		}
	}

	@Override
	public void onBlockDestroyedByExplosion(World world, int x, int y, int z, Explosion explosion) {
		if (!world.isRemote) {
			world.setBlock(x, y, z, Blocks.fire);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if (!world.isRemote) {
			world.setBlock(x, y, z, Wave2BombsRegistrar.LegacyBlocks.ore_coal_oil_burning);
		}
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return Items.coal;
	}

	@Override
	public int quantityDropped(Random rand) {
		return 2 + rand.nextInt(2);
	}
}
