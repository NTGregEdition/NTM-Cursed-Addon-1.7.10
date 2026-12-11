package com.ntmcursed.contents.machines.misc.heatex;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.inventory.fluid.trait.FT_Coolable.CoolingType;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingStep;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.contents.machines.misc.heatex.container.CoolantHeatexContainer;
import com.ntmcursed.contents.machines.misc.heatex.container.CoolantHeatexGUI;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFReceiver;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.fluids.traits.FT_LFTRCoolant;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Tile entity for the Coolant Heat Exchanger supporting both Forge Fluid (FF) LFTR salts and NTMF coolable fluids.
 */
public class CoolantHeatexTE extends TileEntityMachineBase implements LeafiaPacketReceiver, IGUIProvider,
		IFluidHandler, IEnergyReceiverMK2, IFluidStandardReceiverMK2, IFFReceiver, IFluidStandardSenderMK2, IFFProvider {

	public long power;
	public static long powerConsumption = 5;
	public static long maxPower = 10_000;
	public float spin;
	public float lastSpin;
	public boolean ntmfMode = false;
	public int amountToCool = 24_000;
	public int tickDelay = 1;
	public int heatEnergy = 0;
	public int coolantMode = 2;

	public static final FluidType[] coolants = new FluidType[] {
		Fluids.AIR,
		Fluids.WATER,
		Fluids.COOLANT
	};
	public static final FluidType[] hot_coolants = new FluidType[] {
		CursedFluids.HOT_AIR,
		CursedFluids.HOT_WATER,
		Fluids.COOLANT_HOT
	};

	public FluidType inputFilter = CursedFluids.FLUORIDE;
	public FluidType outputFilter = CursedFluids.FLUORIDE;
	public static final int capacity = 2_400_000;

	public net.minecraftforge.fluids.FluidTank ff_inputA = new net.minecraftforge.fluids.FluidTank(capacity);
	public net.minecraftforge.fluids.FluidTank ff_outputA = new net.minecraftforge.fluids.FluidTank(capacity);
	public FluidTank ntmf_inputA = new FluidTank(inputFilter, capacity);
	public FluidTank ntmf_outputA = new FluidTank(outputFilter, capacity);
	public FluidTank ntmf_inputB = new FluidTank(Fluids.COOLANT, capacity);
	public FluidTank ntmf_outputB = new FluidTank(Fluids.COOLANT_HOT, capacity);

	private TilePort.PortDef[] cachedPorts = null;
	private int cachedMeta = -1;
	private AxisAlignedBB bb = null;

	public CoolantHeatexTE() {
		super(2);
	}

	public void updateCoolantMode() {
		coolantMode = Math.floorMod(coolantMode, coolants.length);
		FluidType input = coolants[coolantMode];
		FluidType output = hot_coolants[coolantMode];
		ntmf_inputB = changeFluidType(ntmf_inputB, input);
		ntmf_outputB = changeFluidType(ntmf_outputB, output);
	}

	public boolean isValidFluid(FluidType type) {
		if (type == null || type == Fluids.NONE) {
			return false;
		}
		FT_Coolable coolable = getCoolable(type);
		return (coolable != null) || type.hasTrait(FT_LFTRCoolant.class);
	}

	public void updateResource() {
		if (inputFilter == null) {
			return;
		}
		if (!ntmf_inputA.getTankType().equals(inputFilter)) {
			FT_Coolable coolable = getCoolable(inputFilter);
			if (inputFilter.hasTrait(FT_LFTRCoolant.class)) {
				outputFilter = inputFilter;
			} else if (coolable != null) {
				if (coolable.getEfficiency(CoolingType.HEATEXCHANGER) > 0) {
					outputFilter = coolable.coolsTo;
				} else {
					return;
				}
			} else {
				return;
			}
			ntmf_inputA = changeFluidType(ntmf_inputA, inputFilter);
			ntmf_outputA = changeFluidType(ntmf_outputA, outputFilter);
			changeFluidType(ff_inputA, inputFilter);
			changeFluidType(ff_outputA, outputFilter);
		}
	}

	public void changeFluidType(net.minecraftforge.fluids.FluidTank tank, FluidType type) {
		if (tank.getFluid() == null) {
			return;
		}
		FluidType currentType = CursedFluidCompat.fromFF(tank.getFluid().getFluid());
		if (currentType == null || !currentType.equals(type)) {
			tank.drain(capacity * 2, true);
		}
	}

	public FluidTank changeFluidType(FluidTank tank, FluidType type) {
		if (!tank.getTankType().equals(type)) {
			return new FluidTank(type, tank.getMaxFill());
		}
		return tank;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("power")) {
			power = compound.getLong("power");
		}
		if (compound.hasKey("ntmfMode")) {
			ntmfMode = compound.getBoolean("ntmfMode");
		}
		if (compound.hasKey("coolantMode")) {
			coolantMode = Math.floorMod(compound.getInteger("coolantMode"), coolants.length);
		}
		if (compound.hasKey("inputFilter")) {
			FluidType f = Fluids.fromID(compound.getInteger("inputFilter"));
			if (f != null && f != Fluids.NONE && isValidFluid(f)) {
				inputFilter = f;
			}
		}
		updateResource();
		updateCoolantMode();
		if (compound.hasKey("ntmf_inputB")) {
			ntmf_inputB.readFromNBT(compound, "ntmf_inputB");
			ntmf_outputB.readFromNBT(compound, "ntmf_outputB");
		}
		if (compound.hasKey("ntmf_inputA")) {
			ntmf_inputA.readFromNBT(compound, "ntmf_inputA");
			ntmf_outputA.readFromNBT(compound, "ntmf_outputA");
		}
		if (compound.hasKey("ff_inputA")) {
			ff_inputA.readFromNBT(compound.getCompoundTag("ff_inputA"));
			ff_outputA.readFromNBT(compound.getCompoundTag("ff_outputA"));
		}
		if (compound.hasKey("cycle")) {
			amountToCool = Math.max(1, compound.getInteger("cycle"));
		}
		if (compound.hasKey("delay")) {
			tickDelay = Math.max(1, compound.getInteger("delay"));
		}
		if (compound.hasKey("heatEnergy")) {
			heatEnergy = compound.getInteger("heatEnergy");
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setLong("power", power);
		compound.setBoolean("ntmfMode", ntmfMode);
		compound.setInteger("coolantMode", coolantMode);
		ntmf_inputA.writeToNBT(compound, "ntmf_inputA");
		ntmf_outputA.writeToNBT(compound, "ntmf_outputA");
		ntmf_inputB.writeToNBT(compound, "ntmf_inputB");
		ntmf_outputB.writeToNBT(compound, "ntmf_outputB");
		compound.setTag("ff_inputA", ff_inputA.writeToNBT(new NBTTagCompound()));
		compound.setTag("ff_outputA", ff_outputA.writeToNBT(new NBTTagCompound()));
		compound.setInteger("inputFilter", inputFilter.getID());
		compound.setInteger("cycle", amountToCool);
		compound.setInteger("delay", tickDelay);
		compound.setInteger("heatEnergy", heatEnergy);
		super.writeToNBT(compound);
	}

	protected TilePort.PortDef[] getPorts() {
		int meta = this.getBlockMetadata();
		if (meta < 12) {
			return null;
		}
		if (cachedPorts == null || cachedMeta != meta) {
			cachedMeta = meta;
			cachedPorts = TilePortShapes.condenser(xCoord, yCoord, zCoord, meta);
		}
		return cachedPorts;
	}

	public DirPos[] getConPos() {
		int meta = this.getBlockMetadata();
		if (meta < 12) {
			return new DirPos[0];
		}
		ForgeDirection dir = ForgeDirection.getOrientation(meta - 10);
		ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

		return new DirPos[] {
			new DirPos(xCoord + rot.offsetX * 4, yCoord + 1, zCoord + rot.offsetZ * 4, rot),
			new DirPos(xCoord - rot.offsetX * 4, yCoord + 1, zCoord - rot.offsetZ * 4, rot.getOpposite()),
			new DirPos(xCoord + dir.offsetX * 2 - rot.offsetX, yCoord + 1, zCoord + dir.offsetZ * 2 - rot.offsetZ, dir),
			new DirPos(xCoord + dir.offsetX * 2 + rot.offsetX, yCoord + 1, zCoord + dir.offsetZ * 2 + rot.offsetZ, dir),
			new DirPos(xCoord - dir.offsetX * 2 - rot.offsetX, yCoord + 1, zCoord - dir.offsetZ * 2 - rot.offsetZ, dir.getOpposite()),
			new DirPos(xCoord - dir.offsetX * 2 + rot.offsetX, yCoord + 1, zCoord - dir.offsetZ * 2 + rot.offsetZ, dir.getOpposite())
		};
	}

	public void subscribeToAllAround() {
		if ((fluidInPorts != null && fluidInPorts.length != getReceivingTanks().length)
				|| (fluidOutPorts != null && fluidOutPorts.length != getSendingTanks().length)) {
			destroyAllPorts();
			powerPorts = null;
			fluidInPorts = null;
			fluidOutPorts = null;
		}
		TilePort.PortDef[] ports = getPorts();
		if (ports != null) {
			setupAllPorts(ports);
			updatePortPIFIFO();
		}
		if (!ntmfMode) {
			Fluid ffIn = CursedFluidCompat.toFF(inputFilter);
			if (ffIn != null) {
				FluidStack defaultStack = new FluidStack(ffIn, 0);
				for (DirPos dirPos : getConPos()) {
					trySubscribe(ff_inputA, defaultStack, worldObj, dirPos, dirPos.getDir());
				}
			}
		}
	}

	public void sendFluidToAll() {
		if (!ntmfMode) {
			for (DirPos dirPos : getConPos()) {
				tryProvide(ff_outputA, worldObj, dirPos, dirPos.getDir());
			}
		}
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			this.power = Library.chargeTEFromItems(slots, 1, power, maxPower);
			ItemStack filterStack = slots[0];
			if (filterStack != null && filterStack.getItem() instanceof IItemFluidIdentifier) {
				IItemFluidIdentifier id = (IItemFluidIdentifier) filterStack.getItem();
				FluidType type = id.getType(worldObj, xCoord, yCoord, zCoord, filterStack);
				if (isValidFluid(type)) {
					inputFilter = type;
					updateResource();
				}
			}
			subscribeToAllAround();
			if (heatEnergy <= getHeatRequired() * capacity) {
				if (power >= powerConsumption) {
					power -= powerConsumption;
					if (ntmfMode) {
						tryConvert();
					} else {
						tryConvertFF();
					}
				}
			}
			tryConvertB();
			sendFluidToAll();
			buildSyncPacket().__sendToAffectedClients();
			markChanged();
		} else {
			this.lastSpin = this.spin;
			if (power >= powerConsumption) {
				this.spin += 15.0F;
				if (this.spin >= 360.0F) {
					this.spin -= 360.0F;
					this.lastSpin -= 360.0F;
				}
			}
		}
	}

	private LeafiaPacket buildSyncPacket() {
		NBTTagCompound fluidTags = new NBTTagCompound();
		ntmf_inputB.writeToNBT(fluidTags, "ntmf_inputB");
		ntmf_outputB.writeToNBT(fluidTags, "ntmf_outputB");
		if (ntmfMode) {
			ntmf_inputA.writeToNBT(fluidTags, "ntmf_inputA");
			ntmf_outputA.writeToNBT(fluidTags, "ntmf_outputA");
		} else {
			fluidTags.setTag("ff_inputA", ff_inputA.writeToNBT(new NBTTagCompound()));
			fluidTags.setTag("ff_outputA", ff_outputA.writeToNBT(new NBTTagCompound()));
		}
		return LeafiaPacket._start(this)
			.__write(0, power)
			.__write(1, ntmfMode)
			.__write(2, coolantMode)
			.__write(3, fluidTags)
			.__write(4, inputFilter.getID())
			.__write(5, outputFilter.getID())
			.__write(6, amountToCool)
			.__write(7, tickDelay);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		if (bb == null) {
			bb = AxisAlignedBB.getBoundingBox(
				xCoord - 3,
				yCoord,
				zCoord - 3,
				xCoord + 4,
				yCoord + 3,
				zCoord + 4
			);
		}
		return bb;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public double getMaxRenderDistanceSquared() {
		return 65536.0D;
	}

	static final FT_Heatable virtualft_air = new FT_Heatable().addStep(50, 2, CursedFluids.HOT_AIR, 3).setEff(HeatingType.BOILER, 1.0D);
	static final FT_Heatable virtualft_water = new FT_Heatable().addStep(70, 1, CursedFluids.HOT_WATER, 1).setEff(HeatingType.BOILER, 1.0D);
	static final FT_Coolable virtualft_lps = new FT_Coolable(Fluids.WATER, 1, 1, 20).setEff(CoolingType.HEATEXCHANGER, 1.0D);

	FT_Heatable getHeatable(FluidType fluid) {
		if (fluid == null) {
			return null;
		}
		if (fluid.equals(Fluids.AIR)) {
			return virtualft_air;
		}
		if (fluid.equals(Fluids.WATER)) {
			return virtualft_water;
		}
		return fluid.getTrait(FT_Heatable.class);
	}

	FT_Coolable getCoolable(FluidType fluid) {
		if (fluid == null) {
			return null;
		}
		if (fluid.equals(Fluids.SPENTSTEAM)) {
			return virtualft_lps;
		}
		if (fluid.hasTrait(FT_Coolable.class)) {
			FT_Coolable trait = fluid.getTrait(FT_Coolable.class);
			if (trait.getEfficiency(CoolingType.HEATEXCHANGER) > 0) {
				return trait;
			}
		}
		return null;
	}

	double getHeatRequired() {
		FT_Heatable heatable = getHeatable(coolants[coolantMode]);
		if (heatable == null) {
			return 0.0D;
		}
		HeatingStep step = heatable.getFirstStep();
		if (step == null || step.amountProduced <= 0) {
			return 0.0D;
		}
		return step.heatReq / (double) step.amountProduced * step.amountReq;
	}

	protected void tryConvertB() {
		FT_Heatable trait = getHeatable(coolants[coolantMode]);
		if (trait != null && trait.getEfficiency(HeatingType.BOILER) > 0) {
			HeatingStep entry = trait.getFirstStep();
			if (entry == null || entry.amountReq <= 0 || entry.amountProduced <= 0 || entry.heatReq <= 0) {
				return;
			}
			int inputOps = ntmf_inputB.getFill() / entry.amountReq;
			int outputOps = (ntmf_outputB.getMaxFill() - ntmf_outputB.getFill()) / entry.amountProduced;
			int heatOps = this.heatEnergy / entry.heatReq;

			int ops = Math.min(inputOps, Math.min(outputOps, heatOps));
			if (ops <= 0) {
				return;
			}

			ntmf_inputB.setFill(ntmf_inputB.getFill() - entry.amountReq * ops);
			ntmf_outputB.setFill(ntmf_outputB.getFill() + entry.amountProduced * ops);
			heatEnergy -= entry.heatReq * ops;
			this.markDirty();
		}
	}

	protected void tryConvert() {
		FT_Coolable trait = getCoolable(inputFilter);
		if (trait == null || trait.amountReq <= 0 || trait.amountProduced <= 0) {
			return;
		}
		if (tickDelay < 1) {
			tickDelay = 1;
		}
		if (worldObj.getTotalWorldTime() % tickDelay != 0) {
			return;
		}

		int inputOps = ntmf_inputA.getFill() / trait.amountReq;
		int outputOps = (ntmf_outputA.getMaxFill() - ntmf_outputA.getFill()) / trait.amountProduced;
		int opCap = this.amountToCool;

		int ops = Math.min(inputOps, Math.min(outputOps, opCap));
		if (ops <= 0) {
			return;
		}
		ntmf_inputA.setFill(ntmf_inputA.getFill() - trait.amountReq * ops);
		ntmf_outputA.setFill(ntmf_outputA.getFill() + trait.amountProduced * ops);
		this.heatEnergy += (int) (trait.heatEnergy * ops * trait.getEfficiency(CoolingType.HEATEXCHANGER));
		this.markDirty();
	}

	protected void tryConvertFF() {
		if (tickDelay < 1) {
			tickDelay = 1;
		}
		if (worldObj.getTotalWorldTime() % tickDelay != 0) {
			return;
		}

		Fluid ffOut = CursedFluidCompat.toFF(outputFilter);
		if (ff_outputA.getFluid() == null && ffOut == null) {
			return;
		}

		int amountReq;
		int amountProduced;
		int heat;
		double efficiency = 1.0D;
		FluidStack stack1 = ff_outputA.getFluid() != null ? ff_outputA.getFluid() : new FluidStack(ffOut, 1);

		FT_Coolable trait = getCoolable(inputFilter);
		if (trait != null) {
			amountReq = trait.amountReq;
			amountProduced = trait.amountProduced;
			heat = trait.heatEnergy;
			efficiency = trait.getEfficiency(CoolingType.HEATEXCHANGER);
		} else if (inputFilter.hasTrait(FT_LFTRCoolant.class)) {
			amountProduced = 1;
			amountReq = 1;
			FluidStack stack = ff_inputA.getFluid();
			if (stack != null) {
				NBTTagCompound compound = MSRTEBase.nbtProtocol(stack.tag);
				double h = compound.getDouble("heat");
				NBTTagCompound outTag = (NBTTagCompound) compound.copy();
				outTag.setDouble("heat", 0.0D);
				heat = (int) (h * 2.0D);
				stack1 = new FluidStack(stack.getFluid(), stack.amount, outTag);
			} else {
				return;
			}
		} else {
			return;
		}

		if (amountReq <= 0 || amountProduced <= 0) {
			return;
		}

		int inputOps = ff_inputA.getFluidAmount() / amountReq;
		int outputOps = (ff_outputA.getCapacity() - ff_outputA.getFluidAmount()) / amountProduced;
		int opCap = this.amountToCool;

		int ops = Math.min(inputOps, Math.min(outputOps, opCap));
		if (ops <= 0) {
			return;
		}

		ff_inputA.drain(amountReq * ops, true);
		FluidStack produced = new FluidStack(stack1, amountProduced * ops);
		net.minecraftforge.fluids.FluidTank tank = new net.minecraftforge.fluids.FluidTank(produced, produced.amount);
		LeafiaUtil.fillFF(tank, ff_outputA, amountProduced * ops);
		this.heatEnergy += (int) (heat * ops * efficiency);
		this.markDirty();
	}

	@Override
	public String getName() {
		return "container.coolant_heatex";
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (stack == null) {
			return false;
		}
		if (slot == 0) {
			return stack.getItem() instanceof IItemFluidIdentifier;
		}
		if (slot == 1) {
			return isBattery(stack);
		}
		return false;
	}

	@Override
	public Container provideContainer(int id, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		return new CoolantHeatexContainer(entityPlayer.inventory, this);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public Object provideGUI(int id, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		return new CoolantHeatexGUI(entityPlayer.inventory, this);
	}

	@Override
	public String getPacketIdentifier() {
		return "C_HEATEX";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case 0:
				power = (Long) value;
				break;
			case 1:
				ntmfMode = (Boolean) value;
				break;
			case 2:
				coolantMode = Math.floorMod((Integer) value, coolants.length);
				break;
			case 3:
				NBTTagCompound tag = (NBTTagCompound) value;
				ntmf_inputB.readFromNBT(tag, "ntmf_inputB");
				ntmf_outputB.readFromNBT(tag, "ntmf_outputB");
				if (tag.hasKey("ntmf_inputA")) {
					ntmf_inputA.readFromNBT(tag, "ntmf_inputA");
					ntmf_outputA.readFromNBT(tag, "ntmf_outputA");
				}
				if (tag.hasKey("ff_inputA")) {
					ff_inputA.readFromNBT(tag.getCompoundTag("ff_inputA"));
					ff_outputA.readFromNBT(tag.getCompoundTag("ff_outputA"));
				}
				break;
			case 4: {
				FluidType parsed = Fluids.fromID((Integer) value);
				if (parsed != null) {
					inputFilter = parsed;
				}
				break;
			}
			case 5: {
				FluidType parsed = Fluids.fromID((Integer) value);
				if (parsed != null) {
					outputFilter = parsed;
				}
				break;
			}
			case 6:
				amountToCool = (Integer) value;
				break;
			case 7:
				tickDelay = (Integer) value;
				break;
			default:
				break;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		switch (key) {
			case 0:
				if ((Boolean) value) {
					coolantMode = Math.floorMod(coolantMode + 1, coolants.length);
					updateCoolantMode();
				} else {
					ntmfMode = !ntmfMode;
				}
				this.markDirty();
				break;
			case 1:
				amountToCool = Math.max(1, (Integer) value);
				this.markDirty();
				break;
			case 2:
				tickDelay = Math.max(1, (Integer) value);
				this.markDirty();
				break;
			default:
				break;
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		buildSyncPacket().__sendToClient(plr);
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		if (ntmfMode || fluid == null) {
			return false;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(fluid);
		if (ntmf == null || ntmf == Fluids.NONE || !ntmf.equals(inputFilter)) {
			return false;
		}
		return ff_inputA.getFluid() == null || ff_inputA.getFluid().getFluid().equals(fluid);
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[] {
			ff_inputA.getInfo(),
			ff_outputA.getInfo()
		};
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (ntmfMode || resource == null || resource.getFluid() == null) {
			return 0;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(resource.getFluid());
		if (ntmf == null || ntmf == Fluids.NONE || !ntmf.equals(inputFilter)) {
			return 0;
		}
		if (ff_inputA.getFluid() != null && !ff_inputA.getFluid().getFluid().equals(resource.getFluid())) {
			return 0;
		}
		int space = ff_inputA.getCapacity() - ff_inputA.getFluidAmount();
		int accepted = Math.min(space, resource.amount);
		if (accepted <= 0) {
			return 0;
		}
		if (!doFill) {
			return accepted;
		}
		return LeafiaUtil.fillFF(new net.minecraftforge.fluids.FluidTank(resource.copy(), resource.amount), ff_inputA, accepted);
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
	public FluidTank[] getReceivingTanks() {
		if (ntmfMode) {
			return new FluidTank[] { ntmf_inputA, ntmf_inputB };
		}
		return new FluidTank[] { ntmf_inputB };
	}

	@Override
	public FluidTank[] getSendingTanks() {
		if (ntmfMode) {
			return new FluidTank[] { ntmf_outputA, ntmf_outputB };
		}
		return new FluidTank[] { ntmf_outputB };
	}

	@Override
	public FluidTank[] getAllTanks() {
		if (ntmfMode) {
			return new FluidTank[] { ntmf_inputA, ntmf_inputB, ntmf_outputA, ntmf_outputB };
		}
		return new FluidTank[] { ntmf_inputB, ntmf_outputB };
	}

	@Override
	public net.minecraftforge.fluids.FluidTank getCorrespondingTank(FluidStack stack) {
		if (stack == null || stack.getFluid() == null) {
			return null;
		}
		FluidType type = CursedFluidCompat.fromFF(stack.getFluid());
		if (inputFilter != null && inputFilter.equals(type)) {
			return ff_inputA;
		}
		return null;
	}

	@Override
	public net.minecraftforge.fluids.FluidTank getSendingTank(FluidStack stack) {
		return ff_outputA;
	}
}
