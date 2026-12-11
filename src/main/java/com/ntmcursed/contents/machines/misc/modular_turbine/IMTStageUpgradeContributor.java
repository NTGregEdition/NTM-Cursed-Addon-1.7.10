package com.ntmcursed.contents.machines.misc.modular_turbine;

import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreData.StageUpgradeContext;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreData.StageUpgradeSummary;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;

/** Contributes offsets to one compiled steam stage. */
public interface IMTStageUpgradeContributor {
	default void contributeStageUpgradeOffsets(StageUpgradeSummary summary, MTCoreTE core, StageUpgradeContext context, ModularTurbineComponentTE component) { }
}
