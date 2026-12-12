package com.ntmcursed.init;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.items.ModItems;
import com.hbm.util.AchievementHandler;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.init.Wave2ARegistrar.LeafiaRods;
import com.ntmcursed.init.Wave2PwrCoreRegistrar.PWR;
import com.ntmcursed.transformer.WorldServerLeafia;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemPickupEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemSmeltedEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatisticsFile;
import net.minecraftforge.common.AchievementPage;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * 1.7.10 Achievement &amp; AchievementPage backport of upstream {@code assets/leafia/advancements/*.json}.
 */
public final class AddonAdvancements {

	public static final String PAGE_NAME = "Leafia's Cursed Addon";

	public static Achievement root_misc;
	public static Achievement loseadvisor;

	public static Achievement progress_dosimeter;
	public static Achievement progress_geiger;
	public static Achievement progress_anvil;
	public static Achievement progress_mask;
	public static Achievement progress_steel;

	public static Achievement zirnox;
	public static Achievement shredder;

	public static Achievement genericfuel;
	public static Achievement openpwr;
	public static Achievement nukepwr;
	public static Achievement nukebwr;

	public static Achievement crucible;
	public static Achievement progress_oil_1;
	public static Achievement soldering;
	public static Achievement progress_oil_2;
	public static Achievement progress_oil_3;
	public static Achievement arcwelder;
	public static Achievement progress_refinery;
	public static Achievement progress_fraction;
	public static Achievement progress_crack;

	public static Achievement zetalite;
	public static Achievement nukeapr;

	public static Achievement fullerene;
	public static Achievement icf;
	public static Achievement pa;
	public static Achievement dgomega;

	public static AchievementPage page;

	private static final Map<Item, Achievement[]> ITEM_TRIGGERS = new HashMap<Item, Achievement[]>();
	private static final List<Achievement> ALL = new ArrayList<Achievement>();
	private static boolean registered = false;

	private AddonAdvancements() {
	}

	public static void init() {
		register();
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;

		Item advisor = resolveAdvisorItem();

		root_misc = make("root_misc", 0, 0, safeStack(ModItems.key_red), null, false, true);
		loseadvisor = make("loseadvisor", 0, 2, safeStack(advisor != null ? advisor : ModItems.key_red), root_misc, true, false);

		progress_dosimeter = make("progress_dosimeter", -2, 0, safeStack(ModItems.dosimeter), root_misc, false, false);
		progress_geiger = make("progress_geiger", -4, 0, safeStack(ModItems.geiger_counter), progress_dosimeter, false, false);
		progress_anvil = make("progress_anvil", -2, -2, safeStack(ModBlocks.anvil_iron), root_misc, false, false);
		progress_mask = make("progress_mask", -2, 2, safeStack(ModItems.mask_rag), root_misc, false, false);
		progress_steel = make("progress_steel", 2, -2, safeStack(ModItems.ingot_steel), root_misc, false, false);

		zirnox = make("zirnox", 2, 0, safeStack(ModBlocks.reactor_zirnox), root_misc, false, false);
		shredder = make("shredder", 2, 2, safeStack(ModBlocks.machine_shredder), root_misc, false, false);

		genericfuel = make("genericfuel", 4, 0, safeStack(LeafiaRods.leafRodMEU235), root_misc, false, false);
		openpwr = make("openpwr", 6, 0, safeStack(PWR.terminal), genericfuel, true, false);
		nukepwr = make("nukepwr", 8, -1, safeStack(ModItems.debris_metal), openpwr, true, false);
		nukebwr = make("nukebwr", 8, 1, safeStack(ModItems.fluid_icon), openpwr, true, false);

		crucible = make("crucible", 4, 2, safeStack(ModBlocks.machine_crucible), root_misc, false, false);
		progress_oil_1 = make("progress_oil_1", 6, 2, safeStack(ModBlocks.machine_well), crucible, false, false);
		soldering = make("soldering", 6, 4, safeStack(ModBlocks.machine_soldering_station), progress_oil_1, false, false);
		progress_oil_2 = make("progress_oil_2", 8, 2, safeStack(ModBlocks.machine_pumpjack), progress_oil_1, false, false);
		progress_oil_3 = make("progress_oil_3", 10, 2, safeStack(ModBlocks.machine_fracking_tower), progress_oil_2, true, false);
		arcwelder = make("arcwelder", 6, 3, safeStack(ModBlocks.machine_arc_welder), progress_oil_1, false, false);
		progress_refinery = make("progress_refinery", 8, 3, safeStack(ModBlocks.machine_refinery), arcwelder, false, false);
		progress_fraction = make("progress_fraction", 10, 3, safeStack(ModBlocks.machine_fraction_tower), progress_refinery, false, false);
		progress_crack = make("progress_crack", 12, 3, safeStack(ModBlocks.machine_catalytic_cracker), progress_fraction, true, false);

		zetalite = make("zetalite", 4, -2, safeStack(Wave1ARegistrar.ore_corium_zetalite), root_misc, false, false);
		nukeapr = make("nukeapr", 6, -2, safeStack(Wave1ARegistrar.particle_absorption), zetalite, true, false);

		fullerene = make("fullerene", 4, -4, safeStack(ModItems.ingot_cft), root_misc, false, false);
		icf = make("icf", 6, -4, safeStack(ModBlocks.icf, ModBlocks.struct_icf_core), fullerene, false, false);
		pa = make("pa", 2, -4, safeStack(ModBlocks.pa_detector), root_misc, false, false);
		dgomega = make("dgomega", 0, -2, safeStack(LeafiaRods.leafRodDGOmega), root_misc, true, false);

		page = new AchievementPage(PAGE_NAME, ALL.toArray(new Achievement[0]));
		AchievementPage.registerAchievementPage(page);

		// Inventory-changed triggers mirroring upstream advancement JSON conditions
		bindItem(Blocks.crafting_table, root_misc);
		bindItem(ModBlocks.machine_arc_welder, arcwelder);
		bindItem(ModBlocks.machine_crucible, crucible);
		bindItem(ModItems.ingot_cft, fullerene);
		bindItem(LeafiaRods.leafRodMEU235, genericfuel);
		bindItem(ModBlocks.struct_icf_core, icf);
		bindItem(ModBlocks.pa_detector, pa);
		bindItem(ModBlocks.anvil_iron, progress_anvil);
		bindItem(ModBlocks.machine_catalytic_cracker, progress_crack);
		bindItem(ModItems.dosimeter, progress_dosimeter);
		bindItem(ModBlocks.machine_fraction_tower, progress_fraction);
		bindItem(ModItems.geiger_counter, progress_geiger);
		bindItem(ModItems.mask_rag, progress_mask);
		bindItem(ModBlocks.machine_well, progress_oil_1);
		bindItem(ModBlocks.machine_pumpjack, progress_oil_2);
		bindItem(ModBlocks.machine_fracking_tower, progress_oil_3);
		bindItem(ModBlocks.machine_refinery, progress_refinery);
		bindItem(ModItems.ingot_steel, progress_steel);
		bindItem(ModBlocks.machine_shredder, shredder);
		bindItem(ModBlocks.machine_soldering_station, soldering);
		bindItem(CursedItems.ingot_nc279, zetalite);
		bindItem(CursedItems.ingot_taintium, zetalite);
		bindItem(ModBlocks.reactor_zirnox, zirnox);

		// Also hook HBM's crafting achievement map where one-to-one items apply
		registerHbmCrafting(Blocks.crafting_table, root_misc);
		registerHbmCrafting(ModBlocks.machine_arc_welder, arcwelder);
		registerHbmCrafting(ModBlocks.machine_crucible, crucible);
		registerHbmCrafting(LeafiaRods.leafRodMEU235, genericfuel);
		registerHbmCrafting(ModBlocks.struct_icf_core, icf);
		registerHbmCrafting(ModBlocks.pa_detector, pa);
		registerHbmCrafting(ModBlocks.anvil_iron, progress_anvil);
		registerHbmCrafting(ModBlocks.machine_catalytic_cracker, progress_crack);
		registerHbmCrafting(ModItems.dosimeter, progress_dosimeter);
		registerHbmCrafting(ModBlocks.machine_fraction_tower, progress_fraction);
		registerHbmCrafting(ModItems.geiger_counter, progress_geiger);
		registerHbmCrafting(ModItems.mask_rag, progress_mask);
		registerHbmCrafting(ModBlocks.machine_well, progress_oil_1);
		registerHbmCrafting(ModBlocks.machine_pumpjack, progress_oil_2);
		registerHbmCrafting(ModBlocks.machine_fracking_tower, progress_oil_3);
		registerHbmCrafting(ModBlocks.machine_refinery, progress_refinery);
		registerHbmCrafting(ModBlocks.machine_shredder, shredder);
		registerHbmCrafting(ModBlocks.machine_soldering_station, soldering);
		registerHbmCrafting(ModBlocks.reactor_zirnox, zirnox);

		EventHandler handler = new EventHandler();
		FMLCommonHandler.instance().bus().register(handler);
		MinecraftForge.EVENT_BUS.register(handler);

		final BiConsumer<EntityItem, EntityPlayer> prevLostHook = WorldServerLeafia.onDroppedItemLostHook;
		WorldServerLeafia.onDroppedItemLostHook = new BiConsumer<EntityItem, EntityPlayer>() {
			@Override
			public void accept(EntityItem entityItem, EntityPlayer player) {
				if (prevLostHook != null) {
					prevLostHook.accept(entityItem, player);
				}
				if (player == null || entityItem == null) {
					return;
				}
				ItemStack stack = entityItem.getEntityItem();
				Item adv = resolveAdvisorItem();
				if (stack != null && adv != null && stack.getItem() == adv) {
					grantAchievement(player, loseadvisor);
				}
			}
		};
	}

	private static Achievement make(String id, int col, int row, ItemStack icon, Achievement parent, boolean special, boolean independent) {
		Achievement ach = new Achievement("achievement.leafia." + id, "leafia." + id, col, row, icon, parent);
		if (special) {
			ach.setSpecial();
		}
		if (independent) {
			ach.initIndependentStat();
		}
		ach.registerStat();
		ALL.add(ach);
		return ach;
	}

	private static ItemStack safeStack(Item item) {
		return new ItemStack(item != null ? item : ModItems.key_red);
	}

	private static ItemStack safeStack(Block block) {
		return safeStack(block, null);
	}

	private static ItemStack safeStack(Block primary, Block fallback) {
		if (primary != null && Item.getItemFromBlock(primary) != null) {
			return new ItemStack(primary);
		}
		if (fallback != null && Item.getItemFromBlock(fallback) != null) {
			return new ItemStack(fallback);
		}
		return new ItemStack(ModItems.key_red);
	}

	private static Item resolveAdvisorItem() {
		if (LeafiaServerListener.HandlerServer.advisorItem != null) {
			Item item = LeafiaServerListener.HandlerServer.advisorItem.get();
			if (item != null) {
				return item;
			}
		}
		return GameRegistry.findItem(CursedAddon.MODID, "advisor");
	}

	private static void bindItem(Block block, Achievement... achievements) {
		if (block != null) {
			bindItem(Item.getItemFromBlock(block), achievements);
		}
	}

	private static void bindItem(Item item, Achievement... achievements) {
		if (item == null || achievements == null || achievements.length == 0) {
			return;
		}
		Achievement[] existing = ITEM_TRIGGERS.get(item);
		if (existing == null) {
			ITEM_TRIGGERS.put(item, achievements);
		} else {
			Achievement[] merged = new Achievement[existing.length + achievements.length];
			System.arraycopy(existing, 0, merged, 0, existing.length);
			System.arraycopy(achievements, 0, merged, existing.length, achievements.length);
			ITEM_TRIGGERS.put(item, merged);
		}
	}

	private static void registerHbmCrafting(Block block, Achievement achievement) {
		if (block != null && Item.getItemFromBlock(block) != null) {
			AchievementHandler.craftingAchievements.put(new ComparableStack(block), achievement);
		}
	}

	private static void registerHbmCrafting(Item item, Achievement achievement) {
		if (item != null) {
			AchievementHandler.craftingAchievements.put(new ComparableStack(item), achievement);
		}
	}

	/** Grants an achievement and recursively unlocks any unmet parent chain so 1.7.10 {@code StatFileWriter} accepts it. */
	public static void grantAchievement(EntityPlayer player, Achievement achievement) {
		if (player == null || achievement == null || player.worldObj == null || player.worldObj.isRemote) {
			return;
		}
		if (player instanceof EntityPlayerMP) {
			StatisticsFile stats = ((EntityPlayerMP) player).func_147099_x();
			if (achievement.parentAchievement != null && !stats.hasAchievementUnlocked(achievement.parentAchievement)) {
				grantAchievement(player, achievement.parentAchievement);
			}
		}
		player.triggerAchievement(achievement);
	}

	public static void grantOpenPwr(EntityPlayer player) {
		grantAchievement(player, openpwr);
	}

	public static void grantNukePwr(EntityPlayer player) {
		grantAchievement(player, nukepwr);
	}

	public static void grantNukeBwr(EntityPlayer player) {
		grantAchievement(player, nukebwr);
	}

	public static void grantNukeApr(EntityPlayer player) {
		grantAchievement(player, nukeapr);
	}

	public static void grantDgOmega(EntityPlayer player) {
		grantAchievement(player, dgomega);
	}

	public static void grantLoseAdvisor(EntityPlayer player) {
		grantAchievement(player, loseadvisor);
	}

	public static void checkStack(EntityPlayer player, ItemStack stack) {
		if (player == null || stack == null || stack.getItem() == null || player.worldObj == null || player.worldObj.isRemote) {
			return;
		}
		Achievement[] matches = ITEM_TRIGGERS.get(stack.getItem());
		if (matches != null) {
			for (Achievement achievement : matches) {
				grantAchievement(player, achievement);
			}
		}
	}

	public static final class EventHandler {
		@SubscribeEvent
		public void onCrafted(ItemCraftedEvent event) {
			checkStack(event.player, event.crafting);
		}

		@SubscribeEvent
		public void onSmelted(ItemSmeltedEvent event) {
			checkStack(event.player, event.smelting);
		}

		@SubscribeEvent
		public void onPickup(ItemPickupEvent event) {
			if (event.pickedUp != null) {
				checkStack(event.player, event.pickedUp.getEntityItem());
			}
		}

		@SubscribeEvent
		public void onPlayerTick(PlayerTickEvent event) {
			if (event.phase != Phase.END || event.player == null || event.player.worldObj == null || event.player.worldObj.isRemote) {
				return;
			}
			if (event.player.ticksExisted % 40 != 0) {
				return;
			}
			for (int i = 0; i < event.player.inventory.getSizeInventory(); i++) {
				ItemStack stack = event.player.inventory.getStackInSlot(i);
				if (stack != null) {
					checkStack(event.player, stack);
				}
			}
		}

		@SubscribeEvent
		public void onInteract(PlayerInteractEvent event) {
			if (event.action != Action.RIGHT_CLICK_BLOCK || event.world == null || event.world.isRemote || event.entityPlayer == null) {
				return;
			}
			Block block = event.world.getBlock(event.x, event.y, event.z);
			if (block == PWR.terminal || block == PWR.hatch || block == PWR.hatch_alt) {
				grantOpenPwr(event.entityPlayer);
			}
		}
	}
}
