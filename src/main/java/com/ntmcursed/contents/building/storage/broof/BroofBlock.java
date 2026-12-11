package com.ntmcursed.contents.building.storage.broof;

import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.List;

public class BroofBlock extends AddonBlockDummyable implements ITooltipProvider {

	public BroofBlock(Material material, String name) {
		super(material, name);
		this.setBlockTextureName("wool_colored_green");
		this.setStepSound(soundTypeCloth);
		this.setHardness(0.1F);
		this.setCreativeTab(MainRegistry.blockTab);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		list.add("To celebrate the fact this mod was used in osmp server");
		list.add("\"BROOF!\"");
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) return true;
		if (!player.isSneaking()) {
			int[] core = findCore(world, x, y, z);
			if (core == null) return false;
			FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, core[0], core[1], core[2]);
			return true;
		}
		return false;
	}

	@Override
	public int[] getDimensions() {
		return new int[] { 1, 0, 1, 1, 1, 1 };
	}

	@Override
	public int getOffset() {
		return 1;
	}

	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB aabb, List list, Entity entity) {
		// No collision box (roof awning)
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return meta >= 12 ? new BroofTE() : null;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (!safeRem && !world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof BroofTE) {
				BroofTE broof = (BroofTE) te;
				for (int i = 0; i < broof.getSizeInventory(); i++) {
					ItemStack stack = broof.getStackInSlot(i);
					if (stack != null) {
						float fx = world.rand.nextFloat() * 0.8F + 0.1F;
						float fy = world.rand.nextFloat() * 0.8F + 0.1F;
						float fz = world.rand.nextFloat() * 0.8F + 0.1F;
						while (stack.stackSize > 0) {
							int split = world.rand.nextInt(21) + 10;
							if (split > stack.stackSize) split = stack.stackSize;
							stack.stackSize -= split;
							EntityItem itemEntity = new EntityItem(world, x + fx, y + fy, z + fz,
									new ItemStack(stack.getItem(), split, stack.getItemDamage()));
							if (stack.hasTagCompound()) {
								itemEntity.getEntityItem().setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
							}
							world.spawnEntityInWorld(itemEntity);
						}
					}
				}
			}
		}
		super.breakBlock(world, x, y, z, block, meta);
	}
}
