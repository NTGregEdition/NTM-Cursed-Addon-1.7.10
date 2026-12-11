package com.ntmcursed.passive;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacketEncoder;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.llib.technical.FifthString;
import com.ntmcursed.sound.LCEAudioWrapper;
import com.ntmcursed.sound.LCEAudioWrapperClientStartStop;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class EntityAttachedSounds {
	public static long serverId = 0;
	public static final List<EntityAttachedSound> sounds = new ArrayList<>();

	public static void update(int dimension) {
		int i = 0;
		while (i < sounds.size()) {
			EntityAttachedSound snd = sounds.get(i);
			if (snd.isStale(dimension)) {
				if (snd.wrapper != null) {
					snd.wrapper.stopSound();
				}
				sounds.remove(i);
				continue;
			}
			snd.update();
			i++;
		}
	}

	public static class EntityAttachedSound {
		public LCEAudioWrapper wrapper;
		public long id = 0;
		public long lastTimestamp = 0;
		public Entity target;

		public EntityAttachedSound(Entity target, long id) {
			this.target = target;
			this.id = id;
			this.lastTimestamp = System.currentTimeMillis();
		}

		public boolean isStale(int dimension) {
			return target == null || target.dimension != dimension || System.currentTimeMillis() > lastTimestamp + 2000L;
		}

		public void update() {
			if (wrapper != null && target != null) {
				wrapper.updatePosition((float) target.posX, (float) target.posY, (float) target.posZ);
			}
		}
	}

	public static abstract class AttachedSoundPacketBase implements LeafiaCustomPacketEncoder {
		public long id = 0;
		public Entity target;

		public AttachedSoundPacketBase() {
		}

		public AttachedSoundPacketBase(Entity target, long id) {
			this.target = target;
			this.id = id;
		}

		@Override
		public void encode(LeafiaBuf buf) {
			UUID uuid = target.getUniqueID();
			buf.writeLong(uuid.getMostSignificantBits());
			buf.writeLong(uuid.getLeastSignificantBits());
			buf.writeLong(id);
		}
	}

	public static class AttachedSoundPacket extends AttachedSoundPacketBase {
		public boolean play = false;
		public String soundName;
		public float volume;
		public float pitch;

		public AttachedSoundPacket() {
		}

		public AttachedSoundPacket(Entity target, long id) {
			super(target, id);
		}

		public AttachedSoundPacket(Entity target, long id, ResourceLocation soundLoc, float volume, float pitch) {
			this(target, id, soundLoc != null ? soundLoc.toString() : null, volume, pitch);
		}

		public AttachedSoundPacket(Entity target, long id, String soundName, float volume, float pitch) {
			super(target, id);
			this.play = soundName != null;
			this.soundName = soundName;
			this.volume = volume;
			this.pitch = pitch;
		}

		@Override
		public void encode(LeafiaBuf buf) {
			super.encode(buf);
			buf.writeBoolean(play);
			if (play) {
				buf.writeFifthString(new FifthString(soundName));
				buf.writeFloat(volume);
				buf.writeFloat(pitch);
			}
		}

		@Nullable
		@Override
		public Consumer<MessageContext> decode(LeafiaBuf buf) {
			final UUID uuid = new UUID(buf.readLong(), buf.readLong());
			final long soundId = buf.readLong();
			final boolean isPlay = buf.readBoolean();
			final String decodedSound = isPlay ? buf.readFifthString().toString() : null;
			final float decodedVolume = isPlay ? buf.readFloat() : 0.0F;
			final float decodedPitch = isPlay ? buf.readFloat() : 0.0F;

			return new Consumer<MessageContext>() {
				@Override
				public void accept(MessageContext ctx) {
					if (ctx.side.isClient()) {
						CursedAddon.proxy.queueClientTask(new Runnable() {
							@Override
							public void run() {
								ClientHandler.apply(uuid, soundId, isPlay, decodedSound, decodedVolume, decodedPitch);
							}
						});
					}
				}
			};
		}

		@SideOnly(Side.CLIENT)
		private static class ClientHandler {
			static void apply(UUID uuid, long soundId, boolean play, String soundName, float volume, float pitch) {
				World world = CursedAddon.proxy.getClientWorld();
				if (world == null) {
					return;
				}
				for (Object obj : world.loadedEntityList) {
					Entity entity = (Entity) obj;
					if (entity.getUniqueID().equals(uuid)) {
						EntityAttachedSound snd = null;
						for (EntityAttachedSound sound : sounds) {
							if (sound.id == soundId) {
								snd = sound;
								break;
							}
						}
						if (snd == null) {
							snd = new EntityAttachedSound(entity, soundId);
							sounds.add(snd);
						}
						snd.lastTimestamp = System.currentTimeMillis();
						if (play) {
							if (snd.wrapper == null) {
								snd.wrapper = new LCEAudioWrapperClientStartStop(world, soundName, null, null, volume);
								snd.wrapper.updatePosition((float) snd.target.posX, (float) snd.target.posY, (float) snd.target.posZ);
								snd.wrapper.startSound();
							}
							if (snd.wrapper.getVolume() != volume) {
								snd.wrapper.updateVolume(volume);
							}
							if (snd.wrapper.getPitch() != pitch) {
								snd.wrapper.updatePitch(pitch);
							}
						} else {
							if (snd.wrapper != null) {
								snd.wrapper.stopSound();
							}
							sounds.remove(snd);
						}
						break;
					}
				}
			}
		}
	}
}
