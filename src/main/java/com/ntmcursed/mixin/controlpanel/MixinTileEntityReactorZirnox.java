package com.ntmcursed.mixin.controlpanel;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

@Mixin(value = TileEntityReactorZirnox.class, remap = false)
public abstract class MixinTileEntityReactorZirnox extends TileEntity implements IControllable {

	@Shadow public int heat;
	@Shadow public int pressure;
	@Shadow public boolean isOn;
	@Shadow public boolean redstonePowered;
	@Shadow public FluidTank water;
	@Shadow public FluidTank steam;
	@Shadow public FluidTank carbonDioxide;

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdate(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
		}
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("zirnox_ctrl_set_level");
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("zirnox_ctrl_set_level".equals(e.name) && !redstonePowered) {
			DataValue v = e.vars.get("level");
			if(v != null) {
				isOn = v.getNumber() > 0.0F;
				markDirty();
			}
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("temperature", new DataValueFloat((float) heat));
		map.put("pressure", new DataValueFloat((float) pressure));
		map.put("water", new DataValueFloat(water.getFill()));
		map.put("steam", new DataValueFloat(steam.getFill()));
		map.put("compression", new DataValueFloat(1.0F));
		map.put("co2", new DataValueFloat(carbonDioxide.getFill()));
		map.put("active", new DataValueFloat(isOn ? 1.0F : 0.0F));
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
