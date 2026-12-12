package com.ntmcursed.hooks.rods;

import com.hbm.inventory.recipes.BlastFurnaceRecipes;
import com.hbm.tileentity.machine.TileEntityDiFurnaceRTG;
import com.hbm.util.InventoryUtil;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.interfaces.rods.IDiFurnaceRTGAccess;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.List;

/**
 * Hooks backing {@code TileEntityDiFurnaceRTG} and {@code ContainerMachineDiFurnaceRTG} slot 9 support.
 */
public final class DiFurnaceRTGHooks {

	public static final int[] ACCESSIBLE_SLOTS_10 = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9};

	private DiFurnaceRTGHooks() { }

	public static ItemStack[] resizeSlotsForInit(ItemStack[] existing) {
		if (existing == null || existing.length < 10) {
			ItemStack[] resized = new ItemStack[10];
			if (existing != null) {
				System.arraycopy(existing, 0, resized, 0, existing.length);
			}
			return resized;
		}
		return existing;
	}

	/**
	 * Ticks the fuel rod in slot 9 on server updates.
	 * @return {@code true} if the furnace exploded/nuked and {@code updateEntity} should be cancelled.
	 */
	public static boolean onUpdateEntityHead(TileEntityDiFurnaceRTG te) {
		World world = te.getWorldObj();
		if (world == null || world.isRemote || te.slots == null || te.slots.length <= 9) {
			return false;
		}
		ItemStack stack = te.slots[9];
		if (stack == null || !(stack.getItem() instanceof LeafiaRodItem)) {
			return false;
		}
		LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt != null) {
			if (nbt.getBoolean("nuke")) {
				Arrays.fill(te.slots, null);
				world.setBlockToAir(te.xCoord, te.yCoord, te.zCoord);
				rod.nuke(world, te.xCoord, te.yCoord, te.zCoord);
				return true;
			}
			if (nbt.getInteger("spillage") > 20 * 5) {
				ItemStack prevStack = null;
				for (int i = 0; i < te.slots.length; i++) {
					prevStack = LeafiaRodItem.comparePriority(te.slots[i], prevStack);
					te.slots[i] = null;
				}
				world.setBlockToAir(te.xCoord, te.yCoord, te.zCoord);
				if (prevStack != null && prevStack.getItem() instanceof LeafiaRodItem) {
					LeafiaRodItem detonate = (LeafiaRodItem) prevStack.getItem();
					detonate.resetDetonate();
					detonate.detonateRadius = 2;
					detonate.detonate(world, te.xCoord, te.yCoord, te.zCoord);
				}
				return true;
			}
		}

		boolean hasRecipe = te.slots[0] != null && te.slots[1] != null
				&& BlastFurnaceRecipes.getOutput(te.slots[0], te.slots[1]) != null
				&& te.canProcess();
		if (hasRecipe) {
			rod.HeatFunction(stack, true, rod.getFlux(stack) * 2.0, 0, 0, 0);
			rod.decay(stack, te.slots, 9);
		} else {
			rod.HeatFunction(stack, true, 0, 0, 0, 0);
		}
		return false;
	}

	public static int getRodHeatPower(TileEntityDiFurnaceRTG te) {
		if (te.slots == null || te.slots.length <= 9) {
			return 0;
		}
		ItemStack stack = te.slots[9];
		if (stack == null || !(stack.getItem() instanceof LeafiaRodItem)) {
			return 0;
		}
		double fuelHeat = 20.0;
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt != null) {
			fuelHeat = nbt.getDouble("heat");
		}
		if (fuelHeat <= 0) {
			return 0;
		}
		return (int) Math.floor(Math.pow(fuelHeat / 250.0, 0.54) * 15.0);
	}

	public static boolean adjustHasPowerReturn(TileEntityDiFurnaceRTG te, IDiFurnaceRTGAccess access) {
		int rodPower = getRodHeatPower(te);
		int total = Math.min(Short.MAX_VALUE, access.ntmcursed$getProcessSpeed() + rodPower);
		access.ntmcursed$setProcessSpeed((short) total);
		return total >= 15;
	}

	public static Boolean isItemValidForSlotOverride(int slot, ItemStack stack) {
		if (slot == 9) {
			return stack != null && stack.getItem() instanceof LeafiaRodItem;
		}
		if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
			return false;
		}
		return null;
	}

	public static boolean shouldInterceptShiftClick(List<Slot> inventorySlots, int index) {
		if (index == 45) {
			return true;
		}
		if (index >= 9 && index < 45 && index < inventorySlots.size()) {
			Slot slot = inventorySlots.get(index);
			if (slot != null && slot.getHasStack()) {
				ItemStack stack = slot.getStack();
				return stack != null && stack.getItem() instanceof LeafiaRodItem;
			}
		}
		return false;
	}

	public static ItemStack handleShiftClick(List<Slot> inventorySlots, EntityPlayer player, int index) {
		if (index < 0 || index >= inventorySlots.size()) {
			return null;
		}
		Slot slot = inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) {
			return null;
		}
		ItemStack stack = slot.getStack();
		ItemStack copy = stack.copy();
		if (index == 45) {
			if (!InventoryUtil.mergeItemStack(inventorySlots, stack, 9, 45, true)) {
				return null;
			}
		} else {
			if (!InventoryUtil.mergeItemStack(inventorySlots, stack, 45, 46, false)) {
				return null;
			}
		}
		if (stack.stackSize == 0) {
			slot.putStack(null);
		} else {
			slot.onSlotChanged();
		}
		return copy;
	}
}
