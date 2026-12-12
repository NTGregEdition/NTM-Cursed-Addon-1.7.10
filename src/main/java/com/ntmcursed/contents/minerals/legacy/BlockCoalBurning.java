package com.ntmcursed.contents.minerals.legacy;

import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlockCoalBurning extends BlockOre {

	private static final ThreadLocal<Boolean> REPLACING_WITH_FIRE = new ThreadLocal<Boolean>();

	public BlockCoalBurning(String s) {
		super();
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
		super.randomDisplayTick(world, x, y, z, rand);
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			if (dir == ForgeDirection.DOWN) continue;
			int nx = x + dir.offsetX;
			int ny = y + dir.offsetY;
			int nz = z + dir.offsetZ;
			if (world.getBlock(nx, ny, nz).getMaterial() == Material.air) {
				double ix = x + 0.5D + dir.offsetX + rand.nextDouble() - 0.5D;
				double iy = y + 0.5D + dir.offsetY + rand.nextDouble() - 0.5D;
				double iz = z + 0.5D + dir.offsetZ + rand.nextDouble() - 0.5D;

				if (dir.offsetX != 0)
					ix = x + 0.5D + dir.offsetX * 0.5D + rand.nextDouble() * 0.125D * dir.offsetX;
				if (dir.offsetY != 0)
					iy = y + 0.5D + dir.offsetY * 0.5D + rand.nextDouble() * 0.125D * dir.offsetY;
				if (dir.offsetZ != 0)
					iz = z + 0.5D + dir.offsetZ * 0.5D + rand.nextDouble() * 0.125D * dir.offsetZ;

				world.spawnParticle("flame", ix, iy, iz, 0.0D, 0.0D, 0.0D);
				world.spawnParticle("smoke", ix, iy, iz, 0.0D, 0.0D, 0.0D);
				world.spawnParticle("smoke", ix, iy, iz, 0.0D, 0.1D, 0.0D);
			}
		}
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return null;
	}

	@Override
	public int quantityDropped(Random rand) {
		return 0;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block oldBlock, int oldMeta) {
		super.breakBlock(world, x, y, z, oldBlock, oldMeta);
		if (!world.isRemote && !Boolean.TRUE.equals(REPLACING_WITH_FIRE.get())) {
			REPLACING_WITH_FIRE.set(Boolean.TRUE);
			try {
				world.setBlock(x, y, z, Blocks.fire);
			} finally {
				REPLACING_WITH_FIRE.remove();
			}
		}
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		entity.setFire(3);
	}
}
