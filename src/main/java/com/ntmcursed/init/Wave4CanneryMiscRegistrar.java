package com.ntmcursed.init;

import com.hbm.blocks.ModBlocks;
import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.hazard.type.HazardTypeDigamma;
import com.hbm.hazard.type.HazardTypeHydroactive;
import com.hbm.hazard.type.HazardTypeRadiation;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.commands.Wave4CommandsHelper;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.hazards.AddonOreDictHazards;
import com.ntmcursed.hazards.ItemRads;
import com.ntmcursed.hazards.types.HazardTypeAlkaline;
import com.ntmcursed.hazards.types.HazardTypeSharpEdges;
import com.ntmcursed.hazards.types.LCERad;
import com.ntmcursed.misc.BlockMetaAir;
import com.ntmcursed.misc.LeafiaBlockReplacer;
import com.ntmcursed.misc.StructuralIntegrityHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registrar for Wave 4D (Cannery, Advancements, Commands, ToolMaterials, Misc utilities,
 * and genuine Hazard/OreDict/FluidTrait deltas over Wave 1-3).
 */
public final class Wave4CanneryMiscRegistrar {

	public static final class AddonToolMaterials {
		public static ToolMaterial tmMysticite;
		public static ToolMaterial tmFissite;
		public static ToolMaterial tmPu238;

		private AddonToolMaterials() {
		}

		public static void init() {
			tmMysticite = findOrAdd(CursedAddon.MODID + ":MYSTICITE", 5, 0, 15.0F, 5.0F, 20);
			tmFissite = findOrAdd(CursedAddon.MODID + ":FISSITE", 3, 2500, 8.0F, 3.0F, 10);
			tmPu238 = findOrAdd(CursedAddon.MODID + ":PU238", 3, 300, 6.0F, 2.0F, 5);
		}

		private static ToolMaterial findOrAdd(String name, int harvestLevel, int maxUses, float efficiency, float damage, int enchantability) {
			for (ToolMaterial existing : ToolMaterial.values()) {
				if (name.equals(existing.name())) {
					return existing;
				}
			}
			return EnumHelper.addToolMaterial(name, harvestLevel, maxUses, efficiency, damage, enchantability);
		}

		public static void initFixMaterials() {
			if (tmFissite != null && tmFissite.getRepairItemStack() == null && CursedItems.ingot_fissite != null) {
				tmFissite.setRepairItem(new ItemStack(CursedItems.ingot_fissite));
			}
			if (tmPu238 != null && tmPu238.getRepairItemStack() == null && ModItems.ingot_pu238 != null) {
				tmPu238.setRepairItem(new ItemStack(ModItems.ingot_pu238));
			}
		}
	}

	public static Block meta_air;

	private static boolean preInited = false;
	private static boolean inited = false;
	private static boolean postInited = false;

	private static final Map<String, Float> SHAPE_PREFIX_MULTS = new LinkedHashMap<String, Float>();

	static {
		SHAPE_PREFIX_MULTS.put("nugget", 0.1F);
		SHAPE_PREFIX_MULTS.put("tiny", 0.1F);
		SHAPE_PREFIX_MULTS.put("ingot", 1.0F);
		SHAPE_PREFIX_MULTS.put("dustTiny", 0.3F);
		SHAPE_PREFIX_MULTS.put("dustSmall", 0.3F);
		SHAPE_PREFIX_MULTS.put("dust", 3.0F);
		SHAPE_PREFIX_MULTS.put("gem", 1.0F);
		SHAPE_PREFIX_MULTS.put("crystal", 1.0F);
		SHAPE_PREFIX_MULTS.put("plate", 1.0F);
		SHAPE_PREFIX_MULTS.put("plateCast", 3.0F);
		SHAPE_PREFIX_MULTS.put("plateTriple", 3.0F);
		SHAPE_PREFIX_MULTS.put("plateWelded", 6.0F);
		SHAPE_PREFIX_MULTS.put("plateSextuple", 6.0F);
		SHAPE_PREFIX_MULTS.put("billet", 0.5F);
		SHAPE_PREFIX_MULTS.put("block", 10.0F);
		SHAPE_PREFIX_MULTS.put("ore", 1.0F);
		SHAPE_PREFIX_MULTS.put("oreNether", 1.0F);
		SHAPE_PREFIX_MULTS.put("bedrock", 1.0F);
	}

