package com.ntmcursed.init;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.client.fx.particles.ParticleRainBlood;
import com.ntmcursed.contents.worldgen.AddonBiome;
import com.ntmcursed.contents.worldgen.AddonBiomes;
import com.ntmcursed.contents.worldgen.biomes.artificial.DigammaCrater;
import com.ntmcursed.contents.worldgen.biomes.artificial.DigammaCrater.DigammaClientPacket;
import com.ntmcursed.contents.worldgen.biomes.artificial.DigammaCrater.NullEntity;
import com.ntmcursed.contents.worldgen.biomes.artificial.NullRender;
import com.ntmcursed.contents.worldgen.biomes.effects.HasAcidicRain;
import com.ntmcursed.contents.worldgen.biomes.effects.ParticleCloudSmall;
import com.ntmcursed.eventbuses.LeafiaClientListener.Digamma;
import com.ntmcursed.eventbuses.LeafiaClientListener.HandlerClient;
import com.ntmcursed.eventbuses.LeafiaClientListener.HandlerClient.BiomeFogProvider;
import com.ntmcursed.eventbuses.LeafiaClientListener.Unsorted;
import com.ntmcursed.explosion.LCEExplosionNT;
import com.ntmcursed.explosion.LCEExplosionNT.ExplosionNTSyncPacket;
import com.ntmcursed.hooks.EarlyMixinHooks;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.passive.AddonRainRender;
import com.ntmcursed.passive.AddonRainRender.BloodRainParticleFactory;
import com.ntmcursed.transformer.LeafiaGeneralLocal;
import com.ntmcursed.transformer.LeafiaGeneralLocal.AcidRainParticleSpawner;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.MinecraftForgeClient;

import java.util.Collections;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Client-only wiring for Wave 4C renderers, biome fog/rain/particles, Digamma hallucinations, and explosion VFX.
 */
@SideOnly(Side.CLIENT)
public final class Wave4WorldClient {
	private static int nullCounter = 0;
	private static int prevStaticTicks = 0;

	private Wave4WorldClient() { }

	public static void initClient() {
		RenderingRegistry.registerEntityRenderingHandler(NullEntity.class, new NullRender());

		LCEExplosionNT.clientSyncHook = new Consumer<ExplosionNTSyncPacket>() {
			@Override
			public void accept(ExplosionNTSyncPacket pkt) {
				World world = Minecraft.getMinecraft().theWorld;
				if (world == null) return;
				LCEExplosionNT nt = new LCEExplosionNT(
					world,
					null,
					pkt.x,
					pkt.y,
					pkt.z,
					pkt.size,
					Collections.<BlockPos>emptyList(),
					pkt.affectedCount
				);
				nt.addAllAttrib(pkt.attribs);
				nt.doNTExplosionB();
			}
		};

		DigammaCrater.clientLookTargetHook = new Function<NullEntity, EntityPlayer>() {
			@Override
			public EntityPlayer apply(NullEntity entity) {
				return Minecraft.getMinecraft().thePlayer;
			}
		};

		DigammaCrater.clientNullUpdateHook = new Consumer<NullEntity>() {
			@Override
			public void accept(NullEntity entity) {
				entity.tickAIOnClient();
				EntityPlayer player = Minecraft.getMinecraft().thePlayer;
				if (player == null || entity.worldObj == null) {
					entity.setDead();
					return;
				}
				BiomeGenBase playerBiome = entity.worldObj.getBiomeGenForCoords(
					MathHelper.floor_double(player.posX),
					MathHelper.floor_double(player.posZ)
				);
				if (!DigammaCrater.isDigammaBiome(playerBiome)) {
					entity.setDead();
					return;
				}
				double dist = player.getDistanceToEntity(entity);
				if (dist < 20.0D || dist > 200.0D) {
					entity.setDead();
				}
				nullCounter++;
			}
		};

		DigammaCrater.clientPacketHook = new Consumer<Byte>() {
			@Override
			public void accept(Byte action) {
				if (action == null) return;
				if (action.byteValue() == DigammaClientPacket.ACTION_BACKSTAB) {
					EntityPlayer player = Minecraft.getMinecraft().thePlayer;
					if (player != null) {
						Digamma.backstab(player);
					}
				} else if (action.byteValue() == DigammaClientPacket.ACTION_FORCE_SCHIZO) {
					if (!CursedConfig.schizoMode) {
						Minecraft.getMinecraft().getSoundHandler().playSound(
							PositionedSoundRecord.func_147673_a(new ResourceLocation(CursedSoundNames.PLAYER_STATIC))
						);
						HandlerClient.staticTicks = 5;
					} else {
						DigammaCrater.sendForceSchizoToServer();
					}
				}
			}
		};

		LeafiaGeneralLocal.acidicRainPredicate = new Predicate<BiomeGenBase>() {
			@Override
			public boolean test(BiomeGenBase biome) {
				return biome instanceof HasAcidicRain;
			}
		};

		LeafiaGeneralLocal.acidRainParticleSpawner = new AcidRainParticleSpawner() {
			@Override
			public void spawn(World world, double x, double y, double z, float scale) {
				Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleCloudSmall(world, x, y, z, scale));
			}
		};

		AddonRainRender.digammaBiomePredicate = new Predicate<BiomeGenBase>() {
			@Override
			public boolean test(BiomeGenBase biome) {
				return DigammaCrater.isDigammaBiome(biome);
			}
		};

