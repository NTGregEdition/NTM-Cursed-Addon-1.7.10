package com.ntmcursed.unsorted.fluids;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.ntmcursed.dfc.CursedFluids;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 1.7.10 bridge between HBM {@link FluidType} and Forge {@link Fluid}, plus bottle lookup hooks
 * and LFTR mixture/heat NBT helpers shared across special fluid ducts and filters.
 */
public final class CursedFluidCompat {

	public interface BottleChecker {
		boolean isBottle(net.minecraft.item.Item item);
		boolean isValidFluid(FluidType type);
		net.minecraft.item.Item getBottleItem();
	}

	/** Optional hook registered when {@code ItemNTMFBottle} is initialized. */
	public static BottleChecker bottleChecker = null;

	/** MSR fissionable/fertile isotope identifiers used by LFTR fluid mixtures and {@code ff_filter}. */
	public enum MSRFuel {
		th232,
		pa233,
		u233,
		u235,
		pa234
	}

	private CursedFluidCompat() { }

	public static Fluid toFF(FluidType type) {
		if (type == null || type == Fluids.NONE) {
			return null;
		}
		if (type == CursedFluids.FLUORIDE) {
			return CursedFluids.fluoride;
		}
		if (type == Fluids.CONCRETE) {
			return CursedFluids.concrete;
		}
		if (type == Fluids.OXYGEN) {
			return CursedFluids.lox;
		}
		if (type == Fluids.WATER) {
			return FluidRegistry.WATER;
		}
		if (type == Fluids.LAVA) {
			return FluidRegistry.LAVA;
		}
		String name = type.getName();
		if (name != null) {
			Fluid byLower = FluidRegistry.getFluid(name.toLowerCase(Locale.ROOT));
			if (byLower != null) {
				return byLower;
			}
			return FluidRegistry.getFluid(name);
		}
		return null;
	}

	public static FluidType fromFF(Fluid fluid) {
		if (fluid == null) {
			return Fluids.NONE;
		}
		FluidType mapped = CursedFluids.fromFF(fluid);
		if (mapped != null && mapped != Fluids.NONE) {
			return mapped;
		}
		if (fluid == FluidRegistry.WATER) {
			return Fluids.WATER;
		}
		if (fluid == FluidRegistry.LAVA) {
			return Fluids.LAVA;
		}
		String name = fluid.getName();
		if (name != null) {
			FluidType found = Fluids.fromNameCompat(name.toUpperCase(Locale.ROOT));
			if (found != null) {
				return found;
			}
		}
		return Fluids.NONE;
	}

	public static NBTTagCompound nbtProtocol(NBTTagCompound tag) {
		if (tag == null) {
			tag = new NBTTagCompound();
		}
		if (!tag.hasKey("itemMixture")) {
			tag.setTag("itemMixture", new NBTTagList());
		}
		if (!tag.hasKey("heat")) {
			tag.setDouble("heat", 0D);
		}
		return tag;
	}

	public static Map<String, Double> readMixture(NBTTagCompound tag) {
		Map<String, Double> mixture = new LinkedHashMap<String, Double>();
		if (tag == null) {
			return mixture;
		}
		NBTTagList list = tag.getTagList("itemMixture", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound compound = list.getCompoundTagAt(i);
			mixture.put(compound.getString("type"), compound.getDouble("amount"));
		}
		return mixture;
	}

	public static NBTTagCompound writeMixture(Map<String, Double> mixture, NBTTagCompound nbt) {
		nbt.setTag("itemMixture", writeMixture(mixture));
		return nbt;
	}

	public static NBTTagList writeMixture(Map<String, Double> mixture) {
		NBTTagList list = new NBTTagList();
		for (Map.Entry<String, Double> entry : mixture.entrySet()) {
			NBTTagCompound compound = new NBTTagCompound();
			compound.setString("type", entry.getKey());
			compound.setDouble("amount", entry.getValue());
			list.appendTag(compound);
		}
		return list;
	}

	public static void transferStats(FluidStack stack0, FluidStack stack1, double div) {
		if (stack0 == null || stack1 == null) {
			return;
		}
		int sum = stack0.amount + stack1.amount;
		if (sum <= 0) {
			return;
		}
		NBTTagCompound compound = nbtProtocol(stack0.tag);
		NBTTagCompound target = nbtProtocol(stack1.tag);
		Map<String, Double> mixture0 = readMixture(compound);
		Map<String, Double> mixture1 = readMixture(target);
		Map<String, Double> mixture2 = new LinkedHashMap<String, Double>();
		if (stack0.amount > 0) {
			for (Map.Entry<String, Double> entry : mixture0.entrySet()) {
				double amount = entry.getValue() * stack0.amount / sum;
				mixture2.put(entry.getKey(), amount);
			}
		}
		if (stack1.amount > 0) {
			for (Map.Entry<String, Double> entry : mixture1.entrySet()) {
				Double prev = mixture2.get(entry.getKey());
				double amount = (prev != null ? prev.doubleValue() : 0D) + entry.getValue() * stack1.amount / sum;
				mixture2.put(entry.getKey(), amount);
			}
		}
		compound.setTag("itemMixture", writeMixture(mixture2));
		target.setTag("itemMixture", writeMixture(mixture2));
		double heatTransfer = compound.getDouble("heat") - target.getDouble("heat");
		heatTransfer /= div * 2.0D;
		compound.setDouble("heat", compound.getDouble("heat") - heatTransfer);
		target.setDouble("heat", target.getDouble("heat") + heatTransfer);
		stack0.tag = compound;
		stack1.tag = target;
	}

	@SuppressWarnings("unchecked")
	public static void copyTagEntries(NBTTagCompound from, NBTTagCompound to) {
		if (from == null || to == null) {
			return;
		}
		for (Object keyObj : from.func_150296_c()) {
			String key = (String) keyObj;
			NBTBase tagVal = from.getTag(key);
			if (tagVal != null) {
				to.setTag(key, tagVal.copy());
			}
		}
	}
}
