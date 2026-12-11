package com.ntmcursed.contents.machines.elevators;

import api.hbm.energymk2.IEnergyConductorMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.Nodespace;
import com.hbm.util.Compat;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.contents.machines.elevators.weight.EvWeightEntity;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EvPulleyTE extends TileEntity implements IEnergyReceiverMK2, LeafiaPacketReceiver {
	public ElevatorEntity elevator;
	public EvWeightEntity counterweight;
	public double setupDistCabin = -1;
	public double setupDistWeight = -1;
	public static long consumption = 10;
	long power = 0;
	boolean loaded = true;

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
			ForgeDirection portOffset = face.getOpposite().getRotation(ForgeDirection.UP);
			trySubscribePower(worldObj, xCoord + portOffset.offsetX, yCoord - 1, zCoord + portOffset.offsetZ, ForgeDirection.DOWN);
			if (power >= consumption) {
				power -= consumption;
			}
			LeafiaPacket._start(this).__write(0, power).__sendToAffectedClients();
		}
	}

	private void trySubscribePower(World world, int x, int y, int z, ForgeDirection dir) {
		TileEntity te = Compat.getTileStandard(world, x, y, z);
		if (te instanceof IEnergyConductorMK2) {
			IEnergyConductorMK2 con = (IEnergyConductorMK2) te;
			if (!con.canConnect(dir.getOpposite())) {
				return;
			}
			Nodespace.PowerNode node = Nodespace.getNode(world, x, y, z);
			if (node != null && node.hasValidNet()) {
				node.net.addReceiver(this);
			}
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
	public boolean isLoaded() {
		return loaded;
	}

	@Override
	public void onChunkUnload() {
		super.onChunkUnload();
		loaded = false;
	}

	@Override
	public void invalidate() {
		super.invalidate();
		loaded = false;
	}

	@Override
	public void validate() {
		super.validate();
		loaded = true;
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
