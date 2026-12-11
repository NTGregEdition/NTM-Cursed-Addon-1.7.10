package com.ntmcursed.mixin.controlpanel;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.tileentity.machine.rbmk.TileEntityCraneConsole;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

@Mixin(value = TileEntityCraneConsole.class, remap = false)
public abstract class MixinTileEntityCraneConsole extends TileEntity implements IControllable {

	@Shadow public boolean setUpCrane;
	@Shadow public double tiltFront;
	@Shadow public double tiltLeft;
	@Shadow public double posFront;
	@Shadow public double posLeft;
	@Shadow private boolean goesDown;

	@Shadow public abstract boolean isCraneLoading();

	@Unique private boolean ntmcursed$prevGoesDown = false;
	@Unique private double ntmcursed$prevPosFront = 0.0D;
	@Unique private double ntmcursed$prevPosLeft = 0.0D;

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), remap = false)
	private void ntmcursed$onUpdateHead(CallbackInfo ci) {
		if(this.worldObj != null && !this.worldObj.isRemote) {
			ControlEventSystem.get(this.worldObj).addControllable(this);
			ntmcursed$prevGoesDown = goesDown;
			ntmcursed$prevPosFront = posFront;
			ntmcursed$prevPosLeft = posLeft;
		}
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("TAIL"), remap = false)
	private void ntmcursed$onUpdateTail(CallbackInfo ci) {
		if(this.worldObj == null || this.worldObj.isRemote) {
			return;
		}
		if(ntmcursed$prevGoesDown && !goesDown) {
			ControlEventSystem.get(this.worldObj).broadcastToSubscribed(this, ControlEvent.newEvent("rbmk_crane_load"));
		}
		if(posFront != ntmcursed$prevPosFront || posLeft != ntmcursed$prevPosLeft) {
			ControlEventSystem.get(this.worldObj).broadcastToSubscribed(
					this,
					ControlEvent.newEvent("rbmk_crane_move")
							.setVar("up", new DataValueFloat(posFront > ntmcursed$prevPosFront))
							.setVar("down", new DataValueFloat(posFront < ntmcursed$prevPosFront))
							.setVar("left", new DataValueFloat(posLeft > ntmcursed$prevPosLeft))
							.setVar("right", new DataValueFloat(posLeft < ntmcursed$prevPosLeft))
			);
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> data = new HashMap<String, DataValue>();
		if(setUpCrane) {
			data.put("posX", new DataValueFloat((float) -posLeft));
			data.put("posY", new DataValueFloat((float) posFront));
		}
		return data;
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("rbmk_crane_move".equals(e.name)) {
			if(!setUpCrane || isCraneLoading()) {
				return;
			}
			DataValue upVal = e.vars.get("up");
			DataValue downVal = e.vars.get("down");
			DataValue leftVal = e.vars.get("left");
			DataValue rightVal = e.vars.get("right");
			boolean up = upVal != null && upVal.getBoolean();
			boolean down = downVal != null && downVal.getBoolean();
			boolean left = leftVal != null && leftVal.getBoolean();
			boolean right = rightVal != null && rightVal.getBoolean();

			boolean movedFront = false;
			if(up && !down) {
				tiltFront = 30.0D;
				posFront += 0.05D;
				movedFront = true;
			} else if(down && !up) {
				tiltFront = -30.0D;
				posFront -= 0.05D;
				movedFront = true;
			}

			boolean movedLeft = false;
			if(left && !right) {
				tiltLeft = 30.0D;
				posLeft += 0.05D;
				movedLeft = true;
			} else if(right && !left) {
				tiltLeft = -30.0D;
				posLeft -= 0.05D;
				movedLeft = true;
			}

			if((movedFront || movedLeft) && this.worldObj != null && !this.worldObj.isRemote) {
				ControlEventSystem.get(this.worldObj).broadcastToSubscribed(
						this,
						ControlEvent.newEvent("rbmk_crane_move")
								.setVar("up", new DataValueFloat(up && !down))
								.setVar("down", new DataValueFloat(down && !up))
								.setVar("left", new DataValueFloat(left && !right))
								.setVar("right", new DataValueFloat(right && !left))
				);
			}
		} else if("rbmk_crane_load".equals(e.name)) {
			if(setUpCrane && !isCraneLoading()) {
				goesDown = true;
			}
		}
	}

	@Override
	public List<String> getInEvents() {
		return Arrays.asList("rbmk_crane_move", "rbmk_crane_load");
	}

	@Override
	public List<String> getOutEvents() {
		return Arrays.asList("rbmk_crane_move", "rbmk_crane_load");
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