	private Wave4CanneryMiscRegistrar() {
	}

	public static void preInit() {
		if (preInited) {
			return;
		}
		preInited = true;

		AddonToolMaterials.init();

		meta_air = new BlockMetaAir("meta_air");
		GameRegistry.registerBlock(meta_air, meta_air.getUnlocalizedName());

		StructuralIntegrityHandler.AUTOMATIC = CursedConfig.structuralIntegrity;
		StructuralIntegrityHandler.register();
	}

	public static void init() {
		if (inited) {
			return;
		}
		inited = true;

		AddonAdvancements.init();
		LeafiaBlockReplacer.addReplacementMap();
		Wave4CommandsHelper.register();
	}

	public static void postInit() {
		if (postInited) {
			return;
		}
		postInited = true;

		AddonToolMaterials.initFixMaterials();
		ensureModularTurbineSteamTypes();
		registerAddonOreDictAndHazardDeltas();
	}

	private static void ensureModularTurbineSteamTypes() {
		addSteamTypeUnique(CursedFluids.DEATHSTEAM);
		addSteamTypeUnique(Fluids.ULTRAHOTSTEAM);
		addSteamTypeUnique(Fluids.SUPERHOTSTEAM);
		addSteamTypeUnique(Fluids.HOTSTEAM);
		addSteamTypeUnique(Fluids.STEAM);
		addSteamTypeUnique(Fluids.SPENTSTEAM);
	}

	private static void addSteamTypeUnique(FluidType type) {
		if (type != null && !MTCoreTE.steamTypes.contains(type)) {
			MTCoreTE.steamTypes.add(type);
		}
	}

