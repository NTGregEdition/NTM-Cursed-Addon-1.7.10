package com.ntmcursed.mixin.controlpanel;

import java.util.Collections;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.tileentity.TileEntityDoorGeneric;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

@Mixin(value = TileEntityDoorGeneric.class, remap = false)
public abstract class MixinTileEntityDoorGeneric extends TileEntity implements IControllable {

	@Shadow public byte state;

	@Shadow public abstract boolean tryToggle(int passcode);

	@Unique private byte ntmcursed$lastBroadcastState = -1;

	@Unique
	private void ntmcursed$syncDoorState() {
		if(this.worldObj == null || this.worldObj.isRemote) {
			return;
		}
		if(ntmcursed$lastBroadcastState == -1) {
			ntmcursed$lastBroadcastState = state;
			return;
		}
		if(state != ntmcursed$lastBroadcastState) {
			ntmcursed$lastBroadcastState = state;
			ControlEventSystem.get(this.worldObj).broadcastToSubscribed(
					this,
					ControlEvent.newEvent("door_open_state").setVar("state", new DataValueFloat(state))
			);
		}
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdateHead(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
		}
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("TAIL"), remap = false)
	private void ntmcursed$onUpdateTail(CallbackInfo ci) {
		ntmcursed$syncDoorState();
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("door_toggle".equals(e.name)) {
			int passcode = -1;
			DataValue pv = e.vars.get("passcode");
			if(pv != null) {
				passcode = (int) pv.getNumber();
			}
			tryToggle(passcode);
			ntmcursed$syncDoorState();
		}
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("door_toggle");
	}

	@Override
	public List<String> getOutEvents() {
		return Collections.singletonList("door_open_state");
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
