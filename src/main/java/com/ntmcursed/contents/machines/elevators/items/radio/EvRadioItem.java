package com.ntmcursed.contents.machines.elevators.items.radio;

import com.hbm.util.EnumUtil;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.net.CursedSoundNames;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EvRadioItem extends AddonItemBase {
	public enum ElevatorMusic {
		LOCAL_FORECAST(CursedSoundNames.LOCAL_FORECAST, "Local Forecast", "Kevin Macleod"),
		ELEVATOR_JAM(CursedSoundNames.ELEVATOR_JAM_LOOP, CursedSoundNames.ELEVATOR_JAM_END, "Elevator Jam", "LSPLASH");

		public final String loop;
		public final String end;
		public final String name;
		public final String artist;

		ElevatorMusic(String music, String name, String artist) {
			this.loop = music;
			this.end = null;
			this.name = name;
			this.artist = artist;
		}

		ElevatorMusic(String loop, String end, String name, String artist) {
			this.loop = loop;
			this.end = end;
			this.name = name;
			this.artist = artist;
		}
	}

	public EvRadioItem(String s) {
		super(s, "leafia/elevators/ev_radio");
	}

	public static int parseMusicOrdinal(NBTTagCompound compound, String key) {
		if (compound != null && compound.hasKey(key)) {
			try {
				return ElevatorMusic.valueOf(compound.getString(key)).ordinal();
			} catch (IllegalArgumentException ignored) {
			}
		}
		return -1;
	}

	/** Reads {@code [up, down, idle]} station ordinals ({@code -1} when unset) from a radio stack's NBT. */
	public static int[] readStations(ItemStack stack) {
		NBTTagCompound compound = (stack != null && stack.getItem() instanceof EvRadioItem) ? stack.getTagCompound() : null;
		return new int[]{
			parseMusicOrdinal(compound, "up"),
			parseMusicOrdinal(compound, "down"),
			parseMusicOrdinal(compound, "idle")
		};
	}

	/** Writes {@code up}, {@code down}, and {@code idle} station names (or clears keys for {@code < 0}) onto a radio stack. */
	public static boolean writeStations(ItemStack stack, int upOrdinal, int downOrdinal, int idleOrdinal) {
		if (stack == null || !(stack.getItem() instanceof EvRadioItem)) {
			return false;
		}
		NBTTagCompound compound = stack.getTagCompound();
		if (compound == null) {
			compound = new NBTTagCompound();
		}
		writeStationKey(compound, "up", upOrdinal);
		writeStationKey(compound, "down", downOrdinal);
		writeStationKey(compound, "idle", idleOrdinal);
		stack.setTagCompound(compound);
		return true;
	}

	private static void writeStationKey(NBTTagCompound compound, String key, int ordinal) {
		if (ordinal >= 0) {
			compound.setString(key, EnumUtil.grabEnumSafely(ElevatorMusic.class, ordinal).name());
		} else {
			compound.removeTag(key);
		}
	}

	/** Server-side helper: saves station ordinals onto the player's currently held {@link EvRadioItem} and syncs inventory. */
	public static boolean saveStationsToHeldItem(EntityPlayer player, int upOrdinal, int downOrdinal, int idleOrdinal) {
		if (player == null) {
			return false;
		}
		ItemStack stack = player.getHeldItem();
		if (!writeStations(stack, upOrdinal, downOrdinal, idleOrdinal)) {
			return false;
		}
		if (player.inventoryContainer != null) {
			player.inventoryContainer.detectAndSendChanges();
		}
		return true;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World worldIn, EntityPlayer playerIn) {
		if (worldIn.isRemote && ElevatorNetPackets.clientHooks != null) {
			ElevatorNetPackets.clientHooks.openRadioUI();
		}
		return stack;
	}
}
