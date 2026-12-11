package com.ntmcursed.contents.machines.elevators.floors;

import api.hbm.block.IToolable.ToolType;
import com.hbm.blocks.BlockDummyable;
import com.hbm.items.tool.ItemTooling;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.math.FiaBB;
import com.ntmcursed.dev.math.FiaMatrix;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import javax.annotation.Nullable;
import java.util.List;

public class EvFloor extends AddonBlockDummyable {
	/** Assigned on client by Wave3ElevatorClient. */
	public static int renderID = -1;

	public EvFloor(Material materialIn, String s) {
		super(materialIn, s);
		setBlockTextureName("hbm:block_steel");
		setCreativeTab(MainRegistry.machineTab);
	}

	@Nullable
	public static EvPulleyTE getPulley(World world, BlockPos centerPos) {
		int y = centerPos.getY();
		int maxH = world.getHeight();
		while (y < maxH) {
			TileEntity te = world.getTileEntity(centerPos.getX(), y, centerPos.getZ());
			if (te instanceof EvPulleyTE) {
				return (EvPulleyTE) te;
			}
			y++;
		}
		return null;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		int[] core = this.findCore(world, x, y, z);
		if (core == null) return false;

		ItemStack stack = player.getHeldItem();
		if (stack != null && stack.getItem() instanceof ItemTooling) {
			if (ToolType.getType(stack) == ToolType.SCREWDRIVER) {
				if (world.isRemote) {
					TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
					if (te instanceof EvFloorTE) {
						((EvFloorTE) te).openGui(player);
					}
				}
				return true;
			}
		} else if (stack != null && stack.getItem() instanceof ItemBlock) {
			Block paint = Block.getBlockFromItem(stack.getItem());
			if (paint != null && paint != this && paint.renderAsNormalBlock()) {
				TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
				if (te instanceof EvFloorTE) {
					EvFloorTE floor = (EvFloorTE) te;
					if (floor.paintBlock == null) {
						if (!world.isRemote) {
							floor.paintBlock = paint;
							floor.paintMeta = stack.getItemDamage();
							floor.syncPaint();
							floor.markDirty();
							world.markBlockForUpdate(core[0], core[1], core[2]);
						}
						return true;
					}
				}
			}
		}

		TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
		if (te instanceof EvFloorTE) {
			EvFloorTE floor = (EvFloorTE) te;
			int coreMeta = world.getBlockMetadata(core[0], core[1], core[2]);
			FiaMatrix rot = getMatrix(coreMeta);
			FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(core[0] + 0.5D, core[1], core[2] + 0.5D)).rotateAlong(rot);
			FiaMatrix clicked = new FiaMatrix(Vec3.createVectorHelper(x + hitX, y + hitY, z + hitZ));
			FiaMatrix rel = mat.toObjectSpace(clicked);
			double rx = rel.position.xCoord;
			double ry = rel.position.yCoord;
			float staticX = 0.125F * 5;
			float staticY = 0.125F * 8;
			if (rx >= staticX - 0.5D && rx <= staticX + 1.5D / 16.0D && ry >= staticY - 0.5D && ry <= staticY + 1.5D / 16.0D) {
				if (!world.isRemote) {
					ForgeDirection coreDir = ForgeDirection.getOrientation(coreMeta - 10).getOpposite();
					BlockPos centerPos = new BlockPos(core[0] + coreDir.offsetX, core[1], core[2] + coreDir.offsetZ);
					EvPulleyTE pulley = getPulley(world, centerPos);
					if (pulley != null && pulley.elevator != null) {
						pulley.elevator.onButtonServer("floor" + floor.floor, player);
					}
				}
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean canConnectRedstone(IBlockAccess world, int x, int y, int z, int side) {
		return true;
	}

	public void checc(World world, int x, int y, int z) {
		int[] core = this.findCore(world, x, y, z);
		if (core == null) return;
		if (world.isBlockIndirectlyGettingPowered(x, y, z)) {
			TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
			if (te instanceof EvFloorTE) {
				EvFloorTE floor = (EvFloorTE) te;
				int coreMeta = world.getBlockMetadata(core[0], core[1], core[2]);
				ForgeDirection coreDir = ForgeDirection.getOrientation(coreMeta - 10).getOpposite();
				BlockPos centerPos = new BlockPos(core[0] + coreDir.offsetX, core[1], core[2] + coreDir.offsetZ);
				EvPulleyTE pulley = getPulley(world, centerPos);
				if (pulley != null && pulley.elevator != null) {
					pulley.elevator.onButtonServer("floor" + floor.floor, null);
				}
			}
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block blockIn) {
		super.onNeighborBlockChange(world, x, y, z, blockIn);
		if (!world.isRemote) {
			checc(world, x, y, z);
		}
	}

	@Override
	public int[] getDimensions() {
		return new int[]{2, 0, 0, 0, 1, 1};
	}

	@Override
	public int getOffset() {
		return 0;
	}

	public FiaMatrix getMatrix(int meta) {
		FiaMatrix mat = new FiaMatrix();
		switch (meta - 10) {
			case 2:
				mat = mat.rotateY(180);
				break;
			case 3:
				mat = mat.rotateY(0);
				break;
			case 4:
				mat = mat.rotateY(270);
				break;
			case 5:
				mat = mat.rotateY(90);
				break;
			default:
				break;
		}
		return mat;
	}

	public FiaMatrix getMatrix(IBlockAccess source, int x, int y, int z) {
		int[] core = findCore(source, x, y, z);
		if (core == null) return new FiaMatrix();
		return getMatrix(source.getBlockMetadata(core[0], core[1], core[2]));
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) return new EvFloorTE();
		return null;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess source, int x, int y, int z) {
		FiaBB bb = new FiaBB(
				new FiaMatrix(Vec3.createVectorHelper(0.5D, 0.0D, 0.5D))
						.rotateAlong(getMatrix(source, x, y, z))
						.translate(0.0D, 0.0D, 0.5D)
						.rotateY(180),
				-0.5D, 0.0D, 0.5D, 1.0D, 2.0D / 16.0D
		);
		net.minecraft.util.AxisAlignedBB aabb = bb.toAABB();
		this.setBlockBounds((float) aabb.minX, (float) aabb.minY, (float) aabb.minZ, (float) aabb.maxX, (float) aabb.maxY, (float) aabb.maxZ);
	}

	private boolean isDoorOpen(IBlockAccess world, int x, int y, int z) {
		if (world.getBlockMetadata(x, y, z) >= extra) {
			int[] core = findCore(world, x, y, z);
			if (core != null) {
				TileEntity te = world.getTileEntity(core[0], core[1], core[2]);
				if (te instanceof EvFloorTE && ((EvFloorTE) te).open.cur > 0) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		if (isDoorOpen(world, x, y, z)) {
			return null;
		}
		this.setBlockBoundsBasedOnState(world, x, y, z);
		return AxisAlignedBB.getBoundingBox(x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ);
	}

	@Override
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity) {
		AxisAlignedBB bb = getCollisionBoundingBoxFromPool(world, x, y, z);
		if (bb != null && mask.intersectsWith(bb)) {
			list.add(bb);
		}
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		makeExtra(world, x, y + 1, z);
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
	public int getRenderType() {
		return renderID;
	}
}
