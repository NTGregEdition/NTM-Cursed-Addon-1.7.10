package com.ntmcursed.contents.building.sign.poster;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class PosterBlock extends AddonBlockBase {

	public static int renderID = 0;

	public PosterBlock(String name) {
		super(Material.wood, name);
		this.setBlockTextureName(CursedAddon.MODID + ":missing");
		this.setHardness(5.0F);
		this.setCreativeTab(CreativeTabs.tabBlock);
	}

	@Override
	public int getRenderType() {
		return renderID;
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
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		switch (meta) {
			case 3:
				this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.125F);
				break;
			case 4:
				this.setBlockBounds(0.875F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
				break;
			case 5:
				this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.125F, 1.0F, 1.0F);
				break;
			case 2:
			default:
				this.setBlockBounds(0.0F, 0.0F, 0.875F, 1.0F, 1.0F, 1.0F);
				break;
		}
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int dir = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
		int meta;
		switch (dir) {
			case 0: meta = 2; break;
			case 1: meta = 5; break;
			case 2: meta = 3; break;
			case 3: meta = 4; break;
			default: meta = 2; break;
		}
		world.setBlockMetadataWithNotify(x, y, z, meta, 2);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		int meta = world.getBlockMetadata(x, y, z);
		int bx = x, bz = z;
		switch (meta) {
			case 2: bz++; break;
			case 3: bz--; break;
			case 4: bx++; break;
			case 5: bx--; break;
			default: bz++; break;
		}
		if (!world.getBlock(bx, y, bz).getMaterial().isSolid()) {
			this.dropBlockAsItem(world, x, y, z, 0, 0);
			world.setBlockToAir(x, y, z);
		}
	}
}
