package com.ntmcursed.dfc;

/** Implemented onto TileEntityCoreReceiver by MixinTileEntityCoreReceiver. */
public interface IDfcReceiver extends IDfcComponent {

	/** Joules per tick above which the absorber starts to overheat. */
	long STRESS_JOULES = 100000000000L;

	int MAX_STRESS = 400;

	/** Overheating past this level can burst the absorber. */
	int BURST_STRESS = 300;

	/** Fraction 0..1 of the core's output this absorber draws. */
	double dfcLevel();

	void dfcSetLevel(double level);

	/** Adds joules to the absorber's buffer, saturating instead of overflowing. */
	void dfcAddJoules(long amount);

	void dfcExplode();

	/** Overheating counter, 0..400; the absorber can burst once it passes 300. */
	int dfcStress();

	/** Joules received last tick (client mirror for the GUI). */
	long dfcReceived();

	/** SPK pushed out through the cable last tick (client mirror for the GUI). */
	long dfcRelayed();
}
