package com.ntmcursed.contents.machines.reactors.pwr;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.fluid.CoriumFinite;
import com.hbm.config.MobConfig;
import com.hbm.explosion.ExplosionNT;
import com.hbm.explosion.ExplosionNT.ExAttrib;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.fluid.trait.FT_Heatable.HeatingStep;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.Tuple.Triplet;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.contents.machines.reactors.pwr.IPWRWreckBridge.WreckErosion;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentEntity;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRChannelBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRConductorBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementTE;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.net.ShakecamPacket;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockMycelium;
import net.minecraft.block.BlockSand;
import net.minecraft.block.BlockStone;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import javax.annotation.Nullable;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class PWRData implements LeafiaPacketReceiver {
	public BlockPos corePos;
	public final FluidTank[] tanks;
	public final FluidType[] tankTypes;
	public int coolantId = Fluids.COOLANT.getID();
	public int compression = 0;
	public int coriums = 0;
	public double masterControl = 0.25;
	public final Map<String, Double> controlDemand = new HashMap<String, Double>();
	public int toughness = 16_000;

	public Set<BlockPos> members = new HashSet<BlockPos>();
	public Set<BlockPos> controls = new HashSet<BlockPos>();
	public Set<BlockPos> fuels = new HashSet<BlockPos>();
	public LeafiaSet<BlockPos> projection = new LeafiaSet<BlockPos>();

	public TileEntity companion;
	public final ItemStack[] resourceContainer = new ItemStack[3];
	public final IInventory resourceInventory;
	public Object remoteContainer = new Object();
	public int remoteSize = 0;
	public double multiplier = 1;
	public int lastChannels = 0;
	public int lastConductors = 0;

	boolean valid = false;
	float timeToDrainMalcoolant = 15;
	public int warnTicks = 0;
	public double stressTimer = 300;
	public double spendAccum = 0;
	int boilingAccum = 0;
	public static final double transferMultiplier = 12;
	public static final int boilingDivision = 96;

	boolean exploded = false;
	World explodeWorld = null;
	final Map<BlockPos, Block> coriumTypes = new HashMap<BlockPos, Block>();

	public PWRData(TileEntity entity) {
		tanks = new FluidTank[]{
			new FluidTank(Fluids.COOLANT, 128_000),
			new FluidTank(Fluids.COOLANT_HOT, 128_000),
			new FluidTank(CursedFluids.COOLANT_MAL, 16_000),

			// Integrated Boilers
			new FluidTank(Fluids.WATER, 512_000),
			new FluidTank(Fluids.STEAM, 256_000),

			// OCCS
			new FluidTank(Fluids.WATER, 0),
			new FluidTank(Fluids.WATER, 0),
			new FluidTank(Fluids.SPENTSTEAM, 0)
		};
		tankTypes = new FluidType[]{
			Fluids.COOLANT,
			Fluids.COOLANT_HOT,
			CursedFluids.COOLANT_MAL,

			Fluids.WATER,
			Fluids.STEAM
		};
		this.companion = entity;
		this.corePos = new BlockPos(companion.xCoord, companion.yCoord, companion.zCoord);
		this.resourceInventory = new ResourceInventory();
	}

	private class ResourceInventory implements IInventory {
		@Override
		public int getSizeInventory() {
			return resourceContainer.length;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			return (slot >= 0 && slot < resourceContainer.length) ? resourceContainer[slot] : null;
		}

		@Override
		public ItemStack decrStackSize(int slot, int count) {
			if (slot < 0 || slot >= resourceContainer.length || resourceContainer[slot] == null) {
				return null;
			}
			ItemStack result;
			if (resourceContainer[slot].stackSize <= count) {
				result = resourceContainer[slot];
				resourceContainer[slot] = null;
			} else {
				result = resourceContainer[slot].splitStack(count);
				if (resourceContainer[slot].stackSize == 0) {
					resourceContainer[slot] = null;
				}
			}
			onSlotChanged(slot);
			return result;
		}

		@Override
		public ItemStack getStackInSlotOnClosing(int slot) {
			if (slot >= 0 && slot < resourceContainer.length && resourceContainer[slot] != null) {
				ItemStack stack = resourceContainer[slot];
				resourceContainer[slot] = null;
				return stack;
			}
			return null;
		}

		@Override
		public void setInventorySlotContents(int slot, ItemStack stack) {
			if (slot < 0 || slot >= resourceContainer.length) {
				return;
			}
			resourceContainer[slot] = stack;
			if (stack != null && stack.stackSize > getInventoryStackLimit()) {
				stack.stackSize = getInventoryStackLimit();
			}
			onSlotChanged(slot);
		}

		private void onSlotChanged(int slot) {
			markDirty();
			if (slot == 0) {
				updateCoolantTypeFromItem(resourceContainer[0]);
			}
		}

		@Override
		public String getInventoryName() {
			return "pwr.resources";
		}

		@Override
		public boolean hasCustomInventoryName() {
			return false;
		}

		@Override
		public int getInventoryStackLimit() {
			return 64;
		}

		@Override
		public void markDirty() {
			if (companion != null) {
				companion.markDirty();
			}
		}

		@Override
		public boolean isUseableByPlayer(EntityPlayer player) {
			return companion == null || !companion.isInvalid();
		}

		@Override
		public void openInventory() {
		}

		@Override
		public void closeInventory() {
		}

		@Override
		public boolean isItemValidForSlot(int slot, ItemStack stack) {
			return true;
		}
	}

	private static boolean isValidPos(BlockPos pos) {
		return pos.getY() >= 0 && pos.getY() < 256
			&& pos.getX() >= -30000000 && pos.getZ() >= -30000000
			&& pos.getX() < 30000000 && pos.getZ() < 30000000;
	}

	private static int fillTank(FluidTank tank, FluidType type, int amount, boolean doFill) {
		if (tank == null || type == null || amount <= 0 || tank.getTankType() != type) {
			return 0;
		}
		int accepted = Math.min(amount, Math.max(0, tank.getMaxFill() - tank.getFill()));
		if (doFill && accepted > 0) {
			tank.setFill(tank.getFill() + accepted);
		}
		return accepted;
	}

	@Nullable
	private static FluidStack drainTank(FluidTank tank, int maxDrain, boolean doDrain) {
		if (tank == null || maxDrain <= 0 || tank.getFill() <= 0) {
			return null;
		}
		int drained = Math.min(maxDrain, tank.getFill());
		FluidStack out = new FluidStack(tank.getTankType(), drained);
		if (doDrain) {
			tank.setFill(tank.getFill() - drained);
		}
		return out;
	}

	PWRComponentBlock getPWRBlock(World world, BlockPos pos) {
		Block block = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
		if (block instanceof PWRComponentBlock) {
			return (PWRComponentBlock) block;
		}
		return null;
	}

	PWRComponentEntity getPWREntity(World world, BlockPos pos) {
		PWRComponentBlock pwr = getPWRBlock(world, pos);
		if (pwr != null) {
			return pwr.getPWR(world, pos);
		}
		return null;
	}

	PWRComponentBlock getPWRComponent(World world, BlockPos pos) {
		PWRComponentBlock block = getPWRBlock(world, pos);
		if (block == null) return null;
		return block.tileEntityShouldCreate(world, pos) ? block : null;
	}

	public void onDiagnosis(World world) {
		if (!world.isRemote) {
			int slots = 0;
			for (BlockPos pos : projection) {
				PWRComponentBlock block = getPWRComponent(world, pos);
				if (block instanceof PWRElementBlock) {
					slots++;
				}
			}
			if (remoteSize != slots) {
				remoteContainer = new Object();
				remoteSize = slots;
			}
			tanks[5] = resizeTank(tanks[5], fuels.size() * 150 * 5);
			tanks[6] = resizeTank(tanks[6], fuels.size() * 150 * 5);
			tanks[7] = resizeTank(tanks[7], fuels.size() * 150 * 5);
			for (FluidTank tank : tanks) {
				if (tank.getFill() > tank.getMaxFill()) {
					tank.setFill(tank.getMaxFill());
				}
			}
			addDataToPacket(LeafiaPacket._start(companion), this).__sendToAffectedClients();
		}
	}

	public Pair<LeafiaSet<BlockPos>, LeafiaSet<BlockPos>> getProjectionFuelAndControlPositions() {
		Pair<LeafiaSet<BlockPos>, LeafiaSet<BlockPos>> output = new Pair<LeafiaSet<BlockPos>, LeafiaSet<BlockPos>>(new LeafiaSet<BlockPos>(), new LeafiaSet<BlockPos>());
		for (BlockPos pos : projection) {
			Block block = getWorld().getBlock(pos.getX(), pos.getY(), pos.getZ());
			if (block instanceof PWRElementBlock) {
				output.getKey().add(pos);
			} else if (block instanceof PWRControlBlock) {
				output.getValue().add(pos);
			}
		}
		return output;
	}

	/**
	 * Converts terminal-local coordinates to world coordinates using HBM {@code BlockMachineBase} facing metadata (2=NORTH, 3=SOUTH, 4=WEST, 5=EAST).
	 */
	public BlockPos terminal_toGlobal(int terminalMeta, BlockPos terminalPos, BlockPos pos) {
		switch (terminalMeta) {
			case 2:
				return terminalPos.add(-pos.getX(), pos.getY(), -pos.getZ());
			case 4:
				return terminalPos.add(-pos.getZ(), pos.getY(), pos.getX());
			case 5:
				return terminalPos.add(pos.getZ(), pos.getY(), -pos.getX());
			case 3:
			default:
				return terminalPos.add(pos.getX(), pos.getY(), pos.getZ());
		}
	}

	/**
	 * Converts world coordinates to terminal-local coordinates using HBM {@code BlockMachineBase} facing metadata (2=NORTH, 3=SOUTH, 4=WEST, 5=EAST).
	 */
	public BlockPos terminal_toLocal(int terminalMeta, BlockPos terminalPos, BlockPos pos) {
		int rx = pos.getX() - terminalPos.getX();
		int ry = pos.getY() - terminalPos.getY();
		int rz = pos.getZ() - terminalPos.getZ();
		switch (terminalMeta) {
			case 2:
				return new BlockPos(-rx, ry, -rz);
			case 4:
				return new BlockPos(rz, ry, -rx);
			case 5:
				return new BlockPos(-rz, ry, rx);
			case 3:
			default:
				return new BlockPos(rx, ry, rz);
		}
	}

	void updateCoolantTypeFromItem(ItemStack stack) {
		if (stack != null && stack.getItem() instanceof IItemFluidIdentifier) {
			IItemFluidIdentifier identifier = (IItemFluidIdentifier) stack.getItem();
			FluidType type = identifier.getType(getWorld(), corePos.getX(), corePos.getY(), corePos.getZ(), stack);
			if (type != null && updateCoolantType(type.getID())) {
				coolantId = type.getID();
			}
		}
	}

	boolean updateCoolantType(int coolantId) {
		FluidType coolant = Fluids.fromID(coolantId);
		if (coolant != null && !coolant.equals(Fluids.NONE)) {
			this.coolantId = coolantId;
			Triplet<FluidType, FluidType, Double> hots = getBoiledCoolant(coolant);
			if (hots != null) {
				if (tankTypes[0] != coolant) {
					tanks[2].setFill(0);
				}
				if (tankTypes[1] != hots.getX()) {
					tanks[2].setFill(0);
				}
				if (tankTypes[2] != hots.getX()) {
					tanks[2].setFill(0);
				}
				tankTypes[0] = coolant;
				tankTypes[1] = hots.getX();
				tankTypes[2] = hots.getY();
				for (int i = 0; i < 3; i++) {
					tanks[i].setTankType(tankTypes[i]);
				}
				multiplier = hots.getZ();
				resizeTanks(lastChannels, lastConductors);
				return true;
			}
		}
		return false;
	}

	public void invalidate(World world) {
		if (world == null || world.isRemote) return;
		final BlockPos checkPos = new BlockPos(companion.xCoord, companion.yCoord, companion.zCoord);
		final World targetWorld = world;
		LeafiaPassiveServer.queueFunction(new Runnable() {
			@Override
			public void run() {
				if (targetWorld.getBlock(checkPos.getX(), checkPos.getY(), checkPos.getZ()) instanceof CoriumFinite) {
					PWRData.this.explode(targetWorld, null, null, 1);
				}
			}
		});
	}

	public World getWorld() {
		return this.companion.getWorldObj();
	}

	public void onUpdateCompression() {
		if (compression == 0) {
			tanks[4].setTankType(Fluids.STEAM);
			tankTypes[4] = Fluids.STEAM;
		} else if (compression == 1) {
			tanks[4].setTankType(Fluids.HOTSTEAM);
			tankTypes[4] = Fluids.HOTSTEAM;
		} else if (compression == 2) {
			tanks[4].setTankType(Fluids.SUPERHOTSTEAM);
			tankTypes[4] = Fluids.SUPERHOTSTEAM;
		}
	}

	protected FluidTank resizeTank(FluidTank tank, int newCapacity) {
		if (newCapacity == tank.getMaxFill()) return tank;
		FluidTank resized = new FluidTank(tank.getTankType(), newCapacity);
		resized.setFill(Math.min(newCapacity, tank.getFill()));
		return resized;
	}

	public void resizeTanks(int channels, int conductors) {
		tanks[0] = resizeTank(tanks[0], 3200 * channels);
		tanks[1] = resizeTank(tanks[1], 3200 * (int) Math.ceil(channels / (tankTypes[1].hasTrait(FT_Gaseous.class) ? 1.5 : 1) * multiplier));
		tanks[2] = resizeTank(tanks[2], (int) Math.ceil(toughness / (float) (tankTypes[1].hasTrait(FT_Gaseous.class) ? 10 : 1) * multiplier));
		tanks[3] = resizeTank(tanks[3], 25600 * conductors);
		tanks[4] = resizeTank(tanks[4], 12800 * conductors);
	}

	FluidType getBoilFluid(FluidType f) {
		if (f.hasTrait(FT_Heatable.class)) {
			HeatingStep step = f.getTrait(FT_Heatable.class).getFirstStep();
			return step != null ? step.typeProduced : null;
		}
		return null;
	}

	double getBoilRatio(FluidType f) {
		if (f.hasTrait(FT_Heatable.class)) {
			HeatingStep step = f.getTrait(FT_Heatable.class).getFirstStep();
			if (step != null && step.amountReq > 0) {
				return step.amountProduced / (double) step.amountReq;
			}
		}
		return 0;
	}

	Triplet<FluidType, FluidType, Double> getBoiledCoolant(FluidType f) {
		FluidType hot = getBoilFluid(f);
		double mul = 1;
		if (hot == null) return null;
		FluidType secondhot = hot;
		mul *= getBoilRatio(f);
		double mul2 = mul;
		while (true) {
			FluidType hotter = getBoilFluid(hot);
			if (hotter != null) {
				mul = mul2;
				mul2 *= getBoilRatio(hot);
				secondhot = hot;
				hot = hotter;
			} else {
				break;
			}
		}
		return new Triplet<FluidType, FluidType, Double>(secondhot, hot, mul);
	}

	public PWRData readFromNBT(NBTTagCompound mainCompound) {
		NBTTagCompound nbt = mainCompound.getCompoundTag("data");
		if (nbt.hasKey("compression")) {
			compression = nbt.getInteger("compression");
		}
		onUpdateCompression();
		tankTypes[0] = Fluids.COOLANT;
		tankTypes[1] = Fluids.COOLANT_HOT;
		tankTypes[2] = CursedFluids.COOLANT_MAL;
		if (nbt.hasKey("coolantId")) {
			coolantId = nbt.getInteger("coolantId");
			updateCoolantType(coolantId);
		}
		for (int i = 0; i <= 7; i++) {
			if (nbt.hasKey("tank" + i)) {
				tanks[i].readFromNBT(nbt, "tank" + i);
			}
		}
		if (nbt.hasKey("remoteContainerSize")) {
			remoteSize = nbt.getInteger("remoteContainerSize");
		}
		if (nbt.hasKey("resourceContainer")) {
			NBTTagList items = nbt.getTagList("resourceContainer", 10);
			for (int i = 0; i < resourceContainer.length; i++) {
				resourceContainer[i] = null;
			}
			for (int i = 0; i < items.tagCount(); i++) {
				NBTTagCompound slotNbt = items.getCompoundTagAt(i);
				int slot = slotNbt.getByte("Slot") & 255;
				if (slot < resourceContainer.length) {
					resourceContainer[slot] = ItemStack.loadItemStackFromNBT(slotNbt);
				}
			}
		}
		if (nbt.hasKey("projectionMap")) {
			projection.clear();
			NBTTagList nbtjection = nbt.getTagList("projectionMap", 11);
			for (int i = 0; i < nbtjection.tagCount(); i++) {
				int[] coords = nbtjection.func_150306_c(i);
				if (coords.length >= 3) {
					projection.add(new BlockPos(coords[0], coords[1], coords[2]));
				}
			}
		}
		if (nbt.hasKey("controlMaster")) {
			masterControl = nbt.getDouble("controlMaster");
		}
		if (nbt.hasKey("controlDemand")) {
			readControlPositions(nbt.getCompoundTag("controlDemand"));
		}
		return this;
	}

	public NBTTagCompound writeToNBT(NBTTagCompound mainCompound) {
		NBTTagCompound nbt = new NBTTagCompound();
		if (Fluids.COOLANT.getID() != coolantId) {
			nbt.setInteger("coolantId", coolantId);
		}
		nbt.setInteger("compression", compression);
		for (int i = 0; i <= 7; i++) {
			tanks[i].writeToNBT(nbt, "tank" + i);
		}
		nbt.setInteger("remoteContainerSize", remoteSize);

		NBTTagList items = new NBTTagList();
		for (int i = 0; i < resourceContainer.length; i++) {
			if (resourceContainer[i] != null) {
				NBTTagCompound slotNbt = new NBTTagCompound();
				slotNbt.setByte("Slot", (byte) i);
				resourceContainer[i].writeToNBT(slotNbt);
				items.appendTag(slotNbt);
			}
		}
		nbt.setTag("resourceContainer", items);

		NBTTagList nbtjection = new NBTTagList();
		for (BlockPos pos : projection) {
			nbtjection.appendTag(new NBTTagIntArray(new int[]{pos.getX(), pos.getY(), pos.getZ()}));
		}
		nbt.setTag("projectionMap", nbtjection);

		nbt.setDouble("controlMaster", masterControl);
		nbt.setTag("controlDemand", writeControlPositions());

		mainCompound.setTag("data", nbt);
		return mainCompound;
	}

	public void readControlPositions(NBTTagCompound nbt) {
		controlDemand.clear();
		for (Object keyObj : nbt.func_150296_c()) {
			String key = String.valueOf(keyObj);
			controlDemand.put(key, nbt.getDouble(key));
		}
	}

	public void resyncControls() {
		LeafiaPacket._start(companion).__write(27, writeFullControls()).__sendToAffectedClients();
	}

	public NBTTagCompound writeFullControls() {
		NBTTagList nbt = new NBTTagList();
		for (BlockPos pos : controls) {
			TileEntity entity = getWorld().getTileEntity(pos.getX(), pos.getY(), pos.getZ());
			if (entity instanceof PWRControlTE) {
				PWRControlTE control = (PWRControlTE) entity;
				nbt.appendTag(control.writeControlDateToNBT());
			}
		}
		NBTTagCompound result = new NBTTagCompound();
		result.setTag("controls", nbt);
		return result;
	}

	public NBTTagCompound writeControlPositions() {
		Set<String> existingNames = new LeafiaSet<String>();
		for (BlockPos pos : controls) {
			TileEntity entity = getWorld().getTileEntity(pos.getX(), pos.getY(), pos.getZ());
			if (entity instanceof PWRControlTE) {
				PWRControlTE control = (PWRControlTE) entity;
				existingNames.add(control.name);
			}
		}
		NBTTagCompound nbt = new NBTTagCompound();
		for (Entry<String, Double> entry : controlDemand.entrySet()) {
			if (existingNames.contains(entry.getKey())) {
				nbt.setDouble(entry.getKey(), entry.getValue());
			}
		}
		return nbt;
	}

	public void update() {
		if (!valid) {
			if (!companion.isInvalid()) {
				valid = true;
				Block block = companion.getBlockType();
				if (block instanceof PWRComponentBlock) {
					this.corePos = new BlockPos(companion.xCoord, companion.yCoord, companion.zCoord);
					((PWRComponentBlock) block).beginDiagnosis(getWorld(), this.corePos, this.corePos);
				} else {
					companion.invalidate();
				}
			}
			return;
		}
		if (getWorld().isRemote) {
			warnTicks = Math.floorMod(warnTicks + 1, 8);
		} else {
			if (tanks[3].loadTank(1, 2, resourceContainer)) {
				companion.markDirty();
			}

			for (BlockPos fuelPos : fuels) {
				if (tanks[5].getFill() >= 150 && tanks[6].getFill() <= tanks[6].getMaxFill() - 150 && tanks[7].getFill() <= tanks[7].getMaxFill() - 150) {
					TileEntity te = getWorld().getTileEntity(fuelPos.getX(), fuelPos.getY(), fuelPos.getZ());
					if (te instanceof PWRElementTE) {
						PWRElementTE element = (PWRElementTE) te;
						tanks[5].setFill(tanks[5].getFill() - 150);
						ItemStack stack = element.getStackInSlot(0);
						boolean cooled = false;
						if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
							NBTTagCompound nbt = stack.getTagCompound();
							if (nbt != null && nbt.hasKey("heat")) {
								double heat = nbt.getDouble("heat");
								double heatOg = heat;
								heat = (heat - 20) * 0.995 + 20;
								nbt.setDouble("heat", heat);
								cooled = heatOg - heat > 0.05;
							}
						}
						if (cooled) {
							tanks[7].setFill(tanks[7].getFill() + 150);
						} else {
							tanks[6].setFill(tanks[6].getFill() + 150);
						}
					}
				}
			}

			if (coriums > 0) {
				spendCoolant(Math.pow(coriums * 2727, 0.414), null);
			}
			if (tanks[2].getFill() > 0) {
				int decr = Math.min(tanks[2].getFill(), tanks[2].getMaxFill() / Math.max(1, Math.round(timeToDrainMalcoolant * 20)));
				if (tanks[1].getMaxFill() - tanks[1].getFill() >= decr * 4) {
					tanks[1].setFill(Math.min(tanks[1].getFill() + decr * 4, tanks[1].getMaxFill()));
					tanks[2].setFill(Math.max(tanks[2].getFill() - decr, 0));
				}
				double stress = tanks[2].getFill() / (double) Math.max(tanks[2].getMaxFill(), 1);
				stressTimer -= Math.pow(stress, 0.9) * 64;
				if (stressTimer <= 0 && !members.isEmpty()) {
					stressTimer = 300;
					BlockPos pos = (BlockPos) members.toArray()[getWorld().rand.nextInt(members.size())];
					float vol = (float) MathHelper.denormalizeClamp(0.25, 14, Math.pow(stress, 4));
					getWorld().playSoundEffect(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, CursedSoundNames.STRESS_SOUNDS[getWorld().rand.nextInt(CursedSoundNames.STRESS_SOUNDS.length)], vol, 1.0F);
				}
			}
			if (tanks[3].getMaxFill() > 0 && coolantId == Fluids.COOLANT.getID()) {
				int conversionRate = 16;
				int consumption = (int) Math.round(Math.pow(tanks[1].getFill() / (double) Math.max(tanks[3].getMaxFill(), 1) * 4, 0.4) * 80 * conversionRate);
				FluidStack stack = drainTank(tanks[1], consumption / conversionRate, false);
				FluidStack stack2 = drainTank(tanks[3], consumption, false);
				if (stack != null && stack2 != null) {
					int boilAmt = Math.min(stack.fill * conversionRate, stack2.fill);
					int division = (int) Math.pow(10, compression);
					int filled = fillTank(tanks[4], tankTypes[4], boilAmt * 100 / division, true);
					int drained = (Math.min(boilAmt, filled * division / 100) / conversionRate);
					tanks[1].setFill(Math.max(tanks[1].getFill() - drained, 0));
					fillTank(tanks[0], tankTypes[0], (int) (drained / multiplier), true);
					tanks[3].setFill(Math.max(tanks[3].getFill() - (Math.min(boilAmt, filled * division / 100)), 0));
				}
			}
			LeafiaPacket._start(companion).__write(30, new int[]{
				compression,
				tanks[0].getMaxFill(),
				tanks[1].getMaxFill(),
				tanks[2].getMaxFill(),
				tanks[3].getMaxFill(),
				tanks[4].getMaxFill(),
				tanks[5].getMaxFill(),
				tanks[6].getMaxFill(),
				tanks[7].getMaxFill(),
				tanks[0].getFill(),
				tanks[1].getFill(),
				tanks[2].getFill(),
				tanks[3].getFill(),
				tanks[4].getFill(),
				tanks[5].getFill(),
				tanks[6].getFill(),
				tanks[7].getFill()
			}).__sendToAffectedClients();
		}
	}

	public void spendCoolant(double cooled, @Nullable ItemStack stack) {
		double drainD = cooled * transferMultiplier / multiplier;
		int drain = (int) Math.floor(drainD);

		double accum = drainD - drain;
		spendAccum += accum;
		int add = (int) Math.floor(spendAccum);
		spendAccum -= add;
		drain += add;

		drain = (int) ((int) (drain * multiplier) / multiplier);

		FluidStack fs = drainTank(tanks[0], drain, true);
		if (fs != null) {
			int drained = (int) (fs.fill * multiplier);
			for (int tank = 1; drained > 0; tank++) {
				switch (tank) {
					case 1: {
						int filled = fillTank(tanks[tank], tankTypes[tank], drained, true);
						drained -= filled;
						break;
					}
					case 2: {
						int fill = drained / boilingDivision;
						boilingAccum += Math.floorMod(drained, boilingDivision);
						int fillAdd = boilingAccum / boilingDivision;
						boilingAccum -= fillAdd;
						int filled = fillTank(tanks[tank], tankTypes[tank], fill + fillAdd, true);
						drained -= filled * boilingDivision;
						break;
					}
					default:
						if (tanks[2].getFill() >= tanks[2].getMaxFill()) {
							explode(getWorld(), stack, null, 0);
						}
						return;
				}
			}
		}
	}

	Set<BlockPos> growMembers(Set<BlockPos> set) {
		Set<BlockPos> offsets = new HashSet<BlockPos>();
		for (BlockPos member : set) {
			for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
				BlockPos offset = member.add(facing.offsetX, facing.offsetY, facing.offsetZ);
				offsets.add(offset);
			}
		}
		members.addAll(offsets);
		return offsets;
	}

	double signedPow(double x, double y) {
		return Math.pow(Math.abs(x), y) * Math.signum(x);
	}

	private static final class BlockMeta {
		final Block block;
		final int meta;

		BlockMeta(Block block, int meta) {
			this.block = block;
			this.meta = meta;
		}
	}

	protected class PWRExplosion {
		final World world;
		final Vec3 centerPoint;
		final int minX;
		final int minY;
		final int minZ;
		final int maxX;
		final int maxY;
		final int maxZ;

		public PWRExplosion(World world, Vec3 centerPoint, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
			this.world = world;
			this.centerPoint = centerPoint;
			this.minX = minX;
			this.minY = minY;
			this.minZ = minZ;
			this.maxX = maxX;
			this.maxY = maxY;
			this.maxZ = maxZ;
		}

		protected void explodeLv1() {
			for (BlockPos member : members) {
				Block block = world.getBlock(member.getX(), member.getY(), member.getZ());
				if (block instanceof PWRChannelBlock || block instanceof PWRConductorBlock) {
					world.setBlock(member.getX(), member.getY(), member.getZ(), ModBlocks.gas_radon_dense);
					for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
						BlockPos offs = member.offset(face);
						if (isValidPos(offs) && world.getBlock(offs.getX(), offs.getY(), offs.getZ()) instanceof PWRComponentBlock) {
							if (world.rand.nextInt(5) == 0) {
								world.setBlock(offs.getX(), offs.getY(), offs.getZ(), ModBlocks.gas_radon);
							}
						}
					}
				}
			}
			world.createExplosion(null, centerPoint.xCoord + 0.5, centerPoint.yCoord + 0.5, centerPoint.zCoord + 0.5, 8.0F, true);
		}

		protected void explodeLv2() {
			for (BlockPos member : members) {
				if (world.getBlock(member.getX(), member.getY(), member.getZ()) instanceof PWRComponentBlock) {
					world.setBlock(member.getX(), member.getY(), member.getZ(), ModBlocks.gas_radon_dense);
				}
			}
			world.newExplosion(null, centerPoint.xCoord + 0.5, centerPoint.yCoord + 0.5, centerPoint.zCoord + 0.5, 24.0F, true, true);
		}

		protected BlockMeta getBlockLv3(BlockPos pos, LeafiaMap<BlockPos, BlockMeta> map, World world) {
			if (map.containsKey(pos)) {
				return map.get(pos);
			}
			return new BlockMeta(world.getBlock(pos.getX(), pos.getY(), pos.getZ()), world.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ()));
		}

		protected boolean isSolidVisibleCubeMeta(BlockMeta bm) {
			return bm.block.isOpaqueCube() && bm.block.renderAsNormalBlock() && bm.block.getMaterial().isSolid() && !bm.block.getMaterial().isReplaceable();
		}

		protected void explodeLv3() {
			double reactorSize = (maxX - minX + 1 + 2 + 4 + maxY - minY + 1 + 2 + 4 + maxZ - minZ + 1 + 2 + 4) / 3d;
			for (Object obj : world.playerEntities) {
				EntityPlayer plr = (EntityPlayer) obj;
				if (LeafiaDebug.isHoldingDebugWand(plr)) {
					plr.addChatMessage(new ChatComponentText("PWR Exploded"));
					plr.addChatMessage(new ChatComponentText("  Size: " + reactorSize));
					plr.addChatMessage(new ChatComponentText("  x: " + minX + " : " + maxX));
					plr.addChatMessage(new ChatComponentText("  y: " + minY + " : " + maxY));
					plr.addChatMessage(new ChatComponentText("  z: " + minZ + " : " + maxZ));
				}
			}

			growMembers(growMembers(growMembers(growMembers(members))));

			List<BlockPos> orderedMembers = new ArrayList<BlockPos>(members);
			List<BlockPos> placeWrecks = new ArrayList<BlockPos>();
			List<BlockPos> vaporized = new ArrayList<BlockPos>();
			List<BlockPos> remains = new ArrayList<BlockPos>();
			List<BlockPos> allDebris = new ArrayList<BlockPos>();
			double pressureX = 0;
			double pressureY = 0;
			double pressureZ = 0;
			double invMembers = 1d / Math.max(orderedMembers.size(), 1);
			for (BlockPos member : orderedMembers) {
				double rayX = member.getX() + 0.5 - centerPoint.xCoord;
				double rayY = member.getY() + 0.5 - centerPoint.yCoord;
				double rayZ = member.getZ() + 0.5 - centerPoint.zCoord;
				Block block = world.getBlock(member.getX(), member.getY(), member.getZ());
				if (!block.getMaterial().isSolid()) {
					pressureX += rayX * 2d * invMembers;
					pressureY += rayY * 2d * invMembers;
					pressureZ += rayZ * 2d * invMembers;
					continue;
				}
				if (block instanceof BlockFire) continue;
				if (block instanceof CoriumFinite) continue;
				if (block instanceof PWRElementBlock) {
					Block corium = coriumTypes.get(member);
					if (corium != null) {
						world.setBlock(member.getX(), member.getY(), member.getZ(), corium);
					} else {
						world.setBlockToAir(member.getX(), member.getY(), member.getZ());
					}
					continue;
				}

				boolean destroyed = false;
				int counter = 0;
				int threshold = 7 + world.rand.nextInt(3);
				for (double s = 0; s <= 2; s += 0.2) {
					double scale = Math.pow(s, 1.5) + 1;
					BlockPos rayHit = new BlockPos(
						centerPoint.xCoord + rayX * scale,
						centerPoint.yCoord + rayY * scale,
						centerPoint.zCoord + rayZ * scale
					);
					if (!isValidPos(rayHit) || world.isAirBlock(rayHit.getX(), rayHit.getY(), rayHit.getZ()) || orderedMembers.contains(rayHit)) {
						if (++counter >= threshold) {
							vaporized.add(member);
							destroyed = true;
							pressureX += rayX * invMembers;
							pressureY += rayY * invMembers;
							pressureZ += rayZ * invMembers;
							break;
						}
					}
				}
				if (!destroyed) {
					if (LeafiaUtil.isSolidVisibleCube(world, member.getX(), member.getY(), member.getZ()) || block instanceof PWRComponentBlock) {
						remains.add(member);
					}
					pressureX -= rayX * invMembers;
					pressureY -= rayY * invMembers;
					pressureZ -= rayZ * invMembers;
				}
			}

			LeafiaMap<BlockPos, BlockMeta> placeMap = new LeafiaMap<BlockPos, BlockMeta>();
			LeafiaSet<BlockPos> antiPlaceSet = new LeafiaSet<BlockPos>();
			List<Entity> entitiesToSpawn = new ArrayList<Entity>();
			int debrisPerBlock = 5;
			if (reactorSize > 30) debrisPerBlock = 4;
			if (reactorSize > 40) debrisPerBlock = 3;
			if (reactorSize > 50) debrisPerBlock = 2;
			if (reactorSize > 70) debrisPerBlock = 1;

			for (BlockPos pos : vaporized) {
				if (placeWrecks.contains(pos)) continue;
				boolean converted = false;
				for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
					BlockPos adj = pos.offset(face);
					if (remains.contains(adj)) {
						Block b = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
						if (LeafiaUtil.isSolidVisibleCube(world, pos.getX(), pos.getY(), pos.getZ()) || b instanceof PWRComponentBlock) {
							placeWrecks.add(pos);
							allDebris.add(pos);
							placeMap.put(pos, new BlockMeta(b, world.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ())));
							converted = true;
						}
						break;
					}
				}
				if (!converted) {
					Block block = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
					int meta = world.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ());
					if (!block.getMaterial().isLiquid() && LeafiaUtil.isSolidVisibleCube(world, pos.getX(), pos.getY(), pos.getZ())) {
						if (block.getBlockHardness(world, pos.getX(), pos.getY(), pos.getZ()) >= 1 && Wave2PwrCoreRegistrar.wreckBridge != null) {
							double rayX = pos.getX() + 0.5 - centerPoint.xCoord;
							double rayY = pos.getY() + 0.5 - centerPoint.yCoord;
							double rayZ = pos.getZ() + 0.5 - centerPoint.zCoord;
							for (int i = 0; i < debrisPerBlock; i++) {
								double mx = signedPow(rayX, 1) / reactorSize * (1 + world.rand.nextDouble() * 4) + signedPow(pressureX, 0.8) / 2;
								double my = signedPow(rayY, 1) / reactorSize * (1 + world.rand.nextDouble() * 4) + signedPow(pressureY, 0.8) / 2;
								double mz = signedPow(rayZ, 1) / reactorSize * (1 + world.rand.nextDouble() * 4) + signedPow(pressureZ, 0.8) / 2;
								Entity debris = Wave2PwrCoreRegistrar.wreckBridge.createDebris(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, block, meta, mx, my, mz);
								if (debris != null) {
									entitiesToSpawn.add(debris);
								}
							}
						}
					}
					world.setBlock(pos.getX(), pos.getY(), pos.getZ(), ModBlocks.gas_radon_dense);
				}
			}

			for (BlockPos pos : remains) {
				Block b = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
				int meta = world.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ());
				placeMap.put(pos, new BlockMeta(b, meta));
				world.setBlock(pos.getX(), pos.getY(), pos.getZ(), Blocks.bedrock);
			}

			ExplosionNT nt = new ExplosionNT(world, null, centerPoint.xCoord + 0.5, centerPoint.yCoord + 0.5, centerPoint.zCoord + 0.5, 24 * (toughness / 15_000f));
			nt.addAttrib(ExAttrib.FIRE);
			nt.addAttrib(ExAttrib.NODROP);
			nt.overrideResolution(32);
			nt.explode();

			double shakeIntensity = toughness / 10_000d;
			int dim = world.provider.dimensionId;
			BlockPos centerBlock = new BlockPos(centerPoint.xCoord, centerPoint.yCoord, centerPoint.zCoord);
			CursedNet.wrapper.sendToAllAround(
				new ShakecamPacket(new String[]{
					"type=smooth",
					"preset=PWR_NEAR",
					"bloomDulling*" + (0.8125 - Math.pow(shakeIntensity, 0.5) / 20) / 0.75,
					"duration*" + Math.pow(shakeIntensity, 0.5),
					"range=" + reactorSize * 4
				}).setPos(centerBlock),
				new NetworkRegistry.TargetPoint(dim, centerPoint.xCoord + 0.5, centerPoint.yCoord + 0.5, centerPoint.zCoord + 0.5, reactorSize * 4.25)
			);
			CursedNet.wrapper.sendToAllAround(
				new ShakecamPacket(new String[]{
					"type=smooth",
					"preset=PWR_FAR",
					"duration*" + Math.pow(shakeIntensity, 0.5),
					"range=" + reactorSize * 9
				}).setPos(centerBlock),
				new NetworkRegistry.TargetPoint(dim, centerPoint.xCoord + 0.5, centerPoint.yCoord + 0.5, centerPoint.zCoord + 0.5, reactorSize * 9.25)
			);

			for (BlockPos pos : remains) {
				boolean buried = true;
				for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
					BlockPos adj = pos.offset(face);
					if (vaporized.contains(adj) || !isSolidVisibleCubeMeta(getBlockLv3(adj, placeMap, world))) {
						buried = false;
						break;
					}
				}
				if (!buried) {
					allDebris.add(pos);
				}
			}

			for (BlockPos member : allDebris) {
				BlockMeta bm = getBlockLv3(member, placeMap, world);
				Block block = bm.block;
				double rayX = member.getX() + 0.5 - centerPoint.xCoord;
				double rayY = member.getY() + 0.5 - centerPoint.yCoord;
				double rayZ = member.getZ() + 0.5 - centerPoint.zCoord;
				double rayLength = Math.sqrt(rayX * rayX + rayY * rayY + rayZ * rayZ);

				if (block instanceof PWRControlBlock) {
					world.setBlock(member.getX(), member.getY(), member.getZ(), ModBlocks.block_electrical_scrap);
					antiPlaceSet.add(member);
					bm = new BlockMeta(ModBlocks.block_electrical_scrap, 0);
					block = bm.block;
				}
				Block.SoundType soundType = block.stepSound;
				Material material = block.getMaterial();
				double heatBase = MathHelper.clamp_double(Math.pow(MathHelper.clamp_double(1 - rayLength / (reactorSize / 2), 0, 1), 0.45) * 8, 0, 7);
				int heat = (int) heatBase;
				int heatRand = world.rand.nextInt(3);
				if (heatRand == 1) {
					heat = (int) Math.round(heatBase);
				} else if (heatRand == 2) {
					heat = (int) Math.ceil(heatBase);
				}

				boolean noErosion = true;
				if (placeWrecks.contains(member)) {
					noErosion = false;
					ForgeDirection face = ForgeDirection.UP;
					double absX = Math.abs(rayX);
					double absY = Math.abs(rayY);
					double absZ = Math.abs(rayZ);
					if ((absX > absY) && (absX > absZ)) {
						face = (rayX > 0) ? ForgeDirection.WEST : ForgeDirection.EAST;
					} else if ((absY > absX) && (absY > absZ)) {
						face = (rayY > 0) ? ForgeDirection.DOWN : ForgeDirection.UP;
					} else if ((absZ > absX) && (absZ > absY)) {
						face = (rayZ > 0) ? ForgeDirection.NORTH : ForgeDirection.SOUTH;
					}
					ForgeDirection most = null;
					int spaces = -1;
					int reliableSurround = 0;
					boolean surrounded = false;
					for (int i = 0; i < 7; i++) {
						ForgeDirection curFace = (i > 0) ? ForgeDirection.VALID_DIRECTIONS[i - 1] : face;
						if (i > 0 && curFace == face) continue;
						BlockPos backPos = member.offset(curFace, -1);
						if (!getBlockLv3(backPos, placeMap, world).block.isNormalCube()) continue;
						if (placeWrecks.contains(backPos)) continue;
						BlockPos frontPos = member.offset(curFace);
						if (!getBlockLv3(frontPos, placeMap, world).block.getBlocksMovement(world, frontPos.getX(), frontPos.getY(), frontPos.getZ())) {
							continue;
						}
						if (placeWrecks.contains(frontPos)) continue;
						int mySpaces = 0;
						ForgeDirection[] sides;
						if (curFace.offsetX != 0) {
							sides = new ForgeDirection[]{ForgeDirection.UP, ForgeDirection.DOWN, ForgeDirection.NORTH, ForgeDirection.SOUTH};
						} else if (curFace.offsetY != 0) {
							sides = new ForgeDirection[]{ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.EAST, ForgeDirection.WEST};
						} else if (curFace.offsetZ != 0) {
							sides = new ForgeDirection[]{ForgeDirection.UP, ForgeDirection.DOWN, ForgeDirection.EAST, ForgeDirection.WEST};
						} else {
							continue;
						}
						int surround = 0;
						int reliable = 0;
						for (ForgeDirection side : sides) {
							BlockPos sidePos = member.offset(side);
							if (placeWrecks.contains(sidePos)) {
								surround++;
							} else if (getBlockLv3(sidePos, placeMap, world).block.isNormalCube()) {
								surround++;
								reliable++;
							}
							BlockPos frontSide = frontPos.offset(side);
							if (isSolidVisibleCubeMeta(getBlockLv3(frontSide, placeMap, world))) {
								continue;
							}
							if (placeWrecks.contains(frontSide)) continue;
							mySpaces++;
						}
						if (mySpaces > spaces) {
							spaces = mySpaces;
							most = curFace;
							surrounded = surround >= 4;
							reliableSurround = reliable;
						}
					}
					if (most != null) {
						WreckErosion erosion = WreckErosion.NORMAL;
						if (reliableSurround >= 2) {
							erosion = WreckErosion.SLIGHT;
						} else if (!surrounded) {
							erosion = WreckErosion.RUBBLE;
						}
						if (material == Material.iron && Wave2PwrCoreRegistrar.wreckBridge != null) {
							boolean isStone = soundType == Block.soundTypeStone;
							Wave2PwrCoreRegistrar.wreckBridge.createWreck(
								world, member.getX(), member.getY(), member.getZ(), !isStone, most.ordinal(), block, bm.meta, erosion, heat
							);
							antiPlaceSet.add(member);
						} else {
							noErosion = true;
						}
					}
				}
				if (noErosion && heat > 0) {
					if (block instanceof BlockGrass || block instanceof BlockFarmland || block == Blocks.dirt) {
						world.setBlock(member.getX(), member.getY(), member.getZ(), ModBlocks.waste_earth, Math.min(heat, 6), 3);
					} else if (block instanceof BlockMycelium) {
						world.setBlock(member.getX(), member.getY(), member.getZ(), ModBlocks.waste_mycelium, Math.min(heat, 6), 3);
					} else if (block instanceof BlockSand) {
						Block wasteSand = bm.meta == 1 ? ModBlocks.waste_trinitite_red : ModBlocks.waste_trinitite;
						world.setBlock(member.getX(), member.getY(), member.getZ(), wasteSand, 0, 3);
					} else {
						int level = -1;
						if (block == Blocks.cobblestone || block == Blocks.stone || block instanceof BlockStone) {
							level = 0;
						} else if (block == ModBlocks.sellafield_slaked) {
							level = bm.meta;
						}
						if (level >= 0 && heat >= level) {
							world.setBlock(member.getX(), member.getY(), member.getZ(), ModBlocks.sellafield_slaked, Math.min(heat, 6), 3);
						} else if (Wave2PwrCoreRegistrar.wreckBridge != null) {
							Wave2PwrCoreRegistrar.wreckBridge.createWreck(
								world, member.getX(), member.getY(), member.getZ(), false, ForgeDirection.UP.ordinal(), block, bm.meta, WreckErosion.NONE, heat
							);
						}
					}
					antiPlaceSet.add(member);
				}
			}

			for (Entry<BlockPos, BlockMeta> entry : placeMap.entrySet()) {
				if (!antiPlaceSet.contains(entry.getKey())) {
					BlockPos p = entry.getKey();
					BlockMeta bm = entry.getValue();
					world.setBlock(p.getX(), p.getY(), p.getZ(), bm.block, bm.meta, 3);
				}
			}
			for (Entity debris : entitiesToSpawn) {
				world.spawnEntityInWorld(debris);
			}

			NBTTagCompound data = new NBTTagCompound();
			data.setString("type", "rbmkmush");
			data.setFloat("scale", (float) reactorSize);
			PacketThreading.createAllAroundThreadedPacket(
				new AuxParticlePacketNT(data, centerPoint.xCoord + 0.5, centerPoint.yCoord + 0.5, centerPoint.zCoord + 0.5),
				new NetworkRegistry.TargetPoint(dim, centerPoint.xCoord + 0.5, centerPoint.yCoord + 0.5, centerPoint.zCoord + 0.5, 250)
			);
			world.playSoundEffect(centerPoint.xCoord + 0.5, centerPoint.yCoord + 0.5, centerPoint.zCoord + 0.5, "hbm:block.rbmk_explosion", 50.0F, 1.0F);
		}
	}

	public void explode(World world, @Nullable ItemStack prevStack, @Nullable LeafiaRodItem doNuke, int forceLevel) {
		if (exploded) return;
		exploded = true;
		explodeWorld = world;
		if (members.isEmpty()) return;

		double cx = 0;
		double cy = 0;
		double cz = 0;
		int minX = Integer.MAX_VALUE;
		int minY = Integer.MAX_VALUE;
		int minZ = Integer.MAX_VALUE;
		int maxX = Integer.MIN_VALUE;
		int maxY = Integer.MIN_VALUE;
		int maxZ = Integer.MIN_VALUE;
		double invSize = 1d / members.size();

		for (BlockPos member : members) {
			minX = Math.min(minX, member.getX());
			minY = Math.min(minY, member.getY());
			minZ = Math.min(minZ, member.getZ());
			maxX = Math.max(maxX, member.getX());
			maxY = Math.max(maxY, member.getY());
			maxZ = Math.max(maxZ, member.getZ());
			cx += member.getX() * invSize;
			cy += member.getY() * invSize;
			cz += member.getZ() * invSize;
			Block block = world.getBlock(member.getX(), member.getY(), member.getZ());
			if (block instanceof PWRElementBlock && ((PWRElementBlock) block).tileEntityShouldCreate(world, member)) {
				TileEntity entity = world.getTileEntity(member.getX(), member.getY(), member.getZ());
				if (entity instanceof PWRElementTE) {
					PWRElementTE element = (PWRElementTE) entity;
					ItemStack stack = element.getStackInSlot(0);
					if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
						LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
						int height = element.getHeight();
						for (int i = 0; i < height; i++) {
							coriumTypes.put(new BlockPos(member.getX(), member.getY() - i, member.getZ()), rod.corium);
						}
					}
					prevStack = LeafiaRodItem.comparePriority(stack, prevStack);
					element.setInventorySlotContents(0, null);
				}
			}
		}

		Vec3 centerPoint = Vec3.createVectorHelper(cx, cy, cz);
		PWRExplosion boom = new PWRExplosion(world, centerPoint, minX, minY, minZ, maxX, maxY, maxZ);
		if (forceLevel == 0) {
			if (toughness >= 15_000) {
				boom.explodeLv3();
			} else if (toughness >= 10_000) {
				boom.explodeLv2();
			} else {
				boom.explodeLv1();
			}
		} else {
			if (forceLevel == 1) boom.explodeLv1();
			if (forceLevel == 2) boom.explodeLv2();
			if (forceLevel == 3) boom.explodeLv3();
		}

		if (doNuke != null) {
			doNuke.nuke(world, new BlockPos(centerPoint.xCoord, centerPoint.yCoord, centerPoint.zCoord));
		}
		ExplosionNukeGeneric.waste(world, (int) centerPoint.xCoord, (int) centerPoint.yCoord, (int) centerPoint.zCoord, 35);
		ChunkRadiationManager.proxy.incrementRad(world, (int) centerPoint.xCoord, (int) centerPoint.yCoord, (int) centerPoint.zCoord, 3000F);

		AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
			centerPoint.xCoord - 100, centerPoint.yCoord - 100, centerPoint.zCoord - 100,
			centerPoint.xCoord + 101, centerPoint.yCoord + 101, centerPoint.zCoord + 101
		);
		List players = world.getEntitiesWithinAABB(EntityPlayer.class, aabb);
		if (MobConfig.enableElementals) {
			for (Object obj : players) {
				EntityPlayer player = (EntityPlayer) obj;
				player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).setBoolean("radMark", true);
			}
		}
	}

	public static LeafiaPacket addDataToPacket(LeafiaPacket packet, @Nullable PWRData self) {
		return packet.__write(31, (self != null) ? self.writeToNBT(new NBTTagCompound()) : false);
	}

	@Nullable
	public static PWRData tryLoadFromPacket(TileEntity entity, Object value) {
		if (Boolean.FALSE.equals(value)) return null;
		if (value instanceof NBTTagCompound) {
			return new PWRData(entity).readFromNBT((NBTTagCompound) value);
		}
		return null;
	}

	public void sendControlPositions() {
		LeafiaPacket._start(companion)
			.__write(29, writeControlPositions())
			.__write(28, masterControl)
			.__sendToAffectedClients();
	}

	@Override
	public String getPacketIdentifier() {
		throw new LeafiaDevFlaw("Method PWRData.getPacketIdentifier() is not supposed to be used! Spaghetti coding moment.");
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 30) {
			if (value == null || !value.getClass().isArray()) {
				if (Wave2PwrCoreRegistrar.clientBridge != null) {
					Wave2PwrCoreRegistrar.clientBridge.warnLocalPlayer("Malformed PWR tank packet! (Given value wasn't Array)");
				}
				return;
			}
			if (Array.getLength(value) != 17) {
				if (Wave2PwrCoreRegistrar.clientBridge != null) {
					Wave2PwrCoreRegistrar.clientBridge.warnLocalPlayer("Malformed PWR tank packet! (Array length must be 17, got " + Array.getLength(value) + ")");
				}
				return;
			}
			int readIndex = 0;
			int prevCompression = compression;
			compression = (Integer) Array.get(value, readIndex++);
			if (prevCompression != compression) {
				onUpdateCompression();
			}
			for (int i = 0; i <= 7; i++) {
				tanks[i] = resizeTank(tanks[i], (Integer) Array.get(value, readIndex++));
			}
			for (int i = 0; i <= 7; i++) {
				tanks[i].setFill((Integer) Array.get(value, readIndex++));
			}
		} else if (key == 29) {
			if (value instanceof NBTTagCompound) {
				readControlPositions((NBTTagCompound) value);
			}
		} else if (key == 31) {
			BlockPos compPos = new BlockPos(companion.xCoord, companion.yCoord, companion.zCoord);
			new PWRDiagnosis(companion.getWorldObj(), compPos).addPosition(compPos);
		} else if (key == 28) {
			if (value instanceof Double) {
				masterControl = (Double) value;
			}
		} else if (key == 27) {
			if (value instanceof NBTTagCompound) {
				NBTTagList list = ((NBTTagCompound) value).getTagList("controls", 10);
				for (int i = 0; i < list.tagCount(); i++) {
					NBTTagCompound nbt = list.getCompoundTagAt(i);
					if (nbt.hasKey("x") && nbt.hasKey("y") && nbt.hasKey("z")) {
						BlockPos pos = new BlockPos(nbt.getInteger("x"), nbt.getInteger("y"), nbt.getInteger("z"));
						if (controls.contains(pos)) {
							TileEntity entity = getWorld().getTileEntity(pos.getX(), pos.getY(), pos.getZ());
							if (entity instanceof PWRControlTE) {
								((PWRControlTE) entity).readControlDataFromNBT(nbt);
							}
						}
					}
				}
			} else if (Wave2PwrCoreRegistrar.clientBridge != null) {
				Wave2PwrCoreRegistrar.clientBridge.warnLocalPlayer("Malformed PWR control rod packet! (Given value wasn't NBTTagCompound)");
			}
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (key == 30) {
			if (value instanceof NBTTagCompound) {
				NBTTagCompound nbt = (NBTTagCompound) value;
				if (nbt.hasKey("name")) {
					controlDemand.put(nbt.getString("name"), nbt.getDouble("level"));
					manipulateRod(nbt.getString("name"));
				} else {
					masterControl = nbt.getDouble("level");
					manipulateRod(null);
				}
				sendControlPositions();
			}
		} else if (key == 29) {
			if (value instanceof Integer) {
				compression = Math.floorMod((Integer) value, 3);
				onUpdateCompression();
			}
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		addDataToPacket(LeafiaPacket._start(companion), this).__sendToClient(plr);
	}

	public void manipulateRod(@Nullable String name) {
		for (BlockPos pos : controls) {
			TileEntity entity = getWorld().getTileEntity(pos.getX(), pos.getY(), pos.getZ());
			if (entity instanceof PWRControlTE) {
				PWRControlTE control = (PWRControlTE) entity;
				double newTarget = 0;
				if (controlDemand.containsKey(control.name)) {
					newTarget = controlDemand.get(control.name) * masterControl;
				}
				if (name != null && !control.name.equals(name)) {
					continue;
				}
				control.targetPosition = newTarget;
			}
		}
	}
}
