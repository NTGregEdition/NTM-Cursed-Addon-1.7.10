package com.ntmcursed.contents.machines.reactors.lftr.components.element;

import com.hbm.blocks.IRadResistantBlock;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.lftr.components.MSRTEBase;
import com.ntmcursed.contents.machines.reactors.lftr.components.arbitrary.MSRArbitraryBlock;
import com.ntmcursed.contents.machines.reactors.lftr.components.arbitrary.MSRArbitraryTE;
import com.ntmcursed.dev.LeafiaDebug.Tracker;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat.MSRFuel;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import java.util.EnumMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;

/** LFTR Reaction Chamber tile entity driving molten salt fission, breeding, decay, and moderation. */
public class MSRElementTE extends MSRTEBase {
	public enum MSRByproduct {
		th232(
			1.0D,
			new Pair<String, Double>("pa233", 1.0D)
		),
		pa233(
			1.0D,
			new Pair<String, Double>("pa234", 1.0D)
		),
		pa233_decay(
			1.0D,
			new Pair<String, Double>("u233", 1.0D)
		),
		u233(
			1.0D,
			new Pair<String, Double>("u235", 1.0D)
		);

		public final double division;
		public final Pair<String, Double>[] byproducts;

		@SafeVarargs
		MSRByproduct(double division, Pair<String, Double>... byproducts) {
			this.division = division;
			this.byproducts = byproducts;
		}
	}

	public static final class MSRFuelData {
		public final Item[] items;
		public final String[] dicts;
		public final String funcString;
		public final Function<Double, Double> function;
		public final double decayRate;
		public final MSRByproduct decayProduct;
		public final double heatPerFlux;
		public final MSRByproduct byproduct;
		public final double life;

		public MSRFuelData(Item[] items, String[] dicts, String funcString, Function<Double, Double> function,
				double heatPerFlux, MSRByproduct byproduct, double life, double decayRate, MSRByproduct decayProduct) {
			this.items = items;
			this.dicts = dicts;
			this.funcString = funcString;
			this.function = function;
			this.heatPerFlux = heatPerFlux;
			this.byproduct = byproduct;
			this.life = life;
			this.decayRate = decayRate;
			this.decayProduct = decayProduct;
		}
	}

	public static final Map<MSRFuel, MSRFuelData> FUEL_DATA = new EnumMap<MSRFuel, MSRFuelData>(MSRFuel.class);
	static {
		FUEL_DATA.put(MSRFuel.th232, new MSRFuelData(
			new Item[0],
			new String[]{ OreDictManager.TH232.nugget() },
			"x^0.3/B",
			new Function<Double, Double>() {
				@Override
				public Double apply(Double x) {
					return Math.pow(x, 0.3D);
				}
			},
			0.3D,
			MSRByproduct.th232,
			30000000.0D,
			0.0D,
			null
		));
		FUEL_DATA.put(MSRFuel.pa233, new MSRFuelData(
			new Item[0],
			new String[0],
			"x^0.3/B",
			new Function<Double, Double>() {
				@Override
				public Double apply(Double x) {
					return Math.pow(x, 0.3D);
				}
			},
			1.0D,
			MSRByproduct.pa233,
			10000.0D,
			0.03D,
			MSRByproduct.pa233_decay
		));
		FUEL_DATA.put(MSRFuel.u233, new MSRFuelData(
			new Item[0],
			new String[]{ OreDictManager.U233.nugget() },
			"x^0.85/B",
			new Function<Double, Double>() {
				@Override
				public Double apply(Double x) {
					return Math.pow(x, 0.85D);
				}
			},
			1.0D,
			MSRByproduct.u233,
			600000000.0D,
			0.0D,
			null
		));
		FUEL_DATA.put(MSRFuel.u235, new MSRFuelData(
			new Item[0],
			new String[]{ OreDictManager.U235.nugget() },
			"x^0.75/B",
			new Function<Double, Double>() {
				@Override
				public Double apply(Double x) {
					return Math.pow(x, 0.75D);
				}
			},
			1.0D,
			null,
			0.0D,
			0.0D,
			null
		));
		FUEL_DATA.put(MSRFuel.pa234, new MSRFuelData(
			new Item[0],
			new String[0],
			"x^0.15/B",
			new Function<Double, Double>() {
				@Override
				public Double apply(Double x) {
					return Math.pow(x, 0.15D);
				}
			},
			1.0D,
			null,
			0.0D,
			0.0D,
			null
		));
	}

	public BlockPos control = null;
	public double restriction = 0.0D;

