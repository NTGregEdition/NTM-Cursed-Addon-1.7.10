package com.ntmcursed.interfaces;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;

/**
 * Duck interface applied to EntityItem via MixinEntityItem to track dropper and pickup state.
 */
public interface IMixinEntityItem {

	EntityPlayer leafia$getDroppedBy();

	void leafia$setDroppedBy(EntityPlayer player);

	UUID leafia$getDropperUUID();

	void leafia$setDropperUUID(UUID uuid);

	String leafia$getDropper();

	void leafia$setDropper(String dropper);

	boolean leafia$getWasPickedUp();

	void leafia$setWasPickedUp(boolean pickedUp);
}