	private static void registerAddonOreDictAndHazardDeltas() {
		populateAddonOreDictHazards();

		registerToxicOreHazard(OreDictManager.PB, 1.75F);
		registerToxicOreHazard(OreDictManager.BE, 1.75F);
		registerToxicOreHazard(OreDictManager.CD, 5.0F);
		registerToxicOreHazard(OreDictManager.AS, 10.0F);

		ItemRads.fissium.register(CursedOreDict.FS);
		ItemRads.fissite.register(CursedOreDict.FSALLOY);
		ItemRads.nuclium279.register(CursedOreDict.NC279);
		registerFrameItemRadsIfAbsent(ItemRads.francium, CursedOreDict.FR);
		registerFrameItemRadsIfAbsent(ItemRads.xanaxium, CursedOreDict.XN);

		if (CursedConfig.enableRadClassification) {
			ItemRads.actinium227.register(OreDictManager.AC227);
			ItemRads.americium241.register(OreDictManager.AM241);
			ItemRads.americium242.register(OreDictManager.AM242);
			ItemRads.americiumRG.register(OreDictManager.AMRG);
			ItemRads.balefire.register(ModItems.egg_balefire);
			ItemRads.balefire.multiply(0.1D).register(ModItems.egg_balefire_shard);
			ItemRads.cobalt60.register(OreDictManager.CO60);
			ItemRads.corium.register(ModBlocks.block_corium);
			ItemRads.corium.register(ModBlocks.block_corium_cobble);
			ItemRads.gold198.register(OreDictManager.AU198);
			ItemRads.lead209.register(OreDictManager.PB209);
			ItemRads.neptunium237.register(OreDictManager.NP237);
			ItemRads.plutonium.register(OreDictManager.PU);
			ItemRads.plutoniumRG.register(OreDictManager.PURG);
			ItemRads.plutonium238.register(OreDictManager.PU238);
			ItemRads.plutonium239.register(OreDictManager.PU239);
			ItemRads.plutonium240.register(OreDictManager.PU240);
			ItemRads.plutonium241.register(OreDictManager.PU241);
			ItemRads.polonium210.register(OreDictManager.PO210);
			ItemRads.radium226.register(OreDictManager.RA226);
			ItemRads.schrabidium326.register(OreDictManager.SA326);
			ItemRads.solinium327.register(OreDictManager.SA327);
			ItemRads.schrabidate.register(OreDictManager.SBD);
			ItemRads.schraranium.register(OreDictManager.SRN);
			ItemRads.technetium99.register(OreDictManager.TC99);
			ItemRads.thorium232.register(OreDictManager.TH232);
			ItemRads.uranium.register(OreDictManager.U);
			ItemRads.uranium233.register(OreDictManager.U233);
			ItemRads.uranium235.register(OreDictManager.U235);
			ItemRads.uranium238.register(OreDictManager.U238);
			ItemRads.waste.multiply(3.0D).register(ModItems.nuclear_waste);
			ItemRads.waste_v.multiply(3.0D).register(ModItems.nuclear_waste_vitrified);
			ItemRads.waste.multiply(0.3D).register(ModItems.nuclear_waste_tiny);
			ItemRads.waste_v.multiply(0.3D).register(ModItems.nuclear_waste_vitrified_tiny);
			ItemRads.waste.register(ModItems.billet_nuclear_waste);
		}

		// Alkaline hazards on HBM alkali metals + any additional addon alkali forms
		registerRegularOreHazard(OreDictManager.LI, HazardTypeAlkaline.INSTANCE, 1.0F);
		registerRegularOreHazard(OreDictManager.NA, HazardTypeAlkaline.INSTANCE, 2.0F);
		registerRegularOreHazard(CursedOreDict.K, HazardTypeAlkaline.INSTANCE, 3.0F);
		registerRegularOreHazard(CursedOreDict.RB, HazardTypeAlkaline.INSTANCE, 4.0F);
		registerRegularOreHazard(OreDictManager.CS, HazardTypeAlkaline.INSTANCE, 5.0F);
		registerRegularOreHazard(OreDictManager.CS137, HazardTypeAlkaline.INSTANCE, 5.0F);
		registerRegularOreHazard(CursedOreDict.FR, HazardTypeAlkaline.INSTANCE, 6.0F);
		registerRegularOreHazard(OreDictManager.SR, HazardTypeAlkaline.INSTANCE, 1.5F);
		registerRegularOreHazard(OreDictManager.SR90, HazardTypeAlkaline.INSTANCE, 1.5F);

		// Sharp hazards on vanilla HBM items (pwr_shrapnel & pwr_shard are already registered in Wave2PwrUiRegistrar)
		registerItemHazardIfAbsent(ModItems.blades_desh, HazardTypeSharpEdges.INSTANCE, 40.0F);
		registerItemHazardIfAbsent(ModItems.blades_steel, HazardTypeSharpEdges.INSTANCE, 40.0F);
		registerItemHazardIfAbsent(ModItems.blades_titanium, HazardTypeSharpEdges.INSTANCE, 40.0F);
		registerItemHazardIfAbsent(ModItems.nugget_zirconium, HazardTypeSharpEdges.INSTANCE, 10.0F);
		registerItemHazardIfAbsent(ModItems.debris_shrapnel, HazardTypeSharpEdges.INSTANCE, 1.0F);

		// Complete Digamma ore-dict coverage on remaining OSMIRIDIUM & XN forms (respecting CursedItems.registerHazards)
		registerAllOreHazardIfMissing(OreDictManager.OSMIRIDIUM, HazardRegistry.DIGAMMA, 0.004F, true);
		registerAllOreHazardIfMissing(CursedOreDict.XN, HazardRegistry.DIGAMMA, 0.004F, true);

		// Strip HBM HazardTypeHydroactive because HazardTypeAlkaline replaces it
		stripHydroactiveFromHazardSystem();
	}

