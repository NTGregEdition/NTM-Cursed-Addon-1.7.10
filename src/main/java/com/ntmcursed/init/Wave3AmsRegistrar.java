package com.ntmcursed.init;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.main.MainRegistry;
import com.hbm.util.CompatExternal;
import com.ntmcursed.contents.machines.powercores.ams.base.AMSBaseBlock;
import com.ntmcursed.contents.machines.powercores.ams.base.AMSBaseRender;
import com.ntmcursed.contents.machines.powercores.ams.base.AMSBaseTE;
import com.ntmcursed.contents.machines.powercores.ams.emitter.AMSEmitterBlock;
import com.ntmcursed.contents.machines.powercores.ams.emitter.AMSEmitterRender;
import com.ntmcursed.contents.machines.powercores.ams.emitter.AMSEmitterTE;
import com.ntmcursed.contents.machines.powercores.ams.stabilizer.AMSStabilizerBlock;
import com.ntmcursed.contents.machines.powercores.ams.stabilizer.AMSStabilizerRender;
import com.ntmcursed.contents.machines.powercores.ams.stabilizer.AMSStabilizerTE;
import com.ntmcursed.contents.machines.research.amsp.analyzer.AMSPAnalyzerBlock;
import com.ntmcursed.contents.machines.research.amsp.analyzer.AMSPAnalyzerRender;
import com.ntmcursed.contents.machines.research.amsp.analyzer.AMSPAnalyzerTE;
import com.ntmcursed.contents.machines.research.amsp.receiver.AMSPReceiverBlock;
import com.ntmcursed.contents.machines.research.amsp.receiver.AMSPReceiverRender;
import com.ntmcursed.contents.machines.research.amsp.receiver.AMSPReceiverTE;
import com.ntmcursed.database.ReactorTiers;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;

/** Registrar for Wave 3D AMS (AMC Base, Emitter, Stabilizer) and AMSP (Analyzer, Receiver) machines. */
public final class Wave3AmsRegistrar {

	public static Block ams_base;
	public static Block ams_emitter;
	public static Block ams_limiter;
	public static Block amsp_analyzer;
	public static Block amsp_receiver;

	private static boolean listenerRegistered = false;

	private Wave3AmsRegistrar() {
	}

	public static void preInit() {
		ams_base = new AMSBaseBlock(Material.iron, "ams_base")
				.setHardness(5.0F)
				.setResistance(100.0F)
				.setCreativeTab(MainRegistry.machineTab);
		ams_emitter = new AMSEmitterBlock(Material.iron, "ams_emitter")
				.setHardness(5.0F)
				.setResistance(100.0F)
				.setCreativeTab(MainRegistry.machineTab);
		ams_limiter = new AMSStabilizerBlock(Material.iron, "ams_limiter")
				.setHardness(5.0F)
				.setResistance(100.0F)
				.setCreativeTab(MainRegistry.machineTab);
		amsp_analyzer = new AMSPAnalyzerBlock(Material.iron, "amsp_analyzer")
				.setHardness(25.0F)
				.setResistance(60.0F)
				.setCreativeTab(MainRegistry.machineTab);
		amsp_receiver = new AMSPReceiverBlock(Material.iron, "amsp_receiver")
				.setHardness(25.0F)
				.setResistance(60.0F)
				.setCreativeTab(MainRegistry.machineTab);

		GameRegistry.registerBlock(ams_base, ItemBlockBase.class, "ams_base");
		GameRegistry.registerBlock(ams_emitter, ItemBlockBase.class, "ams_emitter");
		GameRegistry.registerBlock(ams_limiter, ItemBlockBase.class, "ams_limiter");
		GameRegistry.registerBlock(amsp_analyzer, ItemBlockBase.class, "amsp_analyzer");
		GameRegistry.registerBlock(amsp_receiver, ItemBlockBase.class, "amsp_receiver");

		GameRegistry.registerTileEntity(AMSBaseTE.class, "ams_base_te");
		GameRegistry.registerTileEntity(AMSEmitterTE.class, "ams_emitter_te");
		GameRegistry.registerTileEntity(AMSStabilizerTE.class, "ams_stabilizer_te");
		GameRegistry.registerTileEntity(AMSPAnalyzerTE.class, "amsp_analyzer_te");
		GameRegistry.registerTileEntity(AMSPReceiverTE.class, "amsp_receiver_te");
	}

