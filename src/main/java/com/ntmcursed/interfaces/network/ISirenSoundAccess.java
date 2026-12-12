package com.ntmcursed.interfaces.network;

/**
 * Bridge interface exposed by {@link com.ntmcursed.mixin.network.MixinTileEntityMachineSirenExtra}.
 */
public interface ISirenSoundAccess {

	void ntmcursed$handleSirenPacket(int trackId, boolean looped, boolean active);

	boolean ntmcursed$speakerMode();
}
