package com.ntmcursed.sound;

import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.BiFunction;

@SideOnly(Side.CLIENT)
public class LCEAudioDynamic extends MovingSound {
	private static final Logger LOGGER = LogManager.getLogger(CursedAddon.MODID);

	public float intendedVolume = 10.0F;
	public BiFunction<Float, Double, Double> attenuationFunction = null;

	protected LCEAudioDynamic(ResourceLocation loc) {
		super(loc);
		this.repeat = true;
		this.field_147666_i = ISound.AttenuationType.NONE;
	}

	protected LCEAudioDynamic(String soundName) {
		this(new ResourceLocation(soundName));
	}

	public void setPosition(float x, float y, float z) {
		this.xPosF = x;
		this.yPosF = y;
		this.zPosF = z;
	}

	public void setAttenuation(AttenuationType type) {
		this.field_147666_i = type;
	}

	public void setCustomAttenuation(BiFunction<Float, Double, Double> attenuationFunction) {
		this.attenuationFunction = attenuationFunction;
	}

	public void setLooped(boolean repeat) {
		this.repeat = repeat;
	}

	@Override
	public void update() {
		EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
		if (player != null && attenuationFunction != null) {
			double dx = xPosF - player.posX;
			double dy = yPosF - player.posY;
			double dz = zPosF - player.posZ;
			double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
			volume = attenuationFunction.apply(intendedVolume, distance).floatValue();
		} else {
			volume = intendedVolume;
		}
	}

	public void start() {
		try {
			Minecraft.getMinecraft().getSoundHandler().playSound(this);
		} catch (IllegalArgumentException ex) {
			LOGGER.warn("Failed to play dynamic sound {}", this.field_147664_a, ex);
		}
	}

	public boolean isPlaying() {
		return Minecraft.getMinecraft().getSoundHandler().isSoundPlaying(this);
	}

	public void stop() {
		Minecraft.getMinecraft().getSoundHandler().stopSound(this);
	}

	public void setVolume(float volume) {
		this.intendedVolume = volume;
		this.volume = volume;
	}

	public void setPitch(float pitch) {
		this.field_147663_c = pitch;
	}
}
