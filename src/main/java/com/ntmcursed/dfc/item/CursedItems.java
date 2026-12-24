package com.ntmcursed.dfc.item;

import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.dev.items.itembase.AddonItemHazardBase;
import com.ntmcursed.dfc.LensStats;
import com.ntmcursed.hazards.ItemRads;
import com.ntmcursed.hazards.types.HazardTypeAlkaline;
import com.ntmcursed.hazards.types.HazardTypeCryogenic;
import com.ntmcursed.hazards.types.HazardTypeSharpEdges;
import com.ntmcursed.hazards.types.radiation.*;
import com.ntmcursed.init.CursedMats;
import com.ntmcursed.init.CursedOreDict;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.Map;

public final class CursedItems {

	public static Item ams_focus_blank;
	public static Item ams_focus_limiter;
	public static Item ams_focus_booster;
	public static Item ams_focus_omega;
	public static Item ams_focus_safe;
	public static Item fix_tool;
	public static Item fix_survival;
	public static Item dfcsh_cable;
	public static Item dfcsh_core;
	public static Item dfcsh_corner;
	public static Item dfcsh_front;
	public static Item dfcsh_beam;
	public static Item supercooler;
	public static Item ingot_xanaxium;
	public static Item powder_xanaxium;
	public static Item powder_osmiridium;

	public static Item ingot_potassium;
	public static Item ingot_rubidium;
	public static Item ingot_francium;
	public static Item nugget_schraranium;
	public static Item billet_kys;
	public static Item powder_digammitite;
	public static Item powder_digammitite_tiny;
	public static Item ingot_nc279;
	public static Item powder_nc279;
	public static Item billet_nc279;
	public static Item ingot_taintium;
	public static Item powder_taintium;
	public static Item ingot_fissium;
	public static Item billet_fissium;
	public static Item ingot_chydalium;
	public static Item powder_chydalium;
	public static Item billet_chydalium;
	public static Item ingot_fissite;
	public static Item plate_fissite;
	public static Item ingot_mysticite;
	public static Item plate_mysticite;
	public static Item ingot_tnalloy;

	public static final DictFrame XN = CursedOreDict.XN;
	public static NTMMaterial MAT_XANAXIUM;

	private CursedItems() { }

	public static void register() {

		// Field, power drain and energy modifiers, durability and colours as in Leafia's lens table
		ams_focus_blank = lens("ams_focus_blank", 400000L, new LensStats(0.5F, 1.75F, 1.0F, 0x121212, 0x646464));
		ams_focus_limiter = lens("ams_focus_limiter", 2500000000L, new LensStats(1.5F, 1.75F, 0.8F, 0x001733, 0x7F7F7F));
		ams_focus_booster = lens("ams_focus_booster", 100000000L, new LensStats(0.8F, 0.5F, 1.35F, 0x4F1600, 0x7F7F7F));
		ams_focus_omega = lens("ams_focus_omega", 1000000000L, new LensStats(5.0F, 10.0F, 3.5F, 0x64001E, 0x9A9A9A));
		ams_focus_safe = lens("ams_focus_safe", 5000000000L, new LensStats(8.0F, 4.5F, 0.1F, 0x166800, 0x73EC51));

		// The stabilizer model samples a column of this icon, so it needs the 1.12 icon it was made for
		ModItems.ams_lens.setTextureName("ntmcursed:dfc/ams_lens");

		fix_tool = simple("fix_tool", new ItemCrucifix(false), "ntmcursed:leafia/crucifix");
		fix_survival = simple("fix_survival", new ItemCrucifix(true), "ntmcursed:leafia/fix_survival");

		dfcsh_cable = shrapnel("dfcsh_cable", "framecable");
		dfcsh_core = shrapnel("dfcsh_core", "core");
		dfcsh_corner = shrapnel("dfcsh_corner", "framecorner");
		dfcsh_front = shrapnel("dfcsh_front", "framefront");
		dfcsh_beam = shrapnel("dfcsh_beam", "framebeam");

		supercooler = part("supercooler");
		ingot_xanaxium = part("ingot_xanaxium");
		powder_xanaxium = part("powder_xanaxium");
		powder_osmiridium = part("powder_osmiridium");
		OreDictManager.OSMIRIDIUM.dust(powder_osmiridium);
		GameRegistry.addSmelting(powder_osmiridium, new ItemStack(ModItems.ingot_osmiridium), 5.0F);

		registerResources();
		registerMaterialsAndOreDict();
	}

