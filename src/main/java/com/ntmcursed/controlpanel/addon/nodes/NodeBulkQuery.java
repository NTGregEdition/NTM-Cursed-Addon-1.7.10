package com.ntmcursed.controlpanel.addon.nodes;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.Control;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.NodeConnection;
import com.ntmcursed.controlpanel.NodeDropdown;
import com.ntmcursed.controlpanel.NodeSystem;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public class NodeBulkQuery extends Node {

	public Control ctrl;

	public enum CombineMethod {
		ADD, MULTIPLY, AVERAGE, HIGHEST, LOWEST
	}

	public CombineMethod combineMethod = CombineMethod.ADD;
	public String dataName = "";
	public NodeDropdown dataSelector;

	public NodeBulkQuery(float x, float y, Control ctrl) {
		super(x, y);
		this.ctrl = ctrl;

		this.outputs.add(new NodeConnection("Output", this, outputs.size(), false, DataType.GENERIC, new DataValueFloat(0)));

		NodeDropdown combineSelector = new NodeDropdown(this, otherElements.size(), new Function<String, com.ntmcursed.controlpanel.ItemList>() {
			@Override
			public com.ntmcursed.controlpanel.ItemList apply(String s) {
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
		this.otherElements.add(combineSelector);
		for (CombineMethod value : CombineMethod.values()) {
			combineSelector.list.addItems(value.name());
		}

		dataSelector = new NodeDropdown(this, otherElements.size(), new Function<String, com.ntmcursed.controlpanel.ItemList>() {
			@Override
			public com.ntmcursed.controlpanel.ItemList apply(String s) {
				dataName = s;
				outputs.get(0).type = evaluate(0).getType();
				return null;
			}
		}, new Supplier<String>() {
			@Override
			public String get() {
				return dataName;
			}
		});
		setDataSelector();
		this.otherElements.add(dataSelector);

		dataName = "";
		recalcSize();
	}

	private void setDataSelector() {
		dataSelector.list.itemNames.clear();
		if (ctrl == null || ctrl.panel == null || ctrl.panel.parent == null) {
			return;
		}
		World world = ctrl.panel.parent.getControlWorld();
		if (world == null) {
			return;
		}
		Set<String> alreadyAdded = new HashSet<String>();
		for (BlockPos pos : ctrl.taggedLinks.values()) {
			if (!world.blockExists(pos.getX(), pos.getY(), pos.getZ())) continue;
			TileEntity tile = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
			if (tile instanceof IControllable) {
				IControllable te = (IControllable) tile;
				for (Map.Entry<String, DataValue> var : te.getQueryData().entrySet()) {
					if (!alreadyAdded.contains(var.getKey())) {
						if (var.getValue() instanceof DataValueFloat) {
							dataSelector.list.addItems(var.getKey());
						}
						alreadyAdded.add(var.getKey());
					}
				}
			}
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "bulkQuery");
		tag.setString("combineMethod", combineMethod.name());
		tag.setString("dataName", dataName);
		return super.writeToNBT(tag, sys);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		try {
			combineMethod = CombineMethod.valueOf(tag.getString("combineMethod"));
		} catch (IllegalArgumentException ignored) {
		}
		dataName = tag.getString("dataName");
		setDataSelector();
		super.readFromNBT(tag, sys);
	}

	@Override
	public DataValue evaluate(int idx) {
		if (!dataName.isEmpty() && ctrl != null && ctrl.panel != null && ctrl.panel.parent != null) {
			float value = (combineMethod == CombineMethod.MULTIPLY) ? 1.0F : 0.0F;
			int total = 0;
			boolean firstTime = true;
			World world = ctrl.panel.parent.getControlWorld();
			if (world != null) {
				for (BlockPos pos : ctrl.taggedLinks.values()) {
					if (!world.blockExists(pos.getX(), pos.getY(), pos.getZ())) continue;
					TileEntity tile = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
					if (!(tile instanceof IControllable)) continue;
					DataValue data = ((IControllable) tile).getQueryData().get(dataName);
					if (data instanceof DataValueFloat) {
						float curValue = data.getNumber();
						switch (combineMethod) {
							case ADD:
								value += curValue;
								break;
							case MULTIPLY:
								value *= curValue;
								break;
							case AVERAGE:
								value += curValue;
								total++;
								break;
							case HIGHEST:
								if (firstTime) value = curValue;
								else value = Math.max(curValue, value);
								firstTime = false;
								break;
							case LOWEST:
								if (firstTime) value = curValue;
								else value = Math.min(curValue, value);
								firstTime = false;
								break;
						}
					}
				}
			}
			if (total > 0 && combineMethod == CombineMethod.AVERAGE) {
				value /= total;
			}
			return new DataValueFloat(value);
		}
		return new DataValueFloat(0);
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorInput;
	}

	@Override
	public String getDisplayName() {
		return "Bulk Query";
	}
}
