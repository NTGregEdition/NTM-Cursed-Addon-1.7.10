package com.ntmcursed.mixin.network;

import com.hbm.items.machine.ItemCassette.SoundType;
import com.hbm.items.machine.ItemCassette.TrackType;
import com.hbm.tileentity.machine.TileEntityMachineSiren;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.hooks.network.NetworkHooks;
import com.ntmcursed.interfaces.network.ISirenSoundAccess;
import com.ntmcursed.sound.LCEAudioWrapper;
import cpw.mods.fml.common.Loader;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

/**
 * Adds Leafia custom distance-attenuation siren playback and Computronics speaker check to {@link TileEntityMachineSiren}
 * without colliding with {@link com.ntmcursed.mixin.controlpanel.MixinTileEntityMachineSiren}.
 */
@Mixin(value = TileEntityMachineSiren.class, priority = 1100, remap = false)
public abstract class MixinTileEntityMachineSirenExtra extends TileEntity implements ISidedInventory, ISirenSoundAccess, LeafiaPacketReceiver {

	@Shadow
	public boolean lock;

	@Shadow
	public abstract TrackType getCurrentType();

	@Unique
	private LCEAudioWrapper ntmcursed$audio = null;
	@Unique
	private int ntmcursed$playingType = 0;
	@Unique
	private boolean ntmcursed$playing = false;
	@Unique
	private boolean ntmcursed$computronics = false;
	@Unique
	private boolean ntmcursed$speakerMode = false;

	@Override
	public double affectionRange() {
		return 0.0D;
	}

	@Override
	public String getPacketIdentifier() {
		return "SIREN";
	}

	@Unique
	private void ntmcursed$applyTrack(int id) {
		if (ntmcursed$playingType != id) {
			TrackType track = TrackType.getEnum(id);
			if (ntmcursed$audio != null) {
				ntmcursed$audio.stopSound();
			}
			if (track == null || track == TrackType.NULL) {
				ntmcursed$audio = null;
				ntmcursed$playingType = 0;
			} else {
				ntmcursed$audio = NetworkHooks.createSirenAudio(this, track);
				ntmcursed$playingType = id;
			}
			ntmcursed$playing = false;
		}
	}

	@Unique
	private void ntmcursed$applyLooped(boolean looped) {
		if (ntmcursed$audio != null) {
			ntmcursed$audio.setLooped(looped);
		}
	}

	@Unique
	private void ntmcursed$applyActive(boolean active) {
		if (ntmcursed$audio != null) {
			if (active) {
				if (!ntmcursed$playing) {
					ntmcursed$audio.startSound();
				}
				ntmcursed$playing = true;
			} else {
				if (ntmcursed$playing) {
					ntmcursed$audio.stopSound();
				}
				ntmcursed$playing = false;
			}
		}
	}

	@Override
	public void ntmcursed$handleSirenPacket(int trackId, boolean looped, boolean active) {
		ntmcursed$applyTrack(trackId);
		ntmcursed$applyLooped(looped);
		ntmcursed$applyActive(active);
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case 0:
				ntmcursed$applyTrack((Integer) value);
				break;
			case 1:
				ntmcursed$applyLooped((Boolean) value);
				break;
			case 2:
				ntmcursed$applyActive((Boolean) value);
				break;
			default:
				break;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}

	@Override
	public boolean ntmcursed$speakerMode() {
		return ntmcursed$speakerMode;
	}

	@Unique
	private boolean ntmcursed$checkSpeakerMode() {
		for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
			if (NetworkHooks.isComputronicsAudioReceiver(worldObj, xCoord, yCoord, zCoord, face)) {
				NetworkHooks.dropInventoryItems(worldObj, xCoord, yCoord, zCoord, this);
				return true;
			}
		}
		return false;
	}

	@Inject(method = "<init>", at = @At("TAIL"), remap = false)
	private void ntmcursed$onInit(CallbackInfo ci) {
		ntmcursed$computronics = Loader.isModLoaded("computronics");
	}

	@Inject(method = {"isUseableByPlayer", "func_70300_a"}, at = @At("HEAD"), cancellable = true, remap = false)
	private void ntmcursed$onIsUseableByPlayer(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (ntmcursed$speakerMode) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, remap = false)
	private void ntmcursed$onUpdateExtra(CallbackInfo ci) {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		if (ntmcursed$computronics) {
			ntmcursed$speakerMode = ntmcursed$checkSpeakerMode();
		}

		TrackType currentType = getCurrentType();
		int id = Arrays.asList(TrackType.values()).indexOf(currentType);

		if (currentType == TrackType.NULL) {
			LeafiaPacket._start(this)
				.__write(0, id)
				.__write(2, Boolean.FALSE)
				.__sendToClients(8192.0D);
			ci.cancel();
			return;
		}

		boolean active = !ntmcursed$speakerMode && worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
		if (currentType.getType() == SoundType.LOOP) {
			LeafiaPacket._start(this)
				.__write(0, id)
				.__write(1, Boolean.TRUE)
				.__write(2, active)
				.__sendToClients(8192.0D);
		} else {
			if (!lock && active) {
				lock = true;
				LeafiaPacket._start(this)
					.__write(0, id)
					.__write(1, Boolean.FALSE)
					.__write(2, Boolean.TRUE)
					.__sendToClients(8192.0D);
			}
			if (lock && !active) {
				lock = false;
				LeafiaPacket._start(this)
					.__write(2, Boolean.FALSE)
					.__sendToClients(8192.0D);
			}
		}
		ci.cancel();
	}
}
