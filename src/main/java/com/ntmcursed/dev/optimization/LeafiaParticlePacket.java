package com.ntmcursed.dev.optimization;

import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.client.fx.CursedFxClient;
import com.ntmcursed.client.fx.particles.ParticleFireK;
import com.ntmcursed.client.fx.particles.ParticleFireLavaK;
import com.ntmcursed.client.fx.particles.ParticleSpark;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.FxPacket;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class LeafiaParticlePacket extends RecordablePacket {

	/**
	 * The particle's NBT data buffer.
	 * Position and motion information are written automatically and do not need manual setting.
	 */
	NBTTagCompound nbt = new NBTTagCompound();
	LeafiaParticle particle = null;
	static final LeafiaSet<LeafiaParticle> registry = new LeafiaSet<>();
	int supports = registry.size();

	public static class VanillaExt extends LeafiaParticle {
		public int mode;
		public int blockdust_block;
		public byte largeexplode_count;
		public float largeexplode_size;

		public VanillaExt() {}

		public static VanillaExt Flame() { VanillaExt self = new VanillaExt(); self.mode = 0; return self; }
		public static VanillaExt Smoke() { VanillaExt self = new VanillaExt(); self.mode = 1; return self; }
		public static VanillaExt Volcano() { VanillaExt self = new VanillaExt(); self.mode = 2; return self; }
		public static VanillaExt Cloud() { VanillaExt self = new VanillaExt(); self.mode = 3; return self; }
		public static VanillaExt RedDust() { VanillaExt self = new VanillaExt(); self.mode = 4; return self; }
		public static VanillaExt BlueDust() { VanillaExt self = new VanillaExt(); self.mode = 5; return self; }
		public static VanillaExt GreenDust() { VanillaExt self = new VanillaExt(); self.mode = 6; return self; }
		public static VanillaExt LargeExplode(int count, float size) {
			VanillaExt self = new VanillaExt();
			self.mode = 7;
			self.largeexplode_count = (byte) count;
			self.largeexplode_size = size;
			return self;
		}
		public static VanillaExt TownAura() { VanillaExt self = new VanillaExt(); self.mode = 8; return self; }
		public static VanillaExt BlockDust(int blockId) {
			VanillaExt self = new VanillaExt();
			self.mode = 9;
			self.blockdust_block = blockId;
			return self;
		}
		public static VanillaExt Lava() { VanillaExt self = new VanillaExt(); self.mode = 10; return self; }

		protected VanillaExt(LeafiaBuf buf, NBTTagCompound nbt) {
			nbt.setString("type", "vanillaExt");
			mode = buf.extract(4);
			switch (mode) {
				case 0: nbt.setString("mode", "flame"); break;
				case 1: nbt.setString("mode", "smoke"); break;
				case 2: nbt.setString("mode", "volcano"); break;
				case 3: nbt.setString("mode", "cloud"); break;
				case 4: nbt.setString("mode", "reddust"); break;
				case 5: nbt.setString("mode", "bluedust"); break;
				case 6: nbt.setString("mode", "greendust"); break;
				case 7:
					nbt.setString("mode", "largeexplode");
					nbt.setByte("count", buf.readByte());
					nbt.setFloat("size", buf.readFloat());
					break;
				case 8: nbt.setString("mode", "townaura"); break;
				case 9:
					nbt.setString("mode", "blockdust");
					nbt.setInteger("block", buf.readInt());
					nbt.setByte("meta", (byte) 0);
					break;
				case 10: nbt.setString("mode", "lava"); break;
			}
		}

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			return new VanillaExt(buf, nbt);
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.insert(mode, 4);
			switch (mode) {
				case 7:
					buf.writeByte(largeexplode_count);
					buf.writeFloat(largeexplode_size);
					break;
				case 9:
					buf.writeInt(blockdust_block);
					break;
			}
		}

		@SideOnly(Side.CLIENT)
		@Override
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.emitVanillaExt(mode, nbt);
		}
	}

	public static class Sweat extends LeafiaParticle {
		int entityId;
		int blockId;
		int meta;
		int count;

		public Sweat() {}

		public Sweat(Entity entity, Block block, int amount) {
			this(entity, block, 0, amount);
		}

		public Sweat(Entity entity, Block block, int meta, int amount) {
			this.blockId = Block.getIdFromBlock(block);
			this.entityId = entity.getEntityId();
			this.meta = meta;
			this.count = amount;
		}

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			nbt.setString("type", "sweat");
			nbt.setInteger("entity", buf.readInt());
			nbt.setInteger("block", buf.readInt());
			nbt.setInteger("meta", buf.readInt());
			nbt.setInteger("count", buf.readInt());
			return new Sweat();
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeInt(entityId);
			buf.writeInt(blockId);
			buf.writeInt(meta);
			buf.writeInt(count);
		}
	}

	public static class PinkRBMK extends LeafiaParticle {
		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) { return new PinkRBMK(); }

		@Override
		protected void toBits(LeafiaBuf buf) {}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.dispatchExtensible(this, nbt);
		}
	}

	public static class AlkaliFire extends LeafiaParticle {
		public int period = 1;

		public AlkaliFire() {}

		public AlkaliFire(int period) {
			super();
			this.period = period;
		}

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) { return new AlkaliFire(buf.readByte()); }

		@Override
		protected void toBits(LeafiaBuf buf) { buf.writeByte(period); }

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.emitAlkaliFire(period, nbt);
		}
	}

	public static class TauSpark extends LeafiaParticle {
		public int color = 0xE6E6FF;
		public int count = 7;
		public float angle = 70F;
		public float life = 1;
		public float width = 0.01F;

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			TauSpark spark = new TauSpark();
			spark.color = buf.readInt();
			spark.count = buf.readInt();
			spark.angle = buf.readFloat();
			spark.life = buf.readFloat();
			spark.width = buf.readFloat();
			return spark;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeInt(color);
			buf.writeInt(count);
			buf.writeFloat(angle);
			buf.writeFloat(life);
			buf.writeFloat(width);
		}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound tag) {
			ClientHandlers.emitTauSpark(this, tag);
		}
	}

	public static class FiaSpark extends LeafiaParticle {
		public int color = 0x80EEFF;
		public double spread = 45;
		public double speedMin = 0.15;
		public double speedMax = 0.35;
		public int count = 1;
		public int length = 8;
		public float thickness = 0.02F;
		public float segmentsPerTick = 3;

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			FiaSpark spark = new FiaSpark();
			spark.color = buf.readInt();
			spark.spread = buf.readDouble();
			spark.speedMin = buf.readDouble();
			spark.speedMax = buf.readDouble();
			spark.count = buf.readInt();
			spark.length = buf.readInt();
			spark.thickness = buf.readFloat();
			spark.segmentsPerTick = buf.readFloat();
			return spark;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeInt(color);
			buf.writeDouble(spread);
			buf.writeDouble(speedMin);
			buf.writeDouble(speedMax);
			buf.writeInt(count);
			buf.writeInt(length);
			buf.writeFloat(thickness);
			buf.writeFloat(segmentsPerTick);
		}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound tag) {
			ClientHandlers.emitFiaSpark(this, tag);
		}
	}

	public static class DFCBlastParticle extends LeafiaParticle {
		public float red;
		public float green;
		public float blue;
		public int amount;

		public DFCBlastParticle() {}

		public DFCBlastParticle(float red, float green, float blue, int amount) {
			this.red = red;
			this.green = green;
			this.blue = blue;
			this.amount = amount;
		}

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			return new DFCBlastParticle(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readInt());
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeFloat(red);
			buf.writeFloat(green);
			buf.writeFloat(blue);
			buf.writeInt(amount);
		}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.emitDfcBlast(this, nbt);
		}
	}

	public static class FlashParticle extends LeafiaParticle {
		public int ticksIn = 5;
		public int ticksOut = 10;
		public float scale = 10;

		public FlashParticle() {}

		public FlashParticle(int ticksIn, int ticksOut, float scale) {
			this.ticksIn = ticksIn;
			this.ticksOut = ticksOut;
			this.scale = scale;
		}

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			return new FlashParticle(buf.readShort(), buf.readShort(), buf.readFloat());
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeShort(ticksIn);
			buf.writeShort(ticksOut);
			buf.writeFloat(scale);
		}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.emitFlash(this, nbt);
		}
	}

	public static class SmokeShockwaveParticle extends LeafiaParticle {
		public double increment = 3;
		public float particleScale = 5;
		public double maxRadius = 200;
		public int particleLifetime = 12;

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			SmokeShockwaveParticle particle = new SmokeShockwaveParticle();
			particle.increment = buf.readDouble();
			particle.particleScale = buf.readFloat();
			particle.maxRadius = buf.readDouble();
			particle.particleLifetime = buf.readInt();
			return particle;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeDouble(increment);
			buf.writeFloat(particleScale);
			buf.writeDouble(maxRadius);
			buf.writeInt(particleLifetime);
		}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.emitSmokeShockwave(this, nbt);
		}
	}

	public static class RBMKJetParticle extends LeafiaParticle {
		public int maxAge;

		public RBMKJetParticle() {}

		public RBMKJetParticle(int maxAge) {
			this.maxAge = maxAge;
		}

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			return new RBMKJetParticle(buf.readByte());
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeByte(maxAge);
		}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.dispatchExtensible(this, nbt);
		}
	}

	public static class JumpingRBMKParticle extends LeafiaParticle {
		public BlockPos rbmkPos;

		public JumpingRBMKParticle() {}

		public JumpingRBMKParticle(BlockPos rbmkPos) {
			this.rbmkPos = rbmkPos;
		}

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			return new JumpingRBMKParticle(buf.readPos());
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeVec3i(rbmkPos);
		}

		public void emitServer(World world) {
			emit(
				Vec3.createVectorHelper(rbmkPos.getX() + 0.5D, rbmkPos.getY(), rbmkPos.getZ() + 0.5D),
				Vec3.createVectorHelper(0.0D, 1.0D, 0.0D),
				world.provider.dimensionId,
				128
			);
		}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.dispatchExtensible(this, nbt);
		}
	}

	public static class MTSteamParticle extends LeafiaParticle {
		public int travelDistance;

		public MTSteamParticle() {}

		public MTSteamParticle(int travelDistance) {
			this.travelDistance = travelDistance;
		}

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			return new MTSteamParticle(buf.readInt());
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeInt(travelDistance);
		}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.dispatchExtensible(this, nbt);
		}
	}

	public static class DFCNukeParticle extends LeafiaParticle {
		public int radius = 250;
		public int maxAge = 20 * 3;
		public int flashTime = 50;

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			DFCNukeParticle packet = new DFCNukeParticle();
			packet.radius = buf.readInt();
			packet.maxAge = buf.readInt();
			packet.flashTime = buf.readInt();
			return packet;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeInt(radius);
			buf.writeInt(maxAge);
			buf.writeInt(flashTime);
		}

		@Override
		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.emitDfcNuke(this, nbt);
		}
	}

	public static class DFCShockParticleEditionTM extends LeafiaParticle {
		public List<Vec3> poses0;

		public DFCShockParticleEditionTM() {}

		public DFCShockParticleEditionTM(List<Vec3> poses0) {
			this.poses0 = poses0;
		}

		@Override
		protected LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt) {
			DFCShockParticleEditionTM particle = new DFCShockParticleEditionTM();
			int length = buf.readUnsignedByte();
			particle.poses0 = new ArrayList<>(length);
			for (int i = 0; i < length; i++) {
				particle.poses0.add(buf.readVec3d());
			}
			return particle;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeByte(poses0.size());
			for (Vec3 vec : poses0) {
				buf.writeVec3d(vec);
			}
		}

		@SideOnly(Side.CLIENT)
		@Override
		protected void emit(NBTTagCompound nbt) {
			ClientHandlers.emitDfcShock(this, nbt);
		}
	}

	/**
	 * Client-only particle dispatch and extensible Wave 1-3 handler registry.
	 * Isolated in a @SideOnly(Side.CLIENT) class so dedicated servers never load client classes.
	 */
	@SideOnly(Side.CLIENT)
	public static final class ClientHandlers {
		private static final Map<Class<? extends LeafiaParticle>, BiConsumer<LeafiaParticle, NBTTagCompound>> HANDLERS = new HashMap<>();

		static {
			clientMessageConsumer = new Consumer<LeafiaParticlePacket>() {
				@Override
				public void accept(LeafiaParticlePacket packet) {
					handleMessage(packet);
				}
			};
		}

		private ClientHandlers() {}

		@SuppressWarnings("unchecked")
		public static <T extends LeafiaParticle> void registerHandler(Class<T> particleClass, final BiConsumer<T, NBTTagCompound> handler) {
			HANDLERS.put(particleClass, (BiConsumer<LeafiaParticle, NBTTagCompound>) handler);
		}

		public static <T extends LeafiaParticle> void registerHandler(Class<T> particleClass, final Consumer<T> handler) {
			registerHandler(particleClass, new BiConsumer<T, NBTTagCompound>() {
				@Override
				public void accept(T particle, NBTTagCompound nbt) {
					handler.accept(particle);
				}
			});
		}

		static void dispatchExtensible(LeafiaParticle particle, NBTTagCompound nbt) {
			BiConsumer<LeafiaParticle, NBTTagCompound> handler = HANDLERS.get(particle.getClass());
			if (handler != null) {
				handler.accept(particle, nbt);
			}
		}

		static void emitVanillaExt(int mode, NBTTagCompound nbt) {
			if (mode == 10) {
				World world = Minecraft.getMinecraft().theWorld;
				if (world != null) {
					world.spawnParticle("lava",
						nbt.getDouble("posX"), nbt.getDouble("posY"), nbt.getDouble("posZ"),
						nbt.getDouble("mX"), nbt.getDouble("mY"), nbt.getDouble("mZ"));
				}
			} else {
				MainRegistry.proxy.effectNT(nbt);
			}
		}

		static void emitAlkaliFire(int period, NBTTagCompound nbt) {
			Minecraft mc = Minecraft.getMinecraft();
			World world = mc.theWorld;
			if (world == null) return;
			double x = nbt.getDouble("posX") + world.rand.nextDouble() * 0.5D - 0.25D;
			double y = nbt.getDouble("posY") + world.rand.nextDouble() * 0.5D - 0.25D;
			double z = nbt.getDouble("posZ") + world.rand.nextDouble() * 0.5D - 0.25D;
			if (period == 3) {
				mc.effectRenderer.addEffect(new ParticleFireK(world, x, y, z));
			} else {
				world.spawnParticle("flame", x, y, z, 0.0D, 0.0D, 0.0D);
			}
			if (period >= 3 && world.rand.nextInt(2) == 0) {
				if (period == 3) {
					mc.effectRenderer.addEffect(new ParticleFireLavaK(world, x, y, z));
				} else {
					world.spawnParticle("lava", x, y, z, 0.0D, 0.0D, 0.0D);
				}
			}
		}

		static void emitTauSpark(TauSpark p, NBTTagCompound tag) {
			Minecraft mc = Minecraft.getMinecraft();
			World world = mc.theWorld;
			if (world == null) return;
			Vec3 pos = Vec3.createVectorHelper(tag.getDouble("posX"), tag.getDouble("posY"), tag.getDouble("posZ"));
			double mx = tag.getDouble("mX");
			double my = tag.getDouble("mY");
			double mz = tag.getDouble("mZ");
			double lenSq = mx * mx + my * my + mz * mz;
			Vec3 look = lenSq > 1.0E-6D
				? Vec3.createVectorHelper(pos.xCoord + mx, pos.yCoord + my, pos.zCoord + mz)
				: Vec3.createVectorHelper(pos.xCoord, pos.yCoord + 1.0D, pos.zCoord);
			int len = Math.max(2, (int) (5.0F * p.life));
			int rgb = p.color & 0xFFFFFF;
			for (int i = 0; i < p.count; i++) {
				ParticleSpark spark = new ParticleSpark(
					world,
					new FiaMatrix(pos, look),
					rgb,
					len,
					0.1D + world.rand.nextDouble() * 0.1D,
					p.angle
				);
				spark.thickness = p.width;
				mc.effectRenderer.addEffect(spark);
			}
		}

		static void emitFiaSpark(FiaSpark p, NBTTagCompound tag) {
			Minecraft mc = Minecraft.getMinecraft();
			World world = mc.theWorld;
			if (world == null) return;
			Vec3 vec = Vec3.createVectorHelper(tag.getDouble("posX"), tag.getDouble("posY"), tag.getDouble("posZ"));
			Vec3 look = Vec3.createVectorHelper(
				vec.xCoord + tag.getDouble("mX"),
				vec.yCoord + tag.getDouble("mY"),
				vec.zCoord + tag.getDouble("mZ")
			);
			for (int i = 0; i < p.count; i++) {
				ParticleSpark spark = new ParticleSpark(
					world,
					new FiaMatrix(vec, look),
					p.color,
					p.length,
					p.speedMin + (p.speedMax - p.speedMin) * world.rand.nextDouble(),
					p.spread
				);
				spark.thickness = p.thickness;
				spark.segmentsPerTick = p.segmentsPerTick;
				mc.effectRenderer.addEffect(spark);
			}
		}

		static void emitDfcBlast(DFCBlastParticle p, NBTTagCompound nbt) {
			FxPacket fx = new FxPacket(FxPacket.BLAST, nbt.getDouble("posX"), nbt.getDouble("posY"), nbt.getDouble("posZ"));
			fx.a = p.red;
			fx.b = p.green;
			fx.c = p.blue;
			fx.i0 = p.amount;
			CursedFxClient.enqueue(fx);
		}

		static void emitFlash(FlashParticle p, NBTTagCompound nbt) {
			FxPacket fx = new FxPacket(FxPacket.FLASH, nbt.getDouble("posX"), nbt.getDouble("posY"), nbt.getDouble("posZ"));
			fx.i0 = p.ticksIn;
			fx.i1 = p.ticksOut;
			fx.a = p.scale;
			CursedFxClient.enqueue(fx);
		}

		static void emitSmokeShockwave(SmokeShockwaveParticle p, NBTTagCompound nbt) {
			FxPacket fx = new FxPacket(FxPacket.SMOKE_SHOCKWAVE, nbt.getDouble("posX"), nbt.getDouble("posY"), nbt.getDouble("posZ"));
			fx.a = (float) p.increment;
			fx.b = p.particleScale;
			fx.c = (float) p.maxRadius;
			fx.i0 = p.particleLifetime;
			CursedFxClient.enqueue(fx);
		}

		static void emitDfcNuke(DFCNukeParticle p, NBTTagCompound nbt) {
			FxPacket fx = new FxPacket(FxPacket.NUKE, nbt.getDouble("posX"), nbt.getDouble("posY"), nbt.getDouble("posZ"));
			fx.i0 = p.radius;
			fx.i1 = p.maxAge;
			fx.i2 = p.flashTime;
			CursedFxClient.enqueue(fx);
		}

		static void emitDfcShock(DFCShockParticleEditionTM p, NBTTagCompound nbt) {
			FxPacket fx = new FxPacket(FxPacket.SHOCK, nbt.getDouble("posX"), nbt.getDouble("posY"), nbt.getDouble("posZ"));
			if (p.poses0 != null) {
				float[] points = new float[p.poses0.size() * 3];
				for (int i = 0; i < p.poses0.size(); i++) {
					Vec3 v = p.poses0.get(i);
					points[i * 3] = (float) v.xCoord;
					points[i * 3 + 1] = (float) v.yCoord;
					points[i * 3 + 2] = (float) v.zCoord;
				}
				fx.points = points;
			} else {
				fx.points = new float[0];
			}
			CursedFxClient.enqueue(fx);
		}

		static void handleMessage(LeafiaParticlePacket message) {
			if (message.nbt == null) {
				IChatComponent reason = new ChatComponentText("########").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD))
					.appendSibling(new ChatComponentText(" NTM:LCE FATAL ERROR ").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.WHITE)))
					.appendSibling(new ChatComponentText("########\nInvalid protocol on LeafiaParticlePacket").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD)))
					.appendSibling(
						new ChatComponentText("\nThe server supports " + message.supports + " particles. Your client supports " + registry.size())
							.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.WHITE))
					)
					.appendSibling(new ChatComponentText("\n\nPossible reasons are:").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.AQUA)))
					.appendSibling(
						new ChatComponentText("\n- Your client is outdated.\n- Or the server is outdated. Contact server owner.")
							.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GRAY))
					);
				CursedAddon.proxy.disconnectClient(reason);
			} else if (message.particle != null) {
				message.particle.emit(message.nbt);
			}
		}
	}

	private static volatile Consumer<LeafiaParticlePacket> clientMessageConsumer = null;

	@SuppressWarnings("unchecked")
	private static final Class<? extends LeafiaParticle>[] PARTICLE_CLASSES = new Class[] {
		AlkaliFire.class,
		DFCBlastParticle.class,
		DFCNukeParticle.class,
		DFCShockParticleEditionTM.class,
		FiaSpark.class,
		FlashParticle.class,
		JumpingRBMKParticle.class,
		MTSteamParticle.class,
		PinkRBMK.class,
		RBMKJetParticle.class,
		SmokeShockwaveParticle.class,
		Sweat.class,
		TauSpark.class,
		VanillaExt.class
	};

	static {
		Arrays.sort(PARTICLE_CLASSES, new Comparator<Class<? extends LeafiaParticle>>() {
			@Override
			public int compare(Class<? extends LeafiaParticle> a, Class<? extends LeafiaParticle> b) {
				return a.getName().compareTo(b.getName());
			}
		});
		for (Class<? extends LeafiaParticle> cl : PARTICLE_CLASSES) {
			boolean valid = true;
			for (Method method : cl.getDeclaredMethods()) {
				if (method.getName().equals("emit")) {
					valid = false;
					for (Annotation annotation : method.getAnnotations()) {
						if (annotation instanceof SideOnly) {
							valid = true;
						}
					}
				}
			}
			if (!valid) {
				throw new LeafiaDevFlaw("Particle " + cl.getSimpleName() + "#emit is missing a @SideOnly(Side.CLIENT) annotation!");
			}
			try {
				registry.add(cl.newInstance());
			} catch (Throwable exception) {
				LeafiaDevFlaw flaw = new LeafiaDevFlaw("Exception during initialization of particle " + cl.getSimpleName() + " " + exception.toString());
				flaw.setStackTrace(exception.getStackTrace());
				throw flaw;
			}
		}
	}

	@Override
	protected void fromBits(LeafiaBuf buf) {
		nbt.setDouble("posX", buf.readDouble());
		nbt.setDouble("posY", buf.readDouble());
		nbt.setDouble("posZ", buf.readDouble());
		nbt.setDouble("mX", buf.readFloat());
		nbt.setDouble("mY", buf.readFloat());
		nbt.setDouble("mZ", buf.readFloat());
		supports = buf.readUnsignedByte();
		if (supports != registry.size()) {
			nbt = null;
			return;
		}
		int idx = buf.readUnsignedByte();
		if (idx < 0 || idx >= registry.size()) {
			nbt = null;
			return;
		}
		this.particle = registry.get(idx).fromBits(buf, nbt);
	}

	@Override
	protected void toBits(LeafiaBuf buf) {
		buf.writeDouble(nbt.getDouble("posX"));
		buf.writeDouble(nbt.getDouble("posY"));
		buf.writeDouble(nbt.getDouble("posZ"));
		buf.writeFloat((float) nbt.getDouble("mX"));
		buf.writeFloat((float) nbt.getDouble("mY"));
		buf.writeFloat((float) nbt.getDouble("mZ"));
		buf.writeByte(registry.size());
		for (int i = 0; i < registry.size(); i++) {
			if (registry.get(i).getClass().equals(this.particle.getClass())) {
				buf.writeByte(i);
				this.particle.toBits(buf);
				return;
			}
		}
		throw new LeafiaDevFlaw("Invalid particle " + this.particle.getClass().getName());
	}

	public static abstract class LeafiaParticle {
		protected abstract LeafiaParticle fromBits(LeafiaBuf buf, NBTTagCompound nbt);

		protected abstract void toBits(LeafiaBuf buf);

		public final LeafiaParticlePacket packet(Vec3 pos, Vec3 motion) {
			LeafiaParticlePacket packet = new LeafiaParticlePacket();
			packet.nbt.setDouble("posX", pos.xCoord);
			packet.nbt.setDouble("posY", pos.yCoord);
			packet.nbt.setDouble("posZ", pos.zCoord);
			packet.nbt.setDouble("mX", (float) motion.xCoord);
			packet.nbt.setDouble("mY", (float) motion.yCoord);
			packet.nbt.setDouble("mZ", (float) motion.zCoord);
			packet.particle = this;
			return packet;
		}

		public double getDefaultRange() {
			return 340.0D;
		}

		public final void emit(Vec3 pos, Vec3 motion, int dimension) {
			emit(pos, motion, dimension, getDefaultRange());
		}

		public final void emit(Vec3 pos, Vec3 motion, int dimension, double range) {
			CursedNet.wrapper.sendToAllAround(packet(pos, motion), new TargetPoint(dimension, pos.xCoord, pos.yCoord, pos.zCoord, range));
		}

		@SideOnly(Side.CLIENT)
		public final void emitLocal(Vec3 pos, Vec3 motion) {
			NBTTagCompound tag = new NBTTagCompound();
			tag.setDouble("posX", pos.xCoord);
			tag.setDouble("posY", pos.yCoord);
			tag.setDouble("posZ", pos.zCoord);
			tag.setDouble("mX", (float) motion.xCoord);
			tag.setDouble("mY", (float) motion.yCoord);
			tag.setDouble("mZ", (float) motion.zCoord);
			emit(tag);
		}

		@SideOnly(Side.CLIENT)
		protected void emit(NBTTagCompound nbt) {
			MainRegistry.proxy.effectNT(nbt);
		}
	}

	public static class Handler implements IMessageHandler<LeafiaParticlePacket, IMessage> {
		@Override
		public IMessage onMessage(final LeafiaParticlePacket message, MessageContext ctx) {
			if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) return null;
			Consumer<LeafiaParticlePacket> consumer = clientMessageConsumer;
			if (consumer == null) {
				try {
					Class.forName(LeafiaParticlePacket.class.getName() + "$ClientHandlers");
					consumer = clientMessageConsumer;
				} catch (Throwable t) {
					throw new RuntimeException("Failed to initialize LeafiaParticlePacket client handler", t);
				}
			}
			final Consumer<LeafiaParticlePacket> dispatch = consumer;
			if (dispatch != null) {
				CursedAddon.proxy.queueClientTask(new Runnable() {
					@Override
					public void run() {
						dispatch.accept(message);
					}
				});
			}
			return null;
		}
	}
}
