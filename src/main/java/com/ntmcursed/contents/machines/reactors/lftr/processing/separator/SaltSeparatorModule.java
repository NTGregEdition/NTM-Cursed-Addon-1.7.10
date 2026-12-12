package com.ntmcursed.contents.machines.reactors.lftr.processing.separator;

import api.hbm.energymk2.IEnergyHandlerMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.module.machine.ModuleMachineBase;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.recipes.SaltSeparatorRecipe;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.recipes.SaltSeparatorRecipes;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Map;
import java.util.Map.Entry;

/** Processing module for the Salt Fuel Separation Plant handling salt fuel mixture matching. */
public class SaltSeparatorModule extends ModuleMachineBase {
	public net.minecraftforge.fluids.FluidTank saltTank;

	public SaltSeparatorModule(int index, IEnergyHandlerMK2 battery, ItemStack[] slots) {
		super(index, battery, slots);
		this.inputSlots = new int[0];
		this.outputSlots = new int[0];
		this.inputTanks = new FluidTank[2];
		this.outputTanks = new FluidTank[3];
	}

	@Override
	public SaltSeparatorRecipes getRecipeSet() {
		return SaltSeparatorRecipes.INSTANCE;
	}

	public SaltSeparatorModule fluidInput(FluidTank a, FluidTank b) {
		inputTanks[0] = a;
		inputTanks[1] = b;
		return this;
	}

	public SaltSeparatorModule fluidOutput(FluidTank a, FluidTank b, FluidTank c) {
		outputTanks[0] = a;
		outputTanks[1] = b;
		outputTanks[2] = c;
		return this;
	}

	public SaltSeparatorModule saltTank(net.minecraftforge.fluids.FluidTank tank) {
		saltTank = tank;
		return this;
	}

	@Override
	public SaltSeparatorRecipe getRecipe() {
		return this.getRecipeSet().recipeNameMap.get(this.recipe);
	}

	@Override
	public void update(double speed, double power, boolean extraCondition, ItemStack blueprint) {
		SaltSeparatorRecipe cur = this.getRecipe();
		if (cur != null && cur.isPooled() && !cur.isPartOfPool(ItemBlueprints.grabPool(blueprint))) {
			this.didProcess = false;
			this.progress = 0.0D;
			this.recipe = "null";
		} else {
			this.setupTanks(cur);
			this.didProcess = false;
			this.markDirty = false;
			if (extraCondition && this.canProcess(cur, speed, power)) {
				this.process(cur, speed, power);
				this.didProcess = true;
			} else {
				this.progress = 0.0D;
			}
		}
	}

	public boolean isMixtureIncompatible(SaltSeparatorRecipe recipe, Map<String, Double> mixture) {
		for (Entry<MSRFuel, Double> entry : recipe.mixture.entrySet()) {
			String key = entry.getKey().name();
			Double val = mixture.get(key);
			if (val == null || Math.abs(val - entry.getValue()) > 1e-9D) {
				return true;
			}
		}
		for (Entry<String, Double> entry : mixture.entrySet()) {
			try {
				if (!recipe.mixture.containsKey(MSRFuel.valueOf(entry.getKey()))) {
					if (entry.getValue() != null && entry.getValue() > 1e-12D) {
						return true;
					}
				}
			} catch (IllegalArgumentException e) {
				return true;
			}
		}
		return false;
	}

	public void setupTanks(SaltSeparatorRecipe recipe) {
		super.setupTanks(recipe);
		if (recipe != null && saltTank != null && saltTank.getFluid() != null) {
			FluidType actual = CursedFluidCompat.fromFF(saltTank.getFluid().getFluid());
			if (!actual.equals(recipe.saltType)) {
				saltTank.drain(saltTank.getCapacity() * 2, true);
				return;
			}
			NBTTagCompound tag = MSRTEBase.nbtProtocol(saltTank.getFluid().tag);
			MSRTEBase.readMixture(tag);
			saltTank.getFluid().tag = tag;
		}
	}

	public boolean canProcess(SaltSeparatorRecipe recipe, double speed, double power) {
		if (recipe != null && saltTank != null && saltTank.getFluid() != null) {
			if (saltTank.getFluidAmount() < recipe.saltAmount) {
				return false;
			}
			NBTTagCompound tag = MSRTEBase.nbtProtocol(saltTank.getFluid().tag);
			Map<String, Double> mixture = MSRTEBase.readMixture(tag);
			if (isMixtureIncompatible(recipe, mixture)) {
				return false;
			}
			return super.canProcess(recipe, speed, power);
		}
		return false;
	}

	public void process(SaltSeparatorRecipe recipe, double speed, double power) {
		this.battery.setPower(this.battery.getPower() - (power == 1.0D ? recipe.power : (long) ((double) recipe.power * power)));
		double step = Math.min(speed / (double) recipe.duration, 1.0D);
		this.progress += step;
		if (this.progress >= 1.0D) {
			this.consumeInput(recipe);
			this.produceItem(recipe);
			saltTank.drain(recipe.saltAmount, true);
			if (this.canProcess(recipe, speed, power)) {
				--this.progress;
			} else {
				this.progress = 0.0D;
			}
		}
	}
}
