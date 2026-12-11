package com.ntmcursed.contents.machines.elevators.car.styles.panels;

import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.HitSrf;
import com.ntmcursed.dev.math.FiaMatrix;

import java.util.ArrayList;
import java.util.List;

public abstract class EvGenericDoorBase extends ElevatorPanelBase {
	public EvGenericDoorBase(int rotation) {
		super(rotation);
	}

	@Override
	public List<HitSrf> getHitSurfaces() {
		List<HitSrf> surfaces = new ArrayList<HitSrf>();
		FiaMatrix mat = new FiaMatrix().translate(0.0D, 0.0D, -15.0D / 16.0D).rotateY(180);
		surfaces.add(new HitSrf(mat.translate(0.0D, 0.0D, 4.0D / 16.0D), -7.0D / 16.0D, 0.0D, 7.0D / 16.0D, 32.0D / 16.0D, 1.0D / 16.0D));

		surfaces.add(new HitSrf(mat.translate(-7.0D / 16.0D, 0.0D, 0.0D), -8.0D / 16.0D, 0.0D, 0.0D, 36.0D / 16.0D, 4.0D / 16.0D));
		surfaces.add(new HitSrf(mat.translate(-7.0D / 16.0D, 0.0D, 0.0D).rotateY(-90), 0.0D, 0.0D, 4.0D / 16.0D, 32.0D / 16.0D, 8.0D / 16.0D));

		surfaces.add(new HitSrf(mat.translate(7.0D / 16.0D, 0.0D, 0.0D), 0.0D, 0.0D, 8.0D / 16.0D, 36.0D / 16.0D, 4.0D / 16.0D));
		surfaces.add(new HitSrf(mat.translate(7.0D / 16.0D, 0.0D, 0.0D).rotateY(90), -4.0D / 16.0D, 0.0D, 0.0D, 32.0D / 16.0D, 8.0D / 16.0D));

		surfaces.add(new HitSrf(mat.translate(0.0D, 32.0D / 16.0D, 0.0D), -7.0D / 16.0D, 0.0D, 7.0D / 16.0D, 4.0D / 16.0D, 4.0D / 16.0D));
		return surfaces;
	}
}
