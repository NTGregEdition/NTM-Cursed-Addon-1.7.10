package com.ntmcursed.init;

import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ModItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import static com.hbm.inventory.material.MaterialShapes.*;
import static com.ntmcursed.init.CursedOreDict.*;

public final class CursedMats {
	public static final int _LF = 21121;

	public static final NTMMaterial MAT_XANAXIUM = Mats.makeSmeltable(
		_LF, XN, 0xCFF3AB, 0x8375A7, 0x97B7AC
	).setAutogen(CASTPLATE, WELDEDPLATE).m();

	public static final NTMMaterial MAT_CORIUM = Mats.makeSmeltable(
		_LF + 1, CORIUM, 0x272F35, 0x161616, 0x1D2123
	).n();

	public static final NTMMaterial MAT_TAINTIUM = Mats.makeSmeltable(
		_LF + 2, TN, 0x616DBA, 0x463D49, 0x586294
	).setAutogen(CASTPLATE, WELDEDPLATE).m();

	public static final NTMMaterial MAT_NC279 = Mats.makeSmeltable(
		_LF + 3, NC279, 0xBFBFC7, 0x514967, 0x72758D
	).m();

	public static final NTMMaterial MAT_MYSTICITE = Mats.makeNonSmeltable(
		_LF + 4, MYSTICITE, 0xFDFDFD, 0xBBBBBB, 0xFDFDFD
	).setAutogen(LIGHTRECEIVER).m();

	public static final NTMMaterial MAT_FISSITE = Mats.makeSmeltable(
		_LF + 5, FSALLOY, 0xD9D4DC, 0x615468, 0xB5ABBB
	).setAutogen(LIGHTRECEIVER).m();

	public static final NTMMaterial MAT_FISSIUM = Mats.makeSmeltable(
		_LF + 6, FS, 0xFBFBFC, 0x777A90, 0xD4D4DC
	).m();

	public static final NTMMaterial MAT_MANA = Mats.makeSmeltable(
		_LF + 7, MANA, 0xF58CFF, 0xA039A9, 0xF58CFF
	).n();

	public static final NTMMaterial MAT_TNALLOY = Mats.makeSmeltable(
		_LF + 8, TNALLOY, 0xBFC3D1, 0x5D4B83, 0xA6AEC0
	).setAutogen(CASTPLATE, WELDEDPLATE).m();

	static {
		Mats.MAT_BSCCO.setAutogen(WIRE);
	}

	private CursedMats() {}

	public static void init() {
		// Ensures class initializer registers materials and BSCCO wire autogen.
	}

	public static void registerLateOreDict() {
		registerAutogenShape(ModItems.plate_cast, CASTPLATE, MAT_XANAXIUM, XN);
		registerAutogenShape(ModItems.plate_welded, WELDEDPLATE, MAT_XANAXIUM, XN);

		registerAutogenShape(ModItems.plate_cast, CASTPLATE, MAT_TAINTIUM, TN);
		registerAutogenShape(ModItems.plate_welded, WELDEDPLATE, MAT_TAINTIUM, TN);

		registerAutogenShape(ModItems.plate_cast, CASTPLATE, MAT_TNALLOY, TNALLOY);
		registerAutogenShape(ModItems.plate_welded, WELDEDPLATE, MAT_TNALLOY, TNALLOY);

		registerAutogenShape(ModItems.part_receiver_light, LIGHTRECEIVER, MAT_MYSTICITE, MYSTICITE);
		registerAutogenShape(ModItems.part_receiver_light, LIGHTRECEIVER, MAT_FISSITE, FSALLOY);

		for (String matName : Mats.MAT_BSCCO.names) {
			for (String prefix : WIRE.prefixes) {
				OreDictionary.registerOre(prefix + matName, new ItemStack(ModItems.wire_fine, 1, Mats.MAT_BSCCO.id));
			}
		}
	}

	private static void registerAutogenShape(Item autogenItem, MaterialShapes shape, NTMMaterial mat, DictFrame frame) {
		for (String matName : frame.mats) {
			for (String prefix : shape.prefixes) {
				OreDictionary.registerOre(prefix + matName, new ItemStack(autogenItem, 1, mat.id));
			}
		}
	}
}
