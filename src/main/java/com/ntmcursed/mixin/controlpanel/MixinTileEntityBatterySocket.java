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

import com.hbm.tileentity.machine.storage.TileEntityBatteryBase;
import com.hbm.tileentity.machine.storage.TileEntityBatterySocket;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@Mixin(value = TileEntityBatterySocket.class, remap = false)
public abstract class MixinTileEntityBatterySocket extends TileEntityBatteryBase implements IControllable {

	protected MixinTileEntityBatterySocket(int slotCount) {
		super(slotCount);
	}

	@Shadow public abstract long getPower();
	@Shadow public abstract long getMaxPower();

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdate(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
		}
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("setIOMode");
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("setIOMode".equals(e.name)) {
			DataValue v = e.vars.get("mode");
			if(v != null) {
				redLow = (short) MathHelper.clamp_int((int) v.getNumber(), 0, 3);
				getRelevantMode(false);
				markDirty();
			}
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("charge", new DataValueFloat(getPower()));
		map.put("maxCharge", new DataValueFloat(getMaxPower()));
		map.put("ioMode", new DataValueFloat(getRelevantMode(true)));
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
