package com.ntmcursed.contents.machines.reactors.pwr.blocks.components;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public interface PWRComponentEntity {
	@Nullable
	static PWRData getCoreFromPos(World world, @Nullable BlockPos corePos) {
		if (corePos != null && world != null) {
			Block block = world.getBlock(corePos.getX(), corePos.getY(), corePos.getZ());
			if (block instanceof PWRComponentBlock) {
				if (((PWRComponentBlock) block).tileEntityShouldCreate(world, corePos)) {
					TileEntity entity = world.getTileEntity(corePos.getX(), corePos.getY(), corePos.getZ());
					if (entity instanceof PWRComponentEntity) {
						return ((PWRComponentEntity) entity).getCore();
					}
				}
			}
		}
		return null;
	}

	void setCoreLink(@Nullable BlockPos pos);

	@Nullable
	PWRData getCoreByCorePos();

	void assignCore(@Nullable PWRData data);

	PWRData getCore();

	default void onDiagnosis() {
	}

	default boolean canAssignCore() {
		return false;
	}
}
