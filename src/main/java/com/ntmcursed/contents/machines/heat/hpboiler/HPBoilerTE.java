package com.ntmcursed.contents.machines.heat.hpboiler;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import api.hbm.tile.IHeatSource;
import com.google.common.math.IntMath;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.TomSaveData;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.ntmcursed.contents.machines.heat.hpboiler.container.HPBoilerContainer;
import com.ntmcursed.contents.machines.heat.hpboiler.container.HPBoilerGUI;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.interfaces.wave1b.IFuzzyCompatible;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;

public class HPBoilerTE extends TileEntityMachineBase implements LeafiaPacketReceiver, IFluidStandardReceiverMK2, IFluidStandardSenderMK2, IGUIProvider, IFuzzyCompatible {
	public static int maxHeat = 128_000_000;
	public static double diffusion = 0.1D;
	public int heat;

	private AxisAlignedBB bb = null;
	private AudioWrapper audio;
	private int audioTime;

	public FluidTank input;
	public FluidTank output;
	public int compression = 4;
	public boolean isOn = false;

	int inAmt;
	int outAmt;
	double efficiency;
	public int heatReq;

	protected TilePort.PortDef[] cachedPorts;

	public HPBoilerTE() {
		super(5);
		setFluid(Fluids.WATER, compression);
	}

	public void setFluid(FluidType fluid, int compression) {
		BoilData dat = getBoiledFluid(fluid, compression);
		if (dat.outType != Fluids.NONE) {
			if (input == null || output == null || input.getTankType() != fluid || output.getTankType() != dat.outType) {
				input = new FluidTank(fluid, 64000 * dat.inAmt);
				output = new FluidTank(dat.outType, 64000 * dat.outAmt);
				this.compression = dat.compression;
				inAmt = dat.inAmt;
				outAmt = dat.outAmt;
				efficiency = dat.efficiency;
				heatReq = dat.heatReq;
			}
		}
	}