	public static void init() {
		if (!listenerRegistered) {
			listenerRegistered = true;
			CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
				@Override
				public void onRecipeLoad(String className) {
					if ("AssemblyMachineRecipes".equals(className)) {
						applyAssemblerRecipes();
					}
				}
			});
		}

		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
	}

	public static void postInit() {
		ReactorTiers.addToTier("ams", ams_base, ams_emitter, ams_limiter);
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		ClientRegistry.bindTileEntitySpecialRenderer(AMSBaseTE.class, new AMSBaseRender());
		ClientRegistry.bindTileEntitySpecialRenderer(AMSEmitterTE.class, new AMSEmitterRender());
		ClientRegistry.bindTileEntitySpecialRenderer(AMSStabilizerTE.class, new AMSStabilizerRender());
		ClientRegistry.bindTileEntitySpecialRenderer(AMSPAnalyzerTE.class, new AMSPAnalyzerRender());
		ClientRegistry.bindTileEntitySpecialRenderer(AMSPReceiverTE.class, new AMSPReceiverRender());

		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ams_base), new AMSBaseRender.AMSBaseItemRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ams_emitter), new AMSEmitterRender.AMSEmitterItemRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ams_limiter), new AMSStabilizerRender.AMSStabilizerItemRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(amsp_analyzer), new AMSPAnalyzerRender.AMSPAnalyzerItemRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(amsp_receiver), new AMSPReceiverRender.AMSPReceiverItemRender());
	}

	private static void applyAssemblerRecipes() {
		AssemblyMachineRecipes instance = AssemblyMachineRecipes.INSTANCE;
		if (instance == null) {
			return;
		}

		if (!instance.recipeNameMap.containsKey("ass.leafia.ams_stabilizer")) {
			instance.register(new GenericRecipe("ass.leafia.ams_stabilizer").setup(6000, 100L)
					.outputItems(new ItemStack(ams_limiter))
					.inputItems(
							new ComparableStack(Wave1ARegistrar.component_limiter, 5),
							new OreDictStack(OreDictManager.STEEL.plate(), 64),
							new OreDictStack(OreDictManager.TI.plate(), 64),
							new OreDictStack(OreDictManager.TI.plate(), 64),
							new ComparableStack(ModItems.plate_dineutronium, 16),
							new ComparableStack(ModItems.circuit, 6, EnumCircuitType.BISMOID),
							new ComparableStack(ModItems.pipes_steel, 16),
							new ComparableStack(ModItems.motor, 12),
							new ComparableStack(ModItems.entanglement_kit, 1)
					));
		}

		if (!instance.recipeNameMap.containsKey("ass.leafia.ams_emitter")) {
			instance.register(new GenericRecipe("ass.leafia.ams_emitter").setup(6000, 100L)
					.outputItems(new ItemStack(ams_emitter))
					.inputItems(
							new ComparableStack(Wave1ARegistrar.component_emitter, 16),
							new OreDictStack(OreDictManager.STEEL.plate(), 64),
							new OreDictStack(OreDictManager.STEEL.plate(), 64),
							new OreDictStack(OreDictManager.TI.plate(), 64),
							new OreDictStack(OreDictManager.TI.plate(), 64),
							new OreDictStack(OreDictManager.TI.plate(), 64),
							new ComparableStack(ModItems.plate_dineutronium, 32),
							new ComparableStack(ModItems.circuit, 12, EnumCircuitType.BISMOID),
							new ComparableStack(ModItems.entanglement_kit, 3),
							new ComparableStack(ModItems.crystal_horn, 1),
							new ComparableStack(ModBlocks.struct_icf_core, 1)
					));
		}

		if (!instance.recipeNameMap.containsKey("ass.leafia.ams_base")) {
			int spkOrdinal;
			try {
				spkOrdinal = EnumBatteryPack.valueOf("BATTERY_SPK").ordinal();
			} catch (IllegalArgumentException e) {
				MainRegistry.logger.error("[ntmcursed] Missing BATTERY_SPK enum constant for ass.leafia.ams_base recipe", e);
				return;
			}
			instance.register(new GenericRecipe("ass.leafia.ams_base").setup(6000, 100L)
					.outputItems(new ItemStack(ams_base))
					.inputItems(
							new ComparableStack(ModBlocks.icf_component),
							new OreDictStack(OreDictManager.STEEL.plate(), 32),
							new OreDictStack(OreDictManager.TI.plate(), 64),
							new ComparableStack(ModItems.plate_dineutronium, 8),
							new ComparableStack(ModItems.circuit, 32, EnumCircuitType.BISMOID),
							new ComparableStack(ModItems.coil_magnetized_tungsten, 24),
							new ComparableStack(ModBlocks.barrel_tcalloy, 2),
							new ComparableStack(ModBlocks.barrel_antimatter, 2),
							new ComparableStack(ModItems.battery_pack, 1, spkOrdinal)
					));
		}
	}
}
