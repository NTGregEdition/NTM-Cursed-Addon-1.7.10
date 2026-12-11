package com.ntmcursed.contents.machines.elevators.items.radio;

import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.net.CursedSoundNames;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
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

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World worldIn, EntityPlayer playerIn) {
		if (worldIn.isRemote && ElevatorNetPackets.clientHooks != null) {
			ElevatorNetPackets.clientHooks.openRadioUI();
		}
		return stack;
	}
}
