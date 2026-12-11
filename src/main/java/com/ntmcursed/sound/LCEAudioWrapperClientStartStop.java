package com.ntmcursed.sound;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class LCEAudioWrapperClientStartStop extends LCEAudioWrapperClient {

	public ResourceLocation start;
	public ResourceLocation stop;
	public World world;

	public LCEAudioWrapperClientStartStop(World world, ResourceLocation source, ResourceLocation start, ResourceLocation stop, float vol) {
		super(source);
		updateVolume(vol);
		this.world = world;
		this.start = start;
		this.stop = stop;
	}

	public LCEAudioWrapperClientStartStop(World world, String source, String start, String stop, float vol) {
		this(
			world,
			source != null ? new ResourceLocation(source) : null,
			start != null ? new ResourceLocation(start) : null,
			stop != null ? new ResourceLocation(stop) : null,
			vol
		);
	}

	@Override
	public LCEAudioWrapperClientStartStop startSound() {
		super.startSound();
		if (start != null && world != null) {
			world.playSound(x, y, z, start.toString(), volume, getPitch(), false);
		}
		return this;
	}

	@Override
	public LCEAudioWrapperClientStartStop stopSound() {
		if (stop != null && world != null && sound != null && sound.isPlaying()) {
			world.playSound(x, y, z, stop.toString(), volume, getPitch(), false);
		}
		super.stopSound();
		return this;
	}
}
