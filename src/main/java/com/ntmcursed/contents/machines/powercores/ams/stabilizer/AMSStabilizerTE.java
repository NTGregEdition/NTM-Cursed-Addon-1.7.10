package com.ntmcursed.contents.machines.powercores.ams.stabilizer;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.ParticleUtil;
import com.ntmcursed.contents.machines.powercores.ams.stabilizer.container.AMSStabilizerContainer;
import com.ntmcursed.contents.machines.powercores.ams.stabilizer.container.AMSStabilizerUI;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.net.CursedSoundNames;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/** Core TileEntity for {@link AMSStabilizerBlock} powering a containment beam toward the AMC Base. */
public class AMSStabilizerTE extends TileEntityMachineBase implements IFluidStandardReceiverMK2, IEnergyReceiverMK2, IGUIProvider, LeafiaPacketReceiver {

	public static int rotateShitfuck(int meta) {
		if (meta < 12 || meta > 15) {
			return 12;
		}
		ForgeDirection dir = ForgeDirection.getOrientation(meta - 10);
		return dir.getRotation(ForgeDirection.UP).ordinal() + 10;
	}

	public long power = 0;
	public static final long maxPower = 10000000L;
	public int efficiency = 0;
	public static final int maxEfficiency = 100;
	public int heat = 0;
	public static final int maxHeat = 2500;
	public int age = 0;
	public int warning = 0;
	public int mode = 0;
	public boolean locked = false;
	public FluidTank tank;
	public boolean needsUpdate;

	private final Random rand = new Random();
	private TilePort.PortDef[] cachedPorts;
	private int cachedMeta = -1;

	public AMSStabilizerTE() {
		super(4);
		tank = new FluidTank(Fluids.COOLANT, 8000);
		needsUpdate = false;
	}

	@Override
	public String getName() {
		return "tile.ams_limiter.name";
	}

	protected TilePort.PortDef[] getPorts() {
		int meta = getBlockMetadata();
		if (cachedPorts == null || cachedMeta != meta) {
			cachedMeta = meta;
			ForgeDirection face = (meta >= 12 && meta <= 15) ? ForgeDirection.getOrientation(meta - 10) : ForgeDirection.NORTH;
			ForgeDirection opp = face.getOpposite();
			ForgeDirection rot = face.getRotation(ForgeDirection.UP);
			ForgeDirection rotOpp = rot.getOpposite();
			cachedPorts = new TilePort.PortDef[] {
				TilePort.PortDef.make(xCoord, yCoord, zCoord, face, opp),
				TilePort.PortDef.make(xCoord + rot.offsetX * 2, yCoord, zCoord + rot.offsetZ * 2, face, opp, rot),
				TilePort.PortDef.make(xCoord - rot.offsetX * 2, yCoord, zCoord - rot.offsetZ * 2, face, opp, rotOpp)
			};
		}
		return cachedPorts;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		power = compound.getLong("power");
		if (compound.hasKey("coolant")) {
			tank.readFromNBT(compound, "coolant");
		}
		efficiency = compound.getInteger("efficiency");
		heat = compound.getInteger("heat");
		locked = compound.getBoolean("locked");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setLong("power", power);
		tank.writeToNBT(compound, "coolant");
		compound.setInteger("efficiency", efficiency);
		compound.setInteger("heat", heat);
		compound.setBoolean("locked", locked);
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			if (!locked) {
				LeafiaUtil.setTypeOnly(tank, 0, 1, slots, Fluids.WATER, Fluids.COOLANT, Fluids.CRYOGEL);

				setupAllPorts(getPorts());
				updatePortPIFIFO();

				if (needsUpdate) {
					needsUpdate = false;
				}

				if (power > 0) {
					efficiency = Math.round(calcEffect(power, heat - (maxHeat / 2)) * 100);
					power -= Math.ceil(power * 0.025);
					warning = 0;
				} else {
					efficiency = 0;
					warning = 1;
				}

				if (tank.getTankType() == Fluids.CRYOGEL) {
					if (tank.getFill() >= 5) {
						if (heat > 0) {
							tank.setFill(Math.max(0, tank.getFill() - 5));
							needsUpdate = true;
						}

						if (heat <= maxHeat / 2) {
							if (efficiency > 0) {
								heat += efficiency;
							} else {
								for (int i = 0; i < 10; i++) {
									if (heat > 0) {
										heat--;
									}
								}
							}
						}

						for (int i = 0; i < 10; i++) {
							if (heat > maxHeat / 2) {
								heat--;
							}
						}
					} else {
						heat += efficiency;
					}
				} else if (tank.getTankType() == Fluids.COOLANT) {
					if (tank.getFill() >= 5) {
						if (heat > 0) {
							tank.setFill(Math.max(0, tank.getFill() - 5));
							needsUpdate = true;
						}

						if (heat <= maxHeat / 4) {
							if (efficiency > 0) {
								heat += efficiency;
							} else {
								for (int i = 0; i < 5; i++) {
									if (heat > 0) {
										heat--;
									}
								}
							}
						}

						for (int i = 0; i < 5; i++) {
							if (heat > maxHeat / 4) {
								heat--;
							}
						}
					} else {
						heat += efficiency;
					}
				} else if (tank.getTankType() == Fluids.WATER) {
					if (tank.getFill() >= 15) {
						if (heat > 0) {
							tank.setFill(Math.max(0, tank.getFill() - 15));
							needsUpdate = true;
						}

						if (heat <= maxHeat * 0.85) {
							if (efficiency > 0) {
								heat += efficiency;
							} else {
								for (int i = 0; i < 2; i++) {
									if (heat > 0) {
										heat--;
									}
								}
							}
						}

						for (int i = 0; i < 2; i++) {
							if (heat > maxHeat * 0.85) {
								heat--;
							}
						}
					} else {
						heat += efficiency;
					}
				} else {
					heat += efficiency;
					warning = 2;
				}

				mode = 0;
				if (slots[2] != null) {
					if (slots[2].getItem() == CursedItems.ams_focus_limiter) {
						mode = 1;
					} else if (slots[2].getItem() == CursedItems.ams_focus_booster) {
						mode = 2;
					} else {
						this.efficiency = 0;
						this.warning = 2;
					}
				} else {
					this.efficiency = 0;
					this.warning = 2;
				}

				if (tank.getFill() <= 5 || heat > maxHeat * 0.9) {
					warning = 2;
				}

				if (heat > maxHeat) {
					heat = maxHeat;
					locked = true;
					ExplosionLarge.spawnShock(worldObj, xCoord + 0.5, yCoord, zCoord + 0.5, 24, 3);
					ExplosionLarge.spawnBurst(worldObj, xCoord + 0.5, yCoord, zCoord + 0.5, 24, 3);
					this.worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "hbm:entity.oldExplosion", 10.0F, 1.0F);
					this.worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, CursedSoundNames.MACHINE_DESTROYED, 10.0F, 1.0F);
				}

