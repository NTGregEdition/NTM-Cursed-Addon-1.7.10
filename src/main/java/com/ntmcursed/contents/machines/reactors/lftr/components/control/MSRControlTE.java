package com.ntmcursed.contents.machines.reactors.lftr.components.control;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.lftr.components.element.MSRElementTE;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.LeafiaDebug.Tracker;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.init.Wave3LftrRegistrar;
import com.ntmcursed.llib.group.LeafiaSet;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** LFTR Control Rod tile entity adjusting fission restriction along its extension length. */
public class MSRControlTE extends TileEntity implements LeafiaPacketReceiver, IControllable {
	public double insertion = 0.0D;
	public double targetInsertion = 0.0D;
	public int length = 0;

	public static final double speed = 0.1D / 20.0D;
	private final LeafiaSet<MSRElementTE> TEs = new LeafiaSet<MSRElementTE>();

	@Override
	public String getPacketIdentifier() {
		return "LFTR_CTRL";
	}

	public ForgeDirection getDirection() {
		if (worldObj == null) {
			return ForgeDirection.NORTH;
		}
		int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
		if (meta >= 0 && meta < 6) {
			return ForgeDirection.getOrientation(meta);
		}
		return ForgeDirection.NORTH;
	}

	public int getExtensionLength(ForgeDirection facing) {
		Tracker._startProfile(this, "getExtensionLength");
		ForgeDirection opposite = facing.getOpposite();
		int px = xCoord + opposite.offsetX;
		int py = yCoord + opposite.offsetY;
		int pz = zCoord + opposite.offsetZ;
		int len = 0;
		while (py >= 0 && py < 256 && worldObj.blockExists(px, py, pz)) {
			Block b = worldObj.getBlock(px, py, pz);
			if (b == Wave3LftrRegistrar.extension) {
				int extMeta = worldObj.getBlockMetadata(px, py, pz);
				if (MSRControlExtension.matchesDirection(extMeta, opposite)) {
					px += opposite.offsetX;
					py += opposite.offsetY;
					pz += opposite.offsetZ;
					len++;
					continue;
				}
			}
			break;
		}
		Tracker._endProfile(this);
		return len;
	}

	private void clearTEs() {
		BlockPos self = new BlockPos(xCoord, yCoord, zCoord);
		for (MSRElementTE te : TEs) {
			if (te.control != null && te.control.equals(self)) {
				te.control = null;
				te.restriction = 0.0D;
			}
		}
		TEs.clear();
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			ForgeDirection direction = getDirection();
			length = getExtensionLength(direction);
			if (targetInsertion != insertion) {
				if (Math.abs(targetInsertion - insertion) < speed) {
					insertion = targetInsertion;
				} else {
					insertion += Math.signum(targetInsertion - insertion) * speed;
				}
				clearTEs();
				int actualLength = 0;
				BlockPos self = new BlockPos(xCoord, yCoord, zCoord);
				for (int i = 1; i <= length; i++) {
					TileEntity raw = worldObj.getTileEntity(
						xCoord + direction.offsetX * i,
						yCoord + direction.offsetY * i,
						zCoord + direction.offsetZ * i
					);
					if (raw instanceof MSRElementTE) {
						MSRElementTE te = (MSRElementTE) raw;
						if (te.control == null || te.control.equals(self)) {
							if (Math.ceil(insertion) >= i) {
								te.control = self;
								TEs.add(te);
								te.restriction = MathHelper.clamp_double(insertion - i + 1.0D, 0.0D, 1.0D);
							}
							actualLength++;
						} else {
							break;
						}
					}
				}
				if (insertion > actualLength) {
					insertion = actualLength;
				}
				this.markDirty();
			}
			LeafiaPacket._start(this)
				.__write((byte) 0, insertion)
				.__sendToAffectedClients();
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		insertion = compound.getDouble("rodI");
		targetInsertion = compound.getDouble("rodD");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setDouble("rodI", insertion);
		compound.setDouble("rodD", targetInsertion);
		super.writeToNBT(compound);
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0 && value instanceof Double) {
			insertion = (Double) value;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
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
	public void validate() {
		super.validate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
		}
	}

	@Override
	public void invalidate() {
		super.invalidate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if ("lftr_ctrl_set_level".equals(e.name)) {
			double position = MathHelper.clamp_double(e.vars.get("level").getNumber() / 100.0D, 0.0D, 1.0D);
			targetInsertion = length - position * length;
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		double position = length > 0 ? 1.0D - insertion / length : 0.0D;
		map.put("level", new DataValueFloat((float) (position * 100.0D)));
		return map;
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("lftr_ctrl_set_level");
	}
}
