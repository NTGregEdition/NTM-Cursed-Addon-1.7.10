package com.ntmcursed.mixin.controlpanel;

import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.RBMKControllableHelper;
import com.ntmcursed.controlpanel.types.DataValue;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

@Mixin(value = TileEntityRBMKBase.class, remap = false)
public abstract class MixinTileEntityRBMKBase extends TileEntity implements IControllable {

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdate(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
		}
	}

	@Override
	public List<String> getInEvents() {
		return RBMKControllableHelper.getInEvents((TileEntityRBMKBase) (Object) this);
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		return RBMKControllableHelper.getQueryData((TileEntityRBMKBase) (Object) this);
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		RBMKControllableHelper.receiveEvent((TileEntityRBMKBase) (Object) this, from, e);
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
