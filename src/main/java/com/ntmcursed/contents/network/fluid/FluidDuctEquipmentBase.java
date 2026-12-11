package com.ntmcursed.contents.network.fluid;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ModSoundTypes;
import com.hbm.blocks.network.FluidDuctBase;
import com.hbm.blocks.network.IBlockFluidDuct;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;

/** Base block for inline duct equipment (gauges, valves). */
public abstract class FluidDuctEquipmentBase extends BlockContainer implements ILookOverlay, IBlockFluidDuct {

	public FluidDuctEquipmentBase(Material materialIn, String s) {
		super(materialIn);
		this.setBlockName(s);
		this.setBlockTextureName(CursedAddon.MODID + ":leafia/network/duct_gauge");
		this.setHardness(3.0F);
		this.setResistance(10.0F);
		this.setStepSound(ModSoundTypes.pipe);
		this.setCreativeTab(MainRegistry.controlTab);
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

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() instanceof IItemFluidIdentifier) {
			return FluidDuctBase.handleActivation(world, x, y, z, player, this);
		}
		return false;
	}

	@Override
	public void changeTypeRecursively(World world, int x, int y, int z, FluidType prevType, FluidType newType, int loopsRemaining) {
		FluidDuctBase.changeTypeStandard(world, x, y, z, prevType, newType, loopsRemaining);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof FluidDuctEquipmentTE) {
			FluidDuctEquipmentTE duct = (FluidDuctEquipmentTE) te;
			AxisAlignedBB top = AxisAlignedBB.getBoundingBox(x, y + 1.0D, z, x + 1.0D, y + 2.0D, z + 1.0D);
			AxisAlignedBB btm = AxisAlignedBB.getBoundingBox(x, y - 1.0D, z, x + 1.0D, y, z + 1.0D);
			Vec3 eyes = Vec3.createVectorHelper(placer.posX, placer.posY + placer.getEyeHeight(), placer.posZ);
			Vec3 look = placer.getLookVec();
			Vec3 vecB = eyes.addVector(look.xCoord * 10.0D, look.yCoord * 10.0D, look.zCoord * 10.0D);

			duct.vertical = false;
			if (eyes.yCoord < y + 1.0D) {
				duct.vertical = duct.vertical || top.calculateIntercept(eyes, vecB) != null;
			}
			if (eyes.yCoord > y) {
				duct.vertical = duct.vertical || btm.calculateIntercept(eyes, vecB) != null;
			}

			int dirIdx = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
			switch (dirIdx) {
				case 0:
					duct.direction = ForgeDirection.SOUTH;
					break;
				case 1:
					duct.direction = ForgeDirection.WEST;
					break;
				case 2:
					duct.direction = ForgeDirection.NORTH;
					break;
				default:
					duct.direction = ForgeDirection.EAST;
					break;
			}
			if (look.yCoord > 0.707D) {
				duct.face = -1;
			} else if (look.yCoord < -0.707D) {
				duct.face = 1;
			} else {
				duct.face = 0;
			}
			duct.markDirty();
			if (!world.isRemote) {
				world.markBlockForUpdate(x, y, z);
				duct.startPacket().__sendToAffectedClients();
			}
		}
	}

	public ForgeDirection getAxis(IBlockAccess world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof FluidDuctEquipmentTE) {
			return ((FluidDuctEquipmentTE) te).getAxisDirection();
		}
		return ForgeDirection.EAST;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		ForgeDirection axis = getAxis(world, x, y, z);
		if (axis == ForgeDirection.EAST || axis == ForgeDirection.WEST) {
			this.setBlockBounds(0.0F, 0.3125F, 0.3125F, 1.0F, 0.6875F, 0.6875F);
		} else if (axis == ForgeDirection.UP || axis == ForgeDirection.DOWN) {
			this.setBlockBounds(0.3125F, 0.0F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
		} else {
			this.setBlockBounds(0.3125F, 0.3125F, 0.0F, 0.6875F, 0.6875F, 1.0F);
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

	@SuppressWarnings("rawtypes")
	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity) {
		AxisAlignedBB bb = getCollisionBoundingBoxFromPool(world, x, y, z);
		if (bb != null && mask.intersectsWith(bb)) {
			list.add(bb);
		}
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
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityPipeBaseNT)) {
			return;
		}
		TileEntityPipeBaseNT duct = (TileEntityPipeBaseNT) te;
		List<String> text = new ArrayList<String>();
		text.add("&[" + duct.getType().getColor() + "&]" + duct.getType().getLocalizedName());
		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFFFF00, 0x404000, text);
	}
}
