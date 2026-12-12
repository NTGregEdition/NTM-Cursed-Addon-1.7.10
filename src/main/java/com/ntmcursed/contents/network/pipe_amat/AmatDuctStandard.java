package com.ntmcursed.contents.network.pipe_amat;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.ModSoundTypes;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import java.util.ArrayList;
import java.util.List;

/** Electromagnetic fluid duct block ({@code amat_duct}), rendered via {@link AmatDuctRender}. */
public class AmatDuctStandard extends AmatDuctBase implements ILookOverlay, ITooltipProvider {

	public static int renderID = 0;

	@SideOnly(Side.CLIENT)
	private IIcon overlayIcon;

	public AmatDuctStandard(Material materialIn, String s) {
		super(materialIn);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":pipe_amat/pipe_amat");
		this.setHardness(3.0F);
		this.setResistance(10.0F);
		this.setStepSound(ModSoundTypes.pipe);
		this.setCreativeTab(MainRegistry.controlTab);
		this.useNeighborBrightness = true;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new AmatDuctTE();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":pipe_amat/pipe_amat");
		this.overlayIcon = reg.registerIcon(CursedAddon.MODID + ":pipe_amat/pipe_amat_overlay");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side == 0 ? this.blockIcon : this.overlayIcon;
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

	public boolean canConnectTo(IBlockAccess world, int x, int y, int z, ForgeDirection dir, FluidType type) {
		int nx = x + dir.offsetX;
		int ny = y + dir.offsetY;
		int nz = z + dir.offsetZ;
		if (Library.canConnectFluid(world, nx, ny, nz, dir, type)) {
			return true;
		}
		TileEntity neighbor = world.getTileEntity(nx, ny, nz);
		if (neighbor instanceof IFluidHandler && !neighbor.isInvalid()) {
			IFluidHandler handler = (IFluidHandler) neighbor;
			FluidTankInfo[] infos = handler.getTankInfo(dir.getOpposite());
			return infos != null && infos.length > 0;
		}
		return false;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityPipeBaseNT)) {
			AxisAlignedBB full = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
			if (mask.intersectsWith(full)) {
				list.add(full);
			}
			return;
		}
		FluidType type = ((TileEntityPipeBaseNT) te).getType();
		boolean nX = canConnectTo(world, x, y, z, Library.NEG_X, type);
		boolean pX = canConnectTo(world, x, y, z, Library.POS_X, type);
		boolean nY = canConnectTo(world, x, y, z, Library.NEG_Y, type);
		boolean pY = canConnectTo(world, x, y, z, Library.POS_Y, type);
		boolean nZ = canConnectTo(world, x, y, z, Library.NEG_Z, type);
		boolean pZ = canConnectTo(world, x, y, z, Library.POS_Z, type);
		int connectionMask = (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);

		List<AxisAlignedBB> bbs = new ArrayList<AxisAlignedBB>();
		if (connectionMask == 0) {
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.6875D, y + 0.3125D, z + 0.3125D, x + 1.0D, y + 0.6875D, z + 0.6875D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0D, y + 0.3125D, z + 0.3125D, x + 0.3125D, y + 0.6875D, z + 0.6875D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.6875D, z + 0.3125D, x + 0.6875D, y + 1.0D, z + 0.6875D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.0D, z + 0.3125D, x + 0.6875D, y + 0.3125D, z + 0.6875D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.3125D, z + 0.6875D, x + 0.6875D, y + 0.6875D, z + 1.0D));
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.3125D, z + 0.0D, x + 0.6875D, y + 0.6875D, z + 0.3125D));
		} else if (connectionMask == 32 || connectionMask == 16 || connectionMask == 48) {
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.0D, y + 0.3125D, z + 0.3125D, x + 1.0D, y + 0.6875D, z + 0.6875D));
		} else if (connectionMask == 8 || connectionMask == 4 || connectionMask == 12) {
			bbs.add(AxisAlignedBB.getBoundingBox(x + 0.3125D, y + 0.0D, z + 0.3125D, x + 0.6875D, y + 1.0D, z + 0.6875D));
		} else if (connectionMask == 2 || connectionMask == 1 || connectionMask == 3) {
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
			if (mask.intersectsWith(bb)) {
				list.add(bb);
			}
		}
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityPipeBaseNT)) {
			this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
			return;
		}
		FluidType type = ((TileEntityPipeBaseNT) te).getType();
		boolean nX = canConnectTo(world, x, y, z, Library.NEG_X, type);
		boolean pX = canConnectTo(world, x, y, z, Library.POS_X, type);
		boolean nY = canConnectTo(world, x, y, z, Library.NEG_Y, type);
		boolean pY = canConnectTo(world, x, y, z, Library.POS_Y, type);
		boolean nZ = canConnectTo(world, x, y, z, Library.NEG_Z, type);
		boolean pZ = canConnectTo(world, x, y, z, Library.POS_Z, type);
		int mask = (pX ? 32 : 0) + (nX ? 16 : 0) + (pY ? 8 : 0) + (nY ? 4 : 0) + (pZ ? 2 : 0) + (nZ ? 1 : 0);

		if (mask == 0) {
			this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
		} else if (mask == 32 || mask == 16 || mask == 48) {
			this.setBlockBounds(0.0F, 0.3125F, 0.3125F, 1.0F, 0.6875F, 0.6875F);
		} else if (mask == 8 || mask == 4 || mask == 12) {
			this.setBlockBounds(0.3125F, 0.0F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
		} else if (mask == 2 || mask == 1 || mask == 3) {
			this.setBlockBounds(0.3125F, 0.3125F, 0.0F, 0.6875F, 0.6875F, 1.0F);
		} else {
			this.setBlockBounds(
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
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return AxisAlignedBB.getBoundingBox(
				x + this.minX, y + this.minY, z + this.minZ,
				x + this.maxX, y + this.maxY, z + this.maxZ
		);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return AxisAlignedBB.getBoundingBox(
				x + this.minX, y + this.minY, z + this.minZ,
				x + this.maxX, y + this.maxY, z + this.maxZ
		);
	}

	@Override
	@SuppressWarnings("rawtypes")
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		list.add("Won the ugliest model award!");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof AmatDuctTE)) {
			return;
		}
		AmatDuctTE duct = (AmatDuctTE) te;
		List<String> text = new ArrayList<String>();
		text.add("&[" + duct.getType().getColor() + "&]" + duct.getType().getLocalizedName());
		LeafiaPacket._start(duct).__write(0, Boolean.FALSE).__sendToServer();
		if (duct.ductPower >= 0L) {
			text.add(I18nUtil.resolveKey("tile.amat_duct.power", duct.ductPower + " HE"));
			for (String line : I18nUtil.resolveKey("tile.amat_duct.warn").split("\\$")) {
				text.add(EnumChatFormatting.GOLD + line);
			}
		}
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFFFF00, 0x404000, text);
	}
}
