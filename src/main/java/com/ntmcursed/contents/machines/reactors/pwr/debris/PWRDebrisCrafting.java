package com.ntmcursed.contents.machines.reactors.pwr.debris;

import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck;
import net.minecraft.block.Block;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class PWRDebrisCrafting implements IRecipe {

	@Override
	public boolean matches(InventoryCrafting inv, World worldIn) {
		if (inv.getSizeInventory() == 9) {
			ItemStack oneStack = null;
			for (int i = 0; i < 9; i++) {
				ItemStack stack = inv.getStackInSlot(i);
				if (stack == null) {
					return false;
				}
				if (oneStack == null) {
					oneStack = stack;
				} else if (oneStack.getItem() != stack.getItem()
						|| oneStack.getItemDamage() != stack.getItemDamage()
						|| !ItemStack.areItemStackTagsEqual(oneStack, stack)) {
					return false;
				}
			}
			if (oneStack != null && oneStack.getItem() instanceof PWRDebrisItem) {
				return ((PWRDebrisItem) oneStack.getItem()).canBeCraftedBack && oneStack.getTagCompound() != null;
			}
		}
		return false;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		ItemStack stk = inv.getStackInSlot(0);
		if (stk != null && stk.getItem() instanceof PWRDebrisItem) {
			NBTTagCompound nbt = stk.getTagCompound();
			if (nbt != null) {
				Block block = PWRMeshedWreck.resolveBlock(nbt.getString("block"));
				if (block != null) {
					Item blockItem = Item.getItemFromBlock(block);
					if (blockItem != null) {
						int meta = blockItem.getHasSubtypes() ? nbt.getInteger("meta") : 0;
						return new ItemStack(blockItem, 1, meta);
					}
				}
			}
		}
		return null;
	}

	@Override
	public int getRecipeSize() {
		return 9;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return null;
	}
}
