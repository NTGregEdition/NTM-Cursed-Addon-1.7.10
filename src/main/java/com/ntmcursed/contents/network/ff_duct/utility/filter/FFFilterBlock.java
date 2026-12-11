package com.ntmcursed.contents.network.ff_duct.utility.filter;

import com.hbm.main.MainRegistry;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityBase;
import com.ntmcursed.dev.blocks.ICustomItemBlockProvider;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Isotope separation filter block placed inline between FF fluid providers and receivers.
 */
public class FFFilterBlock extends FFDuctUtilityBase implements ICustomItemBlockProvider {

	public FFFilterBlock(Material materialIn, String s) {
		super(materialIn, s);
		this.setCreativeTab(MainRegistry.templateTab);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new FFFilterTE2();
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		super.onBlockPlacedBy(world, x, y, z, placer, stack);
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof FFFilterTE2) {
			FFFilterTE2 filter = (FFFilterTE2) te;
			if (stack != null && stack.hasTagCompound()) {
				NBTTagCompound tag = stack.getTagCompound();
				if (tag != null && tag.hasKey("filter")) {
					try {
						filter.filter = MSRFuel.valueOf(tag.getString("filter"));
						return;
					} catch (IllegalArgumentException ignored) {
					}
				}
			}
		}
		world.func_147480_a(x, y, z, true);
	}

	@Override
	public ItemBlock provideItem() {
		return new FFFilterItem(this);
	}
}
