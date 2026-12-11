package com.ntmcursed.meteor;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/** Records player deaths for the meteor beacon. */
public class MeteorEvents {

	@SubscribeEvent
	public void onDeath(LivingDeathEvent event) {
		if(event.entity.worldObj.isRemote || !(event.entity instanceof EntityPlayer)) return;
		EntityPlayer player = (EntityPlayer) event.entity;
		PlayerDeaths data = PlayerDeaths.forWorld(player.worldObj);
		data.timestamps.put(player.getCommandSenderName(), player.worldObj.getTotalWorldTime());
		data.markDirty();
	}
}
