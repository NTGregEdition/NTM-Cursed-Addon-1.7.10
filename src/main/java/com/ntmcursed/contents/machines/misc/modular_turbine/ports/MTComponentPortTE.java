package com.ntmcursed.contents.machines.misc.modular_turbine.ports;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TilePort;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.contents.machines.misc.modular_turbine.MTPacketId;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineComponentTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE.TurbineAssembly;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MTComponentPortTE extends ModularTurbineComponentTE implements IFluidStandardSenderMK2, IFluidStandardReceiverMK2, LeafiaPacketReceiver {
	public FluidType identifier;
	public boolean decompress = true;

	private IMTPortBlock port = null;
	private boolean syncNeeded = true;
	private TurbineAssembly lastSyncedAssembly = null;
	private int lastInId = -1;
	private int lastOutId = -1;
	private ForgeDirection lastFacing = ForgeDirection.UNKNOWN;
	private ChunkCoordinates lastCoord = null;

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public FluidTank[] getReceivingTanks() {
		if (assembly != null && assembly.input != null) {
			return new FluidTank[]{ assembly.input };
		}
		return new FluidTank[0];
	}

	@Override
	public FluidTank[] getSendingTanks() {
		if (assembly != null && assembly.output != null) {
			return new FluidTank[]{ assembly.output };
		}
		return new FluidTank[0];
	}

	@Override
	public FluidTank[] getAllTanks() {
		if (assembly != null && assembly.input != null && assembly.output != null) {
			return new FluidTank[]{ assembly.input, assembly.output };
		}
		return new FluidTank[0];
	}

	@Override
	public boolean canConnect(FluidType type, ForgeDirection dir) {
		return dir != ForgeDirection.UNKNOWN;
	}

	private void resetFluidPorts() {
		destroyAllPorts();
		fluidInPorts = null;
		fluidOutPorts = null;
		lastSyncedAssembly = null;
		lastInId = -1;
		lastOutId = -1;
		lastFacing = ForgeDirection.UNKNOWN;
	}

	@Override
	public void updateEntity() {
		if (worldObj != null && !worldObj.isRemote) {
			if (port == null) {
				Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
				if (block instanceof IMTPortBlock) {
					port = (IMTPortBlock) block;
				}
			}
			if (port != null && assembly != null && assembly.input != null && assembly.output != null) {
				ForgeDirection facing = ModularTurbineBlockBase.getAssemblyFacingFromMeta(getBlockMetadata());
				if (facing != ForgeDirection.UNKNOWN) {
					int inId = assembly.input.getTankType().getID();
					int outId = assembly.output.getTankType().getID();
					boolean posChanged = lastCoord == null || lastCoord.posX != xCoord || lastCoord.posY != yCoord || lastCoord.posZ != zCoord;
					if (assembly != lastSyncedAssembly || inId != lastInId || outId != lastOutId || facing != lastFacing || posChanged || fluidInPorts == null) {
						resetFluidPorts();
						lastSyncedAssembly = assembly;
						lastInId = inId;
						lastOutId = outId;
						lastFacing = facing;
						lastCoord = new ChunkCoordinates(xCoord, yCoord, zCoord);

						DirPos[] conPositions = port.getConPos(xCoord, yCoord, zCoord, facing);
						Map<BlockPos, List<DirPos>> grouped = new LinkedHashMap<BlockPos, List<DirPos>>();
						for (DirPos con : conPositions) {
							ForgeDirection outDir = con.getDir();
							BlockPos portBlockPos = new BlockPos(
								con.getX() - outDir.offsetX,
								con.getY() - outDir.offsetY,
								con.getZ() - outDir.offsetZ
							);
							List<DirPos> list = grouped.get(portBlockPos);
							if (list == null) {
								list = new ArrayList<DirPos>();
								grouped.put(portBlockPos, list);
							}
							list.add(con);
						}
						TilePort.PortDef[] defs = new TilePort.PortDef[grouped.size()];
						int idx = 0;
						for (Map.Entry<BlockPos, List<DirPos>> entry : grouped.entrySet()) {
							List<DirPos> dirs = entry.getValue();
							defs[idx++] = new TilePort.PortDef()
								.atPos(entry.getKey())
								.withCon(dirs.toArray(new DirPos[dirs.size()]));
						}
						setupFluidPorts(defs);
					}
					updatePortFIFO();
				} else if (fluidInPorts != null || fluidOutPorts != null || lastSyncedAssembly != null) {
					resetFluidPorts();
				}
			} else if (fluidInPorts != null || fluidOutPorts != null || lastSyncedAssembly != null) {
				resetFluidPorts();
			}

			if (syncNeeded) {
				syncNeeded = false;
				LeafiaPacket._start(this)
					.__write(MTPacketId.PORT_IDENTIFIER.id, identifier != null ? identifier.getName() : null)
					.__write(MTPacketId.PORT_DECOMPRESSION.id, decompress)
					.__sendToAffectedClients();
			}
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "MT_PORT";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == MTPacketId.PORT_IDENTIFIER.id) {
			if (value == null) {
				identifier = null;
			} else {
				FluidType resolved = Fluids.fromName((String) value);
				identifier = resolved != Fluids.NONE ? resolved : null;
			}
		} else if (key == MTPacketId.PORT_DECOMPRESSION.id) {
			decompress = (Boolean) value;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) { }

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket._start(this)
			.__write(MTPacketId.PORT_IDENTIFIER.id, identifier != null ? identifier.getName() : null)
			.__write(MTPacketId.PORT_DECOMPRESSION.id, decompress)
			.__sendToClient(plr);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("identifier")) {
			FluidType resolved = Fluids.fromName(compound.getString("identifier"));
			identifier = resolved != Fluids.NONE ? resolved : null;
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		if (identifier != null) {
			compound.setString("identifier", identifier.getName());
		}
		super.writeToNBT(compound);
	}

	void onFill() {
		if (assembly != null && core != null) {
			int index = core.components.indexOf(this);
			if (index == -1) {
				core.disassemble();
			} else {
				assembly.receivingPositions.add(index);
			}
		}
	}

	@Override
	public long transferFluid(FluidType type, int pressure, long amount) {
		int tanks = 0;
		for (FluidTank tank : this.getReceivingTanks()) {
			if (tank.getTankType() == type && tank.getPressure() == pressure) {
				++tanks;
			}
		}
		if (tanks > 1) {
			int firstRound = (int) Math.floor((double) amount / (double) tanks);
			for (FluidTank tank : this.getReceivingTanks()) {
				if (tank.getTankType() == type && tank.getPressure() == pressure) {
					int toAdd = Math.min(firstRound, tank.getMaxFill() - tank.getFill());
					tank.setFill(tank.getFill() + toAdd);
					amount -= toAdd;
					onFill();
				}
			}
		}
		if (amount > 0L) {
			for (FluidTank tank : this.getReceivingTanks()) {
				if (tank.getTankType() == type && tank.getPressure() == pressure) {
					int toAdd = (int) Math.min(amount, (long) (tank.getMaxFill() - tank.getFill()));
					tank.setFill(tank.getFill() + toAdd);
					amount -= toAdd;
					onFill();
				}
			}
		}
		return amount;
	}
}
