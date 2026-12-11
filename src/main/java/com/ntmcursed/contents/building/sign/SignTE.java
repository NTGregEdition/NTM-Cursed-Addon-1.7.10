package com.ntmcursed.contents.building.sign;

import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemDye;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;

public class SignTE extends TileEntity implements LeafiaPacketReceiver {

	public String letter = "0";
	public int colorIndex = 15; // white dye index in 1.7.10 ItemDye.field_150922_c

	@Override
	public boolean canUpdate() {
		return false;
	}

	public int getColorRGB() {
		if (colorIndex == 15) return 0xFFFFFF;
		return ItemDye.field_150922_c[MathHelper.clamp_int(colorIndex, 0, 15)];
	}

	public void sync() {
		if (worldObj != null && !worldObj.isRemote) {
			LeafiaPacket._start(this)
					.__write(0, colorIndex)
					.__write(1, letter)
					.__sendToAffectedClients();
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("color")) {
			colorIndex = MathHelper.clamp_int(compound.getByte("color") & 0xFF, 0, 15);
		}
		if (compound.hasKey("letter")) {
			String l = compound.getString("letter");
			if (!l.isEmpty()) letter = l.substring(0, 1);
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setByte("color", (byte) colorIndex);
		compound.setString("letter", letter);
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
	}

	@Override
	public String getPacketIdentifier() {
		return "SIGN";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0 && value instanceof Integer) {
			colorIndex = MathHelper.clamp_int((Integer) value, 0, 15);
		} else if (key == 1 && value instanceof String) {
			String l = (String) value;
			if (!l.isEmpty()) letter = l.substring(0, 1);
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) { }

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket._start(this)
				.__write(0, colorIndex)
				.__write(1, letter)
				.__sendToClient(plr);
	}
}
