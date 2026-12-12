package com.ntmcursed.contents.machines.powercores.ams.base;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCatalyst;
import com.hbm.items.special.ItemAMSCore;
import com.hbm.lib.Library;
import com.hbm.lib.ModDamageSource;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteResonator;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.ArmorUtil;
import com.ntmcursed.contents.machines.powercores.ams.base.container.AMSBaseContainer;
import com.ntmcursed.contents.machines.powercores.ams.base.container.AMSBaseUI;
import com.ntmcursed.contents.machines.powercores.ams.emitter.AMSEmitterTE;
import com.ntmcursed.contents.machines.powercores.ams.stabilizer.AMSStabilizerTE;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.fluids.traits.FT_DFCFuel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Random;

/** Core TileEntity for {@link AMSBaseBlock} managing fuel/coolant, stabilization field, and power output. */
public class AMSBaseTE extends TileEntityMachineBase implements IFluidStandardReceiverMK2, IEnergyProviderMK2, IGUIProvider, LeafiaPacketReceiver {

	public long power = 0;
	public static final long maxPower = 1000000000000000L;
	public int field = 0;
	public static final int maxField = 100;
	public int efficiency = 0;
	public static final int maxEfficiency = 100;
	public int heat = 0;
	public static final int maxHeat = 5000;
	public int age = 0;
	public int warning = 0;
	public int mode = 0;
	public boolean locked = false;
	public FluidTank[] tanks;
	public int color = -1;
	public boolean needsUpdate;
	public boolean syncResonators = false;

	private final Random rand = new Random();
	private TilePort.PortDef[] cachedPorts;

	public AMSBaseTE() {
		super(16);
		tanks = new FluidTank[4];
		needsUpdate = false;

		tanks[0] = new FluidTank(Fluids.COOLANT, 8000);
		tanks[1] = new FluidTank(Fluids.CRYOGEL, 8000);
		tanks[2] = new FluidTank(Fluids.DEUTERIUM, 8000);
		tanks[3] = new FluidTank(Fluids.TRITIUM, 8000);
	}

