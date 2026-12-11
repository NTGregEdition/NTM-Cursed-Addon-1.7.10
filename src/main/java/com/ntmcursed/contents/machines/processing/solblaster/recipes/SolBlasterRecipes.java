package com.ntmcursed.contents.machines.processing.solblaster.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.type.HazardTypeRadiation;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemRTGPellet;
import com.hbm.util.Tuple.Pair;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.hazards.types.LCERad;
import com.ntmcursed.init.CursedMats;
import com.ntmcursed.init.CursedOreDict;
import com.ntmcursed.init.Wave1ARegistrar;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class SolBlasterRecipes {
	public static final Map<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>> recipes = new HashMap<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>>();
	public static final Map<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>> fallback = new HashMap<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>>();

	public static Item item(Block block) {
		return Item.getItemFromBlock(block);
	}

	public static void register() {
		addRecipe(OreDictManager.SA326.ingot(), ModItems.nugget_euphemium, 0);
		addRecipe(OreDictManager.SA327.ingot(), ModItems.nugget_euphemium, 0);
		addRecipe(OreDictManager.SA326.block(), ModItems.ingot_euphemium, 0);
		addRecipe(OreDictManager.SA327.block(), ModItems.ingot_euphemium, 0);
		addRecipe(CursedOreDict.FS.ingot(), CursedItems.ingot_chydalium, 0);
		addRecipe(CursedOreDict.FS.billet(), CursedItems.billet_chydalium, 0);
		addRecipe(CursedOreDict.FSALLOY.ingot(), CursedItems.ingot_mysticite, 0);
		addFallback(CursedOreDict.FSALLOY.plate(), CursedItems.plate_mysticite, 0);
		addFallback(CursedOreDict.FSALLOY.lightReceiver(), ModItems.part_receiver_light, CursedMats.MAT_MYSTICITE.id);
		addFallback(Wave1ARegistrar.am_rifle_cell_fissite, 0, Wave1ARegistrar.am_rifle_cell_mysticite, 0);
		addRecipe(Wave1ARegistrar.blanket_fissite, 0, Wave1ARegistrar.blanket_mysticite, 0);
		addRecipe(Wave1ARegistrar.blanket_fissite_bundle, 0, Wave1ARegistrar.blanket_mysticite_bundle, 0);

		addFallback(ModItems.egg_balefire_shard, 0);
		addFallback(ModItems.egg_balefire, 0);
	}

	public static class ItemOrOreDict {
		public final Item item;
		public final String dict;
		public final boolean isOreDict;

		public ItemOrOreDict(Item item) {
			this.item = item;
			this.dict = null;
			this.isOreDict = false;
		}

		public ItemOrOreDict(String dict) {
			this.item = null;
			this.dict = dict;
			this.isOreDict = true;
		}

		@Override
		public int hashCode() {
			if (isOreDict) {
				return dict != null ? dict.hashCode() : 0;
			}
			return item != null ? item.hashCode() : 0;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj) return true;
			if (!(obj instanceof ItemOrOreDict)) return false;
			ItemOrOreDict other = (ItemOrOreDict) obj;
			if (!isOreDict && !other.isOreDict) {
				return item == other.item;
			}
			if (isOreDict && other.isOreDict && dict != null && dict.equals(other.dict)) {
				return true;
			}
			List<ComparableStack> a = new ArrayList<ComparableStack>();
			List<ComparableStack> b = new ArrayList<ComparableStack>();
			if (isOreDict) {
				for (ItemStack ore : OreDictionary.getOres(dict)) {
					a.add(new ComparableStack(ore));
				}
			} else if (item != null) {
				a.add(new ComparableStack(item, 1, 0));
			}
			if (other.isOreDict) {
				for (ItemStack ore : OreDictionary.getOres(other.dict)) {
					b.add(new ComparableStack(ore));
				}
			} else if (other.item != null) {
				b.add(new ComparableStack(other.item, 1, 0));
			}
			for (ComparableStack c : a) {
				for (ComparableStack d : b) {
					if (c.equals(d)) {
						return true;
					}
				}
			}
			return false;
		}
	}

	public static final List<Function<ItemStack, ItemStack>> fallbackEvaluators = new ArrayList<Function<ItemStack, ItemStack>>();

	static {
		// Nuclear / RTG pellets (fissite_shield deferred to Wave 4)
		fallbackEvaluators.add(new Function<ItemStack, ItemStack>() {
			@Override
			public ItemStack apply(ItemStack stack) {
				if (stack.getItem() instanceof ItemRTGPellet) {
					ItemStack decay = ((ItemRTGPellet) stack.getItem()).getDecayItem();
					return decay != null ? decay.copy() : null;
				} else if (stack.getItem() instanceof LeafiaRodItem) {
					LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
					if (rod.newFuel != null) {
						NBTTagCompound data = stack.getTagCompound();
						NBTTagCompound newData = data != null ? (NBTTagCompound) data.copy() : new NBTTagCompound();
						newData.setDouble("depletion", 0.0D);
						ItemStack newStack = new ItemStack(rod.newFuel, 1, 0);
						newStack.setTagCompound(newData);
						return newStack;
					}
				}
				return stack;
			}
		});
		// Organics
		fallbackEvaluators.add(new Function<ItemStack, ItemStack>() {
			@Override
			public ItemStack apply(ItemStack stack) {
				if (stack.getItem() instanceof ItemFood) {
					return null;
				}
				if (stack.getItem() instanceof ItemBlock) {
					Block block = ((ItemBlock) stack.getItem()).field_150939_a;
					if (block != null) {
						Material mat = block.getMaterial();
						if (mat == Material.wood || mat == Material.plants || mat == Material.cactus || mat == Material.dragonEgg || mat == Material.web) {
							return null;
						}
					}
				}
				return stack;
			}
		});
		// Radioactive items -> slaked sellafield
		fallbackEvaluators.add(new Function<ItemStack, ItemStack>() {
			@Override
			public ItemStack apply(ItemStack stack) {
				boolean isRadioactive = false;
				List<HazardEntry> hazards = HazardSystem.getHazardsFromStack(stack);
				if (hazards != null) {
					for (HazardEntry hazard : hazards) {
						if (hazard.getType() instanceof HazardTypeRadiation || hazard.getType() instanceof LCERad) {
							isRadioactive = true;
							break;
						}
					}
				}
				if (isRadioactive) {
					return new ItemStack(ModBlocks.sellafield_slaked);
				}
				return stack;
			}
		});
	}

	public static boolean isValidInput(ItemStack stack) {
		if (stack == null || stack.stackSize <= 0) {
			return false;
		}
		return isValidInput(stack.getItem(), stack.getItemDamage());
	}

	public static boolean isValidInput(Item item, int meta) {
		ItemOrOreDict iod = getValidIOD(recipes, item, meta);
		if (iod != null && recipes.containsKey(iod)) {
			if (iod.isOreDict) meta = 0;
			if (recipes.get(iod).containsKey(meta)) {
				return true;
			}
		}
		return false;
	}

	public static ItemOrOreDict getValidIOD(Map<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>> map, Item item, int meta) {
		if (item == null) return null;
		ItemOrOreDict iod = new ItemOrOreDict(item);
		if (!map.containsKey(iod)) {
			int[] ids = OreDictionary.getOreIDs(new ItemStack(item, 1, meta));
			for (int id : ids) {
				ItemOrOreDict iod1 = new ItemOrOreDict(OreDictionary.getOreName(id));
				if (map.containsKey(iod1)) {
					iod = iod1;
					break;
				}
			}
		}
		return iod;
	}

	public static ItemStack getOutput(Map<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>> map, ItemStack stack) {
		if (stack == null) return null;
		return getOutput(map, stack.getItem(), stack.getItemDamage());
	}

	public static ItemStack getOutput(Map<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>> map, Item item, int meta) {
		ItemOrOreDict iod = getValidIOD(map, item, meta);
		if (iod != null && map.containsKey(iod)) {
			if (iod.isOreDict) meta = 0;
			if (map.get(iod).containsKey(meta)) {
				Pair<Item, Integer> pair = map.get(iod).get(meta);
				if (pair == null) {
					return null;
				}
				return new ItemStack(pair.getKey(), 1, pair.getValue());
			}
		}
		return null;
	}

	private static boolean hasRecipeKey(Map<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>> map, Item item, int meta) {
		ItemOrOreDict iod = getValidIOD(map, item, meta);
		if (iod != null && map.containsKey(iod)) {
			if (iod.isOreDict) meta = 0;
			return map.get(iod).containsKey(meta);
		}
		return false;
	}

	private static boolean hasRecipeKey(Map<ItemOrOreDict, Map<Integer, Pair<Item, Integer>>> map, String dict) {
		ItemOrOreDict iod = new ItemOrOreDict(dict);
		return map.containsKey(iod) && map.get(iod).containsKey(0);
	}

	public static void addRecipe(Item itemIn, int metaIn, Item itemOut, int metaOut) {
		ItemOrOreDict iod = new ItemOrOreDict(itemIn);
		Map<Integer, Pair<Item, Integer>> map = recipes.get(iod);
		if (map == null) {
			map = new HashMap<Integer, Pair<Item, Integer>>();
			recipes.put(iod, map);
		}
		if (map.containsKey(metaIn)) {
			throw new LeafiaDevFlaw("SOL Blaster recipe conflict! (" + Item.itemRegistry.getNameForObject(itemIn) + ":" + metaIn + ")");
		}
		map.put(metaIn, new Pair<Item, Integer>(itemOut, metaOut));
	}

	public static void addFallback(Item itemIn, int metaIn, Item itemOut, int metaOut) {
		ItemOrOreDict iod = new ItemOrOreDict(itemIn);
		Map<Integer, Pair<Item, Integer>> map = fallback.get(iod);
		if (map == null) {
			map = new HashMap<Integer, Pair<Item, Integer>>();
			fallback.put(iod, map);
		}
		map.put(metaIn, new Pair<Item, Integer>(itemOut, metaOut));
	}

	public static void addFallback(Item itemIn, int metaIn) {
		ItemOrOreDict iod = new ItemOrOreDict(itemIn);
		Map<Integer, Pair<Item, Integer>> map = fallback.get(iod);
		if (map == null) {
			map = new HashMap<Integer, Pair<Item, Integer>>();
			fallback.put(iod, map);
		}
		map.put(metaIn, null);
	}

	public static void addRecipe(String itemIn, Item itemOut, int metaOut) {
		ItemOrOreDict iod = new ItemOrOreDict(itemIn);
		Map<Integer, Pair<Item, Integer>> map = recipes.get(iod);
		if (map == null) {
			map = new HashMap<Integer, Pair<Item, Integer>>();
			recipes.put(iod, map);
		}
		if (map.containsKey(0)) {
			throw new LeafiaDevFlaw("SOL Blaster recipe conflict! (" + itemIn + ")");
		}
		map.put(0, new Pair<Item, Integer>(itemOut, metaOut));
	}

	public static void addFallback(String itemIn, Item itemOut, int metaOut) {
		ItemOrOreDict iod = new ItemOrOreDict(itemIn);
		Map<Integer, Pair<Item, Integer>> map = fallback.get(iod);
		if (map == null) {
			map = new HashMap<Integer, Pair<Item, Integer>>();
			fallback.put(iod, map);
		}
		map.put(0, new Pair<Item, Integer>(itemOut, metaOut));
	}

	public static void addFallback(String itemIn) {
		ItemOrOreDict iod = new ItemOrOreDict(itemIn);
		Map<Integer, Pair<Item, Integer>> map = fallback.get(iod);
		if (map == null) {
			map = new HashMap<Integer, Pair<Item, Integer>>();
			fallback.put(iod, map);
		}
		map.put(0, null);
	}

	public static ItemStack processItem(ItemStack stack) {
		if (stack == null || stack.stackSize <= 0) {
			return null;
		}
		if (stack.hasTagCompound() && stack.getTagCompound().hasKey("ntmContagion")) {
			NBTTagCompound tag = stack.getTagCompound();
			tag.removeTag("ntmContagion");
			if (tag.hasNoTags()) {
				stack.setTagCompound(null);
			}
		}
		if (hasRecipeKey(recipes, stack.getItem(), stack.getItemDamage())) {
			return getOutput(recipes, stack);
		}
		if (hasRecipeKey(fallback, stack.getItem(), stack.getItemDamage())) {
			return getOutput(fallback, stack);
		}
		for (Function<ItemStack, ItemStack> func : fallbackEvaluators) {
			ItemStack ret = func.apply(stack);
			if (ret != stack) {
				return ret;
			}
		}
		return stack;
	}
}
