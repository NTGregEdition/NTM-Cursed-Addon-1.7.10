package com.ntmcursed.init;

import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.ntmcursed.contents.bomb.chud.NukeChudRender;
import com.ntmcursed.contents.bomb.chud.NukeChudTE;
import com.ntmcursed.contents.effects.RenderNothing;
import com.ntmcursed.contents.effects.folkvangr.EntityNukeFolkvangr;
import com.ntmcursed.contents.effects.folkvangr.particles.ParticleFleijaAntischrabA;
import com.ntmcursed.contents.effects.folkvangr.particles.ParticleFleijaAntischrabB;
import com.ntmcursed.contents.effects.folkvangr.particles.ParticleFleijaCloud;
import com.ntmcursed.contents.effects.folkvangr.visual.LCERenderCloudFleija;
import com.ntmcursed.contents.effects.folkvangr.visual.LCERenderCloudRainbow;
import com.ntmcursed.contents.effects.nuke.NukeLCA;
import com.ntmcursed.contents.effects.torex.LCETorex;
import com.ntmcursed.contents.effects.torex.LCETorexRender;
import com.ntmcursed.hooks.bombs.FolkvangrHooks;
import com.ntmcursed.hooks.bombs.FolkvangrHooks.CloudState;
import com.ntmcursed.hooks.bombs.FolkvangrHooks.CloudStateProvider;
import com.ntmcursed.interfaces.bombs.IMixinEntityCloudFleija;
import com.ntmcursed.passive.AddonRainRender;
import com.ntmcursed.savedata.FalloutSavedData;
import com.ntmcursed.savedata.FalloutSavedData.FalloutData;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;

import java.util.function.Consumer;

@SideOnly(Side.CLIENT)
public final class Wave2BombsClient {
	private Wave2BombsClient() {
	}

	public static void init() {
		ClientRegistry.bindTileEntitySpecialRenderer(NukeChudTE.class, new NukeChudRender());
		Item nukeChudItem = Item.getItemFromBlock(Wave2BombsRegistrar.nuke_chud);
		if (nukeChudItem != null) {
			MinecraftForgeClient.registerItemRenderer(nukeChudItem, new NukeChudRender.NukeChudItemRender());
		}

		RenderingRegistry.registerEntityRenderingHandler(NukeLCA.class, new RenderNothing());
		RenderingRegistry.registerEntityRenderingHandler(EntityNukeFolkvangr.class, new RenderNothing());
		RenderingRegistry.registerEntityRenderingHandler(LCETorex.class, new LCETorexRender());
		RenderingRegistry.registerEntityRenderingHandler(EntityCloudFleija.class, new LCERenderCloudFleija());
		RenderingRegistry.registerEntityRenderingHandler(EntityCloudFleijaRainbow.class, new LCERenderCloudRainbow());

		LCETorex.initClientDebug();
		EntityNukeFolkvangr.FolkvangrVacuumPacket.initClient();

		FolkvangrHooks.clientInitHook = new Consumer<Entity>() {
			@Override
			public void accept(Entity entity) {
				spawnCloudRing(entity, 5.0D);
				spawnCloudRing(entity, 4.0D);
				spawnCloudRing(entity, 7.0D);
				spawnCloudRing(entity, 6.0D);
			}
		};

		FolkvangrHooks.clientUpdateHook = new Consumer<Entity>() {
			@Override
			public void accept(Entity entity) {
				if (!(entity instanceof IMixinEntityCloudFleija) || !(entity instanceof CloudStateProvider)) {
					return;
				}
				IMixinEntityCloudFleija cloud = (IMixinEntityCloudFleija) entity;
				CloudState state = ((CloudStateProvider) entity).leafia$getCloudState();
				DataWatcher dw = entity.getDataWatcher();
				if (dw.getWatchableObjectByte(FolkvangrHooks.DW_ANTISCHRAB) != 0) {
					state.isAntischrab = true;
				}
				state.tickrate = dw.getWatchableObjectFloat(FolkvangrHooks.DW_TICKRATE);
				state.remoteTicks += (int) state.tickrate;
				float getSc = dw.getWatchableObjectFloat(FolkvangrHooks.DW_SCALE);
				if (getSc > cloud.getScale()) {
					state.remoteTicks = 0;
				}
				cloud.setScale(getSc);

				if (entity.worldObj.rand.nextInt(16) == 0) {
					spawnCloudRing(entity, cloud.getScale() * 0.75D);
				}
				if (state.isAntischrab && state.didInitialEffects < 5) {
					state.didInitialEffects++;
					int angRand = entity.worldObj.rand.nextInt(360);
					for (int i = 0; i < 360; i += 5) {
						Minecraft.getMinecraft().effectRenderer.addEffect(
								new ParticleFleijaAntischrabA(entity.worldObj, entity.posX, entity.posY, entity.posZ, i + angRand)
						);
					}
				}
				if (state.isAntischrab && entity.ticksExisted == 5) {
					int addRand = entity.worldObj.rand.nextInt(360);
					for (int i = addRand; i < 360 + addRand; i += 10) {
						double rad = i / 180.0D * Math.PI;
						float cos = (float) Math.cos(rad);
						float sin = (float) Math.sin(rad);
						for (float i2 = 1.0F; i2 <= 6.0F; i2 += 0.5F) {
							Minecraft.getMinecraft().effectRenderer.addEffect(
									new ParticleFleijaAntischrabB(entity.worldObj, entity.posX, entity.posY, entity.posZ, cos * i2 * 1.414F, sin * i2 * 1.414F)
							);
						}
					}
				}
			}
		};

		AddonRainRender.falloutProvider = new AddonRainRender.FalloutProvider() {
			private FalloutData activeData = null;

			@Override
			public boolean hasFallout(World world, EntityLivingBase viewer) {
				FalloutSavedData saved = FalloutSavedData.forWorld(world);
				activeData = saved.getDensest(Vec3.createVectorHelper(viewer.posX, 0.0D, viewer.posZ));
				return activeData != null;
			}

			@Override
			public float getRawStrength() {
				return activeData == null ? 0.0F : (float) activeData.getDensity();
			}

			@Override
			public float getDistanceMultiplier(double x, double z) {
				if (activeData == null) return 0.0F;
				return (float) activeData.getDistanceMultiplier(Vec3.createVectorHelper(x, 0.0D, z));
			}
		};

		FMLCommonHandler.instance().bus().register(new ClientTickHandler());
	}

