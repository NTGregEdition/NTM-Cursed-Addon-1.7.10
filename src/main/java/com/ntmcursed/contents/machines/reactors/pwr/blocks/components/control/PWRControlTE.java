package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRAssignableEntity;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.LeafiaDebug.Tracker;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.sound.LCEAudioWrapper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PWRControlTE extends PWRAssignableEntity implements IControllable {
	public static final String defaultName = "00.Unsorted";

	public int height = 1;
	public double position = 0;
	public String name = defaultName;
	LCEAudioWrapper sound = null;

	public double speed = -1;
	public double targetPosition = 0;
	final List<Block> bluk = new ArrayList<Block>();
	boolean initialTick = true;

	int lastBBHeight = 0;
	AxisAlignedBB bb = null;

	public PWRControlTE() {
		super();
	}

	public void updateHeight() {
		if (!this.isInvalid() && worldObj != null && worldObj.blockExists(xCoord, yCoord, zCoord)) {
			Chunk chunk = worldObj.getChunkFromBlockCoords(xCoord, zCoord);
			int downY = yCoord - 1;
			height = 1;
			bluk.clear();
			while (downY >= 0) {
				Block downBlock = worldObj.getBlock(xCoord, downY, zCoord);
				bluk.add(downBlock);
				if (downBlock instanceof PWRControlBlock) {
					height++;
					if (worldObj.isRemote) {
						TileEntity entity = chunk.getTileEntityUnsafe(xCoord & 15, downY, zCoord & 15);
						if (entity instanceof PWRControlTE) {
							((PWRControlTE) entity).connectUpper();
						}
					}
				} else {
					break;
				}
				downY--;
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		if (lastBBHeight != height) {
			bb = null;
			lastBBHeight = height;
		}
		if (bb == null) {
			bb = AxisAlignedBB.getBoundingBox(
				xCoord,
				yCoord + 1 - height,
				zCoord,
				xCoord + 1,
				yCoord + 1,
				zCoord + 1
			);
		}
		return bb;
	}

	public void connectUpper() {
		if (!this.isInvalid() && worldObj != null && worldObj.blockExists(xCoord, yCoord, zCoord)) {
			if (yCoord + 1 < 256 && worldObj.getBlock(xCoord, yCoord + 1, zCoord) instanceof PWRControlBlock) {
				this.invalidate();
			}
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		if (compound.hasKey("rodP")) {
			position = compound.getDouble("rodP");
		}
		if (compound.hasKey("rodD")) {
			targetPosition = compound.getDouble("rodD");
		}
		if (compound.hasKey("name")) {
			name = compound.getString("name");
		}
		super.readFromNBT(compound);
	}

	public NBTTagCompound writeControlDateToNBT() {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setDouble("rodP", position);
		nbt.setDouble("rodD", targetPosition);
		nbt.setString("name", name);
		nbt.setInteger("x", xCoord);
		nbt.setInteger("y", yCoord);
		nbt.setInteger("z", zCoord);
		return nbt;
	}

	public void readControlDataFromNBT(NBTTagCompound nbt) {
		position = nbt.getDouble("rodP");
		targetPosition = nbt.getDouble("rodD");
		name = nbt.getString("name");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setDouble("rodP", position);
		compound.setDouble("rodD", targetPosition);
		compound.setString("name", name);
		super.writeToNBT(compound);
	}

	@Override
	public void invalidate() {
		if (sound != null) {
			sound.stopSound();
		}
		sound = null;
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		super.invalidate();
	}

	@Override
	public void validate() {
		super.validate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
		}
	}

	@Override
	public void onChunkUnload() {
		if (sound != null) {
			sound.stopSound();
		}
		sound = null;
		super.onChunkUnload();
	}

	@Override
	public void updateEntity() {
		if (initialTick) {
			initialTick = false;
			connectUpper();
			updateHeight();
		}
		super.updateEntity();
		if (speed <= 0) {
			Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
			if (block == Wave2PwrCoreRegistrar.PWR.control) {
				speed = 0.22 / 20;
			} else {
				speed = 0.1 / 20;
			}
		}
		if (worldObj.isRemote) {
			if (yCoord + 1 >= 256 || !(worldObj.getBlock(xCoord, yCoord + 1, zCoord) instanceof PWRControlBlock)) {
				if (sound != null) {
					if (targetPosition == position) {
						sound.stopSound();
						sound = null;
					}
				} else if (targetPosition != position && Wave2PwrCoreRegistrar.clientBridge != null) {
					sound = Wave2PwrCoreRegistrar.clientBridge.createControlAudioLoop(
						worldObj, xCoord + 0.5F, yCoord + 0.5F, zCoord + 0.5F
					);
					if (sound != null) {
						sound.startSound();
					}
				}
			}
		} else {
			Tracker._startProfile(this, "update");
			if (targetPosition != position) {
				if (Math.abs(targetPosition - position) < speed / height) {
					position = targetPosition;
				} else {
					position += Math.signum(targetPosition - position) * speed / height;
				}
				syncLocals();
				this.markDirty();
			}
			int offset = 1;
			for (Block block : bluk) {
				Tracker._tracePosition(this, new BlockPos(xCoord, yCoord - offset, zCoord), block);
				offset++;
			}
			Tracker._endProfile(this);
		}
	}

	public LeafiaPacket generateSyncPacket() {
		return LeafiaPacket._start(this).__write(0, position).__write(1, targetPosition);
	}

	public void syncLocals() {
		generateSyncPacket().__sendToAffectedClients();
	}

	@Override
	public String getPacketIdentifier() {
		return "PWR_CTRL";
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case 0:
				if (value instanceof Double) position = (Double) value;
				break;
			case 1:
				if (value instanceof Double) targetPosition = (Double) value;
				break;
			case 2:
				if (value instanceof String) name = (String) value;
				break;
		}
		super.onReceivePacketLocal(key, value);
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket packet = generateSyncPacket().__write(!name.equals(defaultName) ? 2 : -1, name);
		addDataToPacket(packet);
		packet.__sendToClient(plr);
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(xCoord, yCoord, zCoord);
	}

	@Override
	public World getControlWorld() {
		return worldObj;
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if ("pwr_ctrl_set_level".equals(e.name) && e.vars.containsKey("level")) {
			targetPosition = MathHelper.clamp_double(e.vars.get("level").getNumber() / 100d, 0, 1);
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("level", new DataValueFloat((float) (position * 100)));
		return map;
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("pwr_ctrl_set_level");
	}
}
