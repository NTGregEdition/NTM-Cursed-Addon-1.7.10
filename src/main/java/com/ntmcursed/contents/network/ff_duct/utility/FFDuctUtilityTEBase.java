package com.ntmcursed.contents.network.ff_duct.utility;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;

import java.util.List;

/**
 * Shared tile entity base for inline Forge Fluid utility blocks (pump, converter, filter).
 */
public abstract class FFDuctUtilityTEBase extends TileEntityLoadedBase implements LeafiaPacketReceiver {

	protected FluidType type = Fluids.NONE;

	public void setType(FluidType type) {
		this.type = type != null ? type : Fluids.NONE;
		this.markDirty();
		if (worldObj != null && !worldObj.isRemote) {
			sendTypeUpdatePacket();
		}
	}

	public FluidType getType() {
		return type;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		FluidType loaded = Fluids.fromID(compound.getInteger("fluid"));
		type = loaded != null ? loaded : Fluids.NONE;
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setInteger("fluid", type.getID());
		super.writeToNBT(compound);
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound compound = new NBTTagCompound();
		writeToNBT(compound);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, compound);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
		readFromNBT(pkt.func_148857_g());
	}

	public void addInfo(List<String> info) {
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 31) {
			FluidType loaded = Fluids.fromID((Integer) value);
			type = loaded != null ? loaded : Fluids.NONE;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket._start(this).__write(31, type.getID()).__sendToClient(plr);
	}

	public void sendTypeUpdatePacket() {
		if (worldObj != null && !worldObj.isRemote) {
			LeafiaPacket._start(this).__write(31, type.getID()).__sendToAffectedClients();
		}
	}
}
