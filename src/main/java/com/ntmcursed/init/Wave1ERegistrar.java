package com.ntmcursed.init;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.main.MainRegistry;
import com.hbm.render.tileentity.RenderDoorGeneric;
import com.hbm.tileentity.machine.storage.TileEntityCrateDesh;
import com.hbm.tileentity.machine.storage.TileEntityCrateIron;
import com.hbm.tileentity.machine.storage.TileEntityCrateSteel;
import com.hbm.tileentity.machine.storage.TileEntityCrateTungsten;
import com.hbm.util.CompatExternal;
import com.ntmcursed.contents.building.catwalk.railing.CatwalkRailingBase;
import com.ntmcursed.contents.building.catwalk.railing.CatwalkRailingRender;
import com.ntmcursed.contents.building.catwalk.railing.types.CatwalkRailingCurved;
import com.ntmcursed.contents.building.doors.AddonDoorDecl;
import com.ntmcursed.contents.building.doors.AddonDoorGeneric;
import com.ntmcursed.contents.building.doors.AddonDoorTE;
import com.ntmcursed.contents.building.doors.renderers.CrimsonDoorLargeRender;
import com.ntmcursed.contents.building.doors.renderers.CrimsonDoorSmallRender;
import com.ntmcursed.contents.building.doors.renderers.ReactorDoorRender;
import com.ntmcursed.contents.building.doors.special.reactor_door.ReactorDoorBlock;
import com.ntmcursed.contents.building.doors.special.reactor_door.ReactorDoorTE;
import com.ntmcursed.contents.building.generic.ConcreteBricks;
import com.ntmcursed.contents.building.generic.lined_asphalt.LinedAsphaltBlock;
import com.ntmcursed.contents.building.generic.lined_asphalt.LinedAsphaltTE;
import com.ntmcursed.contents.building.generic.mixed.BlockMixedConcrete;
import com.ntmcursed.contents.building.generic.mixed.MixedConcreteRender;
import com.ntmcursed.contents.building.generic.mixed.MixedConcreteTE;
import com.ntmcursed.contents.building.light.LightBlock;
import com.ntmcursed.contents.building.light.LightEmitter;
import com.ntmcursed.contents.building.light.LightRender;
import com.ntmcursed.contents.building.light.LightTE;
import com.ntmcursed.contents.building.pinkdoor.BlockPinkDoor;
import com.ntmcursed.contents.building.pinkdoor.ItemPinkDoor;
import com.ntmcursed.contents.building.sign.ItemBlockSign;
import com.ntmcursed.contents.building.sign.SignBlock;
import com.ntmcursed.contents.building.sign.SignRender;
import com.ntmcursed.contents.building.sign.SignTE;
import com.ntmcursed.contents.building.sign.poster.PosterBlock;
import com.ntmcursed.contents.building.sign.poster.PosterRender;
import com.ntmcursed.contents.building.storage.broof.BroofBlock;
import com.ntmcursed.contents.building.storage.broof.BroofRender;
import com.ntmcursed.contents.building.storage.broof.BroofTE;
import com.ntmcursed.contents.building.storage.rack.RackBlock;
import com.ntmcursed.contents.building.storage.rack.RackRender;
import com.ntmcursed.contents.building.storage.rack.RackTE;
import com.ntmcursed.contents.nonmachines.storage.items.CrateLabelRender;
import com.ntmcursed.dev.blocks.blockbase.meta.MetaPlacableItemBlock;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

/** Registrar for Wave 1E building blocks, doors, lights, signs, catwalks, storage, and crate labelling. */
public final class Wave1ERegistrar {

	public static Block brick_concrete_dark;
	public static Block asphalt_lined;
	public static Block mixed_concrete;
	public static Block lightUnlit;
	public static Block lightLit;
	public static Block lightEmitter;
	public static Block letter_sign;
	public static Block poster_slize;
	public static Block catwalk_railing_curved;
	public static Block broof;
	public static Block sellacity_rack;
	public static Block door_fuckoff_block;
	public static Item door_fuckoff;
	public static Block reactor_door;
	public static Block crimson_door_small;
	public static Block crimson_door_large;

