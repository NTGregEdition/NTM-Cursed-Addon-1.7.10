package com.ntmcursed.dev.fluids;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.nbt.NBTTagCompound;

@Deprecated
public class FluidTankLeafia {
	FluidType type = Fluids.NONE;
	FluidType filter = Fluids.NONE;
	int fill;
	int maxFill;
	NBTTagCompound nbt;

	public FluidTankLeafia(int maxFill) {
		this.maxFill = maxFill;
	}

	public FluidTankLeafia setFilter(FluidType type) {
		filter = type;
		return this;
	}

	public FluidType getFilter() {
		return filter;
	}

	public FluidTankLeafia setNBT(NBTTagCompound nbt) {
		this.nbt = nbt;
		return this;
	}

	public FluidTankLeafia setFluid(FluidType type) {
		this.type = type;
		return this;
	}

	public FluidTankLeafia setFill(int fill) {
		this.fill = fill;
		return this;
	}

	public NBTTagCompound getNBT() { return nbt; }
	public FluidType getFluid() { return type; }
	public int getFill() { return fill; }

	public boolean isStackCompatible(FluidStackLeafia stack) {
		if (!filter.equals(Fluids.NONE))
			if (!stack.type.equals(filter)) return false;
		if (type.equals(Fluids.NONE)) return true;
		return areTagsCompatible(stack, this);
	}

	public FluidStackLeafia getStack() {
		return new FluidStackLeafia(type, fill, nbt);
	}

	public FluidTankLeafia setStack(FluidStackLeafia stack) {
		if (!filter.equals(Fluids.NONE))
			if (!stack.type.equals(filter)) return this;
		type = stack.type;
		fill = stack.amount;
		nbt = stack.nbt;
		return this;
	}

	public int fill(FluidStackLeafia stack, FluidTankLeafia srcTank, boolean doFill) {
		if (isStackCompatible(stack)) {
			int addAmt = Math.min(stack.amount, maxFill - fill);
			if (doFill) {
				fill += addAmt;
				transferTags(srcTank, this);
			}
			return addAmt;
		}
		return 0;
	}

	public FluidStackLeafia drain(int amount, boolean doDrain) {
		int drainAmt = Math.min(amount, fill);
		if (drainAmt == 0) return null;
		FluidStackLeafia stack = new FluidStackLeafia(type, drainAmt, nbt);
		if (doDrain) {
			fill -= drainAmt;
			if (fill <= 0) {
				type = Fluids.NONE;
				nbt = null;
			}
		}
		return stack;
	}

	public boolean areTagsCompatible(FluidStackLeafia sending, FluidTankLeafia receiving) {
		NBTTagCompound sendingTag = sending.nbt;
		NBTTagCompound receivingTag = receiving.nbt;
		if (receivingTag == null) return true;
		return receivingTag.equals(sendingTag);
	}

	public void transferTags(FluidTankLeafia sending, FluidTankLeafia receiving) {
		NBTTagCompound sendingTag = sending.nbt;
		NBTTagCompound receivingTag = receiving.nbt;
		if (receivingTag == null && sendingTag != null) {
			receivingTag = new NBTTagCompound();
			for (Object keyObj : sendingTag.func_150296_c()) {
				String s = (String) keyObj;
				receivingTag.setTag(s, sendingTag.getTag(s).copy());
			}
			receiving.nbt = receivingTag;
		}
	}
}
