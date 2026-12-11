package com.ntmcursed.contents.machines.elevators;

import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import com.ntmcursed.dev.math.FiaBB;
import com.ntmcursed.dev.math.FiaMatrix;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

public class EvShaftNeo extends AddonBlockBase {
	/** Assigned on client by Wave3ElevatorClient. */
	public static int renderID = -1;

	public EvShaftNeo(Material m, String s) {
		super(m, s);
		setBlockTextureName(CursedAddon.MODID + ":leafia/elevators/support");
		setCreativeTab(MainRegistry.machineTab);
	}

	/**
	 * Horizontal index mapping matching 1.12 EnumFacing.getHorizontalIndex():
	 * 0=SOUTH(+Z), 1=WEST(-X), 2=NORTH(-Z), 3=EAST(+X).
	 */
	public static ForgeDirection directionFromMeta(int meta) {
		switch (meta & 3) {
			case 0:
				return ForgeDirection.SOUTH;
			case 1:
				return ForgeDirection.WEST;
			case 2:
				return ForgeDirection.NORTH;
			case 3:
			default:
				return ForgeDirection.EAST;
		}
	}

	public static float horizontalAngleFromMeta(int meta) {
		return (meta & 3) * 90.0F;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int i = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
		int meta = (i + 2) & 3;
		world.setBlockMetadataWithNotify(x, y, z, meta, 2);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		int ang = (world.getBlockMetadata(x, y, z) & 3) * 90;
		FiaBB bb = new FiaBB(
				new FiaMatrix(Vec3.createVectorHelper(0.5D, 0.0D, 0.5D))
						.rotateY(-ang)
						.translate(0.0D, 0.0D, -0.5D + 2.0D / 16.0D)
						.rotateY(180),
				-0.5D, 0.0D, 0.5D, 1.0D, 1.0D / 16.0D
		);
		net.minecraft.util.AxisAlignedBB aabb = bb.toAABB();
		this.setBlockBounds((float) aabb.minX, (float) aabb.minY, (float) aabb.minZ, (float) aabb.maxX, (float) aabb.maxY, (float) aabb.maxZ);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	@SuppressWarnings("rawtypes")
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity) {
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
}