	private static boolean preInited = false;
	private static boolean inited = false;
	private static boolean postInited = false;
	private static boolean clientInited = false;

	private Wave1ERegistrar() { }

	public static void preInit() {
		if (preInited) return;
		preInited = true;

		brick_concrete_dark = new ConcreteBricks(Material.rock, "brick_concrete_dark", "brick_dark_concrete")
				.setHardness(15.0F)
				.setResistance(160.0F);
		GameRegistry.registerBlock(brick_concrete_dark, MetaPlacableItemBlock.class, "brick_concrete_dark");

		asphalt_lined = new LinedAsphaltBlock("asphalt_lined");
		GameRegistry.registerBlock(asphalt_lined, (Class<? extends ItemBlock>) null, "asphalt_lined");
		GameRegistry.registerTileEntity(LinedAsphaltTE.class, "ntmcursed_asphalt_lined");

		mixed_concrete = new BlockMixedConcrete("mixed_concrete");
		GameRegistry.registerBlock(mixed_concrete, "mixed_concrete");
		GameRegistry.registerTileEntity(MixedConcreteTE.class, "ntmcursed_mixed_concrete");

		lightUnlit = new LightBlock(Material.iron, "light_unlit", false)
				.setHardness(5.0F)
				.setResistance(10.0F)
				.setCreativeTab(MainRegistry.blockTab);
		GameRegistry.registerBlock(lightUnlit, "light_unlit");

		lightLit = new LightBlock(Material.iron, "light_lit", true)
				.setHardness(5.0F)
				.setResistance(10.0F)
				.setCreativeTab(null);
		GameRegistry.registerBlock(lightLit, (Class<? extends ItemBlock>) null, "light_lit");

		lightEmitter = new LightEmitter("light_emitter");
		GameRegistry.registerBlock(lightEmitter, (Class<? extends ItemBlock>) null, "light_emitter");
		GameRegistry.registerTileEntity(LightTE.class, "ntmcursed_light");

		letter_sign = new SignBlock("letter_sign");
		GameRegistry.registerBlock(letter_sign, ItemBlockSign.class, "letter_sign");
		GameRegistry.registerTileEntity(SignTE.class, "ntmcursed_letter_sign");

		poster_slize = new PosterBlock("poster_slize")
				.setHardness(5.0F)
				.setCreativeTab(CreativeTabs.tabBlock);
		GameRegistry.registerBlock(poster_slize, "poster_slize");

		catwalk_railing_curved = new CatwalkRailingCurved("catwalk_railing_curved");
		GameRegistry.registerBlock(catwalk_railing_curved, CatwalkRailingBase.CatwalkRailingItem.class, "catwalk_railing_curved");

		broof = new BroofBlock(Material.carpet, "broof")
				.setHardness(0.1F)
				.setStepSound(Block.soundTypeCloth)
				.setCreativeTab(MainRegistry.blockTab);
		GameRegistry.registerBlock(broof, ItemBlockBase.class, "broof");
		GameRegistry.registerTileEntity(BroofTE.class, "ntmcursed_broof");

		sellacity_rack = new RackBlock(Material.iron, "sellacity_rack")
				.setHardness(5.0F)
				.setResistance(10.0F)
				.setCreativeTab(MainRegistry.blockTab);
		GameRegistry.registerBlock(sellacity_rack, "sellacity_rack");
		GameRegistry.registerTileEntity(RackTE.class, "ntmcursed_sellacity_rack");

		door_fuckoff_block = new BlockPinkDoor(Material.wood, "door_fuckoff").setHardness(3.0F);
		GameRegistry.registerBlock(door_fuckoff_block, (Class<? extends ItemBlock>) null, "door_fuckoff_block");

		door_fuckoff = new ItemPinkDoor("door_fuckoff");
		GameRegistry.registerItem(door_fuckoff, "door_fuckoff");

		reactor_door = new ReactorDoorBlock(Material.iron, AddonDoorDecl.REACTOR_DOOR, true, "reactor_door")
				.setHardness(150.0F)
				.setResistance(13500.0F)
				.setCreativeTab(MainRegistry.machineTab);
		GameRegistry.registerBlock(reactor_door, ItemBlockBase.class, "reactor_door");
		GameRegistry.registerTileEntity(ReactorDoorTE.class, "ntmcursed_reactor_door");

		crimson_door_small = new AddonDoorGeneric(Material.iron, AddonDoorDecl.CRIMSON_DOOR_SMALL, true, "crimson_door_small")
				.setHardness(150.0F)
				.setResistance(135000.0F)
				.setCreativeTab(MainRegistry.machineTab);
		GameRegistry.registerBlock(crimson_door_small, "crimson_door_small");

		crimson_door_large = new AddonDoorGeneric(Material.iron, AddonDoorDecl.CRIMSON_DOOR_LARGE, true, "crimson_door_large")
				.setHardness(150.0F)
				.setResistance(135000.0F)
				.setCreativeTab(MainRegistry.machineTab);
		GameRegistry.registerBlock(crimson_door_large, "crimson_door_large");
		GameRegistry.registerTileEntity(AddonDoorTE.class, "ntmcursed_door");
	}

