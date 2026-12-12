package com.ntmcursed.mixin.controlpanel;

import java.util.Arrays;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.tileentity.turret.TileEntityTurretBaseNT;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.hooks.wave4.Wave4Hooks;
import com.ntmcursed.interfaces.wave4.IMixinTileEntityTurretBaseNT;

import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

@Mixin(value = TileEntityTurretBaseNT.class, remap = false)
public abstract class MixinTileEntityTurretBaseNT extends TileEntity implements IControllable, IMixinTileEntityTurretBaseNT {

	@Shadow public boolean isOn;
	@Shadow public boolean targetPlayers;
	@Shadow public boolean targetAnimals;
	@Shadow public boolean targetMobs;
	@Shadow public boolean targetMachines;

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdate(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
		}
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("turret_set_target".equals(e.name)) {
			DataValue players = e.vars.get("players");
			DataValue hostile = e.vars.get("hostile");
			DataValue passive = e.vars.get("passive");
			DataValue machines = e.vars.get("machines");
			if(players != null) this.targetPlayers = players.getBoolean();
			if(hostile != null) this.targetMobs = hostile.getBoolean();
			if(passive != null) this.targetAnimals = passive.getBoolean();
			if(machines != null) this.targetMachines = machines.getBoolean();
			markDirty();
		} else if("turret_switch".equals(e.name)) {
			DataValue on = e.vars.get("isOn");
			if(on != null) {
				this.isOn = on.getBoolean();
				markDirty();
			}
		}
	}

	@Override
	public List<String> getInEvents() {
		return Arrays.asList("turret_set_target", "turret_switch");
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(this.xCoord, this.yCoord, this.zCoord);
	}

	@Override
	public World getControlWorld() {
		return this.worldObj;
	}

	@Override
	public boolean leafia$detectFriendlyFire(Entity e) {
		return Wave4Hooks.detectTurretFriendlyFire((TileEntityTurretBaseNT) (Object) this, e);
	}
}
