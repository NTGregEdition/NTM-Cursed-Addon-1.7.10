package com.ntmcursed.contents.network.fluid.valves;

import com.hbm.uninos.UniNodespace;
import com.ntmcursed.contents.network.fluid.FluidDuctEquipmentTE;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import net.minecraft.nbt.NBTTagCompound;

public class FluidDuctValveTE extends FluidDuctEquipmentTE {

	public boolean open = false;
	private boolean wasOpen = false;
	public int local_angle = 0;
	public int local_angle_last = 0;

	@Override
	public boolean shouldCreateNode() {
		return open;
	}

	public void close() {
		if (node != null) {
			UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, this.getType().getNetworkProvider());
			this.node = null;
		}
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (worldObj == null) {
			return;
		}
		if (!worldObj.isRemote) {
			if (wasOpen && !open) {
				close();
			}
			wasOpen = open;
			LeafiaPacket._start(this).__write(0, Boolean.valueOf(open)).__sendToAffectedClients();
		} else {
			local_angle_last = local_angle;
			if (open && local_angle < 10) {
				local_angle++;
			}
			if (!open && local_angle > 0) {
				local_angle--;
			}
		}
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0) {
			open = ((Boolean) value).booleanValue();
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setBoolean("open", open);
		super.writeToNBT(compound);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		open = compound.getBoolean("open");
		wasOpen = open;
	}

	@Override
	public String getPacketIdentifier() {
		return "DUCT_VALVE";
	}
}
