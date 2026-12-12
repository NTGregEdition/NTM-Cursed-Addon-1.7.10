package com.ntmcursed.contents.debug.ff_test.source;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;

import java.util.Map;

public class DebugSourceTE extends TileEntity implements IFFProvider, LeafiaPacketReceiver {
	public final FluidTank zaza = new FluidTank(10000);

	@Override
	public void updateEntity() {
		FluidStack stacc = new FluidStack(CursedFluids.fluoride, 10000);
		Map<String, Double> mix = new LeafiaMap<String, Double>();
		mix.put(MSRFuel.th232.name(), 4.0D);
		mix.put(MSRFuel.u235.name(), 2.0D);
		stacc.tag = MSRTEBase.writeMixture(mix, new NBTTagCompound());
		zaza.drain(999999999, true);
		zaza.fill(stacc, true);
		if (!worldObj.isRemote) {
			BlockPos self = new BlockPos(xCoord, yCoord, zCoord);
			for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
				tryProvide(zaza, worldObj, self.offset(dir), dir);
			}
			LeafiaPacket._start(this).__write(0, zaza.writeToNBT(new NBTTagCompound())).__sendToAffectedClients();
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "debug_ff_source";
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
	public FluidTank getSendingTank(FluidStack stack) {
		return zaza;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		return 0;
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		return zaza.drain(resource != null ? resource.amount : 0, doDrain);
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return zaza.drain(maxDrain, doDrain);
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return true;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[]{zaza.getInfo()};
	}
}
