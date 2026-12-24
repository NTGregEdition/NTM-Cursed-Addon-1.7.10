package com.ntmcursed.hooks.rods;

import com.hbm.items.machine.ItemPlateFuel;
import com.hbm.tileentity.machine.TileEntityReactorResearch;
import com.hbm.util.InventoryUtil;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.interfaces.rods.IReactorResearchAccess;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.List;

/**
 * Hooks backing {@code TileEntityReactorResearch} and {@code ContainerReactorResearch} support for {@link LeafiaRodItem}.
 */
public final class ReactorResearchHooks {

	private ReactorResearchHooks() { }

	private static double getHeatInSlot(TileEntityReactorResearch te, int slot, LeafiaRodItem rod) {
		if (te.slots == null || slot < 0 || slot >= te.slots.length) {
			return 0;
		}
		return rod.getFlux(te.slots[slot]);
	}

	private static double handleLeafiaFuel(TileEntityReactorResearch te, int slot, double cool) {
		ItemStack stack = te.slots[slot];
		LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
		double detectedHeat = 0;

		for (int offset = 1; slot - offset * 5 >= 0; offset += 1) {
			detectedHeat += getHeatInSlot(te, slot - offset * 5, rod) / Math.pow(2, offset - 1);
		}
		for (int offset = 1; slot + offset * 5 < 12; offset += 1) {
			detectedHeat += getHeatInSlot(te, slot + offset * 5, rod) / Math.pow(2, offset - 1);
		}

		switch (Math.floorMod(slot, 5)) {
			case 0:
				detectedHeat += getHeatInSlot(te, slot + 1, rod);
				if (slot < 10) {
					detectedHeat += getHeatInSlot(te, slot + 2, rod) / 2.0;
					detectedHeat += getHeatInSlot(te, slot + 3, rod) / 2.0;
				}
				if (slot > 4) {
					detectedHeat += getHeatInSlot(te, slot - 2, rod) / 2.0;
					detectedHeat += getHeatInSlot(te, slot - 3, rod) / 2.0;
				}
				break;
			case 1:
				detectedHeat += getHeatInSlot(te, slot - 1, rod);
				if (slot < 10) {
					detectedHeat += getHeatInSlot(te, slot + 2, rod) / 2.0;
					detectedHeat += getHeatInSlot(te, slot + 3, rod) / 2.0;
				}
				if (slot > 4) {
					detectedHeat += getHeatInSlot(te, slot - 2, rod) / 2.0;
					detectedHeat += getHeatInSlot(te, slot - 3, rod) / 2.0;
				}
				break;
			case 2:
				detectedHeat += getHeatInSlot(te, slot + 1, rod) + getHeatInSlot(te, slot + 2, rod) / 2.0;
				detectedHeat += getHeatInSlot(te, slot - 2, rod) / 2.0;
				detectedHeat += getHeatInSlot(te, slot + 3, rod) / 2.0;
				break;
			case 3:
				detectedHeat += getHeatInSlot(te, slot - 1, rod) + getHeatInSlot(te, slot + 1, rod);
				detectedHeat += getHeatInSlot(te, slot - 2, rod) / 2.0;
				detectedHeat += getHeatInSlot(te, slot + 2, rod) / 2.0;
				detectedHeat += getHeatInSlot(te, slot - 3, rod) / 2.0;
				detectedHeat += getHeatInSlot(te, slot + 3, rod) / 2.0;
				break;
			case 4:
				detectedHeat += getHeatInSlot(te, slot - 1, rod) + getHeatInSlot(te, slot - 2, rod) / 2.0;
				detectedHeat += getHeatInSlot(te, slot - 3, rod) / 2.0;
				detectedHeat += getHeatInSlot(te, slot + 2, rod) / 2.0;
				break;
		}

		rod.HeatFunction(stack, true, detectedHeat * te.level, cool, 20, 400);
		rod.decay(stack, te.slots, slot);
		NBTTagCompound data = stack.getTagCompound();
		if (data != null) {
			te.heat = te.heat + (int) (data.getDouble("cooled") * 50.0);
			te.totalFlux += (int) (data.getDouble("incoming") / 80.0);
			return data.getDouble("cooled");
		}
		return 0;
	}

	/**
	 * Runs Leafia fuel rod simulation after HBM's {@code reaction()}.
	 * @return {@code true} if the reactor exploded/nuked and {@code updateEntity} should be cancelled.
	 */
	public static boolean onAfterReaction(TileEntityReactorResearch te, IReactorResearchAccess access) {
		World world = te.getWorldObj();
		if (world == null || world.isRemote || te.slots == null) {
			return false;
		}
		boolean touchedRod = false;
		for (int i = 0; i < 12 && i < te.slots.length; i++) {
			ItemStack stack = te.slots[i];
			if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
				touchedRod = true;
				LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
				handleLeafiaFuel(te, i, 1.0);
				ItemStack current = te.slots[i];
				NBTTagCompound nbt = current != null ? current.getTagCompound() : null;
				if (nbt != null) {
					if (nbt.getBoolean("nuke")) {
						Arrays.fill(te.slots, null);
						world.setBlockToAir(te.xCoord, te.yCoord, te.zCoord);
						rod.nuke(world, te.xCoord, te.yCoord + 1, te.zCoord);
						return true;
					}
					if (nbt.getInteger("spillage") > 20 * 5) {
						ItemStack prevStack = null;
						for (int j = 0; j < te.slots.length; j++) {
							prevStack = LeafiaRodItem.comparePriority(te.slots[j], prevStack);
							te.slots[j] = null;
						}
						world.setBlockToAir(te.xCoord, te.yCoord, te.zCoord);
						if (prevStack != null && prevStack.getItem() instanceof LeafiaRodItem) {
							LeafiaRodItem detonate = (LeafiaRodItem) prevStack.getItem();
							detonate.resetDetonate();
							detonate.detonateRadius = 2;
							detonate.detonate(world, te.xCoord, te.yCoord, te.zCoord);
						}
						access.ntmcursed$explode();
						return true;
					}
				}
			}
		}
		if (touchedRod) {
			te.markDirty();
		}
		return false;
	}

	public static Boolean isItemValidForSlotOverride(int slot, ItemStack stack) {
		if (slot >= 0 && slot < 12 && stack != null && stack.getItem() instanceof LeafiaRodItem) {
			return true;
		}
		return null;
	}

	public static Boolean canExtractItemOverride(int slot, ItemStack stack) {
		if (slot >= 0 && slot < 12 && stack != null && stack.getItem() instanceof LeafiaRodItem) {
			return ((LeafiaRodItem) stack.getItem()).life == 0;
		}
		return null;
	}

	public static boolean shouldInterceptShiftClick(List<Slot> inventorySlots, int index) {
		if (index >= 12 && index < inventorySlots.size()) {
			Slot slot = inventorySlots.get(index);
			if (slot != null && slot.getHasStack()) {
				ItemStack stack = slot.getStack();
				return stack != null && (stack.getItem() instanceof LeafiaRodItem || stack.getItem() instanceof ItemPlateFuel);
			}
		}
		return false;
	}

	public static ItemStack handleShiftClick(List<Slot> inventorySlots, int index) {
		Slot slot = inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) {
			return null;
		}
		ItemStack stack = slot.getStack();
		ItemStack copy = stack.copy();
		if (!InventoryUtil.mergeItemStack(inventorySlots, stack, 0, 12, false)) {
			return null;
		}
		if (stack.stackSize == 0) {
			slot.putStack(null);
		} else {
			slot.onSlotChanged();
		}
		return copy;
	}
}
