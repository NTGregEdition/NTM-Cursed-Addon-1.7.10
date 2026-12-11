package com.ntmcursed.mixin.controlpanel;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.blocks.network.FluidPump.TileEntityFluidPump;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;

import api.hbm.energymk2.IEnergyReceiverMK2.ConnectionPriority;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@Mixin(value = TileEntityFluidPump.class, remap = false)
public abstract class MixinTileEntityFluidPump extends TileEntity implements IControllable {

	@Shadow public int bufferSize;
	@Shadow public FluidTank[] tank;
	@Shadow public ConnectionPriority priority;

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdate(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
		}
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("set_pump_buffer".equals(e.name)) {
			DataValue v = e.vars.get("size");
			if(v != null) {
				bufferSize = MathHelper.clamp_int(Math.round(v.getNumber()), 0, 10000);
				markDirty();
			}
		} else if("set_pump_pressure".equals(e.name)) {
			DataValue v = e.vars.get("pu");
			if(v != null && tank != null && tank.length > 0) {
				tank[0].withPressure(MathHelper.clamp_int(Math.round(v.getNumber()), 0, 5));
				markDirty();
			}
		} else if("set_pump_priority".equals(e.name)) {
			DataValue v = e.vars.get("priority");
			if(v != null) {
				ConnectionPriority[] vals = ConnectionPriority.values();
				priority = vals[MathHelper.clamp_int(Math.round(v.getNumber()), 0, vals.length - 1)];
				markDirty();
			}
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("fill", new DataValueFloat(tank != null && tank.length > 0 ? tank[0].getFill() : 0));
		return map;
	}

	@Override
	public List<String> getInEvents() {
		return Arrays.asList("set_pump_buffer", "set_pump_pressure", "set_pump_priority");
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
