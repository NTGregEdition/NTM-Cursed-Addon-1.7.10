package com.ntmcursed.init;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockBobble.BobbleType;
import com.hbm.config.GeneralConfig;
import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MatDistribution;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.inventory.recipes.ArcFurnaceRecipes.ArcFurnaceRecipe;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.CyclotronRecipes;
import com.hbm.inventory.recipes.ExposureChamberRecipes;
import com.hbm.inventory.recipes.ExposureChamberRecipes.ExposureChamberRecipe;
import com.hbm.inventory.recipes.FuelPoolRecipes;
import com.hbm.inventory.recipes.PUREXRecipe;
import com.hbm.inventory.recipes.PUREXRecipes;
import com.hbm.inventory.recipes.ParticleAcceleratorRecipes;
import com.hbm.inventory.recipes.ParticleAcceleratorRecipes.ParticleAcceleratorRecipe;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ItemEnums.EnumExpensiveType;
import com.hbm.items.ItemEnums.EnumPlantType;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.items.machine.ItemBatterySC.EnumBatterySC;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.items.machine.ItemStamp.StampType;
import com.hbm.main.CraftingManager;
import com.hbm.main.MainRegistry;
import com.hbm.util.CompatExternal;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.consumable.medication.PillMeltdownItem;
import com.ntmcursed.contents.minerals.corium.CoriumOreBase;
import com.ntmcursed.contents.parts.AddonRTGPelletItem;
import com.ntmcursed.contents.parts.depleteds.AddonDepletedFuelItem;
import com.ntmcursed.contents.potion.LeafiaPotion;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.dev.items.itembase.AddonItemHazardBase;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.hazards.ItemRads;
import com.ntmcursed.hazards.types.HazardTypeEndothermic;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;