	@Override
	public String getName() {
		return "tile.ams_base.name";
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		power = compound.getLong("power");
		field = compound.getInteger("field");
		efficiency = compound.getInteger("efficiency");
		heat = compound.getInteger("heat");
		locked = compound.getBoolean("locked");
		if (compound.hasKey("coolantA")) {
			tanks[0].readFromNBT(compound, "coolantA");
		}
		if (compound.hasKey("coolantB")) {
			tanks[1].readFromNBT(compound, "coolantB");
		}
		if (compound.hasKey("fuelA")) {
			tanks[2].readFromNBT(compound, "fuelA");
		}
		if (compound.hasKey("fuelB")) {
			tanks[3].readFromNBT(compound, "fuelB");
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setLong("power", power);
		compound.setInteger("field", field);
		compound.setInteger("efficiency", efficiency);
		compound.setInteger("heat", heat);
		compound.setBoolean("locked", locked);
		tanks[0].writeToNBT(compound, "coolantA");
		tanks[1].writeToNBT(compound, "coolantB");
		tanks[2].writeToNBT(compound, "fuelA");
		tanks[3].writeToNBT(compound, "fuelB");
	}

	protected TilePort.PortDef[] getPorts() {
		if (cachedPorts == null) {
			cachedPorts = new TilePort.PortDef[] {
				TilePort.PortDef.make(xCoord, yCoord, zCoord, ForgeDirection.DOWN),
				TilePort.PortDef.make(xCoord, yCoord, zCoord - 1, ForgeDirection.NORTH),
				TilePort.PortDef.make(xCoord, yCoord, zCoord + 1, ForgeDirection.SOUTH),
				TilePort.PortDef.make(xCoord + 1, yCoord, zCoord, ForgeDirection.EAST),
				TilePort.PortDef.make(xCoord - 1, yCoord, zCoord, ForgeDirection.WEST)
			};
		}
		return cachedPorts;
	}

	@Override
	public void updateEntity() {
		boolean isSetUp = slots[8] != null && slots[8].getItem() instanceof ItemCatalyst
				&& slots[9] != null && slots[9].getItem() instanceof ItemCatalyst
				&& slots[10] != null && slots[10].getItem() instanceof ItemCatalyst
				&& slots[11] != null && slots[11].getItem() instanceof ItemCatalyst
				&& slots[12] != null && slots[12].getItem() instanceof ItemAMSCore;

		if (!worldObj.isRemote) {
			if (needsUpdate) {
				needsUpdate = false;
			}

			if (!locked) {
				setupAllPorts(getPorts());
				updatePortPOFIFO();

				LeafiaUtil.setTypeBy(tanks[0], 0, 1, slots, AMSBaseTE::isValidCoolant, tanks[1].getTankType());
				LeafiaUtil.setTypeBy(tanks[1], 2, 3, slots, AMSBaseTE::isValidCoolant, tanks[0].getTankType());
				LeafiaUtil.setTypeBy(tanks[2], 4, 5, slots, AMSBaseTE::isValidFuel, tanks[3].getTankType());
				LeafiaUtil.setTypeBy(tanks[3], 6, 7, slots, AMSBaseTE::isValidFuel, tanks[2].getTankType());

				age++;
				if (age >= 20) {
					age = 0;
				}

				int f1 = 0, f2 = 0, f3 = 0, f4 = 0;
				int booster = 0;

				TileEntity teEast = worldObj.getTileEntity(xCoord + 6, yCoord, zCoord);
				if (teEast instanceof AMSStabilizerTE) {
					AMSStabilizerTE te = (AMSStabilizerTE) teEast;
					if (!te.locked && AMSStabilizerTE.rotateShitfuck(te.getBlockMetadata()) - 10 == 4) {
						f1 = te.efficiency;
						if (te.mode == 2) {
							booster++;
						}
					}
				}
				TileEntity teWest = worldObj.getTileEntity(xCoord - 6, yCoord, zCoord);
				if (teWest instanceof AMSStabilizerTE) {
					AMSStabilizerTE te = (AMSStabilizerTE) teWest;
					if (!te.locked && AMSStabilizerTE.rotateShitfuck(te.getBlockMetadata()) - 10 == 5) {
						f2 = te.efficiency;
						if (te.mode == 2) {
							booster++;
						}
					}
				}
				TileEntity teSouth = worldObj.getTileEntity(xCoord, yCoord, zCoord + 6);
				if (teSouth instanceof AMSStabilizerTE) {
					AMSStabilizerTE te = (AMSStabilizerTE) teSouth;
					if (!te.locked && AMSStabilizerTE.rotateShitfuck(te.getBlockMetadata()) - 10 == 2) {
						f3 = te.efficiency;
						if (te.mode == 2) {
							booster++;
						}
					}
				}
				TileEntity teNorth = worldObj.getTileEntity(xCoord, yCoord, zCoord - 6);
				if (teNorth instanceof AMSStabilizerTE) {
					AMSStabilizerTE te = (AMSStabilizerTE) teNorth;
					if (!te.locked && AMSStabilizerTE.rotateShitfuck(te.getBlockMetadata()) - 10 == 3) {
						f4 = te.efficiency;
						if (te.mode == 2) {
							booster++;
						}
					}
				}

				this.field = Math.round(calcField(f1, f2, f3, f4));

				mode = 0;
				if (field > 0) {
					mode = 1;
				}
				if (booster > 0) {
					mode = 2;
				}

				TileEntity teTop = worldObj.getTileEntity(xCoord, yCoord + 9, zCoord);
				if (teTop instanceof AMSEmitterTE) {
					this.efficiency = ((AMSEmitterTE) teTop).efficiency;
				} else {
					this.efficiency = 0;
				}

				this.color = -1;

				float powerMod = 1;
				float heatMod = 1;
				float fuelMod = 1;
				long powerBase = 0;
				int heatBase = 0;
				int fuelBase = 0;

				if (isSetUp && hasResonators() && efficiency > 0) {
					int a = ((ItemCatalyst) slots[8].getItem()).getColor();
					int b = ((ItemCatalyst) slots[9].getItem()).getColor();
					int c = ((ItemCatalyst) slots[10].getItem()).getColor();
					int d = ((ItemCatalyst) slots[11].getItem()).getColor();

					int e = this.calcAvgHex(a, b);
					int f = this.calcAvgHex(c, d);
					this.color = this.calcAvgHex(e, f);

					for (int i = 8; i < 12; i++) {
						powerBase += ItemCatalyst.getPowerAbs(slots[i]);
						powerMod *= ItemCatalyst.getPowerMod(slots[i]);
						heatMod *= ItemCatalyst.getHeatMod(slots[i]);
						fuelMod *= ItemCatalyst.getFuelMod(slots[i]);
					}

					powerBase = ItemAMSCore.getPowerBase(slots[12]) * 2000000L;
					heatBase = (int) (Math.sqrt(ItemAMSCore.getHeatBase(slots[12])) * 220);
					fuelBase = (int) (ItemAMSCore.getFuelBase(slots[12]) * (100 / 15f));

					powerBase *= this.efficiency;
					powerBase *= Math.pow(1.25F, booster);
					heatBase *= Math.pow(1.25F, booster);
					heatBase *= (100 - field);

					if (getFuelPower(tanks[2].getTankType()) > 0 && getFuelPower(tanks[3].getTankType()) > 0
							&& tanks[2].getFill() > 0 && tanks[3].getFill() > 0) {

						power += (powerBase * powerMod * gauss(1, (heat - (maxHeat / 2)) / (float) maxHeat))
								/ 1000 * getFuelPower(tanks[2].getTankType()) * getFuelPower(tanks[3].getTankType());
						heat += (heatBase * heatMod) / (float) (this.field / 100F);

						int fuelDrain = (int) (fuelBase * fuelMod);
						tanks[2].setFill(Math.max(0, tanks[2].getFill() - fuelDrain));
						tanks[3].setFill(Math.max(0, tanks[3].getFill() - fuelDrain));

						radiation();

						if (heat > maxHeat) {
							explode();
							heat = maxHeat;
						} else if (field <= 0) {
							explode();
						}
					}
				}

				if (power > maxPower) {
					power = maxPower;
				}

				if (heat > 0 && tanks[0].getFill() > 0 && tanks[1].getFill() > 0) {
					heat -= (this.getCoolingStrength(tanks[0].getTankType()) * this.getCoolingStrength(tanks[1].getTankType()));

					tanks[0].setFill(Math.max(0, tanks[0].getFill() - 10));
					tanks[1].setFill(Math.max(0, tanks[1].getFill() - 10));

					if (heat < 0) {
						heat = 0;
					}
				}
			} else {
				if (powerPorts != null || fluidInPorts != null || fluidOutPorts != null) {
					destroyAllPorts();
				}
				field = 0;
				efficiency = 0;
				power = 0;
				warning = 33;
			}

			NBTTagCompound sendTanks = new NBTTagCompound();
			for (int i = 0; i < 4; i++) {
				tanks[i].writeToNBT(sendTanks, "tank" + i);
			}
			LeafiaPacket._start(this)
					.__write(0, power)
					.__write(1, locked)
					.__write(2, efficiency)
					.__write(3, heat)
					.__write(4, sendTanks)
					.__write(5, hasResonators())
					.__write(6, color)
					.__write(7, field)
					.__sendToClients(250);
		} else {
			if (!hasResonators()) {
				warning = 3;
			} else if (!isSetUp) {
				warning = 2;
			} else if (efficiency <= 0) {
				warning = 1;
			} else {
				warning = 0;
			}
		}
	}

	@SuppressWarnings("unchecked")
	private void radiation() {
		double maxSize = 5;
		double minSize = 0.5;
		double scale = minSize;
		scale += ((((double) this.tanks[2].getFill()) / ((double) this.tanks[2].getMaxFill()))
				+ (((double) this.tanks[3].getFill()) / ((double) this.tanks[3].getMaxFill()))) * ((maxSize - minSize) / 2);

		scale *= 0.60;

		List<Entity> list = worldObj.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(
				xCoord - 10 + 0.5, yCoord - 10 + 0.5 + 6, zCoord - 10 + 0.5,
				xCoord + 10 + 0.5, yCoord + 10 + 0.5 + 6, zCoord + 10 + 0.5));

		for (Entity e : list) {
			if (!(e instanceof EntityPlayer && ArmorUtil.checkForHazmat((EntityPlayer) e))) {
				if (!Library.isObstructed(worldObj, xCoord + 0.5, yCoord + 0.5 + 6, zCoord + 0.5, e.posX, e.posY + e.getEyeHeight(), e.posZ)) {
					e.attackEntityFrom(ModDamageSource.ams, 1000);
					e.setFire(3);
				}
			}
		}

		List<Entity> list2 = worldObj.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(
				xCoord - scale + 0.5, yCoord - scale + 0.5 + 6, zCoord - scale + 0.5,
				xCoord + scale + 0.5, yCoord + scale + 0.5 + 6, zCoord + scale + 0.5));

