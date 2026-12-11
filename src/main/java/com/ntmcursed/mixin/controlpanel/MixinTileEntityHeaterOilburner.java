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

import com.hbm.tileentity.machine.TileEntityHeaterOilburner;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

@Mixin(value = TileEntityHeaterOilburner.class, remap = false)
public abstract class MixinTileEntityHeaterOilburner extends TileEntity implements IControllable {

	@Shadow public int heatEnergy;
	@Shadow public int maxHeatEnergy;
	@Shadow public boolean isOn;

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdate(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
		}
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("burner_set");
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("burner_set".equals(e.name)) {
			DataValue v = e.vars.get("isOn");
			if(v != null) {
				isOn = v.getBoolean();
				markDirty();
			}
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("heat", new DataValueFloat(heatEnergy));
		map.put("maxHeat", new DataValueFloat(maxHeatEnergy));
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