				power = Library.chargeTEFromItems(slots, 3, power, maxPower);
			} else {
				if (powerPorts != null || fluidInPorts != null || fluidOutPorts != null) {
					destroyAllPorts();
				}
				int meta = rotateShitfuck(this.getBlockMetadata()) - 10;

				double pos2 = rand.nextDouble() * 2.5;
				double off = 0.25;

				if (meta == 2) {
					ParticleUtil.spawnGasFlame(worldObj, xCoord + 0.5 + off, yCoord + 5.5, zCoord + 0.5 - pos2, 0.0, 0.0, 0.0);
				}
				if (meta == 3) {
					ParticleUtil.spawnGasFlame(worldObj, xCoord + 0.5 - off, yCoord + 5.5, zCoord + 0.5 + pos2, 0.0, 0.0, 0.0);
				}
				if (meta == 4) {
					ParticleUtil.spawnGasFlame(worldObj, xCoord + 0.5 - pos2, yCoord + 5.5, zCoord + 0.5 - off, 0.0, 0.0, 0.0);
				}
				if (meta == 5) {
					ParticleUtil.spawnGasFlame(worldObj, xCoord + 0.5 + pos2, yCoord + 5.5, zCoord + 0.5 + off, 0.0, 0.0, 0.0);
				}

				efficiency = 0;
				power = 0;
				warning = 3;
			}

			LeafiaPacket._start(this)
					.__write(0, power)
					.__write(1, locked)
					.__write(2, efficiency)
					.__write(3, heat)
					.__write(4, tank.getTankType().getID())
					.__write(5, tank.getFill())
					.__sendToClients(250);
		}
	}

	private float gauss(float a, float x) {
		double amplifier = 0.10;
		return (float) ((1 / Math.sqrt(a * Math.PI)) * Math.pow(Math.E, -1 * Math.pow(x, 2) / amplifier));
	}

	private float calcEffect(float a, float x) {
		return (float) (gauss(1 / a, x / maxHeat) * Math.sqrt(Math.PI * 2) / (Math.sqrt(2) * Math.sqrt(maxPower)));
	}

	public long getPowerScaled(long i) {
		return (power * i) / maxPower;
	}

	public int getEfficiencyScaled(int i) {
		return (efficiency * i) / maxEfficiency;
	}

	public int getHeatScaled(int i) {
		return (heat * i) / maxHeat;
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

	public boolean isValidFluid(FluidType fluid) {
		return fluid != null && (fluid == Fluids.WATER || fluid == Fluids.COOLANT || fluid == Fluids.CRYOGEL);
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
	public FluidTank[] getReceivingTanks() {
		return new FluidTank[] { tank };
	}

	@Override
	public FluidTank[] getAllTanks() {
		return new FluidTank[] { tank };
	}

	@Override
	public Container provideContainer(int id, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		return new AMSStabilizerContainer(entityPlayer.inventory, this);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public Object provideGUI(int id, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		return new AMSStabilizerUI(entityPlayer.inventory, this);
	}

	@Override
	public String getPacketIdentifier() {
		return "AMS_LMTR";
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
				FluidType type = Fluids.fromID(((Number) value).intValue());
				if (type != null && !tank.getTankType().equals(type)) {
					int fill = tank.getFill();
					tank.setTankType(type);
					tank.setFill(fill);
				}
				break;
			case 5:
				tank.setFill(((Number) value).intValue());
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
