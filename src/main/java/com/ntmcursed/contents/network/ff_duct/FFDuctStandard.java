package com.ntmcursed.contents.network.ff_duct;

import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModSoundTypes;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFHandler;
import com.ntmcursed.dev.LeafiaUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Dynamic-shape Forge Fluid duct supporting 3 visual sub-types matching HBM ducts.
 */
public class FFDuctStandard extends FFDuctBase implements IBlockMulti, ILookOverlay {

	public static int renderID = 0;

	@SideOnly(Side.CLIENT)
	protected IIcon[] icon;
	@SideOnly(Side.CLIENT)
	protected IIcon[] overlay;

	public FFDuctStandard(Material materialIn, String reg) {
		super(materialIn);
		this.setBlockName(reg);
		this.setCreativeTab(MainRegistry.templateTab);
		this.setStepSound(ModSoundTypes.pipe);
		this.useNeighborBrightness = true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icon = new IIcon[3];
		overlay = new IIcon[3];

		icon[0] = reg.registerIcon("hbm:pipe_neo");
		overlay[0] = reg.registerIcon("hbm:pipe_neo_overlay");

		icon[1] = reg.registerIcon(CursedAddon.MODID + ":leafia/lftr/pipe_silver");
		overlay[1] = reg.registerIcon(CursedAddon.MODID + ":leafia/lftr/pipe_silver_overlay");

		icon[2] = reg.registerIcon("hbm:pipe_colored");
		overlay[2] = reg.registerIcon(CursedAddon.MODID + ":leafia/lftr/pipe_colored_overlay");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		int m = rectify(meta);
		return side == 0 ? icon[m] : overlay[m];
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void getSubBlocks(Item item, CreativeTabs tab, List list) {
		for (int i = 0; i < 3; i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}

	@Override
	public int getSubCount() {
		return 3;
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		return getUnlocalizedName();
	}

	@Override
	public int damageDropped(int meta) {
		return rectify(meta);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(this, 1, rectify(world.getBlockMetadata(x, y, z)));
	}

	public boolean isEnd(IBlockAccess world, int x, int y, int z, ForgeDirection dir, FluidType type) {
		TileEntity te = world.getTileEntity(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
		if (te instanceof FFDuctTE && ((FFDuctTE) te).getType() == type) {
			return false;
		}
		return true;
	}

	public boolean canConnectTo(IBlockAccess world, int x, int y, int z, ForgeDirection dir, FluidType type) {
		if (LeafiaUtil.canConnectFF(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir, type)) {
			return true;
		}
		TileEntity neighbor = world.getTileEntity(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
		if (neighbor != null && !neighbor.isInvalid()) {
			TileEntity mainTE = neighbor instanceof TileEntityProxyBase ? ((TileEntityProxyBase) neighbor).getTE() : neighbor;
			if (mainTE instanceof IFFHandler && neighbor instanceof IFluidHandler) {
				IFluidHandler handler = (IFluidHandler) neighbor;
				FluidTankInfo[] infos = handler.getTankInfo(dir.getOpposite());
				return infos == null || infos.length >= 0;
			}
		}
		return false;
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB entityBox, List list, Entity entity) {
		List<AxisAlignedBB> bbs = new ArrayList<AxisAlignedBB>();
		TileEntity te = world.getTileEntity(x, y, z);
		FluidType type = te instanceof FFDuctTE ? ((FFDuctTE) te).getType() : Fluids.NONE;

		boolean nX = canConnectTo(world, x, y, z, Library.NEG_X, type);
		boolean pX = canConnectTo(world, x, y, z, Library.POS_X, type);
		boolean nY = canConnectTo(world, x, y, z, Library.NEG_Y, type);
		boolean pY = canConnectTo(world, x, y, z, Library.POS_Y, type);
		boolean nZ = canConnectTo(world, x, y, z, Library.NEG_Z, type);
		boolean pZ = canConnectTo(world, x, y, z, Library.POS_Z, type);
		int mask = (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);

		if (mask == 0) {
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.6875D, y + 0.3125D, z + 0.3125D, x + 1.0D, y + 0.6875D, z + 0.6875D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0D, y + 0.3125D, z + 0.3125D, x + 0.3125D, y + 0.6875D, z + 0.6875D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.6875D, z + 0.3125D, x + 0.6875D, y + 1.0D, z + 0.6875D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.0D, z + 0.3125D, x + 0.6875D, y + 0.3125D, z + 0.6875D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.3125D, z + 0.6875D, x + 0.6875D, y + 0.6875D, z + 1.0D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.3125D, z + 0.0D, x + 0.6875D, y + 0.6875D, z + 0.3125D));
		} else if (mask == 32 || mask == 16 || mask == 48) {
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0D, y + 0.3125D, z + 0.3125D, x + 1.0D, y + 0.6875D, z + 0.6875D));
		} else if (mask == 8 || mask == 4 || mask == 12) {
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.0D, z + 0.3125D, x + 0.6875D, y + 1.0D, z + 0.6875D));
		} else if (mask == 2 || mask == 1 || mask == 3) {
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.3125D, z + 0.0D, x + 0.6875D, y + 0.6875D, z + 1.0D));
		} else {
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.3125D, z + 0.3125D, x + 0.6875D, y + 0.6875D, z + 0.6875D));
			if (pX) bbs.add(AxisAlignedBB.getBoundingBox(x + 0.6875D, y + 0.3125D, z + 0.3125D, x + 1.0D, y + 0.6875D, z + 0.6875D));
			if (nX) bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0D, y + 0.3125D, z + 0.3125D, x + 0.3125D, y + 0.6875D, z + 0.6875D));
			if (pY) bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.6875D, z + 0.3125D, x + 0.6875D, y + 1.0D, z + 0.6875D));
			if (nY) bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.0D, z + 0.3125D, x + 0.6875D, y + 0.3125D, z + 0.6875D));
			if (pZ) bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.3125D, z + 0.6875D, x + 0.6875D, y + 0.6875D, z + 1.0D));
			if (nZ) bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.3125D, z + 0.0D, x + 0.6875D, y + 0.6875D, z + 0.3125D));
		}

		for (AxisAlignedBB bb : bbs) {
			if (entityBox.intersectsWith(bb)) {
				list.add(bb);
			}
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
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		FluidType type = te instanceof FFDuctTE ? ((FFDuctTE) te).getType() : Fluids.NONE;

		boolean nX = canConnectTo(world, x, y, z, Library.NEG_X, type);
		boolean pX = canConnectTo(world, x, y, z, Library.POS_X, type);
		boolean nY = canConnectTo(world, x, y, z, Library.NEG_Y, type);
		boolean pY = canConnectTo(world, x, y, z, Library.POS_Y, type);
		boolean nZ = canConnectTo(world, x, y, z, Library.NEG_Z, type);
		boolean pZ = canConnectTo(world, x, y, z, Library.POS_Z, type);
		int mask = (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);

		if (mask == 0) {
			setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
		} else if (mask == 32 || mask == 16 || mask == 48) {
			setBlockBounds(0.0F, 0.3125F, 0.3125F, 1.0F, 0.6875F, 0.6875F);
		} else if (mask == 8 || mask == 4 || mask == 12) {
			setBlockBounds(0.3125F, 0.0F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
		} else if (mask == 2 || mask == 1 || mask == 3) {
			setBlockBounds(0.3125F, 0.3125F, 0.0F, 0.6875F, 0.6875F, 1.0F);
		} else {
			setBlockBounds(
				nX ? 0.0F : 0.3125F,
				nY ? 0.0F : 0.3125F,
				nZ ? 0.0F : 0.3125F,
				pX ? 1.0F : 0.6875F,
				pY ? 1.0F : 0.6875F,
				pZ ? 1.0F : 0.6875F
			);
		}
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
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof FFDuctTE)) {
			return;
		}
		FFDuctTE duct = (FFDuctTE) te;
		List<String> text = new ArrayList<String>();
		String[] desc = I18nUtil.resolveKey("tile.ff_duct.desc").split("\\$");
		for (String s : desc) {
			text.add(EnumChatFormatting.GRAY + s);
		}
		text.add("&[" + duct.getType().getColor() + "&]" + duct.getType().getLocalizedName());
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0x00FF00, 0x004000, text);
	}
}
