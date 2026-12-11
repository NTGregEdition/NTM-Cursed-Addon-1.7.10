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

import com.hbm.tileentity.machine.TileEntityHeaterElectric;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@Mixin(value = TileEntityHeaterElectric.class, remap = false)
public abstract class MixinTileEntityHeaterElectric extends TileEntity implements IControllable {

	@Shadow public int heatEnergy;
	@Shadow protected int setting;

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdate(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
		}
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("heater_set");
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("heater_set".equals(e.name)) {
			DataValue v = e.vars.get("heatPerTick");
			if(v != null) {
				setting = MathHelper.clamp_int((int) Math.ceil(v.getNumber() / 100.0F), 0, 10);
				markDirty();
			}
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("heat", new DataValueFloat(heatEnergy));
		map.put("maxHeat", new DataValueFloat(Integer.MAX_VALUE));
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
