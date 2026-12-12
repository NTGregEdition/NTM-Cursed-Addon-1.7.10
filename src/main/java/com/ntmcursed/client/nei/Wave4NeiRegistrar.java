package com.ntmcursed.client.nei;

import codechicken.nei.api.API;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemPWRFuel.EnumPWRFuel;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.init.CursedMats;
import com.ntmcursed.init.Wave1ARegistrar;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Registers remaining NEI item blacklist entries ported from upstream {@code _JEIBlacklist}
 * that are not already covered by {@link NEICursedConfig} or {@code Wave2ARegistrar.registerNEI()}.
 */
@SideOnly(Side.CLIENT)
public final class Wave4NeiRegistrar {

	private Wave4NeiRegistrar() {
	}

	/**
	 * Called from {@link NEICursedConfig#loadConfig()}.
	 */
	public static void registerWave4Nei() {
		if (!CursedConfig.disableAddonPWR) {
			hidePwrFuelVariants(ModItems.pwr_fuel);
			hidePwrFuelVariants(ModItems.pwr_fuel_hot);
			hidePwrFuelVariants(ModItems.pwr_fuel_depleted);
		}

		hideAllMetas(CursedItems.billet_kys);
		hideBlockItem(Wave3ElevatorRegistrar.elevator_light);
		hideAllMetas(findItem("record_digamma", "digamma_record", "digammaRecord"));
		hideAllMetas(Wave1ARegistrar.am_rifle_cell_mysticite);
		hideAllMetas(Wave1ARegistrar.am_rifle_cell_mysticite_filled);

		if (ModItems.part_receiver_light != null) {
			API.hideItem(new ItemStack(ModItems.part_receiver_light, 1, CursedMats.MAT_MYSTICITE.id));
		}

		// Technical lit-state blocks that have ItemBlocks; keep *_unlit visible.
		hideBlockItem(CursedBlocks.diverter);
		hideBlockItem(CursedBlocks.control_torch);
		hideBlockItem(findBlock("reserved6", "ateupd"));
	}

	private static void hidePwrFuelVariants(Item item) {
		if (item == null) {
			return;
		}
		for (EnumPWRFuel value : EnumPWRFuel.values()) {
			API.hideItem(new ItemStack(item, 1, value.ordinal()));
		}
		API.hideItem(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
	}

	private static void hideAllMetas(Item item) {
		if (item == null) {
			return;
		}
		API.hideItem(new ItemStack(item, 1, 0));
		API.hideItem(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
	}

	private static void hideBlockItem(Block block) {
		if (block == null) {
			return;
		}
		Item itemBlock = Item.getItemFromBlock(block);
		if (itemBlock != null) {
			API.hideItem(new ItemStack(itemBlock, 1, OreDictionary.WILDCARD_VALUE));
		}
	}

	private static Block findBlock(String... names) {
		for (String name : names) {
			if (name == null || name.isEmpty()) {
				continue;
			}
			Block block = GameRegistry.findBlock(CursedAddon.MODID, name);
			if (block != null) {
				return block;
			}
			if (!name.startsWith("tile.")) {
				block = GameRegistry.findBlock(CursedAddon.MODID, "tile." + name);
				if (block != null) {
					return block;
				}
			}
			block = Block.getBlockFromName(CursedAddon.MODID + ":" + name);
			if (block != null && block != Blocks.air) {
				return block;
			}
		}
		return null;
	}

	private static Item findItem(String... names) {
		for (String name : names) {
			if (name == null || name.isEmpty()) {
				continue;
			}
			Item item = GameRegistry.findItem(CursedAddon.MODID, name);
			if (item != null) {
				return item;
			}
			if (!name.startsWith("item.")) {
				item = GameRegistry.findItem(CursedAddon.MODID, "item." + name);
				if (item != null) {
					return item;
				}
			}
			Object obj = Item.itemRegistry.getObject(CursedAddon.MODID + ":" + name);
			if (obj instanceof Item) {
				return (Item) obj;
			}
			if (!name.startsWith("item.")) {
				obj = Item.itemRegistry.getObject(CursedAddon.MODID + ":item." + name);
				if (obj instanceof Item) {
					return (Item) obj;
				}
			}
		}
		return null;
	}
}