import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public final class Wave1ARegistrar {
	private static boolean preInitialized = false;
	private static boolean initialized = false;
	private static boolean postInitialized = false;
	private static boolean recipeListenerRegistered = false;

	// Minerals
	public static CoriumOreBase ore_corium_chernobylite;
	public static CoriumOreBase ore_corium_zetalite;

	// Depleted ZIRNOX fuels
	public static final class DepletedFuels {
		public static Item waste_u238;
		public static Item waste_mes;
		public static Item waste_hes;
		public static Item waste_sch;
		public static Item waste_sol;
	}

	// Parts & consumables
	public static Item dna_felid;
	public static Item dna_canid;
	public static Item dna_eevee;
	public static Item particle_dineutron;
	public static Item component_limiter;
	public static Item component_emitter;
	public static Item pellet_rtg_fissium;
	public static Item pellet_rtg_nc279;
	public static Item am_rifle_cell_fissite;
	public static Item am_rifle_cell_mysticite;
	public static Item am_rifle_cell_mysticite_filled;
	public static Item particle_taint;
	public static Item particle_cloud;
	public static Item particle_chydalium;
	public static Item particle_absorption;
	public static Item grenade_cloud;
	public static Item grenade_pink_cloud;
	public static Item pill_meltdown;
	public static Item blanket_fissite;
	public static Item blanket_mysticite;
	public static Item blanket_fissite_bundle;
	public static Item blanket_mysticite_bundle;

	private Wave1ARegistrar() {}

	public static void preInit() {
		if (preInitialized) {
			return;
		}
		preInitialized = true;

		LeafiaPotion.init();
		registerBlocks();
		registerItems();
	}

	public static void init() {
		if (initialized) {
			return;
		}
		initialized = true;

		wireServerHooks();
		registerOreDict();
		registerCraftingRecipes();
		registerMachineRecipeListener();
	}

	public static void postInit() {
		if (postInitialized) {
			return;
		}
		postInitialized = true;

		registerHazards();
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		// 1.7.10 binds block and item IIcons automatically via setTextureName / setBlockTextureName.
	}

	private static void registerBlocks() {
		ore_corium_chernobylite = (CoriumOreBase) new CoriumOreBase("ore_corium_chernobylite", 2, "chernobylite")
			.setCreativeTab(MainRegistry.blockTab)
			.setHardness(20.0F)
			.setResistance(9000.0F);
		ore_corium_zetalite = (CoriumOreBase) new CoriumOreBase("ore_corium_zetalite", 3, "zetalite")
			.setCreativeTab(MainRegistry.blockTab)
			.setHardness(50.0F)
			.setResistance(9000.0F);

		registerBlock(ore_corium_chernobylite, "ore_corium_chernobylite");
		registerBlock(ore_corium_zetalite, "ore_corium_zetalite");
	}

	private static void registerItems() {
		DepletedFuels.waste_u238 = registerItem(new AddonDepletedFuelItem("waste_u238", "hbm", "waste_uranium"), "waste_u238");
		DepletedFuels.waste_mes = registerItem(new AddonDepletedFuelItem("waste_mes", "hbm", "waste_schrabidium"), "waste_mes");
		DepletedFuels.waste_hes = registerItem(new AddonDepletedFuelItem("waste_hes", "hbm", "waste_schrabidium"), "waste_hes");
		DepletedFuels.waste_sch = registerItem(new AddonDepletedFuelItem("waste_sch", "hbm", "waste_schrabidium"), "waste_sch");
		DepletedFuels.waste_sol = registerItem(new AddonDepletedFuelItem("waste_sol", "hbm", "waste_schrabidium"), "waste_sol");

		dna_felid = registerItem(new AddonItemBase("dna_felid", "dna").setCreativeTab(null), "dna_felid");
		dna_canid = registerItem(new AddonItemBase("dna_canid", "dna").setCreativeTab(null), "dna_canid");
		dna_eevee = registerItem(new AddonItemBase("dna_eevee", "dna").setCreativeTab(null), "dna_eevee");

		particle_dineutron = registerItem(new AddonItemBase("particle_dineutron").setCreativeTab(MainRegistry.controlTab), "particle_dineutron");

		component_limiter = registerItem(new AddonItemBase("component_limiter").setCreativeTab(MainRegistry.partsTab), "component_limiter");
		component_emitter = registerItem(new AddonItemBase("component_emitter").setCreativeTab(MainRegistry.partsTab), "component_emitter");

		pellet_rtg_fissium = registerItem(
			new AddonItemHazardBase("pellet_rtg_fissium")
				.addRad(ItemRads.fissium.multiply(0.5D))
				.setContainerItem(ModItems.plate_iron)
				.setCreativeTab(MainRegistry.controlTab),
			"pellet_rtg_fissium"
		);
		pellet_rtg_nc279 = registerItem(
			new AddonRTGPelletItem(120, "pellet_rtg_nc279")
				.setDecays(pellet_rtg_fissium, 2000000L, 4)
				.setCreativeTab(MainRegistry.controlTab),
			"pellet_rtg_nc279"
		);

		am_rifle_cell_fissite = registerItem(
			new AddonItemHazardBase("cells_fissite", "resources/parts/fissite_cells")
				.addRad(ItemRads.fissite.multiply(5.0D))
				.setCreativeTab(MainRegistry.partsTab),
			"cells_fissite"
		);
		am_rifle_cell_mysticite = registerItem(
			new AddonItemBase("cells_mysticite", "resources/parts/mysticite_cells")
				.setCreativeTab(MainRegistry.partsTab),
			"cells_mysticite"
		);
		am_rifle_cell_mysticite_filled = registerItem(
			new AddonItemBase("cells_mysticite_filled", "resources/parts/mysticite_cells_filled")
				.setCreativeTab(MainRegistry.partsTab),
			"cells_mysticite_filled"
		);

		particle_taint = registerItem(new AddonItemBase("particle_taint").setCreativeTab(MainRegistry.controlTab), "particle_taint");
		particle_cloud = registerItem(new AddonItemBase("particle_cloud").setCreativeTab(MainRegistry.controlTab), "particle_cloud");
		particle_chydalium = registerItem(new AddonItemBase("particle_chydalium").setCreativeTab(MainRegistry.controlTab), "particle_chydalium");
		particle_absorption = registerItem(
			new AddonItemBase("particle_absorption") {
				@Override
				@SideOnly(Side.CLIENT)
				public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
					for (String s : I18nUtil.resolveKey("item.particle_absorption.desc").split("\\$")) {
						list.add(EnumChatFormatting.YELLOW + s);
					}
				}
			}.setCreativeTab(MainRegistry.controlTab),
			"particle_absorption"
		);

		grenade_cloud = registerItem(new AddonItemBase("grenade_cloud").setCreativeTab(MainRegistry.controlTab), "grenade_cloud");
		grenade_pink_cloud = registerItem(new AddonItemBase("grenade_pink_cloud").setCreativeTab(MainRegistry.controlTab), "grenade_pink_cloud");

		pill_meltdown = registerItem(new PillMeltdownItem("pill_meltdown").setMaxStackSize(1), "pill_meltdown");

		blanket_fissite = registerItem(
			new AddonItemHazardBase("blanket_fissite", "resources/plates/fissite_thin")
				.addRad(ItemRads.fissite.multiply(1.0D / 16.0D))
				.setCreativeTab(MainRegistry.partsTab),
			"blanket_fissite"
		);
		blanket_mysticite = registerItem(
			new AddonItemBase("blanket_mysticite", "resources/plates/mysticite_thin")
				.setCreativeTab(MainRegistry.partsTab),
			"blanket_mysticite"
		);
		blanket_fissite_bundle = registerItem(
			new AddonItemHazardBase("blanket_fissite_bundle", "resources/plates/fissite_thin_bundle")
				.addRad(ItemRads.fissite.multiply(0.5D))
				.setCreativeTab(MainRegistry.partsTab),
			"blanket_fissite_bundle"
		);
		blanket_mysticite_bundle = registerItem(
			new AddonItemBase("blanket_mysticite_bundle", "resources/plates/mysticite_thin_bundle")
				.setCreativeTab(MainRegistry.partsTab),
			"blanket_mysticite_bundle"
		);
	}

	private static Block registerBlock(Block block, String name) {
		GameRegistry.registerBlock(block, ItemBlockBase.class, name);
		return block;
	}

	private static Item registerItem(Item item, String name) {
		GameRegistry.registerItem(item, name);
		return item;
	}

	private static void wireServerHooks() {
		LeafiaServerListener.Unsorted.skinDamagePotion = new Supplier<Potion>() {
			@Override
			public Potion get() {
				return LeafiaPotion.skindamage;
			}
		};
		LeafiaServerListener.Unsorted.skinDamageGetter = new ToIntFunction<EntityLivingBase>() {
			@Override
			public int applyAsInt(EntityLivingBase entity) {
				return LeafiaPotion.getSkinDamage(entity);
			}
		};
		LeafiaServerListener.Unsorted.skinHurter = new BiConsumer<EntityLivingBase, Integer>() {
			@Override
			public void accept(EntityLivingBase entity, Integer maxLevel) {
				LeafiaPotion.hurtSkin(entity, maxLevel);
			}
		};

		FMLCommonHandler.instance().bus().register(new PlayerCooldownHandler());
	}

	public static final class PlayerCooldownHandler {
		@SubscribeEvent
		public void onPlayerTick(TickEvent.PlayerTickEvent event) {
			if (event.phase != TickEvent.Phase.START || event.player == null || event.player.worldObj.isRemote) {
				return;
			}
			if (LeafiaPotion.overdose == null) {
				return;
			}
			NBTTagCompound entityData = event.player.getEntityData();
			if (!entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
				return;
			}
			NBTTagCompound tag = entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
			if (tag.hasKey("pillMeltdownCooldown")) {
				int next = tag.getInteger("pillMeltdownCooldown") - 1;
				if (next > 0) {
					tag.setInteger("pillMeltdownCooldown", next);
					PotionEffect overdose = event.player.getActivePotionEffect(LeafiaPotion.overdose);
					if (overdose != null && overdose.getDuration() >= next - 5) {
						return;
					}
					event.player.addPotionEffect(new PotionEffect(LeafiaPotion.overdose.id, next, 0, false));
				} else {
					tag.removeTag("pillMeltdownCooldown");
				}
			}
		}
	}

	private static void registerOreDict() {
		CursedOreDict.CHERNOBYL.ore(ore_corium_chernobylite);
		CursedOreDict.ZETA.ore(ore_corium_zetalite);
	}

	private static void registerCraftingRecipes() {
		CraftingManager.addShapelessAuto(
			new ItemStack(pellet_rtg_nc279),
			CursedItems.billet_nc279,
			CursedItems.billet_nc279,
			CursedItems.billet_nc279,
			OreDictManager.IRON.plate()
		);
		CraftingManager.addShapelessAuto(
			new ItemStack(CursedItems.billet_fissium, 3),
			new ItemStack(pellet_rtg_fissium)
		);

		CraftingManager.addRecipeAuto(
			new ItemStack(am_rifle_cell_fissite),
			"---", "# #", "---",
			'-', CursedOreDict.FSALLOY.plate(),
			'#', CursedOreDict.FSALLOY.ingot()
		);
		CraftingManager.addShapelessAuto(
			new ItemStack(am_rifle_cell_mysticite_filled),
			new ItemStack(am_rifle_cell_mysticite),
			new ItemStack(ModItems.battery_sc, 1, EnumBatterySC.AU198.ordinal()),
			OreDictManager.EUPH.ingot(),
			OreDictManager.EUPH.ingot(),
			OreDictManager.EUPH.ingot(),
			OreDictManager.EUPH.ingot()
		);

		CraftingManager.addShapelessAuto(
			new ItemStack(particle_taint, 1),
			ModItems.particle_empty,
			CursedOreDict.TN.dust(),
			ModItems.pellet_charged
		);
		CraftingManager.addShapelessAuto(
			new ItemStack(particle_chydalium, 1),
			ModItems.particle_empty,
			CursedOreDict.CH.dust(),
			ModItems.pellet_charged
		);

		CraftingManager.addRecipeAuto(
			new ItemStack(grenade_cloud, 2),
			"SPS", "CTC", "SPS",
			'S', OreDictManager.S.dust(),
			'P', ModItems.powder_poison,
			'C', particle_cloud,
			'T', new ItemStack(ModItems.fluid_tank_full, 1, Fluids.PEROXIDE.getID())
		);
		CraftingManager.addRecipeAuto(
			new ItemStack(grenade_pink_cloud),
			" S ", "ECE", " E ",
			'S', ModItems.powder_spark_mix,
			'E', ModItems.powder_magic,
			'C', grenade_cloud
		);
		CraftingManager.addRecipeAuto(
			new ItemStack(ModBlocks.vent_cloud),
			"IGI", "ICI", "IDI",
			'I', OreDictManager.IRON.plate(),
			'G', Blocks.iron_bars,
			'C', grenade_cloud,
			'D', Blocks.dispenser
		);
		CraftingManager.addRecipeAuto(
			new ItemStack(ModBlocks.vent_pink_cloud),
			"IGI", "ICI", "IDI",
			'I', OreDictManager.IRON.plate(),
			'G', Blocks.iron_bars,
			'C', grenade_pink_cloud,
			'D', Blocks.dispenser
		);

		CraftingManager.addShapelessAuto(
			new ItemStack(pill_meltdown),
			OreDictManager.COAL.dust(),
			OreDictManager.U.dust(),
			OreDictManager.F.dust(),
			ModItems.powder_magic
		);

		CraftingManager.addShapelessAuto(new ItemStack(blanket_fissite, 16), blanket_fissite_bundle);
		CraftingManager.addShapelessAuto(new ItemStack(blanket_mysticite, 16), blanket_mysticite_bundle);
	}

	private static void registerMachineRecipeListener() {
		if (recipeListenerRegistered) {
			return;
		}
		recipeListenerRegistered = true;
		CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
			@Override
			public void onRecipeLoad(String recipeClass) {
				if ("MatDistribution".equals(recipeClass)) {
					registerMatDistribution();
				} else if ("ArcFurnaceRecipes".equals(recipeClass)) {
					registerArcFurnaceRecipes();
				} else if ("FuelPoolRecipes".equals(recipeClass)) {
					registerFuelPoolRecipes();
				} else if ("PUREXRecipes".equals(recipeClass)) {
					registerPurexRecipes();
				} else if ("AssemblyMachineRecipes".equals(recipeClass)) {
					registerAssemblyRecipes();
				} else if ("PressRecipes".equals(recipeClass)) {
					registerPressRecipes();
				} else if ("CentrifugeRecipes".equals(recipeClass)) {
					registerCentrifugeRecipes();
				} else if ("CyclotronRecipes".equals(recipeClass)) {
					registerCyclotronRecipes();
				} else if ("ExposureChamberRecipes".equals(recipeClass)) {
					registerExposureChamberRecipes();
				} else if ("ParticleAcceleratorRecipes".equals(recipeClass)) {
					registerParticleAcceleratorRecipes();
				}
			}
		});
	}

	private static void registerMatDistribution() {
		MatDistribution.registerOre(
			CursedOreDict.CHERNOBYL.ore(),
			Mats.MAT_URANIUM, MaterialShapes.INGOT.q(1),
			Mats.MAT_ZIRCONIUM, MaterialShapes.INGOT.q(1),
			Mats.MAT_SILICON, MaterialShapes.INGOT.q(1),
			Mats.MAT_SCHRABIDIUM, MaterialShapes.NUGGET.q(1),
			CursedMats.MAT_CORIUM, MaterialShapes.QUART.q(1)
		);
	}

	private static void registerArcFurnaceRecipes() {
		ArcFurnaceRecipes.register(
			new ComparableStack(ore_corium_chernobylite),
			new ArcFurnaceRecipe().fluidNull(
				new MaterialStack(Mats.MAT_URANIUM, MaterialShapes.INGOT.q(1)),
				new MaterialStack(Mats.MAT_ZIRCONIUM, MaterialShapes.INGOT.q(1)),
				new MaterialStack(Mats.MAT_SILICON, MaterialShapes.INGOT.q(1)),
				new MaterialStack(Mats.MAT_SCHRABIDIUM, MaterialShapes.NUGGET.q(1)),
				new MaterialStack(CursedMats.MAT_CORIUM, MaterialShapes.QUART.q(1))
			)
		);
		ArcFurnaceRecipes.register(
			new ComparableStack(ore_corium_zetalite),
			new ArcFurnaceRecipe().fluidNull(
				new MaterialStack(CursedMats.MAT_NC279, MaterialShapes.INGOT.q(2)),
				new MaterialStack(CursedMats.MAT_TAINTIUM, MaterialShapes.INGOT.q(2)),
				new MaterialStack(CursedMats.MAT_CORIUM, MaterialShapes.QUART.q(1))
			)
		);
	}

	private static void registerFuelPoolRecipes() {
		addFuelPoolRecipe(DepletedFuels.waste_u238);
		addFuelPoolRecipe(DepletedFuels.waste_mes);
		addFuelPoolRecipe(DepletedFuels.waste_hes);
		addFuelPoolRecipe(DepletedFuels.waste_sch);
		addFuelPoolRecipe(DepletedFuels.waste_sol);
	}

	private static void addFuelPoolRecipe(Item item) {
		FuelPoolRecipes.recipes.put(new ComparableStack(item, 1, 1), new ItemStack(item));
	}

	private static void registerPurexRecipes() {
		PUREXRecipes instance = PUREXRecipes.INSTANCE;
		long zirnoxPower = 1_000L;
		String autoZirnox = "autoswitch.zirnox";

		instance.register((PUREXRecipe) new PUREXRecipe("purex.leafia.zirnoxu238")
			.setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, instance)
			.inputItems(new ComparableStack(DepletedFuels.waste_u238))
			.inputFluids(new FluidStack(Fluids.KEROSENE, 500), new FluidStack(Fluids.NITRIC_ACID, 250))
			.outputItems(
				new ItemStack(ModItems.nugget_u238, 1),
				new ItemStack(ModItems.nugget_pu239, 4),
				new ItemStack(CursedItems.nugget_schraranium, 1),
				new ItemStack(ModItems.nuclear_waste_tiny, 1)
			).setIconToFirstIngredient());

		instance.register((PUREXRecipe) new PUREXRecipe("purex.leafia.zirnoxmes")
			.setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, instance)
			.inputItems(new ComparableStack(DepletedFuels.waste_mes))
			.inputFluids(new FluidStack(Fluids.KEROSENE, 500), new FluidStack(Fluids.NITRIC_ACID, 250))
			.outputItems(
				new ItemStack(ModItems.nugget_solinium, 1),
				new ItemStack(ModItems.nugget_beryllium, 2),
				new ItemStack(ModItems.nuclear_waste_tiny, 1),
				new ItemStack(ModItems.nuclear_waste_tiny, 2)
			).setIconToFirstIngredient());

		instance.register((PUREXRecipe) new PUREXRecipe("purex.leafia.zirnoxhes")
			.setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, instance)
			.inputItems(new ComparableStack(DepletedFuels.waste_hes))
			.inputFluids(new FluidStack(Fluids.KEROSENE, 500), new FluidStack(Fluids.NITRIC_ACID, 250))
			.outputItems(
				new ItemStack(ModItems.nugget_solinium, 2),
				new ItemStack(ModItems.nugget_beryllium, 1),
				new ItemStack(ModItems.nuclear_waste_tiny, 1),
				new ItemStack(ModItems.nuclear_waste_tiny, 2)
			).setIconToFirstIngredient());

		instance.register((PUREXRecipe) new PUREXRecipe("purex.leafia.zirnoxsch")
			.setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, instance)
			.inputItems(new ComparableStack(DepletedFuels.waste_sch))
			.inputFluids(new FluidStack(Fluids.KEROSENE, 500), new FluidStack(Fluids.NITRIC_ACID, 250))
			.outputItems(
				new ItemStack(ModItems.nugget_solinium, 2),
				new ItemStack(ModItems.nugget_solinium, 1),
				new ItemStack(ModItems.nuclear_waste_tiny, 1),
				new ItemStack(ModItems.nuclear_waste_tiny, 2)
			).setIconToFirstIngredient());

		instance.register((PUREXRecipe) new PUREXRecipe("purex.leafia.zirnoxsol")
			.setup(100, zirnoxPower).setNameWrapper("purex.recycle").setGroup(autoZirnox, instance)
			.inputItems(new ComparableStack(DepletedFuels.waste_sol))
			.inputFluids(new FluidStack(Fluids.KEROSENE, 500), new FluidStack(Fluids.NITRIC_ACID, 250))
			.outputItems(
				new ItemStack(ModItems.nugget_australium, 2),
				new ItemStack(ModItems.nugget_euphemium, 1),
				new ItemStack(ModItems.nuclear_waste_tiny, 1),
				new ItemStack(ModItems.nuclear_waste_tiny, 2)
			).setIconToFirstIngredient());
	}

	private static void registerAssemblyRecipes() {
		AssemblyMachineRecipes ass = AssemblyMachineRecipes.INSTANCE;
		ass.register(new GenericRecipe("ass.leafia.ams_stabilizer_part").setup(2500, 100L)
			.outputItems(new ItemStack(component_limiter, 1))
			.inputItems(
				new ComparableStack(ModItems.part_barrel_heavy, 2, Mats.MAT_STEEL.id),
				new OreDictStack(OreDictManager.STEEL.plate(), 32),
				new OreDictStack(OreDictManager.TI.plate(), 18),
				new ComparableStack(ModItems.plate_desh, 12),
				new ComparableStack(ModItems.pipes_steel, 4),
				new ComparableStack(ModItems.circuit, 8, EnumCircuitType.CAPACITOR_BOARD),
				new ComparableStack(ModItems.circuit, 4, EnumCircuitType.BISMOID),
				new OreDictStack(OreDictManager.STAR.ingot(), 14),
				new ComparableStack(ModItems.plate_dalekanium, 5),
				new ComparableStack(ModItems.powder_magic, 16),
				new ComparableStack(ModBlocks.icf_controller, 3)
			));

		ass.register(new GenericRecipe("ass.leafia.ams_limiter_part").setup(2500, 100L)
			.outputItems(new ItemStack(component_emitter, 1))
			.inputItems(
				new ComparableStack(ModItems.part_barrel_heavy, 3, Mats.MAT_STEEL.id),
				new ComparableStack(ModItems.part_barrel_heavy, 2, Mats.MAT_TCALLOY.id),
				new OreDictStack(OreDictManager.STEEL.plate(), 32),
				new OreDictStack(OreDictManager.PB.plate(), 24),
				new ComparableStack(ModItems.plate_desh, 24),
				new ComparableStack(ModItems.pipes_steel, 8),
				new ComparableStack(ModItems.circuit, 12, EnumCircuitType.CAPACITOR_BOARD),
				new ComparableStack(ModItems.circuit, 8, EnumCircuitType.BISMOID),
				new OreDictStack(OreDictManager.STAR.ingot(), 26),
				new ComparableStack(ModItems.powder_magic, 48),
				new ComparableStack(ModBlocks.icf_controller, 2),
				new ComparableStack(ModItems.crystal_xen, 1)
			));

		ass.register(new GenericRecipe("ass.leafia.fissite_bundle").setup(20, 10L)
			.outputItems(new ItemStack(blanket_fissite_bundle))
			.inputItems(new ComparableStack(blanket_fissite, 16)));

		ass.register(new GenericRecipe("ass.leafia.mysticite_bundle").setup(20, 10L)
			.outputItems(new ItemStack(blanket_mysticite_bundle))
			.inputItems(new ComparableStack(blanket_mysticite, 16)));
	}

	private static void registerPressRecipes() {
		PressRecipes.makeRecipe(StampType.PLATE, new OreDictStack(CursedOreDict.FSALLOY.plate()), new ItemStack(blanket_fissite, 16));
	}

	private static void registerCentrifugeRecipes() {
		try {
			BobbleType leafiaBobble = BobbleType.valueOf("LEAFIA");
			CentrifugeRecipes.recipes.put(
				new ComparableStack(ModBlocks.bobblehead, 1, leafiaBobble.ordinal()),
				new ItemStack[] {
					new ItemStack(dna_eevee),
					new ItemStack(ModBlocks.waste_leaves),
					new ItemStack(ModItems.plant_item, 1, EnumPlantType.MUSTARDWILLOW.ordinal())
				}
			);
		} catch (IllegalArgumentException ignored) {
			// LEAFIA bobblehead enum entry may be wired by a later wave.
		}

		CentrifugeRecipes.recipes.put(
			new ComparableStack(dna_eevee),
			new ItemStack[] {
				new ItemStack(dna_felid),
				new ItemStack(dna_canid)
			}
		);
	}

	private static void registerCyclotronRecipes() {
		CyclotronRecipes.recipes.put(
			new Pair<ComparableStack, AStack>(new ComparableStack(ModItems.part_copper), new ComparableStack(particle_taint)),
			new Pair<ItemStack, Integer>(new ItemStack(particle_cloud), 15)
		);
		CyclotronRecipes.recipes.put(
			new Pair<ComparableStack, AStack>(new ComparableStack(ModItems.powder_magic), new ComparableStack(particle_chydalium)),
			new Pair<ItemStack, Integer>(new ItemStack(particle_absorption), 150)
		);
	}

	private static void registerExposureChamberRecipes() {
		Iterator<ExposureChamberRecipe> iterator = ExposureChamberRecipes.recipes.iterator();
		while (iterator.hasNext()) {
			ExposureChamberRecipe recipe = iterator.next();
			if (recipe != null && recipe.output != null && recipe.output.getItem() == ModItems.ingot_dineutronium) {
				iterator.remove();
			}
		}

		if (GeneralConfig.enableExpensiveMode) {
			ExposureChamberRecipes.recipes.add(new ExposureChamberRecipe(
				new ComparableStack(particle_dineutron),
				new ComparableStack(ModItems.item_expensive, 1, EnumExpensiveType.DEGENERATE_MATTER.ordinal()),
				new ItemStack(ModItems.ingot_dineutronium)
			));
		} else {
			ExposureChamberRecipes.recipes.add(new ExposureChamberRecipe(
				new ComparableStack(particle_dineutron),
				new OreDictStack(OreDictManager.SBD.ingot()),
				new ItemStack(ModItems.ingot_dineutronium)
			));
		}
	}

	private static void registerParticleAcceleratorRecipes() {
		ParticleAcceleratorRecipes.recipes.add(new ParticleAcceleratorRecipe(
			new ComparableStack(ModItems.particle_sparkticle),
			new ComparableStack(CursedItems.powder_digammitite),
			13_000,
			new ItemStack(particle_dineutron),
			new ItemStack(ModItems.dust)
		));
	}

	private static void registerHazards() {
		ItemRads.corium.register(ore_corium_chernobylite);
		ItemRads.corium.register(ore_corium_zetalite);
		ItemRads.nuclium279.multiply(0.5D).register(pellet_rtg_nc279);

		HazardSystem.register(particle_absorption, new HazardData().addEntry(HazardTypeEndothermic.INSTANCE, 15.0F));

		registerOtherWaste(DepletedFuels.waste_u238, 75.0F);
		registerOtherWaste(DepletedFuels.waste_mes, 112.5F);
		registerOtherWaste(DepletedFuels.waste_hes, 112.5F);
		registerOtherWaste(DepletedFuels.waste_sch, 112.5F);
		registerOtherWaste(DepletedFuels.waste_sol, 112.5F);

		registerAddonItemHazardFallback(pellet_rtg_fissium);
		registerAddonItemHazardFallback(am_rifle_cell_fissite);
		registerAddonItemHazardFallback(blanket_fissite);
		registerAddonItemHazardFallback(blanket_fissite_bundle);
	}

	private static void registerOtherWaste(Item item, float baseRad) {
		HazardSystem.register(
			new ItemStack(item, 1, 0),
			new HazardData().addEntry(HazardRegistry.RADIATION, baseRad * 0.075F)
		);
		HazardSystem.register(
			new ItemStack(item, 1, 1),
			new HazardData().addEntry(HazardRegistry.RADIATION, baseRad).addEntry(HazardRegistry.HOT, 5.0F)
		);
	}

	private static void registerAddonItemHazardFallback(Item item) {
		if (!(item instanceof AddonItemHazardBase) || HazardSystem.itemMap.containsKey(item)) {
			return;
		}
		AddonItemHazardBase hazardItem = (AddonItemHazardBase) item;
		HazardData data = new HazardData();
		boolean hasEntry = false;
		if (hazardItem.radContainer != null) {
			hazardItem.radContainer.apply(data, 1.0F);
			hasEntry = true;
		}
		if (hasEntry) {
			HazardSystem.register(hazardItem, data);
		}
	}
}
