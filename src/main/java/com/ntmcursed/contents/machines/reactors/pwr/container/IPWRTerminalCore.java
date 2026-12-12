package com.ntmcursed.contents.machines.reactors.pwr.container;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.Set;

/**
 * Decoupled view of PWR multiblock core state used by {@link PWRTerminalContainer} and {@link PWRTerminalUI}.
 */
public interface IPWRTerminalCore {

	World getWorld();

	TileEntity getCompanion();

	boolean isCoreValidFor(TileEntity terminal);

	Object getRemoteToken();

	IInventory getResourceInventory();

	FluidTank[] getTanks();

	int getCompression();

	int getWarnTicks();

	double getMasterControl();

	double getControlDemand(String name);

	Set<BlockPos> getProjectionPositions();

	Set<BlockPos> getFuelPositions();

	Set<BlockPos> getProjectionControlPositions();

	Set<BlockPos> getControlPositions();

	IInventory getElementInventory(BlockPos fuelPos);

	BlockPos terminalToLocal(TileEntity terminal, BlockPos worldPos);

	void sendRodControlPacket(String nameOrNull, double level);

	void sendCompressionPacket(int nextCompression);
}
