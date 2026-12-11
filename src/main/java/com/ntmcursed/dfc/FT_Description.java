package com.ntmcursed.dfc;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.util.i18n.I18nUtil;

/** A line of flavour text in a fluid's tooltip. The text is a translation key and falls back to itself, '$' splits lines. */
public class FT_Description extends FluidTrait {

	private String description = "";
	private boolean hidden;

	/** For the trait JSON, which creates traits reflectively. */
	public FT_Description() { }

	public FT_Description(String translationKey, boolean hidden) {
		this.description = translationKey;
		this.hidden = hidden;
	}

	@Override
	public void addInfo(List<String> info) {
		if(!hidden) info.addAll(Arrays.asList(I18nUtil.resolveKey(description).split("\\$")));
	}

	@Override
	public void addInfoHidden(List<String> info) {
		if(hidden) info.addAll(Arrays.asList(I18nUtil.resolveKey(description).split("\\$")));
	}

	@Override
	public void serializeJSON(JsonWriter writer) throws IOException {
		writer.name("text").value(description);
		writer.name("hidden").value(hidden);
	}

	@Override
	public void deserializeJSON(JsonObject obj) {
		this.description = obj.get("text").getAsString();
		this.hidden = obj.get("hidden").getAsBoolean();
	}
}
