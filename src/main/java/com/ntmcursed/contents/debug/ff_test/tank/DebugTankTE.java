package com.ntmcursed.contents.debug.ff_test.tank;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFReceiver;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dfc.CursedFluids;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;

public class DebugTankTE extends TileEntity implements LeafiaPacketReceiver, IFFReceiver {
	public final FluidTank zaza = new FluidTank(10000);

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			BlockPos self = new BlockPos(xCoord, yCoord, zCoord);
			FluidStack def = new FluidStack(CursedFluids.fluoride, 0);
			for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
				trySubscribe(zaza, def, worldObj, self.offset(dir), dir);
			}
			LeafiaPacket._start(this).__write(0, zaza.writeToNBT(new NBTTagCompound())).__sendToAffectedClients();
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "debug_ff_tank";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (value instanceof NBTTagCompound) {
			zaza.readFromNBT((NBTTagCompound) value);
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}

	@Override
	public FluidTank getCorrespondingTank(FluidStack stack) {
		return zaza;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return zaza.fill(resource, doFill);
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
		return true;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[]{zaza.getInfo()};
	}
}