	private static void registerResources() {
		ingot_potassium = registerResource(new AddonItemBase("ingot_potassium", "leafia/ingots/ingot_potassium").setCreativeTab(MainRegistry.partsTab), "ingot_potassium");
		ingot_rubidium = registerResource(new AddonItemBase("ingot_rubidium", "leafia/ingots/ingot_rubidium").setCreativeTab(MainRegistry.partsTab), "ingot_rubidium");
		ingot_francium = registerResource(new AddonItemBase("ingot_francium", "leafia/ingots/ingot_francium").setCreativeTab(MainRegistry.partsTab), "ingot_francium");
		nugget_schraranium = registerResource(new AddonItemHazardBase("nugget_schraranium", "resources/nuggets/schraranium").setCreativeTab(MainRegistry.partsTab), "nugget_schraranium");
		billet_kys = registerResource(new AddonItemHazardBase("billet_kys", "leafia/billets/billet_kys") {
			@Override
			@SideOnly(Side.CLIENT)
			@SuppressWarnings("unchecked")
			public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
				super.addInformation(stack, player, list, ext);
				list.add("Inspired by Quasar!");
				list.add("Corrstud will pay their life for this very billet.");
			}
		}.addCryogenic(5).setCreativeTab(null), "billet_kys");
		powder_digammitite = registerResource(new AddonItemHazardBase("powder_digammitite", "resources/powders/digammitite").addDigamma(0.1).setCreativeTab(MainRegistry.partsTab), "powder_digammitite");
		powder_digammitite_tiny = registerResource(new AddonItemHazardBase("powder_digammitite_tiny", "resources/powders/digammitite_tiny").addDigamma(0.01).setCreativeTab(MainRegistry.partsTab), "powder_digammitite_tiny");

		ingot_nc279 = registerResource(new AddonItemHazardBase("ingot_nc279", "resources/ingots/nc279").addRad(ItemRads.nuclium279).addFire(4).setCreativeTab(MainRegistry.partsTab), "ingot_nc279");
		powder_nc279 = registerResource(new AddonItemHazardBase("powder_nc279", "resources/powders/nc279").addRad(ItemRads.nuclium279.multiply(3)).addFire(4).setCreativeTab(MainRegistry.partsTab), "powder_nc279");
		billet_nc279 = registerResource(new AddonItemHazardBase("billet_nc279", "resources/billets/nc279").addRad(ItemRads.nuclium279.multiply(0.5)).addFire(4).setCreativeTab(MainRegistry.partsTab), "billet_nc279");
		ingot_taintium = registerResource(new AddonItemBase("ingot_taintium", "resources/ingots/taintium").setCreativeTab(MainRegistry.partsTab), "ingot_taintium");
		powder_taintium = registerResource(new AddonItemBase("powder_taintium", "resources/powders/taintium").setCreativeTab(MainRegistry.partsTab), "powder_taintium");

		ingot_fissium = registerResource(new AddonItemHazardBase("ingot_fissium", "resources/ingots/fissium").addRad(ItemRads.fissium).setCreativeTab(MainRegistry.partsTab), "ingot_fissium");
		billet_fissium = registerResource(new AddonItemHazardBase("billet_fissium", "resources/billets/fissium").addRad(ItemRads.fissium.multiply(0.5)).setCreativeTab(MainRegistry.partsTab), "billet_fissium");
		ingot_chydalium = registerResource(new AddonItemBase("ingot_chydalium", "resources/ingots/chydalium").setCreativeTab(MainRegistry.partsTab), "ingot_chydalium");
		powder_chydalium = registerResource(new AddonItemBase("powder_chydalium", "resources/powders/chydalium").setCreativeTab(MainRegistry.partsTab), "powder_chydalium");
		billet_chydalium = registerResource(new AddonItemBase("billet_chydalium", "resources/billets/chydalium").setCreativeTab(MainRegistry.partsTab), "billet_chydalium");

