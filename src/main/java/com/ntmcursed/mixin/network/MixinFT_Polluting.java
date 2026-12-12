package com.ntmcursed.mixin.network;

import com.hbm.handler.pollution.PollutionHandler.PollutionType;
import com.hbm.inventory.fluid.trait.FT_Polluting;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Formats fluid pollution tooltips in per-bucket units with {@code -::} styling.
 */
@Mixin(value = FT_Polluting.class, remap = false)
public class MixinFT_Polluting {

	@Shadow
	public HashMap<PollutionType, Float> releaseMap;

	@Shadow
	public HashMap<PollutionType, Float> burnMap;

	/**
	 * @author ntmleafia
	 * @reason format pollution info per bucket
	 */
	@Overwrite
	public void addInfoHidden(List<String> info) {
		if (!this.releaseMap.isEmpty()) {
			info.add(EnumChatFormatting.GOLD + "-::" + I18nUtil.resolveKey("hbmfluid.trait.spilled"));
			for (Map.Entry<PollutionType, Float> entry : releaseMap.entrySet()) {
				info.add(
					EnumChatFormatting.GOLD
						+ "-::"
						+ EnumChatFormatting.GREEN
						+ " "
						+ (entry.getValue() * 1000.0F)
						+ " "
						+ StatCollector.translateToLocal("pollution.trait." + entry.getKey().name().toLowerCase(Locale.US))
						+ " / B"
				);
			}
		}

		if (!this.burnMap.isEmpty()) {
			info.add(EnumChatFormatting.GOLD + "-::" + I18nUtil.resolveKey("hbmfluid.trait.burned"));
			for (Map.Entry<PollutionType, Float> entry : burnMap.entrySet()) {
				info.add(
					EnumChatFormatting.GOLD
						+ "-::"
						+ EnumChatFormatting.RED
						+ " "
						+ (entry.getValue() * 1000.0F)
						+ " "
						+ StatCollector.translateToLocal("pollution.trait." + entry.getKey().name().toLowerCase(Locale.US))
						+ " / B"
				);
			}
		}
	}
}
