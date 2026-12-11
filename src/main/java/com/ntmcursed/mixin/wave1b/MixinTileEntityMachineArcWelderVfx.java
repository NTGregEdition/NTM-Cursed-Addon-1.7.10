package com.ntmcursed.mixin.wave1b;

import com.hbm.lib.ModDamageSource;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.machine.TileEntityMachineArcWelder;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.hooks.wave1b.Wave1BClientBridge;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.sound.LCEAudioWrapper;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = TileEntityMachineArcWelder.class, remap = false)
public abstract class MixinTileEntityMachineArcWelderVfx extends TileEntityMachineBase {
	@Shadow
	public int progress;

	@Unique
	private LCEAudioWrapper leafia$client_sfx = null;

	@Unique
	private boolean leafia$client_looptimer = false;

	@Unique
	private boolean leafia$isWet = false;

	public MixinTileEntityMachineArcWelderVfx(int scount) {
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
		// Replaced with client-side Leafia arc welder particles
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("TAIL"))
	private void leafia$onUpdate(CallbackInfo ci) {
		if (!worldObj.isRemote) {
			if (worldObj.getTotalWorldTime() % 50L == 0L) {
				leafia$isWet = false;
				if (worldObj.canLightningStrikeAt(xCoord, yCoord + 2, zCoord)) {
					leafia$isWet = true;
				}
				for (int xo = -2; xo <= 2 && !leafia$isWet; xo++) {
					for (int yo = 0; yo <= 2 && !leafia$isWet; yo++) {
						for (int zo = -2; zo <= 2; zo++) {
							if (worldObj.getBlock(xCoord + xo, yCoord + yo, zCoord + zo).getMaterial() == Material.water) {
								leafia$isWet = true;
								break;
							}
						}
					}
				}
			}
			if (progress > 0 && leafia$isWet) {
				double range = 2.0D;
				@SuppressWarnings("unchecked")
				List<Entity> list = worldObj.getEntitiesWithinAABBExcludingEntity(
					null,
					AxisAlignedBB.getBoundingBox(
						xCoord + 0.5D - range, yCoord + 0.5D - range, zCoord + 0.5D - range,
						xCoord + 0.5D + range, yCoord + 0.5D + range, zCoord + 0.5D + range
					)
				);
				for (Entity entity : list) {
					entity.attackEntityFrom(ModDamageSource.electricity, 4.0F);
				}
				if (worldObj.rand.nextInt(50) == 0) {
					LeafiaUtil.spreadFire(worldObj, xCoord, yCoord, zCoord, 2);
				}
			}
		} else {
			if (progress > 0 || leafia$client_looptimer) {
				if (leafia$client_sfx == null) {
					leafia$client_sfx = Wave1BClientBridge.INSTANCE.createStartStopLoop(
						worldObj,
						CursedSoundNames.ARC_WELDER,
						CursedSoundNames.ARC_WELDER_START,
						CursedSoundNames.ARC_WELDER_STOP,
						xCoord + 0.5F,
						yCoord + 0.5F,
						zCoord + 0.5F,
						1.4F,
						1.0F
					);
					leafia$client_sfx.startSound();
				}
				Wave1BClientBridge.INSTANCE.spawnArcWelderParticles(worldObj, xCoord, yCoord, zCoord, getBlockMetadata());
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
