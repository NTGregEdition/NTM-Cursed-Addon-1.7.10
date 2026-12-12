package com.ntmcursed.contents.machines.misc.modular_turbine;

import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreData.MachineUpgradeSummary;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;

/** Contributes offsets to the shaft-wide machine model. */
public interface IMTMachineUpgradeContributor {
	default void contributeMachineUpgradeOffsets(MachineUpgradeSummary summary, MTCoreTE core, ModularTurbineComponentTE component) { }
}
