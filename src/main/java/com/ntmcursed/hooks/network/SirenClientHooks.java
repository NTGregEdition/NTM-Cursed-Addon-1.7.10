package com.ntmcursed.hooks.network;

import com.hbm.items.machine.ItemCassette.TrackType;
import com.ntmcursed.sound.LCEAudioDynamic;
import com.ntmcursed.sound.LCEAudioWrapper;
import com.ntmcursed.sound.LCEAudioWrapperClient;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import java.util.function.BiFunction;

/**
 * Client-only siren audio wrapper builder preserving upstream custom distance attenuation and lifecycle auto-stop.
 */
@SideOnly(Side.CLIENT)
public final class SirenClientHooks {

	private SirenClientHooks() {
	}

	public static void initClient() {
		NetworkHooks.sirenClientBridge = new NetworkHooks.ISirenClientBridge() {
			@Override
			public LCEAudioWrapper createSirenAudio(final TileEntity te, final TrackType type) {
				if (te == null || type == null || type == TrackType.NULL) {
					return null;
				}
				final ResourceLocation loc = type.getSoundLocation();
				if (loc == null) {
					return null;
				}
				final int vol = type.getVolume();
				SirenAudioWrapper wrapper = new SirenAudioWrapper(te, loc, vol);
				wrapper.setCustomAttenuation(new BiFunction<Float, Double, Double>() {
					@Override
					public Double apply(Float intended, Double dist) {
						double minDist = 6.0D;
						double maxDist = minDist + vol * 1.5D;
						double maxVolume = Math.min(vol, 1);
						double linear = MathHelper.clamp_double((dist - minDist) / (maxDist - minDist), 0.0D, 1.0D);
						return maxVolume * (1.0D - linear);
					}
				});
				return wrapper;
			}
		};
	}

	private static final class SirenAudioWrapper extends LCEAudioWrapperClient {
		private final TileEntity te;
		private final ResourceLocation loc;

		SirenAudioWrapper(TileEntity te, ResourceLocation loc, float vol) {
			super((ResourceLocation) null);
			this.te = te;
			this.loc = loc;
			this.x = te.xCoord + 0.5F;
			this.y = te.yCoord + 0.5F;
			this.z = te.zCoord + 0.5F;
			this.volume = vol;
			this.pitch = 1.0F;
			rebuild();
		}

		@Override
		protected void rebuild() {
			if (te == null || loc == null) {
				this.sound = null;
				return;
			}
			this.sound = new LCEAudioDynamic(loc) {
				@Override
				public void update() {
					Minecraft mc = Minecraft.getMinecraft();
					if (mc.theWorld == null || mc.theWorld != te.getWorldObj()
						|| te.isInvalid()
						|| !mc.theWorld.blockExists(te.xCoord, te.yCoord, te.zCoord)
						|| mc.theWorld.getTileEntity(te.xCoord, te.yCoord, te.zCoord) != te) {
						this.donePlaying = true;
						this.stop();
						return;
					}
					super.update();
				}
			};
			this.sound.setPosition(x, y, z);
			this.sound.setVolume(volume);
			this.sound.setPitch(pitch);
			this.sound.setLooped(true);
			this.sound.setAttenuation(ISound.AttenuationType.NONE);
		}
	}
}
