package com.ntmcursed.contents.bomb.chud;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import java.util.UUID;

public class NukeChudTE extends TileEntity {
	public UUID placerID = null;

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("placerMost") && compound.hasKey("placerLeast")) {
			placerID = new UUID(compound.getLong("placerMost"), compound.getLong("placerLeast"));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		if (placerID != null) {
			compound.setLong("placerMost", placerID.getMostSignificantBits());
			compound.setLong("placerLeast", placerID.getLeastSignificantBits());
		}
	}
}
