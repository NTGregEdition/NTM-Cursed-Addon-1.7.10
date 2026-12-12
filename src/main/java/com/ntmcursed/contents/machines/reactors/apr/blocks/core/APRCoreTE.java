package com.ntmcursed.contents.machines.reactors.apr.blocks.core;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.config.MobConfig;
import com.hbm.inventory.RecipesCommon.MetaBlock;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.items.ModItems;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TilePort;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.effects.nuke.NukeLCA;
import com.ntmcursed.contents.effects.nuke.NukeLCA.ExplosionType;
import com.ntmcursed.contents.effects.torex.LCETorex;
import com.ntmcursed.contents.machines.reactors.apr.blocks.APRComponentBlock.APRComponentType;
import com.ntmcursed.contents.machines.reactors.apr.blocks.core.container.APRMainContainer;
import com.ntmcursed.contents.machines.reactors.apr.blocks.port.APRFluidIOBlock;
import com.ntmcursed.contents.machines.reactors.apr.blocks.port.APRFluidIOTE;
import com.ntmcursed.dev.LeafiaDebug.Tracker.Action;
import com.ntmcursed.dev.LeafiaDebug.Tracker.LeafiaTrackerPacket;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.machine.LCETileEntityMachineBase;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.dev.math.FiaMatrix.RotationOrder;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.eventbuses.interfaces.INotifyEventListener;
import com.ntmcursed.fluids.traits.FT_APRCoolable;
import com.ntmcursed.fluids.traits.FT_APRCoolant;
import com.ntmcursed.init.Wave1ARegistrar;
import com.ntmcursed.init.Wave3AprRegistrar;
import com.ntmcursed.llib.technical.FifthString;
import com.ntmcursed.sound.LCEAudioWrapper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;

public class APRCoreTE extends LCETileEntityMachineBase implements IGUIProvider, LeafiaPacketReceiver, IFluidStandardReceiverMK2, IFluidStandardSenderMK2, INotifyEventListener {
	public static final byte idChambers = 0;
	public static final byte idAssembled = 1;
	public static final byte idHighlight = 2;
	public static final byte idParticles = 3;
	public static final byte idParticleCap = 4;
	public static final byte idFunnel = 5;
	public static final byte idVoid = 5;
	public static final byte idFunnelDesired = 6;
	public static final byte idChamberSync = 7;
	public static final byte idPage = 8;
	public static final byte idDamage = 9;

	public static final int minChamberRadius = 6;
	public static final int maxChamberRadius = 32;

	public final Map<BlockPos, MetaBlock> mbRequirement = new HashMap<BlockPos, MetaBlock>();
	public final List<Integer> chambers = new ArrayList<Integer>();
	public boolean assembled = false;
	public int page = 0;
	public final List<APRChamber> chamberDatas = new ArrayList<APRChamber>();

	@Nullable
	public APRChamber getChamberSafely(int index) {
		if (index >= 0 && index < chamberDatas.size()) {
			return chamberDatas.get(index);
		}
		return null;
	}

	public static final int graphXSegments = 16;
	public static final int graphRefreshRate = 10;
	public int graphTimer = 0;

	private int lastOutFluidId = Integer.MIN_VALUE;

	double lerp(double a, double b, double t) {
		return a + (b - a) * t;
	}

	public static class APRChamber {
		public FluidTank input = new FluidTank(Fluids.NONE, 0);
		public FluidTank output = new FluidTank(Fluids.NONE, 0);
		public double blanketTemp = 20.0D;
		public double[] graph = new double[graphXSegments];

		public NBTTagCompound writeToNBT() {
			NBTTagCompound nbt = new NBTTagCompound();
			input.writeToNBT(nbt, "in");
			output.writeToNBT(nbt, "out");
			nbt.setDouble("temp", blanketTemp);
			return nbt;
		}

		public void readFromNBT(NBTTagCompound nbt) {
			input.readFromNBT(nbt, "in");
			output.readFromNBT(nbt, "out");
			blanketTemp = nbt.getDouble("temp");
		}
	}

	public double hullTemp = 20.0D;
	public FluidTank oxygen = new FluidTank(Fluids.NONE, 0);
	public FluidTank lox = new FluidTank(Fluids.NONE, 0);
	public double particles = 0.0D;
	public int particleCap = 0;
	public int damage = 0;
	public double rps = 0.0D;
	public double control = 10.0D;
	public double targetControl = 10.0D;
	public double lastControl = 10.0D;
	public double controlQueue = 10.0D;
	public static final double controlSpeed = 20.0D;
	public static final int maxDamage = 20 * 30;
	public int conversionInput = 1;
	public int conversionOutput = 1;

	public LCEAudioWrapper controlSnd = null;
	public LCEAudioWrapper turbineSnd = null;
	public boolean controlSoundPlaying = false;
	public int stressSoundTimer = 0;
	public double stressTimer = 300.0D;