	private static void populateAddonOreDictHazards() {
		AddonOreDictHazards.prefixToHazMultMap.putAll(SHAPE_PREFIX_MULTS);

		DictFrame[] frames = new DictFrame[]{
			OreDictManager.AC227, OreDictManager.AM241, OreDictManager.AM242, OreDictManager.AMRG,
			OreDictManager.CO60, OreDictManager.AU198, OreDictManager.PB209, OreDictManager.NP237,
			OreDictManager.PU, OreDictManager.PURG, OreDictManager.PU238, OreDictManager.PU239,
			OreDictManager.PU240, OreDictManager.PU241, OreDictManager.PO210, OreDictManager.RA226,
			OreDictManager.SA326, OreDictManager.SA327, OreDictManager.SBD, OreDictManager.SRN,
			OreDictManager.TC99, OreDictManager.TH232, OreDictManager.U, OreDictManager.U233,
			OreDictManager.U235, OreDictManager.U238, OreDictManager.LI, OreDictManager.NA,
			OreDictManager.CS, OreDictManager.CS137, OreDictManager.SR, OreDictManager.SR90,
			OreDictManager.OSMIRIDIUM,
			CursedOreDict.K, CursedOreDict.RB, CursedOreDict.FR, CursedOreDict.XN,
			CursedOreDict.NC279, CursedOreDict.FS, CursedOreDict.FSALLOY,
			CursedOreDict.CHERNOBYL, CursedOreDict.ZETA
		};

		for (DictFrame frame : frames) {
			if (frame == null || frame.mats == null) {
				continue;
			}
			Map<String, Float> map = AddonOreDictHazards.dictMap.get(frame);
			if (map == null) {
				map = new HashMap<String, Float>();
				AddonOreDictHazards.dictMap.put(frame, map);
			}
			for (String mat : frame.mats) {
				AddonOreDictHazards.matList.put(mat, frame);
				for (Map.Entry<String, Float> prefixEntry : SHAPE_PREFIX_MULTS.entrySet()) {
					String oreName = prefixEntry.getKey() + mat;
					if (OreDictionary.doesOreNameExist(oreName)) {
						map.put(oreName, prefixEntry.getValue());
					}
				}
			}
		}
	}

	private static void registerFrameItemRadsIfAbsent(ItemRads.MultiRadContainer container, DictFrame frame) {
		Map<String, Float> map = AddonOreDictHazards.dictMap.get(frame);
		if (map == null) {
			return;
		}
		for (Map.Entry<String, Float> entry : map.entrySet()) {
			String oreName = entry.getKey();
			HazardData existing = HazardSystem.oreMap.get(oreName);
			if (existing != null && hasHazardType(existing, HazardTypeRadiation.class, LCERad.class)) {
				continue;
			}
			container.register(oreName, entry.getValue());
		}
	}

	private static void registerToxicOreHazard(DictFrame frame, float baseLevel) {
		Map<String, Float> map = AddonOreDictHazards.dictMap.get(frame);
		if (map == null) {
			return;
		}
		for (Map.Entry<String, Float> entry : map.entrySet()) {
			String key = entry.getKey();
			if (!isRegularHazardPrefix(key)) {
				continue;
			}
			HazardData data = HazardSystem.oreMap.get(key);
			if (data != null && hasHazardType(data, com.ntmcursed.hazards.types.HazardTypeToxic.class)) {
				continue;
			}
			if (data == null) {
				data = new HazardData();
				HazardSystem.oreMap.put(key, data);
			}
			float mult = entry.getValue();
			float level = baseLevel + (baseLevel * mult - baseLevel) * 0.25F;
			data.addEntry(com.ntmcursed.hazards.types.HazardTypeToxic.INSTANCE, level);
		}
	}

