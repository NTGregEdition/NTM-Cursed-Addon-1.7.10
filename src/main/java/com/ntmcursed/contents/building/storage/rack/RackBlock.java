package com.ntmcursed.contents.building.storage.rack;

import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.math.FiaMatrix;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class RackBlock extends AddonBlockDummyable {

	public RackBlock(Material material, String name) {
		super(material, name);
		this.setBlockTextureName("iron_block");
		this.setHardness(5.0F);
		this.setResistance(10.0F);
		this.setCreativeTab(MainRegistry.blockTab);
	}

	@Override
	public int[] getDimensions() {
		return new int[] { 2, 0, 1, 0, 1, 1 };
	}

	@Override
	public int getOffset() {
		return 0;
	}

	public FiaMatrix getMatrix(int meta) {
		FiaMatrix mat = new FiaMatrix();
		switch (meta - 10) {
			case 2: return mat.rotateY(180);
			case 3: return mat.rotateY(0);
			case 4: return mat.rotateY(270);
			case 5: return mat.rotateY(90);
			default: return mat;
		}
	}

	public FiaMatrix getMatrix(IBlockAccess source, int x, int y, int z) {
		int[] core = findCore(source, x, y, z);
		if (core == null) return new FiaMatrix();
		return getMatrix(source.getBlockMetadata(core[0], core[1], core[2]));
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (!world.isRemote) {
			int[] core = findCore(world, x, y, z);
			if (core == null) return false;
			ItemStack stack = player.getHeldItem();
			TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
			if (te instanceof RackTE) {
				RackTE rack = (RackTE) te;
				int coreMeta = world.getBlockMetadata(core[0], core[1], core[2]);
				FiaMatrix rot = getMatrix(coreMeta);
				FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(core[0] + 0.5D, core[1], core[2] + 0.5D)).rotateAlong(rot);
				FiaMatrix clicked = new FiaMatrix(Vec3.createVectorHelper(x + hitX, y + hitY, z + hitZ));
				FiaMatrix rel = mat.toObjectSpace(clicked);
				boolean isLeft = rel.getX() <= 0.0D;
				boolean isUpper = rel.getY() >= 1.5D;
				int index = (isLeft ? 0 : 1) + (isUpper ? 2 : 0);

				if (rack.crates[index] != null) {
					if (player.isSneaking() && stack == null) {
						ItemStack box = rack.removeCrate(index, true);
						if (box != null) {
							player.inventory.setInventorySlotContents(player.inventory.currentItem, box);
							player.inventoryContainer.detectAndSendChanges();
						}
					} else if (rack.tes[index] == null || rack.tes[index].canAccess(player)) {
						FMLNetworkHandler.openGui(player, CursedAddon.instance, index, world, core[0], core[1], core[2]);
					}
				} else if (stack != null && stack.stackSize > 0) {
					if (rack.storeCrate(stack, index, true)) {
						if (!player.capabilities.isCreativeMode) {
							stack.stackSize--;
						}
					}
				}
			}
		}
		return true;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (!safeRem && !world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof RackTE) {
				RackTE rack = (RackTE) te;
				for (int i = 0; i < 4; i++) {
					ItemStack stack = rack.removeCrate(i, false);
					if (stack != null) {
						EntityItem drop = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, stack);
						if (stack.hasTagCompound()) {
							drop.getEntityItem().setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
						}
						world.spawnEntityInWorld(drop);
					}
				}
			}
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return meta >= 12 ? new RackTE() : null;
	}
}
