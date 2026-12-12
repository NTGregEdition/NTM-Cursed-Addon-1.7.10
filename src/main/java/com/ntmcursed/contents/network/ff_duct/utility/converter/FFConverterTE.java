package com.ntmcursed.contents.network.ff_duct.utility.converter;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.TilePort;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityBase;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityTEBase;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import java.util.List;

/**
 * Tile entity converting HBM MK2 fluids received at its back port into Forge Fluids pushed forward into FF ducts.
 */
public class FFConverterTE extends FFDuctUtilityTEBase implements IFluidHandler, IFFProvider, IFluidStandardReceiverMK2 {

	protected final FluidTank ff = new FluidTank(10000);
	protected final com.hbm.inventory.fluid.tank.FluidTank ntmf = new com.hbm.inventory.fluid.tank.FluidTank(Fluids.NONE, 10000);
	private ForgeDirection lastBack = null;

	@Override
	public void setType(FluidType type) {
		super.setType(type);
		ff.drain(ff.getCapacity() * 2, true);
		ntmf.setTankType(getType());
	}

	private void doUpdate() {
		Fluid ffFluid = CursedFluidCompat.toFF(getType());
		if (ffFluid == null) {
			return;
		}
		if (!worldObj.isRemote && worldObj.getBlock(xCoord, yCoord, zCoord) instanceof FFConverterBlock) {
			ForgeDirection facing = FFDuctUtilityBase.getFacing(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
			ForgeDirection back = facing.getOpposite();
			if (lastBack != back) {
				destroyAllPorts();
				fluidInPorts = null;
				lastBack = back;
			}
			tryProvide(ff, worldObj, new BlockPos(xCoord + facing.offsetX, yCoord + facing.offsetY, zCoord + facing.offsetZ), facing);
			setupFluidPorts(new TilePort.PortDef[]{TilePort.PortDef.make(xCoord, yCoord, zCoord, back)});
			updatePortFIFO();
		}
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			if (ntmf.getTankType() != getType()) {
				ntmf.setTankType(getType());
			}
			Fluid ffFluid = CursedFluidCompat.toFF(ntmf.getTankType());
			if (ffFluid != null) {
				doUpdate();
				if (ntmf.getFill() > 0) {
					int filled = ff.fill(new FluidStack(ffFluid, ntmf.getFill()), true);
					if (filled > 0) {
						ntmf.setFill(ntmf.getFill() - filled);
					}
				}
			}
			LeafiaPacket packet = LeafiaPacket._start(this).__write(0, ff.getFluidAmount());
			if (ff.getFluid() != null && ff.getFluid().tag != null) {
				packet.__write(1, ff.getFluid().tag);
			}
			packet.__write(2, ntmf.getFill());
			packet.__sendToAffectedClients();
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInfo(List<String> info) {
		info.add(EnumChatFormatting.GRAY + I18nUtil.resolveKey("tile.ff_converter.ntmf", ntmf.getFill() + "mB"));
		info.add(EnumChatFormatting.GRAY + I18nUtil.resolveKey("tile.ff_converter.ff", ff.getFluidAmount() + "mB"));
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		ff.readFromNBT(compound.getCompoundTag("ff"));
		ntmf.readFromNBT(compound, "ntmf");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setTag("ff", ff.writeToNBT(new NBTTagCompound()));
		ntmf.writeToNBT(compound, "ntmf");
		super.writeToNBT(compound);
	}

	@Override
	public String getPacketIdentifier() {
		return "FF_CNVRTR";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0) {
			Fluid ffFluid = CursedFluidCompat.toFF(getType());
			if (ffFluid == null) {
				ff.setFluid(null);
			} else {
				ff.setFluid(new FluidStack(ffFluid, (Integer) value));
			}
		} else if (key == 1 && ff.getFluid() != null) {
			ff.getFluid().tag = (NBTTagCompound) value;
		} else if (key == 2) {
			ntmf.setFill((Integer) value);
		}
	}

	@Override
	public boolean canConnect(FluidStack stack, ForgeDirection dir) {
		if (dir == ForgeDirection.UNKNOWN) {
			return true;
		}
		if (worldObj == null) {
			return false;
		}
		ForgeDirection facing = FFDuctUtilityBase.getFacing(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
		return dir == facing;
	}

	@Override
	public boolean canConnect(FluidType type, ForgeDirection dir) {
		if (worldObj == null || type == null) {
			return false;
		}
		ForgeDirection back = FFDuctUtilityBase.getFacing(worldObj.getBlockMetadata(xCoord, yCoord, zCoord)).getOpposite();
		return dir == back && type == getType();
	}

	@Override
	public FluidTank getSendingTank(FluidStack stack) {
		return ff;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return 0;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		return null;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return null;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[0];
	}

	@Override
	public com.hbm.inventory.fluid.tank.FluidTank[] getReceivingTanks() {
		return new com.hbm.inventory.fluid.tank.FluidTank[]{ntmf};
	}

	@Override
	public com.hbm.inventory.fluid.tank.FluidTank[] getAllTanks() {
		return new com.hbm.inventory.fluid.tank.FluidTank[]{ntmf};
	}
}
