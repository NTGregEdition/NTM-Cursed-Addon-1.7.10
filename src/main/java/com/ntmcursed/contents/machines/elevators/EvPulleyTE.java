package com.ntmcursed.contents.machines.elevators;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.contents.machines.elevators.weight.EvWeightEntity;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

public class EvPulleyTE extends TileEntityLoadedBase implements IEnergyReceiverMK2, LeafiaPacketReceiver {
	public ElevatorEntity elevator;
	public EvWeightEntity counterweight;
	public double setupDistCabin = -1;
	public double setupDistWeight = -1;
	public static long consumption = 10;
	long power = 0;

	@Override
	public void updateEntity() {
		if (worldObj != null && !worldObj.isRemote) {
			if (elevator != null) {
				if (!elevator.isEntityAlive()) {
					setupDistCabin = -1;
					elevator = null;
				}
			}
			if (counterweight != null) {
				if (!counterweight.isEntityAlive()) {
					setupDistWeight = -1;
					counterweight = null;
				}
			}
			if (counterweight != null && elevator != null) {
				double distEv = yCoord - elevator.posY;
				double offset = distEv - setupDistCabin;
				counterweight.posY = yCoord - setupDistWeight + offset;
			}
			ForgeDirection face = ForgeDirection.getOrientation(getBlockMetadata() - 10);
			if (face != ForgeDirection.UNKNOWN) {
				if (this.powerPorts == null) {
					ForgeDirection portOffset = face.getOpposite().getRotation(ForgeDirection.UP);
					int portX = xCoord + portOffset.offsetX;
					int portZ = zCoord + portOffset.offsetZ;
					setupPowerPorts(new TilePort.PortDef[] {
							TilePort.PortDef.make(portX, yCoord, portZ, ForgeDirection.DOWN)
					});
				}
				updateAllPorts();
				receivePower();
			}
			if (power >= consumption) {
				power -= consumption;
			}
			LeafiaPacket._start(this).__write(0, power).__sendToAffectedClients();
		}
	}

	@Override
	public void setPower(long power) {
		this.power = power;
	}

	@Override
	public long getPower() {
		return power;
	}

	@Override
	public long getMaxPower() {
		return consumption * 5;
	}

	@Override
	public void validate() {
		super.validate();
		this.isLoaded = true;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		if (compound.hasKey("setupDistCabin")) {
			setupDistCabin = compound.getDouble("setupDistCabin");
		}
		if (compound.hasKey("setupDistWeight")) {
			setupDistWeight = compound.getDouble("setupDistWeight");
		}
		power = compound.getLong("power");
		super.readFromNBT(compound);
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setDouble("setupDistCabin", setupDistCabin);
		compound.setDouble("setupDistWeight", setupDistWeight);
		compound.setLong("power", power);
		super.writeToNBT(compound);
	}

	@Override
	public double affectionRange() {
		return 256;
	}

	@Override
	public String getPacketIdentifier() {
		return "EV_PULLEY";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0) {
			power = (Long) value;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}
}
