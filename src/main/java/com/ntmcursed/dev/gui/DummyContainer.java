package com.ntmcursed.dev.gui;

import com.ntmcursed.dev.LeafiaDebug;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

public class DummyContainer extends Container {
	@Override
	public boolean canInteractWith(EntityPlayer playerIn) {
		return true;
	}

	@Override
	public void onContainerClosed(EntityPlayer playerIn) {
		LeafiaDebug.debugLog(playerIn.worldObj, playerIn.worldObj.isRemote);
		super.onContainerClosed(playerIn);
	}
}
