package com.ntmcursed.dev.container_utility;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Collections;
import java.util.List;

public interface LeafiaPacketReceiver {
	String getPacketIdentifier();

	@SideOnly(Side.CLIENT)
	void onReceivePacketLocal(byte key, Object value);

	void onReceivePacketServer(byte key, Object value, EntityPlayer plr);

	default double affectionRange() {
		return 32;
	}

	default List<EntityPlayer> getListeners() {
		return Collections.emptyList();
	}

	void onPlayerValidate(EntityPlayer plr);
}
