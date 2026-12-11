package com.ntmcursed.init;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.OreDictManager;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.main.CraftingManager;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.network.FFNBT;
import com.ntmcursed.contents.network.computers.audiocable.AudioCableBlock;
import com.ntmcursed.contents.network.computers.audiocable.AudioCableTE;
import com.ntmcursed.contents.network.computers.cable.ComputerCableBlock;
import com.ntmcursed.contents.network.computers.cable.ComputerCableTE;
import com.ntmcursed.contents.network.ff_duct.FFDuctRadShielded;
import com.ntmcursed.contents.network.ff_duct.FFDuctRender;
import com.ntmcursed.contents.network.ff_duct.FFDuctStandard;
import com.ntmcursed.contents.network.ff_duct.FFDuctTE;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFConnector;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityRender;
import com.ntmcursed.contents.network.ff_duct.utility.converter.FFConverterBlock;
import com.ntmcursed.contents.network.ff_duct.utility.converter.FFConverterTE;
import com.ntmcursed.contents.network.ff_duct.utility.filter.FFFilterBlock;
import com.ntmcursed.contents.network.ff_duct.utility.filter.FFFilterItem;
import com.ntmcursed.contents.network.ff_duct.utility.filter.FFFilterTE;
import com.ntmcursed.contents.network.ff_duct.utility.filter.FFFilterTE2;
import com.ntmcursed.contents.network.ff_duct.utility.pump.FFPumpBlock;
import com.ntmcursed.contents.network.ff_duct.utility.pump.FFPumpTE;
import com.ntmcursed.contents.network.fluid.FluidDuctEquipmentRender;
import com.ntmcursed.contents.network.fluid.gauges.FluidDuctGauge;
import com.ntmcursed.contents.network.fluid.gauges.FluidDuctGaugeTE;
import com.ntmcursed.contents.network.fluid.valves.FluidDuctValve;
import com.ntmcursed.contents.network.fluid.valves.FluidDuctValveRS;
import com.ntmcursed.contents.network.fluid.valves.FluidDuctValveTE;
import com.ntmcursed.contents.network.pipe_amat.AmatDuctRender;
import com.ntmcursed.contents.network.pipe_amat.AmatDuctStandard;
import com.ntmcursed.contents.network.pipe_amat.AmatDuctTE;
import com.ntmcursed.contents.network.pipe_amat.charger.AmatDuctChargerBlock;
import com.ntmcursed.contents.network.pipe_amat.charger.AmatDuctChargerTE;
import com.ntmcursed.contents.nonmachines.storage.fluid.fftank.FFTankBlock;
import com.ntmcursed.contents.nonmachines.storage.fluid.fftank.FFTankRender;
import com.ntmcursed.contents.nonmachines.storage.fluid.fftank.FFTankTE;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.hooks.network.FluidTankClientHooks;
import com.ntmcursed.hooks.network.SirenClientHooks;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidTank;

import javax.annotation.Nullable;
import java.util.function.BiConsumer;

/**
 * Registrar for Worker 1D network blocks, tile entities, fluid hooks, crafting recipes, and client renderers.
 */
public final class Wave1DRegistrar {

	private static final float COMPOUND_MESH_RESISTANCE = 240.0F * 5.0F / 3.0F;

