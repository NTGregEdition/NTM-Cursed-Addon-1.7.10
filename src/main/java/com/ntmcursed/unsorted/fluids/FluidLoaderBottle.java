package com.ntmcursed.unsorted.fluids;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidLoadingHandler;
import com.hbm.inventory.fluid.tank.FluidTank;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * {@link FluidLoadingHandler} for 333 mB glass bottles ({@code ntmfbottle}),
 * activated automatically once the bottle item is registered or {@link CursedFluidCompat#bottleChecker} is wired.
 */
public class FluidLoaderBottle extends FluidLoadingHandler {

	private static Item resolveBottleItem() {
		if (CursedFluidCompat.bottleChecker != null) {
			return CursedFluidCompat.bottleChecker.getBottleItem();
		}
		return GameRegistry.findItem("ntmcursed", "ntmfbottle");
	}

	private static boolean canBottleHold(FluidType type) {
		if (CursedFluidCompat.bottleChecker != null) {
			return CursedFluidCompat.bottleChecker.isValidFluid(type);
		}
		return type != null && type != Fluids.NONE && type != Fluids.WATER && type != Fluids.MERCURY
				&& !type.isAntimatter() && !type.hasTrait(com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous.class);
	}

	private static boolean canInsertOutput(ItemStack[] slots, int out, ItemStack toInsert) {
		ItemStack existing = slots[out];
		if (existing == null) {
			return true;
		}
		if (existing.getItem() != toInsert.getItem() || existing.getItemDamage() != toInsert.getItemDamage()) {
			return false;
		}
		if (!ItemStack.areItemStackTagsEqual(existing, toInsert)) {
			return false;
		}
		return existing.stackSize + toInsert.stackSize <= existing.getMaxStackSize();
	}

	private static void insertOutput(ItemStack[] slots, int out, ItemStack toInsert) {
		if (slots[out] == null) {
			slots[out] = toInsert;
		} else {
			slots[out].stackSize += toInsert.stackSize;
		}
	}

	@Override
	public boolean fillItem(ItemStack[] slots, int in, int out, FluidTank tank) {
		if (tank.getPressure() != 0) {
			return false;
		}
		ItemStack inputStack = slots[in];
		if (inputStack == null || inputStack.getItem() != Items.glass_bottle) {
			return false;
		}
		Item bottleItem = resolveBottleItem();
		if (bottleItem == null) {
			return false;
		}
		FluidType type = tank.getTankType();
		if (!canBottleHold(type)) {
			return false;
		}
		int remainder = tank.getFill() - 333;
		if (remainder < 0) {
			return true;
		}
		ItemStack bottle = new ItemStack(bottleItem, 1, type.getID());
		if (canInsertOutput(slots, out, bottle)) {
			tank.setFill(remainder);
			inputStack.stackSize--;
			if (inputStack.stackSize <= 0) {
				slots[in] = null;
			}
			insertOutput(slots, out, bottle);
		}
		return true;
	}

	@Override
	public boolean emptyItem(ItemStack[] slots, int in, int out, FluidTank tank) {
		ItemStack inputStack = slots[in];
		if (inputStack == null) {
			return false;
		}
		Item bottleItem = resolveBottleItem();
		boolean isBottle = CursedFluidCompat.bottleChecker != null
				? CursedFluidCompat.bottleChecker.isBottle(inputStack.getItem())
				: (bottleItem != null && inputStack.getItem() == bottleItem);
		if (!isBottle) {
			return false;
		}
		FluidType itemFluidType = Fluids.fromID(inputStack.getItemDamage());
		if (itemFluidType == null || itemFluidType == Fluids.NONE) {
			return false;
		}
		int amount = 333;
		if (tank.getTankType() != Fluids.NONE && tank.getTankType() != itemFluidType) {
			return false;
		}
		if (tank.getFill() + amount > tank.getMaxFill()) {
			return false;
		}
		ItemStack emptyContainer = new ItemStack(Items.glass_bottle, 1);
		if (canInsertOutput(slots, out, emptyContainer)) {
			if (tank.getTankType() == Fluids.NONE) {
				tank.setTankType(itemFluidType);
			}
			tank.setFill(tank.getFill() + amount);
			inputStack.stackSize--;
			if (inputStack.stackSize <= 0) {
				slots[in] = null;
			}
			insertOutput(slots, out, emptyContainer);
			return true;
		}
		return false;
	}
}
