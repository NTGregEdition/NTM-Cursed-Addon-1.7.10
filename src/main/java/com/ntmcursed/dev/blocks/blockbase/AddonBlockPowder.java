package com.ntmcursed.dev.blocks.blockbase;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.items.ModItems;
import com.hbm.potion.HbmPotion;
import com.ntmcursed.CursedAddon;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class AddonBlockPowder extends Block {
	public AddonBlockPowder(Material mat, SoundType soundType, String s) {
		super(mat);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":" + s);
		this.setStepSound(soundType);
		this.setHarvestLevel("shovel", 0);
		this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		super.onBlockAdded(world, x, y, z);
		if (!world.isRemote) {
			world.scheduleBlockUpdate(x, y, z, this, 10 + world.rand.nextInt(30));
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if (!world.isRemote) {
			ChunkRadiationManager.proxy.incrementRad(world, x, y, z, 1.0F);
			world.scheduleBlockUpdate(x, y, z, this, 10 + world.rand.nextInt(30));
		}
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return AxisAlignedBB.getBoundingBox(x, y, z, x + 1.0D, y + 0.125D, z + 1.0D);
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return this == ModBlocks.fallout ? ModItems.fallout : null;
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y - 1, z);
		return block != Blocks.ice
			&& block != Blocks.packed_ice
			&& (block.isLeaves(world, x, y - 1, z)
				|| (block == this && (world.getBlockMetadata(x, y - 1, z) & 7) == 7)
				|| (block.isOpaqueCube() && block.getMaterial().blocksMovement()));
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && entity instanceof EntityLivingBase) {
			((EntityLivingBase) entity).addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 2 * 60 * 20, 14));
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!this.canPlaceBlockAt(world, x, y, z)) {
			world.setBlockToAir(x, y, z);
		}
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		return true;
	}
}
