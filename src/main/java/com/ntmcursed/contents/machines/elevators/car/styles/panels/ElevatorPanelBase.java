package com.ntmcursed.contents.machines.elevators.car.styles.panels;

import com.ntmcursed.contents.machines.elevators.car.styles.EvWallBase;

public abstract class ElevatorPanelBase extends EvWallBase {
	public abstract String getId();

	public abstract int getStaticX();

	public double getStaticZ() {
		return 0.9365D;
	}

	public ElevatorPanelBase(int rotation) {
		super(rotation);
	}
}
