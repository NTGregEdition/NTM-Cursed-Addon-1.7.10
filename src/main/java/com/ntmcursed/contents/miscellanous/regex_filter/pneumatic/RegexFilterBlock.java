package com.ntmcursed.contents.miscellanous.regex_filter.pneumatic;

import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class RegexFilterBlock extends BlockContainer {
	public static int renderID = -1;

	public RegexFilterBlock(Material materialIn, String s) {
		super(materialIn);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":utility/" + s);
		this.setCreativeTab(MainRegistry.machineTab);
		this.setHardness(0.1F);
		this.setResistance(10.0F);
		this.setStepSound(Block.soundTypeMetal);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":utility/regex_filter");
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		if (side >= 0 && side < ForgeDirection.OPPOSITES.length) {
			return ForgeDirection.OPPOSITES[side];
		}
		return 0;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return true;
		}
		if (!player.isSneaking()) {
			FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, x, y, z);
			return true;
		}
		return false;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof RegexFilterTE) {
				RegexFilterTE filter = (RegexFilterTE) te;
				ItemStack stack = filter.getStackInSlot(0);
				if (stack != null && stack.stackSize > 0) {
					float rx = world.rand.nextFloat() * 0.6F + 0.2F;
					float ry = world.rand.nextFloat() * 0.6F + 0.2F;
					float rz = world.rand.nextFloat() * 0.6F + 0.2F;
					EntityItem entityItem = new EntityItem(world, x + rx, y + ry, z + rz, stack.copy());
					if (stack.hasTagCompound()) {
						entityItem.getEntityItem().setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
					}
					entityItem.motionX = world.rand.nextGaussian() * 0.05D;
					entityItem.motionY = world.rand.nextGaussian() * 0.05D + 0.2D;
					entityItem.motionZ = world.rand.nextGaussian() * 0.05D;
					world.spawnEntityInWorld(entityItem);
				}
			}
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new RegexFilterTE();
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
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z) & 7;
		if (meta == 4 || meta == 5) {
			this.setBlockBounds(0.0F, 0.25F, 0.25F, 1.0F, 0.75F, 0.75F);
		} else if (meta == 2 || meta == 3) {
			this.setBlockBounds(0.25F, 0.25F, 0.0F, 0.75F, 0.75F, 1.0F);
		} else {
			this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 1.0F, 0.75F);
		}
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		this.setBlockBoundsBasedOnState(world, x, y, z);
		return AxisAlignedBB.getBoundingBox(
			x + this.minX, y + this.minY, z + this.minZ,
			x + this.maxX, y + this.maxY, z + this.maxZ
		);
	}
}
