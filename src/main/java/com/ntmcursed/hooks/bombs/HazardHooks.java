package com.ntmcursed.hooks.bombs;

import net.minecraft.entity.player.EntityPlayer;

import java.util.function.Consumer;

public final class HazardHooks {
	/** Optional callback wired by Wave 3 AdvisorItem for hot-item warning packets. */
	public static Consumer<EntityPlayer> hotWarningCallback = null;

	private HazardHooks() {
	}
}
