package com.ntmcursed.init;

import com.hbm.world.generator.DungeonToolbox;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.worldgen.AddonBiomes;
import com.ntmcursed.contents.worldgen.AddonBiomesGenerator;
import com.ntmcursed.contents.worldgen.AddonWorldGen;
import com.ntmcursed.contents.worldgen.NTMStructBuffer;
import com.ntmcursed.contents.worldgen.biomes.effects.HasAcidicRain;
import com.ntmcursed.contents.worldgen.biomes.artificial.DigammaCrater;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.explosion.LCEExplosionNT;
import com.ntmcursed.hooks.EarlyMixinHooks;
import com.ntmcursed.hooks.bombs.FalloutHooks;
import com.ntmcursed.hooks.pwr.PWRHooks;
import com.ntmcursed.init.Wave2BombsRegistrar.LegacyBlocks;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.savedata.PlayerDeathsSavedData;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Registrar for Wave 4C (Worldgen, Biomes, Acid Rain, PlayerDeathsSavedData, Effects & LCEExplosionNT).
 */
public final class Wave4WorldRegistrar {
	// Reserved Entity IDs: 40..49
	public static final int ENTITY_ID_NULL = 40;

	// Reserved Packet IDs on CursedNet.wrapper: 46..49
	public static final int PACKET_ID_DIGAMMA_SERVER = 46;
	public static final int PACKET_ID_DIGAMMA_CLIENT = 47;
	public static final int PACKET_ID_EXPLOSION_NT_SYNC = 48;

	private static boolean preInited = false;
	private static boolean inited = false;
	private static boolean postInited = false;
	private static boolean clientInited = false;

	private Wave4WorldRegistrar() { }

	public static void preInit() {
		if (preInited) return;
		preInited = true;

		EntityRegistry.registerModEntity(
			DigammaCrater.NullEntity.class,
			"ntmcursed_null_entity",
			ENTITY_ID_NULL,
			CursedAddon.instance,
			128,
			1,
			false
		);

		if (CursedNet.wrapper != null) {
			CursedNet.wrapper.registerMessage(
				DigammaCrater.DigammaServerPacket.Handler.class,
				DigammaCrater.DigammaServerPacket.class,
				PACKET_ID_DIGAMMA_SERVER,
				Side.SERVER
			);
			CursedNet.wrapper.registerMessage(
				DigammaCrater.DigammaClientPacket.Handler.class,
				DigammaCrater.DigammaClientPacket.class,
				PACKET_ID_DIGAMMA_CLIENT,
				Side.CLIENT
			);
			CursedNet.wrapper.registerMessage(
				LCEExplosionNT.ExplosionNTSyncPacket.Handler.class,
				LCEExplosionNT.ExplosionNTSyncPacket.class,
				PACKET_ID_EXPLOSION_NT_SYNC,
				Side.CLIENT
			);
		}
	}

	public static void init() {
		if (inited) return;
		inited = true;

		// Allocate & initialize biomes during init (after HBM biomes claim their configured IDs)
		AddonBiomes.init();

		AddonBiomesGenerator biomeGen = new AddonBiomesGenerator();
		MinecraftForge.EVENT_BUS.register(biomeGen);
		MinecraftForge.TERRAIN_GEN_BUS.register(biomeGen);

		GameRegistry.registerWorldGenerator(new AddonWorldGen(), 1);

		FalloutHooks.digammaBiomeSupplier = new Supplier<BiomeGenBase>() {
			@Override
			public BiomeGenBase get() {
				return AddonBiomes.digamma;
			}
		};

		EarlyMixinHooks.setDigammaBiomePredicate(new Predicate<BiomeGenBase>() {
			@Override
			public boolean test(BiomeGenBase biome) {
				return DigammaCrater.isDigammaBiome(biome);
			}
		});

		PWRHooks.setStructureSuppressPredicate(new Predicate<BiomeGenBase>() {
			@Override
			public boolean test(BiomeGenBase biome) {
				return biome == AddonBiomes.barrens || biome == AddonBiomes.ruins;
			}
		});

		PWRHooks.registerSurfaceGenHook(new PWRHooks.SurfaceGenHook() {
			@Override
			public void onGenerateSurface(World world, Random rand, int blockX, int blockZ) {
				if (world.provider.dimensionId == 0
					&& world.getWorldInfo().getTerrainType() != WorldType.FLAT
					&& rand.nextInt(16) == 0
					&& LegacyBlocks.ore_coal_oil != null) {
					DungeonToolbox.generateOre(world, rand, blockX, blockZ, 1, 48, 32, 32, LegacyBlocks.ore_coal_oil);
				}
			}
		});

		LeafiaServerListener.Unsorted.isAcidicRainBiome = new Predicate<BiomeGenBase>() {
			@Override
			public boolean test(BiomeGenBase biome) {
				return biome instanceof HasAcidicRain;
			}
		};

		LeafiaServerListener.Unsorted.isDigammaBiome = new Predicate<BiomeGenBase>() {
			@Override
			public boolean test(BiomeGenBase biome) {
				return DigammaCrater.isDigammaBiome(biome);
			}
		};

		LeafiaServerListener.Unsorted.isDigammaNullEntity = new Predicate<EntityLivingBase>() {
			@Override
			public boolean test(EntityLivingBase entity) {
				return entity instanceof DigammaCrater.NullEntity;
			}
		};

		LeafiaServerListener.HandlerServer.DEATH_HOOKS.add(new Consumer<LivingDeathEvent>() {
			@Override
			public void accept(LivingDeathEvent evt) {
				if (evt == null || evt.entity == null || evt.entity.worldObj == null || evt.entity.worldObj.isRemote) {
					return;
				}
				if (evt.entity instanceof EntityPlayer) {
					EntityPlayer player = (EntityPlayer) evt.entity;
					PlayerDeathsSavedData data = PlayerDeathsSavedData.forWorld(player.worldObj);
					data.timestamps.put(player.getCommandSenderName(), player.worldObj.getTotalWorldTime());
					data.markDirty();
				}
			}
		});
	}

	public static void postInit() {
		if (postInited) return;
		postInited = true;

		NTMStructBuffer.StructLoader.init();
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		if (clientInited) return;
		clientInited = true;

		Wave4WorldClient.initClient();
	}
}
