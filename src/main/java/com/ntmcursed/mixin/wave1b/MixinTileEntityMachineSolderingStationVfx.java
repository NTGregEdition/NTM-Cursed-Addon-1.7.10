package com.ntmcursed.mixin.wave1b;

import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.machine.TileEntityMachineSolderingStation;
import com.ntmcursed.hooks.wave1b.Wave1BClientBridge;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.sound.LCEAudioWrapper;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityMachineSolderingStation.class, remap = false)
public abstract class MixinTileEntityMachineSolderingStationVfx extends TileEntityMachineBase {
	@Shadow
	public int progress;

	@Unique
	private LCEAudioWrapper leafia$client_sfx = null;

	@Unique
	private boolean leafia$client_looptimer = false;

	public MixinTileEntityMachineSolderingStationVfx(int scount) {
		super(scount);
	}

	@Redirect(
		method = {"updateEntity", "func_145845_h"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/handler/threading/PacketThreading;createAllAroundThreadedPacket(Lcpw/mods/fml/common/network/simpleimpl/IMessage;Lcpw/mods/fml/common/network/NetworkRegistry$TargetPoint;)V",
			remap = false
		),
		require = 1
	)
	private void leafia$removeOGParticles(IMessage message, TargetPoint target) {
		// Replaced with client-side Leafia soldering sparks
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("TAIL"))
	private void leafia$onUpdate(CallbackInfo ci) {
		if (worldObj.isRemote) {
			if (progress > 0 || leafia$client_looptimer) {
				if (leafia$client_sfx == null) {
					leafia$client_sfx = Wave1BClientBridge.INSTANCE.createStartStopLoop(
						worldObj,
						CursedSoundNames.CRAFTING_TECH1_PART,
						null,
						null,
						xCoord + 0.5F,
						yCoord + 0.5F,
						zCoord + 0.5F,
						1.0F,
						1.0F
					);
					leafia$client_sfx.startSound();
				}
				Wave1BClientBridge.INSTANCE.spawnSolderingParticles(worldObj, xCoord, yCoord, zCoord, getBlockMetadata());
			} else if (leafia$client_sfx != null) {
				leafia$client_sfx.stopSound();
				leafia$client_sfx = null;
			}
			leafia$client_looptimer = progress > 0;
		}
	}

	@Override
	public void invalidate() {
		if (leafia$client_sfx != null) {
			leafia$client_sfx.stopSound();
			leafia$client_sfx = null;
		}
		super.invalidate();
	}

	@Override
	public void onChunkUnload() {
		if (leafia$client_sfx != null) {
			leafia$client_sfx.stopSound();
			leafia$client_sfx = null;
		}
		super.onChunkUnload();
	}
}
