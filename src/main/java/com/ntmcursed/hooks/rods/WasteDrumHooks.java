package com.ntmcursed.hooks.rods;

import com.hbm.tileentity.machine.TileEntityWasteDrum;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.interfaces.rods.IWasteDrumAccess;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Hooks backing {@code TileEntityWasteDrum} cooling and decay heat dissipation for {@link LeafiaRodItem}.
 */
public final class WasteDrumHooks {

	private WasteDrumHooks() { }

	public static void onUpdateEntityTail(TileEntityWasteDrum te, IWasteDrumAccess access) {
		World world = te.getWorldObj();
		if (world == null || world.isRemote) {
			return;
		}
		ItemStack[] slots = access.ntmcursed$getSlots();
		if (slots == null) {
			return;
		}

		boolean hasRod = false;
		for (int i = 0; i < slots.length; i++) {
			if (slots[i] != null && slots[i].getItem() instanceof LeafiaRodItem) {
				hasRod = true;
				break;
			}
		}
		if (!hasRod) {
			return;
		}

		int water = 0;
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			Block b = world.getBlock(te.xCoord + dir.offsetX, te.yCoord + dir.offsetY, te.zCoord + dir.offsetZ);
			if (b == Blocks.water || b == Blocks.flowing_water) {
				water++;
			}
		}
		if (water <= 0) {
			return;
		}

		int r = 72000 / water;
		for (int i = 0; i < slots.length; i++) {
			ItemStack stack = slots[i];
			if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
				LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
				rod.HeatFunction(stack, true, 0, r / (float) (60 * 60 * 5), 20, 100);
				NBTTagCompound tag = stack.getTagCompound();
				if (tag != null) {
					double d = r / 60.0 / 60.0 / 20.0 / 30.0;
					double decay = tag.getDouble("decay");
					tag.setDouble("decay", Math.max(decay - d, 0.0));
				}
			}
		}
	}

	public static Boolean isItemValidForSlotOverride(ItemStack stack) {
		if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
			return true;
		}
		return null;
	}

	public static Boolean canExtractItemOverride(ItemStack stack) {
		if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
			NBTTagCompound tag = stack.getTagCompound();
			double heat = tag != null ? tag.getDouble("heat") : 20.0;
			return heat < 50.0;
		}
		return null;
	}
}