	private static void spawnCloudRing(Entity entity, double radius) {
		if (radius <= 0.0D || !(entity instanceof IMixinEntityCloudFleija)) {
			return;
		}
		IMixinEntityCloudFleija cloud = (IMixinEntityCloudFleija) entity;
		float yaw = entity.worldObj.rand.nextFloat() * 360.0F;
		float pitch = entity.worldObj.rand.nextFloat() * 120.0F - 60.0F;
		Vec3 particleDir = fromPitchYaw(pitch, yaw);
		Vec3 rightVector = fromPitchYaw(0.0F, yaw + 90.0F);
		double length = radius * 0.8D;
		double theta = 1.0D / (2.0D * radius * Math.PI);
		for (double offs = 0.0D; offs < length / theta; offs += 1.0D / theta) {
			double cos = Math.cos(theta * offs);
			double sin = Math.sin(theta * offs);
			Vec3 forward = Vec3.createVectorHelper(particleDir.xCoord * cos, particleDir.yCoord * cos, particleDir.zCoord * cos);
			Vec3 right = Vec3.createVectorHelper(rightVector.xCoord * sin, rightVector.yCoord * sin, rightVector.zCoord * sin);
			int limit = (offs == 0.0D) ? 1 : -1;
			for (int i = -1; i <= limit; i++) {
				Minecraft.getMinecraft().effectRenderer.addEffect(
						new ParticleFleijaCloud(entity.worldObj, forward, right, cloud)
				);
			}
		}
	}

	private static Vec3 fromPitchYaw(float pitch, float yaw) {
		float f = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
		float f1 = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
		float f2 = -MathHelper.cos(-pitch * 0.017453292F);
		float f3 = MathHelper.sin(-pitch * 0.017453292F);
		return Vec3.createVectorHelper(f1 * f2, f3, f * f2);
	}

	public static final class ClientTickHandler {
		@SubscribeEvent
		public void onClientTick(TickEvent.ClientTickEvent event) {
			if (event.phase == TickEvent.Phase.START) {
				EntityNukeFolkvangr.FolkvangrVacuumPacket.tickClient();
			}
		}
	}
}
