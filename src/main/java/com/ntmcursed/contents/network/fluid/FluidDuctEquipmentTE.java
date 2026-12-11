package com.ntmcursed.contents.network.fluid;

import api.hbm.fluidmk2.FluidNode;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.lib.Library;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

/** Base TileEntity for inline pipe equipment (gauges, valves). Stores placement axis and syncs via NBT + {@link LeafiaPacket}. */
public abstract class FluidDuctEquipmentTE extends TileEntityPipeBaseNT implements LeafiaPacketReceiver {

	public ForgeDirection direction = ForgeDirection.NORTH;
	public boolean vertical = false;
	public int face = 0;

	public ForgeDirection getAxisDirection() {
		if (vertical) {
			return ForgeDirection.UP;
		}
		if (direction == ForgeDirection.EAST || direction == ForgeDirection.WEST) {
			return ForgeDirection.SOUTH;
		}
		return ForgeDirection.EAST;
	}

	@Override
	public boolean canConnect(FluidType type, ForgeDirection dir) {
		ForgeDirection axis = getAxisDirection();
		if (dir != axis && dir != axis.getOpposite()) {
			return false;
		}
		return super.canConnect(type, dir);
	}

	@Override
	public FluidNode createNode(FluidType type) {
		ForgeDirection axis = getAxisDirection();
		ForgeDirection opp = axis.getOpposite();
		return new FluidNode(type.getNetworkProvider(), new BlockPos(xCoord, yCoord, zCoord)).setConnections(
				new DirPos(xCoord + axis.offsetX, yCoord + axis.offsetY, zCoord + axis.offsetZ, axis),
				new DirPos(xCoord + opp.offsetX, yCoord + opp.offsetY, zCoord + opp.offsetZ, opp)
		);
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case 29:
				int ord = ((Integer) value).intValue();
				if (ord >= 2 && ord <= 5) {
					direction = ForgeDirection.getOrientation(ord);
				}
				break;
			case 30:
				vertical = ((Boolean) value).booleanValue();
				break;
			case 31:
				face = ((Integer) value).intValue();
				break;
			default:
				break;
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		int ord = compound.getInteger("direction");
		if (ord >= 2 && ord <= 5) {
			direction = ForgeDirection.getOrientation(ord);
		} else {
			// Fallback if 1.12 horizontal index 0..3 (S, W, N, E) was ever written
			switch (ord & 3) {
				case 0:
					direction = ForgeDirection.SOUTH;
					break;
				case 1:
					direction = ForgeDirection.WEST;
					break;
				case 2:
					direction = ForgeDirection.NORTH;
					break;
				default:
					direction = ForgeDirection.EAST;
					break;
			}
		}
		vertical = compound.getBoolean("vertical");
		face = compound.getByte("face");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setInteger("direction", direction.ordinal());
		compound.setBoolean("vertical", vertical);
		compound.setByte("face", (byte) face);
		super.writeToNBT(compound);
	}

	public LeafiaPacket startPacket() {
		return LeafiaPacket._start(this)
				.__write(29, Integer.valueOf(direction.ordinal()))
				.__write(30, Boolean.valueOf(vertical))
				.__write(31, Integer.valueOf(face));
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) { }

	@Override
	public double affectionRange() {
		return 256.0D;
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		startPacket().__sendToClient(plr);
	}

	public static int horizontalIndex(ForgeDirection dir) {
		switch (dir) {
			case SOUTH:
				return 0;
			case WEST:
				return 1;
			case NORTH:
				return 2;
			case EAST:
				return 3;
			default:
				return 2;
		}
	}
}
