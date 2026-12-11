package com.ntmcursed.fluids.traits;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.util.EnumChatFormatting;

import java.io.IOException;
import java.util.List;

public class FT_LFTRCoolant extends FluidTrait {
	public float multiplier = 1.0F;
	public boolean moderated = false;

	public FT_LFTRCoolant() {}

	public FT_LFTRCoolant(float multiplier) {
		this.multiplier = multiplier;
		this.moderated = multiplier >= 2.0F;
	}

	@Override
	public void addInfoHidden(List<String> info) {
		float perc = (multiplier - 1.0F) * 100.0F;
		String percs = perc >= 0 ? "+" + perc + "%" : perc + "%";
		info.add(EnumChatFormatting.YELLOW + "[" + I18nUtil.resolveKey("trait.leafia.lftr") + "] "
			+ EnumChatFormatting.AQUA + I18nUtil.resolveKey("trait.leafia.lftr.multiplier", percs));
	}

	@Override
	public void serializeJSON(JsonWriter writer) throws IOException {
		writer.name("multiplier").value(multiplier);
	}

	@Override
	public void deserializeJSON(JsonObject obj) {
		multiplier = obj.get("multiplier").getAsFloat();
		moderated = multiplier >= 2.0F;
	}
}
