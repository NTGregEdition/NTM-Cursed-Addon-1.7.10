package com.ntmcursed.init;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.AStack;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.main.CraftingManager;
import com.hbm.util.CompatExternal;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.EvRadioClientPacket;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.EvRadioServerPacket;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.ElevatorClientPacket;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.ElevatorServerPacket;
import com.ntmcursed.contents.machines.elevators.EvBuffer;
import com.ntmcursed.contents.machines.elevators.EvBufferTE;
import com.ntmcursed.contents.machines.elevators.EvPulley;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.contents.machines.elevators.EvShaftNeo;
import com.ntmcursed.contents.machines.elevators.EvShaftTE;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.contents.machines.elevators.car.ElevatorLight;
import com.ntmcursed.contents.machines.elevators.car.chips.EvChipItem;
import com.ntmcursed.contents.machines.elevators.car.styles.EvStyleItem;
import com.ntmcursed.contents.machines.elevators.car.styles.EvStyleItem.StyleType;
import com.ntmcursed.contents.machines.elevators.floors.EvFloor;
import com.ntmcursed.contents.machines.elevators.floors.EvFloorTE;
import com.ntmcursed.contents.machines.elevators.gui.EvCabinContainer;
import com.ntmcursed.contents.machines.elevators.items.EvSpawnItem;
import com.ntmcursed.contents.machines.elevators.items.WeightSpawnItem;
import com.ntmcursed.contents.machines.elevators.items.radio.EvRadioItem;
import com.ntmcursed.contents.machines.elevators.weight.EvWeightEntity;
import com.ntmcursed.init.recipes.AddonSolderingRecipes;
import com.ntmcursed.net.CursedNet;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Registrar for Wave 3F (Elevators and AddonSolderingRecipes).
 */
