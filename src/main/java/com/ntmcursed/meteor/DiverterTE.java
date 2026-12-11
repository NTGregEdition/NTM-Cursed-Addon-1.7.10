package com.ntmcursed.meteor;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.block.CursedBlocks;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;

/** Meteor protection beacon: counts down until its placer has been alive long enough, then switches to its lit block and protects the chunks around it. */
public class DiverterTE extends TileEntityLoadedBase {

	String placerName = "";
	long timeRemaining = 124384;
	boolean isError = false;
	private PlayerDeaths data;

	/** Swaps between the lit and the unlit block while keeping this tile entity. */
	void replaceBlock(boolean active) {

		Block target = active ? CursedBlocks.diverter : CursedBlocks.diverter_unlit;
		if(worldObj.getBlock(xCoord, yCoord, zCoord) == target) return;

		worldObj.setBlock(xCoord, yCoord, zCoord, target, 0, 2);
		this.validate();
		worldObj.setTileEntity(xCoord, yCoord, zCoord, this);
	}

	@Override
	public void updateEntity() {

		if(worldObj.isRemote) return;

		isError = placerName.isEmpty();
		if(data == null) data = PlayerDeaths.forWorld(worldObj);

		Long timestamp = data.timestamps.get(placerName);
		timeRemaining = 20L * CursedConfig.meteorDiverterMinAliveTime - (worldObj.getTotalWorldTime() - (timestamp == null ? 0L : timestamp));
		if(isError) timeRemaining = Math.max(timeRemaining, 1L);

		replaceBlock(timeRemaining <= 0);
		networkPackNT(250);
		worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
	}

	@Override
	public void serialize(ByteBuf buf) {
		super.serialize(buf);
		buf.writeLong(timeRemaining);
		buf.writeBoolean(isError);
		BufferUtil.writeString(buf, placerName);
	}

	@Override
	public void deserialize(ByteBuf buf) {
		super.deserialize(buf);
		timeRemaining = buf.readLong();
		isError = buf.readBoolean();
		placerName = BufferUtil.readString(buf);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setString("placer", placerName);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		if(nbt.hasKey("placer")) placerName = nbt.getString("placer");
	}
}