	public static final Block fluid_duct_gauge_mdl = new FluidDuctGauge(Material.iron, "fluid_duct_gauge_mdl")
		.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.templateTab);
	public static final Block fluid_duct_valve_mdl = new FluidDuctValve(Material.iron, "fluid_duct_valve_mdl")
		.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.templateTab);
	public static final Block fluid_duct_valve_mdl_rs = new FluidDuctValveRS(Material.iron, "fluid_duct_valve_mdl_rs")
		.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.templateTab);

	public static final Block amat_duct = new AmatDuctStandard(Material.iron, "amat_duct")
		.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.templateTab);
	public static final Block amat_charger = new AmatDuctChargerBlock(Material.iron, "amat_duct_charger")
		.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.templateTab);

	public static final Block ff_duct = new FFDuctStandard(Material.iron, "ff_duct")
		.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.templateTab);
	public static final Block ff_pump = new FFPumpBlock(Material.iron, "ff_pump")
		.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.templateTab);
	public static final Block ff_converter = new FFConverterBlock(Material.iron, "ff_converter")
		.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.templateTab);
	public static final Block ff_filter = new FFFilterBlock(Material.iron, "ff_filter")
		.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.templateTab);
	public static final Block ff_duct_solid_shielded = new FFDuctRadShielded(Material.iron, "ff_duct_solid_shielded")
		.setHardness(15.0F).setResistance(COMPOUND_MESH_RESISTANCE).setCreativeTab(MainRegistry.templateTab);

	public static final Block ff_tank = new FFTankBlock(Material.iron, "ff_tank")
		.setHardness(5.0F).setResistance(100.0F).setCreativeTab(MainRegistry.machineTab);

	public static Block oc_cable;
	public static Block oc_cable_rad;
	public static Block audio_cable;
	public static Block audio_cable_rad;

	private static boolean hooksRegistered = false;

	private Wave1DRegistrar() {
	}

	public static void preInit() {
		GameRegistry.registerBlock(fluid_duct_gauge_mdl, fluid_duct_gauge_mdl.getUnlocalizedName());
		GameRegistry.registerBlock(fluid_duct_valve_mdl, fluid_duct_valve_mdl.getUnlocalizedName());
		GameRegistry.registerBlock(fluid_duct_valve_mdl_rs, fluid_duct_valve_mdl_rs.getUnlocalizedName());

		GameRegistry.registerBlock(amat_duct, ItemBlockBase.class, amat_duct.getUnlocalizedName());
		GameRegistry.registerBlock(amat_charger, ItemBlockBase.class, amat_charger.getUnlocalizedName());

		GameRegistry.registerBlock(ff_duct, ItemBlockBase.class, ff_duct.getUnlocalizedName());
		GameRegistry.registerBlock(ff_pump, ff_pump.getUnlocalizedName());
		GameRegistry.registerBlock(ff_converter, ff_converter.getUnlocalizedName());
		GameRegistry.registerBlock(ff_filter, FFFilterItem.class, ff_filter.getUnlocalizedName());
		GameRegistry.registerBlock(ff_duct_solid_shielded, ItemBlockBase.class, ff_duct_solid_shielded.getUnlocalizedName());

		GameRegistry.registerBlock(ff_tank, ItemBlockBase.class, ff_tank.getUnlocalizedName());

		GameRegistry.registerTileEntity(FluidDuctGaugeTE.class, "ntmcursed_fluid_duct_gauge_te");
		GameRegistry.registerTileEntity(FluidDuctValveTE.class, "ntmcursed_fluid_duct_valve_te");

		GameRegistry.registerTileEntity(AmatDuctTE.class, "ntmcursed_amat_duct_te");
		GameRegistry.registerTileEntity(AmatDuctChargerTE.class, "ntmcursed_amat_duct_charger_te");

		GameRegistry.registerTileEntity(FFDuctTE.class, "ntmcursed_ff_duct_te");
		GameRegistry.registerTileEntity(FFPumpTE.class, "ntmcursed_ff_pump_te");
		GameRegistry.registerTileEntity(FFConverterTE.class, "ntmcursed_ff_converter_te");
		GameRegistry.registerTileEntity(FFFilterTE2.class, "ntmcursed_ff_filter_te");
		GameRegistry.registerTileEntity(FFFilterTE.class, "ntmcursed_ff_filter_legacy_te");

		GameRegistry.registerTileEntity(FFTankTE.class, "ntmcursed_ff_tank_te");

		if (Loader.isModLoaded("OpenComputers")) {
			oc_cable = new ComputerCableBlock(Material.iron, "integ_cable_oc", false, "leafia/sealed_network/audio/cable_audio")
				.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.machineTab);
			oc_cable_rad = new ComputerCableBlock(Material.iron, "integ_cable_oc_rad", true, "leafia/sealed_network/audio/cable_audio_rad")
				.setHardness(15.0F).setResistance(COMPOUND_MESH_RESISTANCE).setCreativeTab(MainRegistry.machineTab);
			GameRegistry.registerBlock(oc_cable, ItemBlockBase.class, oc_cable.getUnlocalizedName());
			GameRegistry.registerBlock(oc_cable_rad, ItemBlockBase.class, oc_cable_rad.getUnlocalizedName());
			GameRegistry.registerTileEntity(ComputerCableTE.class, "ntmcursed_computer_cable_te");
		}

		if (Loader.isModLoaded("computronics")) {
			audio_cable = new AudioCableBlock(Material.iron, "integ_cable_audio", false, "leafia/sealed_network/oc/cable_oc")
				.setHardness(5.0F).setResistance(10.0F).setCreativeTab(MainRegistry.machineTab);
			audio_cable_rad = new AudioCableBlock(Material.iron, "integ_cable_audio_rad", true, "leafia/sealed_network/oc/cable_oc_rad")
				.setHardness(15.0F).setResistance(COMPOUND_MESH_RESISTANCE).setCreativeTab(MainRegistry.machineTab);
			GameRegistry.registerBlock(audio_cable, ItemBlockBase.class, audio_cable.getUnlocalizedName());
			GameRegistry.registerBlock(audio_cable_rad, ItemBlockBase.class, audio_cable_rad.getUnlocalizedName());
			GameRegistry.registerTileEntity(AudioCableTE.class, "ntmcursed_audio_cable_te");
		}

		if (!hooksRegistered) {
			hooksRegistered = true;
			LeafiaUtil.FF_CONNECT_HOOKS.add(new LeafiaUtil.FFConnectHook() {
				@Nullable
				@Override
				public Boolean canConnect(IBlockAccess world, BlockPos pos, TileEntity te, TileEntity mainTE, @Nullable FluidType type, @Nullable ForgeDirection facing) {
					if (mainTE instanceof IFFConnector) {
						Fluid ff = type != null ? CursedFluidCompat.toFF(type) : null;
						net.minecraftforge.fluids.FluidStack stack = ff != null ? new net.minecraftforge.fluids.FluidStack(ff, 0) : null;
						return ((IFFConnector) mainTE).canConnect(stack, facing != null ? facing : ForgeDirection.UNKNOWN);
					}
					return null;
				}
			});
			LeafiaUtil.FF_TAG_TRANSFER_HOOKS.add(new BiConsumer<FluidTank, FluidTank>() {
				@Override
				public void accept(FluidTank sending, FluidTank receiving) {
					FFNBT.transferTags(sending, receiving);
				}
			});
		}
	}

	public static void init() {
		CraftingManager.addRecipeAuto(
			new ItemStack(amat_duct, 3),
			"CCC", "DDD", "CCC",
			'C', OreDictManager.BSCCO.wireFine(),
			'D', new ItemStack(ModBlocks.fluid_duct_neo, 1, 0)
		);
		CraftingManager.addRecipeAuto(
			new ItemStack(amat_charger),
			"DWD", "WEW", "DWD",
			'W', OreDictManager.BSCCO.wireDense(),
			'D', amat_duct,
			'E', new ItemStack(ModItems.battery_pack, 1, EnumBatteryPack.CAPACITOR_NIOBIUM.ordinal())
		);

		for (int meta = 0; meta < 3; meta++) {
			CraftingManager.addRecipeAuto(
				new ItemStack(ff_duct, 3, meta),
				"DDD",
				'D', new ItemStack(ModBlocks.fluid_duct_neo, 1, meta)
			);
			CraftingManager.addShapelessAuto(
				new ItemStack(ModBlocks.fluid_duct_neo, 1, meta),
				new ItemStack(ff_duct, 1, meta)
			);
		}
		CraftingManager.addShapelessAuto(new ItemStack(ff_pump), new ItemStack(ff_duct, 1, 2), new ItemStack(ModItems.motor));
		CraftingManager.addShapelessAuto(new ItemStack(ff_converter), new ItemStack(ff_duct, 1, 2), OreDictManager.AL.plate());
		CraftingManager.addShapelessAuto(
			new ItemStack(ff_filter),
			new ItemStack(ff_duct, 1, 2),
			new ItemStack(Blocks.hopper),
			new ItemStack(ModItems.circuit, 1, EnumCircuitType.BASIC.ordinal())
		);

		CraftingManager.addRecipeAuto(
			new ItemStack(ff_duct_solid_shielded, 8),
			"SAS", "ADA", "SAS",
			'S', ModBlocks.brick_compound,
			'A', ff_duct,
			'D', ModItems.ducttape
		);

		CraftingManager.addShapelessAuto(new ItemStack(fluid_duct_valve_mdl), new ItemStack(ModBlocks.fluid_duct_neo, 1, 2), OreDictManager.AL.plate());
		CraftingManager.addShapelessAuto(new ItemStack(fluid_duct_valve_mdl_rs), new ItemStack(ModBlocks.fluid_duct_neo, 1, 2), new ItemStack(ModItems.motor));
		CraftingManager.addShapelessAuto(new ItemStack(fluid_duct_gauge_mdl), new ItemStack(ModBlocks.fluid_duct_neo, 1, 2), OreDictManager.IRON.plate());

		if (oc_cable != null && Loader.isModLoaded("OpenComputers")) {
			ItemStack cableStack = resolveOcCableStack();
			if (cableStack != null) {
				CraftingManager.addRecipeAuto(
					new ItemStack(oc_cable, 4),
					"ICI", "CRC", "ICI",
					'I', ModItems.plate_polymer,
					'R', OreDictManager.REDSTONE.dust(),
					'C', cableStack
				);
			}
			CraftingManager.addShapelessAuto(new ItemStack(oc_cable_rad), oc_cable, ModBlocks.brick_compound);
		}

		if (audio_cable != null && Loader.isModLoaded("computronics")) {
			Item audioCableItem = GameRegistry.findItem("computronics", "audio_cable");
			if (audioCableItem == null) {
				Block audioCableBlock = GameRegistry.findBlock("computronics", "computronics.audioCable");
				if (audioCableBlock != null) {
					audioCableItem = Item.getItemFromBlock(audioCableBlock);
				}
			}
			if (audioCableItem != null) {
				CraftingManager.addRecipeAuto(
					new ItemStack(audio_cable, 4),
					"SCS", "CIC", "SCS",
					'S', ModBlocks.concrete_smooth,
					'I', OreDictManager.IRON.ingot(),
					'C', new ItemStack(audioCableItem)
				);
			}
			CraftingManager.addShapelessAuto(new ItemStack(audio_cable_rad), audio_cable, ModBlocks.brick_compound);
		}
	}

	private static ItemStack resolveOcCableStack() {
		try {
			Class<?> itemsClass = Class.forName("li.cil.oc.api.Items");
			Object info = itemsClass.getMethod("get", String.class).invoke(null, "cable");
			if (info != null) {
				Object stack = info.getClass().getMethod("createItemStack", int.class).invoke(info, 1);
				if (stack instanceof ItemStack) {
					return (ItemStack) stack;
				}
			}
		} catch (Throwable ignored) {
		}
		Item fallback = GameRegistry.findItem("OpenComputers", "cable");
		return fallback != null ? new ItemStack(fallback) : null;
	}

	public static void postInit() {
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		AmatDuctStandard.renderID = RenderingRegistry.getNextAvailableRenderId();
		RenderingRegistry.registerBlockHandler(AmatDuctStandard.renderID, new AmatDuctRender());

		FFDuctStandard.renderID = RenderingRegistry.getNextAvailableRenderId();
		RenderingRegistry.registerBlockHandler(FFDuctStandard.renderID, new FFDuctRender());

		FluidDuctEquipmentRender equipRender = new FluidDuctEquipmentRender();
		ClientRegistry.bindTileEntitySpecialRenderer(FluidDuctGaugeTE.class, equipRender);
		ClientRegistry.bindTileEntitySpecialRenderer(FluidDuctValveTE.class, equipRender);
		FluidDuctEquipmentRender.FluidDuctEquipmentItemRender equipItemRender = new FluidDuctEquipmentRender.FluidDuctEquipmentItemRender();
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(fluid_duct_gauge_mdl), equipItemRender);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(fluid_duct_valve_mdl), equipItemRender);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(fluid_duct_valve_mdl_rs), equipItemRender);

		FFDuctUtilityRender utilRender = new FFDuctUtilityRender();
		ClientRegistry.bindTileEntitySpecialRenderer(FFPumpTE.class, utilRender);
		ClientRegistry.bindTileEntitySpecialRenderer(FFConverterTE.class, utilRender);
		ClientRegistry.bindTileEntitySpecialRenderer(FFFilterTE2.class, utilRender);
		FFDuctUtilityRender.FFDuctUtilityItemRender utilItemRender = new FFDuctUtilityRender.FFDuctUtilityItemRender();
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ff_pump), utilItemRender);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ff_converter), utilItemRender);
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ff_filter), utilItemRender);

		ClientRegistry.bindTileEntitySpecialRenderer(FFTankTE.class, new FFTankRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(ff_tank), new FFTankRender.FFTankItemRender());

		FluidTankClientHooks.initClient();
		SirenClientHooks.initClient();
	}
}