public final class Wave3ElevatorRegistrar {
	public interface ClientGuiBridge {
		Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z);
	}

	public static ClientGuiBridge clientGuiBridge;

	public static final int guiIdFloor = 365;
	public static final int guiIdCabin = 366;

	// Reserved entity IDs: 20..24
	public static final int ENTITY_ID_ELEVATOR = 20;
	public static final int ENTITY_ID_WEIGHT = 21;

	// Reserved packet IDs on CursedNet.wrapper: 26..35
	public static final int PACKET_ID_EV_CLIENT = 26;
	public static final int PACKET_ID_EV_SERVER = 27;
	public static final int PACKET_ID_RADIO_CLIENT = 28;
	public static final int PACKET_ID_RADIO_SERVER = 29;

	public static Block elevator_pulley;
	public static Block elevator_shaft;
	public static Block elevator_buffer;
	public static Block elevator_s6floor;
	public static Block elevator_skyliftfloor;
	public static Block elevator_light;

	public static Item ev_chip_s6;
	public static Item ev_chip_skylift;
	public static Item ev_s6floor;
	public static Item ev_s6ceiling;
	public static Item ev_s6door;
	public static Item ev_s6wall;
	public static Item ev_s6window;
	public static Item ev_skyliftdoor;
	public static Item ev_spawn;
	public static Item weight_spawn;
	public static Item ev_radio;

	private static boolean preInited = false;
	private static boolean inited = false;
	private static boolean assemblerListenerRegistered = false;
	private static boolean craftingRegistered = false;

	private Wave3ElevatorRegistrar() {
	}

	public static void preInit() {
		if (preInited) return;
		preInited = true;

		elevator_pulley = new EvPulley(Material.iron, "elevator_pulley").setHardness(15.0F);
		elevator_shaft = new EvShaftNeo(Material.iron, "elevator_shaft").setHardness(15.0F);
		elevator_buffer = new EvBuffer(Material.iron, "elevator_buffer").setHardness(15.0F);
		elevator_s6floor = new EvFloor(Material.iron, "elevator_s6floor").setHardness(15.0F);
		elevator_skyliftfloor = new EvFloor(Material.iron, "elevator_skyliftfloor").setHardness(15.0F);
		elevator_light = new ElevatorLight(Material.air, "elevator_light");

		GameRegistry.registerBlock(elevator_pulley, ItemBlockBase.class, "elevator_pulley");
		GameRegistry.registerBlock(elevator_shaft, ItemBlockBase.class, "elevator_shaft");
		GameRegistry.registerBlock(elevator_buffer, ItemBlockBase.class, "elevator_buffer");
		GameRegistry.registerBlock(elevator_s6floor, ItemBlockBase.class, "elevator_s6floor");
		GameRegistry.registerBlock(elevator_skyliftfloor, ItemBlockBase.class, "elevator_skyliftfloor");
		GameRegistry.registerBlock(elevator_light, "elevator_light");

		ev_chip_s6 = new EvChipItem("ev_chip_s6", "leafia/elevators/chip_s6", "item.ev_chip_s6.desc");
		ev_chip_skylift = new EvChipItem("ev_chip_skylift", "leafia/elevators/chip_skylift", "item.ev_chip_skylift.desc");
		ev_s6floor = new EvStyleItem("ev_s6floor", StyleType.FLOOR);
		ev_s6ceiling = new EvStyleItem("ev_s6ceiling", StyleType.CEILING);
		ev_s6door = new EvStyleItem("ev_s6door", StyleType.WALL);
		ev_s6wall = new EvStyleItem("ev_s6wall", StyleType.WALL);
		ev_s6window = new EvStyleItem("ev_s6window", StyleType.WALL);
		ev_skyliftdoor = new EvStyleItem("ev_skyliftdoor", StyleType.WALL);
		ev_spawn = new EvSpawnItem("ev_spawn");
		weight_spawn = new WeightSpawnItem("weight_spawn");
		ev_radio = new EvRadioItem("ev_radio");

		GameRegistry.registerItem(ev_chip_s6, "ev_chip_s6");
		GameRegistry.registerItem(ev_chip_skylift, "ev_chip_skylift");
		GameRegistry.registerItem(ev_s6floor, "ev_s6floor");
		GameRegistry.registerItem(ev_s6ceiling, "ev_s6ceiling");
		GameRegistry.registerItem(ev_s6door, "ev_s6door");
		GameRegistry.registerItem(ev_s6wall, "ev_s6wall");
		GameRegistry.registerItem(ev_s6window, "ev_s6window");
		GameRegistry.registerItem(ev_skyliftdoor, "ev_skyliftdoor");
		GameRegistry.registerItem(ev_spawn, "ev_spawn");
		GameRegistry.registerItem(weight_spawn, "weight_spawn");
		GameRegistry.registerItem(ev_radio, "ev_radio");

		GameRegistry.registerTileEntity(EvFloorTE.class, "ntmcursed_ev_floor");
		GameRegistry.registerTileEntity(EvPulleyTE.class, "ntmcursed_ev_pulley");
		GameRegistry.registerTileEntity(EvShaftTE.class, "ntmcursed_ev_shaft");
		GameRegistry.registerTileEntity(EvBufferTE.class, "ntmcursed_ev_buffer");

		EntityRegistry.registerModEntity(ElevatorEntity.class, "ntmcursed_elevator", ENTITY_ID_ELEVATOR, CursedAddon.instance, 128, 1, true);
		EntityRegistry.registerModEntity(EvWeightEntity.class, "ntmcursed_ev_weight", ENTITY_ID_WEIGHT, CursedAddon.instance, 128, 1, true);

		CursedNet.wrapper.registerMessage(ElevatorClientPacket.Handler.class, ElevatorClientPacket.class, PACKET_ID_EV_CLIENT, Side.CLIENT);
		CursedNet.wrapper.registerMessage(ElevatorServerPacket.Handler.class, ElevatorServerPacket.class, PACKET_ID_EV_SERVER, Side.SERVER);
		CursedNet.wrapper.registerMessage(EvRadioClientPacket.Handler.class, EvRadioClientPacket.class, PACKET_ID_RADIO_CLIENT, Side.CLIENT);
		CursedNet.wrapper.registerMessage(EvRadioServerPacket.Handler.class, EvRadioServerPacket.class, PACKET_ID_RADIO_SERVER, Side.SERVER);
	}

	public static void init() {
		if (!inited) {
			inited = true;
			AddonSolderingRecipes.register();
			registerAssemblerListener();
			registerCraftingRecipes();
		}
	}

	public static void postInit() {
		AddonSolderingRecipes.register();
		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		Wave3ElevatorClient.initClient();
	}

	public static Object provideServerGui(int id, EntityPlayer player, World world, int x, int y, int z) {
		if (id == guiIdFloor) {
			return null;
		}
		if (id == guiIdCabin) {
			Entity raw = world != null ? world.getEntityByID(x) : null;
			if (raw instanceof ElevatorEntity) {
				return new EvCabinContainer(player, (ElevatorEntity) raw);
			}
		}
		return null;
	}

	public static Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
		return clientGuiBridge != null ? clientGuiBridge.provideClientGui(id, player, world, x, y, z) : null;
	}

	private static void registerAssemblerListener() {
		if (!assemblerListenerRegistered) {
			assemblerListenerRegistered = true;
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

	private static void applyAssemblerRecipes() {
		AssemblyMachineRecipes instance = AssemblyMachineRecipes.INSTANCE;
		if (instance == null) return;

		registerAssembler(instance, "ass.leafia.elevator_floor_s6", 40, 50,
				new ItemStack(elevator_s6floor),
				new OreDictStack(OreDictManager.STEEL.plateWelded(), 6),
				new OreDictStack(OreDictManager.STEEL.plate(), 2),
				new ComparableStack(ModItems.circuit, 1, EnumCircuitType.BASIC));

		registerAssembler(instance, "ass.leafia.elevator_floor_skylift", 40, 50,
				new ItemStack(elevator_skyliftfloor),
				new OreDictStack(OreDictManager.STEEL.plateWelded(), 6),
				new ComparableStack(ModItems.circuit, 1, EnumCircuitType.BASIC));

		registerAssembler(instance, "ass.leafia.elevator_pulley", 100, 50,
				new ItemStack(elevator_pulley),
				new OreDictStack(OreDictManager.ANY_CONCRETE.any(), 2),
				new OreDictStack(OreDictManager.STEEL.ingot(), 3),
				new ComparableStack(ModItems.motor, 1),
				new ComparableStack(ModItems.circuit, 1, EnumCircuitType.BASIC));

		registerAssembler(instance, "ass.leafia.elevator_buffer", 100, 50,
				new ItemStack(elevator_buffer),
				new OreDictStack(OreDictManager.STEEL.ingot(), 14));

		registerAssembler(instance, "ass.leafia.ev_s6wall", 40, 50,
				new ItemStack(ev_s6wall),
				new OreDictStack(OreDictManager.STEEL.plateWelded(), 2));

		registerAssembler(instance, "ass.leafia.ev_s6floor", 40, 50,
				new ItemStack(ev_s6floor),
				new OreDictStack(OreDictManager.STEEL.plateWelded(), 2));

		registerAssembler(instance, "ass.leafia.ev_s6ceiling", 40, 50,
				new ItemStack(ev_s6ceiling),
				new OreDictStack(OreDictManager.STEEL.plateWelded(), 2));

		registerAssembler(instance, "ass.leafia.ev_s6window", 40, 50,
				new ItemStack(ev_s6window),
				new OreDictStack(OreDictManager.STEEL.ingot()),
				new ComparableStack(Blocks.glass_pane, 4));

		registerAssembler(instance, "ass.leafia.ev_s6door", 40, 50,
				new ItemStack(ev_s6door),
				new OreDictStack(OreDictManager.STEEL.plateWelded(), 1),
				new OreDictStack(OreDictManager.STEEL.plate(), 2));

		registerAssembler(instance, "ass.leafia.ev_skyliftdoor", 40, 50,
				new ItemStack(ev_skyliftdoor),
				new OreDictStack(OreDictManager.STEEL.plateWelded(), 1),
				new OreDictStack(OreDictManager.STEEL.plate(), 2));
	}

	private static void registerAssembler(AssemblyMachineRecipes instance, String id, int duration, long power, ItemStack output, AStack... inputs) {
		if (instance.recipeNameMap.containsKey(id)) {
			return;
		}
		instance.register(new GenericRecipe(id).setup(duration, power).outputItems(output).inputItems(inputs));
	}

	private static void registerCraftingRecipes() {
		if (craftingRegistered) return;
		craftingRegistered = true;

		CraftingManager.addRecipeAuto(new ItemStack(elevator_shaft), "I I", 'I', new ItemStack(ModBlocks.steel_beam));
		CraftingManager.addRecipeAuto(new ItemStack(ev_spawn), "GGG", "ICI", "GGG",
				'C', OreDictManager.ANY_SMOKELESS.dust(),
				'G', new ItemStack(ModBlocks.steel_grate),
				'I', new ItemStack(ModBlocks.steel_beam));
		CraftingManager.addRecipeAuto(new ItemStack(weight_spawn), "BIB", "BIB", "BIB",
				'B', OreDictManager.STEEL.block(),
				'I', new ItemStack(ModBlocks.steel_beam));
	}
}
