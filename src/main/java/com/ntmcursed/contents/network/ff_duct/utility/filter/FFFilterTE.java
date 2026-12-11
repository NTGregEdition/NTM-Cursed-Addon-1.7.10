package com.ntmcursed.contents.network.ff_duct.utility.filter;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityBase;
import com.ntmcursed.contents.network.ff_duct.utility.FFDuctUtilityTEBase;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.group.LeafiaMap;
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
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import java.util.List;
import java.util.Map;

/**
 * Legacy buffered filter tile entity variant retained alongside {@link FFFilterTE2}.
 */
public class FFFilterTE extends FFDuctUtilityTEBase implements IFluidHandler, IFFProvider {

	protected final FluidTank tank = new FluidTank(10000);
	protected MSRFuel filter = MSRFuel.u235;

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
		if (!worldObj.isRemote && worldObj.getBlock(xCoord, yCoord, zCoord) instanceof FFFilterBlock) {
			ForgeDirection facing = FFDuctUtilityBase.getFacing(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
			ForgeDirection back = facing.getOpposite();
			TileEntity rawBehind = worldObj.getTileEntity(xCoord + back.offsetX, yCoord + back.offsetY, zCoord + back.offsetZ);
			TileEntity behind = rawBehind instanceof TileEntityProxyBase ? ((TileEntityProxyBase) rawBehind).getTE() : rawBehind;
			if (behind instanceof IFFProvider) {
				IFFProvider prov = (IFFProvider) behind;
				FluidStack stack = prov.drain(facing, tank.getCapacity() - tank.getFluidAmount(), false);
				if (stack != null && CursedFluidCompat.fromFF(stack.getFluid()) == getType() && prov.getSendingTank(stack) != null && tank.getFluidAmount() == 0) {
					if (stack.tag != null) {
						NBTTagCompound tag = CursedFluidCompat.nbtProtocol(stack.tag);
						Map<String, Double> mixture = CursedFluidCompat.readMixture(tag);
						Double mixObj = mixture.get(filter.name());
						double mix = mixObj != null ? mixObj : 0.0D;
						double mixTotal = 0.0D;
						for (Double value : mixture.values()) {
							mixTotal += value;
						}
						if (mixTotal > 0.0D) {
							int amt = (int) (stack.amount * mix / mixTotal);
							if (amt > 0) {
								double transferAmt = mix * (amt / (stack.amount * mix / mixTotal));
								if (transferAmt > mix) {
									throw new LeafiaDevFlaw("transferAmt higher than mix.");
								}
								if (transferAmt > 0.0D) {
									Map<String, Double> mixture2 = new LeafiaMap<String, Double>();
									mixture2.put(filter.name(), transferAmt);
									mixture.put(filter.name(), mix - transferAmt);

									FluidStack fillStack = new FluidStack(stack.getFluid(), amt, CursedFluidCompat.writeMixture(mixture2, new NBTTagCompound()));
									FluidTank sendingTank = prov.getSendingTank(stack);
									FluidStack sendingStack = sendingTank.getFluid();
									if (sendingStack == null) {
										throw new LeafiaDevFlaw("Got null FluidStack after processing.");
									}
									sendingStack.amount -= fillStack.amount;
									sendingStack.tag = CursedFluidCompat.writeMixture(mixture, new NBTTagCompound());
									sendingTank.setFluid(sendingStack);

									tank.fill(fillStack, true);
								}
							}
						}
					}
				}
				tryProvide(tank, worldObj, new BlockPos(xCoord + facing.offsetX, yCoord + facing.offsetY, zCoord + facing.offsetZ), facing);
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
			packet.__write(2, filter.ordinal());
			packet.__sendToAffectedClients();
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInfo(List<String> info) {
		info.add(EnumChatFormatting.GRAY + I18nUtil.resolveKey("tile.ff_pump.buffer", tank.getFluidAmount() + "mB"));
		info.add(EnumChatFormatting.GRAY + I18nUtil.resolveKey("tile.ff_filter.filter", I18nUtil.resolveKey("tile.msr.fuel." + filter.name())));
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		tank.readFromNBT(compound.getCompoundTag("buffer"));
		try {
			filter = MSRFuel.valueOf(compound.getString("filter"));
		} catch (IllegalArgumentException ignored) {
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setTag("buffer", tank.writeToNBT(new NBTTagCompound()));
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
			Fluid ffFluid = CursedFluidCompat.toFF(getType());
			if (ffFluid == null) {
				tank.setFluid(null);
			} else {
				tank.setFluid(new FluidStack(ffFluid, (Integer) value));
			}
		} else if (key == 1 && tank.getFluid() != null) {
			tank.getFluid().tag = (NBTTagCompound) value;
		} else if (key == 2) {
			filter = MSRFuel.values()[(Integer) value];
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
