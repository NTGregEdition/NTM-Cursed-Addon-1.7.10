package com.ntmcursed.init;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.main.MainRegistry;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.misc.modular_turbine.MTShaftBlock;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.blades.MTBlades2x2;
import com.ntmcursed.contents.machines.misc.modular_turbine.blades.MTBlades3x3;
import com.ntmcursed.contents.machines.misc.modular_turbine.blades.MTBlades5x5;
import com.ntmcursed.contents.machines.misc.modular_turbine.blades.MTBlades7x7;
import com.ntmcursed.contents.machines.misc.modular_turbine.blades.MTBlades9x9;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreBlock;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.flywheel.MTFlywheel2x2;
import com.ntmcursed.contents.machines.misc.modular_turbine.flywheel.MTFlywheel3x3;
import com.ntmcursed.contents.machines.misc.modular_turbine.flywheel.MTFlywheel5x5;
import com.ntmcursed.contents.machines.misc.modular_turbine.flywheel.MTFlywheel7x7;
import com.ntmcursed.contents.machines.misc.modular_turbine.flywheel.MTFlywheel9x9;
import com.ntmcursed.contents.machines.misc.modular_turbine.flywheel.MTFlywheelTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.generator.MTGenerator3x3;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTComponentPortTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort3x3Inline;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort3x3Side;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort3x3Top;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort5x5Inline;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort5x5Side;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort5x5Top;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort7x7Inline;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort7x7Side;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort7x7Top;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort9x9Inline;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort9x9Side;
import com.ntmcursed.contents.machines.misc.modular_turbine.ports.MTPort9x9Top;
import com.ntmcursed.contents.machines.misc.modular_turbine.power_port.MTPowerPortBlock;
import com.ntmcursed.contents.machines.misc.modular_turbine.power_port.MTPowerPortTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.separator.MTSeparator3x3;
import com.ntmcursed.contents.machines.misc.modular_turbine.separator.MTSeparator5x5;
import com.ntmcursed.contents.machines.misc.modular_turbine.separator.MTSeparator7x7;
import com.ntmcursed.contents.machines.misc.modular_turbine.separator.MTSeparator9x9;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.net.CursedNet;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Registrar for Wave 3E Modular Turbines. */
public final class Wave3ModularTurbineRegistrar {
	private static final Logger LOGGER = LogManager.getLogger(CursedAddon.MODID);
	public static final int PACKET_TURBINE_ERROR_HIGHLIGHT = 20;

	public static Block deco_turbine;
	public static Block power_port;
	public static Block core;
	public static Block shaft;

	public static Block blades2x2;
	public static Block blades3x3;
	public static Block blades5x5;
	public static Block blades7x7;
	public static Block blades9x9;

	public static Block blades2x2_glass;
	public static Block blades3x3_glass;
	public static Block blades5x5_glass;
	public static Block blades7x7_glass;
	public static Block blades9x9_glass;

	public static Block blades2x2_smooth;
	public static Block blades3x3_smooth;
	public static Block blades5x5_smooth;
	public static Block blades7x7_smooth;
	public static Block blades9x9_smooth;

	public static Block blades2x2_glass_smooth;
	public static Block blades3x3_glass_smooth;
	public static Block blades5x5_glass_smooth;
	public static Block blades7x7_glass_smooth;
	public static Block blades9x9_glass_smooth;

	public static Block separator3x3;
	public static Block separator5x5;
	public static Block separator7x7;
	public static Block separator9x9;

	public static Block port3x3_top;
	public static Block port5x5_top;
	public static Block port7x7_top;
	public static Block port9x9_top;

	public static Block port3x3_side;
	public static Block port5x5_side;
	public static Block port7x7_side;
	public static Block port9x9_side;

	public static Block port3x3_inline;
	public static Block port5x5_inline;
	public static Block port7x7_inline;
	public static Block port9x9_inline;

	public static Block flywheel2x2;
	public static Block flywheel3x3;
	public static Block flywheel5x5;
	public static Block flywheel7x7;
	public static Block flywheel9x9;

	public static Block generator3x3;

	private static boolean preInited = false;
	private static boolean inited = false;
	private static boolean postInited = false;
	private static boolean clientInited = false;

	private Wave3ModularTurbineRegistrar() { }

	private static Block registerBlock(Block block, String name) {
		GameRegistry.registerBlock(block, ItemBlockBase.class, name);
		return block;
	}

