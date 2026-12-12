package com.ntmcursed.contents.machines.reactors.pwr;

import com.ntmcursed.sound.LCEAudioWrapper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

/**
 * Side-safe bridge for client-only PWR audio loops, particles, tooltips, and HUD warnings
 * so common PWR tile entities and blocks never reference client classes on a dedicated server.
 */
public interface IPWRClientBridge {

	@Nullable
	LCEAudioWrapper createControlAudioLoop(World world, float x, float y, float z);

	@Nullable
	LCEAudioWrapper createElementAudioLoop(World world, float x, float y, float z);

	void spawnBalefireParticles(World world, int x, int y, int z, Random rand);

	void warnLocalPlayer(String message);

	void addElementOverlayItemInfo(ItemStack stack, @Nullable EntityPlayer player, List<String> texts);
}