	private static void registerRegularOreHazard(DictFrame frame, HazardTypeBase type, float baseLevel) {
		Map<String, Float> map = AddonOreDictHazards.dictMap.get(frame);
		if (map == null) {
			return;
		}
		for (Map.Entry<String, Float> entry : map.entrySet()) {
			String key = entry.getKey();
			if (!isRegularHazardPrefix(key)) {
				continue;
			}
			HazardData data = HazardSystem.oreMap.get(key);
			if (data != null && hasHazardType(data, type.getClass())) {
				continue;
			}
			if (data == null) {
				data = new HazardData();
				HazardSystem.oreMap.put(key, data);
			}
			data.addEntry(type, baseLevel);
		}
	}

	private static void registerAllOreHazardIfMissing(DictFrame frame, HazardTypeBase type, float baseLevel, boolean multiplyByShape) {
		Map<String, Float> map = AddonOreDictHazards.dictMap.get(frame);
		if (map == null) {
			return;
		}
		for (Map.Entry<String, Float> entry : map.entrySet()) {
			String key = entry.getKey();
			HazardData data = HazardSystem.oreMap.get(key);
			if (data != null && hasHazardType(data, type.getClass())) {
				continue;
			}
			if (data == null) {
				data = new HazardData();
				HazardSystem.oreMap.put(key, data);
			}
			float level = multiplyByShape ? baseLevel * entry.getValue() : baseLevel;
			data.addEntry(type, level);
		}
	}

	private static void registerItemHazardIfAbsent(Item item, HazardTypeBase type, float level) {
		if (item == null) {
			return;
		}
		HazardData data = HazardSystem.itemMap.get(item);
		if (data != null && hasHazardType(data, type.getClass())) {
			return;
		}
		if (data == null) {
			data = new HazardData();
			HazardSystem.itemMap.put(item, data);
		}
		data.addEntry(type, level);
	}

	private static boolean isRegularHazardPrefix(String oreName) {
		return oreName.startsWith("ingot")
			|| oreName.startsWith("dust")
			|| oreName.startsWith("block")
			|| oreName.startsWith("plate")
			|| oreName.startsWith("bedrock")
			|| oreName.startsWith("billet")
			|| oreName.startsWith("crystal");
	}

	private static boolean hasHazardType(HazardData data, Class<?>... types) {
		List<HazardEntry> entries = getEntries(data);
		if (entries == null) {
			return false;
		}
		for (HazardEntry entry : entries) {
			HazardTypeBase t = entry.getType();
			for (Class<?> cls : types) {
				if (cls.isInstance(t)) {
					return true;
				}
			}
		}
		return false;
	}

	private static void stripHydroactiveFromHazardSystem() {
		stripHydroactiveFromMap(HazardSystem.oreMap);
		stripHydroactiveFromMap(HazardSystem.itemMap);
		stripHydroactiveFromMap(HazardSystem.stackMap);
	}

	private static void stripHydroactiveFromMap(Map<?, HazardData> map) {
		for (HazardData data : map.values()) {
			List<HazardEntry> entries = getEntries(data);
			if (entries == null) {
				continue;
			}
			Iterator<HazardEntry> it = entries.iterator();
			while (it.hasNext()) {
				if (it.next().getType() instanceof HazardTypeHydroactive) {
					it.remove();
				}
			}
		}
	}

	private static Field hazardEntriesField;

	@SuppressWarnings("unchecked")
	private static List<HazardEntry> getEntries(HazardData data) {
		if (data == null) {
			return null;
		}
		try {
			if (hazardEntriesField == null) {
				hazardEntriesField = HazardData.class.getDeclaredField("entries");
				hazardEntriesField.setAccessible(true);
			}
			return (List<HazardEntry>) hazardEntriesField.get(data);
		} catch (Exception ignored) {
			return null;
		}
	}
}