		AddonRainRender.bloodRainParticleFactory = new BloodRainParticleFactory() {
			@Override
			public void spawn(World world, double x, double y, double z) {
				Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleRainBlood(world, x, y, z));
			}
		};

		Digamma.isDigammaBiome = new Predicate<BiomeGenBase>() {
			@Override
			public boolean test(BiomeGenBase biome) {
				return DigammaCrater.isDigammaBiome(biome);
			}
		};

		HandlerClient.biomeFogProvider = new BiomeFogProvider() {
			private AddonBiome resolveFogBiome(BiomeGenBase biome) {
				if (CursedConfig.schizoMode && !(biome instanceof DigammaCrater) && AddonBiomes.digamma != null) {
					return AddonBiomes.digamma;
				}
				return biome instanceof AddonBiome ? (AddonBiome) biome : null;
			}

			@Override
			public float getFogDensity(BiomeGenBase biome, float defaultDensity) {
				AddonBiome resolved = resolveFogBiome(biome);
				return resolved != null ? resolved.getFogDensity(defaultDensity) : defaultDensity;
			}

			@Override
			public float getFogStart(BiomeGenBase biome, float defaultStart) {
				AddonBiome resolved = resolveFogBiome(biome);
				return resolved != null ? resolved.getFogStart(defaultStart) : defaultStart;
			}

			@Override
			public float getFogEnd(BiomeGenBase biome, float defaultEnd) {
				AddonBiome resolved = resolveFogBiome(biome);
				return resolved != null ? resolved.getFogEnd(defaultEnd) : defaultEnd;
			}

			@Override
			public int getFogColor(BiomeGenBase biome) {
				AddonBiome resolved = resolveFogBiome(biome);
				return resolved != null ? resolved.getFogColor() : 0xFF000000;
			}
		};

		EarlyMixinHooks.Client.registerRenderEntitiesHandler(new EarlyMixinHooks.Client.RenderEntitiesHandler() {
			@Override
			public void onRenderEntities(RenderGlobal renderGlobal, EntityLivingBase renderViewEntity, ICamera camera, float partialTicks) {
				int pass = MinecraftForgeClient.getRenderPass();
				for (int i = 0; i < DigammaCrater.NULL_LIST.size(); ++i) {
					NullEntity nullEntity = DigammaCrater.NULL_LIST.get(i);
					if (nullEntity != null && !nullEntity.isDead && nullEntity.shouldRenderInPass(pass)) {
						RenderManager.instance.renderEntityStatic(nullEntity, partialTicks, true);
					}
				}
			}
		});

		Unsorted.WORLD_UNLOAD_HOOKS.add(new Consumer<World>() {
			@Override
			public void accept(World world) {
				DigammaCrater.NULL_LIST.clear();
				nullCounter = 0;
				prevStaticTicks = 0;
			}
		});

		HandlerClient.CLIENT_TICK_HOOKS.add(new Runnable() {
			@Override
			public void run() {
				Minecraft mc = Minecraft.getMinecraft();
				World world = mc.theWorld;
				EntityPlayer player = mc.thePlayer;
				if (world == null || player == null) {
					prevStaticTicks = HandlerClient.staticTicks;
					return;
				}

				if ((!mc.isGamePaused() || !mc.isSingleplayer()) && prevStaticTicks > 0 && HandlerClient.staticTicks == 0) {
					CursedConfig.schizoMode = true;
					mc.getSoundHandler().playSound(
						PositionedSoundRecord.func_147674_a(new ResourceLocation(CursedSoundNames.DIGAMMA_RECORD), 0.7F)
					);
				}
				prevStaticTicks = HandlerClient.staticTicks;

				if (!mc.isGamePaused()) {
					BiomeGenBase playerBiome = world.getBiomeGenForCoords(
						MathHelper.floor_double(player.posX),
						MathHelper.floor_double(player.posZ)
					);
					if (!player.capabilities.isCreativeMode
						&& DigammaCrater.isDigammaBiome(playerBiome)
						&& player.getHealth() > 6.0F
						&& world.rand.nextInt(30000) == 0
						&& mc.gameSettings.thirdPersonView == 0) {
						DigammaCrater.sendBackstabToServer();
					}
				}

				for (int i = 0; i < DigammaCrater.NULL_LIST.size(); ++i) {
					NullEntity nullEntity = DigammaCrater.NULL_LIST.get(i);
					if (nullEntity == null || nullEntity.isDead) {
						DigammaCrater.NULL_LIST.remove(i--);
						continue;
					}
					nullEntity.onUpdate();
					if (nullEntity.isDead) {
						DigammaCrater.NULL_LIST.remove(i--);
					}
				}

				if (nullCounter < 20 && !mc.isGamePaused()) {
					BiomeGenBase playerBiome = world.getBiomeGenForCoords(
						MathHelper.floor_double(player.posX),
						MathHelper.floor_double(player.posZ)
					);
					if (DigammaCrater.isDigammaBiome(playerBiome)) {
						double r = 60.0D + world.rand.nextDouble() * 80.0D;
						double theta = world.rand.nextDouble() * 2.0D * Math.PI;
						int sx = MathHelper.floor_double(player.posX + Math.cos(theta) * r);
						int sz = MathHelper.floor_double(player.posZ + Math.sin(theta) * r);
						int sy = world.getTopSolidOrLiquidBlock(sx, sz);
						if (sy > 0 && world.getBlock(sx, sy - 1, sz).getMaterial().isSolid()) {
							if (DigammaCrater.isDigammaBiome(world.getBiomeGenForCoords(sx, sz))) {
								NullEntity entity = new NullEntity(world);
								entity.setPosition(sx + 0.5D, sy, sz + 0.5D);
								DigammaCrater.NULL_LIST.add(entity);
							}
						}
					}
				}
				nullCounter = 0;
			}
		});
	}
}
