package com.ntmcursed.controlpanel.nodes;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class NodeRedstoneOutput extends NodeOutput {

	private ForgeDirection facing = ForgeDirection.NORTH;
	private OutputMode mode = OutputMode.WEAK;

	public NodeRedstoneOutput(float x, float y) {
		super(x, y);
		this.inputs.add(new NodeConnection("Strength", this, inputs.size(), true, DataType.NUMBER, new DataValueFloat(0)));

		NodeDropdown faceSelector = new NodeDropdown(this, otherElements.size(), new Function<String, ItemList>() {
			@Override
			public ItemList apply(String s) {
				for (ForgeDirection candidate : ForgeDirection.VALID_DIRECTIONS) {
					if (candidate.name().equalsIgnoreCase(s)) {
						facing = candidate;
						break;
					}
				}
				return null;
			}
		}, new Supplier<String>() {
			@Override
			public String get() {
				return facing.name().toLowerCase(Locale.ROOT);
			}
		});
		for (ForgeDirection candidate : ForgeDirection.VALID_DIRECTIONS) {
			faceSelector.list.addItems(candidate.name().toLowerCase(Locale.ROOT));
		}
		this.otherElements.add(faceSelector);

		NodeDropdown modeSelector = new NodeDropdown(this, otherElements.size(), new Function<String, ItemList>() {
			@Override
			public ItemList apply(String s) {
				for (OutputMode candidate : OutputMode.values()) {
					if (candidate.label.equals(s)) {
						mode = candidate;
						break;
					}
				}
				return null;
			}
		}, new Supplier<String>() {
			@Override
			public String get() {
				return mode.label;
			}
		});
		for (OutputMode candidate : OutputMode.values()) {
			modeSelector.list.addItems(candidate.label);
		}
		this.otherElements.add(modeSelector);

		recalcSize();
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "redstoneOutput");
		tag.setInteger("facing", facing.ordinal());
		tag.setInteger("mode", mode.ordinal());
		return super.writeToNBT(tag, sys);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		ForgeDirection dir = ForgeDirection.getOrientation(tag.getInteger("facing"));
		facing = dir == ForgeDirection.UNKNOWN ? ForgeDirection.NORTH : dir;
		mode = OutputMode.values()[Math.abs(tag.getInteger("mode")) % OutputMode.values().length];
		super.readFromNBT(tag, sys);
	}

	@Override
	public boolean doOutput(IControllable from, Map<String, NodeSystem> sendNodeMap, Map<String, BlockPos> positions) {
		if (from instanceof TileEntityControlPanel) {
			TileEntityControlPanel panel = (TileEntityControlPanel) from;
			int strength = Math.round(inputs.get(0).evaluate().getNumber());
			if (mode == OutputMode.WEAK) {
				panel.setWeakRedstoneOutput(facing, strength);
			} else {
				panel.setStrongRedstoneOutput(facing, strength);
			}
		}
		return true;
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorOutput;
	}

	@Override
	public String getDisplayName() {
		return "Redstone Output";
	}

	private enum OutputMode {
		WEAK("Weak"),
		STRONG("Strong");

		private final String label;

		OutputMode(String label) {
			this.label = label;
		}
	}
}
