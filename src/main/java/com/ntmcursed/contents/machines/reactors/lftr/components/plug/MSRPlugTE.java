package com.ntmcursed.contents.machines.reactors.lftr.components.plug;

import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFReceiver;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.fluids.traits.FT_LFTRCoolant;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** LFTR Fuel Plug tile entity subscribing to LFTR coolant ducts and draining molten salt when breached. */
public class MSRPlugTE extends MSRTEBase implements IFluidHandler, IFFReceiver, IFFProvider {
	public boolean molten = false;
	public FluidType inputType = CursedFluids.FLUORIDE;

	public MSRPlugTE() {
		tank = new FluidTank(10000);
	}

	public void setType(FluidType type) {
		inputType = type != null ? type : Fluids.NONE;
		sendTypeUpdatePacket();
	}

	public ForgeDirection getDirection() {
		if (worldObj == null) {
			return ForgeDirection.NORTH;
		}
		int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
		if (meta >= 2 && meta <= 5) {
			return ForgeDirection.getOrientation(meta);
		}
		return ForgeDirection.NORTH;
	}

	private boolean isValidPortDirection(ForgeDirection from) {
		return from == ForgeDirection.UNKNOWN || from == getDirection() || from == ForgeDirection.DOWN;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		if (!isValidPortDirection(from) || fluid == null) {
			return false;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(fluid);
		if (ntmf == Fluids.NONE || !ntmf.hasTrait(FT_LFTRCoolant.class)) {
			return false;
		}
		return tank.getFluid() == null || tank.getFluid().getFluid().equals(fluid);
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		if (isValidPortDirection(from)) {
			return new FluidTankInfo[]{ tank.getInfo() };
		}
		return new FluidTankInfo[0];
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null || !isValidPortDirection(from)) {
			return 0;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(resource.getFluid());
		if (ntmf == Fluids.NONE || !ntmf.hasTrait(FT_LFTRCoolant.class)) {
			return 0;
		}
		boolean compatible = tank.getFluid() == null || resource.getFluid().equals(tank.getFluid().getFluid());
		if (!compatible) {
			return 0;
		}
		int space = tank.getCapacity() - tank.getFluidAmount();
		int accepted = Math.min(space, resource.amount);
		if (accepted <= 0) {
			return 0;
		}
		if (!doFill) {
			return accepted;
		}
		FluidTank tempSrc = new FluidTank(resource.copy(), resource.amount);
		return LeafiaUtil.fillFF(tempSrc, tank, accepted);
	}

	@Override
	public FluidTank getSendingTank(FluidStack stack) {
		return null;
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
	public String getPacketIdentifier() {
		return "LFTR_PLUG";
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			sendFluids();
			ForgeDirection dir = getDirection();
			Fluid ff = CursedFluidCompat.toFF(inputType);
			if (ff != null) {
				trySubscribe(tank, new FluidStack(ff, 0), worldObj, new BlockPos(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ), dir);
			}
			if (tank.getFluid() != null) {
				if (nbtProtocol(tank.getFluid().tag).getDouble("heat") > 4000.0D - getBaseTemperature(CursedFluidCompat.fromFF(tank.getFluid().getFluid()))) {
					molten = true;
				}
				if (molten) {
					tryProvide(tank, worldObj, new BlockPos(xCoord, yCoord - 1, zCoord), ForgeDirection.DOWN);
				}
				Block belowBlock = worldObj.getBlock(xCoord, yCoord - 1, zCoord);
				Material mat = belowBlock.getMaterial();
				if (molten && belowBlock.isReplaceable(worldObj, xCoord, yCoord - 1, zCoord) && !mat.isLiquid()) {
					worldObj.playSoundEffect(xCoord + 0.5D, yCoord - 0.5D, zCoord + 0.5D, "game.neutral.swim.splash", 3.0F, 0.5F);
					worldObj.setBlock(xCoord, yCoord - 1, zCoord, CursedBlocks.fluid_fluoride, 0, 3);
				}
				if (molten && worldObj.getBlock(xCoord, yCoord - 1, zCoord) == CursedBlocks.fluid_fluoride) {
					tank.drain(1000, true);
					float rad = ChunkRadiationManager.proxy.getRadiation(worldObj, xCoord, yCoord + 1, zCoord);
					ChunkRadiationManager.proxy.incrementRad(worldObj, xCoord, yCoord - 1, zCoord, rad);
				}
			}
			LeafiaDebug.debugPos(worldObj, new BlockPos(xCoord, yCoord, zCoord), 0.05F, 0xFFFF00, tank.getFluidAmount() + "mB");
			generateTankPacket().__write((byte) 0, molten).__sendToAffectedClients();
		}
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0 && value instanceof Boolean) {
			molten = (Boolean) value;
		} else if (key == 1 && value instanceof Integer) {
			FluidType parsed = Fluids.fromID((Integer) value);
			inputType = parsed != null ? parsed : Fluids.NONE;
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket._start(this).__write((byte) 1, inputType.getID()).__sendToClient(plr);
	}

	public void sendTypeUpdatePacket() {
		if (worldObj != null && !worldObj.isRemote) {
			LeafiaPacket._start(this).__write((byte) 1, inputType.getID()).__sendToAffectedClients();
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		molten = compound.getBoolean("molten");
		if (compound.hasKey("filter")) {
			FluidType parsed = Fluids.fromID(compound.getInteger("filter"));
			inputType = parsed != null ? parsed : CursedFluids.FLUORIDE;
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setBoolean("molten", molten);
		compound.setInteger("filter", inputType.getID());
		super.writeToNBT(compound);
	}

	@Override
	public FluidTank getCorrespondingTank(FluidStack stack) {
		return tank;
	}
}
