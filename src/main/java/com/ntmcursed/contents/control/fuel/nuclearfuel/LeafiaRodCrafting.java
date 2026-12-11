package com.ntmcursed.contents.control.fuel.nuclearfuel;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Shapeless uncrafting recipe for intact/lightly used Leafia nuclear fuel rods (depletion < 5%).
 * The empty fuel rod casing is preserved automatically via {@link LeafiaRodItem#getContainerItem}.
 */
public class LeafiaRodCrafting implements IRecipe {

	public ItemStack getStack(InventoryCrafting inv) {
		ItemStack stackie = null;
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack == null) {
				continue;
			}
			if (stackie == null) {
				stackie = stack;
			} else {
				return null;
			}
		}
		return stackie;
	}

	@Override
	public boolean matches(InventoryCrafting inv, World worldIn) {
		ItemStack stackie = getStack(inv);
		if (stackie != null && stackie.getItem() instanceof LeafiaRodItem) {
			LeafiaRodItem rod = (LeafiaRodItem) stackie.getItem();
			if (rod.baseItem == null) {
				return false;
			}
			NBTTagCompound tag = stackie.getTagCompound();
			if (tag != null && rod.life > 0 && tag.getDouble("depletion") >= rod.life * 0.05) {
				return false;
			}
			return true;
		}
		return false;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		ItemStack stackie = getStack(inv);
		if (stackie != null && stackie.getItem() instanceof LeafiaRodItem) {
			LeafiaRodItem rod = (LeafiaRodItem) stackie.getItem();
			if (rod.baseItem == null) {
				return null;
			}
			NBTTagCompound tag = stackie.getTagCompound();
			if (tag != null && rod.life > 0 && tag.getDouble("depletion") > rod.life * 0.05) {
				return null;
			}
			return new ItemStack(rod.baseItem, 1, rod.baseMeta);
		}
		return null;
	}

	@Override
	public int getRecipeSize() {
		return 1;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return null;
	}
}
