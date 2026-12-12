package com.ntmcursed.contents.debug.fluid_voider;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

public class VoiderTE extends TileEntityLoadedBase implements IFluidStandardReceiverMK2, LeafiaPacketReceiver {
	public FluidTank buffer = new FluidTank(Fluids.SPENTSTEAM, Integer.MAX_VALUE);

	@Override
	public FluidTank[] getReceivingTanks() {
		return new FluidTank[]{buffer};
	}

	@Override
	public FluidTank[] getAllTanks() {
		return new FluidTank[]{buffer};
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			setupFluidInPorts(getReceivingTanks(), TilePort.PortDef.make(xCoord, yCoord, zCoord, ForgeDirection.VALID_DIRECTIONS));
			receiveFluid(getReceivingTanks());
			LeafiaPacket._start(this)
					.__write(0, buffer.getTankType().getName())
					.__write(1, buffer.getFill())
					.__sendToAffectedClients();
			buffer.setFill(0);
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		buffer.readFromNBT(compound, "buffer");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		buffer.writeToNBT(compound, "buffer");
		super.writeToNBT(compound);
	}

	@Override
	public String getPacketIdentifier() {
		return "DEBUG_VOIDER";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0 && value instanceof String) {
			buffer.setTankType(Fluids.fromName((String) value));
		} else if (key == 1 && value instanceof Integer) {
			buffer.setFill((Integer) value);
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}
}
