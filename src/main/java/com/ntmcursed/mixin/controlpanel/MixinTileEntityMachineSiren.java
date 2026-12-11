package com.ntmcursed.mixin.controlpanel;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.items.machine.ItemCassette.SoundType;
import com.hbm.items.machine.ItemCassette.TrackType;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.TESirenPacket;
import com.hbm.tileentity.machine.TileEntityMachineSiren;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;

import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

@Mixin(value = TileEntityMachineSiren.class, remap = false)
public abstract class MixinTileEntityMachineSiren extends TileEntity implements IControllable {

	@Shadow public boolean lock;

	@Shadow public abstract TrackType getCurrentType();

	@Unique private boolean ntmcursed$ctrlActive = false;

	@Override
	public void invalidate() {
		super.invalidate();
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).removeControllable(this);
		}
	}

	@Override
	public void onChunkUnload() {
		super.onChunkUnload();
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).removeControllable(this);
		}
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, remap = false)
	private void ntmcursed$onUpdate(CallbackInfo ci) {
		if(this.worldObj == null || this.worldObj.isRemote) {
			return;
		}
		ControlEventSystem.get(this.worldObj).addControllable(this);
		if(!ntmcursed$ctrlActive) {
			return;
		}
		ci.cancel();

		TrackType currentType = getCurrentType();
		int id = Arrays.asList(TrackType.values()).indexOf(currentType);
		NetworkRegistry.TargetPoint point = new NetworkRegistry.TargetPoint(
				this.worldObj.provider.dimensionId,
				this.xCoord,
				this.yCoord,
				this.zCoord,
				1500.0D
		);

		if(currentType == TrackType.NULL) {
			PacketDispatcher.wrapper.sendToAllAround(new TESirenPacket(this.xCoord, this.yCoord, this.zCoord, id, false), point);
			return;
		}

		if(currentType.getType() == SoundType.LOOP) {
			PacketDispatcher.wrapper.sendToAllAround(new TESirenPacket(this.xCoord, this.yCoord, this.zCoord, id, true), point);
		} else if(!lock) {
			lock = true;
			PacketDispatcher.wrapper.sendToAllAround(new TESirenPacket(this.xCoord, this.yCoord, this.zCoord, id, false), point);
			PacketDispatcher.wrapper.sendToAllAround(new TESirenPacket(this.xCoord, this.yCoord, this.zCoord, id, true), point);
		}
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("siren_set_state".equals(e.name)) {
			DataValue v = e.vars.get("isOn");
			if(v != null) {
				ntmcursed$ctrlActive = v.getBoolean();
			}
		}
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("siren_set_state");
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(this.xCoord, this.yCoord, this.zCoord);
	}

	@Override
	public World getControlWorld() {
		return this.worldObj;
	}
}
