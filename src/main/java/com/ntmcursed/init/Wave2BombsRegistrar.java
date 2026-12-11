package com.ntmcursed.init;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.gas.BlockGasFlammable;
import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.TomSaveData;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.bomb.balefire.AshBalefire;
import com.ntmcursed.contents.bomb.balefire.BaleoniteBlock;
import com.ntmcursed.contents.bomb.chud.NukeChudBlock;
import com.ntmcursed.contents.bomb.chud.NukeChudTE;
import com.ntmcursed.contents.bomb.digamma.DigammititeBlock;
import com.ntmcursed.contents.effects.folkvangr.EntityNukeFolkvangr;
import com.ntmcursed.contents.effects.nuke.NukeLCA;
import com.ntmcursed.contents.effects.nuke.NukeLCA.ExplosionType;
import com.ntmcursed.contents.effects.torex.LCETorex;
import com.ntmcursed.contents.minerals.legacy.BlockCoalBurning;
import com.ntmcursed.contents.minerals.legacy.BlockCoalOil;
import com.ntmcursed.contents.minerals.legacy.LegacyBlockHazardMeta;
import com.ntmcursed.contents.minerals.legacy.LegacyBlockHazardMeta.Form;
import com.ntmcursed.contents.minerals.legacy.LegacyWasteEarth;
import com.ntmcursed.contents.minerals.legacy.LegacyWasteIce;
import com.ntmcursed.contents.minerals.legacy.LegacyWasteSand;
import com.ntmcursed.contents.minerals.legacy.LegacyWasteSnow;
import com.ntmcursed.database.ImpactSeismic;
import com.ntmcursed.dev.blocks.ICustomItemBlockProvider;
import com.ntmcursed.dev.blocks.blockbase.meta.MetaPlacableItemBlock;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.hazards.types.HazardTypeEndothermic;
import com.ntmcursed.hooks.bombs.FolkvangrHooks;
import com.ntmcursed.interfaces.bombs.IMixinTomSaveData;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.savedata.FalloutSavedData;
import com.ntmcursed.transformer.WorldServerLeafia;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

public final class Wave2BombsRegistrar {
	public static final int ENTITY_ID_FOLKVANGR = 2;
	public static final int ENTITY_ID_TOREX = 3;
	public static final int ENTITY_ID_NUKE_LCA = 4;

	public static final int PACKET_ID_TOREX = 8;
	public static final int PACKET_ID_TOREX_FINISH = 9;
	public static final int PACKET_ID_FOLKVANGR_VACUUM = 10;
	public static final int PACKET_ID_CLEAR_CHUNK = 11;
	public static final int PACKET_ID_FALLOUT_SYNC = 12;
	public static final int PACKET_ID_TOM_COLLAPSE = 13;

	public static Block baleonitite;
	public static Block ash_balefire;
	public static Block digammitite;
	public static Block nuke_chud;

	private static boolean preInited = false;
	private static boolean inited = false;
	private static boolean postInited = false;
	private static boolean clientInited = false;

	private Wave2BombsRegistrar() {
	}

	public static final class LegacyBlocks {
		public static Block ore_coal_oil;
		public static Block ore_coal_oil_burning;

		public static Block waste_terracotta;
		public static Block waste_sand_red;
		public static Block waste_red_sandstone;
		public static Block waste_sand;
		public static Block waste_sandstone;
		public static Block waste_gravel;
		public static Block waste_dirt;
		public static Block waste_snow;
		public static Block waste_snow_block;
		public static Block waste_ice;
		public static Block scorched_earth;

		private LegacyBlocks() {
		}
	}

