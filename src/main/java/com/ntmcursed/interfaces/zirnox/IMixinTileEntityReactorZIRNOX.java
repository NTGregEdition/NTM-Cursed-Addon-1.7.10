package com.ntmcursed.interfaces.zirnox;

public interface IMixinTileEntityReactorZIRNOX {
	enum packetKeys {
		HULL_TEMP(0),
		PRESSURE(1),
		CONTROL_RODS(2),
		COMPRESSION(3),
		CONTROL_RODS_TARGET(4),
		OPENVALVE(5),
		TANKS(6);

		public final byte key;

		packetKeys(int key) {
			this.key = (byte) key;
		}
	}

	byte zirnox2$getRods();

	byte zirnox2$getRodsTarget();

	void zirnox2$setRodsTarget(byte target);

	double zirnox2$getHullTemp();

	double zirnox2$getMeltingPoint();

	double zirnox2$getPressure();

	double zirnox2$getLastPressure();

	double zirnox2$getMaxPressure();

	byte zirnox2$getCompression();

	boolean zirnox2$getValveOpen();

	double zirnox2$getAvgHeat();

	int zirnox2$dialX();

	int zirnox2$dialY();

	int zirnox2$valveLevel();

	void zirnox2$decay(int id);
}