		for (Entity e : list2) {
			if (!(e instanceof EntityPlayer && ArmorUtil.checkForHaz2((EntityPlayer) e))) {
				e.attackEntityFrom(ModDamageSource.amsCore, 10000);
			}
		}
	}

	private void explode() {
		if (!worldObj.isRemote) {
			for (int i = 0; i < 10; i++) {
				EntityCloudFleijaRainbow cloud = new EntityCloudFleijaRainbow(this.worldObj, 100);
				cloud.posX = xCoord + rand.nextInt(201) - 100;
				cloud.posY = yCoord + rand.nextInt(201) - 100;
				cloud.posZ = zCoord + rand.nextInt(201) - 100;
				this.worldObj.spawnEntityInWorld(cloud);
			}

			int radius = (int) (50 + (double) (tanks[2].getFill() + tanks[3].getFill()) / 16000D * 150);

			worldObj.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(worldObj, radius, xCoord, yCoord, zCoord));

			worldObj.setBlockToAir(xCoord, yCoord, zCoord);
		}
	}

	public static boolean isValidCoolant(FluidType type) {
		return type != null && (type.equals(Fluids.WATER) || type.equals(Fluids.OIL) || type.equals(Fluids.COOLANT) || type.equals(Fluids.CRYOGEL));
	}

	private int getCoolingStrength(FluidType type) {
		if (type == null) {
			return 0;
		} else if (type == Fluids.WATER) {
			return 5;
		} else if (type == Fluids.OIL) {
			return 15;
		} else if (type == Fluids.COOLANT) {
			return this.heat / 250;
		} else if (type == Fluids.CRYOGEL) {
			return this.heat > heat / 2 ? 25 : 5;
		} else {
			return 0;
		}
	}

	public static boolean isValidFuel(FluidType type) {
		return getFuelPower(type) > 0;
	}

	public static int getFuelPower(FluidType type) {
		if (type == null) {
			return 0;
		} else if (type == Fluids.DEUTERIUM) {
			return 50;
		} else if (type == Fluids.TRITIUM) {
			return 75;
		} else {
			if (type.hasTrait(FT_DFCFuel.class)) {
				return (int) (type.getTrait(FT_DFCFuel.class).getModifier() * 49.6794871795);
			}
			return 0;
		}
	}

	private float gauss(float a, float x) {
		double amplifier = 0.10;
		return (float) ((1 / Math.sqrt(a * Math.PI)) * Math.pow(Math.E, -1 * Math.pow(x, 2) / amplifier));
	}

	private float calcField(int a, int b, int c, int d) {
		return (float) (a + b + c + d) * (a * 25 + b * 25 + c * 25 + d * 25) / 40000;
	}

	private int calcAvgHex(int h1, int h2) {
		int r1 = ((h1 & 0xFF0000) >> 16);
		int g1 = ((h1 & 0x00FF00) >> 8);
		int b1 = ((h1 & 0x0000FF) >> 0);

		int r2 = ((h2 & 0xFF0000) >> 16);
		int g2 = ((h2 & 0x00FF00) >> 8);
		int b2 = ((h2 & 0x0000FF) >> 0);

		int r = (((r1 + r2) / 2) << 16);
		int g = (((g1 + g2) / 2) << 8);
		int b = (((b1 + b2) / 2) << 0);

		return r | g | b;
	}

	public long getPowerScaled(long i) {
		return (power * i) / maxPower;
	}

	public int getEfficiencyScaled(int i) {
		return (efficiency * i) / maxEfficiency;
	}

	public int getFieldScaled(int i) {
		return (field * i) / maxField;
	}

	public int getHeatScaled(int i) {
		return (heat * i) / maxHeat;
	}

	public boolean hasResonators() {
		if (worldObj.isRemote) {
			return syncResonators;
		}
		if (slots[13] != null && slots[14] != null && slots[15] != null
				&& slots[13].getItem() == ModItems.sat_chip
				&& slots[14].getItem() == ModItems.sat_chip
				&& slots[15].getItem() == ModItems.sat_chip) {

			SatelliteSavedData data = SatelliteSavedData.getData(worldObj);
			if (data != null) {
				int i1 = ISatChip.getFreqS(slots[13]);
				int i2 = ISatChip.getFreqS(slots[14]);
				int i3 = ISatChip.getFreqS(slots[15]);

				if (data.getSatFromFreq(i1) instanceof SatelliteResonator
						&& data.getSatFromFreq(i2) instanceof SatelliteResonator
						&& data.getSatFromFreq(i3) instanceof SatelliteResonator
						&& i1 != i2 && i1 != i3 && i2 != i3) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return TileEntity.INFINITE_EXTENT_AABB;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public double getMaxRenderDistanceSquared() {
		return 65536.0D;
	}

	@Override
	public long getPower() {
		return power;
	}

	@Override
	public long getMaxPower() {
		return maxPower;
	}

	@Override
	public void setPower(long power) {
		this.power = power;
	}

	@Override
	public FluidTank[] getAllTanks() {
		return tanks;
	}

	@Override
	public FluidTank[] getReceivingTanks() {
		return tanks;
	}

	@Override
	public Container provideContainer(int id, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		return new AMSBaseContainer(entityPlayer.inventory, this);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public Object provideGUI(int id, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		return new AMSBaseUI(entityPlayer.inventory, this);
	}

	@Override
	public String getPacketIdentifier() {
		return "AMS_BASE";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case 0:
				power = ((Number) value).longValue();
				break;
			case 1:
				locked = (Boolean) value;
				break;
			case 2:
				efficiency = ((Number) value).intValue();
				break;
			case 3:
				heat = ((Number) value).intValue();
				break;
			case 4:
				NBTTagCompound tag = (NBTTagCompound) value;
				for (int i = 0; i < 4; i++) {
					tanks[i].readFromNBT(tag, "tank" + i);
				}
				break;
			case 5:
				syncResonators = (Boolean) value;
				break;
			case 6:
				color = ((Number) value).intValue();
				break;
			case 7:
				field = ((Number) value).intValue();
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
}