	public APRCoreTE() {
		super(6);
	}

	public int getAvailableCycles(int in, int out, int inAmt, int outAmt, int outCap) {
		if (in <= 0 || out <= 0) {
			return 0;
		}
		int outFree = outCap - outAmt;
		return Math.min(inAmt / in, outFree / out);
	}

	protected void initAssembledData() {
		int capacity = 0;
		page = 0;
		chamberDatas.clear();
		for (Integer r : chambers) {
			int myCap = getCapacityFromRadius(r);
			APRChamber data = new APRChamber();
			data.input = new FluidTank(Fluids.NONE, myCap);
			data.output = new FluidTank(Fluids.NONE, myCap);
			chamberDatas.add(data);
			capacity += myCap;
		}
		particleCap = capacity / 10;
		setupMainTank(CursedFluids.OXYGEN_GAS);
	}

	public void onAssemble() {
		initAssembledData();
		if (worldObj != null && !worldObj.isRemote) {
			markDirty();
			writeState(LeafiaPacket._start(this)).__sendToAffectedClients();
		}
	}

	public int getCapacityFromRadius(int radius) {
		return radius * 50000;
	}

	public void setupMainTank(FluidType type) {
		int capacity = 0;
		for (Integer r : chambers) {
			capacity += getCapacityFromRadius(r);
		}
		oxygen = new FluidTank(type, capacity);
		FT_APRCoolant info = type != null ? type.getTrait(FT_APRCoolant.class) : null;
		if (info != null && info.conversion != null && info.in > 0) {
			lox = new FluidTank(info.conversion, capacity * info.out / info.in);
			conversionInput = info.in;
			conversionOutput = info.out;
		} else {
			lox = new FluidTank(Fluids.NONE, capacity);
			conversionInput = 1;
			conversionOutput = 1;
		}
		lastOutFluidId = Integer.MIN_VALUE;
		if (worldObj != null && !worldObj.isRemote) {
			destroyAllPorts();
			fluidInPorts = null;
			fluidOutPorts = null;
		}
	}

	public static double getHeatDifference(FluidType type) {
		if (type.hasTrait(FT_APRCoolant.class)) {
			FT_APRCoolant info = type.getTrait(FT_APRCoolant.class);
			return type.temperature - info.conversion.temperature;
		}
		if (type.hasTrait(FT_APRCoolable.class)) {
			FT_APRCoolable info = type.getTrait(FT_APRCoolable.class);
			return type.temperature - info.conversion.temperature;
		}
		if (type.hasTrait(FT_Coolable.class)) {
			FT_Coolable info = type.getTrait(FT_Coolable.class);
			return type.temperature - info.coolsTo.temperature;
		}
		return -1;
	}

	public static Pair<Integer, Integer> getConversionRates(FluidType type) {
		if (type.hasTrait(FT_APRCoolant.class)) {
			FT_APRCoolant info = type.getTrait(FT_APRCoolant.class);
			return new Pair<Integer, Integer>(info.in, info.out);
		}
		if (type.hasTrait(FT_APRCoolable.class)) {
			FT_APRCoolable info = type.getTrait(FT_APRCoolable.class);
			return new Pair<Integer, Integer>(info.in, info.out);
		}
		if (type.hasTrait(FT_Coolable.class)) {
			FT_Coolable info = type.getTrait(FT_Coolable.class);
			return new Pair<Integer, Integer>(info.amountReq, info.amountProduced);
		}
		return new Pair<Integer, Integer>(1, 1);
	}

	public static FluidType getConversionTo(FluidType type) {
		if (type.hasTrait(FT_APRCoolant.class)) {
			return type.getTrait(FT_APRCoolant.class).conversion;
		}
		if (type.hasTrait(FT_APRCoolable.class)) {
			return type.getTrait(FT_APRCoolable.class).conversion;
		}
		if (type.hasTrait(FT_Coolable.class)) {
			return type.getTrait(FT_Coolable.class).coolsTo;
		}
		return Fluids.NONE;
	}

	public static double getFinalHeatDifference(FluidType type) {
		double difference = 0;
		while (isValidFluid(type)) {
			difference += getHeatDifference(type);
			type = getConversionTo(type);
		}
		return difference;
	}

	public static Pair<Integer, Integer> getFinalConversionRates(FluidType type) {
		int in = 1;
		int out = 1;
		while (isValidFluid(type)) {
			Pair<Integer, Integer> rate = getConversionRates(type);
			in *= rate.getKey();
			out *= rate.getValue();
			type = getConversionTo(type);
		}
		return new Pair<Integer, Integer>(in, out);
	}

	public static FluidType getFinalConversionTo(FluidType type) {
		FluidType output = Fluids.NONE;
		while (isValidFluid(type)) {
			output = getConversionTo(type);
			type = output;
		}
		return output;
	}

	public static double getEnergy(FluidType type) {
		return getEnergy(getHeatDifference(type));
	}