		ingot_fissite = registerResource(new AddonItemHazardBase("ingot_fissite", "resources/ingots/fissite").addRad(ItemRads.fissite).setCreativeTab(MainRegistry.partsTab), "ingot_fissite");
		plate_fissite = registerResource(new AddonItemHazardBase("plate_fissite", "resources/plates/fissite").addRad(ItemRads.fissite).setCreativeTab(MainRegistry.partsTab), "plate_fissite");
		ingot_mysticite = registerResource(new AddonItemBase("ingot_mysticite", "resources/ingots/mysticite") {
			@Override
			@SideOnly(Side.CLIENT)
			@SuppressWarnings("unchecked")
			public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
				super.addInformation(stack, player, list, ext);
				list.add("The ultimate alloy.");
				list.add("");
				list.add("You cannot shape it due to it's");
				list.add("extreme durability and heat resistance.");
				list.add("");
				list.add("Congratulations, you just wasted it.");
			}
		}.setCreativeTab(MainRegistry.partsTab), "ingot_mysticite");
		plate_mysticite = registerResource(new AddonItemBase("plate_mysticite", "resources/plates/mysticite").setCreativeTab(MainRegistry.partsTab), "plate_mysticite");
		ingot_tnalloy = registerResource(new AddonItemBase("ingot_tnalloy", "resources/ingots/tnalloy").setCreativeTab(MainRegistry.partsTab), "ingot_tnalloy");
	}

	private static Item registerResource(Item item, String name) {
		GameRegistry.registerItem(item, name);
		return item;
	}

	// NTM already ran its autogen ore dictionary pass, so late material shapes are registered explicitly
	private static void registerMaterialsAndOreDict() {
		CursedOreDict.registerGroups();
		CursedOreDict.registerOres();
		CursedMats.init();
		MAT_XANAXIUM = CursedMats.MAT_XANAXIUM;
		CursedMats.registerLateOreDict();
		GameRegistry.addSmelting(powder_xanaxium, new ItemStack(ingot_xanaxium), 5.0F);
	}

	/** Radiation and hazard levels matching Leafia's table cleanly on 1.7.10 HBM. */
	public static void registerHazards() {
		HazardSystem.register(dfcsh_cable, new HazardData().addEntry(HazardTypeSharpEdges.INSTANCE, 5.0F).addEntry(HazardRegistry.DIGAMMA, 0.003F));
		HazardSystem.register(dfcsh_core, new HazardData().addEntry(HazardRegistry.HOT, 10.0F));
		HazardSystem.register(dfcsh_corner, new HazardData().addEntry(HazardTypeSharpEdges.INSTANCE, 5.0F).addEntry(HazardRegistry.DIGAMMA, 0.005F));
		HazardSystem.register(dfcsh_front, new HazardData().addEntry(HazardRegistry.DIGAMMA, 0.004F));
		HazardSystem.register(dfcsh_beam, new HazardData().addEntry(HazardTypeSharpEdges.INSTANCE, 25.0F).addEntry(HazardRegistry.DIGAMMA, 0.002F));
		HazardSystem.register(ingot_xanaxium, new HazardData().addEntry(HazardRegistry.RADIATION, 2.2F));
		HazardSystem.register(powder_xanaxium, new HazardData().addEntry(HazardRegistry.RADIATION, 2.2F));

		// the original puts digamma on every ore dictionary form of both materials
		digamma(OreDictManager.OSMIRIDIUM.nugget(), OreDictManager.OSMIRIDIUM.ingot(), OreDictManager.OSMIRIDIUM.dust(), OreDictManager.OSMIRIDIUM.plateCast(), OreDictManager.OSMIRIDIUM.plateWelded());
		digamma(XN.ingot(), XN.dust(), XN.plateCast(), XN.plateWelded());

		HazardSystem.register(CursedOreDict.K.ingot(), new HazardData().addEntry(HazardTypeAlkaline.INSTANCE, 3.0F));
		HazardSystem.register(CursedOreDict.RB.ingot(), new HazardData().addEntry(HazardTypeAlkaline.INSTANCE, 4.0F));
		HazardData frData = new HazardData().addEntry(HazardTypeAlkaline.INSTANCE, 6.0F);
		ItemRads.francium.apply(frData, 1.0F);
		HazardSystem.register(CursedOreDict.FR.ingot(), frData);

		for (AddonItemHazardBase hazardItem : AddonItemHazardBase.ALL_HAZARD_ITEMS) {
			HazardData data = new HazardData();
			boolean hasEntry = false;
			if (hazardItem.radContainer != null) {
				hazardItem.radContainer.apply(data, 1.0F);
				hasEntry = true;
			}
			hasEntry |= addHazEntry(data, HazardRegistry.DIGAMMA, hazardItem.digamma, hazardItem.mods);
			hasEntry |= addHazEntry(data, HazardRegistry.HOT, hazardItem.fire, hazardItem.mods);
			hasEntry |= addHazEntry(data, HazardTypeCryogenic.INSTANCE, hazardItem.cryogenic, hazardItem.mods);
			hasEntry |= addHazEntry(data, com.ntmcursed.hazards.types.HazardTypeToxic.INSTANCE, hazardItem.toxic, hazardItem.mods);
			hasEntry |= addHazEntry(data, HazardRegistry.BLINDING, hazardItem.blinding ? 110 : 0, hazardItem.mods);
			hasEntry |= addHazEntry(data, HazardRegistry.ASBESTOS, hazardItem.asbestos, hazardItem.mods);
			hasEntry |= addHazEntry(data, HazardRegistry.COAL, hazardItem.coal, hazardItem.mods);
			hasEntry |= addHazEntry(data, HazardTypeAlkaline.INSTANCE, hazardItem.alkaline, hazardItem.mods);
			hasEntry |= addHazEntry(data, HazardRegistry.EXPLOSIVE, hazardItem.explosive, hazardItem.mods);
			hasEntry |= addHazEntry(data, HazardTypeSharpEdges.INSTANCE, hazardItem.sharp, hazardItem.mods);
			if (hasEntry) {
				HazardSystem.register(hazardItem, data);
			}
		}
	}

	private static boolean addHazEntry(HazardData data, HazardTypeBase type, double value, Map<Class<? extends HazardTypeBase>, HazardModifier> mods) {
		if (value == 0) return false;
		HazardEntry entry = new HazardEntry(type, (float) value);
		if (mods != null && mods.containsKey(type.getClass())) {
			entry.addMod(mods.get(type.getClass()));
		}
		data.addEntry(entry);
		return true;
	}

	private static void digamma(String... oreNames) {
		for(String name : oreNames) HazardSystem.register(name, new HazardData().addEntry(HazardRegistry.DIGAMMA, 0.004F));
	}

	private static Item shrapnel(String name, String texture) {
		Item item = new Item().setUnlocalizedName(name).setTextureName("ntmcursed:leafia/absorber_shrapnels/" + texture).setCreativeTab(MainRegistry.controlTab);
		GameRegistry.registerItem(item, name);
		return item;
	}

	private static Item part(String name) {
		Item item = new Item().setUnlocalizedName(name).setTextureName("ntmcursed:leafia/" + name).setCreativeTab(MainRegistry.partsTab);
		GameRegistry.registerItem(item, name);
		return item;
	}

	private static Item lens(String name, long durability, LensStats stats) {
		return simple(name, new ItemDfcLens(durability, stats), "ntmcursed:dfc/" + name);
	}

	private static Item simple(String name, Item item, String texture) {
		item.setUnlocalizedName(name).setTextureName(texture).setMaxStackSize(1).setCreativeTab(MainRegistry.controlTab);
		GameRegistry.registerItem(item, name);
		return item;
	}
}
