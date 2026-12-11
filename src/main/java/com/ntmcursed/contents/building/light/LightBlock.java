package com.ntmcursed.contents.building.light;

import com.hbm.tileentity.TileEntityProxyCombo;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.init.Wave1ERegistrar;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class LightBlock extends AddonBlockDummyable {

	public final boolean lit;

	public LightBlock(Material material, String name, boolean lit) {
		super(material, name);
		this.lit = lit;
		this.setBlockTextureName("iron_block");
		this.setBlockBounds(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
		if (lit) {
			this.setLightLevel(1.0F);
		}
	}

	@Override
	public int[] getDimensions() {
		return new int[] { 0, 0, 0, 0, 1, 1 };
	}

	@Override
	public int getOffset() {
		return 0;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		this.setBlockBounds(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return AxisAlignedBB.getBoundingBox(x, y + 0.75D, z, x + 1.0D, y + 1.0D, z + 1.0D);
	}

	@Override
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
		return AxisAlignedBB.getBoundingBox(x, y + 0.75D, z, x + 1.0D, y + 1.0D, z + 1.0D);
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return Item.getItemFromBlock(Wave1ERegistrar.lightUnlit);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(Wave1ERegistrar.lightUnlit);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		if (meta >= 12) {
			return new LightTE();
		}
		return new TileEntityProxyCombo(false, true, false);
	}

	@Override
	public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (!safeRem && !world.isRemote && meta >= 12) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof LightTE) {
				((LightTE) te).clearAllEmitters(meta);
			}
		}
		super.breakBlock(world, x, y, z, block, meta);
	}
}
