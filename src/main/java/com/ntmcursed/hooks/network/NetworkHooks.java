package com.ntmcursed.hooks.network;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.ItemCassette.TrackType;
import com.ntmcursed.sound.LCEAudioWrapper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.lang.reflect.Method;
import java.util.function.Consumer;

/**
 * Common-safe hook registry separating client-only GUI/sound logic and optional Computronics reflection
 * from network mixins.
 */
public final class NetworkHooks {

	public interface ISirenClientBridge {
		LCEAudioWrapper createSirenAudio(TileEntity te, TrackType type);
	}

	public static Consumer<FluidType> tankClickHook = null;
	public static ISirenClientBridge sirenClientBridge = null;

	private static boolean computronicsResolved = false;
	private static Class<?> audioReceiverClass = null;
	private static Method connectsAudioMethod = null;

	private NetworkHooks() {
	}

	public static void onTankInfoRendered(FluidType type) {
		if (tankClickHook != null && type != null) {
			tankClickHook.accept(type);
		}
	}

	public static LCEAudioWrapper createSirenAudio(TileEntity te, TrackType type) {
		if (sirenClientBridge != null) {
			return sirenClientBridge.createSirenAudio(te, type);
		}
		return new LCEAudioWrapper();
	}

	public static boolean isComputronicsAudioReceiver(World world, int x, int y, int z, ForgeDirection face) {
		if (!computronicsResolved) {
			computronicsResolved = true;
			try {
				audioReceiverClass = Class.forName("pl.asie.computronics.api.audio.IAudioReceiver");
				connectsAudioMethod = audioReceiverClass.getMethod("connectsAudio", ForgeDirection.class);
			} catch (Throwable ignored) {
				audioReceiverClass = null;
				connectsAudioMethod = null;
			}
		}
		if (audioReceiverClass == null || connectsAudioMethod == null || world == null) {
			return false;
		}
		TileEntity te = world.getTileEntity(x + face.offsetX, y + face.offsetY, z + face.offsetZ);
		if (audioReceiverClass.isInstance(te)) {
			try {
				Object result = connectsAudioMethod.invoke(te, face.getOpposite());
				return Boolean.TRUE.equals(result);
			} catch (Throwable ignored) {
			}
		}
		return false;
	}

	public static void dropInventoryItems(World world, int x, int y, int z, IInventory inv) {
		if (world == null || world.isRemote || inv == null) {
			return;
		}
		boolean dropped = false;
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack != null && stack.stackSize > 0) {
				float rx = world.rand.nextFloat() * 0.8F + 0.1F;
				float ry = world.rand.nextFloat() * 0.8F + 0.1F;
				float rz = world.rand.nextFloat() * 0.8F + 0.1F;
				EntityItem entityItem = new EntityItem(world, x + rx, y + ry, z + rz, stack.copy());
				entityItem.motionX = world.rand.nextGaussian() * 0.05D;
				entityItem.motionY = world.rand.nextGaussian() * 0.05D + 0.2D;
				entityItem.motionZ = world.rand.nextGaussian() * 0.05D;
				world.spawnEntityInWorld(entityItem);
				inv.setInventorySlotContents(i, null);
				dropped = true;
			}
		}
		if (dropped) {
			inv.markDirty();
		}
	}
}
