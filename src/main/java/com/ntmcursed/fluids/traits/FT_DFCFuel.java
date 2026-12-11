package com.ntmcursed.fluids.traits;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.util.i18n.I18nUtil;

import java.io.IOException;
import java.util.List;

public class FT_DFCFuel extends FluidTrait {
	float modifier = 1.0F;

	public FT_DFCFuel() {}

	public FT_DFCFuel(float modifier) {
		this.modifier = modifier;
	}

	public float getModifier() {
		return modifier;
	}

	@Override
	public void addInfo(List<String> info) {
		info.add("\u00a75[" + I18nUtil.resolveKey("trait._hazardfluid.dfcFuel") + "]");
		float dfcEff = (modifier - 1.0F) * 100.0F;
		int whole = Math.round(dfcEff);
		String pct = Math.abs(dfcEff - whole) < 0.05F ? Integer.toString(whole) : String.format("%.1f", dfcEff);
		if (dfcEff >= 0) pct = "+" + pct;
		info.add(I18nUtil.resolveKey("trait._hazardfluid.dfcFuel.desc", pct));
	}

	@Override
	public void serializeJSON(JsonWriter writer) throws IOException {
		writer.name("dfc_modifier").value(modifier);
	}

	@Override
	public void deserializeJSON(JsonObject obj) {
		modifier = obj.get("dfc_modifier").getAsFloat();
	}
}
