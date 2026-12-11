package com.ntmcursed.dfc;

import static com.hbm.inventory.OreDictManager.MAGTUNG;
import static com.hbm.inventory.OreDictManager.PU;
import static com.hbm.inventory.OreDictManager.REDSTONE;
import static com.hbm.inventory.OreDictManager.SBD;
import static com.hbm.inventory.OreDictManager.U;
import static com.hbm.inventory.OreDictManager.U238;
import static com.hbm.inventory.OreDictManager.W;

import java.util.ArrayList;
import java.util.List;

import com.hbm.items.ModItems;
import com.ntmcursed.dfc.block.CursedBlocks;

import cpw.mods.fml.common.FMLLog;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** Spark crate conversions. NTM 1.7.10 has no such registry, so this copies the 1.12.2 community edition one plus Leafia's additions. */
public final class DfcRecipes {

	private static final List<Entry> RECIPES = new ArrayList<>();

	private DfcRecipes() { }

	private static final class Entry {
		final int oreId;
		final Item item;
		final long flux;
		final ItemStack output;

		Entry(int oreId, Item item, long flux, ItemStack output) {
			this.oreId = oreId;
			this.item = item;
			this.flux = flux;
			this.output = output;
		}

		ItemStack[] inputs() {
			if(item != null) return new ItemStack[] {new ItemStack(item)};
			List<ItemStack> ores = OreDictionary.getOres(OreDictionary.getOreName(oreId));
			ItemStack[] stacks = new ItemStack[ores.size()];
			for(int i = 0; i < stacks.length; i++) stacks[i] = ores.get(i).copy();
			return stacks;
		}

		boolean matches(ItemStack stack) {
			if(item != null)
				return stack.getItem() == item && stack.getItemDamage() == 0;
			for(int id : OreDictionary.getOreIDs(stack))
				if(id == oreId) return true;
			return false;
		}
	}

	/** Read-only copy of a recipe for the NEI page. */
	public static final class View {
		public final ItemStack[] inputs;
		public final long flux;
		public final ItemStack output;

		View(ItemStack[] inputs, long flux, ItemStack output) {
			this.inputs = inputs;
			this.flux = flux;
			this.output = output;
		}
	}

	public static List<View> view() {
		List<View> views = new ArrayList<>();
		for(Entry entry : RECIPES) {
			ItemStack[] inputs = entry.inputs();
			if(inputs.length > 0) views.add(new View(inputs, entry.flux, entry.output.copy()));
		}
		return views;
	}

	public static void setRecipe(long flux, String ore, ItemStack output) {
		RECIPES.add(new Entry(OreDictionary.getOreID(ore), null, flux, output));
	}

	public static void setRecipe(long flux, Item item, ItemStack output) {
		if(item == null || output.getItem() == null) {
			FMLLog.warning("[ntmcursed] Skipping a spark recipe with a missing item");
			return;
		}
		RECIPES.add(new Entry(-1, item, flux, output));
	}

	private static Entry find(ItemStack stack) {
		for(Entry entry : RECIPES)
			if(entry.matches(stack)) return entry;
		return null;
	}

	/** @return flux needed to convert the stack, or -1 if there is no recipe */
	public static long getRequiredFlux(ItemStack stack) {
		Entry entry = find(stack);
		return entry == null ? -1L : entry.flux;
	}

	public static ItemStack getOutput(ItemStack stack) {
		Entry entry = find(stack);
		return entry == null ? null : entry.output.copy();
	}

	/** Skipped because the items do not exist in 1.7.10: lesser to greater unobtainium nugget and U-238 nugget to U-238m2 nugget. */
	public static void register() {
		// 1.7.10 has no separate roasted marshmallow item, it is the second subtype
		setRecipe(10_000L, ModItems.marshmallow, new ItemStack(ModItems.marshmallow, 1, 1));

		// the community edition's own entry, which 1.7.10 hard-codes in the crate instead
		setRecipe(10_000_000L, ModItems.billet_polonium, new ItemStack(ModItems.billet_yharonite));

		setRecipe(200_000L, REDSTONE.dust(), new ItemStack(ModItems.ingot_mercury));
		setRecipe(200_000L, REDSTONE.block(), new ItemStack(ModItems.bottle_mercury));

		setRecipe(1_000_000L, W.dust(), new ItemStack(ModItems.powder_magnetized_tungsten));
		setRecipe(1_000_000L, W.ingot(), new ItemStack(ModItems.ingot_magnetized_tungsten));

		setRecipe(6_000_000L, MAGTUNG.dust(), new ItemStack(ModItems.powder_chlorophyte));
		setRecipe(6_000_000L, MAGTUNG.ingot(), new ItemStack(ModItems.powder_chlorophyte));

		setRecipe(20_000_000L, ModItems.powder_chlorophyte, new ItemStack(ModItems.powder_balefire));
		setRecipe(60_000_000L, ModItems.powder_balefire, new ItemStack(ModItems.egg_balefire_shard));
		setRecipe(80_000_000L, ModItems.billet_thorium_fuel, new ItemStack(ModItems.billet_zfb_bismuth));

		setRecipe(120_000_000L, Items.stick, new ItemStack(Blocks.log));
		setRecipe(120_000_000L, Item.getItemFromBlock(Blocks.stone), new ItemStack(Blocks.iron_ore));
		setRecipe(120_000_000L, Item.getItemFromBlock(Blocks.gravel), new ItemStack(Blocks.coal_ore));
		setRecipe(120_000_000L, Item.getItemFromBlock(Blocks.netherrack), new ItemStack(Blocks.quartz_ore));

		setRecipe(200_000_000L, U.nugget(), new ItemStack(ModItems.nugget_schrabidium));
		setRecipe(200_000_000L, U.ingot(), new ItemStack(ModItems.ingot_schrabidium));
		setRecipe(200_000_000L, U.dust(), new ItemStack(ModItems.powder_schrabidium));

		setRecipe(250_000_000L, ModItems.powder_nitan_mix, new ItemStack(ModItems.powder_spark_mix));
		setRecipe(500_000_000L, ModItems.particle_hydrogen, new ItemStack(ModItems.particle_amat));

		setRecipe(2_000_000_000L, PU.nugget(), new ItemStack(ModItems.nugget_euphemium));
		setRecipe(2_000_000_000L, PU.ingot(), new ItemStack(ModItems.ingot_euphemium));
		setRecipe(2_000_000_000L, PU.dust(), new ItemStack(ModItems.powder_euphemium));

		setRecipe(3_000_000_000L, ModItems.particle_amat, new ItemStack(ModItems.particle_aschrab));

		setRecipe(20_000_000_000L, Item.getItemFromBlock(CursedBlocks.block_welded_osmiridium), new ItemStack(CursedBlocks.block_xanaxium));
		setRecipe(20_000_000_000L, SBD.dust(), new ItemStack(ModItems.powder_dineutronium));
		setRecipe(20_000_000_000L, SBD.ingot(), new ItemStack(ModItems.ingot_dineutronium));

		setRecipe(40_000_000_000L, U238.ingot(), new ItemStack(ModItems.ingot_u238m2));

		setRecipe(80_000_000_000L, ModItems.undefined, new ItemStack(ModItems.glitch));
	}
}
