package com.ntmcursed.contents.network.pipe_amat.charger;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.uninos.UniNodespace;
import com.ntmcursed.contents.network.pipe_amat.AmatDuctTE;
import com.ntmcursed.contents.network.pipe_amat.uninos.AmatNet;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

public class AmatDuctChargerTE extends AmatDuctTE implements IEnergyReceiverMK2 {

	public long power = 0L;
	public static long maxPower = 10000L;

	@Override
	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		this.setupPowerPorts(TilePortShapes.around(xCoord, yCoord, zCoord));
		this.updateAllPorts();
		this.receivePower();

		if (canUpdate()) {
			if (this.lastType != this.type) {
				if (this.lastType != null) {
					UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, AmatNet.getProvider(this.lastType));
				}
				this.amatNode = null;
				worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
				this.lastType = this.type;
			}
			if (this.amatNode == null || this.amatNode.expired) {
				if (this.shouldCreateNode()) {
					this.amatNode = (com.ntmcursed.contents.network.pipe_amat.uninos.AmatNode) UniNodespace.getNode(
							worldObj, xCoord, yCoord, zCoord, AmatNet.getProvider(type));
					if (this.amatNode == null || this.amatNode.expired) {
						this.amatNode = this.createNodeAmat(type);
						UniNodespace.createNode(worldObj, this.amatNode);
					}
				}
			}
			if (amatNode != null && amatNode.net != null) {
				long demand = AmatNet.maxPower - amatNode.net.power;
				long transfer = Math.min(power, demand);
				if (transfer > 0L) {
					power -= transfer;
					amatNode.net.power += transfer;
				}
			}
		}
		LeafiaPacket._start(this).__write(31, Long.valueOf(power)).__sendToAffectedClients();
	}

	public void sendTypeUpdatePacket() {
		LeafiaPacket._start(this).__write(30, Integer.valueOf(type.getID())).__sendToAffectedClients();
	}

	@Override
	public void setType(FluidType type) {
		super.setType(type);
		sendTypeUpdatePacket();
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setLong("power", power);
		compound.setInteger("filter", type.getID());
		super.writeToNBT(compound);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("filter")) {
			type = Fluids.fromID(compound.getInteger("filter"));
		}
		power = compound.getLong("power");
	}

	@Override
	public long getPower() {
		return power;
	}

	@Override
	public void setPower(long l) {
		power = l;
	}

	@Override
	public long getMaxPower() {
		return maxPower;
	}

	@Override
	public String getPacketIdentifier() {
		return "AMAT_CHRGR";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 31) {
			power = ((Long) value).longValue();
		} else if (key == 30) {
			type = Fluids.fromID(((Integer) value).intValue());
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) { }

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket._start(this).__write(30, Integer.valueOf(type.getID())).__sendToClient(plr);
	}
}
