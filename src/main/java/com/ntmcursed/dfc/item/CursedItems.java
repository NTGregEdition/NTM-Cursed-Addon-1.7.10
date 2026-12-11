package com.ntmcursed.dfc.item;

import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.ntmcursed.dfc.LensStats;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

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

	public static final DictFrame XN = new DictFrame("Xanaxium");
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
		registerXanaxium();
	}

	// NTM already ran its autogen ore dictionary pass, so the plates of this late material are registered here
	private static void registerXanaxium() {
		XN.ingot(ingot_xanaxium).dust(powder_xanaxium);
		MAT_XANAXIUM = Mats.makeSmeltable(21121, XN, 0xCFF3AB, 0x8375A7, 0x97B7AC).setAutogen(MaterialShapes.CASTPLATE, MaterialShapes.WELDEDPLATE).m();
		OreDictionary.registerOre(MaterialShapes.CASTPLATE.name() + "Xanaxium", new ItemStack(ModItems.plate_cast, 1, MAT_XANAXIUM.id));
		OreDictionary.registerOre(MaterialShapes.WELDEDPLATE.name() + "Xanaxium", new ItemStack(ModItems.plate_welded, 1, MAT_XANAXIUM.id));
		GameRegistry.addSmelting(powder_xanaxium, new ItemStack(ingot_xanaxium), 5.0F);
	}

	/** Radiation levels as in Leafia's table; NTM 1.7.10 has no sharp-object hazard, so that entry is left out. */
	public static void registerHazards() {
		HazardSystem.register(dfcsh_cable, new HazardData().addEntry(HazardRegistry.DIGAMMA, 0.003F));
		HazardSystem.register(dfcsh_core, new HazardData().addEntry(HazardRegistry.HOT, 10.0F));
		HazardSystem.register(dfcsh_corner, new HazardData().addEntry(HazardRegistry.DIGAMMA, 0.005F));
		HazardSystem.register(dfcsh_front, new HazardData().addEntry(HazardRegistry.DIGAMMA, 0.004F));
		HazardSystem.register(dfcsh_beam, new HazardData().addEntry(HazardRegistry.DIGAMMA, 0.002F));
		HazardSystem.register(ingot_xanaxium, new HazardData().addEntry(HazardRegistry.RADIATION, 2.2F));
		HazardSystem.register(powder_xanaxium, new HazardData().addEntry(HazardRegistry.RADIATION, 2.2F));

		// the original puts digamma on every ore dictionary form of both materials
		digamma(OreDictManager.OSMIRIDIUM.nugget(), OreDictManager.OSMIRIDIUM.ingot(), OreDictManager.OSMIRIDIUM.dust(), OreDictManager.OSMIRIDIUM.plateCast(), OreDictManager.OSMIRIDIUM.plateWelded());
		digamma(XN.ingot(), XN.dust(), XN.plateCast(), XN.plateWelded());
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