	public static void preInit() {
		if (preInited) {
			return;
		}
		preInited = true;

		deco_turbine = registerBlock(
			new AddonBlockBase(Material.iron, "deco_turbine")
				.setBlockTextureName(CursedAddon.MODID + ":building/modular_turbine")
				.setCreativeTab(MainRegistry.blockTab)
				.setHardness(5.0F)
				.setResistance(10.0F),
			"deco_turbine"
		);
		power_port = registerBlock(new MTPowerPortBlock(Material.iron, "modular_turbine_port"), "modular_turbine_port");
		core = registerBlock(new MTCoreBlock("modular_turbine_core"), "modular_turbine_core");
		shaft = registerBlock(new MTShaftBlock("modular_turbine_shaft"), "modular_turbine_shaft");

		blades2x2 = registerBlock(new MTBlades2x2("modular_turbine_2x2_blades", "default"), "modular_turbine_2x2_blades");
		blades3x3 = registerBlock(new MTBlades3x3("modular_turbine_3x3_blades", "default"), "modular_turbine_3x3_blades");
		blades5x5 = registerBlock(new MTBlades5x5("modular_turbine_5x5_blades", "default"), "modular_turbine_5x5_blades");
		blades7x7 = registerBlock(new MTBlades7x7("modular_turbine_7x7_blades", "default"), "modular_turbine_7x7_blades");
		blades9x9 = registerBlock(new MTBlades9x9("modular_turbine_9x9_blades", "default"), "modular_turbine_9x9_blades");

		blades2x2_glass = registerBlock(new MTBlades2x2("modular_turbine_2x2_blades_glass", "glass"), "modular_turbine_2x2_blades_glass");
		blades3x3_glass = registerBlock(new MTBlades3x3("modular_turbine_3x3_blades_glass", "glass"), "modular_turbine_3x3_blades_glass");
		blades5x5_glass = registerBlock(new MTBlades5x5("modular_turbine_5x5_blades_glass", "glass"), "modular_turbine_5x5_blades_glass");
		blades7x7_glass = registerBlock(new MTBlades7x7("modular_turbine_7x7_blades_glass", "glass"), "modular_turbine_7x7_blades_glass");
		blades9x9_glass = registerBlock(new MTBlades9x9("modular_turbine_9x9_blades_glass", "glass"), "modular_turbine_9x9_blades_glass");

		blades2x2_smooth = registerBlock(new MTBlades2x2("modular_turbine_2x2_blades_smooth", "smooth"), "modular_turbine_2x2_blades_smooth");
		blades3x3_smooth = registerBlock(new MTBlades3x3("modular_turbine_3x3_blades_smooth", "smooth"), "modular_turbine_3x3_blades_smooth");
		blades5x5_smooth = registerBlock(new MTBlades5x5("modular_turbine_5x5_blades_smooth", "smooth"), "modular_turbine_5x5_blades_smooth");
		blades7x7_smooth = registerBlock(new MTBlades7x7("modular_turbine_7x7_blades_smooth", "smooth"), "modular_turbine_7x7_blades_smooth");
		blades9x9_smooth = registerBlock(new MTBlades9x9("modular_turbine_9x9_blades_smooth", "smooth"), "modular_turbine_9x9_blades_smooth");

		blades2x2_glass_smooth = registerBlock(new MTBlades2x2("modular_turbine_2x2_blades_glass_smooth", "glass_smooth"), "modular_turbine_2x2_blades_glass_smooth");
		blades3x3_glass_smooth = registerBlock(new MTBlades3x3("modular_turbine_3x3_blades_glass_smooth", "glass_smooth"), "modular_turbine_3x3_blades_glass_smooth");
		blades5x5_glass_smooth = registerBlock(new MTBlades5x5("modular_turbine_5x5_blades_glass_smooth", "glass_smooth"), "modular_turbine_5x5_blades_glass_smooth");
		blades7x7_glass_smooth = registerBlock(new MTBlades7x7("modular_turbine_7x7_blades_glass_smooth", "glass_smooth"), "modular_turbine_7x7_blades_glass_smooth");
		blades9x9_glass_smooth = registerBlock(new MTBlades9x9("modular_turbine_9x9_blades_glass_smooth", "glass_smooth"), "modular_turbine_9x9_blades_glass_smooth");

		separator3x3 = registerBlock(new MTSeparator3x3("modular_turbine_3x3_separator"), "modular_turbine_3x3_separator");
		separator5x5 = registerBlock(new MTSeparator5x5("modular_turbine_5x5_separator"), "modular_turbine_5x5_separator");
		separator7x7 = registerBlock(new MTSeparator7x7("modular_turbine_7x7_separator"), "modular_turbine_7x7_separator");
		separator9x9 = registerBlock(new MTSeparator9x9("modular_turbine_9x9_separator"), "modular_turbine_9x9_separator");

		port3x3_top = registerBlock(new MTPort3x3Top("modular_turbine_3x3_port_top"), "modular_turbine_3x3_port_top");
		port5x5_top = registerBlock(new MTPort5x5Top("modular_turbine_5x5_port_top"), "modular_turbine_5x5_port_top");
		port7x7_top = registerBlock(new MTPort7x7Top("modular_turbine_7x7_port_top"), "modular_turbine_7x7_port_top");
		port9x9_top = registerBlock(new MTPort9x9Top("modular_turbine_9x9_port_top"), "modular_turbine_9x9_port_top");

		port3x3_side = registerBlock(new MTPort3x3Side("modular_turbine_3x3_port_side"), "modular_turbine_3x3_port_side");
		port5x5_side = registerBlock(new MTPort5x5Side("modular_turbine_5x5_port_side"), "modular_turbine_5x5_port_side");
		port7x7_side = registerBlock(new MTPort7x7Side("modular_turbine_7x7_port_side"), "modular_turbine_7x7_port_side");
		port9x9_side = registerBlock(new MTPort9x9Side("modular_turbine_9x9_port_side"), "modular_turbine_9x9_port_side");

		port3x3_inline = registerBlock(new MTPort3x3Inline("modular_turbine_3x3_port_inline"), "modular_turbine_3x3_port_inline");
		port5x5_inline = registerBlock(new MTPort5x5Inline("modular_turbine_5x5_port_inline"), "modular_turbine_5x5_port_inline");
		port7x7_inline = registerBlock(new MTPort7x7Inline("modular_turbine_7x7_port_inline"), "modular_turbine_7x7_port_inline");
		port9x9_inline = registerBlock(new MTPort9x9Inline("modular_turbine_9x9_port_inline"), "modular_turbine_9x9_port_inline");

		flywheel2x2 = registerBlock(new MTFlywheel2x2("modular_turbine_2x2_flywheel"), "modular_turbine_2x2_flywheel");
		flywheel3x3 = registerBlock(new MTFlywheel3x3("modular_turbine_3x3_flywheel"), "modular_turbine_3x3_flywheel");
		flywheel5x5 = registerBlock(new MTFlywheel5x5("modular_turbine_5x5_flywheel"), "modular_turbine_5x5_flywheel");
		flywheel7x7 = registerBlock(new MTFlywheel7x7("modular_turbine_7x7_flywheel"), "modular_turbine_7x7_flywheel");
		flywheel9x9 = registerBlock(new MTFlywheel9x9("modular_turbine_9x9_flywheel"), "modular_turbine_9x9_flywheel");

		generator3x3 = registerBlock(new MTGenerator3x3("modular_turbine_3x3_generator"), "modular_turbine_3x3_generator");

		GameRegistry.registerTileEntity(MTCoreTE.class, "mt_core_te");
		GameRegistry.registerTileEntity(ModularTurbineComponentTE.class, "mt_component_te");
		GameRegistry.registerTileEntity(MTComponentPortTE.class, "mt_component_port_te");
		GameRegistry.registerTileEntity(MTPowerPortTE.class, "mt_power_port_te");
		GameRegistry.registerTileEntity(MTFlywheelTE.class, "mt_flywheel_te");

		if (CursedNet.wrapper != null) {
			CursedNet.wrapper.registerMessage(
				MTCoreBlock.TurbineErrorHighlight.Handler.class,
				MTCoreBlock.TurbineErrorHighlight.class,
				PACKET_TURBINE_ERROR_HIGHLIGHT,
				Side.CLIENT
			);
		} else {
			LOGGER.warn("CursedNet.wrapper was null during Wave3ModularTurbineRegistrar.preInit(); TurbineErrorHighlight packet was not registered.");
		}
	}

