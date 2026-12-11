package com.ntmcursed.contents.machines.reactors.apr;

import com.ntmcursed.contents.machines.reactors.apr.blocks.core.APRCoreTE;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Client/common bridge for {@link APRCoreTE} so server environments never classload
 * client-only GUI, TESR, particle, or OpenAL audio types.
 */
public interface IAPRClientBridge {
	Object provideGUI(APRCoreTE te, EntityPlayer player, boolean assembled);

	void updateClientEffects(APRCoreTE te);
}