	protected TilePort.PortDef[] getPorts() {
		if (cachedPorts == null) {
			ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - BlockDummyable.offset).getRotation(ForgeDirection.UP);
			cachedPorts = new TilePort.PortDef[]{
				TilePort.PortDef.make(xCoord + dir.offsetX, yCoord + 1, zCoord + dir.offsetZ, dir),
				TilePort.PortDef.make(xCoord - dir.offsetX, yCoord + 1, zCoord - dir.offsetZ, dir.getOpposite())
			};
		}
		return cachedPorts;
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			isOn = false;
			input.loadTank(0, 1, slots);
			output.unloadTank(2, 3, slots);
			ItemStack stack = slots[4];
			if (stack != null && stack.getItem() instanceof IItemFluidIdentifier) {
				IItemFluidIdentifier identifier = (IItemFluidIdentifier) stack.getItem();
				setFluid(identifier.getType(worldObj, xCoord, yCoord, zCoord, stack), compression);
			}
			int light = this.worldObj.getSavedLightValue(EnumSkyBlock.Sky, xCoord, yCoord, zCoord);
			if (light > 7 && TomSaveData.forWorld(worldObj).fire > 1e-5F) {
				this.heat += (int) ((maxHeat - heat) * 0.000005D);
			}
			tryPullHeat();
			tryConvert();
			setupFluidPorts(getPorts());
			updatePortFIFO();
			NBTTagCompound tankData = new NBTTagCompound();
			input.writeToNBT(tankData, "input");
			output.writeToNBT(tankData, "output");
			LeafiaPacket._start(this)
				.__write(0, tankData)
				.__write(1, compression)
				.__write(2, heat)
				.__write(3, isOn)
				.__write(4, heatReq)
				.__sendToAffectedClients();
		} else {
			if (this.isOn) {
				audioTime = 20;
			}
			if (audioTime > 0) {
				audioTime--;
				if (audio == null) {
					audio = createAudioLoop();
					audio.startSound();
				} else if (!audio.isPlaying()) {
					audio = rebootAudio(audio);
				}
				audio.updateVolume(getVolume(1.0F));
				audio.keepAlive();
			} else if (audio != null) {
				audio.stopSound();
				audio = null;
			}
		}
	}

	public void tryConvert() {
		if (inAmt <= 0 || outAmt <= 0 || heatReq <= 0) {
			return;
		}
		int inputOps = input.getFill() / inAmt;
		int outputOps = (output.getMaxFill() - output.getFill()) / outAmt;
		int heatOps = (int) (this.heat * efficiency) / heatReq;

		int ops = Math.min(inputOps, Math.min(outputOps, heatOps));
		if (ops <= 0) {
			return;
		}

		input.setFill(input.getFill() - inAmt * ops);
		output.setFill(output.getFill() + outAmt * ops);
		this.heat -= heatReq * ops;

		if (worldObj.rand.nextInt(400) == 0) {
			worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 2.0D, zCoord + 0.5D, "hbm:block.boilerGroan", 0.5F, 1.0F);
		}
		this.isOn = true;
	}

	@Override
	public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new HPBoilerContainer(player.inventory, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new HPBoilerGUI(player.inventory, this);
	}

	public static class BoilData {
		final FluidType outType;
		final int compression;
		final int inAmt;
		final int outAmt;
		final double efficiency;
		final int heatReq;

		public BoilData(FluidType outType, int comp, int inAmt, int outAmt, double efficiency, int heatReq) {
			this.outType = outType;
			this.compression = comp;
			this.inAmt = inAmt;
			this.outAmt = outAmt;
			this.efficiency = efficiency;
			this.heatReq = heatReq;
		}
	}

	public BoilData getBoiledFluid(FluidType fluid, int compression) {
		if (fluid == null) {
			return new BoilData(Fluids.NONE, 0, 0, 0, 1.0D, 0);
		}
		FluidType cur = fluid;
		FluidType outType = Fluids.NONE;
		int comp = 0;
		int inAmt = 0;
		int outAmt = 0;
		double efficiency = 1.0D;
		int heatReq = 0;

		for (int i = 0; i < compression; i++) {
			FT_Heatable trait = cur.getTrait(FT_Heatable.class);
			if (trait == null) break;

			double stepEfficiency = trait.getEfficiency(HeatingType.BOILER);
			if (stepEfficiency <= 0.0D) break;

			FT_Heatable.HeatingStep step = trait.getFirstStep();
			if (step == null || step.typeProduced == null) break;

			if (comp == 0) {
				inAmt = step.amountReq;
				outAmt = step.amountProduced;
				heatReq = step.heatReq;
			} else {
				int prevOut = outAmt;
				int g = IntMath.gcd(prevOut, step.amountReq);
				int prefixMul = step.amountReq / g;
				int stepMul = prevOut / g;
				inAmt *= prefixMul;
				outAmt = step.amountProduced * stepMul;
				heatReq = heatReq * prefixMul + step.heatReq * stepMul;
			}

			comp++;
			efficiency *= stepEfficiency;
			outType = cur = step.typeProduced;
		}

		if (comp <= 0) {
			return new BoilData(outType, 0, 0, 0, 1.0D, 0);
		}

		heatReq = (int) (heatReq / Math.pow(1.5D, comp - 1));

		int div = IntMath.gcd(IntMath.gcd(inAmt, outAmt), heatReq);
		if (div > 1) {
			inAmt /= div;
			outAmt /= div;
			heatReq /= div;
		}

		return new BoilData(outType, comp, inAmt, outAmt, efficiency, Math.max(1, heatReq));
	}

	protected void tryPullHeat() {
		TileEntity con = worldObj.getTileEntity(xCoord, yCoord - 1, zCoord);
		if (con instanceof IHeatSource) {
			IHeatSource source = (IHeatSource) con;
			int diff = source.getHeatStored() - this.heat;
			if (diff == 0) {
				return;
			}
			if (diff > 0) {
				diff = (int) Math.ceil(diff * diffusion);
				diff = Math.min(diff, maxHeat - this.heat);
				source.useUpHeat(diff);
				this.heat += diff;
				if (this.heat > maxHeat) this.heat = maxHeat;
				return;
			}
		}
		this.heat = Math.max(this.heat - Math.max(this.heat / 1000, 1), 0);
	}

	@Override
	public AudioWrapper createAudioLoop() {
		return MainRegistry.proxy.getLoopedSound("hbm:block.boiler", xCoord, yCoord, zCoord, 0.125F, 10.0F, 1.0F, 20);
	}

	@Override
	public void onChunkUnload() {
		super.onChunkUnload();
		if (audio != null) {
			audio.stopSound();
			audio = null;
		}
	}

	@Override
	public void invalidate() {
		super.invalidate();
		if (audio != null) {
			audio.stopSound();
			audio = null;
		}
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		if (bb == null) {
			bb = AxisAlignedBB.getBoundingBox(xCoord - 1, yCoord, zCoord - 1, xCoord + 2, yCoord + 4, zCoord + 2);
		}
		return bb;
	}

	@Override
	public double getMaxRenderDistanceSquared() {
		return 65536.0D;
	}

	@Override
	public String getName() {
		return "tile.hp_boiler.name";
	}

	@Override
	public FluidTank[] getReceivingTanks() {
		return new FluidTank[]{input};
	}

	@Override
	public FluidTank[] getSendingTanks() {
		return new FluidTank[]{output};
	}

	@Override
	public FluidTank[] getAllTanks() {
		return new FluidTank[]{input, output};
	}

	@Override
	public FluidType getOutputType() {
		return output != null ? output.getTankType() : Fluids.NONE;
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (slot == 4) {
			return stack != null && stack.getItem() instanceof IItemFluidIdentifier;
		}
		return slot == 0 || slot == 2;
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side) {
		return slot == 1 || slot == 3;
	}

	@Override
	public String getPacketIdentifier() {
		return "HP_BOILER";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0) {
			NBTTagCompound tag = (NBTTagCompound) value;
			input.readFromNBT(tag, "input");
			output.readFromNBT(tag, "output");
		} else if (key == 1) {
			compression = (Integer) value;
		} else if (key == 2) {
			heat = (Integer) value;
		} else if (key == 3) {
			isOn = (Boolean) value;
		} else if (key == 4) {
			heatReq = (Integer) value;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (key == 0 && value instanceof Integer) {
			int reqComp = (Integer) value;
			if (reqComp > 0 && reqComp <= 16) {
				setFluid(input.getTankType(), reqComp);
			}
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}

	@Override
	public List<EntityPlayer> getListeners() {
		return new ArrayList<EntityPlayer>();
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setString("fluid", input.getTankType().getName());
		compound.setInteger("compression", compression);
		input.writeToNBT(compound, "input");
		output.writeToNBT(compound, "output");
		super.writeToNBT(compound);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		compression = Math.max(1, compound.getInteger("compression"));
		setFluid(Fluids.fromName(compound.getString("fluid")), compression);
		input.readFromNBT(compound, "input");
		output.readFromNBT(compound, "output");
	}
}
