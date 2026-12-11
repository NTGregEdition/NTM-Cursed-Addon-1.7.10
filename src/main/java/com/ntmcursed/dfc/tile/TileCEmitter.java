// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.dfc.tile;

import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.EmitterBeam;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/** Creative booster: fires one of four editable outputs every tick without drawing power or coolant. */
public class TileCEmitter extends TileDfcBase {

	public static final int PRESETS = 4;

	public final long[] joules = {100000L, 20000000L, 100000000L, 1000000000L};
	public boolean isOn;
	public int selected;

	private final EmitterBeam beam = new EmitterBeam();
	/** Output in thousands per tick as of the previous tick, which is the setting the beam scales SPK receivers by. */
	private int watts;

	public TileCEmitter() {
		super(0);
	}

	@Override
	public String getName() {
		return "tile.dfc_cemitter.name";
	}

	@Override
	public void updateEntity() {

		if(worldObj.isRemote) {
			tickClient();
			return;
		}

		aim.resolve(this);
		aim.beamActive = false;

		long out = output();
		if(out > 0L) {
			aim.beamActive = true;
			// The booster has no stored energy of its own, so the beam burns entities with none
			aim.lastDistance = beam.fire(this, aim, out, watts, 0L, CursedConfig.dfcComponentRange);
			aim.beamLength = (float) aim.lastDistance;
		}
		watts = (int) (out / 1000L);

		markDirty();
		networkPackNT(250);
	}

	/** @return what the booster fires per tick right now */
	public long output() {
		return isOn ? joules[selected] : 0L;
	}

	/** @return bar fill 0..scale; the bar is full from an output of 100k per tick on */
	public int getWattsScaled(int scale) {
		return (int) Math.min(scale, output() / 1000L * scale / 100L);
	}

	@Override
	public void receiveControl(EntityPlayer player, NBTTagCompound data) {

		if(data.hasKey("isOn")) isOn = data.getBoolean("isOn");
		if(data.hasKey("selected")) selected = Math.min(Math.max(data.getInteger("selected"), 0), PRESETS - 1);

		for(int i = 0; i < PRESETS; i++) {
			String key = "joules" + i;
			if(data.hasKey(key)) joules[i] = Math.max(data.getLong(key), 0L);
		}

		markDirty();
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		isOn = nbt.getBoolean("isOn");
		selected = Math.min(Math.max(nbt.getInteger("selected"), 0), PRESETS - 1);
		for(int i = 0; i < PRESETS; i++) {
			if(nbt.hasKey("joules" + i)) joules[i] = nbt.getLong("joules" + i);
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("isOn", isOn);
		nbt.setInteger("selected", selected);
		for(int i = 0; i < PRESETS; i++) nbt.setLong("joules" + i, joules[i]);
	}

	@Override
	public void serialize(ByteBuf buf) {
		super.serialize(buf);
		buf.writeBoolean(isOn);
		buf.writeInt(selected);
		for(int i = 0; i < PRESETS; i++) buf.writeLong(joules[i]);
	}

	@Override
	public void deserialize(ByteBuf buf) {
		super.deserialize(buf);
		isOn = buf.readBoolean();
		selected = buf.readInt();
		for(int i = 0; i < PRESETS; i++) joules[i] = buf.readLong();
	}
}
