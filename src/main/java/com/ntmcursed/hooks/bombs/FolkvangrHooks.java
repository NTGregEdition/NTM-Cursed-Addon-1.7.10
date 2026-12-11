package com.ntmcursed.hooks.bombs;

import com.hbm.items.ModItems;
import com.ntmcursed.contents.effects.folkvangr.EntityNukeFolkvangr;
import com.ntmcursed.interfaces.bombs.IMixinEntityCloudFleija;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

import java.util.List;
import java.util.function.Consumer;

public final class FolkvangrHooks {
	public static final int DW_SCALE = 17;
	public static final int DW_TICKRATE = 18;
	public static final int DW_ANTISCHRAB = 19;
	public static final int DW_FINISHED = 20;

	public static Consumer<Entity> clientInitHook = null;
	public static Consumer<Entity> clientUpdateHook = null;

	public interface CloudStateProvider {
		CloudState leafia$getCloudState();
	}

	public static class CloudState {
		public float tickrate = 1.0F;
		public float tickrate1 = 1.0F;
		public float tickrate2 = 1.0F;
		public EntityNukeFolkvangr bound = null;
		public boolean isAntischrab = false;
		public int remoteTicks = 0;
		public int lastMillis = -1;
		public int didInitialEffects = 0;
		public int finishTimer = 0;
	}

	private FolkvangrHooks() {
	}

	public static void onEntityInit(Entity entity, CloudState state) {
		DataWatcher dw = entity.getDataWatcher();
		dw.addObject(DW_SCALE, Float.valueOf(0.0F));
		dw.addObject(DW_TICKRATE, Float.valueOf(1.0F));
		dw.addObject(DW_ANTISCHRAB, Byte.valueOf((byte) (state.isAntischrab ? 1 : 0)));
		dw.addObject(DW_FINISHED, Byte.valueOf((byte) 0));
		if (entity.worldObj != null && entity.worldObj.isRemote && clientInitHook != null) {
			clientInitHook.accept(entity);
		}
	}

	@SuppressWarnings("unchecked")
	public static void tryBindAuto(Entity entity, IMixinEntityCloudFleija cloud, CloudState state) {
		World world = entity.worldObj;
		if (world == null) return;
		for (EntityNukeFolkvangr folkvangr : EntityNukeFolkvangr.awaitingBind) {
			for (EntityPlayer player : (List<EntityPlayer>) world.playerEntities) {
				ItemStack held = player.getHeldItem();
				if (held != null && held.getItem() == ModItems.wand_d) {
					double dist = folkvangr.getDistance(entity.posX, entity.posY, entity.posZ);
					ChatComponentText msg = new ChatComponentText("Distance " + dist);
					msg.getChatStyle().setColor(EnumChatFormatting.YELLOW);
					player.addChatMessage(msg);
				}
			}
			if (folkvangr.getDistanceSq(entity.posX, entity.posY, entity.posZ) <= 2.25D) {
				for (EntityPlayer player : (List<EntityPlayer>) world.playerEntities) {
					ItemStack held = player.getHeldItem();
					if (held != null && held.getItem() == ModItems.wand_d) {
						ChatComponentText msg = new ChatComponentText("Bound");
						msg.getChatStyle().setColor(EnumChatFormatting.YELLOW);
						player.addChatMessage(msg);
					}
				}
				folkvangr.cloudBound = cloud;
				EntityNukeFolkvangr.awaitingBind.remove(folkvangr);
				state.bound = folkvangr;
				break;
			}
		}
	}

	public static float onCloudUpdate(Entity entity, IMixinEntityCloudFleija cloud, CloudState state, float currentScale, int maxAge, boolean isRainbow) {
		World world = entity.worldObj;
		if (world.isRemote) {
			if (clientUpdateHook != null) {
				clientUpdateHook.accept(entity);
			}
			return cloud.getScale();
		}

		if (!entity.isDead && state.bound == null) {
			tryBindAuto(entity, cloud, state);
		}

		DataWatcher dw = entity.getDataWatcher();
		if (currentScale >= maxAge) {
			if (dw.getWatchableObjectByte(DW_FINISHED) == 0) {
				dw.updateObject(DW_FINISHED, Byte.valueOf((byte) 1));
			}
			state.finishTimer++;
			if (state.finishTimer > (int) Math.ceil(10.0D + Math.pow(maxAge, 0.5D)) + 10) {
				entity.setDead();
			}
		} else {
			if (isRainbow) {
				world.spawnEntityInWorld(new EntityLightningBolt(world, entity.posX, entity.posY + 200.0D, entity.posZ));
			} else {
				world.lastLightningBolt = 2;
			}
		}

		float nextScale;
		if (state.bound == null) {
			nextScale = currentScale + 1.0F;
		} else {
			nextScale = (float) (currentScale + EntityNukeFolkvangr.getPreferredSpeedMultiplier((short) Math.ceil(currentScale / 16.0F)));
		}
		dw.updateObject(DW_SCALE, Float.valueOf(nextScale));

		int millis = (int) Math.floorMod(System.currentTimeMillis(), 10000L);
		if (state.lastMillis >= 0) {
			int elapsed = Math.floorMod(millis - state.lastMillis, 10000);
			if (elapsed > 0) {
				state.tickrate2 = state.tickrate1;
				state.tickrate1 = state.tickrate;
				state.tickrate = 50.0F / elapsed;
				dw.updateObject(DW_TICKRATE, Float.valueOf((state.tickrate + state.tickrate1 + state.tickrate2) / 3.0F));
			}
		}
		state.lastMillis = millis;
		return nextScale;
	}
}
