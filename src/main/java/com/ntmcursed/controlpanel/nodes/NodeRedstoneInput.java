package com.ntmcursed.controlpanel.nodes;

import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValue.DataType;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;

public class NodeRedstoneInput extends Node {

	private final Control ctrl;
	private ForgeDirection facing = ForgeDirection.NORTH;
	private ReadMode mode = ReadMode.POWER;

	public NodeRedstoneInput(float x, float y, Control ctrl) {
		super(x, y);
		this.ctrl = ctrl;
		this.outputs.add(new NodeConnection("Output", this, outputs.size(), false, DataType.NUMBER, new DataValueFloat(0)));

		NodeDropdown faceSelector = new NodeDropdown(this, otherElements.size(), new Function<String, ItemList>() {
			@Override
			public ItemList apply(String s) {
				for (ForgeDirection candidate : ForgeDirection.VALID_DIRECTIONS) {
					if (candidate.name().equalsIgnoreCase(s)) {
						facing = candidate;
						cacheValid = false;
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
				for (ReadMode candidate : ReadMode.values()) {
					if (candidate.label.equals(s)) {
						mode = candidate;
						cacheValid = false;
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
		for (ReadMode candidate : ReadMode.values()) {
			modeSelector.list.addItems(candidate.label);
		}
		this.otherElements.add(modeSelector);

		evalCache = new DataValue[1];
		recalcSize();
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag, NodeSystem sys) {
		tag.setString("nodeType", "redstoneInput");
		tag.setInteger("facing", facing.ordinal());
		tag.setInteger("mode", mode.ordinal());
		return super.writeToNBT(tag, sys);
	}

	@Override
	public void readFromNBT(NBTTagCompound tag, NodeSystem sys) {
		ForgeDirection dir = ForgeDirection.getOrientation(tag.getInteger("facing"));
		facing = dir == ForgeDirection.UNKNOWN ? ForgeDirection.NORTH : dir;
		mode = ReadMode.values()[Math.abs(tag.getInteger("mode")) % ReadMode.values().length];
		super.readFromNBT(tag, sys);
	}

	@Override
	public DataValue evaluate(int idx) {
		if (cacheValid) {
			return evalCache[0];
		}
		cacheValid = true;
		if (ctrl == null || ctrl.panel == null || !(ctrl.panel.parent instanceof TileEntityControlPanel)) {
			return evalCache[0] = new DataValueFloat(0);
		}
		TileEntityControlPanel panel = (TileEntityControlPanel) ctrl.panel.parent;

		switch (mode) {
			case POWER:
				return evalCache[0] = new DataValueFloat(panel.getRedstoneInputPower(facing));
			case WEAK:
				return evalCache[0] = new DataValueFloat(panel.getRedstoneInputWeak(facing));
			case STRONG:
				return evalCache[0] = new DataValueFloat(panel.getRedstoneInputStrong(facing));
			case IS_POWERED:
				return evalCache[0] = new DataValueFloat(panel.getRedstoneInputPower(facing) > 0);
			case IS_WEAKLY_POWERED:
				return evalCache[0] = new DataValueFloat(panel.getRedstoneInputWeak(facing) > 0);
			case IS_STRONGLY_POWERED:
				return evalCache[0] = new DataValueFloat(panel.getRedstoneInputStrong(facing) > 0);
			default:
				return evalCache[0] = new DataValueFloat(0);
		}
	}

	@Override
	public float[] getColor() {
		return StockNodesRegister.colorInput;
	}

	@Override
	public String getDisplayName() {
		return "Redstone Input";
	}

	private enum ReadMode {
		POWER("Power"),
		WEAK("Weak Power"),
		STRONG("Strong Power"),
		IS_POWERED("Is Powered"),
		IS_WEAKLY_POWERED("Is Weak"),
		IS_STRONGLY_POWERED("Is Strong");

		private final String label;

		ReadMode(String label) {
			this.label = label;
		}
	}
}
