package com.ntmcursed.contents.machines.reactors.lftr.processing.separator;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.container.SaltSeparatorContainer;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.container.SaltSeparatorGUI;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.recipes.SaltSeparatorRecipe;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.recipes.SaltSeparatorRecipes;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFReceiver;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.fluids.traits.FT_LFTRCoolant;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/** Core tile entity for the Salt Fuel Separation Plant handling HBM MK2 + Forge Fluid salt mixtures. */
public class SaltSeparatorTE extends TileEntityMachineBase implements IEnergyReceiverMK2, IControlReceiver, IGUIProvider,
		LeafiaPacketReceiver, IFluidStandardTransceiverMK2, IFFReceiver, IFFProvider, IFluidHandler {
	public SaltSeparatorModule module;
	public long maxPower = 100_000L;
	public long power = 0L;
	public boolean didProcess = false;
	public FluidType saltType = Fluids.NONE;
	public final net.minecraftforge.fluids.FluidTank saltTank = new net.minecraftforge.fluids.FluidTank(12000);
	public final FluidTank[] inputTanks = new FluidTank[] {
		new FluidTank(Fluids.NONE, 12000),
		new FluidTank(Fluids.NONE, 12000)
	};
	public final FluidTank[] outputTanks = new FluidTank[] {
		new FluidTank(Fluids.NONE, 12000),
		new FluidTank(Fluids.NONE, 12000),
		new FluidTank(Fluids.NONE, 12000)
	};
	public final net.minecraftforge.fluids.FluidTank bufferIn = new net.minecraftforge.fluids.FluidTank(12000);
	public final net.minecraftforge.fluids.FluidTank bufferOut = new net.minecraftforge.fluids.FluidTank(12000);
	public final FluidTank concIn = new FluidTank(Fluids.NONE, 12000);
	public final FluidTank concOut = new FluidTank(Fluids.NONE, 12000);

	public final UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
	private boolean portsInitialized = false;
	private AxisAlignedBB bb = null;

	public SaltSeparatorTE() {
		super(14);
		module = new SaltSeparatorModule(0, this, slots)
			.fluidInput(inputTanks[0], inputTanks[1])
			.fluidOutput(outputTanks[0], outputTanks[1], outputTanks[2])
			.saltTank(saltTank);
	}

	@Override
	public String getName() {
		return "tile.salt_separator.name";
	}

	private void ensurePorts() {
		if (portsInitialized) {
			return;
		}
		portsInitialized = true;
		TilePort.PortDef[] cornerDefs = new TilePort.PortDef[] {
			TilePort.PortDef.make(xCoord + 1, yCoord, zCoord + 1, Library.POS_X, Library.POS_Z),
			TilePort.PortDef.make(xCoord + 1, yCoord, zCoord - 1, Library.POS_X, Library.NEG_Z),
			TilePort.PortDef.make(xCoord - 1, yCoord, zCoord + 1, Library.NEG_X, Library.POS_Z),
			TilePort.PortDef.make(xCoord - 1, yCoord, zCoord - 1, Library.NEG_X, Library.NEG_Z)
		};
		TilePort.PortDef[] cardinalDefs = new TilePort.PortDef[] {
			TilePort.PortDef.make(xCoord + 1, yCoord, zCoord, Library.POS_X),
			TilePort.PortDef.make(xCoord - 1, yCoord, zCoord, Library.NEG_X),
			TilePort.PortDef.make(xCoord, yCoord, zCoord + 1, Library.POS_Z),
			TilePort.PortDef.make(xCoord, yCoord, zCoord - 1, Library.NEG_Z)
		};
		TilePort.PortDef cornerCombined = TilePort.PortDef.combine(cornerDefs);
		TilePort.PortDef cardinalCombined = TilePort.PortDef.combine(cardinalDefs);

		setupPowerPorts(cornerDefs);
		this.fluidInPorts = new TilePort[] {
			new TilePort().setupOwner(this).setupPort(cornerCombined),
			new TilePort().setupOwner(this).setupPort(cornerCombined),
			new TilePort().setupOwner(this).setupPort(cardinalCombined)
		};
		this.fluidOutPorts = new TilePort[] {
			new TilePort().setupOwner(this).setupPort(cornerCombined),
			new TilePort().setupOwner(this).setupPort(cornerCombined),
			new TilePort().setupOwner(this).setupPort(cornerCombined),
			new TilePort().setupOwner(this).setupPort(cardinalCombined)
		};
	}

	public DirPos[] getConPos() {
		return new DirPos[] {
			new DirPos(xCoord + 2, yCoord, zCoord + 1, Library.POS_X),
			new DirPos(xCoord + 2, yCoord, zCoord - 1, Library.POS_X),
			new DirPos(xCoord - 2, yCoord, zCoord + 1, Library.NEG_X),
			new DirPos(xCoord - 2, yCoord, zCoord - 1, Library.NEG_X),
			new DirPos(xCoord + 1, yCoord, zCoord + 2, Library.POS_Z),
			new DirPos(xCoord - 1, yCoord, zCoord + 2, Library.POS_Z),
			new DirPos(xCoord + 1, yCoord, zCoord - 2, Library.NEG_Z),
			new DirPos(xCoord - 1, yCoord, zCoord - 2, Library.NEG_Z)
		};
	}

	public DirPos[] getConPos2() {
		return new DirPos[] {
			new DirPos(xCoord + 2, yCoord, zCoord, Library.POS_X),
			new DirPos(xCoord - 2, yCoord, zCoord, Library.NEG_X),
			new DirPos(xCoord, yCoord, zCoord + 2, Library.POS_Z),
			new DirPos(xCoord, yCoord, zCoord - 2, Library.NEG_Z)
		};
	}

	public void equilibrateMixture(Map<MSRFuel, Double> recipe) {
		FluidStack inFluid = bufferIn.getFluid();
		FluidStack saltFluid = saltTank.getFluid();
		if (inFluid == null || saltFluid == null) {
			return;
		}
		if (inFluid.amount <= 0 || saltFluid.amount <= 0) {
			return;
		}
		NBTTagCompound inMixtureNBT = MSRTEBase.nbtProtocol(inFluid.tag);
		Map<String, Double> inMixture = MSRTEBase.readMixture(inMixtureNBT);
		NBTTagCompound saltMixtureNBT = MSRTEBase.nbtProtocol(saltFluid.tag);
		Map<String, Double> saltMixture = MSRTEBase.readMixture(saltMixtureNBT);
		Map<String, Double> desiredMixture = new HashMap<String, Double>();
		for (Entry<MSRFuel, Double> entry : recipe.entrySet()) {
			desiredMixture.put(entry.getKey().name(), entry.getValue());
		}
		double ratio = inFluid.amount / (double) saltFluid.amount;
		for (Entry<String, Double> entry : inMixture.entrySet()) {
			String key = entry.getKey();
			if (desiredMixture.containsKey(key)) {
				Double curInObj = inMixture.get(key);
				if (curInObj == null || curInObj <= 0.0D) {
					continue;
				}
				double desired = desiredMixture.get(key);
				Double curSaltObj = saltMixture.get(key);
				double curSalt = curSaltObj != null ? curSaltObj : 0.0D;
				double demand = desired - curSalt;
				if (demand > 0.0D) {
					double transfer = Math.min(curInObj, demand / ratio);
					double newIn = curInObj - transfer;
					if (newIn <= 1e-12D) {
						inMixture.remove(key);
					} else {
						inMixture.put(key, newIn);
					}
					double newSalt = curSalt + transfer * ratio;
					if (Math.abs(desired - newSalt) < 1e-9D) {
						newSalt = desired;
					}
					saltMixture.put(key, newSalt);
				}
			}
		}
		inFluid.tag = MSRTEBase.writeMixture(inMixture, inMixtureNBT);
		saltFluid.tag = MSRTEBase.writeMixture(saltMixture, saltMixtureNBT);
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			ensurePorts();
			upgradeManager.checkSlots(this, slots, 2, 3);

			SaltSeparatorRecipe recipe = SaltSeparatorRecipes.INSTANCE.recipeNameMap.get(module.getRecipeName());
			if (recipe != null) {
				this.maxPower = recipe.power * 100L;
			}
			this.maxPower = BobMathUtil.max(this.power, this.maxPower, 100_000L);
			this.power = Library.chargeTEFromItems(slots, 0, power, maxPower);
			if (recipe != null && recipe.inputFluid != null) {
				for (int i = 0; i < Math.min(2, recipe.inputFluid.length); i++) {
					inputTanks[i].loadTank(4 + i, 6 + i, slots);
				}
			}
			outputTanks[0].unloadTank(8, 11, slots);
			outputTanks[1].unloadTank(9, 12, slots);
			outputTanks[2].unloadTank(10, 13, slots);

			SaltSeparatorRecipe curRecipe = this.module.getRecipe();
			saltType = (curRecipe != null && curRecipe.saltType != null) ? curRecipe.saltType : Fluids.NONE;
			concIn.setTankType(saltType);
			concOut.setTankType(saltType);

			// Update HBM power & fluid TilePorts
			receivePower();
			receiveFluid(getReceivingTanks());
			provideFluid(getSendingTanks());

			// Subscribe & provide Forge Fluid mixture pipes on corner ports
			Fluid ffSalt = CursedFluidCompat.toFF(saltType);
			if (ffSalt != null) {
				for (DirPos con : getConPos()) {
					trySubscribe(bufferIn, new FluidStack(ffSalt, 0), worldObj, con, con.getDir());
					tryProvide(bufferOut, worldObj, con, con.getDir());
				}
			}

			double speed = 1.0D;
			double pow = 1.0D;

			speed += Math.min(upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED), 3) / 3.0D;
			speed += Math.min(upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE), 3);

			pow -= Math.min(upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER), 3) * 0.25D;
			pow += Math.min(upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED), 3) * 1.0D;
			pow += Math.min(upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE), 3) * 10.0D / 3.0D;

			if (curRecipe != null) {
				if (saltTank.getCapacity() != curRecipe.saltAmount) {
					if (saltTank.getFluidAmount() > curRecipe.saltAmount) {
						saltTank.drain(saltTank.getFluidAmount() - curRecipe.saltAmount, true);
					}
					saltTank.setCapacity(curRecipe.saltAmount);
				}
				if (saltTank.getFluid() != null && saltTank.getFluidAmount() <= 0) {
					saltTank.setFluid(null);
				}
				int demand = saltTank.getCapacity() - saltTank.getFluidAmount();
				if (demand > 0 && ffSalt != null) {
					int transfer = Math.min(demand, concIn.getFill());
					if (transfer > 0) {
						concIn.setFill(concIn.getFill() - transfer);
						if (saltTank.getFluid() != null) {
							saltTank.getFluid().amount += transfer;
						} else {
							saltTank.setFluid(new FluidStack(ffSalt, transfer));
						}
					}
				} else if (demand <= 0) {
					equilibrateMixture(curRecipe.mixture);
				}
				LeafiaUtil.fillFF(bufferIn, bufferOut, bufferIn.getFluidAmount());
			}

			this.module.update(speed, pow, true, slots[1]);
			this.didProcess = this.module.didProcess;
			if (this.module.markDirty) {
				this.markDirty();
			}

			NBTTagCompound tankData = new NBTTagCompound();
			for (int i = 0; i < inputTanks.length; i++) {
				inputTanks[i].writeToNBT(tankData, "in" + i);
			}
			for (int i = 0; i < outputTanks.length; i++) {
				outputTanks[i].writeToNBT(tankData, "out" + i);
			}
			tankData.setTag("salt", saltTank.writeToNBT(new NBTTagCompound()));
			tankData.setTag("bufIn", bufferIn.writeToNBT(new NBTTagCompound()));
			tankData.setTag("bufOut", bufferOut.writeToNBT(new NBTTagCompound()));

			LeafiaPacket._start(this)
				.__write((byte) 0, this.module.getRecipeName())
				.__write((byte) 1, tankData)
				.__write((byte) 2, saltType.getID())
				.__write((byte) 3, module.progress)
				.__write((byte) 4, power)
				.__write((byte) 5, didProcess)
				.__write((byte) 6, concIn.getFill())
				.__write((byte) 7, concOut.getFill())
				.__write((byte) 8, saltTank.getCapacity())
				.__sendToAffectedClients();
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		for (int i = 0; i < inputTanks.length; i++) {
			inputTanks[i].writeToNBT(compound, "in" + i);
		}
		for (int i = 0; i < outputTanks.length; i++) {
			outputTanks[i].writeToNBT(compound, "out" + i);
		}
		compound.setTag("salt", saltTank.writeToNBT(new NBTTagCompound()));
		compound.setTag("bufIn", bufferIn.writeToNBT(new NBTTagCompound()));
		compound.setTag("bufOut", bufferOut.writeToNBT(new NBTTagCompound()));
		concIn.writeToNBT(compound, "concIn");
		concOut.writeToNBT(compound, "concOut");
		compound.setLong("power", power);
		compound.setLong("maxPower", maxPower);
		module.writeToNBT(compound);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		for (int i = 0; i < inputTanks.length; i++) {
			inputTanks[i].readFromNBT(compound, "in" + i);
		}
		for (int i = 0; i < outputTanks.length; i++) {
			outputTanks[i].readFromNBT(compound, "out" + i);
		}
		saltTank.readFromNBT(compound.getCompoundTag("salt"));
		bufferIn.readFromNBT(compound.getCompoundTag("bufIn"));
		bufferOut.readFromNBT(compound.getCompoundTag("bufOut"));
		concIn.readFromNBT(compound, "concIn");
		concOut.readFromNBT(compound, "concOut");
		power = compound.getLong("power");
		if (compound.getLong("maxPower") > 0) {
			maxPower = compound.getLong("maxPower");
		}
		module.readFromNBT(compound);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		if (bb == null) {
			bb = AxisAlignedBB.getBoundingBox(
				xCoord - 1,
				yCoord,
				zCoord - 1,
				xCoord + 2,
				yCoord + 6,
				zCoord + 2
			);
		}
		return bb;
	}

	@Override
	public long getPower() {
		return power;
	}

	@Override
	public void setPower(long l) {
		power = l;
	}

	@Override
	public long getMaxPower() {
		return maxPower;
	}

	@Override
	public boolean hasPermission(EntityPlayer player) {
		return this.isUseableByPlayer(player);
	}

	@Override
	public void receiveControl(EntityPlayer plr, NBTTagCompound data) {
		if (data.hasKey("index") && data.hasKey("selection")) {
			int index = data.getInteger("index");
			String selection = data.getString("selection");
			if (index == 0) {
				this.module.setRecipe(selection, true);
				this.markChanged();
			}
		}
	}

	@Override
	public Container provideContainer(int id, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		return new SaltSeparatorContainer(entityPlayer.inventory, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int id, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		return new SaltSeparatorGUI(entityPlayer.inventory, this);
	}

	@Override
	public String getPacketIdentifier() {
		return "SALT_SEPA";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case 0:
				module.setRecipe((String) value, false);
				break;
			case 1:
				NBTTagCompound nbt = (NBTTagCompound) value;
				for (int i = 0; i < inputTanks.length; i++) {
					inputTanks[i].readFromNBT(nbt, "in" + i);
				}
				for (int i = 0; i < outputTanks.length; i++) {
					outputTanks[i].readFromNBT(nbt, "out" + i);
				}
				saltTank.readFromNBT(nbt.getCompoundTag("salt"));
				bufferIn.readFromNBT(nbt.getCompoundTag("bufIn"));
				bufferOut.readFromNBT(nbt.getCompoundTag("bufOut"));
				break;
			case 2:
				FluidType parsed = Fluids.fromID((Integer) value);
				saltType = parsed != null ? parsed : Fluids.NONE;
				concIn.setTankType(saltType);
				concOut.setTankType(saltType);
				break;
			case 3:
				module.progress = (Double) value;
				break;
			case 4:
				power = (Long) value;
				break;
			case 5:
				didProcess = (Boolean) value;
				break;
			case 6:
				concIn.setFill((Integer) value);
				break;
			case 7:
				concOut.setFill((Integer) value);
				break;
			case 8:
				int amt = (Integer) value;
				if (amt != saltTank.getCapacity()) {
					saltTank.setCapacity(amt);
				}
				break;
			default:
				break;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}

	@Override
	public FluidTank[] getReceivingTanks() {
		return new FluidTank[] {
			inputTanks[0],
			inputTanks[1],
			concIn
		};
	}

	@Override
	public FluidTank[] getSendingTanks() {
		return new FluidTank[] {
			outputTanks[0],
			outputTanks[1],
			outputTanks[2],
			concOut
		};
	}

	@Override
	public FluidTank[] getAllTanks() {
		return new FluidTank[] {
			inputTanks[0],
			inputTanks[1],
			outputTanks[0],
			outputTanks[1],
			outputTanks[2],
			concIn,
			concOut
		};
	}

	@Override
	public net.minecraftforge.fluids.FluidTank getSendingTank(FluidStack stack) {
		return bufferOut;
	}

	@Override
	public net.minecraftforge.fluids.FluidTank getCorrespondingTank(FluidStack stack) {
		return bufferIn;
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		if (fluid == null) {
			return false;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(fluid);
		if (ntmf == Fluids.NONE || !ntmf.hasTrait(FT_LFTRCoolant.class)) {
			return false;
		}
		return bufferIn.getFluid() == null || bufferIn.getFluid().getFluid().equals(fluid);
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return fluid == null || (bufferOut.getFluid() != null && bufferOut.getFluid().getFluid().equals(fluid));
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {
			bufferIn.getInfo(),
			bufferOut.getInfo()
		};
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (resource == null || resource.getFluid() == null) {
			return 0;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(resource.getFluid());
		if (ntmf == Fluids.NONE || !ntmf.hasTrait(FT_LFTRCoolant.class)) {
			return 0;
		}
		if (bufferIn.getFluid() != null && !bufferIn.getFluid().getFluid().equals(resource.getFluid())) {
			return 0;
		}
		int space = bufferIn.getCapacity() - bufferIn.getFluidAmount();
		int accepted = Math.min(space, resource.amount);
		if (accepted <= 0) {
			return 0;
		}
		if (!doFill) {
			return accepted;
		}
		return LeafiaUtil.fillFF(new net.minecraftforge.fluids.FluidTank(resource.copy(), resource.amount), bufferIn, accepted);
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		if (resource == null || resource.getFluid() == null || bufferOut.getFluid() == null) {
			return null;
		}
		if (!bufferOut.getFluid().getFluid().equals(resource.getFluid())) {
			return null;
		}
		return bufferOut.drain(resource.amount, doDrain);
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return bufferOut.drain(maxDrain, doDrain);
	}
}
