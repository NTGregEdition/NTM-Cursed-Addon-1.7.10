package com.ntmcursed.contents.machines.misc.wind_turbines;

import api.hbm.energymk2.IEnergyProviderMK2;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.llib.LeafiaLib;
import com.ntmcursed.passive.Wind;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Collections;
import java.util.List;

public abstract class WindTurbineTEBase extends TileEntityLoadedBase implements LeafiaPacketReceiver, IEnergyProviderMK2 {
	public float bladeAnglePrev = 0.0F;
	public float bladeAngle = 0.0F;

	public abstract int lubeConsumptionPeriod();

	public final FluidTank lube = new FluidTank(Fluids.LUBRICANT, 3600 * 20 / lubeConsumptionPeriod());
	public boolean obstructed = false;
	private boolean firstTick = true;
	private int lubeTimer = 0;
	public long generated = 0L;

	public void addBladeAngle(float ang) {
		bladeAnglePrev = bladeAngle;
		bladeAngle += ang;
		if (bladeAngle >= 360.0F) {
			bladeAngle -= 360.0F;
			bladeAnglePrev -= 360.0F;
		}
	}

	/** Returns true if clear line of sight. */
	public boolean raytrace(double height, double angle, int range) {
		double dx = Math.cos(angle / 180.0D * Math.PI);
		double dz = -Math.sin(angle / 180.0D * Math.PI);
		Vec3 start = Vec3.createVectorHelper(
			xCoord + 0.5D + dx * (0.707D + 0.01D),
			yCoord + height,
			zCoord + 0.5D + dz * (0.707D + 0.01D)
		);
		Vec3 end = Vec3.createVectorHelper(
			start.xCoord + dx * range,
			start.yCoord + 0.1D * range,
			start.zCoord + dz * range
		);
		MovingObjectPosition result = LeafiaLib.leafiaRayTraceBlocks(worldObj, start, end, true, true, false);
		return result == null || result.typeOfHit == MovingObjectPosition.MovingObjectType.MISS;
	}

	/** Returns true if obstructed. */
	public boolean checkForObstruction(double height, int range) {
		double angle = Wind.angle + 180.0D;
		if (!raytrace(height, angle + 10.0D, range)) {
			if (!raytrace(height, angle - 10.0D, range)) {
				return true;
			}
		}
		return false;
	}

	public void updateObstructed(double height, int range) {
		if (worldObj.rand.nextInt(100) == 0 || firstTick) {
			obstructed = checkForObstruction(height, range);
			firstTick = false;
		}
	}

	public void consumeLube() {
		if (generated > 10L) {
			lubeTimer++;
			if (lubeTimer > lubeConsumptionPeriod()) {
				lubeTimer = 0;
				lube.setFill(Math.max(0, lube.getFill() - 1));
			}
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setBoolean("obstructed", obstructed);
		compound.setInteger("lube", lube.getFill());
		super.writeToNBT(compound);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		obstructed = compound.getBoolean("obstructed");
		lube.setFill(compound.getInteger("lube"));
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 31 && value instanceof Boolean) {
			obstructed = (Boolean) value;
		} else if (key == 30 && value instanceof Number) {
			generated = ((Number) value).longValue();
		} else if (key == 29 && value instanceof Integer) {
			lube.setFill((Integer) value);
		}
	}

	@Override
	public double affectionRange() {
		return 512.0D;
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public List<EntityPlayer> getListeners() {
		return Collections.emptyList();
	}

	@Override
	public double getMaxRenderDistanceSquared() {
		return 512.0D * 512.0D - 16.0D;
	}

	@Override
	public void setPower(long l) {
		generated = l;
	}

	@Override
	public long getPower() {
		return generated;
	}

	@Override
	public long getMaxPower() {
		return 100000L;
	}

	@Override
	public boolean canConnect(ForgeDirection dir) {
		return dir == ForgeDirection.DOWN;
	}
}