	public static void init() {
		if (inited) return;
		inited = true;

		registerCraftingRecipes();
		registerAssemblerRecipes();
	}

	private static void registerCraftingRecipes() {
		GameRegistry.addShapelessRecipe(
				new ItemStack(ModItems.plate_iron),
				new ItemStack(letter_sign, 1, OreDictionary.WILDCARD_VALUE)
		);

		GameRegistry.addRecipe(new ShapedOreRecipe(
				new ItemStack(broof),
				"CCC", "P P",
				'C', new ItemStack(Blocks.carpet, 1, 13),
				'P', ModBlocks.steel_beam
		));

		GameRegistry.addRecipe(new ShapedOreRecipe(
				new ItemStack(door_fuckoff, 3),
				"WW", "WW", "WW",
				'W', ModBlocks.pink_planks
		));
	}

	private static void registerAssemblerRecipes() {
		CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
			@Override
			public void onRecipeLoad(String recipeClass) {
				if (!"AssemblyMachineRecipes".equals(recipeClass)) {
					return;
				}
				AssemblyMachineRecipes.INSTANCE.register(new GenericRecipe("ass.leafia.light").setup(20, 50)
						.outputItems(new ItemStack(lightUnlit))
						.inputItems(
								new OreDictStack(OreDictManager.STEEL.plate()),
								new OreDictStack(OreDictManager.IRON.nugget(), 2),
								new ComparableStack(Blocks.glass_pane),
								new OreDictStack(OreDictManager.MINGRADE.wireFine())
						)
						.inputFluids(new FluidStack(Fluids.MERCURY, 5))
				);

				for (int i = 0; i < SignBlock.LETTERS.length(); i++) {
					String key = SignBlock.LETTERS.substring(i, i + 1).toLowerCase();
					AssemblyMachineRecipes.INSTANCE.register(new GenericRecipe("ass.leafia.sign." + key).setup(20, 10)
							.outputItems(new ItemStack(letter_sign, 1, i))
							.inputItems(new OreDictStack(OreDictManager.IRON.plate(), 1))
					);
				}

				AssemblyMachineRecipes.INSTANCE.register(new GenericRecipe("ass.leafia.reactordoor").setup(200, 150)
						.outputItems(new ItemStack(reactor_door))
						.inputItems(
								new OreDictStack(OreDictManager.STEEL.plateWelded(), 4),
								new OreDictStack(OreDictManager.PB.block(), 2),
								new OreDictStack(OreDictManager.W.bolt(), 12),
								new OreDictStack(OreDictManager.RUBBER.ingot(), 4)
						)
				);

				AssemblyMachineRecipes.INSTANCE.register(new GenericRecipe("ass.leafia.crimsondoorlarge").setup(400, 100)
						.outputItems(new ItemStack(crimson_door_large))
						.inputItems(
								new OreDictStack(OreDictManager.STEEL.plateCast(), 12),
								new OreDictStack(OreDictManager.STEEL.pipe(), 8),
								new ComparableStack(ModItems.plate_polymer, 16),
								new ComparableStack(ModItems.motor, 6),
								new OreDictStack(OreDictManager.W.bolt(), 16),
								new OreDictStack("dyeRed", 6)
						)
				);

				AssemblyMachineRecipes.INSTANCE.register(new GenericRecipe("ass.leafia.crimsondoorsmall").setup(300, 100)
						.outputItems(new ItemStack(crimson_door_small))
						.inputItems(
								new OreDictStack(OreDictManager.STEEL.plateCast(), 6),
								new OreDictStack(OreDictManager.STEEL.pipe(), 4),
								new OreDictStack(OreDictManager.STEEL.plate(), 2),
								new ComparableStack(ModItems.plate_polymer, 8),
								new ComparableStack(ModItems.motor, 4),
								new OreDictStack(OreDictManager.W.bolt(), 8),
								new OreDictStack("dyeRed", 4)
						)
				);
			}
		});
	}

	public static void postInit() {
		if (postInited) return;
		postInited = true;
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		if (clientInited) return;
		clientInited = true;
		ClientInit.register();
	}

	@SideOnly(Side.CLIENT)
	private static final class ClientInit {
		private ClientInit() { }

		private static void register() {
			PosterBlock.renderID = RenderingRegistry.getNextAvailableRenderId();
			RenderingRegistry.registerBlockHandler(PosterBlock.renderID, new PosterRender());

			BlockMixedConcrete.renderID = RenderingRegistry.getNextAvailableRenderId();
			MixedConcreteRender mixedConcreteRender = new MixedConcreteRender();
			RenderingRegistry.registerBlockHandler(BlockMixedConcrete.renderID, mixedConcreteRender);
			MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(mixed_concrete), mixedConcreteRender);

			CatwalkRailingBase.renderID = RenderingRegistry.getNextAvailableRenderId();
			RenderingRegistry.registerBlockHandler(CatwalkRailingBase.renderID, new CatwalkRailingRender());
			MinecraftForgeClient.registerItemRenderer(
					Item.getItemFromBlock(catwalk_railing_curved),
					new CatwalkRailingRender.RailingItemRender((CatwalkRailingBase) catwalk_railing_curved)
			);

			ClientRegistry.bindTileEntitySpecialRenderer(SignTE.class, new SignRender());
			ClientRegistry.bindTileEntitySpecialRenderer(LightTE.class, new LightRender());
			ClientRegistry.bindTileEntitySpecialRenderer(BroofTE.class, new BroofRender());
			ClientRegistry.bindTileEntitySpecialRenderer(RackTE.class, new RackRender());

			RenderDoorGeneric doorRenderer = new RenderDoorGeneric();
			ClientRegistry.bindTileEntitySpecialRenderer(ReactorDoorTE.class, doorRenderer);
			ClientRegistry.bindTileEntitySpecialRenderer(AddonDoorTE.class, doorRenderer);

			CrateLabelRender crateLabelRender = new CrateLabelRender();
			ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCrateIron.class, crateLabelRender);
			ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCrateSteel.class, crateLabelRender);
			ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCrateDesh.class, crateLabelRender);
			ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCrateTungsten.class, crateLabelRender);

			MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(lightUnlit), new LightRender.LightItemRender());
			MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(letter_sign), new SignRender.SignItemRender());
			MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(broof), new BroofRender.BroofItemRender());
			MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(sellacity_rack), new RackRender.RackItemRender());
			MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(reactor_door), new ReactorDoorRender.ReactorDoorItemRender());
			MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(crimson_door_small), new CrimsonDoorSmallRender.CrimsonDoorSmallItemRender());
			MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(crimson_door_large), new CrimsonDoorLargeRender.CrimsonDoorLargeItemRender());
		}
	}
}
