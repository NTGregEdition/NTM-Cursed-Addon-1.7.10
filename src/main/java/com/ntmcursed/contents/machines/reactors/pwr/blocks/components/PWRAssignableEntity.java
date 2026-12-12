package com.ntmcursed.contents.machines.reactors.pwr.blocks.components;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;

public abstract class PWRAssignableEntity extends TileEntityLoadedBase implements PWRComponentEntity, LeafiaPacketReceiver {
	protected BlockPos corePos = null;
	protected PWRData data = null;
	private boolean clientValidated = false;
	private int[] lastInFluidIds = new int[0];
	private int[] lastOutFluidIds = new int[0];

	@Override
	public boolean canAssignCore() {
		return true;
	}

	@Override
	public void setCoreLink(@Nullable BlockPos pos) {
		corePos = pos;
	}

	@Override
	public PWRData getCoreByCorePos() {
		return PWRComponentEntity.getCoreFromPos(worldObj, corePos);
	}

	@Override
	public void assignCore(@Nullable PWRData data) {
		if (this.data != data) {
			PWRData.addDataToPacket(LeafiaPacket._start(this), data).__sendToAffectedClients();
		}
		this.data = data;
	}

	@Override
	public PWRData getCore() {
		return data;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		if (compound.hasKey("corePosX")) {
			corePos = new BlockPos(
				compound.getInteger("corePosX"),
				compound.getInteger("corePosY"),
				compound.getInteger("corePosZ")
			);
		}
		super.readFromNBT(compound);
		if (compound.hasKey("data")) {
			data = new PWRData(this);
			data.readFromNBT(compound);
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		if (corePos != null) {
			compound.setInteger("corePosX", corePos.getX());
			compound.setInteger("corePosY", corePos.getY());
			compound.setInteger("corePosZ", corePos.getZ());
		}
		if (data != null) {
			data.writeToNBT(compound);
		}
		super.writeToNBT(compound);
	}

	@Override
	public void invalidate() {
		clientValidated = false;
		super.invalidate();
		if (this.data != null) {
			this.data.invalidate(worldObj);
		}
	}

	@Override
	public void onChunkUnload() {
		clientValidated = false;
		super.onChunkUnload();
	}

	@Override
	public void updateEntity() {
		if (worldObj != null && worldObj.isRemote && !clientValidated) {
			clientValidated = true;
			LeafiaPacket._validate(this);
		}
		if (this.data != null) {
			this.data.update();
		}
	}

	protected void updateFluidConnections(@Nullable PWRData core) {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		if (core == null) {
			if (fluidInPorts != null || fluidOutPorts != null) {
				destroyAllPorts();
				fluidInPorts = null;
				fluidOutPorts = null;
				lastInFluidIds = new int[0];
				lastOutFluidIds = new int[0];
			}
			return;
		}
		FluidTank[] recvTanks = (this instanceof IFluidStandardReceiverMK2) ? ((IFluidStandardReceiverMK2) this).getReceivingTanks() : FluidTank.EMPTY_ARRAY;
		FluidTank[] sendTanks = (this instanceof IFluidStandardSenderMK2) ? ((IFluidStandardSenderMK2) this).getSendingTanks() : FluidTank.EMPTY_ARRAY;
		boolean rebuild = (fluidInPorts == null ? 0 : fluidInPorts.length) != recvTanks.length
			|| (fluidOutPorts == null ? 0 : fluidOutPorts.length) != sendTanks.length
			|| lastInFluidIds.length != recvTanks.length
			|| lastOutFluidIds.length != sendTanks.length;
		if (!rebuild) {
			for (int i = 0; i < recvTanks.length; i++) {
				if (lastInFluidIds[i] != recvTanks[i].getTankType().getID()) {
					rebuild = true;
					break;
				}
			}
		}
		if (!rebuild) {
			for (int i = 0; i < sendTanks.length; i++) {
				if (lastOutFluidIds[i] != sendTanks[i].getTankType().getID()) {
					rebuild = true;
					break;
				}
			}
		}
		if (rebuild) {
			destroyAllPorts();
			fluidInPorts = null;
			fluidOutPorts = null;
			setupFluidPorts(TilePortShapes.around(xCoord, yCoord, zCoord));
			lastInFluidIds = new int[recvTanks.length];
			for (int i = 0; i < recvTanks.length; i++) {
				lastInFluidIds[i] = recvTanks[i].getTankType().getID();
			}
			lastOutFluidIds = new int[sendTanks.length];
			for (int i = 0; i < sendTanks.length; i++) {
				lastOutFluidIds[i] = sendTanks[i].getTankType().getID();
			}
		}
		updatePortFIFO();
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 31) {
			if (data != null && value instanceof NBTTagCompound) {
				data.readFromNBT((NBTTagCompound) value);
			} else {
				data = PWRData.tryLoadFromPacket(this, value);
			}
		}
		if (this.data != null) {
			this.data.onReceivePacketLocal(key, value);
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (this.data != null) {
			this.data.onReceivePacketServer(key, value, plr);
		}
	}

	protected LeafiaPacket addDataToPacket(LeafiaPacket packet) {
		if (this.data != null) {
			PWRData.addDataToPacket(packet, this.data);
		}
		return packet;
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket packet = LeafiaPacket._start(this);
		addDataToPacket(packet);
		packet.__sendToClient(plr);
	}
}
