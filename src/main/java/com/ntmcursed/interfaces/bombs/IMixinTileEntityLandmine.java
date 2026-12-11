package com.ntmcursed.interfaces.bombs;

import java.util.UUID;

public interface IMixinTileEntityLandmine {
	void leafia$setPlacersUuid(UUID uuid);

	UUID leafia$getPlacersUuid();
}
