package com.ntmcursed.contents.machines.elevators;

import com.hbm.handler.MultiblockHandlerXR;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.math.FiaBB;
import com.ntmcursed.dev.math.FiaMatrix;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EvShaft extends AddonBlockDummyable {
	public EvShaft(Material materialIn, String s) {
		super(materialIn, s);
		setBlockTextureName("hbm:block_steel");
	}

	@Override
	public int[] getDimensions() {
		return new int[]{0, 0, 0, 0, 0, 0};
	}

	@Override
	public int getOffset() {
		return 0;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		if (meta >= 12) return new EvShaftTE();
		return null;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{0, 0, 0, 0, -2, 2}, this, dir);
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
	public void setBlockBoundsBasedOnState(IBlockAccess source, int x, int y, int z) {
		int meta = source.getBlockMetadata(x, y, z);
		int ang = meta >= 12 ? 90 : -90;
		FiaBB bb = new FiaBB(
				new FiaMatrix(Vec3.createVectorHelper(0.5D, 0.0D, 0.5D))
						.rotateAlong(getMatrix(source, x, y, z))
						.rotateY(ang)
						.translate(0.0D, 0.0D, -0.5D + 2.0D / 16.0D)
						.rotateY(180),
				-0.5D, 0.0D, 0.5D, 1.0D, 1.0D / 16.0D
		);
		net.minecraft.util.AxisAlignedBB aabb = bb.toAABB();
		this.setBlockBounds((float) aabb.minX, (float) aabb.minY, (float) aabb.minZ, (float) aabb.maxX, (float) aabb.maxY, (float) aabb.maxZ);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		super.breakBlock(world, x, y, z, block, meta);
		ForgeDirection face;
		switch (meta - 10) {
			case 2:
				face = ForgeDirection.SOUTH;
				break;
			case 3:
				face = ForgeDirection.NORTH;
				break;
			case 4:
				face = ForgeDirection.EAST;
				break;
			case 5:
				face = ForgeDirection.WEST;
				break;
			default:
				return;
		}
		ForgeDirection rot = face.getRotation(ForgeDirection.UP);
		int bx = x + rot.offsetX * 2;
		int bz = z + rot.offsetZ * 2;
		if (world.getBlock(bx, y, bz) instanceof EvShaft) {
			world.setBlockToAir(bx, y, bz);
		}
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