	void decay() {
		double b = tank.getFluidAmount() / 1000.0D;
		FluidStack stack = tank.getFluid();
		if (stack != null) {
			NBTTagCompound nbt = nbtProtocol(stack.tag);
			Map<String, Double> mixture = readMixture(nbt);
			for (Entry<String, Double> entry : mixture.entrySet()) {
				Double mixObj = mixture.get(entry.getKey());
				if (mixObj == null || mixObj <= 0.0D) {
					continue;
				}
				double mix = mixObj;
				try {
					MSRFuel fuel = MSRFuel.valueOf(entry.getKey());
					MSRFuelData type = FUEL_DATA.get(fuel);
					if (type != null && type.decayProduct != null) {
						double addAmt = type.decayRate * mix * b * 0.05D;
						for (Pair<String, Double> byproduct : type.decayProduct.byproducts) {
							addMixture(mixture, byproduct.getKey(), addAmt / type.decayProduct.division);
						}
						double perc = mix - addAmt;
						mixture.put(entry.getKey(), perc);
						if (perc <= 0.0D) {
							mixture.remove(entry.getKey());
						}
					}
				} catch (IllegalArgumentException ignored) {
				}
			}
			nbt.setTag("itemMixture", writeMixture(mixture));
			stack.tag = nbt;
		}
	}