	public static void preInit() {
		if (preInited) return;
		preInited = true;

		baleonitite = new BaleoniteBlock(Material.rock, Block.soundTypeStone, "baleonite")
				.setHardness(5.0F).setResistance(6.0F).setCreativeTab(MainRegistry.blockTab);
		ash_balefire = new AshBalefire(Material.sand, "ash_balefire", Block.soundTypeSand)
				.setLightLevel(9.0F / 12.0F).setCreativeTab(MainRegistry.blockTab).setHardness(0.5F);
		digammitite = new DigammititeBlock(Material.rock, Block.soundTypeStone, "digammitite")
				.setHardness(5.0F).setResistance(6.0F).setCreativeTab(MainRegistry.blockTab);
		nuke_chud = new NukeChudBlock(Material.iron, "nuke_chud")
				.setCreativeTab(MainRegistry.nukeTab).setHardness(5.0F).setResistance(6000.0F);

		registerBlock(baleonitite, "baleonite");
		registerBlock(ash_balefire, "ash_balefire");
		registerBlock(digammitite, "digammitite");
		registerBlock(nuke_chud, "nuke_chud");

		LegacyBlocks.ore_coal_oil = new BlockCoalOil("ore_coal_oil")
				.setCreativeTab(MainRegistry.blockTab).setHardness(5.0F).setResistance(15.0F);
		LegacyBlocks.ore_coal_oil_burning = new BlockCoalBurning("ore_coal_oil_burning")
				.setCreativeTab(MainRegistry.blockTab).setLightLevel(10.0F / 15.0F).setHardness(5.0F).setResistance(15.0F);

		LegacyBlocks.waste_terracotta = new LegacyBlockHazardMeta(
				Material.rock, Block.soundTypeStone, "waste_terracotta", "contamination/terracotta/", "waste_terracotta", Form.ALL, (short) 7
		).setCreativeTab(MainRegistry.blockTab).setHardness(4.0F).setResistance(8.0F);
		LegacyBlocks.waste_sand_red = new LegacyWasteSand(
				Material.sand, Block.soundTypeSand, "waste_sand_red", "contamination/red_sand/waste_red_sand_"
		).setHardness(0.5F).setResistance(1.0F).setCreativeTab(MainRegistry.blockTab);
		LegacyBlocks.waste_red_sandstone = new LegacyBlockHazardMeta(
				Material.rock, Block.soundTypeStone, "waste_red_sandstone", "contamination/red_sandstone/", "waste_red_sandstone", Form.BOTTOM_TOP, (short) 7
		).setCreativeTab(MainRegistry.blockTab).setHardness(3.0F).setResistance(6.0F);
		LegacyBlocks.waste_sand = new LegacyWasteSand(
				Material.sand, Block.soundTypeSand, "waste_sand", "contamination/sand/waste_sand_"
		).setHardness(0.5F).setResistance(1.0F).setCreativeTab(MainRegistry.blockTab);
		LegacyBlocks.waste_sandstone = new LegacyBlockHazardMeta(
				Material.rock, Block.soundTypeStone, "waste_sandstone", "contamination/sandstone/", "waste_sandstone", Form.BOTTOM_TOP, (short) 7
		).setCreativeTab(MainRegistry.blockTab).setHardness(3.0F).setResistance(6.0F);
		LegacyBlocks.waste_gravel = new LegacyWasteSand(
				Material.ground, Block.soundTypeGravel, "waste_gravel", "contamination/gravel/waste_gravel_"
		).setHardness(0.5F).setResistance(1.0F).setCreativeTab(MainRegistry.blockTab);
		LegacyBlocks.waste_dirt = new LegacyWasteEarth(Material.ground, Block.soundTypeGravel, true, "waste_dirt", false)
				.setHardness(0.5F).setResistance(1.0F).setCreativeTab(MainRegistry.blockTab);
		LegacyBlocks.waste_snow = new LegacyWasteSnow(Material.snow, Block.soundTypeSnow, "waste_snow")
				.setCreativeTab(MainRegistry.blockTab).setHardness(0.1F).setLightOpacity(0);
		LegacyBlocks.waste_snow_block = new LegacyBlockHazardMeta(
				Material.snow, Block.soundTypeSnow, "waste_snow_block", "contamination/snow/", "waste_snow", Form.ALL, (short) 7
		).setCreativeTab(MainRegistry.blockTab).setHardness(0.2F);
		LegacyBlocks.waste_ice = new LegacyWasteIce("waste_ice")
				.setCreativeTab(MainRegistry.blockTab).setHardness(0.2F);
		LegacyBlocks.scorched_earth = new LegacyWasteEarth(Material.ground, Block.soundTypeGravel, true, "scorched_earth", true)
				.setHardness(0.5F).setResistance(1.0F).setCreativeTab(MainRegistry.blockTab);

		registerBlock(LegacyBlocks.ore_coal_oil, "ore_coal_oil");
		registerBlock(LegacyBlocks.ore_coal_oil_burning, "ore_coal_oil_burning");
		registerBlock(LegacyBlocks.waste_terracotta, "waste_terracotta");
		registerBlock(LegacyBlocks.waste_sand_red, "waste_sand_red");
		registerBlock(LegacyBlocks.waste_red_sandstone, "waste_red_sandstone");
		registerBlock(LegacyBlocks.waste_sand, "waste_sand");
		registerBlock(LegacyBlocks.waste_sandstone, "waste_sandstone");
		registerBlock(LegacyBlocks.waste_gravel, "waste_gravel");
		registerBlock(LegacyBlocks.waste_dirt, "waste_dirt");
		registerBlock(LegacyBlocks.waste_snow, "waste_snow");
		registerBlock(LegacyBlocks.waste_snow_block, "waste_snow_block");
		registerBlock(LegacyBlocks.waste_ice, "waste_ice");
		registerBlock(LegacyBlocks.scorched_earth, "scorched_earth");

		GameRegistry.registerTileEntity(NukeChudTE.class, "ntmcursed_nuke_chud");

		EntityRegistry.registerModEntity(EntityNukeFolkvangr.class, "entity_nuke_folkvangr", ENTITY_ID_FOLKVANGR, CursedAddon.instance, 1000, 1, true);
		EntityRegistry.registerModEntity(LCETorex.class, "entity_effect_torex", ENTITY_ID_TOREX, CursedAddon.instance, 1000, 1, false);
		EntityRegistry.registerModEntity(NukeLCA.class, "entity_nuke_lca", ENTITY_ID_NUKE_LCA, CursedAddon.instance, 1000, 1, true);

		CursedNet.wrapper.registerMessage(LCETorex.TorexPacket.Handler.class, LCETorex.TorexPacket.class, PACKET_ID_TOREX, Side.CLIENT);
		CursedNet.wrapper.registerMessage(LCETorex.TorexFinishPacket.Handler.class, LCETorex.TorexFinishPacket.class, PACKET_ID_TOREX_FINISH, Side.CLIENT);
		CursedNet.wrapper.registerMessage(EntityNukeFolkvangr.FolkvangrVacuumPacket.Handler.class, EntityNukeFolkvangr.FolkvangrVacuumPacket.class, PACKET_ID_FOLKVANGR_VACUUM, Side.CLIENT);
		CursedNet.wrapper.registerMessage(EntityNukeFolkvangr.ClearChunkPacket.Handler.class, EntityNukeFolkvangr.ClearChunkPacket.class, PACKET_ID_CLEAR_CHUNK, Side.CLIENT);
		CursedNet.wrapper.registerMessage(FalloutSavedData.FalloutSyncPacket.Handler.class, FalloutSavedData.FalloutSyncPacket.class, PACKET_ID_FALLOUT_SYNC, Side.CLIENT);
		CursedNet.wrapper.registerMessage(ImpactSeismic.TomImpactCollapsePacket.Handler.class, ImpactSeismic.TomImpactCollapsePacket.class, PACKET_ID_TOM_COLLAPSE, Side.CLIENT);
	}

