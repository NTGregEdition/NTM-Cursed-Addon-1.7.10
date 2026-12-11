package com.ntmcursed.mixin.controlpanel;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.machine.storage.TileEntityBarrel;
import com.hbm.tileentity.machine.storage.TileEntityMachineFluidTank;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@Mixin(value = TileEntityBarrel.class, remap = false)
public abstract class MixinTileEntityBarrel extends TileEntity implements IControllable {

	@Shadow public FluidTank tank;
	@Shadow public short mode;

	@Unique private short ntmcursed$lastBroadcastMode = -1;

	@Unique
	private boolean ntmcursed$isFluidTank() {
		return (Object) this instanceof TileEntityMachineFluidTank;
	}

	@Unique
	private void ntmcursed$broadcastTankMode() {
		if(this.worldObj != null && !this.worldObj.isRemote && ntmcursed$isFluidTank()) {
			ntmcursed$lastBroadcastMode = mode;
			ControlEventSystem.get(this.worldObj).broadcastToSubscribed(
					this,
					ControlEvent.newEvent("tank_set_mode").setVar("mode", new DataValueFloat(mode))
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
		if(this.worldObj != null && !this.worldObj.isRemote && ntmcursed$isFluidTank()) {
			if(ntmcursed$lastBroadcastMode == -1) {
				ntmcursed$lastBroadcastMode = mode;
			} else if(ntmcursed$lastBroadcastMode != mode) {
				ntmcursed$broadcastTankMode();
			}
		}
	}

	@Override
	public List<String> getInEvents() {
		return ntmcursed$isFluidTank()
				? Arrays.asList("tank_set_mode", "setIOMode")
				: Collections.singletonList("setIOMode");
	}

	@Override
	public List<String> getOutEvents() {
		return ntmcursed$isFluidTank()
				? Collections.singletonList("tank_set_mode")
				: Collections.emptyList();
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("setIOMode".equals(e.name)) {
			DataValue v = e.vars.get("mode");
			if(v != null) {
				mode = (short) MathHelper.clamp_int((int) v.getNumber(), 0, 3);
				markDirty();
				if(ntmcursed$isFluidTank()) {
					ntmcursed$broadcastTankMode();
				}
			}
		} else if("tank_set_mode".equals(e.name) && ntmcursed$isFluidTank()) {
			DataValue v = e.vars.get("mode");
			if(v != null) {
				mode = (short) Math.floorMod((int) v.getNumber(), TileEntityBarrel.modes);
				markDirty();
				ntmcursed$broadcastTankMode();
			}
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("fill", new DataValueFloat(tank.getFill()));
		map.put("maxFill", new DataValueFloat(tank.getMaxFill()));
		map.put("ioMode", new DataValueFloat(mode));
		if(ntmcursed$isFluidTank()) {
			if(tank.getTankType() != Fluids.NONE) {
				map.put("t0_fluidType", new DataValueString(tank.getTankType().getLocalizedName()));
			}
			map.put("t0_fluidAmount", new DataValueFloat(tank.getFill()));
			map.put("mode", new DataValueFloat(mode));
		}
		return map;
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
