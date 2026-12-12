package com.ntmcursed.contents.machines.powercores.ams.emitter;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.ntmcursed.contents.machines.powercores.ams.emitter.container.AMSEmitterContainer;
import com.ntmcursed.contents.machines.powercores.ams.emitter.container.AMSEmitterUI;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.init.Wave1ARegistrar;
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

/** Core TileEntity for {@link AMSEmitterBlock} feeding excitation efficiency to the AMC Base. */
public class AMSEmitterTE extends TileEntityMachineBase implements IFluidStandardReceiverMK2, IEnergyReceiverMK2, IGUIProvider, LeafiaPacketReceiver {

	public long power = 0;
	public static final long maxPower = 100000000L;
	public int efficiency = 0;
	public static final int maxEfficiency = 100;
	public int heat = 0;
	public static final int maxHeat = 2500;
	public int age = 0;
	public int warning = 0;
	public boolean locked = false;
	public FluidTank tank;
	public boolean needsUpdate;

	private final Random rand = new Random();
	private TilePort.PortDef[] cachedPorts;

	public AMSEmitterTE() {
		super(4);
		tank = new FluidTank(Fluids.COOLANT, 16000);
	}

	@Override
	public String getName() {
		return "tile.ams_emitter.name";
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

	protected TilePort.PortDef[] getPorts() {
		if (cachedPorts == null) {
			cachedPorts = new TilePort.PortDef[] {
				TilePort.PortDef.make(xCoord, yCoord + 5, zCoord, ForgeDirection.UP),
				TilePort.PortDef.make(xCoord, yCoord + 5, zCoord - 1, ForgeDirection.UP),
				TilePort.PortDef.make(xCoord, yCoord + 5, zCoord + 1, ForgeDirection.UP),
				TilePort.PortDef.make(xCoord + 1, yCoord + 5, zCoord, ForgeDirection.UP),
				TilePort.PortDef.make(xCoord - 1, yCoord + 5, zCoord, ForgeDirection.UP)
			};
		}
		return cachedPorts;
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			if (needsUpdate) {
				needsUpdate = false;
			}

			if (!locked) {
				setupAllPorts(getPorts());
				updatePortPIFIFO();

				LeafiaUtil.setTypeOnly(tank, 0, 1, slots, Fluids.CRYOGEL, Fluids.COOLANT, Fluids.WATER);

				if (power > 0) {
					efficiency = Math.round(calcEffect(power, heat - (maxHeat / 2)) * 100);
					power -= Math.ceil(power * 0.025);
					warning = 0;
				} else {
					efficiency = 0;
					warning = 1;
				}

				if (tank.getTankType().equals(Fluids.CRYOGEL)) {
					if (tank.getFill() >= 15) {
						if (heat > 0) {
							tank.setFill(Math.max(0, tank.getFill() - 15));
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
				} else if (tank.getTankType().equals(Fluids.COOLANT)) {
					if (tank.getFill() >= 15) {
						if (heat > 0) {
							tank.setFill(Math.max(0, tank.getFill() - 15));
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
				} else if (tank.getTankType().equals(Fluids.WATER)) {
					if (tank.getFill() >= 45) {
						if (heat > 0) {
							tank.setFill(Math.max(0, tank.getFill() - 45));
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

				// 1.7.10 HBM lacks ModItems.ams_muzzle, so accept ams_lens or the emitter focus component.
				if (slots[2] == null || (slots[2].getItem() != ModItems.ams_lens && slots[2].getItem() != Wave1ARegistrar.component_emitter)) {
					this.efficiency = 0;
					this.warning = 2;
				}

				if (tank.getFill() <= 5 || heat > maxHeat * 0.9) {
					warning = 2;
				}

				if (heat > maxHeat) {
					heat = maxHeat;
					locked = true;
					ExplosionLarge.spawnBurst(worldObj, xCoord + 0.5, yCoord, zCoord + 0.5, 36, 3);
					ExplosionLarge.spawnBurst(worldObj, xCoord + 0.5, yCoord, zCoord + 0.5, 36, 2.5);
					ExplosionLarge.spawnBurst(worldObj, xCoord + 0.5, yCoord, zCoord + 0.5, 36, 2);
					ExplosionLarge.spawnBurst(worldObj, xCoord + 0.5, yCoord, zCoord + 0.5, 36, 1.5);
					ExplosionLarge.spawnBurst(worldObj, xCoord + 0.5, yCoord, zCoord + 0.5, 36, 1);
					this.worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "hbm:entity.oldExplosion", 10.0F, 1.0F);
					this.worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, CursedSoundNames.MACHINE_DESTROYED, 10.0F, 1.0F);
				}

				power = Library.chargeTEFromItems(slots, 3, power, maxPower);
			} else {
				if (powerPorts != null || fluidInPorts != null || fluidOutPorts != null) {
					destroyAllPorts();
				}
				ExplosionLarge.spawnBurst(worldObj, xCoord + 0.5, yCoord - 0.5, zCoord + 0.5, rand.nextInt(10), 1);

				efficiency = 0;
				power = 0;
				warning = 3;
			}

			needsUpdate = true;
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
		return new AMSEmitterContainer(entityPlayer.inventory, this);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public Object provideGUI(int id, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		return new AMSEmitterUI(entityPlayer.inventory, this);
	}

	@Override
	public String getPacketIdentifier() {
		return "AMS_EMTR";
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