	private static void registerBlock(Block block, String name) {
		if (block instanceof ICustomItemBlockProvider) {
			ItemBlock itemBlock = ((ICustomItemBlockProvider) block).provideItem();
			if (itemBlock instanceof MetaPlacableItemBlock) {
				GameRegistry.registerBlock(block, MetaPlacableItemBlock.class, name);
				return;
			}
			if (itemBlock != null) {
				GameRegistry.registerBlock(block, itemBlock.getClass(), name);
				return;
			}
		}
		GameRegistry.registerBlock(block, name);
	}

	public static void init() {
		if (inited) return;
		inited = true;

		for (int meta = 1; meta <= 5; meta++) {
			HazardSystem.register(new ItemStack(digammitite, 1, meta), new HazardData().addEntry(HazardRegistry.DIGAMMA, meta * 0.2F));
		}

		BlockGasFlammable.fireSources.add(LegacyBlocks.ore_coal_oil_burning);
		BlockGasFlammable.fireSources.add(ModBlocks.balefire);

		HazardTypeEndothermic.explosionHandler = new HazardTypeEndothermic.EndothermicExplosionHandler() {
			@Override
			public void explode(DamageSource source, World world, Vec3 pos, double level) {
				if (world == null || world.isRemote || source == DamageSource.outOfWorld) {
					return;
				}
				LCETorex.statFacEndo(world, pos.xCoord, pos.yCoord, pos.zCoord, (float) level);
				NukeLCA nuke = NukeLCA.statFac(world, Math.max(1, (int) level), pos.xCoord, pos.yCoord, pos.zCoord)
						.setExplosionType(ExplosionType.ENDOTHERMIC);
				world.spawnEntityInWorld(nuke);
			}
		};

		WorldServerLeafia.isOilyCoalBlock = new Predicate<Block>() {
			@Override
			public boolean test(Block b) {
				return b == LegacyBlocks.ore_coal_oil;
			}
		};

		WorldServerLeafia.igniteOilyCoalCallback = new WorldServerLeafia.IgniteCallback() {
			@Override
			public void ignite(World world, int x, int y, int z) {
				if (world.getBlock(x, y, z) == LegacyBlocks.ore_coal_oil) {
					world.setBlock(x, y, z, LegacyBlocks.ore_coal_oil_burning, 0, 3);
				}
			}
		};

		LeafiaServerListener.Tom.seismicGetter = new Function<TomSaveData, Float>() {
			@Override
			public Float apply(TomSaveData data) {
				if (data instanceof IMixinTomSaveData) {
					return Float.valueOf(((IMixinTomSaveData) data).leafia$getSeismic());
				}
				return Float.valueOf(0.0F);
			}
		};

		LeafiaServerListener.Tom.seismicSetter = new BiConsumer<TomSaveData, Float>() {
			@Override
			public void accept(TomSaveData data, Float value) {
				if (data instanceof IMixinTomSaveData) {
					((IMixinTomSaveData) data).leafia$setSeismic(value == null ? 0.0F : value.floatValue());
				}
			}
		};

		FMLCommonHandler.instance().bus().register(new ServerWorldTickHandler());
	}

	public static void postInit() {
		if (postInited) return;
		postInited = true;

		FalloutConfigInit.onInit();
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		if (clientInited) return;
		clientInited = true;
		Wave2BombsClient.init();
	}

	public static final class ServerWorldTickHandler {
		@SubscribeEvent
		public void onWorldTick(TickEvent.WorldTickEvent event) {
			if (event.phase != TickEvent.Phase.START || event.world == null || event.world.isRemote) {
				return;
			}
			FalloutSavedData data = FalloutSavedData.forWorld(event.world);
			if (!data.falloutMap.isEmpty()) {
				data.tick();
			}
		}
	}
}