	public static double getFinalEnergy(FluidType type) {
		return Math.pow(getFinalHeatDifference(type), 0.65);
	}

	public static double getEnergy(double heatDifference) {
		return Math.pow(heatDifference, 0.75);
	}

	public static double energyFor(double energy, int amount) {
		return amount * energy / 1000.0D;
	}

	public void addRPSFromEnergy(double energy) {
		if (particleCap <= 0) {
			return;
		}
		double ratio = Math.min((rps - 30.0D) / (110.0D - 30.0D), 1.0D);
		double neg = 1.0D - ratio * 0.85D;
		rps += energy / 1600.0D / Math.pow(particleCap / 30000.0D, 0.75D) * neg;
	}

	public int accountForParticles(int amt) {
		if (particleCap <= 0) {
			return 0;
		}
		return (int) (amt * (particles / particleCap));
	}

	public void addHeatFromEnergy(double energy, APRChamber chamber) {
		double ratio = (chamber.blanketTemp - 20.0D) / (8192.0D - 20.0D);
		double neg = 1.0D - ratio * 0.5D;
		double addition = energy / 100.0D * neg;
		chamber.blanketTemp += addition;
	}

	public void addHeatFromEnergy(double energy, List<APRChamber> chambers) {
		for (APRChamber chamber : chambers) {
			addHeatFromEnergy(energy, chamber);
		}
	}

	public void sortChambers() {
		Collections.sort(chambers);
	}

	static int[] toArray(List<Integer> radii) {
		int[] array = new int[radii.size()];
		for (int i = 0; i < array.length; i++) {
			array[i] = radii.get(i);
		}
		return array;
	}

	public void rebuildMBRequirement() {
		sortChambers();
		mbRequirement.clear();
		if (!chambers.isEmpty()) {
			MetaBlock plate = new MetaBlock(Wave3AprRegistrar.apr_component, APRComponentType.PLATING.ordinal());
			MetaBlock dark = new MetaBlock(Wave3AprRegistrar.apr_component, APRComponentType.PLATING_DARK.ordinal());
			MetaBlock parts = new MetaBlock(Wave3AprRegistrar.apr_component, APRComponentType.MECHANICAL.ordinal());
			int radius = chambers.get(chambers.size() - 1);
			for (int x = -radius; x <= radius; x++) {
				for (int z = -radius; z <= radius; z++) {
					BlockPos p = new BlockPos(xCoord + x, yCoord, zCoord + z);
					if (Math.sqrt((double) (x * x + z * z)) <= radius) {
						MetaBlock cover = (x == 0 || z == 0) ? dark : plate;
						if (x == 0 && z == 0) {
							cover = new MetaBlock(Wave3AprRegistrar.apr_outlet, 0);
						}
						mbRequirement.put(p.add(0, -1, 0), cover);
						mbRequirement.put(p.add(0, -2, 0), parts);
						mbRequirement.put(p.add(0, -3, 0), parts);
						mbRequirement.put(p.add(0, -4, 0), parts);
						mbRequirement.put(p.add(0, -5, 0), cover);
					}
				}
			}
			MetaBlock coil = new MetaBlock(Wave3AprRegistrar.apr_component, APRComponentType.COIL.ordinal());
			for (int x = -1; x <= 1; x++) {
				for (int y = -1; y >= -4; y--) {
					mbRequirement.put(new BlockPos(xCoord + x, yCoord + y, zCoord + 2), coil);
					mbRequirement.put(new BlockPos(xCoord + x, yCoord + y, zCoord - 2), coil);
				}
			}
			for (int z = -1; z <= 1; z++) {
				for (int y = -1; y >= -4; y--) {
					mbRequirement.put(new BlockPos(xCoord + 2, yCoord + y, zCoord + z), coil);
					mbRequirement.put(new BlockPos(xCoord - 2, yCoord + y, zCoord + z), coil);
				}
			}
			MetaBlock air = new MetaBlock(Blocks.air, 0);
			for (int x = -1; x <= 1; x++) {
				for (int z = -1; z <= 1; z++) {
					for (int y = -1; y >= -4; y--) {
						mbRequirement.put(new BlockPos(xCoord + x, yCoord + y, zCoord + z), air);
					}
				}
			}
		}
		BlockPos selfPos = new BlockPos(xCoord, yCoord, zCoord);
		for (Integer r : chambers) {
			APRCoreBlock.generateTorus(selfPos, r, mbRequirement);
		}
	}

	@Override
	public String getName() {
		return "container.apr";
	}

