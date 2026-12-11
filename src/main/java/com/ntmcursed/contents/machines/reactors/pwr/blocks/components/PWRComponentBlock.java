package com.ntmcursed.contents.machines.reactors.pwr.blocks.components;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.pwr.PWRDiagnosis;
import com.ntmcursed.dev.LeafiaDebug;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public interface PWRComponentBlock {
	default boolean shouldRenderOnGUI() {
		return false;
	}

	/**
	 * Only control rods and elements may return false (when stacked under a top block).
	 * Returning false makes the block ignored by diagnosis core links.
	 */
	boolean tileEntityShouldCreate(World world, BlockPos pos);

	@Nullable
	default PWRComponentEntity getPWR(World world, BlockPos pos) {
		if (!tileEntityShouldCreate(world, pos)) return null;
		TileEntity entity = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (entity instanceof PWRComponentEntity) {
			return (PWRComponentEntity) entity;
		}
		return null;
	}

	@Nullable
	@Deprecated
	default TileEntity getEntity(World world, BlockPos pos) {
		if (!tileEntityShouldCreate(world, pos)) return null;
		TileEntity entity = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (entity instanceof PWRComponentEntity) {
			return entity;
		}
		return null;
	}

	/**
	 * Start diagnosis (server-side only).
	 */
	default void beginDiagnosis(World world, BlockPos pos, BlockPos trigger) {
		if (world == null || world.isRemote) return;
		PWRDiagnosis.cleanup();
		if (PWRDiagnosis.preventScan.contains(pos)) {
			LeafiaDebug.debugLog(world, "Cancelled possible duplicate diagnosis");
			return;
		}
		PWRDiagnosis diagnosis = new PWRDiagnosis(world, trigger);
		diagnosis.addPosition(pos);
	}
}
