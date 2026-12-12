package com.ntmcursed.contents.machines.reactors.lftr.components.arbitrary;

import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Tile entity for {@link MSRArbitraryBlock}, storing one mimicked block stack. */
public class MSRArbitraryTE extends MSRTEBase {
	public final ItemStack[] slots = new ItemStack[1];

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		if (slots[0] != null) {
			NBTTagCompound stackTag = new NBTTagCompound();
			slots[0].writeToNBT(stackTag);
			compound.setTag("mimic", stackTag);
		} else {
			compound.removeTag("mimic");
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		if (compound.hasKey("mimic")) {
			slots[0] = ItemStack.loadItemStackFromNBT(compound.getCompoundTag("mimic"));
		} else {
			slots[0] = null;
		}
		super.readFromNBT(compound);
	}

	@Override
	public String getPacketIdentifier() {
		return "LFTR_ARB";
	}

	public LeafiaPacket generateSyncPacket() {
		NBTTagCompound tag = new NBTTagCompound();
		writeToNBT(tag);
		return LeafiaPacket._start(this).__write((byte) 0, tag);
	}

	public void syncLocals() {
		if (worldObj != null && !worldObj.isRemote) {
			generateSyncPacket().__sendToAffectedClients();
		}
	}

	@Override
	public void markDirty() {
		super.markDirty();
		if (worldObj != null && !worldObj.isRemote) {
			syncLocals();
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0 && value instanceof NBTTagCompound) {
			readFromNBT((NBTTagCompound) value);
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		generateSyncPacket().__sendToClient(plr);
	}
}
