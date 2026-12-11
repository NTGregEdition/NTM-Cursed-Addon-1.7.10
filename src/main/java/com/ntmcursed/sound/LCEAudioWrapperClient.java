package com.ntmcursed.sound;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.ISound;
import net.minecraft.util.ResourceLocation;

import java.util.function.BiFunction;

@SideOnly(Side.CLIENT)
public class LCEAudioWrapperClient extends LCEAudioWrapper {

	private final ResourceLocation source;
	protected float x;
	protected float y;
	protected float z;
	protected float volume = 1.0F;
	protected float pitch = 1.0F;
	private boolean looped = true;
	private ISound.AttenuationType attenuationType = ISound.AttenuationType.LINEAR;
	private BiFunction<Float, Double, Double> attenuationFunction = null;
	public LCEAudioDynamic sound;

	public LCEAudioWrapperClient(ResourceLocation source) {
		this.source = source;
		rebuild();
	}

	public LCEAudioWrapperClient(String source) {
		this(source != null ? new ResourceLocation(source) : null);
	}

	protected void rebuild() {
		if (source == null) {
			sound = null;
			return;
		}
		sound = new LCEAudioDynamic(source);
		sound.setPosition(x, y, z);
		sound.setVolume(volume);
		sound.setPitch(pitch);
		sound.setLooped(looped);
		sound.setAttenuation(attenuationFunction == null ? attenuationType : ISound.AttenuationType.NONE);
		if (attenuationFunction != null) {
			sound.setCustomAttenuation(attenuationFunction);
		}
	}

	public void setAttenuation(ISound.AttenuationType attenuationType) {
		this.attenuationType = attenuationType;
		if (sound != null && attenuationFunction == null) {
			sound.setAttenuation(attenuationType);
		}
	}

	@Override
	public LCEAudioWrapperClient updatePosition(float x, float y, float z) {
		this.x = x;
		this.y = y;
		this.z = z;
		if (sound != null) {
			sound.setPosition(x, y, z);
		}
		return this;
	}

	@Override
	public LCEAudioWrapperClient updateVolume(float volume) {
		this.volume = volume;
		if (sound != null) {
			sound.setVolume(volume);
		}
		return this;
	}

	@Override
	public LCEAudioWrapperClient updatePitch(float pitch) {
		this.pitch = pitch;
		if (sound != null) {
			sound.setPitch(pitch);
		}
		return this;
	}

	@Override
	public float getVolume() {
		return sound != null ? sound.getVolume() : 1.0F;
	}

	@Override
	public float getPitch() {
		return sound != null ? sound.getPitch() : 1.0F;
	}

	@Override
	public LCEAudioWrapperClient startSound() {
		if (sound != null && !sound.isPlaying()) {
			sound.start();
		}
		return this;
	}

	@Override
	public LCEAudioWrapperClient stopSound() {
		if (sound != null) {
			sound.stop();
			rebuild();
		}
		return this;
	}

	@Override
	public boolean isPlaying() {
		return sound != null && sound.isPlaying();
	}

	@Override
	public LCEAudioWrapperClient setLooped(boolean looped) {
		this.looped = looped;
		if (sound != null) {
			sound.setLooped(looped);
		}
		return this;
	}

	@Override
	public LCEAudioWrapperClient setCustomAttenuation(BiFunction<Float, Double, Double> attenuationFunction) {
		this.attenuationFunction = attenuationFunction;
		if (sound != null) {
			sound.setCustomAttenuation(attenuationFunction);
			sound.setAttenuation(attenuationFunction == null ? attenuationType : ISound.AttenuationType.NONE);
		}
		return this;
	}
}
