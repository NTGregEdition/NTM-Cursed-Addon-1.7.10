package com.ntmcursed.mixin.network;

import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingStep;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingType;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedConfig;
import net.minecraft.util.EnumChatFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

/**
 * Hides vanilla HBM PWR efficiency lines on heatable fluids when Leafia PWR is enabled.
 */
@Mixin(value = FT_Heatable.class, remap = false)
public abstract class MixinFT_HEatable {

	@Shadow
	public abstract HeatingStep getFirstStep();

	@Shadow
	public abstract double getEfficiency(HeatingType type);

	/**
	 * @author ntmleafia
	 * @reason remove pwr line when addon PWR is enabled
	 */
	@Overwrite
	public void addInfoHidden(List<String> info) {
		info.add(
			EnumChatFormatting.RED
				+ I18nUtil.resolveKey("hbmfluid.trait.thermalCapacity")
				+ ": "
				+ this.getFirstStep().heatReq
				+ " "
				+ I18nUtil.resolveKey("hbmfluid.trait.perTU")
				+ " "
				+ this.getFirstStep().amountReq
				+ "mB"
		);
		for (HeatingType type : HeatingType.values()) {
			if (!CursedConfig.disableAddonPWR && type == HeatingType.PWR) {
				continue;
			}
			double eff = getEfficiency(type);
			if (eff > 0.0D) {
				info.add(
					EnumChatFormatting.YELLOW
						+ "["
						+ type.getLocalizedName()
						+ "] "
						+ EnumChatFormatting.AQUA
						+ I18nUtil.resolveKey("hbmfluid.trait.efficiency")
						+ ": "
						+ ((int) (eff * 100.0D))
						+ "%"
				);
			}
		}
	}
}
