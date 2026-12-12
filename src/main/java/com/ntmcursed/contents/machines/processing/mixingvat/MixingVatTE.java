package com.ntmcursed.contents.machines.processing.mixingvat;

import api.hbm.energymk2.IEnergyConductorMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.Nodespace;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.processing.mixingvat.container.MixingVatContainer;
import com.ntmcursed.contents.machines.processing.mixingvat.container.MixingVatNclrGUI;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.contents.machines.reactors.lftr.components.element.MSRElementTE;
import com.ntmcursed.contents.machines.reactors.lftr.components.element.MSRElementTE.MSRFuelData;
import com.ntmcursed.contents.network.FFNBT;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFProvider;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFReceiver;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dev.machine.LCETileEntityMachineBase;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.fluids.traits.FT_LFTRCoolant;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Map;
import java.util.Map.Entry;

/** Core tile entity for the Mixing Vat blending molten salt coolants with fissile/fertile fuel items. */
public class MixingVatTE extends LCETileEntityMachineBase
		implements LeafiaPacketReceiver, IEnergyReceiverMK2, IFluidHandler, IGUIProvider, IFFReceiver, IFFProvider {

	public long power;
	public static final int maxPower = 100_000;
	static final int maxProgress = 20 * 3;
	private static final int[] FUEL_SLOTS = new int[]{15, 16, 17, 18, 19, 20};

	public int progress = 0;
	public FluidTank tankNc0 = new FluidTank(4000);
	public FluidTank tankNc1 = new FluidTank(4000);
	public FluidType inputTypeNc = CursedFluids.FLUORIDE != null ? CursedFluids.FLUORIDE : Fluids.NONE;

	public float mixerRot = -1.0F;
	public float prevRot = 0.0F;
	public boolean nuclearMode = true;

	private AxisAlignedBB bb = null;

	public MixingVatTE() {
		super(3 + 10 + 10);
	}

	public long getProgressScaled(long i) {
		return (progress * i) / maxProgress;
	}

	@Override
	public String getName() {
		return "tile.mixingvat.name";
	}

	@Override
	public void setPower(long power) {
		this.power = power;
	}

	@Override
	public long getPower() {
		return power;
	}

	@Override
	public long getMaxPower() {
		return maxPower;
	}

	public long getPowerRemainingScaled(long i) {
		return (power * i) / maxPower;
	}

	public static ForgeDirection fromVector(Vec3 vec) {
		if (vec == null) {
			return null;
		}
		double ax = Math.abs(vec.xCoord);
		double ay = Math.abs(vec.yCoord);
		double az = Math.abs(vec.zCoord);
		if (ax >= ay && ax >= az) {
			return vec.xCoord >= 0.0D ? ForgeDirection.EAST : ForgeDirection.WEST;
		} else if (ay >= ax && ay >= az) {
			return vec.yCoord >= 0.0D ? ForgeDirection.UP : ForgeDirection.DOWN;
		} else {
			return vec.zCoord >= 0.0D ? ForgeDirection.SOUTH : ForgeDirection.NORTH;
		}
	}

	public ForgeDirection getFacingForward() {
		if (worldObj == null || !(getBlockType() instanceof AddonBlockDummyable)) {
			return null;
		}
		AddonBlockDummyable dummyable = (AddonBlockDummyable) getBlockType();
		FiaMatrix mat = dummyable.getRotationMat(worldObj, new BlockPos(xCoord, yCoord, zCoord));
		if (mat == null) {
			return null;
		}
		return fromVector(mat.frontVector);
	}

	public ForgeDirection getFacing() {
		if (worldObj == null || !(getBlockType() instanceof AddonBlockDummyable)) {
			return null;
		}
		AddonBlockDummyable dummyable = (AddonBlockDummyable) getBlockType();
		FiaMatrix mat = dummyable.getRotationMat(worldObj, new BlockPos(xCoord, yCoord, zCoord));
		if (mat == null) {
			return null;
		}
		mat = mat.rotateY(180.0D);
		return fromVector(mat.frontVector);
	}

	@Override
	public boolean canConnect(ForgeDirection dir) {
		if (dir == ForgeDirection.UNKNOWN) {
			return false;
		}
		ForgeDirection back = getFacing();
		return back != null && dir == back;
	}

	@Override
	public boolean canConnect(FluidStack stack, ForgeDirection dir) {
		if (dir == ForgeDirection.UNKNOWN || dir == ForgeDirection.UP || dir == ForgeDirection.DOWN) {
			return false;
		}
		ForgeDirection forward = getFacingForward();
		if (forward != null && dir == forward) {
			return false;
		}
		if (stack != null && stack.getFluid() != null) {
			if (!nuclearMode) {
				return false;
			}
			FluidType ntmf = CursedFluidCompat.fromFF(stack.getFluid());
			return ntmf != null && ntmf != Fluids.NONE && ntmf.hasTrait(FT_LFTRCoolant.class);
		}
		return true;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		return new FluidTankInfo[]{tankNc0.getInfo(), tankNc1.getInfo()};
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		if (!nuclearMode || fluid == null) {
			return false;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(fluid);
		if (ntmf == null || ntmf == Fluids.NONE || !ntmf.hasTrait(FT_LFTRCoolant.class)) {
			return false;
		}
		return tankNc0.getFluid() == null || tankNc0.getFluid().getFluid().equals(fluid);
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		return false;
	}

	public boolean canDrainOut(Fluid fluid) {
		if (!nuclearMode) {
			return false;
		}
		return fluid == null || (tankNc1.getFluid() != null && tankNc1.getFluid().getFluid().equals(fluid));
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		if (from != ForgeDirection.UNKNOWN) {
			ForgeDirection back = getFacing();
			if (back != null && from != back) {
				return 0;
			}
		}
		return fillFluidInput(resource, doFill);
	}

	public int fillFluidInput(FluidStack resource, boolean doFill) {
		if (!nuclearMode || resource == null || resource.getFluid() == null || resource.amount <= 0) {
			return 0;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(resource.getFluid());
		if (ntmf == null || ntmf == Fluids.NONE || !ntmf.hasTrait(FT_LFTRCoolant.class)) {
			return 0;
		}
		if (tankNc0.getFluid() != null && !tankNc0.getFluid().getFluid().equals(resource.getFluid())) {
			return 0;
		}
		int space = tankNc0.getCapacity() - tankNc0.getFluidAmount();
		int accepted = Math.min(space, resource.amount);
		if (accepted <= 0) {
			return 0;
		}
		if (!doFill) {
			return accepted;
		}
		return LeafiaUtil.fillFF(new FluidTank(resource.copy(), resource.amount), tankNc0, accepted);
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		return null;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		return null;
	}

	public FluidStack drainOut(FluidStack resource, boolean doDrain) {
		if (!nuclearMode || resource == null || resource.getFluid() == null || tankNc1.getFluid() == null) {
			return null;
		}
		if (!tankNc1.getFluid().getFluid().equals(resource.getFluid())) {
			return null;
		}
		return tankNc1.drain(resource.amount, doDrain);
	}

	public FluidStack drainOut(int maxDrain, boolean doDrain) {
		if (!nuclearMode) {
			return null;
		}
		return tankNc1.drain(maxDrain, doDrain);
	}

	public boolean isFuelItem(ItemStack stack) {
		return getFuelType(stack) != null;
	}

	MSRFuel getFuelType(ItemStack stack) {
		if (stack == null || stack.getItem() == null || stack.stackSize <= 0) {
			return null;
		}
		Item item = stack.getItem();
		for (Entry<MSRFuel, MSRFuelData> entry : MSRElementTE.FUEL_DATA.entrySet()) {
			MSRFuelData data = entry.getValue();
			for (Item i : data.items) {
				if (i != null && i.equals(item)) {
					return entry.getKey();
				}
			}
		}
		for (int oreID : OreDictionary.getOreIDs(stack)) {
			String id = OreDictionary.getOreName(oreID);
			for (Entry<MSRFuel, MSRFuelData> entry : MSRElementTE.FUEL_DATA.entrySet()) {
				MSRFuelData data = entry.getValue();
				for (String dict : data.dicts) {
					if (dict.equals(id)) {
						return entry.getKey();
					}
				}
			}
		}
		return null;
	}

	private Map<String, Double> createMixture() {
		Map<String, Double> mixture = new LeafiaMap<String, Double>();
		for (int i = 15; i < 21; i++) {
			ItemStack stack = slots[i];
			MSRFuel fuel = getFuelType(stack);
			if (fuel != null) {
				Double cur = mixture.get(fuel.name());
				mixture.put(fuel.name(), (cur != null ? cur : 0.0D) + 1.0D);
			}
		}
		return mixture;
	}

	private void trySubscribePower(World world, int x, int y, int z, ForgeDirection dir) {
		TileEntity te = Compat.getTileStandard(world, x, y, z);
		if (te instanceof IEnergyConductorMK2) {
			IEnergyConductorMK2 con = (IEnergyConductorMK2) te;
			if (!con.canConnect(dir.getOpposite())) {
				return;
			}
			Nodespace.PowerNode node = Nodespace.getNode(world, x, y, z);
			if (node != null && node.hasValidNet()) {
				node.net.addReceiver(this);
			}
		}
	}

	@Override
	public int[] getAccessibleSlotsFromSide(int side) {
		return FUEL_SLOTS;
	}

	@Override
	public boolean isItemValidForSlot(int i, ItemStack stack) {
		if (stack == null || stack.getItem() == null) {
			return false;
		}
		if (i == 0) {
			return isBattery(stack);
		}
		if (i == 1 || i == 2) {
			return stack.getItem() instanceof ItemMachineUpgrade;
		}
		if (i == 13) {
			return true;
		}
		if (i >= 15 && i <= 20) {
			return isFuelItem(stack);
		}
		if (i == 21) {
			return stack.getItem() instanceof IItemFluidIdentifier;
		}
		return false;
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
		return false;
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			ForgeDirection facing = getFacingForward();
			if (facing != null) {
				ForgeDirection back = facing.getOpposite();
				ForgeDirection right = facing.getRotation(ForgeDirection.UP);
				ForgeDirection left = right.getOpposite();

				BlockPos backLeft = new BlockPos(xCoord + back.offsetX, yCoord + back.offsetY, zCoord + back.offsetZ);
				BlockPos backRight = new BlockPos(xCoord + right.offsetX + back.offsetX, yCoord + right.offsetY + back.offsetY, zCoord + right.offsetZ + back.offsetZ);
				BlockPos frontLeft = new BlockPos(xCoord + facing.offsetX * 2 + left.offsetX, yCoord + facing.offsetY * 2 + left.offsetY, zCoord + facing.offsetZ * 2 + left.offsetZ);
				BlockPos frontRight = new BlockPos(xCoord + facing.offsetX * 2 + right.offsetX * 2, yCoord + facing.offsetY * 2 + right.offsetY * 2, zCoord + facing.offsetZ * 2 + right.offsetZ * 2);

				trySubscribePower(worldObj, backLeft.getX(), backLeft.getY(), backLeft.getZ(), back);
				trySubscribePower(worldObj, backRight.getX(), backRight.getY(), backRight.getZ(), back);
				trySubscribePower(worldObj, frontLeft.getX(), frontLeft.getY(), frontLeft.getZ(), left);
				trySubscribePower(worldObj, frontRight.getX(), frontRight.getY(), frontRight.getZ(), right);

				power = Library.chargeTEFromItems(slots, 0, power, maxPower);

				FluidStack stack = tankNc0.getFluid();
				Map<String, Double> itemMixture = createMixture();
				if (stack != null && !itemMixture.isEmpty() && stack.amount >= 1000 && power > 1000L / 20L) {
					FluidStack mixed = stack.copy();
					mixed.amount = 1000;
					NBTTagCompound baseTag = mixed.tag != null ? (NBTTagCompound) mixed.tag.copy() : new NBTTagCompound();
					Map<String, Double> mixture = MSRTEBase.readMixture(MSRTEBase.nbtProtocol(baseTag));
					for (Entry<String, Double> entry : itemMixture.entrySet()) {
						Double cur = mixture.get(entry.getKey());
						mixture.put(entry.getKey(), (cur != null ? cur : 0.0D) + entry.getValue());
					}
					baseTag.setTag("itemMixture", MSRTEBase.writeMixture(mixture));
					mixed.tag = baseTag;

					boolean canAcceptOutput = tankNc1.getFluidAmount() + 1000 <= tankNc1.getCapacity()
							&& (tankNc1.getFluid() == null || (tankNc1.getFluid().getFluid().equals(mixed.getFluid())
							&& FFNBT.areTagsCompatible(mixed, tankNc1)));
					if (canAcceptOutput) {
						power -= 1000L / 20L;
						progress++;
						if (progress >= maxProgress) {
							progress = 0;
							LeafiaUtil.fillFF(new FluidTank(mixed, 1000), tankNc1, 1000);
							tankNc0.drain(1000, true);
							for (int i = 15; i < 21; i++) {
								if (slots[i] != null && getFuelType(slots[i]) != null) {
									slots[i].stackSize--;
									if (slots[i].stackSize <= 0) {
										slots[i] = null;
									}
								}
							}
							this.markDirty();
						}
					} else {
						progress = 0;
					}
				} else {
					progress = 0;
				}

				if (nuclearMode) {
					ItemStack filterStack = slots[21];
					if (filterStack != null && filterStack.getItem() instanceof IItemFluidIdentifier) {
						IItemFluidIdentifier id = (IItemFluidIdentifier) filterStack.getItem();
						FluidType type = id.getType(worldObj, xCoord, yCoord, zCoord, filterStack);
						Fluid ff = type != null ? CursedFluidCompat.toFF(type) : null;
						if (type != null && type.hasTrait(FT_LFTRCoolant.class) && slots[22] == null && ff != null) {
							ItemStack moved = filterStack.copy();
							moved.stackSize = 1;
							slots[22] = moved;
							filterStack.stackSize--;
							if (filterStack.stackSize <= 0) {
								slots[21] = null;
							}
							inputTypeNc = type;
							if (tankNc0.getFluid() != null && !ff.equals(tankNc0.getFluid().getFluid())) {
								tankNc0.drain(9999, true);
							}
							if (tankNc1.getFluid() != null && !ff.equals(tankNc1.getFluid().getFluid())) {
								tankNc1.drain(9999, true);
							}
							this.markDirty();
						}
					}
					tryProvide(tankNc1, worldObj, frontLeft, left);
					tryProvide(tankNc1, worldObj, frontRight, right);
					Fluid ffInput = CursedFluidCompat.toFF(inputTypeNc);
					if (ffInput != null) {
						trySubscribe(tankNc0, new FluidStack(ffInput, 0), worldObj, backLeft, back);
						trySubscribe(tankNc0, new FluidStack(ffInput, 0), worldObj, backRight, back);
					}
				}
			}

			LeafiaPacket._start(this)
					.__write(0, power)
					.__write(1, nuclearMode)
					.__write(2, progress)
					.__write(6, tankNc0.writeToNBT(new NBTTagCompound()))
					.__write(7, tankNc1.writeToNBT(new NBTTagCompound()))
					.__write(8, inputTypeNc != null ? inputTypeNc.getID() : Fluids.NONE.getID())
					.__sendToAffectedClients();
			markChanged();
		} else {
			if (mixerRot == -1.0F) {
				mixerRot = worldObj.rand.nextFloat() * 360.0F;
			}
			prevRot = mixerRot;
			if (progress > 0) {
				this.mixerRot += 9.0F;
				if (this.mixerRot >= 360.0F) {
					this.mixerRot -= 360.0F;
					this.prevRot -= 360.0F;
				}
			}
		}
	}

	@Override
	public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new MixingVatContainer(player.inventory, this);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new MixingVatNclrGUI(player.inventory, this);
	}

	@Override
	public String getPacketIdentifier() {
		return "MIXING_VAT";
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		if (compound.hasKey("nuclear")) {
			nuclearMode = compound.getBoolean("nuclear");
		}
		if (compound.hasKey("filter")) {
			FluidType loaded = Fluids.fromID(compound.getInteger("filter"));
			if (loaded != null && loaded != Fluids.NONE && loaded.hasTrait(FT_LFTRCoolant.class)) {
				inputTypeNc = loaded;
			}
		}
		tankNc0.readFromNBT(compound.getCompoundTag("tankNc0"));
		tankNc1.readFromNBT(compound.getCompoundTag("tankNc1"));
		progress = compound.getInteger("progress");
		power = compound.getLong("power");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setBoolean("nuclear", nuclearMode);
		compound.setInteger("filter", inputTypeNc != null ? inputTypeNc.getID() : Fluids.NONE.getID());
		compound.setTag("tankNc0", tankNc0.writeToNBT(new NBTTagCompound()));
		compound.setTag("tankNc1", tankNc1.writeToNBT(new NBTTagCompound()));
		compound.setInteger("progress", progress);
		compound.setLong("power", power);
		super.writeToNBT(compound);
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case 0:
				if (value instanceof Long) {
					power = (Long) value;
				}
				break;
			case 1:
				if (value instanceof Boolean) {
					nuclearMode = (Boolean) value;
				}
				break;
			case 2:
				if (value instanceof Integer) {
					progress = (Integer) value;
				}
				break;
			case 6:
				if (value instanceof NBTTagCompound) {
					tankNc0.readFromNBT((NBTTagCompound) value);
				}
				break;
			case 7:
				if (value instanceof NBTTagCompound) {
					tankNc1.readFromNBT((NBTTagCompound) value);
				}
				break;
			case 8:
				if (value instanceof Integer) {
					FluidType parsed = Fluids.fromID((Integer) value);
					inputTypeNc = parsed != null ? parsed : Fluids.NONE;
				}
				break;
			default:
				break;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (key == 0) {
			tankNc1.drain(5000, true);
			this.markDirty();
			markChanged();
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}

	@Override
	public FluidTank getSendingTank(FluidStack stack) {
		return tankNc1;
	}

	@Override
	public FluidTank getCorrespondingTank(FluidStack stack) {
		return tankNc0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		if (bb == null) {
			bb = AxisAlignedBB.getBoundingBox(
					xCoord - 2,
					yCoord,
					zCoord - 2,
					xCoord + 3,
					yCoord + 2,
					zCoord + 3
			);
		}
		return bb;
	}

	@Override
	public double getMaxRenderDistanceSquared() {
		return 65536.0D;
	}
}
