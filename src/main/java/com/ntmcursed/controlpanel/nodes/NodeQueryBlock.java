package com.ntmcursed.controlpanel.nodes;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.function.Function;
import java.util.function.Supplier;

public class NodeQueryBlock extends Node {

	public Control ctrl;

	public String tag = "";
	public String dataName = "";
	public NodeDropdown tagSelector;
	public NodeDropdown dataSelector;

	public NodeQueryBlock(float x, float y, Control ctrl) {
		super(x, y);
		this.ctrl = ctrl;

		this.outputs.add(new NodeConnection("Output", this, outputs.size(), false, DataType.GENERIC, new DataValueFloat(0)));

		tagSelector = new NodeDropdown(this, otherElements.size(), new Function<String, ItemList>() {
			@Override
			public ItemList apply(String s) {
				tag = s;
				dataName = "";
				setDataSelector();
				return null;
			}
		}, new Supplier<String>() {
			@Override
			public String get() {
				return tag;
			}
		});
		this.otherElements.add(tagSelector);
		setBlockPosSelector();

		dataSelector = new NodeDropdown(this, otherElements.size(), new Function<String, ItemList>() {
			@Override
			public ItemList apply(String s) {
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

	private void setBlockPosSelector() {
		tagSelector.list.itemNames.clear();
		for (String s : ctrl.taggedLinks.keySet()) {
			tagSelector.list.addItems(s);
		}
	}

	private void setDataSelector() {
		dataSelector.list.itemNames.clear();
		if (tag == null || tag.isEmpty()) return;
		BlockPos pos = ctrl.taggedLinks.get(tag);
		if (pos == null) return;
		World world = ctrl.panel.parent.getControlWorld();
		if (world == null || !world.blockExists(pos.getX(), pos.getY(), pos.getZ())) return;
		TileEntity tile = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (tile instanceof IControllable) {
			dataSelector.list.addItems(((IControllable) tile).getQueryData().keySet());
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "queryBlock");
		tag.setString("blockPos", this.tag);
		tag.setString("dataName", dataName);
		return super.writeToNBT(tag, sys);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		this.tag = tag.getString("blockPos");
		dataName = tag.getString("dataName");
		setBlockPosSelector();
		setDataSelector();
		super.readFromNBT(tag, sys);
	}

	@Override
	public DataValue evaluate(int inx) {
		if (!dataName.isEmpty() && ctrl.taggedLinks.containsKey(tag)) {
			BlockPos pos = ctrl.taggedLinks.get(tag);
			World world = ctrl.panel.parent.getControlWorld();
			if (pos != null && world != null && world.blockExists(pos.getX(), pos.getY(), pos.getZ())) {
				TileEntity tile = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
				if (tile instanceof IControllable) {
					DataValue v = ((IControllable) tile).getQueryData().get(dataName);
					if (v != null) return v;
				}
			}
			setDataSelector();
		}
		return new DataValueFloat(0);
	}

	public NodeQueryBlock setData(String blockPos) {
		this.tag = blockPos;
		return this;
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorInput;
	}

	@Override
	public String getDisplayName() {
		return "Query Block";
	}
}