	@Override
	public void validate() {
		super.validate();
		if (worldObj != null && worldObj.isRemote) {
			LeafiaPacket._validate(this);
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		assembled = nbt.getBoolean("assembled");
		setChambers(nbt.getIntArray("radius"), false);
		if (chambers.isEmpty()) {
			assembled = false;
		}
		if (assembled) {
			initAssembledData();
		}
		readChamberData(nbt);
		particles = nbt.getDouble("particles");
		damage = nbt.getInteger("damage");
		if (nbt.hasKey("convIn")) {
			conversionInput = nbt.getInteger("convIn");
		}
		if (nbt.hasKey("convOut")) {
			conversionOutput = nbt.getInteger("convOut");
		}
		if (nbt.hasKey("controlC")) {
			control = nbt.getDouble("controlC");
		}
		if (nbt.hasKey("controlD")) {
			targetControl = nbt.getDouble("controlD");
		}
		page = nbt.getInteger("page");
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("assembled", assembled);
		nbt.setIntArray("radius", toArray(chambers));
		addChamberData(nbt);
		nbt.setDouble("particles", particles);
		nbt.setInteger("damage", damage);
		nbt.setInteger("convIn", conversionInput);
		nbt.setInteger("convOut", conversionOutput);
		nbt.setDouble("controlC", control);
		nbt.setDouble("controlD", targetControl);
		nbt.setInteger("page", page);
	}

	@Override
	public String getPacketIdentifier() {
		return "APR_CORE";
	}

	LeafiaPacket writeState(LeafiaPacket packet) {
		return packet.__write(idAssembled, assembled).__write(idChambers, toArray(chambers));
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		writeState(LeafiaPacket._start(this)).__sendToClient(plr);
	}

	public void requestChambers(List<Integer> edited, boolean highlightOnClose) {
		LeafiaPacket._start(this).__write(idChambers, toArray(edited)).__write(idHighlight, highlightOnClose).__sendToServer();
	}

	public void addChamberData(NBTTagCompound nbt) {
		oxygen.writeToNBT(nbt, "in");
		lox.writeToNBT(nbt, "out");
		nbt.setDouble("hull", hullTemp);
		nbt.setDouble("rps", rps);
		NBTTagList list = new NBTTagList();
		for (APRChamber data : chamberDatas) {
			list.appendTag(data.writeToNBT());
		}
		nbt.setTag("chambers", list);
	}

	public void readChamberData(NBTTagCompound nbt) {
		if (nbt.hasKey("in")) {
			oxygen.readFromNBT(nbt, "in");
		}
		if (nbt.hasKey("out")) {
			lox.readFromNBT(nbt, "out");
		}
		if (nbt.hasKey("hull")) {
			hullTemp = nbt.getDouble("hull");
		}
		if (nbt.hasKey("rps")) {
			rps = nbt.getDouble("rps");
		}
		if (nbt.hasKey("chambers")) {
			NBTTagList list = nbt.getTagList("chambers", 10);
			int count = list.tagCount();
			for (int i = 0; i < count; i++) {
				if (chamberDatas.size() > i) {
					NBTTagCompound tag = list.getCompoundTagAt(i);
					APRChamber chamber = chamberDatas.get(i);
					chamber.readFromNBT(tag);
				} else {
					break;
				}
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case idAssembled:
				assembled = (Boolean) value;
				break;
			case idChambers:
				setChambers(value, false);
				break;
			case idParticles:
				particles = (Double) value;
				break;
			case idParticleCap:
				particleCap = (Integer) value;
				break;
			case idFunnel:
				if (value instanceof Double) {
					controlQueue = (Double) value;
				}
				break;
			case idFunnelDesired:
				targetControl = (Double) value;
				break;
			case idChamberSync:
				readChamberData((NBTTagCompound) value);
				break;
			case idPage:
				page = (Integer) value;
				break;
			case idDamage:
				damage = (Integer) value;
				break;
			default:
				break;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (key == idFunnelDesired) {
			targetControl = MathHelper.clamp_double((Double) value, 10.0D, 100.0D);
		} else if (key == idChambers) {
			if (assembled) {
				return;
			}
			setChambers(value, true);
			markDirty();
			writeState(LeafiaPacket._start(this)).__sendToAffectedClients();
			rebuildMBRequirement();
		} else if (key == idHighlight && value instanceof Boolean && ((Boolean) value).booleanValue()) {
			if (mbRequirement.isEmpty() && !chambers.isEmpty()) {
				rebuildMBRequirement();
			}
			for (Entry<BlockPos, MetaBlock> entry : mbRequirement.entrySet()) {
				final BlockPos pos = entry.getKey();
				MetaBlock desired = entry.getValue();
				if (plr.capabilities.isCreativeMode) {
					worldObj.setBlock(pos.getX(), pos.getY(), pos.getZ(), desired.block, desired.meta, 3);
					continue;
				}
				if (!worldObj.isAirBlock(pos.getX(), pos.getY(), pos.getZ())) {
					if (!isValidBlock(pos)) {
						LeafiaTrackerPacket packet = new LeafiaTrackerPacket();
						packet.mode = Action.SHOW_BOX;
						packet.writer = new Consumer<LeafiaBuf>() {
							@Override
							public void accept(LeafiaBuf buf) {
								buf.writeFloat(10.0F);
								buf.writeInt(0xFF0000);
								buf.writeByte((byte) 1);
								buf.writeFifthString(new FifthString("Invalid Block"));
								buf.writePos(pos);
							}
						};
						LeafiaCustomPacket.__start(packet).__sendToClient(plr);
					}
				}
			}
		} else if (key == idPage) {
			page = Math.max(0, Math.min((Integer) value, Math.max(0, chambers.size() - 1)));
		} else if (key == idVoid && value instanceof Boolean && ((Boolean) value).booleanValue()) {
			for (APRChamber data : chamberDatas) {
				if (data.blanketTemp > 100.0D) {
					return;
				}
			}
			if (slots[0] != null) {
				return;
			}
			int req = (int) (particles / 1000.0D);
			int slot = 0;
			ItemStack[] stacks = plr.inventory.mainInventory;
			for (int i = 0; i < req; i++) {
				while (slot < stacks.length) {
					if (stacks[slot] != null && stacks[slot].getItem() == ModItems.particle_empty) {
						break;
					}
					slot++;
				}
				if (slot >= stacks.length) {
					plr.inventoryContainer.detectAndSendChanges();
					return;
				}
				if (stacks[slot] != null && stacks[slot].getItem() == ModItems.particle_empty) {
					particles -= 1000.0D;
					stacks[slot].stackSize--;
					if (stacks[slot].stackSize <= 0) {
						stacks[slot] = null;
					}
					ItemStack filled = new ItemStack(Wave1ARegistrar.particle_absorption);
					if (!plr.inventory.addItemStackToInventory(filled)) {
						plr.dropPlayerItemWithRandomChoice(filled, false);
					}
				}
			}
			plr.inventoryContainer.detectAndSendChanges();
			particles = 0.0D;
		}
	}

	public boolean checkAssembled() {
		if (chambers.isEmpty()) {
			return false;
		}
		if (mbRequirement.isEmpty()) {
			rebuildMBRequirement();
		}
		for (BlockPos bp : mbRequirement.keySet()) {
			if (!isValidBlock(bp)) {
				return false;
			}
		}
		return true;
	}

	void setChambers(Object received, boolean canReject) {
		this.chambers.clear();
		List<Integer> parsed = new ArrayList<Integer>();
		if (received instanceof int[]) {
			int[] radii = (int[]) received;
			for (int r : radii) {
				parsed.add(MathHelper.clamp_int(r, 1, maxChamberRadius));
			}
		}
		Collections.sort(parsed);
		int lastR = 0;
		for (Integer r : parsed) {
			if (r - lastR <= 3 && canReject) {
				return;
			}
			lastR = r;
		}
		this.chambers.addAll(parsed);
		rebuildMBRequirement();
	}

	AxisAlignedBB bb = null;

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		if (!assembled) {
			return INFINITE_EXTENT_AABB;
		}
		if (bb == null) {
			bb = AxisAlignedBB.getBoundingBox(
				xCoord - 3, yCoord - 2, zCoord - 3,
				xCoord + 4, yCoord + 3, zCoord + 4
			);
		}
		return bb;
	}

	@Override
	public Container provideContainer(int i, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		if (!assembled) {
			return null;
		}
		return new APRMainContainer(entityPlayer, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int i, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		if (Wave3AprRegistrar.clientBridge != null) {
			return Wave3AprRegistrar.clientBridge.provideGUI(this, entityPlayer, assembled);
		}
		return null;
	}

	@Override
	public double affectionRange() {
		return 256.0D;
	}

	public boolean isValidBlock(BlockPos pos) {
		if (worldObj == null) {
			return false;
		}
		int rx = pos.getX() - xCoord;
		int ry = pos.getY() - yCoord;
		int rz = pos.getZ() - zCoord;
		if (Math.abs(rx) <= 1 && Math.abs(rz) <= 1 && ry <= -1 && ry >= -4) {
			Block blk = worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ());
			Material mat = blk.getMaterial();
			return mat.isReplaceable() && !mat.isSolid() && !mat.isLiquid();
		}
		MetaBlock desired = mbRequirement.get(pos);
		if (desired != null) {
			Block actualBlock = worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ());
			int actualMeta = worldObj.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ());
			if (desired.block == actualBlock && desired.meta == actualMeta) {
				return true;
			}
			if (desired.block == Wave3AprRegistrar.apr_component) {
				APRComponentType desiredType = APRComponentType.byMeta(desired.meta);
				if (desiredType == APRComponentType.PLATING || desiredType == APRComponentType.PLATING_DARK) {
					if (actualBlock == Wave3AprRegistrar.apr_component) {
						APRComponentType actualType = APRComponentType.byMeta(actualMeta);
						if (actualType == APRComponentType.PLATING || actualType == APRComponentType.PLATING_DARK) {
							return true;
						}
					}
				} else if (desiredType == APRComponentType.SUPPORT) {
					if (actualBlock instanceof APRFluidIOBlock) {
						TileEntity te = worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
						if (te instanceof APRFluidIOTE) {
							((APRFluidIOTE) te).targetPos = new BlockPos(xCoord, yCoord, zCoord);
						}
						return true;
					}
				}
			}
			return false;
		}
		return true;
	}

