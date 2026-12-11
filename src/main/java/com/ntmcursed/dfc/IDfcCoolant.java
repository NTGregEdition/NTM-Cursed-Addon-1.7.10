package com.ntmcursed.dfc;

import com.hbm.inventory.fluid.tank.FluidTank;

/** Booster and absorber coolant loop: cold coolant goes in, its hot counterpart comes out. */
public interface IDfcCoolant {

	FluidTank dfcCoolantIn();

	FluidTank dfcCoolantOut();
}
