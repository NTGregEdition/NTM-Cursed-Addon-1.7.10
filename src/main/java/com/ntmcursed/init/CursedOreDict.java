package com.ntmcursed.init;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.OreDictManager.DictGroup;
import com.hbm.items.ModItems;
import com.ntmcursed.dfc.item.CursedItems;

import static com.hbm.inventory.material.MaterialShapes.*;

public final class CursedOreDict {
	public static final DictFrame K = new DictFrame("Potassium");
	public static final DictFrame RB = new DictFrame("Rubidium");
	public static final DictFrame FR = new DictFrame("Francium");
	public static final DictFrame XN = new DictFrame("Xanaxium");
	public static final DictFrame NC279 = new DictFrame("Nc279");
	public static final DictFrame NC273 = new DictFrame("Nc273");
	public static final DictFrame NC269 = new DictFrame("Nc269");
	public static final DictFrame TN = new DictFrame("Taintium");
	public static final DictFrame TNALLOY = new DictFrame("TnAlloy");
	public static final DictFrame MYSTICITE = new DictFrame("Mysticite");
	public static final DictFrame CH = new DictFrame("Chydalium");
	public static final DictFrame FS = new DictFrame("Fissium");
	public static final DictFrame FSALLOY = new DictFrame("Fissite");
	public static final DictFrame CORIUM = new DictFrame("Corium");
	public static final DictFrame ZETA = new DictFrame("Zetalite");
	public static final DictFrame CHERNOBYL = new DictFrame("Chernobylite");
	public static final DictFrame MANA = new DictFrame("Mana");
	public static final DictGroup ANY_ULTRAALLOY = new DictGroup("AnyUltraAlloy", MYSTICITE);

	private CursedOreDict() {}

	public static void registerOres() {
		K.ingot(CursedItems.ingot_potassium);
		RB.ingot(CursedItems.ingot_rubidium);
		FR.ingot(CursedItems.ingot_francium);
		OreDictManager.SRN.nugget(CursedItems.nugget_schraranium);
		OreDictManager.OSMIRIDIUM.dust(CursedItems.powder_osmiridium);
		XN.ingot(CursedItems.ingot_xanaxium).dust(CursedItems.powder_xanaxium);
		CORIUM.block(ModBlocks.block_corium);
		CORIUM.block(ModBlocks.block_corium_cobble);
		MANA.dust(ModItems.powder_magic);
		NC279.ingot(CursedItems.ingot_nc279);
		NC279.dust(CursedItems.powder_nc279);
		NC279.makeObject(BILLET, CursedItems.billet_nc279);
		TN.ingot(CursedItems.ingot_taintium);
		TN.dust(CursedItems.powder_taintium);
		FS.ingot(CursedItems.ingot_fissium);
		FS.makeObject(BILLET, CursedItems.billet_fissium);
		FSALLOY.ingot(CursedItems.ingot_fissite);
		FSALLOY.plate(CursedItems.plate_fissite);
		MYSTICITE.ingot(CursedItems.ingot_mysticite);
		MYSTICITE.plate(CursedItems.plate_mysticite);
		TNALLOY.ingot(CursedItems.ingot_tnalloy);
		CH.ingot(CursedItems.ingot_chydalium);
		CH.dust(CursedItems.powder_chydalium);
		CH.makeObject(BILLET, CursedItems.billet_chydalium);
	}

	public static void registerGroups() {
		ANY_ULTRAALLOY.addPrefix(INGOT, true).addPrefix(LIGHTRECEIVER, true).addPrefix(PLATE, true);
		OreDictManager.ANY_RESISTANTALLOY.addFrames(TNALLOY)
				.addPrefix(INGOT, true)
				.addPrefix(DUST, true)
				.addPrefix(CASTPLATE, true)
				.addPrefix(WELDEDPLATE, true)
				.addPrefix(BLOCK, true)
				.addPrefix(LIGHTBARREL, true)
				.addPrefix(HEAVYBARREL, true)
				.addPrefix(LIGHTRECEIVER, true)
				.addPrefix(HEAVYRECEIVER, true);
	}
}