	public static boolean isValidCoolant(FluidType type) {
		return type != null && type.hasTrait(FT_APRCoolant.class);
	}

	public static boolean isValidFluid(FluidType type) {
		if (type == null) {
			return false;
		}
		if (type.hasTrait(FT_APRCoolant.class)) {
			return true;
		}
		if (type.hasTrait(FT_APRCoolable.class)) {
			return true;
		}
		if (type.hasTrait(FT_Coolable.class)) {
			return true;
		}
		return false;
	}

	public Vec3 getRandomVector(BlockPos bp) {
		ForgeDirection face = ForgeDirection.VALID_DIRECTIONS[worldObj.rand.nextInt(6)];
		if (face == ForgeDirection.UP) {
			return Vec3.createVectorHelper(bp.getX() + worldObj.rand.nextDouble(), bp.getY() + 1.0D, bp.getZ() + worldObj.rand.nextDouble());
		} else if (face == ForgeDirection.DOWN) {
			return Vec3.createVectorHelper(bp.getX() + worldObj.rand.nextDouble(), bp.getY(), bp.getZ() + worldObj.rand.nextDouble());
		} else {
			ForgeDirection rot = face.getRotation(ForgeDirection.UP);
			double r = worldObj.rand.nextDouble() - 0.5D;
			return Vec3.createVectorHelper(
				bp.getX() + 0.5D + face.offsetX / 2.0D + rot.offsetX * r,
				bp.getY() + worldObj.rand.nextDouble(),
				bp.getZ() + 0.5D + face.offsetZ / 2.0D + rot.offsetZ * r
			);
		}
	}

