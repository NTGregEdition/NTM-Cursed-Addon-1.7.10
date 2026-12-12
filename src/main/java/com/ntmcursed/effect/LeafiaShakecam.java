package com.ntmcursed.effect;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.llib.technical.LeafiaEase;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.ShakecamPacket;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Public facade over {@link ShakecamPacket} and {@code com.ntmcursed.client.fx.Shakecam} matching
 * Leafia's builder/preset API without duplicating the camera/PostFx hook pipeline.
 */
public final class LeafiaShakecam {

	private LeafiaShakecam() { }

	public enum Preset {
		RUPTURE,
		EXPLOSION,
		QUAKE,
		PWR_NEAR,
		PWR_FAR
	}

	public static class ShakeInstance {
		public final String type;
		@Nullable public Float duration;
		@Nullable public LeafiaEase.Ease ease;
		@Nullable public LeafiaEase.Direction direction;
		@Nullable public Float range;
		@Nullable public Float intensity;
		@Nullable public Float curve;
		@Nullable public Float speed;
		@Nullable public Preset preset;

		protected ShakeInstance(String type, @Nullable Float duration, @Nullable LeafiaEase.Ease ease, @Nullable LeafiaEase.Direction direction) {
			this.type = type;
			this.duration = duration;
			this.ease = ease;
			this.direction = direction;
		}

		public ShakeInstance configure(@Nullable Float range, @Nullable Float intensity, @Nullable Float curve, @Nullable Float speed) {
			if (range != null) this.range = range;
			if (intensity != null) this.intensity = intensity;
			if (curve != null) this.curve = curve;
			if (speed != null) this.speed = speed;
			return this;
		}

		public ShakeInstance setRange(float range) {
			this.range = range;
			return this;
		}

		public ShakeInstance setIntensity(float intensity) {
			this.intensity = intensity;
			return this;
		}

		public ShakeInstance setCurve(float curve) {
			this.curve = curve;
			return this;
		}

		public ShakeInstance setSpeed(float speed) {
			this.speed = speed;
			return this;
		}

		public ShakeInstance loadPreset(Preset preset) {
			this.preset = preset;
			return this;
		}

		public String[] toArgs() {
			List<String> args = new ArrayList<String>();
			args.add("type=" + type);
			if (preset != null) args.add("preset=" + preset.name());
			if (duration != null) args.add("duration=" + duration);
			if (ease != null && direction != null) {
				if (ease == LeafiaEase.Ease.LINEAR) {
					args.add("ease=linear");
				} else {
					String dirSuffix = direction == LeafiaEase.Direction.I ? "In"
						: (direction == LeafiaEase.Direction.O ? "Out" : "InOut");
					args.add("ease=" + ease.name().toLowerCase() + dirSuffix);
				}
			}
			if (range != null) args.add("range=" + range);
			if (intensity != null) args.add("intensity=" + intensity);
			if (curve != null) args.add("curve=" + curve);
			if (speed != null) args.add("speed=" + speed);
			return args.toArray(new String[args.size()]);
		}
	}

	public static ShakeInstance shakeSimple(@Nullable Float duration, @Nullable LeafiaEase.Ease ease, @Nullable LeafiaEase.Direction direction) {
		return new ShakeInstance("simple", duration, ease, direction);
	}

	public static ShakeInstance shakeSmooth(@Nullable Float duration, @Nullable LeafiaEase.Ease ease, @Nullable LeafiaEase.Direction direction) {
		return new ShakeInstance("smooth", duration, ease, direction);
	}

	@SideOnly(Side.CLIENT)
	public static void _addShake(@Nullable BlockPos pos, ShakeInstance instance) {
		if (instance == null) return;
		double x = 0.0D;
		double y = 0.0D;
		double z = 0.0D;
		String[] rawArgs = instance.toArgs();
		if (pos != null) {
			x = pos.getX() + 0.5D;
			y = pos.getY() + 0.5D;
			z = pos.getZ() + 0.5D;
		} else {
			net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
			if (mc.thePlayer != null) {
				x = mc.thePlayer.posX;
				y = mc.thePlayer.boundingBox.minY;
				z = mc.thePlayer.posZ;
			}
			if (instance.range == null) {
				String[] widened = new String[rawArgs.length + 1];
				widened[0] = "range=1000000";
				System.arraycopy(rawArgs, 0, widened, 1, rawArgs.length);
				rawArgs = widened;
			}
		}
		com.ntmcursed.net.FxPacket fx = new com.ntmcursed.net.FxPacket(com.ntmcursed.net.FxPacket.SHAKE, x, y, z);
		fx.args = rawArgs;
		com.ntmcursed.client.fx.CursedFxClient.enqueue(fx);
	}

	public static void sendShakeToAllAround(int dimension, double x, double y, double z, double packetRange, ShakeInstance instance) {
		if (instance == null || CursedNet.wrapper == null) return;
		ShakecamPacket pkt = new ShakecamPacket(instance.toArgs());
		pkt.setPos(new BlockPos(x, y, z));
		CursedNet.wrapper.sendToAllAround(pkt, new TargetPoint(dimension, x, y, z, packetRange));
	}
}
