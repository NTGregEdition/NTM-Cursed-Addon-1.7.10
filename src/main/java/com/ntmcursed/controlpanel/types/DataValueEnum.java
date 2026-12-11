package com.ntmcursed.controlpanel.types;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Objects;

public class DataValueEnum<T extends Enum<T>> extends DataValue {

	public Enum<T> value;
	public Class<T> enumClass;

	@SuppressWarnings("unchecked")
	public DataValueEnum(Enum<T> e) {
		value = e;
		if (e != null) {
			enumClass = (Class<T>) e.getClass();
		}
	}

	@Override
	public float getNumber() {
		return value == null ? 0 : value.ordinal();
	}

	@Override
	public boolean getBoolean() {
		return value != null && "true".equalsIgnoreCase(value.toString());
	}

	@Override
	public String toString() {
		return value == null ? "null" : value.toString();
	}

	@Override
	@SuppressWarnings("unchecked")
	public <E extends Enum<E>> E getEnum(Class<E> clazz) {
		if (clazz == enumClass) {
			return (E) value;
		} else {
			return clazz.getEnumConstants()[0];
		}
	}

	@Override
	public DataType getType() {
		return DataType.ENUM;
	}

	public T[] getPossibleValues() {
		return enumClass.getEnumConstants();
	}

	@Override
	@SuppressWarnings("unchecked")
	public DataValue copy() {
		return new DataValueEnum<T>((Enum<T>) value);
	}

	@Override
	public NBTBase writeToNBT() {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setString("clazz", enumClass.getName());
		tag.setInteger("ordinal", value.ordinal());
		return tag;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void readFromNBT(NBTBase nbt) {
		NBTTagCompound tag = (NBTTagCompound) nbt;
		String clazzName = tag.getString("clazz");
		if ("net.minecraft.item.EnumDyeColor".equals(clazzName) || "com.hbm.inventory.control_panel.types.EnumDyeColor".equals(clazzName)) {
			this.enumClass = (Class<T>) EnumDyeColor.class;
		} else if ("net.minecraft.util.EnumFacing".equals(clazzName)) {
			this.enumClass = (Class<T>) ForgeDirection.class;
		} else {
			try {
				this.enumClass = (Class<T>) Class.forName(clazzName);
			} catch (ClassNotFoundException e) {
				throw new RuntimeException(e);
			}
		}
		T[] constants = this.enumClass.getEnumConstants();
		int ord = tag.getInteger("ordinal");
		if (ord < 0 || ord >= constants.length) ord = 0;
		this.value = constants[ord];
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof DataValueEnum<?>)) return false;
		DataValueEnum<?> other = (DataValueEnum<?>) obj;
		return Objects.equals(value, other.value) && Objects.equals(enumClass, other.enumClass);
	}

	@Override
	public int hashCode() {
		return Objects.hash(value, enumClass);
	}
}
