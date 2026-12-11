package com.ntmcursed.dfc.tile;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcCore;
import com.ntmcursed.net.FxSender;

import api.hbm.energymk2.IEnergyReceiverMK2;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Pulse detonator: while charging it drains its buffer every tick and, when the countdown ends, detonates the core. A keypad code guards its controls. */
public class TilePulser extends TileDfcBase implements IEnergyReceiverMK2, IControllable {

	public static final long CONSUMPTION = 5000000000000L;
	public static final int MAX_CODE_LENGTH = 16;

	public long power;
	public boolean isOn = true;
	/** Whether a code has been chosen yet; the code itself never leaves the server. */
	public boolean codeSet;

	private String code = "";

	/** What the screen shows of the core, mirrored to clients so it also works while the pulser is off and draws no beam. */
	private boolean linked;
	private boolean charging;
	private int timer;
	private int pulserCount;

	public TilePulser() {
		super(0);
	}

	@Override
	public String getName() {
		return "tile.dfc_pulser.name";
	}

	@Override
	public void updateEntity() {

		if(worldObj.isRemote) {
			tickClient();
			return;
		}

		ControlEventSystem.get(worldObj).addControllable(this);
		setupAllPorts(getPorts());
		updatePortPIFIFO();

		aim.beamActive = false;
		TileEntityCore core = aim.findCore(this, CursedConfig.dfcComponentRange);

		linked = core != null;
		if(linked) {
			DfcCoreState mirrored = ((IDfcCore) core).dfcState();
			charging = mirrored.detonation;
			timer = mirrored.detonationTimer;
			pulserCount = mirrored.lastPulserCount;
		} else {
			charging = false;
			timer = 0;
			pulserCount = 0;
		}

		if(isOn && core != null) {
			DfcCoreState state = ((IDfcCore) core).dfcState();
			state.pulsers.add(this);
			aim.beamActive = true;

			if(state.detonation) {
				if(power < CONSUMPTION) state.detonation = false;
				else power -= CONSUMPTION;
			}
		}

		markDirty();
		networkPackNT(250);
	}

	@Override
	public void receiveControl(EntityPlayer player, NBTTagCompound data) {

		if(data.hasKey("code")) {
			checkCode(player, data.getString("code"));
			return;
		}

		if(code.isEmpty() || !code.equals(data.getString("auth"))) return;

		if(data.hasKey("isOn")) isOn = data.getBoolean("isOn");

		if(data.hasKey("detonate") && aim.core != null) {
			DfcCoreState state = ((IDfcCore) aim.core).dfcState();
			if(!data.getBoolean("detonate")) state.detonation = false;
			else if(power >= CONSUMPTION) state.detonation = true;
		}

		markDirty();
	}

	/** The first code entered becomes the code; later ones have to match it. */
	private void checkCode(EntityPlayer player, String entered) {

		boolean granted = false;

		if(!entered.isEmpty() && entered.length() <= MAX_CODE_LENGTH) {
			if(code.isEmpty()) {
				code = entered;
				granted = true;
				markDirty();
			} else {
				granted = code.equals(entered);
			}
		}

		if(player instanceof EntityPlayerMP) FxSender.pulserAuth((EntityPlayerMP) player, granted);
	}

	/** @return how far the shared countdown has progressed, 0..scale */
	public int getDetonationScaled(int scale) {
		return timer * scale / DfcCoreState.DETONATION_TICKS;
	}

	public int getDetonationTicks() {
		return timer;
	}

	/** @return how many pulsers fired in the core's last detonation */
	public int getPulserCount() {
		return pulserCount;
	}

	public boolean hasCore() {
		return linked;
	}

	public long getPowerScaled(long scale) {
		return power * scale / getMaxPower();
	}

	public boolean isCharging() {
		return charging;
	}

	@Override
	public long getPower() {
		return power;
	}

	@Override
	public void setPower(long power) {
		this.power = power;
	}

	@Override
	public long getMaxPower() {
		return CONSUMPTION * 5L;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		power = nbt.getLong("power");
		isOn = nbt.getBoolean("isOn");
		code = nbt.getString("code");
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setLong("power", power);
		nbt.setBoolean("isOn", isOn);
		nbt.setString("code", code);
	}

	@Override
	public void serialize(ByteBuf buf) {
		super.serialize(buf);
		buf.writeLong(power);
		buf.writeBoolean(isOn);
		buf.writeBoolean(!code.isEmpty());
		buf.writeBoolean(linked);
		buf.writeBoolean(charging);
		buf.writeInt(timer);
		buf.writeInt(pulserCount);
	}

	@Override
	public void deserialize(ByteBuf buf) {
		super.deserialize(buf);
		power = buf.readLong();
		isOn = buf.readBoolean();
		codeSet = buf.readBoolean();
		linked = buf.readBoolean();
		charging = buf.readBoolean();
		timer = buf.readInt();
		pulserCount = buf.readInt();
	}

	@Override
	public void invalidate() {
		if(worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		super.invalidate();
	}

	@Override
	public void onChunkUnload() {
		if(worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		super.onChunkUnload();
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		float timeRemaining = 30.0F;
		float isCharging = 0.0F;
		TileEntityCore core = aim.findCore(this, CursedConfig.dfcComponentRange);
		if(core != null) {
			DfcCoreState state = ((IDfcCore) core).dfcState();
			timeRemaining = 30.0F - state.detonationTimer / 20.0F;
			if(state.detonation) {
				isCharging = 1.0F;
			}
		}
		map.put("active", new DataValueFloat(isOn ? 1 : 0));
		map.put("charging", new DataValueFloat(isCharging));
		map.put("timeRemaining", new DataValueFloat(timeRemaining));
		return map;
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("set_pulser_active".equals(e.name)) {
			DataValue codeVal = e.vars.get("code");
			if(codeVal == null || !codeVal.toString().equals(code)) {
				return;
			}
			DataValue activeVal = e.vars.get("active");
			if(activeVal != null) {
				isOn = activeVal.getNumber() >= 1.0F;
				markDirty();
			}
		} else if("set_pulser_detonation".equals(e.name)) {
			DataValue codeVal = e.vars.get("code");
			if(codeVal == null || !codeVal.toString().equals(code)) {
				return;
			}
			DataValue chargeVal = e.vars.get("charge");
			if(chargeVal == null) {
				return;
			}
			boolean charge = chargeVal.getNumber() >= 1.0F;
			TileEntityCore core = aim.findCore(this, CursedConfig.dfcComponentRange);
			if(core != null) {
				DfcCoreState state = ((IDfcCore) core).dfcState();
				if(charge) {
					if(power >= CONSUMPTION) {
						state.detonation = true;
					}
				} else {
					state.detonation = false;
				}
				markDirty();
			}
		}
	}

	@Override
	public List<String> getInEvents() {
		return Arrays.asList("set_pulser_active", "set_pulser_detonation");
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(xCoord, yCoord, zCoord);
	}

	@Override
	public World getControlWorld() {
		return worldObj;
	}
}
