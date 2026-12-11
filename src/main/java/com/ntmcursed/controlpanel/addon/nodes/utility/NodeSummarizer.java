package com.ntmcursed.controlpanel.addon.nodes.utility;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeDropdown;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.addon.AddonNodesRegister;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class NodeSummarizer extends Node {

	public enum CombineMethod {
		ADD, MULTIPLY, AVERAGE, HIGHEST, LOWEST
	}

	public CombineMethod combineMethod = CombineMethod.ADD;
	public final List<Float> samples = new ArrayList<Float>();

	public NodeSummarizer(float x, float y) {
		super(x, y);
		this.outputs.add(new NodeConnection("Summary", this, outputs.size(), false, DataType.NUMBER, new DataValueFloat(0)));

		NodeDropdown combineSelector = new NodeDropdown(this, otherElements.size(), new Function<String, ItemList>() {
			@Override
			public ItemList apply(String s) {
				try {
					combineMethod = CombineMethod.valueOf(s);
				} catch (IllegalArgumentException ignored) {
				}
				return null;
			}
		}, new Supplier<String>() {
			@Override
			public String get() {
				return combineMethod.name();
			}
		});
		for (CombineMethod value : CombineMethod.values()) {
			combineSelector.list.addItems(value.name());
		}
		this.otherElements.add(combineSelector);

		this.inputs.add(new NodeConnection("Enable", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(0)));
		this.inputs.add(new NodeConnection("New Value", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(0)));
		this.inputs.add(new NodeConnection("Clear", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(0)));
		this.inputs.add(new NodeConnection("Trim Count", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(20)));
		evalCache = new DataValue[1];
		recalcSize();
	}

	@Override
	public DataValue evaluate(int idx) {
		if (cacheValid) {
			return evalCache[0];
		}
		cacheValid = true;

		DataValue enableVal = inputs.get(0).evaluate();
		DataValue newVal = inputs.get(1).evaluate();
		DataValue clearVal = inputs.get(2).evaluate();
		DataValue trimVal = inputs.get(3).evaluate();

		int trimCount = MathHelper.clamp_int(trimVal != null ? (int) trimVal.getNumber() : 20, 1, 500);
		if (clearVal != null && clearVal.getBoolean()) {
			samples.clear();
		}
		if (enableVal != null && enableVal.getBoolean() && newVal != null) {
			samples.add(newVal.getNumber());
		}
		while (samples.size() > trimCount) {
			samples.remove(0);
		}

		if (samples.isEmpty()) {
			return evalCache[0] = new DataValueFloat(0);
		}

		float result = (combineMethod == CombineMethod.MULTIPLY) ? 1.0F : 0.0F;
		boolean first = true;
		for (float v : samples) {
			switch (combineMethod) {
				case ADD:
				case AVERAGE:
					result += v;
					break;
				case MULTIPLY:
					result *= v;
					break;
				case HIGHEST:
					result = first ? v : Math.max(result, v);
					first = false;
					break;
				case LOWEST:
					result = first ? v : Math.min(result, v);
					first = false;
					break;
			}
		}
		if (combineMethod == CombineMethod.AVERAGE) {
			result /= samples.size();
		}
		return evalCache[0] = new DataValueFloat(result);
	}

	@Override
	public float[] getColor() {
		return AddonNodesRegister.colorUtility;
	}

	@Override
	public String getDisplayName() {
		return "Summarizer";
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		super.readFromNBT(tag, sys);
		try {
			combineMethod = CombineMethod.valueOf(tag.getString("combineMethod"));
		} catch (IllegalArgumentException ignored) {
		}
		samples.clear();
		NBTTagList list = tag.getTagList("samples", Constants.NBT.TAG_FLOAT);
		for (int i = 0; i < list.tagCount(); i++) {
			samples.add(list.func_150308_e(i));
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "leafia_summarizer");
		tag.setString("combineMethod", combineMethod.name());
		NBTTagList list = new NBTTagList();
		for (float v : samples) {
			list.appendTag(new NBTTagFloat(v));
		}
		tag.setTag("samples", list);
		return super.writeToNBT(tag, sys);
	}
}