	Block getBlockArbitrary(BlockPos pos) {
		Block block = worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ());
		if (block instanceof MSRArbitraryBlock) {
			TileEntity te = worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
			if (te instanceof MSRArbitraryTE) {
				MSRArbitraryTE arbitrary = (MSRArbitraryTE) te;
				ItemStack slot0 = arbitrary.slots[0];
				if (slot0 != null && slot0.getItem() instanceof ItemBlock) {
					block = Block.getBlockFromItem(slot0.getItem());
				}
			}
		}
		return block;
	}

	BlockPos toBlockPos(FiaMatrix mat) {
		return new BlockPos(mat.position.xCoord, mat.position.yCoord, mat.position.zCoord);
	}

	FiaMatrix toFiaMatrix(BlockPos pos) {
		return new FiaMatrix(Vec3.createVectorHelper(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D));
	}

	boolean isModerator(Block block) {
		if (block == null) {
			return false;
		}
		String regName = String.valueOf(Block.blockRegistry.getNameForObject(block));
		return ("_" + regName + "_").matches(".*[^a-z]graphite[^a-z].*");
	}

	boolean isRadResistant(Block block) {
		return block instanceof IRadResistantBlock;
	}

	MSRElementTE getReactionTarget(BlockPos pos) {
		Block block = getBlockArbitrary(pos);
		if (block == ModBlocks.pwr_reflector) {
			return this;
		}
		TileEntity te = worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (te instanceof MSRElementTE) {
			return (MSRElementTE) te;
		}
		return null;
	}

	void addMixture(Map<String, Double> mixture, String fuelType, double amt) {
		Double cur = mixture.get(fuelType);
		mixture.put(fuelType, (cur != null ? cur : 0.0D) + amt);
	}

	void react(MSRElementTE te, double distance, double multiplier) {
		double b = te.tank.getFluidAmount() / 2000.0D + tank.getFluidAmount() / 2000.0D;
		FluidStack stack0 = tank.getFluid();
		FluidStack stack1 = te.tank.getFluid();
		if (stack0 != null) {
			double y = 0.0D;
			NBTTagCompound nbt = nbtProtocol(stack0.tag);
			double curRestriction = Math.max(restriction, te.restriction);
			multiplier *= (1.0D - curRestriction);
			multiplier /= distance / 2.0D;
			if (stack1 != null) {
				Map<String, Double> mixture = readMixture(nbt);
				double otherHeat = nbtProtocol(stack1.tag).getDouble("heat") + getBaseTemperature(CursedFluidCompat.fromFF(stack0.getFluid()));
				for (Entry<String, Double> entry : mixture.entrySet()) {
					Double mixObj = mixture.get(entry.getKey());
					if (mixObj == null || mixObj <= 0.0D) {
						continue;
					}
					double mix = mixObj;
					try {
						MSRFuel fuel = MSRFuel.valueOf(entry.getKey());
						MSRFuelData type = FUEL_DATA.get(fuel);
						if (type != null) {
							double tempAdd = type.function.apply(otherHeat) * mix * b * multiplier;
							y += tempAdd;
							if (type.byproduct != null) {
								double addAmt = tempAdd / type.life;
								for (Pair<String, Double> byproduct : type.byproduct.byproducts) {
									addMixture(mixture, byproduct.getKey(), addAmt / type.byproduct.division);
								}
								double perc = mix - addAmt;
								mixture.put(entry.getKey(), perc);
								if (perc <= 0.0D) {
									mixture.remove(entry.getKey());
								}
							}
						}
					} catch (IllegalArgumentException ignored) {
					}
				}
				nbt.setTag("itemMixture", writeMixture(mixture));
			}
			double heat = nbt.getDouble("heat");
			double heatMg = y - heat;
			heat += Math.pow(Math.abs(heatMg), 0.2D) * Math.signum(heatMg);
			nbt.setDouble("heat", heat);
			stack0.tag = nbt;
		}
	}

	void reactCorners2D(FiaMatrix mat, Map<BlockPos, Block> blocks) {
		Tracker._startProfile(this, "reactCorners2D");
		for (int x = -1; x <= 1; x += 2) {
			for (int y = -1; y <= 1; y += 2) {
				BlockPos a = toBlockPos(mat.translate(x, 0, 0));
				BlockPos b = toBlockPos(mat.translate(0, y, 0));
				BlockPos c = toBlockPos(mat.translate(x, y, 0));
				Block blockA = blocks.containsKey(a) ? blocks.get(a) : Blocks.air;
				Block blockB = blocks.containsKey(b) ? blocks.get(b) : Blocks.air;
				boolean moderatedA = isModerator(blockA);
				boolean moderatedB = isModerator(blockB);
				boolean resistantA = isRadResistant(blockA);
				boolean resistantB = isRadResistant(blockB);
				if (!resistantA && !resistantB) {
					MSRElementTE te = getReactionTarget(c);
					if (te != null) {
						react(te, 2.0D, (moderatedA || moderatedB) ? 2.0D : 0.5D);
					}
				}
				Tracker._tracePosition(this, c, moderatedA, moderatedB);
			}
		}
		Tracker._endProfile(this);
	}

	void reactCorners() {
		Tracker._startProfile(this, "reactCorners");
		BlockPos self = new BlockPos(xCoord, yCoord, zCoord);
		Map<BlockPos, Block> map = new LeafiaMap<BlockPos, Block>();
		for (ForgeDirection value : ForgeDirection.VALID_DIRECTIONS) {
			BlockPos p = self.offset(value);
			map.put(p, getBlockArbitrary(p));
		}
		FiaMatrix mat = toFiaMatrix(self);
		reactCorners2D(mat, map);
		reactCorners2D(mat.rotateY(90.0D), map);
		reactCorners2D(mat.rotateX(90.0D), map);
		Tracker._endProfile(this);
	}

	void reactLine(ForgeDirection facing) {
		Tracker._startProfile(this, "reactLine");
		BlockPos self = new BlockPos(xCoord, yCoord, zCoord);
		boolean moderated = false;
		for (int i = 1; i <= 4; i++) {
			BlockPos p = self.offset(facing, i);
			Tracker._tracePosition(this, p, "moderated: " + moderated);
			Block block = getBlockArbitrary(p);
			if (isModerator(block)) {
				moderated = true;
			}
			MSRElementTE te = getReactionTarget(p);
			if (te != null) {
				react(te, i, moderated ? 2.0D : 0.5D);
				Tracker._endProfile(this);
				return;
			}
			if (isRadResistant(block)) {
				Tracker._endProfile(this);
				return;
			}
		}
		Tracker._endProfile(this);
	}

	@Override
	public String getPacketIdentifier() {
		return "LFTR_FUEL";
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (!worldObj.isRemote) {
			decay();
			reactCorners();
			for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
				reactLine(face);
			}
			LeafiaPacket._start(this).__write((byte) 0, restriction).__sendToAffectedClients();
			markChanged();
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		restriction = compound.getDouble("restriction");
		if (compound.hasKey("controlX")) {
			control = new BlockPos(
				compound.getInteger("controlX"),
				compound.getInteger("controlY"),
				compound.getInteger("controlZ")
			);
		} else {
			control = null;
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setDouble("restriction", restriction);
		if (control != null) {
			compound.setInteger("controlX", control.getX());
			compound.setInteger("controlY", control.getY());
			compound.setInteger("controlZ", control.getZ());
		} else {
			compound.removeTag("controlX");
			compound.removeTag("controlY");
			compound.removeTag("controlZ");
		}
		super.writeToNBT(compound);
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0 && value instanceof Double) {
			restriction = (Double) value;
		}
	}
}
