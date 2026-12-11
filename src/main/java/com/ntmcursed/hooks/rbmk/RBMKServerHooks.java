package com.ntmcursed.hooks.rbmk;

import com.hbm.blocks.fluid.CoriumFinite;
import com.hbm.blocks.machine.rbmk.RBMKDebris;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.rbmk.debris.RBMKDebrisSmokeTE;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.interfaces.rbmk.IMixinTileEntityRBMKControlAuto;
import com.ntmcursed.passive.LeafiaPassiveServer;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Queue;
import java.util.Set;

/** Server-side helpers invoked by RBMK mixins (kept out of com.ntmcursed.mixin.*). */
public final class RBMKServerHooks {

	private RBMKServerHooks() {
	}

	public static void acknowledgeAutoRods(World world, int x, int y, int z, boolean all, IMixinTileEntityRBMKControlAuto self) {
		self.leafia$setScrammed(false);
		if (!all || world == null) {
			return;
		}
		Set<TileEntityRBMKBase> visited = Collections.newSetFromMap(new IdentityHashMap<TileEntityRBMKBase, Boolean>());
		Queue<BlockPos> queue = new ArrayDeque<BlockPos>();
		queue.add(new BlockPos(x, y, z));

		int safetyLimit = 50000;
		while (!queue.isEmpty() && safetyLimit > 0) {
			safetyLimit--;
			BlockPos current = queue.poll();
			if (!world.blockExists(current.getX(), current.getY(), current.getZ())) {
				continue;
			}
			TileEntity te = world.getTileEntity(current.getX(), current.getY(), current.getZ());
			if (te instanceof TileEntityRBMKBase) {
				TileEntityRBMKBase rbmk = (TileEntityRBMKBase) te;
				if (visited.add(rbmk)) {
					if (rbmk instanceof IMixinTileEntityRBMKControlAuto) {
						((IMixinTileEntityRBMKControlAuto) rbmk).leafia$setScrammed(false);
						rbmk.markDirty();
					}
					queue.add(current.add(1, 0, 0));
					queue.add(current.add(-1, 0, 0));
					queue.add(current.add(0, 0, 1));
					queue.add(current.add(0, 0, -1));
				}
			}
		}
	}

	public static void scramConsoleAutoRods(World world, int targetX, int targetY, int targetZ) {
		if (world == null) {
			return;
		}
		for (int i = -7; i <= 7; i++) {
			for (int j = -7; j <= 7; j++) {
				int x = targetX + i;
				int z = targetZ + j;
				if (!world.blockExists(x, targetY, z)) {
					continue;
				}
				TileEntity te = world.getTileEntity(x, targetY, z);
				if (te instanceof IMixinTileEntityRBMKControlAuto) {
					((IMixinTileEntityRBMKControlAuto) te).leafia$setScrammed(true);
					te.markDirty();
				}
			}
		}
	}

	public static void onDebrisBreakBlock(final World world, final int x, final int y, final int z,
			final double vx, final double vy, final double vz) {
		final int upY = y + 1;
		if (world.rand.nextInt(5) == 0) {
			fallBlock(world, x, upY, z, vx, vy, vz, true, 0);
		} else {
			LeafiaPassiveServer.queueFunction(new Runnable() {
				@Override
				public void run() {
					fallBlock(world, x, upY, z, vx, vy, vz, true, 0);
				}
			});
		}
	}

	private static void fallBlock(final World world, final int x, final int y, final int z,
			final double vx, final double vy, final double vz, final boolean applyVelocity, final int count) {
		if (world == null || world.isRemote || !world.blockExists(x, y, z)) {
			return;
		}
		Block below = world.getBlock(x, y - 1, z);
		if (!below.getMaterial().isSolid()) {
			boolean fallNextBlock = false;
			Block block = world.getBlock(x, y, z);
			int meta = world.getBlockMetadata(x, y, z);
			if (LeafiaUtil.isSolidVisibleCube(world, x, y, z) && count < 5) {
				final EntityFallingBlock fallingBlock = new EntityFallingBlock(world, x + 0.5D, y, z + 0.5D, block, meta);
				// In 1.7.10, field_145812_b (fallTime) == 1 destroys the entity if the block is already air on tick 1; starting at 1 increments to 2 before that check.
				fallingBlock.field_145812_b = 1;
				if (applyVelocity) {
					fallingBlock.motionX = vx;
					fallingBlock.motionY = vy;
					fallingBlock.motionZ = vz;
				}
				world.setBlockToAir(x, y, z);
				LeafiaPassiveServer.queueFunction(new Runnable() {
					@Override
					public void run() {
						world.spawnEntityInWorld(fallingBlock);
					}
				});
				fallNextBlock = true;
			} else if (block.getMaterial() != Material.air && !block.isAir(world, x, y, z)) {
				fallNextBlock = true;
				world.setBlockToAir(x, y, z);
			}
			if (fallNextBlock) {
				LeafiaPassiveServer.queueFunction(new Runnable() {
					@Override
					public void run() {
						fallBlock(world, x, y + 1, z, 0.0D, 0.0D, 0.0D, false, count + 1);
					}
				});
			}
		}
	}

	public static void onRBMKMeltdown(World world, TileEntityRBMKBase origin, Collection<TileEntityRBMKBase> columns, Block pribrisSmoke) {
		if (world == null || pribrisSmoke == null) {
			return;
		}
		int minX = origin.xCoord;
		int maxX = origin.xCoord;
		int minZ = origin.zCoord;
		int maxZ = origin.zCoord;
		if (columns != null && !columns.isEmpty()) {
			for (TileEntityRBMKBase rbmk : columns) {
				if (rbmk.xCoord < minX) minX = rbmk.xCoord;
				if (rbmk.xCoord > maxX) maxX = rbmk.xCoord;
				if (rbmk.zCoord < minZ) minZ = rbmk.zCoord;
				if (rbmk.zCoord > maxZ) maxZ = rbmk.zCoord;
			}
		}
		int avgX = minX + (maxX - minX) / 2;
		int avgZ = minZ + (maxZ - minZ) / 2;
		float scale = ((maxX - minX) + (maxZ - minZ)) / 2.0F / 2.0F;
		for (int y = origin.yCoord + RBMKDials.getColumnHeight(world) + 1; y >= 0; y--) {
			Block block = world.getBlock(avgX, y, avgZ);
			if (block instanceof RBMKDebris || block instanceof CoriumFinite) {
				world.setBlock(avgX, y, avgZ, pribrisSmoke, 0, 3);
				TileEntity te = world.getTileEntity(avgX, y, avgZ);
				if (te instanceof RBMKDebrisSmokeTE) {
					((RBMKDebrisSmokeTE) te).setScale(scale);
				}
				break;
			}
		}
	}
}
