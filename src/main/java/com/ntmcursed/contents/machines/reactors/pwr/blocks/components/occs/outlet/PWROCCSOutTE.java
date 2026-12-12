package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.occs.outlet;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRAssignableEntity;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;

public class PWROCCSOutTE extends PWRAssignableEntity implements IFluidStandardReceiverMK2, IFluidStandardSenderMK2 {
	public PWRData getLinkedCoreDiagnosis() {
		PWRData data = getCoreByCorePos();
		if (data == null && worldObj != null) {
			Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
			if (block instanceof PWRComponentBlock) {
				BlockPos pos = new BlockPos(xCoord, yCoord, zCoord);
				((PWRComponentBlock) block).beginDiagnosis(worldObj, pos, pos);
				data = getCoreByCorePos();
			}
		}
		return data;
	}

	@Override
	public FluidTank[] getReceivingTanks() {
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public FluidTank[] getSendingTanks() {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return new FluidTank[]{
				core.tanks[7],
				core.tanks[6]
			};
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public FluidTank[] getAllTanks() {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return core.tanks;
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (worldObj != null && !worldObj.isRemote) {
			updateFluidConnections(getCoreByCorePos());
		}
	}

	@Override
	public void onDiagnosis() {
		LeafiaPacket._start(this).__write(0, corePos).__sendToAffectedClients();
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0) {
			corePos = (BlockPos) value;
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "PWR_OCCS_OUT";
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		addDataToPacket(LeafiaPacket._start(this).__write(0, corePos)).__sendToClient(plr);
	}
}