	public long getPowerOutput() {
		return (long) (rps * particleCap * 100.0D / 3.0D / 20.0D / 5.0D);
	}

	public double attenuationFunc(float vol, double dist) {
		double radius = 1.0D;
		if (!chambers.isEmpty()) {
			radius = chambers.get(chambers.size() - 1);
		}
		double maxRadius = radius + 30.0D;
		double ratio = (dist - radius) / (maxRadius - radius);
		return Math.pow(1.0D - Math.min(Math.max(ratio, 0.0D), 1.0D), 2.0D) * 0.25D * vol;
	}

	protected void stopClientSounds() {
		if (controlSnd != null) {
			controlSnd.stopSound();
			controlSnd = null;
		}
		if (turbineSnd != null) {
			turbineSnd.stopSound();
			turbineSnd = null;
		}
		controlSoundPlaying = false;
	}

	@Override
	public void onChunkUnload() {
		unsubscribeFromBlockNotification();
		stopClientSounds();
		destroyAllPorts();
		fluidInPorts = null;
		fluidOutPorts = null;
		super.onChunkUnload();
	}

	@Override
	public void invalidate() {
		unsubscribeFromBlockNotification();
		stopClientSounds();
		destroyAllPorts();
		fluidInPorts = null;
		fluidOutPorts = null;
		super.invalidate();
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) {
			return;
		}
		if (worldObj.isRemote) {
			lastControl = control;
			control = controlQueue;
			if (chamberDatas.size() != chambers.size()) {
				chamberDatas.clear();
				for (int i = 0; i < chambers.size(); i++) {
					chamberDatas.add(new APRChamber());
				}
			}
			graphTimer++;
			if (graphTimer >= graphRefreshRate) {
				graphTimer = 0;
				for (APRChamber data : chamberDatas) {
					for (int i = 0; i < graphXSegments - 1; i++) {
						data.graph[i] = data.graph[i + 1];
					}
					double sub = data.blanketTemp - 20.0D;
					double t = particleCap > 0 ? particles / (double) particleCap : 0.0D;
					data.graph[graphXSegments - 1] = lerp(
						data.blanketTemp,
						sub * (worldObj.rand.nextDouble() * (sub / (8192.0D - 20.0D)) * 0.75D + 0.35D) + 20.0D,
						t
					);
				}
			}
			if (Wave3AprRegistrar.clientBridge != null) {
				Wave3AprRegistrar.clientBridge.updateClientEffects(this);
			}
			return;
		}

		subscribeToBlockNotification();

		ItemStack particleIn = slots[0];
		if (particleIn != null && particleIn.getItem() == Wave1ARegistrar.particle_absorption && particles < particleCap) {
			ItemStack stack = slots[1];
			if (stack == null || (stack.getItem() == ModItems.particle_empty && stack.stackSize < stack.getMaxStackSize())) {
				int count = stack != null ? stack.stackSize + 1 : 1;
				particleIn.stackSize--;
				if (particleIn.stackSize <= 0) {
					slots[0] = null;
				}
				particles = Math.min(particles + 1000.0D, particleCap);
				slots[1] = new ItemStack(ModItems.particle_empty, count);
				markDirty();
			}
		}

