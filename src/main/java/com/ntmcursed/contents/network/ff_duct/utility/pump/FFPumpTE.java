package com.ntmcursed.contents.network.ff_duct.utility.pump;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.network.ff_duct.FFDuctTE;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFReceiver;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityBase;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityTEBase;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import java.util.List;

/**
 * Forge Fluid inline pump bridging FF ducts and {@link IFluidHandler} tanks.
 */
public class FFPumpTE extends FFDuctUtilityTEBase implements IFluidHandler, IFFProvider, IFFReceiver {

	protected final FluidTank tank = new FluidTank(10000);

	@Override
	public void setType(FluidType type) {
		super.setType(type);
		tank.drain(tank.getCapacity() * 2, true);
	}

	private void doUpdate() {
		Fluid ffFluid = CursedFluidCompat.toFF(getType());
		if (ffFluid == null) {
			return;
		}
		if (!worldObj.isRemote && worldObj.getBlock(xCoord, yCoord, zCoord) instanceof FFPumpBlock) {
			ForgeDirection facing = FFDuctUtilityBase.getFacing(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
			ForgeDirection back = facing.getOpposite();
			BlockPos behindPos = new BlockPos(xCoord + back.offsetX, yCoord + back.offsetY, zCoord + back.offsetZ);
			BlockPos aheadPos = new BlockPos(xCoord + facing.offsetX, yCoord + facing.offsetY, zCoord + facing.offsetZ);

			TileEntity rawBehind = worldObj.getTileEntity(behindPos.getX(), behindPos.getY(), behindPos.getZ());
			TileEntity behind = rawBehind instanceof TileEntityProxyBase ? ((TileEntityProxyBase) rawBehind).getTE() : rawBehind;
			if (behind != null && !(behind instanceof FFDuctUtilityTEBase) && behind instanceof IFluidHandler) {
				IFluidHandler handler = (IFluidHandler) behind;
				FluidStack request = new FluidStack(ffFluid, tank.getCapacity() - tank.getFluidAmount());
				FluidStack drainSim = handler.drain(facing, request, false);
				if (drainSim != null && CursedFluidCompat.fromFF(drainSim.getFluid()) == getType()) {
					if (tank.fill(drainSim, false) > 0) {
						tank.fill(handler.drain(facing, request, true), true);
					}
					tryProvide(tank, worldObj, aheadPos, facing);
					return;
				}
			}

			TileEntity rawAhead = worldObj.getTileEntity(aheadPos.getX(), aheadPos.getY(), aheadPos.getZ());
			TileEntity ahead = rawAhead instanceof TileEntityProxyBase ? ((TileEntityProxyBase) rawAhead).getTE() : rawAhead;
			if (ahead != null && !(ahead instanceof FFDuctUtilityTEBase) && ahead instanceof IFluidHandler) {
				IFluidHandler handler = (IFluidHandler) ahead;
				if (tank.getFluid() != null) {
					tank.drain(handler.fill(back, tank.getFluid(), true), true);
				}
				if (tank.getFluidAmount() > 0) {
					tryProvide(tank, worldObj, behindPos, back);
				} else {
					trySubscribe(tank, new FluidStack(ffFluid, 0), worldObj, behindPos, back);
				}
				return;
			}

			if (ahead instanceof FFDuctTE && behind instanceof FFDuctTE) {
				tryProvide(tank, worldObj, aheadPos, facing);
				trySubscribe(tank, new FluidStack(ffFluid, 0), worldObj, behindPos, back);
			}
		}
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			doUpdate();
			LeafiaPacket packet = LeafiaPacket._start(this).__write(0, tank.getFluidAmount());
			if (tank.getFluid() != null && tank.getFluid().tag != null) {
				packet.__write(1, tank.getFluid().tag);
			}
			packet.__sendToAffectedClients();
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInfo(List<String> info) {
		info.add(EnumChatFormatting.GRAY + I18nUtil.resolveKey("tile.ff_pump.buffer", tank.getFluidAmount() + "mB"));
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		tank.readFromNBT(compound.getCompoundTag("buffer"));
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setTag("buffer", tank.writeToNBT(new NBTTagCompound()));
		super.writeToNBT(compound);
	}

	@Override
	public String getPacketIdentifier() {
		return "FF_PUMP";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0) {
			Fluid ffFluid = CursedFluidCompat.toFF(getType());
			if (ffFluid == null) {
				tank.setFluid(null);
			} else {
				tank.setFluid(new FluidStack(ffFluid, (Integer) value));
			}
		} else if (key == 1 && tank.getFluid() != null) {
			tank.getFluid().tag = (NBTTagCompound) value;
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
		return dir == facing || dir == facing.getOpposite();
	}

	@Override
	public FluidTank getCorrespondingTank(FluidStack stack) {
		return tank;
	}

	@Override
	public FluidTank getSendingTank(FluidStack stack) {
		return tank;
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
}
