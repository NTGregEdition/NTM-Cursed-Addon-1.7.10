package com.ntmcursed.meteor;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/** When each player last died, in world ticks. The meteor beacon only works while its placer has outlived the configured time. */
public class PlayerDeaths extends WorldSavedData {

	private static final String KEY = "ntmcursed_player_deaths";

	public final Map<String, Long> timestamps = new HashMap<String, Long>();

	public PlayerDeaths() {
		super(KEY);
	}

	public PlayerDeaths(String key) {
		super(key);
	}

	public static PlayerDeaths forWorld(World world) {
		PlayerDeaths data = (PlayerDeaths) world.perWorldStorage.loadData(PlayerDeaths.class, KEY);
		if(data == null) {
			data = new PlayerDeaths();
			world.perWorldStorage.setData(KEY, data);
		}
		return data;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		timestamps.clear();
		NBTTagList list = nbt.getTagList("deaths", 10);
		for(int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound entry = list.getCompoundTagAt(i);
			timestamps.put(entry.getString("name"), entry.getLong("time"));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		NBTTagList list = new NBTTagList();
		for(Map.Entry<String, Long> entry : timestamps.entrySet()) {
			NBTTagCompound tag = new NBTTagCompound();
			tag.setString("name", entry.getKey());
			tag.setLong("time", entry.getValue());
			list.appendTag(tag);
		}
		nbt.setTag("deaths", list);
	}
}
