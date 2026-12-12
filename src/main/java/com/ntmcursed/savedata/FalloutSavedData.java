package com.ntmcursed.savedata;

import com.hbm.blocks.ModBlocks;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.passive.LeafiaPassiveLocal;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class FalloutSavedData extends WorldSavedData {
	public static final String key = "leafiaFallout";
	public final List<FalloutData> falloutMap = new ArrayList<>();
	public int syncTimer = 0;
	World world;

	public FalloutSavedData(String name) {
		super(name);
	}

	public static FalloutSavedData forWorld(World world) {
		FalloutSavedData data = (FalloutSavedData) world.perWorldStorage.loadData(FalloutSavedData.class, key);
		if (data == null) {
			data = new FalloutSavedData(key);
			world.perWorldStorage.setData(key, data);
		}
		data.world = world;
		return data;
	}

	public static class FalloutData {
		public int timeElapsed;
		public final Vec3 pos;
		public final double radius;
		double lifetime;

		public FalloutData(Vec3 pos, double radius) {
			this.pos = pos;
			this.radius = radius;
			this.lifetime = getLifetimeFromRadius(radius);
		}

		public FalloutData(NBTTagCompound compound) {
			this.pos = Vec3.createVectorHelper(compound.getDouble("x"), 0.0D, compound.getDouble("z"));
			this.radius = compound.getDouble("r");
			this.timeElapsed = compound.getInteger("t");
			this.lifetime = getLifetimeFromRadius(radius);
		}

		public void expire() {
			this.timeElapsed = (int) lifetime + 1;
		}

		double getLifetimeFromRadius(double radius) {
			return 600.0D + radius / 100.0D * (12000.0D * 10.0D);
		}

		public NBTTagCompound serialize() {
			NBTTagCompound compound = new NBTTagCompound();
			compound.setDouble("x", pos.xCoord);
			compound.setDouble("z", pos.zCoord);
			compound.setDouble("r", radius);
			compound.setInteger("t", timeElapsed);
			return compound;
		}

		boolean tick() {
			timeElapsed++;
			return timeElapsed > lifetime;
		}

		public double getDensity() {
			return Math.max(1.0D - timeElapsed / lifetime, 0.0D);
		}

		public double getDistanceMultiplier(Vec3 otherPos) {
			double baseDensity = 1.0D - this.pos.distanceTo(otherPos) / radius;
			return Math.min(Math.pow(Math.max(0.0D, baseDensity * 2.0D), 0.5D), 1.0D);
		}
	}

	@Nullable
	public FalloutData getDensest(Vec3 pos) {
		double density = 0.0D;
		FalloutData ret = null;
		for (FalloutData data : falloutMap) {
			double d = data.pos.distanceTo(pos);
			if (d <= data.radius) {
				double dens = data.getDensity() * data.getDistanceMultiplier(pos);
				if (dens >= density) {
					density = dens;
					ret = data;
				}
			}
		}
		return ret;
	}

	public static int getHeight(World world, int x, int z) {
		int y = world.getActualHeight();
		while (y > 0) {
			Block block = world.getBlock(x, y - 1, z);
			if (block.getMaterial().isReplaceable()) {
				y--;
			} else {
				break;
			}
		}
		if (y < world.getActualHeight()) {
			return y;
		}
		return world.getActualHeight() - 1;
	}

	public void tick() {
		syncTimer--;
		Set<Integer> ignoreX = new HashSet<>();
		Set<Integer> ignoreZ = new HashSet<>();
		for (int i = 0; i < falloutMap.size(); ) {
			FalloutData data = falloutMap.get(i);
			if (!data.tick()) {
				i++;
				if (world != null && !world.isRemote && world.rand.nextInt(50) <= (int) (data.timeElapsed / data.lifetime * 10.0D)) {
					int ccx = (int) (data.pos.xCoord / 16.0D + 0.5D);
					int ccz = (int) (data.pos.zCoord / 16.0D + 0.5D);
					int cr = (int) (data.radius / 16.0D + 1.0D);
					int j = 0;
					int dim = cr * 2 + 1;
					while (j < dim * dim) {
						j += world.rand.nextInt(50) + 1;
						int cx = ccx - cr + j % dim;
						int cz = ccz - cr + j / dim;
						if (!ignoreX.contains(cx) || !ignoreZ.contains(cz)) {
							ignoreX.add(cx);
							ignoreZ.add(cz);
							int bx = cx * 16 + world.rand.nextInt(16);
							int bz = cz * 16 + world.rand.nextInt(16);
							Vec3 p = Vec3.createVectorHelper(bx + 0.5D, 0.0D, bz + 0.5D);
							if (data.pos.distanceTo(p) <= data.radius) {
								int by = getHeight(world, bx, bz);
								if (ModBlocks.fallout.canPlaceBlockAt(world, bx, by, bz)) {
									world.setBlock(bx, by, bz, ModBlocks.fallout);
								}
							}
						}
					}
				}
			} else {
				falloutMap.remove(i);
				markDirty();
				syncTimer = 0;
			}
		}
		if (syncTimer <= 0) {
			syncTimer = 10 * 20;
			if (world != null && !world.isRemote) {
				CursedNet.wrapper.sendToDimension(new FalloutSyncPacket(this), world.provider.dimensionId);
			}
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		falloutMap.clear();
		NBTTagList list = nbt.getTagList("map", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound compound = list.getCompoundTagAt(i);
			falloutMap.add(new FalloutData(compound));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		NBTTagList list = new NBTTagList();
		for (FalloutData data : falloutMap) {
			list.appendTag(data.serialize());
		}
		compound.setTag("map", list);
	}

	public static class FalloutSyncPacket extends RecordablePacket {
		private static volatile Consumer<FalloutSyncPacket> clientHandler = null;

		private final List<FalloutData> decodedMap = new ArrayList<>();
		public FalloutSavedData save;

		public FalloutSyncPacket() {
		}

		public FalloutSyncPacket(FalloutSavedData save) {
			this.save = save;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			if (save == null) {
				buf.writeInt(0);
				return;
			}
			buf.writeInt(save.falloutMap.size());
			for (FalloutData data : save.falloutMap) {
				buf.writeDouble(data.pos.xCoord);
				buf.writeDouble(data.pos.zCoord);
				buf.writeDouble(data.radius);
				buf.writeInt(data.timeElapsed);
			}
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			decodedMap.clear();
			int count = buf.readInt();
			for (int i = 0; i < count; i++) {
				FalloutData data = new FalloutData(
					Vec3.createVectorHelper(buf.readDouble(), 0.0D, buf.readDouble()),
					buf.readDouble()
				);
				data.timeElapsed = buf.readInt();
				decodedMap.add(data);
			}
		}

		@SideOnly(Side.CLIENT)
		private static final class ClientHandler {
			static {
				clientHandler = new Consumer<FalloutSyncPacket>() {
					@Override
					public void accept(FalloutSyncPacket msg) {
						handle(msg);
					}
				};
			}

			static void handle(FalloutSyncPacket msg) {
				World world = Minecraft.getMinecraft().theWorld;
				if (world == null) return;
				final FalloutSavedData saved = forWorld(world);
				final List<FalloutData> copy = new ArrayList<>(msg.decodedMap);
				LeafiaPassiveLocal.queueFunctionPost(new Runnable() {
					@Override
					public void run() {
						saved.falloutMap.clear();
						saved.falloutMap.addAll(copy);
					}
				});
			}
		}

		public static class Handler implements IMessageHandler<FalloutSyncPacket, IMessage> {
			@Override
			public IMessage onMessage(final FalloutSyncPacket message, MessageContext ctx) {
				if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) return null;
				Consumer<FalloutSyncPacket> consumer = clientHandler;
				if (consumer == null) {
					try {
						Class.forName(FalloutSyncPacket.class.getName() + "$ClientHandler");
						consumer = clientHandler;
					} catch (ClassNotFoundException ignored) {
						return null;
					}
				}
				if (consumer == null) return null;
				final Consumer<FalloutSyncPacket> active = consumer;
				CursedAddon.proxy.queueClientTask(new Runnable() {
					@Override
					public void run() {
						active.accept(message);
					}
				});
				return null;
			}
		}
	}
}
