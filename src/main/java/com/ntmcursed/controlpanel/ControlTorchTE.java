package com.ntmcursed.controlpanel;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dfc.block.CursedBlocks;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ControlTorchTE extends TileEntity implements IControllable {

	boolean isOn;
	boolean loadedByWorld;
	private boolean loaded = false;

	public ControlTorchTE(boolean isOn) {
		this.isOn = isOn;
		this.loadedByWorld = false;
	}

	public ControlTorchTE() {
		this.isOn = false;
		this.loadedByWorld = true;
	}

	@Override
	public void updateEntity() {
		if (!loaded && worldObj != null) {
			loaded = true;
			if (loadedByWorld) {
				this.isOn = worldObj.getBlock(xCoord, yCoord, zCoord) == CursedBlocks.control_torch;
				this.loadedByWorld = false;
			}
			if (!worldObj.isRemote) {
				ControlEventSystem.get(worldObj).addControllable(this);
			}
		}
	}

	@Override
	public void invalidate() {
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		loaded = false;
		super.invalidate();
	}

	@Override
	public void onChunkUnload() {
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		loaded = false;
		super.onChunkUnload();
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("torch_set_state");
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("isOn", new DataValueFloat(isOn ? 1 : 0));
		return map;
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		if ("torch_set_state".equals(e.name)) {
			DataValue onVal = e.vars.get("isOn");
			boolean newState = onVal != null && onVal.getNumber() >= 1.0F;
			if (loadedByWorld) {
				isOn = worldObj.getBlock(xCoord, yCoord, zCoord) == CursedBlocks.control_torch;
				loadedByWorld = false;
			}
			if (newState != isOn) {
				int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
				Block target = newState ? CursedBlocks.control_torch : CursedBlocks.control_torch_unlit;
				worldObj.setBlock(xCoord, yCoord, zCoord, target, meta, 3);
			}
		}
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(xCoord, yCoord, zCoord);
	}

	@Override
	public World getControlWorld() {
		return worldObj;
	}
}
