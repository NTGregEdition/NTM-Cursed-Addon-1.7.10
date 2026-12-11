package com.ntmcursed.controlpanel;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.types.DataValue;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public interface IControllable {

	default List<String> getInEvents() {
		return Collections.emptyList();
	}

	default List<String> getOutEvents() {
		return Collections.emptyList();
	}

	default Map<String, DataValue> getQueryData() {
		return Collections.emptyMap();
	}

	default void receiveEvent(BlockPos from, ControlEvent e) {
	}

	BlockPos getControlPos();

	World getControlWorld();
}
