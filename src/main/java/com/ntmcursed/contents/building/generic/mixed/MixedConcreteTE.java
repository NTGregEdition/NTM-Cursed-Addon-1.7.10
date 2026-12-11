package com.ntmcursed.contents.building.generic.mixed;

import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public class MixedConcreteTE extends TileEntity implements LeafiaPacketReceiver {

	public int indexA = 0;
	public int indexB = 5;

	@Override
	public boolean canUpdate() {
		return false;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("texA")) {
			int idx = BlockMixedConcrete.indexForName(compound.getString("texA"));
			if (idx >= 0) indexA = idx;
		} else if (compound.hasKey("indexA")) {
			indexA = BlockMixedConcrete.clampPaletteIndex(compound.getInteger("indexA"));
		}
		if (compound.hasKey("texB")) {
			int idx = BlockMixedConcrete.indexForName(compound.getString("texB"));
			if (idx >= 0) indexB = idx;
		} else if (compound.hasKey("indexB")) {
			indexB = BlockMixedConcrete.clampPaletteIndex(compound.getInteger("indexB"));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setString("texA", BlockMixedConcrete.PALETTE[BlockMixedConcrete.clampPaletteIndex(indexA)]);
		compound.setString("texB", BlockMixedConcrete.PALETTE[BlockMixedConcrete.clampPaletteIndex(indexB)]);
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound tag = new NBTTagCompound();
		writeToNBT(tag);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
		readFromNBT(pkt.func_148857_g());
		if (worldObj != null) {
			worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "MIXED_CONCRETE";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0 && value instanceof Integer) {
			indexA = BlockMixedConcrete.clampPaletteIndex((Integer) value);
		} else if (key == 1 && value instanceof Integer) {
			indexB = BlockMixedConcrete.clampPaletteIndex((Integer) value);
		}
		if (worldObj != null) {
			worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) { }

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket._start(this).__write(0, indexA).__write(1, indexB).__sendToClient(plr);
	}
}
