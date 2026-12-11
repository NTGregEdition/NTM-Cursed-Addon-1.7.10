package com.ntmcursed.contents.building.doors.special.reactor_door;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockConcreteColoredExt.EnumConcreteType;
import com.hbm.blocks.generic.BlockDoorGeneric;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.init.Wave1ERegistrar;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.net.ShakecamPacket;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

public class ReactorDoorTE extends TileEntityDoorGeneric implements LeafiaPacketReceiver {

	private boolean syncNeeded = false;
	public Block skinA = Wave1ERegistrar.brick_concrete_dark != null ? Wave1ERegistrar.brick_concrete_dark : ModBlocks.brick_concrete;
	public int metaA = 0;
	public Block skinB = ModBlocks.concrete_colored_ext;
	public int metaB = EnumConcreteType.MACHINE.ordinal();

	@Override
	public void updateEntity() {
		if (syncNeeded && !worldObj.isRemote) {
			syncNeeded = false;
			generateSyncPacket().__sendToAffectedClients();
		}
		if (getDoorType() == null && this.getBlockType() instanceof BlockDoorGeneric) {
			this.doorType = ((BlockDoorGeneric) this.getBlockType()).type;
		}
		if (!worldObj.isRemote && getDoorType() != null) {
			int total = getDoorType().timeToOpen();
			if (this.state == STATE_OPENING) {
				if (openTicks == 0) {
					worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, CursedSoundNames.REACTOR_DOOR_HANDLE, 1.0F, 1.0F);
				}
				if (openTicks == 43) {
					CursedNet.wrapper.sendToAllAround(
							new ShakecamPacket(new String[] {
									"type=smooth",
									"intensity=0.15",
									"duration=0.5",
									"speed=2",
									"blurDulling=50",
									"bloomDulling=50",
									"range=12",
									"curve=0.5"
							}).setPos(new BlockPos(xCoord, yCoord, zCoord)),
							new NetworkRegistry.TargetPoint(worldObj.provider.dimensionId, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, 16.0D)
					);
					worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, CursedSoundNames.REACTOR_DOOR_OPEN, 3.0F, 1.0F);
				}
			} else if (this.state == STATE_CLOSING) {
				if (openTicks == total - 23) {
					worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, CursedSoundNames.REACTOR_DOOR_CLOSE, 3.0F, 1.0F);
				}
				if (openTicks == total - 44 - 2) {
					CursedNet.wrapper.sendToAllAround(
							new ShakecamPacket(new String[] {
									"type=smooth",
									"intensity=0.35",
									"duration=0.75",
									"speed=8",
									"blurDulling=50",
									"bloomDulling=50",
									"range=12",
									"curve=0.5"
							}).setPos(new BlockPos(xCoord, yCoord, zCoord)),
							new NetworkRegistry.TargetPoint(worldObj.provider.dimensionId, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, 16.0D)
					);
				}
				if (openTicks == total - 43 - 23) {
					worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, CursedSoundNames.REACTOR_DOOR_HANDLE, 3.0F, 1.0F);
				}
			}
		}
		super.updateEntity();
	}

	public LeafiaPacket generateSyncPacket() {
		String nameA = Block.blockRegistry.getNameForObject(skinA);
		String nameB = Block.blockRegistry.getNameForObject(skinB);
		return LeafiaPacket._start(this)
				.__write(0, nameA != null ? nameA : "hbm:tile.brick_concrete")
				.__write(1, metaA)
				.__write(2, nameB != null ? nameB : "hbm:tile.concrete_colored_ext")
				.__write(3, metaB);
	}

	@Override
	public double affectionRange() {
		return 512.0D;
	}

	@Override
	public String getPacketIdentifier() {
		return "DOOR_REAC";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0 || key == 2) {
			if (value instanceof String) {
				Block block = Block.getBlockFromName((String) value);
				if (block != null) {
					if (key == 0) skinA = block;
					else skinB = block;
				}
			}
		} else if (key == 1 && value instanceof Integer) {
			metaA = (Integer) value;
		} else if (key == 3 && value instanceof Integer) {
			metaB = (Integer) value;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) { }

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		generateSyncPacket().__sendToClient(plr);
	}

	@Override
	public void writeToNBT(NBTTagCompound tag) {
		super.writeToNBT(tag);
		String nameA = Block.blockRegistry.getNameForObject(skinA);
		String nameB = Block.blockRegistry.getNameForObject(skinB);
		if (nameA != null) tag.setString("skinA", nameA);
		tag.setInteger("metaA", metaA);
		if (nameB != null) tag.setString("skinB", nameB);
		tag.setInteger("metaB", metaB);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag) {
		super.readFromNBT(tag);
		if (tag.hasKey("skinA")) {
			Block b = Block.getBlockFromName(tag.getString("skinA"));
			if (b != null) this.skinA = b;
		}
		metaA = tag.getInteger("metaA");
		if (tag.hasKey("skinB")) {
			Block b = Block.getBlockFromName(tag.getString("skinB"));
			if (b != null) this.skinB = b;
		}
		metaB = tag.getInteger("metaB");
		syncNeeded = true;
	}
}
