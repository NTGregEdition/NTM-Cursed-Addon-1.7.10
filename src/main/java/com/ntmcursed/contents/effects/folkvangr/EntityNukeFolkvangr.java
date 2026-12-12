package com.ntmcursed.contents.effects.folkvangr;

import com.hbm.entity.logic.IChunkLoader;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.effects.folkvangr.particles.ParticleFleijaVacuum;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.init.LeafiaDamageSource;
import com.ntmcursed.interfaces.bombs.IMixinEntityCloudFleija;
import com.ntmcursed.llib.exceptions.messages.TextWarningLeafia;
import com.ntmcursed.llib.technical.LeafiaEase;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.net.ShakecamPacket;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.ForgeChunkManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public class EntityNukeFolkvangr extends Entity implements IChunkLoader {
	private ForgeChunkManager.Ticket loaderTicket;
	public static IMixinEntityCloudFleija lastCloud = null;
	public static final Set<EntityNukeFolkvangr> awaitingBind = new HashSet<>();
	public IMixinEntityCloudFleija cloudBound = null;
	protected UUID cloudUUID = null;

	public static final byte preferredChunksPerTick = 2;
	public static LeafiaEase vacuumEase = new LeafiaEase(LeafiaEase.Ease.EXPO, LeafiaEase.Direction.O);
	public static final double vacuumForceMultiplier = 1.75D;

	short row = 0;
	int columnIndex = 0;
	int postEffect = -1;
	double vacuumStart = 0.0D;
	double vacuumEnd = 0.0D;
	double vacuumForce = 0.0D;
	boolean played = false;
	private ChunkCoordIntPair mainChunk;

	public EntityNukeFolkvangr(World world) {
		super(world);
	}

	@SuppressWarnings("unchecked")
	public EntityNukeFolkvangr(World world, Vec3 pos, IMixinEntityCloudFleija cloud) {
		super(world);
		this.setPosition(pos.xCoord, pos.yCoord, pos.zCoord);
		this.cloudBound = cloud;
		if (cloud == null) {
			if (lastCloud != null) {
				Entity lastCloudE = (Entity) lastCloud;
				if (!lastCloudE.isDead && lastCloud.getBound() == null && lastCloudE.ticksExisted < 5) {
					if (lastCloudE.getDistanceSq(pos.xCoord, pos.yCoord, pos.zCoord) <= 2.25D) {
						this.cloudBound = lastCloud;
						lastCloud.setBound(this);
						for (EntityPlayer player : (List<EntityPlayer>) world.playerEntities) {
							ItemStack held = player.getHeldItem();
							if (held != null && held.getItem() == ModItems.wand_d) {
								ChatComponentText msg = new ChatComponentText("Yipe!");
								msg.getChatStyle().setColor(EnumChatFormatting.YELLOW);
								player.addChatMessage(msg);
							}
						}
						return;
					}
				}
			}
			awaitingBind.add(this);
		}
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound) {
		if (compound.hasKey("cloudMost") && compound.hasKey("cloudLeast")) {
			cloudUUID = new UUID(compound.getLong("cloudMost"), compound.getLong("cloudLeast"));
		}
		row = compound.getShort("row");
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound) {
		if (cloudUUID != null) {
			compound.setLong("cloudMost", cloudUUID.getMostSignificantBits());
			compound.setLong("cloudLeast", cloudUUID.getLeastSignificantBits());
		}
		compound.setShort("row", row);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void onUpdate() {
		if (this.isDead) return;
		super.onUpdate();
		if (worldObj.isRemote) return;

		if (postEffect >= 0) {
			postEffect--;
			if (postEffect <= 0) {
				this.setDead();
				unloadMainChunk();
			} else {
				List<Entity> entities = worldObj.getEntitiesWithinAABB(
					Entity.class,
					AxisAlignedBB.getBoundingBox(
						posX - vacuumEnd, posY - vacuumEnd, posZ - vacuumEnd,
						posX + vacuumEnd, posY + vacuumEnd, posZ + vacuumEnd
					)
				);
				Vec3 selfPos = Vec3.createVectorHelper(posX, posY, posZ);
				for (Entity entity : entities) {
					Vec3 entPos = Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
					double distance = entPos.distanceTo(selfPos);
					if (distance <= vacuumEnd) {
						double denom = vacuumEnd - vacuumStart;
						double force = denom > 1.0E-6D
							? vacuumEase.get((distance - vacuumStart) / denom, 1.0D, 0.0D, true)
							: 0.0D;
						Vec3 pullVec = Vec3.createVectorHelper(posX - entity.posX, posY - entity.posY, posZ - entity.posZ).normalize();
						entity.motionX += pullVec.xCoord * vacuumForce * vacuumForceMultiplier * force;
						entity.motionY += pullVec.yCoord * vacuumForce * vacuumForceMultiplier * force;
						entity.motionZ += pullVec.zCoord * vacuumForce * vacuumForceMultiplier * force;
						if (distance <= vacuumStart) {
							if (entity instanceof EntityOcelot) continue;
							entity.attackEntityFrom(LeafiaDamageSource.fleija, 3.0F);
						}
					}
				}
			}
			return;
		}

		if (cloudUUID != null && cloudBound == null) {
			for (Entity entity : (List<Entity>) worldObj.loadedEntityList) {
				if (entity instanceof IMixinEntityCloudFleija && !entity.isDead) {
					if (entity.getUniqueID().equals(this.cloudUUID)) {
						awaitingBind.remove(this);
						cloudBound = (IMixinEntityCloudFleija) entity;
						break;
					}
				}
			}
		}
		if (cloudUUID == null && cloudBound != null) {
			Entity cloudBoundE = (Entity) cloudBound;
			if (!cloudBoundE.isDead) {
				cloudUUID = cloudBoundE.getUniqueID();
			}
		}
		if (this.ticksExisted > 10 && (cloudUUID == null || cloudBound == null)) {
			awaitingBind.remove(this);
			this.setDead();
			for (EntityPlayer player : (List<EntityPlayer>) worldObj.playerEntities) {
				player.addChatMessage(new TextWarningLeafia("EntityCloudFleija did not bind in time!"));
			}
			return;
		}

		if (cloudUUID != null && cloudBound != null) {
			Entity cloudBoundE = (Entity) cloudBound;
			int maxSize = cloudBound.getMaxSize();
			if (!played) {
				worldObj.playSoundEffect(posX, posY, posZ, CursedSoundNames.NUKE_FOLKVANGR, maxSize, 1.0F);
				BlockPos blockPos = new BlockPos(posX, posY, posZ);
				CursedNet.wrapper.sendToAllAround(
					new ShakecamPacket(new String[]{
						"duration=" + maxSize,
						"range=" + (maxSize * 2)
					}).setPos(blockPos),
					new TargetPoint(dimension, posX, posY, posZ, maxSize * 2.25D)
				);
				if (cloudBound.getIsAntischrab()) {
					CursedNet.wrapper.sendToAllAround(
						new ShakecamPacket(new String[]{
							"type=smooth", "duration=2",
							"speed=8", "ease=expoOut", "intensity=12",
							"range=" + (maxSize * 2)
						}).setPos(blockPos),
						new TargetPoint(dimension, posX, posY, posZ, maxSize * 2.25D)
					);
				}
			}
			played = true;
			loadMainChunk();

			double curRange = cloudBound.getScale() / 16.0D;
			short start = (short) Math.floor(curRange);
			int destColumn = (int) Math.floor((curRange - Math.floor(curRange)) * getRowTotal(start));
			if (cloudBoundE.isDead || cloudBound.getScale() > maxSize) {
				start = (short) Math.ceil(maxSize / 16.0D);
				destColumn = getRowTotal(start);
				postEffect = (int) (Math.min(Math.pow(maxSize / 50.0D + 1.0D, 1.25D) - 1.0D, 20.0D * 20.0D) * 20.0D);
				vacuumStart = maxSize;
				vacuumEnd = maxSize * 3.0D;
				vacuumForce = Math.pow(maxSize / 4.0D, 0.75D) / 30.0D;
				FolkvangrVacuumPacket packet = new FolkvangrVacuumPacket();
				packet.pos = Vec3.createVectorHelper(posX, posY, posZ);
				packet.postEffect = postEffect;
				packet.vacuumStart = vacuumStart;
				packet.vacuumEnd = vacuumEnd;
				packet.vacuumForce = vacuumForce;
				CursedNet.wrapper.sendToAllAround(
					packet,
					new TargetPoint(dimension, posX, posY, posZ, vacuumEnd + 120.0D)
				);
			}

			double curScale = cloudBound.getScale();
			List<Entity> entities = worldObj.getEntitiesWithinAABB(
				Entity.class,
				AxisAlignedBB.getBoundingBox(
					posX - curScale, posY - curScale, posZ - curScale,
					posX + curScale, posY + curScale, posZ + curScale
				)
			);
			Vec3 selfPos = Vec3.createVectorHelper(posX, posY, posZ);
			for (Entity entity : entities) {
				if (entity instanceof EntityOcelot) continue;
				if (Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ).distanceTo(selfPos) <= curScale) {
					entity.attackEntityFrom(LeafiaDamageSource.back, 2147483647.0F);
					if (entity instanceof EntityLivingBase) {
						((EntityLivingBase) entity).setHealth(0.0F);
					}
				}
			}

			while ((row < start) || (columnIndex < destColumn)) {
				int sideLen = getSideLength(row);
				byte side = (byte) Math.floorDiv(columnIndex, sideLen);
				int sideOffset = columnIndex - side * sideLen;
				switch (side) {
					case 0: processChunk(getSideStart(row) + sideOffset, row); break;
					case 1: processChunk(row, -getSideStart(row) - sideOffset); break;
					case 2: processChunk(-getSideStart(row) - sideOffset, -row); break;
					case 3: processChunk(-row, getSideStart(row) + sideOffset); break;
					default: break;
				}
				if (++columnIndex >= getRowTotal(row)) {
					row++;
					columnIndex = 0;
				}
			}
		}
	}

	protected boolean carveChunk(int cx, int cy, int cz) {
		long radius = cloudBound.getMaxSize();
		int xStart = cx << 4;
		int zStart = cz << 4;
		int originX = MathHelper.floor_double(posX);
		int originY = MathHelper.floor_double(posY);
		int originZ = MathHelper.floor_double(posZ);
		boolean carved = false;

		for (int x = xStart; x < xStart + 16; x++) {
			for (int z = zStart; z < zStart + 16; z++) {
				if (worldObj.getHeightValue(x, z) < cy * 16) continue;
				carved = true;
				long rx = x - originX;
				long rz = z - originZ;
				double distFromRing = (double) (radius * radius) - (double) (rx * rx + rz * rz);
				if (distFromRing > 1.0D) {
					int ylength = (int) Math.sqrt(Math.max(0.0D, distFromRing - 1.0D));
					int ystart = Math.max(originY - ylength, cy * 16);
					int yend = Math.min(originY + ylength, cy * 16 + 15);
					if (ystart <= 0) ystart = 1;
					if (yend <= 0) yend = 1;
					for (int y = ystart; y <= yend; y++) {
						eraseBlock(x, y, z);
					}
				}
			}
		}
		return carved;
	}

	protected void processChunk(int x, int z) {
		int radius = cloudBound.getMaxSize();
		int chunkX = MathHelper.floor_double(posX / 16.0D) + x;
		int chunkZ = MathHelper.floor_double(posZ / 16.0D) + z;
		Chunk chunk = worldObj.getChunkFromChunkCoords(chunkX, chunkZ);
		ExtendedBlockStorage[] storage = chunk.getBlockStorageArray();

		if ((Math.ceil((posX - radius * 0.707D) / 16.0D) <= chunkX)
			&& (chunkX + 1 < Math.floor((posX + radius * 0.707D) / 16.0D))
			&& (Math.ceil((posZ - radius * 0.707D) / 16.0D) <= chunkZ)
			&& (chunkZ + 1 < Math.floor((posZ + radius * 0.707D) / 16.0D))) {
			int minCY = MathHelper.clamp_int((int) Math.ceil((posY - radius * 0.707D) / 16.0D), 1, storage.length - 1);
			int maxCY = MathHelper.clamp_int((int) Math.floor((posY + radius * 0.707D) / 16.0D), 1, storage.length - 1);
			if (eraseChunk(chunk, (byte) minCY, (byte) maxCY)) {
				ClearChunkPacket packet = new ClearChunkPacket();
				packet.chunkX = chunk.xPosition;
				packet.chunkZ = chunk.zPosition;
				packet.min = (byte) minCY;
				packet.max = (byte) maxCY;
				CursedNet.wrapper.sendToDimension(packet, dimension);
			}
			if (minCY >= maxCY) {
				for (int cy = 0; cy < 16; cy++) {
					if (!carveChunk(chunk.xPosition, cy, chunk.zPosition)) break;
				}
			} else {
				for (int cy = 0; cy < minCY; cy++) {
					if (!carveChunk(chunk.xPosition, cy, chunk.zPosition)) break;
				}
				for (int cy = maxCY + 1; cy < 16; cy++) {
					if (!carveChunk(chunk.xPosition, cy, chunk.zPosition)) break;
				}
			}
		} else {
			for (int cy = 0; cy < 16; cy++) {
				if (!carveChunk(chunk.xPosition, cy, chunk.zPosition)) break;
			}
		}
	}

	protected void eraseBlock(int x, int y, int z) {
		if (y >= 0 && y < 256) {
			worldObj.setBlock(x, y, z, Blocks.air, 0, 2);
		}
	}

	@SuppressWarnings("unchecked")
	protected static boolean eraseChunk(Chunk chunk, byte min, byte max) {
		if (min > max) return false;
		List<ChunkPosition> removeQueue = new ArrayList<>();
		for (Object keyObj : chunk.chunkTileEntityMap.keySet()) {
			if (keyObj instanceof ChunkPosition) {
				ChunkPosition pos = (ChunkPosition) keyObj;
				if (pos.chunkPosY >= min * 16 && pos.chunkPosY < max * 16) {
					removeQueue.add(pos);
				}
			}
		}
		for (ChunkPosition pos : removeQueue) {
			chunk.removeTileEntity(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);
		}
		ExtendedBlockStorage[] storage = chunk.getBlockStorageArray();
		for (int i = min; i <= max && i < storage.length; i++) {
			storage[i] = null;
		}
		chunk.setChunkModified();
		return true;
	}

	protected static int getSideStart(short row) {
		return -Math.max(0, row - 1);
	}

	protected static int getSideLength(short row) {
		return row - getSideStart(row) + 1;
	}

	protected static int getRowTotal(short row) {
		if (row == 0) return 1;
		return getSideLength(row) * 4;
	}

	public static double getPreferredSpeedMultiplier(short row) {
		return Math.min(16.0D / (getRowTotal(row) / (float) preferredChunksPerTick), 1.0D);
	}

	@Override
	protected void entityInit() {
		if (!worldObj.isRemote) {
			init(ForgeChunkManager.requestTicket(MainRegistry.instance, worldObj, ForgeChunkManager.Type.ENTITY));
		}
	}

	@Override
	public void init(ForgeChunkManager.Ticket ticket) {
		if (!worldObj.isRemote && ticket != null) {
			if (loaderTicket == null) {
				loaderTicket = ticket;
				loaderTicket.bindEntity(this);
				loaderTicket.getModData();
			}
			ForgeChunkManager.forceChunk(loaderTicket, new ChunkCoordIntPair(chunkCoordX, chunkCoordZ));
		}
	}

	public void loadMainChunk() {
		if (!worldObj.isRemote && loaderTicket != null && this.mainChunk == null) {
			this.mainChunk = new ChunkCoordIntPair(MathHelper.floor_double(this.posX / 16.0D), MathHelper.floor_double(this.posZ / 16.0D));
			ForgeChunkManager.forceChunk(loaderTicket, this.mainChunk);
		}
	}

	public void unloadMainChunk() {
		if (!worldObj.isRemote && loaderTicket != null && this.mainChunk != null) {
			ForgeChunkManager.unforceChunk(loaderTicket, this.mainChunk);
		}
	}

	public static class ClearChunkPacket extends RecordablePacket {
		private static volatile Consumer<ClearChunkPacket> clientHandler = null;

		public int chunkX;
		public int chunkZ;
		public byte min;
		public byte max;

		public ClearChunkPacket() {
		}

		@Override
		public void fromBits(LeafiaBuf buf) {
			chunkX = buf.readInt();
			chunkZ = buf.readInt();
			min = buf.readByte();
			max = buf.readByte();
		}

		@Override
		public void toBits(LeafiaBuf buf) {
			buf.writeInt(chunkX);
			buf.writeInt(chunkZ);
			buf.writeByte(min);
			buf.writeByte(max);
		}

		@SideOnly(Side.CLIENT)
		private static final class ClientHandler {
			static {
				clientHandler = new Consumer<ClearChunkPacket>() {
					@Override
					public void accept(ClearChunkPacket msg) {
						handle(msg);
					}
				};
			}

			static void handle(ClearChunkPacket msg) {
				World world = Minecraft.getMinecraft().theWorld;
				if (world == null) return;
				Chunk chunk = world.getChunkFromChunkCoords(msg.chunkX, msg.chunkZ);
				EntityNukeFolkvangr.eraseChunk(chunk, msg.min, msg.max);
				int xStart = msg.chunkX << 4;
				int zStart = msg.chunkZ << 4;
				world.markBlockRangeForRenderUpdate(xStart, 0, zStart, xStart + 15, 255, zStart + 15);
			}
		}

		public static class Handler implements IMessageHandler<ClearChunkPacket, IMessage> {
			@Override
			public IMessage onMessage(final ClearChunkPacket message, MessageContext ctx) {
				if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) return null;
				Consumer<ClearChunkPacket> consumer = clientHandler;
				if (consumer == null) {
					try {
						Class.forName(ClearChunkPacket.class.getName() + "$ClientHandler");
						consumer = clientHandler;
					} catch (ClassNotFoundException ignored) {
						return null;
					}
				}
				if (consumer == null) return null;
				final Consumer<ClearChunkPacket> active = consumer;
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

	public static class VacuumInstance {
		public int postEffect = -1;
		public double vacuumStart = 0.0D;
		public double vacuumEnd = 0.0D;
		public double vacuumForce = 0.0D;
		public Vec3 pos;

		public VacuumInstance() {
		}

		public VacuumInstance(Vec3 pos, int postEffect, double vacuumStart, double vacuumEnd, double vacuumForce) {
			this.pos = pos;
			this.postEffect = postEffect;
			this.vacuumStart = vacuumStart;
			this.vacuumEnd = vacuumEnd;
			this.vacuumForce = vacuumForce;
		}
	}

	public static class FolkvangrVacuumPacket extends VacuumInstance implements IMessage {
		private static volatile Consumer<FolkvangrVacuumPacket> clientHandler = null;
		private static volatile Runnable clientTickHook = null;

		public FolkvangrVacuumPacket() {
		}

		@Override
		public void fromBytes(ByteBuf buf) {
			pos = Vec3.createVectorHelper(buf.readDouble(), buf.readDouble(), buf.readDouble());
			postEffect = buf.readInt();
			vacuumStart = buf.readDouble();
			vacuumEnd = buf.readDouble();
			vacuumForce = buf.readDouble();
		}

		@Override
		public void toBytes(ByteBuf buf) {
			buf.writeDouble(pos.xCoord);
			buf.writeDouble(pos.yCoord);
			buf.writeDouble(pos.zCoord);
			buf.writeInt(postEffect);
			buf.writeDouble(vacuumStart);
			buf.writeDouble(vacuumEnd);
			buf.writeDouble(vacuumForce);
		}

		public static void tickClient() {
			if (clientTickHook != null) {
				clientTickHook.run();
			}
		}

		@SideOnly(Side.CLIENT)
		public static void initClient() {
			try {
				Class.forName(FolkvangrVacuumPacket.class.getName() + "$ClientHandler");
			} catch (ClassNotFoundException ignored) {
			}
		}

		@SideOnly(Side.CLIENT)
		private static final class ClientHandler {
			static final List<VacuumInstance> VACUUMS = new ArrayList<>();

			static {
				clientHandler = new Consumer<FolkvangrVacuumPacket>() {
					@Override
					public void accept(FolkvangrVacuumPacket message) {
						VACUUMS.add(new VacuumInstance(
							message.pos,
							message.postEffect,
							message.vacuumStart,
							message.vacuumEnd,
							message.vacuumForce
						));
					}
				};
				clientTickHook = new Runnable() {
					@Override
					public void run() {
						localTick();
					}
				};
			}

			static void localTick() {
				Minecraft mc = Minecraft.getMinecraft();
				EntityPlayer player = mc.thePlayer;
				World world = mc.theWorld;
				if (world == null) {
					VACUUMS.clear();
					return;
				}
				if (player != null) {
					int i = 0;
					while (i < VACUUMS.size()) {
						VacuumInstance vacuum = VACUUMS.get(i);
						Vec3 playerPos = Vec3.createVectorHelper(player.posX, player.posY, player.posZ);
						double distance = playerPos.distanceTo(vacuum.pos);
						if (distance <= vacuum.vacuumEnd) {
							double denom = vacuum.vacuumEnd - vacuum.vacuumStart;
							double force = denom > 1.0E-6D
								? vacuumEase.get((distance - vacuum.vacuumStart) / denom, 1.0D, 0.0D, true)
								: 0.0D;
							Vec3 pullVec = Vec3.createVectorHelper(
								vacuum.pos.xCoord - player.posX,
								vacuum.pos.yCoord - player.posY,
								vacuum.pos.zCoord - player.posZ
							).normalize();
							player.motionX += pullVec.xCoord * vacuum.vacuumForce * vacuumForceMultiplier * force;
							player.motionY += pullVec.yCoord * vacuum.vacuumForce * vacuumForceMultiplier * force;
							player.motionZ += pullVec.zCoord * vacuum.vacuumForce * vacuumForceMultiplier * force;
						}
						Random rand = world.rand;
						for (int p = -rand.nextInt(4) * 2; p <= 10; p++) {
							float pitchRad = (float) Math.toRadians(rand.nextFloat() * 150.0F - 75.0F);
							float yawRad = (float) Math.toRadians(rand.nextFloat() * 360.0F);
							double distScale = vacuum.vacuumStart * 1.2D + rand.nextDouble() * ((vacuum.vacuumEnd - vacuum.vacuumStart) * 0.6D);
							double dirX = -Math.sin(yawRad) * Math.cos(pitchRad) * distScale;
							double dirY = Math.sin(pitchRad) * distScale;
							double dirZ = Math.cos(yawRad) * Math.cos(pitchRad) * distScale;
							ParticleFleijaVacuum fx = new ParticleFleijaVacuum(
								world,
								vacuum.pos.xCoord + dirX,
								vacuum.pos.yCoord + dirY,
								vacuum.pos.zCoord + dirZ,
								rand.nextFloat() * 2.0F + 2.0F,
								rand.nextFloat() * 0.1F + 0.1F,
								vacuum
							);
							mc.effectRenderer.addEffect(fx);
						}
						vacuum.postEffect--;
						if (vacuum.postEffect <= 0) {
							VACUUMS.remove(i);
						} else {
							i++;
						}
					}
				}
			}
		}

		public static class Handler implements IMessageHandler<FolkvangrVacuumPacket, IMessage> {
			@Override
			public IMessage onMessage(final FolkvangrVacuumPacket message, MessageContext ctx) {
				if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) return null;
				Consumer<FolkvangrVacuumPacket> consumer = clientHandler;
				if (consumer == null) {
					try {
						Class.forName(FolkvangrVacuumPacket.class.getName() + "$ClientHandler");
						consumer = clientHandler;
					} catch (ClassNotFoundException ignored) {
						return null;
					}
				}
				if (consumer == null) return null;
				final Consumer<FolkvangrVacuumPacket> active = consumer;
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
