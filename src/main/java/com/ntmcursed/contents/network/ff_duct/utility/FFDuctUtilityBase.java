package com.ntmcursed.contents.network.ff_duct.utility;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModSoundTypes;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared directional block base for Forge Fluid duct utilities.
 */
public abstract class FFDuctUtilityBase extends AddonBlockContainer implements ILookOverlay {

	public FFDuctUtilityBase(Material materialIn, String s) {
		super(materialIn, s);
		this.setStepSound(ModSoundTypes.pipe);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/lftr/pipe_silver");
	}

	public static ForgeDirection getFacing(int meta) {
		return ForgeDirection.getOrientation(meta % 6);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		if (stack != null && stack.getItem() instanceof IItemFluidIdentifier) {
			if (!world.isRemote) {
				IItemFluidIdentifier identifier = (IItemFluidIdentifier) stack.getItem();
				TileEntity te = world.getTileEntity(x, y, z);
				if (te instanceof FFDuctUtilityTEBase) {
					((FFDuctUtilityTEBase) te).setType(identifier.getType(world, x, y, z, stack));
				}
			}
			return true;
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof FFDuctUtilityTEBase)) {
			return;
		}
		FFDuctUtilityTEBase duct = (FFDuctUtilityTEBase) te;
		List<String> text = new ArrayList<String>();
		text.add("&[" + duct.getType().getColor() + "&]" + duct.getType().getLocalizedName());
		duct.addInfo(text);
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0x00FF00, 0x004000, text);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return side % 6;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int meta = world.getBlockMetadata(x, y, z) % 6;
		if (placer != null && !placer.isSneaking()) {
			meta = ForgeDirection.getOrientation(meta).getOpposite().ordinal();
			world.setBlockMetadataWithNotify(x, y, z, meta, 2);
		}
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		ForgeDirection facing = getFacing(world.getBlockMetadata(x, y, z));
		if (facing == ForgeDirection.EAST || facing == ForgeDirection.WEST) {
			setBlockBounds(0.0F, 0.3125F, 0.3125F, 1.0F, 0.6875F, 0.6875F);
		} else if (facing == ForgeDirection.UP || facing == ForgeDirection.DOWN) {
			setBlockBounds(0.3125F, 0.0F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
		} else {
			setBlockBounds(0.3125F, 0.3125F, 0.0F, 0.6875F, 0.6875F, 1.0F);
		}
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return AxisAlignedBB.getBoundingBox(x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return AxisAlignedBB.getBoundingBox(x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ);
	}

	@Override
	public int getRenderType() {
		return -1;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}
}
