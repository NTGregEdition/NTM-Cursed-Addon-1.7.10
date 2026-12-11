package com.ntmcursed.controlpanel.types;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class DataValueComposite extends DataValue {
	final Map<String, String> dataMap = new HashMap<String, String>();

	@Override
	public float getNumber() {
		return 0;
	}

	@Override
	public boolean getBoolean() {
		return false;
	}

	@Override
	public String toString() {
		return "< PACKED >";
	}

	@Override
	public String getValueOf(String key) {
		String val = dataMap.get(key);
		return val != null ? val : "";
	}

	@Override
	public void setValueOf(String key, String value) {
		if (key == null || key.trim().isEmpty()) return;
		if (value == null || value.trim().isEmpty()) {
			dataMap.remove(key);
		} else {
			dataMap.put(key, value);
		}
	}

	@Override
	public Set<String> values() {
		return dataMap.keySet();
	}

	@Override
	public DataType getType() {
		return DataType.COMPOSITE;
	}

	@Override
	public <E extends Enum<E>> E getEnum(Class<E> clazz) {
		throw new UnsupportedOperationException("DataValueComposite has no enum representation");
	}

	@Override
	public DataValue copy() {
		DataValueComposite data = new DataValueComposite();
		data.dataMap.putAll(dataMap);
		return data;
	}

	@Override
	public NBTBase writeToNBT() {
		NBTTagCompound compound = new NBTTagCompound();
		for (Entry<String, String> entry : dataMap.entrySet()) {
			compound.setString(entry.getKey(), entry.getValue());
		}
		return compound;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void readFromNBT(NBTBase nbt) {
		if (nbt instanceof NBTTagCompound) {
			NBTTagCompound compound = (NBTTagCompound) nbt;
			dataMap.clear();
			for (String s : (Set<String>) compound.func_150296_c()) {
				dataMap.put(s, compound.getString(s));
			}
		}
	}

	public Map<String, String> snapshot() {
		return new HashMap<String, String>(dataMap);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof DataValueComposite)) return false;
		return dataMap.equals(((DataValueComposite) obj).dataMap);
	}

	@Override
	public int hashCode() {
		return dataMap.hashCode();
	}
}