	public static void init() {
		if (inited) {
			return;
		}
		inited = true;
		// Upstream pinned commit 1150244670adf77c1a46f5dadf722c6f83e1a4a0 defines no crafting or assembler recipes for modular_turbine* or deco_turbine.
	}

	public static void postInit() {
		if (postInited) {
			return;
		}
		postInited = true;

		MTCoreTE.steamTypes.clear();
		if (CursedFluids.DEATHSTEAM != null) MTCoreTE.steamTypes.add(CursedFluids.DEATHSTEAM);
		if (Fluids.ULTRAHOTSTEAM != null) MTCoreTE.steamTypes.add(Fluids.ULTRAHOTSTEAM);
		if (Fluids.SUPERHOTSTEAM != null) MTCoreTE.steamTypes.add(Fluids.SUPERHOTSTEAM);
		if (Fluids.HOTSTEAM != null) MTCoreTE.steamTypes.add(Fluids.HOTSTEAM);
		if (Fluids.STEAM != null) MTCoreTE.steamTypes.add(Fluids.STEAM);
		if (Fluids.SPENTSTEAM != null) MTCoreTE.steamTypes.add(Fluids.SPENTSTEAM);
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		if (clientInited) {
			return;
		}
		clientInited = true;
		Wave3ModularTurbineClient.init();
	}
}
