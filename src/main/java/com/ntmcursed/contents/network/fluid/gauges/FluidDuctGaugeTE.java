package com.ntmcursed.contents.network.fluid.gauges;

import api.hbm.fluidmk2.FluidNetMK2;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.network.fluid.FluidDuctEquipmentTE;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public class FluidDuctGaugeTE extends FluidDuctEquipmentTE implements IControllable {

	private final long[] fills = new long[20];
	public long maximum = 10000L;
	private int needle = 0;
	public int local_dialRand = 0;
	public long fillPerSec = 0L;

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (worldObj == null) {
			return;
		}
		if (!worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
			needle = Math.floorMod(needle + 1, 20);
			fills[needle] = 0L;
			if (node != null && node.net != null && getType() != Fluids.NONE) {
				fills[needle] = ((FluidNetMK2) node.net).fluidTracker;
			}
			long sum = 0L;
			for (long fill : fills) {
				sum += fill;
			}
			fillPerSec = sum;
			LeafiaPacket._start(this)
					.__write(0, Long.valueOf(sum))
					.__write(1, Long.valueOf(maximum))
					.__sendToAffectedClients();
		} else {
			local_dialRand = worldObj.rand.nextInt(5);
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("perSecSmooth", new DataValueFloat(fillPerSec));
		return map;
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0) {
			fillPerSec = ((Long) value).longValue();
		} else if (key == 1) {
			maximum = ((Long) value).longValue();
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (key == 0 && value instanceof Long) {
			long val = ((Long) value).longValue();
			if (val > 0L) {
				maximum = val;
				markDirty();
			}
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("maximum")) {
			long loaded = compound.getLong("maximum");
			if (loaded > 0L) {
				maximum = loaded;
			}
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setLong("maximum", maximum);
		super.writeToNBT(compound);
	}

	@Override
	public String getPacketIdentifier() {
		return "DUCT_GAUGE";
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(xCoord, yCoord, zCoord);
	}

	@Override
	public World getControlWorld() {
		return worldObj;
	}

	@Override
	public void validate() {
		super.validate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
		}
	}

	@Override
	public void invalidate() {
		super.invalidate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
	}

	@Override
	public void onChunkUnload() {
		super.onChunkUnload();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
	}
}
