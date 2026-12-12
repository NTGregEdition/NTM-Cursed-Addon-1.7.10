package com.ntmcursed.contents.machines.misc.modular_turbine.flywheel;

public class MTFlywheel3x3 extends MTFlywheelBase {
	public MTFlywheel3x3(String s) {
		super(s);
	}

	@Override
	public int shaftHeight() {
		return 1;
	}

	@Override
	public TurbineComponentType componentType() {
		return TurbineComponentType.FLYWHEEL;
	}

	@Override
	public int[] canConnectTo() {
		return new int[]{ 3 };
	}

	@Override
	public int size() {
		return 3;
	}

	@Override
	public double weight() {
		return 160;
	}

	@Override
	public int[] getDimensions() {
		return new int[]{ 2, 0, 0, 0, 1, 1 };
	}

	@Override
	public int getOffset() {
		return 0;
	}
}
