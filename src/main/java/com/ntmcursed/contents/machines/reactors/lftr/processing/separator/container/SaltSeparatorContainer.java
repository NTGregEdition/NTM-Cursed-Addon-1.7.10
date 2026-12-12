package com.ntmcursed.contents.machines.reactors.lftr.processing.separator.container;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.fluidmk2.IFillableItem;
import com.hbm.inventory.FluidContainer;
import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.SlotCraftingOutput;
import com.hbm.inventory.SlotNonRetarded;
import com.hbm.inventory.container.ContainerBase;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBlueprints;
import com.hbm.items.machine.ItemMachineUpgrade;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.IFluidContainerItem;

/** Container for the Salt Fuel Separation Plant GUI. */
public class SaltSeparatorContainer extends ContainerBase {

	public SaltSeparatorContainer(InventoryPlayer invPlayer, IInventory separator) {
		super(invPlayer, separator);

		// Battery
		this.addSlotToContainer(new SlotNonRetarded(separator, 0, 152, 81));
		// Schematic
		this.addSlotToContainer(new SlotNonRetarded(separator, 1, 35, 126));
		// Upgrades
		this.addSlots(separator, 2, 152, 108, 2, 1);
		// Fluid Input
		this.addSlots(separator, 4, 26, 54, 1, 2);
		this.addTakeOnlySlots(separator, 6, 26, 72, 1, 2);
		// Fluid Output
		this.addSlots(separator, 8, 80, 54, 1, 3);
		this.addTakeOnlySlots(separator, 11, 80, 72, 1, 3);

		this.playerInv(invPlayer, 8, 174);
	}

	private static boolean isEmptyHbmContainer(ItemStack stack) {
		for (FluidContainer container : FluidContainerRegistry.allContainers) {
			if (container.emptyContainer != null
					&& container.emptyContainer.getItem() == stack.getItem()
					&& container.emptyContainer.getItemDamage() == stack.getItemDamage()) {
				return true;
			}
		}
		if (stack.getItem() instanceof IFillableItem) {
			return ((IFillableItem) stack.getItem()).getFill(stack) == 0;
		}
		return false;
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		ItemStack slotOriginal = null;
		Slot slot = (Slot) this.inventorySlots.get(index);

		if (slot != null && slot.getHasStack()) {
			ItemStack slotStack = slot.getStack();
			slotOriginal = slotStack.copy();

			int tileSize = tile.getSizeInventory();

			if (index < tileSize) {
				SlotCraftingOutput.checkAchievements(player, slotStack);
				if (!this.mergeItemStack(slotStack, tileSize, this.inventorySlots.size(), true)) {
					return null;
				}
			} else {
				if (slotOriginal.getItem() instanceof IBatteryItem || slotOriginal.getItem() == ModItems.battery_creative) {
					if (!this.mergeItemStack(slotStack, 0, 1, false)) {
						return null;
					}
				} else if (slotOriginal.getItem() instanceof ItemBlueprints) {
					if (!this.mergeItemStack(slotStack, 1, 2, false)) {
						return null;
					}
				} else if (slotOriginal.getItem() instanceof ItemMachineUpgrade) {
					if (!this.mergeItemStack(slotStack, 2, 4, false)) {
						return null;
					}
				} else {
					FluidType hbmType = FluidContainerRegistry.getFluidType(slotOriginal);
					int hbmAmount = (hbmType != null && hbmType != Fluids.NONE)
						? FluidContainerRegistry.getFluidContent(slotOriginal, hbmType)
						: 0;
					boolean hbmFillableFull = slotOriginal.getItem() instanceof IFillableItem
						&& ((IFillableItem) slotOriginal.getItem()).getFill(slotOriginal) > 0;

					boolean forgeFull = net.minecraftforge.fluids.FluidContainerRegistry.isFilledContainer(slotOriginal);
					boolean forgeEmpty = net.minecraftforge.fluids.FluidContainerRegistry.isEmptyContainer(slotOriginal);
					if (slotOriginal.getItem() instanceof IFluidContainerItem) {
						net.minecraftforge.fluids.FluidStack fs = ((IFluidContainerItem) slotOriginal.getItem()).getFluid(slotOriginal);
						if (fs != null && fs.amount > 0) {
							forgeFull = true;
						} else {
							forgeEmpty = true;
						}
					}

					boolean isFluidFull = hbmAmount > 0 || hbmFillableFull || forgeFull;
					boolean isFluidEmpty = !isFluidFull && (isEmptyHbmContainer(slotOriginal) || forgeEmpty);

					if (isFluidFull) {
						if (!this.mergeItemStack(slotStack, 4, 6, false)) {
							return null;
						}
					} else if (isFluidEmpty) {
						if (!this.mergeItemStack(slotStack, 8, 11, false)) {
							return null;
						}
					} else {
						return null;
					}
				}
			}

			if (slotStack.stackSize == 0) {
				slot.putStack(null);
			} else {
				slot.onSlotChanged();
			}

			slot.onPickupFromSlot(player, slotStack);
		}

		return slotOriginal;
	}
}
