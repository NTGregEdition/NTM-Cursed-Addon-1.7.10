package com.ntmcursed.contents.network.ff_duct.utility.filter;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFReceiver;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityBase;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityTEBase;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

import java.util.List;
import java.util.Map;

/**
 * Isotope separation filter transferring a selected {@link MSRFuel} constituent between adjacent provider and receiver tanks.
 */
public class FFFilterTE2 extends FFDuctUtilityTEBase {

	protected boolean valid = false;
	public MSRFuel filter = MSRFuel.u235;

	@Override
	public void setType(FluidType type) {
		super.setType(type);
	}

	private void doTransfer() {
		Fluid ffFluid = CursedFluidCompat.toFF(getType());
		if (ffFluid == null) {
			return;
		}
		if (!worldObj.isRemote) {
			valid = false;
			if (worldObj.getBlock(xCoord, yCoord, zCoord) instanceof FFFilterBlock) {
				ForgeDirection facing = FFDuctUtilityBase.getFacing(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
				ForgeDirection back = facing.getOpposite();

				TileEntity rawBehind = worldObj.getTileEntity(xCoord + back.offsetX, yCoord + back.offsetY, zCoord + back.offsetZ);
				TileEntity rawAhead = worldObj.getTileEntity(xCoord + facing.offsetX, yCoord + facing.offsetY, zCoord + facing.offsetZ);
				TileEntity behind = rawBehind instanceof TileEntityProxyBase ? ((TileEntityProxyBase) rawBehind).getTE() : rawBehind;
				TileEntity ahead = rawAhead instanceof TileEntityProxyBase ? ((TileEntityProxyBase) rawAhead).getTE() : rawAhead;

				if (behind instanceof IFFProvider && ahead instanceof IFFReceiver) {
					IFFProvider prov = (IFFProvider) behind;
					IFFReceiver rec = (IFFReceiver) ahead;
					FluidStack virtualStack = new FluidStack(ffFluid, 1);
					FluidTank sending = prov.getSendingTank(virtualStack);
					FluidTank receiving = rec.getCorrespondingTank(virtualStack);
					if (sending != null && receiving != null) {
						valid = true;
						if (receiving.getFluidAmount() > 0 && sending.getFluidAmount() > 0) {
							FluidStack sendingFluid = sending.getFluid();
							FluidStack receivingFluid = receiving.getFluid();
							if (sendingFluid != null && receivingFluid != null) {
								NBTTagCompound tag0 = CursedFluidCompat.nbtProtocol(sendingFluid.tag);
								NBTTagCompound tag1 = CursedFluidCompat.nbtProtocol(receivingFluid.tag);
								Map<String, Double> mix0 = CursedFluidCompat.readMixture(tag0);
								Map<String, Double> mix1 = CursedFluidCompat.readMixture(tag1);
								if (mix0.containsKey(filter.name())) {
									double ratio = sending.getFluidAmount() / (double) receiving.getFluidAmount();
									Double existing = mix1.get(filter.name());
									mix1.put(filter.name(), (existing != null ? existing : 0.0D) + mix0.get(filter.name()) * ratio);
									mix0.remove(filter.name());
									CursedFluidCompat.writeMixture(mix0, tag0);
									CursedFluidCompat.writeMixture(mix1, tag1);
									sendingFluid.tag = tag0;
									receivingFluid.tag = tag1;
								}
							}
						}
					}
				}
			}
		}
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			doTransfer();
			LeafiaPacket packet = LeafiaPacket._start(this).__write(0, valid);
			packet.__write(2, filter.ordinal());
			packet.__sendToAffectedClients();
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInfo(List<String> info) {
		int color = valid ? 0x55FF55 : 0xFF0000;
		info.add(EnumChatFormatting.GRAY + I18nUtil.resolveKey("tile.ff_filter.filter", I18nUtil.resolveKey("tile.msr.fuel." + filter.name())));
		info.add("&[" + color + "&]" + I18nUtil.resolveKey("tile.ff_filter." + (valid ? "valid" : "invalid")));
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		try {
			filter = MSRFuel.valueOf(compound.getString("filter"));
		} catch (IllegalArgumentException ignored) {
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setString("filter", filter.name());
		super.writeToNBT(compound);
	}

	@Override
	public String getPacketIdentifier() {
		return "FF_FILTER";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0) {
			valid = (Boolean) value;
		} else if (key == 2) {
			filter = MSRFuel.values()[(Integer) value];
		}
	}
}
