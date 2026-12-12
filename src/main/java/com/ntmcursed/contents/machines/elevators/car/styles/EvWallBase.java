package com.ntmcursed.contents.machines.elevators.car.styles;

import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.HitSrf;
import com.ntmcursed.dev.math.FiaMatrix;

import java.util.ArrayList;
import java.util.List;

public class EvWallBase {
	public final int rotation;

	public EvWallBase(int rotation) {
		this.rotation = rotation;
	}

	public List<HitSrf> getHitSurfaces() {
		List<HitSrf> surfaces = new ArrayList<HitSrf>();
		surfaces.add(new HitSrf(
				new FiaMatrix().translate(0.0D, 0.0D, -15.0D / 16.0D).rotateY(180),
				-15.0D / 16.0D, 0.0D, 15.0D / 16.0D, 36.0D / 16.0D, 4.0D / 16.0D
		).setType(0));
		return surfaces;
	}
}
