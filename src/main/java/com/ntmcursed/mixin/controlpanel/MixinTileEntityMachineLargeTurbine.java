package com.ntmcursed.mixin.controlpanel;

import java.util.HashMap;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.tileentity.machine.TileEntityMachineLargeTurbine;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

@Mixin(value = TileEntityMachineLargeTurbine.class, remap = false)
public abstract class MixinTileEntityMachineLargeTurbine extends TileEntity implements IControllable {

	@Shadow protected double[] info;

	@Unique private final long[] ntmcursed$generateds = new long[20];
	@Unique private int ntmcursed$generatedIndex = 0;

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdateHead(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
		}
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("TAIL"), remap = false)
	private void ntmcursed$onUpdateTail(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ntmcursed$generatedIndex = (ntmcursed$generatedIndex + 1) % 20;
			ntmcursed$generateds[ntmcursed$generatedIndex] = (info != null && info.length > 2) ? (long) info[2] : 0L;
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		float generated = 0;
		for(long gen : ntmcursed$generateds) {
			generated += gen;
		}
		map.put("generated", new DataValueFloat(generated / 20.0F));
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
