package com.ntmcursed.controlpanel;

import com.hbm.main.MainRegistry;
import com.hbm.util.BufferUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.types.DataValue;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.List;

public class ControlPanelUpdatePacket implements IMessage {

	private int x, y, z;
	private List<VarUpdate> updates;
	private NBTTagCompound fullNbt;
	private VarUpdate[] receivedUpdates;
	private boolean isFullNbt;

	public ControlPanelUpdatePacket() {
	}

	public ControlPanelUpdatePacket(BlockPos pos, List<VarUpdate> toUpdate) {
		this.x = pos.getX();
		this.y = pos.getY();
		this.z = pos.getZ();
		this.updates = toUpdate;
	}

	public ControlPanelUpdatePacket(BlockPos pos, NBTTagCompound tag) {
		this.x = pos.getX();
		this.y = pos.getY();
		this.z = pos.getZ();
		this.fullNbt = tag;
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(x);
		buf.writeInt(y);
		buf.writeInt(z);
		if (updates == null) {
			buf.writeInt(-1);
			BufferUtil.writeNBT(buf, fullNbt != null ? fullNbt : new NBTTagCompound());
		} else {
			buf.writeInt(updates.size());
			for (VarUpdate u : updates) {
				if (u != null) {
					buf.writeInt(u.varListIdx);
					ByteBufUtils.writeUTF8String(buf, u.varName != null ? u.varName : "");
				} else {
					buf.writeInt(0);
					ByteBufUtils.writeUTF8String(buf, "");
				}
			}

			NBTTagCompound tag = new NBTTagCompound();
			int i = 0;
			for (VarUpdate u : updates) {
				if (u != null && u.data != null) {
					tag.setTag(String.valueOf(i), u.data.writeToNBT());
				}
				i++;
			}
			BufferUtil.writeNBT(buf, tag);
		}
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		this.x = buf.readInt();
		this.y = buf.readInt();
		this.z = buf.readInt();
		int size = buf.readInt();
		if (size == -1) {
			this.isFullNbt = true;
			this.fullNbt = BufferUtil.readNBT(buf);
		} else {
			this.isFullNbt = false;
			if (size < 0) size = 0;
			this.receivedUpdates = new VarUpdate[size];
			for (int i = 0; i < size; i++) {
				int idx = buf.readInt();
				String name = ByteBufUtils.readUTF8String(buf);
				receivedUpdates[i] = new VarUpdate(idx, name, null);
			}
			NBTTagCompound dataTag = BufferUtil.readNBT(buf);
			if (dataTag != null) {
				for (int i = 0; i < size; i++) {
					String key = String.valueOf(i);
					if (dataTag.hasKey(key)) {
						receivedUpdates[i].data = DataValue.newFromNBT(dataTag.getTag(key));
					}
				}
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public void applyOnClient(World world) {
		if (world == null) return;
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TileEntityControlPanel)) return;

		ControlPanel control = ((TileEntityControlPanel) te).panel;
		if (isFullNbt) {
			try {
				if (fullNbt != null) {
					control.readFromNBT(fullNbt);
					((TileEntityControlPanel) te).updateTransform();
				}
			} catch (Exception e) {
				MainRegistry.logger.catching(e);
			}
		} else if (receivedUpdates != null) {
			for (VarUpdate u : receivedUpdates) {
				if (u == null || u.varName == null) continue;
				if (u.varListIdx == -1) {
					if (u.data == null) {
						control.globalVars.remove(u.varName);
					} else {
						control.globalVars.put(u.varName, u.data);
					}
				} else if (u.varListIdx >= 0 && u.varListIdx < control.controls.size()) {
					if (u.data == null) {
						control.controls.get(u.varListIdx).vars.remove(u.varName);
					} else {
						control.controls.get(u.varListIdx).vars.put(u.varName, u.data);
					}
				}
			}
		}
	}

	public static class Handler implements IMessageHandler<ControlPanelUpdatePacket, IMessage> {
		@Override
		public IMessage onMessage(ControlPanelUpdatePacket m, MessageContext ctx) {
			CursedAddon.proxy.handleControlPanelUpdate(m);
			return null;
		}
	}

	public static class VarUpdate {
		final int varListIdx;
		final String varName;
		public DataValue data;

		public VarUpdate(int varListIdx, String varName, DataValue data) {
			this.varListIdx = varListIdx;
			this.varName = varName;
			this.data = data;
		}
	}
}