		boolean coolantChanged = LeafiaUtil.setTypeBy(oxygen, 2, 3, slots, new Function<FluidType, Boolean>() {
			@Override
			public Boolean apply(FluidType t) {
				return isValidCoolant(t);
			}
		}, oxygen.getTankType());
		if (coolantChanged) {
			setupMainTank(oxygen.getTankType());
			markDirty();
		}

		if (assembled) {
			if (Math.abs(targetControl - control) < controlSpeed / 20.0D) {
				control = targetControl;
			} else {
				control += Math.signum(targetControl - control) * (controlSpeed / 20.0D);
			}
			double highest = 0.0D;
			for (APRChamber chamber : chamberDatas) {
				highest = Math.max(highest, chamber.blanketTemp);
			}
			hullTemp = hullTemp + (highest - hullTemp) * 0.05D;
			int cycles = getAvailableCycles(
				conversionInput,
				conversionOutput,
				(int) (accountForParticles(oxygen.getFill()) / 20.0D * (control / 100.0D)),
				lox.getFill(),
				lox.getMaxFill()
			);
			if (cycles > 0) {
				oxygen.setFill(oxygen.getFill() - cycles * conversionInput);
				lox.setFill(lox.getFill() + cycles * conversionOutput);
				double fah = (cycles * conversionInput) / (double) Math.max(1, oxygen.getMaxFill());
				hullTemp = (hullTemp - 20.0D) * (1.0D - Math.pow(Math.max(fah, 0.0D), 0.25D) * 0.65D) + 20.0D;
				double energy = energyFor(getEnergy(oxygen.getTankType()), cycles * conversionInput);
				if (energy > 0.0D) {
					addRPSFromEnergy(energy);
					addHeatFromEnergy(energy, chamberDatas);
				}
			}
			if (particleCap > 0) {
				rps *= Math.pow(0.99D, 1.0D / (particleCap / 30000.0D));
			}

			int curPage = 0;
			boolean damaging = rps > 110.0D;
			double highestTemp = 0.0D;
			for (APRChamber data : chamberDatas) {
				if (curPage == page) {
					boolean chamberChanged = LeafiaUtil.setTypeBy(data.input, 4, 5, slots, new Function<FluidType, Boolean>() {
						@Override
						public Boolean apply(FluidType t) {
							return isValidFluid(t);
						}
					}, data.input.getTankType());
					if (chamberChanged) {
						data.output.setTankType(getFinalConversionTo(data.input.getTankType()));
						markDirty();
					}
				}
				Pair<Integer, Integer> rate = getFinalConversionRates(data.input.getTankType());
				int cyclesProcess = getAvailableCycles(rate.getKey(), rate.getValue(), accountForParticles(data.input.getFill()), data.output.getFill(), data.output.getMaxFill());
				if (cyclesProcess > 0) {
					data.input.setFill(data.input.getFill() - cyclesProcess * rate.getKey());
					data.output.setFill(data.output.getFill() + cyclesProcess * rate.getValue());
					double energy = energyFor(getFinalEnergy(data.input.getTankType()), cyclesProcess * rate.getKey());
					if (energy > 0.0D) {
						addRPSFromEnergy(energy);
						addHeatFromEnergy(energy, data);
					}
				}
				data.blanketTemp = (data.blanketTemp - 20.0D) * 0.998D + 20.0D;
				curPage++;
				highestTemp = Math.max(highestTemp, data.blanketTemp);
				if (data.blanketTemp > 8192.0D) {
					damaging = true;
				}
			}
			if (damaging) {
				damage++;
				if (damage > maxDamage) {
					damage = maxDamage;
					for (int i = 0; i < chambers.size() && i < chamberDatas.size(); i++) {
						if (chamberDatas.get(i).blanketTemp > 8192.0D) {
							FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D));
							mat = mat.rotate(RotationOrder.XYZ, 0.0D, worldObj.rand.nextDouble() * 360.0D, 0.0D).translate(0.0D, 0.0D, -chambers.get(i));
							worldObj.createExplosion(null, mat.getX(), mat.getY(), mat.getZ(), 8.0F, true);
						}
					}
					if (rps > 110.0D) {
						disassemble(new BlockPos(xCoord, yCoord, zCoord));
					}
				}
			} else if (highestTemp < 500.0D) {
				damage = Math.max(damage - 1, 0);
			}
			if (hullTemp > 1538.0D) {
				disassemble(new BlockPos(xCoord, yCoord, zCoord));
			}
		} else {
			rps = 0.0D;
		}

		updateCoreOutputPort();

		NBTTagCompound nbt = new NBTTagCompound();
		addChamberData(nbt);
		LeafiaPacket._start(this)
			.__write(idAssembled, assembled)
			.__write(idParticles, particles)
			.__write(idParticleCap, particleCap)
			.__write(idFunnel, control)
			.__write(idFunnelDesired, targetControl)
			.__write(idChamberSync, nbt)
			.__write(idPage, page)
			.__write(idDamage, damage)
			.__sendToAffectedClients();
	}

	private void updateCoreOutputPort() {
		int curFluidId = lox != null && lox.getTankType() != null ? lox.getTankType().getID() : -1;
		if (fluidOutPorts == null || curFluidId != lastOutFluidId) {
			destroyAllPorts();
			fluidInPorts = null;
			fluidOutPorts = null;
			setupFluidPorts(new TilePort.PortDef[] {
				TilePort.PortDef.make(xCoord, yCoord + 1, zCoord, ForgeDirection.UP)
			});
			lastOutFluidId = curFluidId;
		}
		updatePortFIFO();
	}

	@Override
	public FluidTank[] getReceivingTanks() {
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public FluidTank[] getSendingTanks() {
		return new FluidTank[] { lox };
	}

	@Override
	public FluidTank[] getAllTanks() {
		FluidTank[] tanks = new FluidTank[chamberDatas.size() * 2 + 2];
		tanks[0] = oxygen;
		tanks[1] = lox;
		for (int i = 0; i < chamberDatas.size(); i++) {
			tanks[2 + i * 2] = chamberDatas.get(i).input;
			tanks[2 + i * 2 + 1] = chamberDatas.get(i).output;
		}
		return tanks;
	}

	@Override
	public void onNeighborChange(World world, int x, int y, int z, Block neighborBlock) {
		if (world == worldObj && assembled) {
			BlockPos changed = new BlockPos(x, y, z);
			if (!isValidBlock(changed)) {
				disassemble(changed);
			}
		}
	}

	@SuppressWarnings("unchecked")
	public void disassemble(BlockPos p) {
		if (!assembled || worldObj == null || worldObj.isRemote) {
			return;
		}
		assembled = false;
		if (mbRequirement.isEmpty() && !chambers.isEmpty()) {
			rebuildMBRequirement();
		}
		boolean destructive = false;
		if (mbRequirement.containsKey(p)) {
			MetaBlock state = mbRequirement.get(p);
			if (state.block == Wave3AprRegistrar.apr_component) {
				APRComponentType type = APRComponentType.byMeta(state.meta);
				if (type == APRComponentType.SUPPORT || type == APRComponentType.HULL_ASSEMBLED) {
					destructive = true;
				}
			}
		}
		if (damage > 0) {
			destructive = true;
		}
		if (hullTemp > 1538.0D) {
			destructive = true;
		}
		if (particles <= 0.0D) {
			destructive = false;
		}
		if (destructive) {
			if (hullTemp > 1538.0D) {
				for (Entry<BlockPos, MetaBlock> entry : mbRequirement.entrySet()) {
					MetaBlock state = entry.getValue();
					if (state.block == Wave3AprRegistrar.apr_component) {
						APRComponentType type = APRComponentType.byMeta(state.meta);
						if (type == APRComponentType.SUPPORT || type == APRComponentType.HULL_ASSEMBLED) {
							if (worldObj.rand.nextBoolean()) {
								BlockPos k = entry.getKey();
								worldObj.setBlock(k.getX(), k.getY(), k.getZ(), Wave3AprRegistrar.apr_component, APRComponentType.HULL.ordinal(), 3);
								EntityItem drop = new EntityItem(
									worldObj,
									k.getX() + 0.5D,
									k.getY() + 0.5D,
									k.getZ() + 0.5D,
									new ItemStack(Wave1ARegistrar.blanket_mysticite)
								);
								worldObj.spawnEntityInWorld(drop);
							}
						}
					}
				}
			}
			double radius = 22.0D + (particles - 30000.0D) / 600.0D / 5.0D;
			worldObj.playSoundEffect(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D, "hbm:block.rbmk_explosion", 100.0F, 1.0F);
			LCETorex.statFacEndo(worldObj, p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, (float) radius);
			NukeLCA nuke = NukeLCA.statFac(worldObj, (int) radius, p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D)
				.setExplosionType(ExplosionType.ENDOTHERMIC);
			worldObj.spawnEntityInWorld(nuke);
			AxisAlignedBB range = AxisAlignedBB.getBoundingBox(
				p.getX(), p.getY(), p.getZ(),
				p.getX() + 1, p.getY() + 1, p.getZ() + 1
			).expand(200.0D, 200.0D, 200.0D);
			List<EntityPlayer> players = worldObj.getEntitiesWithinAABB(EntityPlayer.class, range);
			for (EntityPlayer player : players) {
				if (MobConfig.enableElementals) {
					player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).setBoolean("radMark", true);
				}
			}
		}
		markDirty();
		writeState(LeafiaPacket._start(this)).__sendToAffectedClients();
	}
}
