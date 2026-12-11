package com.ntmcursed.dfc;

/** Implemented onto TileEntityCore by MixinTileEntityCore. */
public interface IDfcCore {

	DfcCoreState dfcState();

	/** Mirrors NTM's per-tick fuel consumption counter used by its energy-control compat. */
	void dfcSetConsumption(int mb);
}
