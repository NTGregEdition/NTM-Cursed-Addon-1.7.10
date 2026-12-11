package com.ntmcursed.dev;

import com.hbm.inventory.fluid.tank.FluidTank;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

@Deprecated
public class NTMFNBT {
	private static final Map<FluidTank, NBTTagCompound> TANK_NBT =
		Collections.synchronizedMap(new WeakHashMap<FluidTank, NBTTagCompound>());

	public static NBTTagCompound getNBT(FluidTank tank) {
		return TANK_NBT.get(tank);
	}

	public static void setNBT(FluidTank tank, NBTTagCompound nbt) {
		if (nbt == null) {
			TANK_NBT.remove(tank);
		} else {
			TANK_NBT.put(tank, nbt);
		}
	}

	public static boolean areTagsCompatible(FluidTank sending, FluidTank receiving) {
		NBTTagCompound sendingTag = getNBT(sending);
		NBTTagCompound receivingTag = getNBT(receiving);
		if (receivingTag == null) return true;
		return receivingTag.equals(sendingTag);
	}

	public static void transferTags(FluidTank sending, FluidTank receiving) {
		NBTTagCompound sendingTag = getNBT(sending);
		NBTTagCompound receivingTag = getNBT(receiving);
		if (receivingTag == null && sendingTag != null) {
			receivingTag = new NBTTagCompound();
			for (Object keyObj : sendingTag.func_150296_c()) {
				String s = (String) keyObj;
				receivingTag.setTag(s, sendingTag.getTag(s).copy());
			}
			setNBT(receiving, receivingTag);
		}
	}
}
