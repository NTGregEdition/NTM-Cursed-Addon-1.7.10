package com.ntmcursed.savedata;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

/**
 * Per-world record of each player's most recent death timestamp (world ticks).
 */
public class PlayerDeathsSavedData extends WorldSavedData {
	public static final String key = "leafiaPlayerDeaths";
	public final Map<String, Long> timestamps = new HashMap<String, Long>();

	public PlayerDeathsSavedData() {
		super(key);
	}

	public PlayerDeathsSavedData(String name) {
		super(name);
	}

	public static PlayerDeathsSavedData forWorld(World world) {
		PlayerDeathsSavedData data = (PlayerDeathsSavedData) world.perWorldStorage.loadData(PlayerDeathsSavedData.class, key);
		if (data == null) {
			data = new PlayerDeathsSavedData(key);
			world.perWorldStorage.setData(key, data);
		}
		return data;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void readFromNBT(NBTTagCompound nbt) {
		timestamps.clear();
		Set<String> keys = nbt.func_150296_c();
		for (String s : keys) {
			timestamps.put(s, nbt.getLong(s));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		for (Entry<String, Long> entry : timestamps.entrySet()) {
			compound.setLong(entry.getKey(), entry.getValue());
		}
	}
}
