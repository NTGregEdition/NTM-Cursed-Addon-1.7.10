package com.ntmcursed.dfc;

/** Implemented onto TileEntityCoreStabilizer by MixinTileEntityCoreStabilizer; state mirrored to clients for the renderer. */
public interface IDfcStabilizer extends IDfcComponent {

	boolean dfcActive();

	boolean dfcHasLens();

	int dfcLensOuter();

	int dfcLensInner();

	/** Registry id of the lens item inside, or -1; the renderer textures the lens model with that item's icon. */
	int dfcLensItemId();
}
