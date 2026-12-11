package com.ntmcursed.dev.container_utility;

import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.technical.FiaLatch;
import com.ntmcursed.llib.technical.FifthString;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import java.lang.reflect.Array;
import java.util.*;

public class LeafiaPacket extends RecordablePacket {

	public int x, y, z, identifier;
	int dimension;
	private byte readMode = 0;
	public boolean checkOnly = false;

	public final Map<Byte, Pair<Byte, Object>> signal = new HashMap<>();
	String identifierString = "Anonymous";

	public LeafiaPacket() {}

	public LeafiaPacket(BlockPos pos, String identifier) {
		x = pos.getX();
		y = pos.getY();
		z = pos.getZ();
		this.identifier = identifier.hashCode();
		this.identifierString = identifier;
	}

	public LeafiaPacket __setCheckOnly(boolean checkOnly) {
		this.checkOnly = checkOnly;
		return this;
	}

	private static byte getType(byte entry) {
		return (byte) ((entry & 255) >>> 5);
	}

	public static byte getKey(byte entry) {
		return (byte) (entry & 0b00011111);
	}

	List<FiaLatch<?>> latches = new ArrayList<>();

	public LeafiaPacket __write(int id, Object valueIn) {
		Object value = valueIn;
		if (value instanceof FiaLatch) {
			FiaLatch<?> latch = (FiaLatch<?>) value;
			value = latch.getInterest();
			if (latch.needsUpdate())
				latches.add(latch);
			else
				return this;
		}
		if (id == -1) return this;
		byte key = (byte) id;
		if (id < 0 || id > 0b00011111)
			throw new LeafiaDevFlaw("LeafiaPacket >> [Sender, identifier: " + identifierString + "] Entry ID given for LeafiaPacket wasn't in the range of 0 ~ 31");
		byte mode = 0;
		boolean skip = false;
		if (valueIn != null && valueIn.getClass().isArray()) {
			if (Array.getLength(valueIn) <= 0) {
				skip = true;
				mode = 1;
				key += 5 << 5;
			} else {
				value = Array.get(valueIn, 0);
			}
		}
		if (!skip) {
			if (value instanceof Boolean) {
				// mode 0, type 0
			} else if (value instanceof Byte) {
				key += 1 << 5;
			} else if (value instanceof Short) {
				key += 2 << 5;
			} else if (value instanceof Integer) {
				key += 3 << 5;
			} else if (value instanceof Long) {
				key += 4 << 5;
			} else if (value instanceof Float) {
				key += 5 << 5;
			} else if (value instanceof Double) {
				key += 6 << 5;
			} else {
				mode = 1;
				if (value instanceof NBTTagCompound) {
					// mode 1, type 0
				} else if (value instanceof ItemStack) {
					key += 1 << 5;
				} else if (value instanceof String || value instanceof FifthString) {
					key += 2 << 5;
				} else if (value instanceof BlockPos) {
					key += 3 << 5;
				} else if (value instanceof Vec3) {
					key += 4 << 5;
				} else if (value == null) {
					key += 5 << 5;
				} else {
					throw new LeafiaDevFlaw("LeafiaPacket >> [Sender, identifier: " + identifierString + "] Given type not supported for LeafiaPacket.. (" + value.getClass().getName() + ")");
				}
			}
		}
		this.signal.put(key, new Pair<>(mode, valueIn));
		return this;
	}

	private void encodeByMode(int mode, Set<Byte> entries, LeafiaBuf buf) {
		int nextMode = 31;
		Set<Byte> remaining = new HashSet<>();
		for (Byte entry : entries) {
			Pair<Byte, Object> pair = signal.get(entry);
			if (pair.getKey() == (byte) mode) {
				int c = getType(entry) + mode * 10;
				int arrayLength = -1;
				Object valueIn = pair.getValue();
				if (valueIn != null && valueIn.getClass().isArray()) {
					buf.writeByte((7 << 5) + 31);
					arrayLength = Array.getLength(valueIn);
					buf.writeInt((entry & 0xFF) | (arrayLength << 8));
				} else {
					buf.writeByte(entry);
				}
				for (int i = 0; (arrayLength < 0) ? (i == 0) : (i < arrayLength); i++) {
					Object value = (arrayLength < 0) ? valueIn : Array.get(valueIn, i);
					switch (c) {
						case 0:
							buf.writeBoolean((boolean) value);
							break;
						case 1:
							buf.writeByte((byte) value);
							break;
						case 2:
							buf.writeShort((short) value);
							break;
						case 3:
							buf.writeInt((int) value);
							break;
						case 4:
							buf.writeLong((long) value);
							break;
						case 5:
							buf.writeFloat((float) value);
							break;
						case 6:
							buf.writeDouble((double) value);
							break;
						case 10:
							buf.writeNBT((NBTTagCompound) value);
							break;
						case 11:
							buf.writeItemStack((ItemStack) value);
							break;
						case 12:
							buf.writeFifthString(value instanceof FifthString ? (FifthString) value : new FifthString((String) value));
							break;
						case 13:
							BlockPos bpos = (BlockPos) value;
							buf.writeInt(bpos.getX());
							buf.writeInt(bpos.getY());
							buf.writeInt(bpos.getZ());
							break;
						case 14:
							Vec3 vec3d = (Vec3) value;
							buf.writeDouble(vec3d.xCoord);
							buf.writeDouble(vec3d.yCoord);
							buf.writeDouble(vec3d.zCoord);
							break;
						case 15:
							break;
						default:
							throw new LeafiaDevFlaw("LeafiaPacket >> [Sender, identifier: " + identifierString + "] Unrecognized data type " + c + ":" + readMode + "." + String.format("%03d", Integer.parseInt(Integer.toBinaryString(getType(entry)))) + "!");
					}
				}
			} else {
				nextMode = Math.min(nextMode, pair.getKey());
				remaining.add(entry);
			}
		}
		if (!remaining.isEmpty()) {
			buf.writeByte((7 << 5) + nextMode);
			encodeByMode(nextMode, remaining, buf);
		}
	}

	@Override
	public void toBits(LeafiaBuf buf) {
		buf.writeInt(x);
		buf.writeInt(y);
		buf.writeInt(z);
		buf.writeInt(identifier);
		buf.writeBoolean(checkOnly);
		encodeByMode(0, signal.keySet(), buf);
	}

	private static Object createTypedArray(int c, int arrayLength) {
		switch (c) {
			case 0: return new boolean[arrayLength];
			case 1: return new byte[arrayLength];
			case 2: return new short[arrayLength];
			case 3: return new int[arrayLength];
			case 4: return new long[arrayLength];
			case 5: return new float[arrayLength];
			case 6: return new double[arrayLength];
			default: return new Object[arrayLength];
		}
	}

	@Override
	public void fromBits(LeafiaBuf buf) {
		signal.clear();
		x = buf.readInt();
		y = buf.readInt();
		z = buf.readInt();
		identifier = buf.readInt();
		checkOnly = buf.readBoolean();
		readMode = 0;
		while (buf.readableBits() >= 1) {
			byte entry = buf.readByte();
			byte type = getType(entry);

			Object array = null;
			int arrayLength = -1;
			if (type == 7) {
				byte nextMode = getKey(entry);
				if (nextMode == 31) {
					int entryArray = buf.readInt();
					entry = (byte) (entryArray & 0b111_11111);
					type = getType(entry);
					arrayLength = entryArray >>> 8;
					int c = type + readMode * 10;
					array = createTypedArray(c, arrayLength);
				} else {
					readMode = nextMode;
					continue;
				}
			}
			for (int arrayIndex = 0; (array == null) ? (arrayIndex == 0) : (arrayIndex < arrayLength); arrayIndex++) {
				Object value;
				int c = type + readMode * 10;
				switch (c) {
					case 0:
						value = buf.readBoolean();
						break;
					case 1:
						value = buf.readByte();
						break;
					case 2:
						value = buf.readShort();
						break;
					case 3:
						value = buf.readInt();
						break;
					case 4:
						value = buf.readLong();
						break;
					case 5:
						value = buf.readFloat();
						break;
					case 6:
						value = buf.readDouble();
						break;
					case 10:
						value = buf.readNBT();
						break;
					case 11:
						value = buf.readItemStack();
						break;
					case 12:
						value = buf.readFifthString().toString();
						break;
					case 13:
						value = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
						break;
					case 14:
						value = Vec3.createVectorHelper(buf.readDouble(), buf.readDouble(), buf.readDouble());
						break;
					case 15:
						value = null;
						break;
					default:
						throw new LeafiaDevFlaw("LeafiaPacket >> [Receiver] Unrecognized data type " + c + ":" + readMode + "." + String.format("%03d", Integer.parseInt(Integer.toBinaryString(type))) + "!");
				}
				if (array == null)
					signal.put(entry, new Pair<>(readMode, value));
				else
					Array.set(array, arrayIndex, value);
			}
			if (array != null)
				signal.put(entry, new Pair<>(readMode, array));
		}
	}

	TileEntity te = null;

	public static LeafiaPacket _start(TileEntity entity) {
		LeafiaPacket packet = new LeafiaPacket(new BlockPos(entity.xCoord, entity.yCoord, entity.zCoord), ((LeafiaPacketReceiver) entity).getPacketIdentifier());
		packet.dimension = entity.getWorldObj().provider.dimensionId;
		packet.te = entity;
		return packet;
	}

	public static void _validate(TileEntity entity) {
		if (!entity.getWorldObj().isRemote) return;
		LeafiaPacket packet = new LeafiaPacket(new BlockPos(entity.xCoord, entity.yCoord, entity.zCoord), ((LeafiaPacketReceiver) entity).getPacketIdentifier());
		packet.dimension = entity.getWorldObj().provider.dimensionId;
		packet.te = entity;
		packet.isValidation = true;
		packet.__setCheckOnly(true);
		packet.__sendToServer();
	}

	boolean isValidation = false;

	boolean onSending() {
		if (signal.isEmpty() && !isValidation) return true;
		for (FiaLatch<?> latch : latches)
			latch.update();
		return false;
	}

	public void __sendToAll() {
		if (onSending()) return;
		CursedNet.wrapper.sendToAll(this);
	}

	@Deprecated
	public void __sendToAllInDimension() {
		if (onSending()) return;
		CursedNet.wrapper.sendToDimension(this, dimension);
	}

	public void __sendToAffectedClients() {
		if (onSending()) return;
		this.checkOnly = true;
		this.__sendToClients(((LeafiaPacketReceiver) te).affectionRange() * 1.3);
	}

	public void __sendToListeners() {
		if (te instanceof LeafiaPacketReceiver) {
			LeafiaPacketReceiver rec = (LeafiaPacketReceiver) te;
			for (EntityPlayer plr : rec.getListeners())
				__sendToClient(plr);
		} else {
			throw new LeafiaDevFlaw("__sendToListeners used when the TileEntity isn't a LeafiaPacketReceiver. How?!");
		}
	}

	public void __sendToServer() {
		if (onSending()) return;
		CursedNet.wrapper.sendToServer(this);
	}

	public void __sendToClients(double range) {
		if (onSending()) return;
		CursedNet.wrapper.sendToAllAround(this, new NetworkRegistry.TargetPoint(dimension, x, y, z, range));
	}

	public void __sendToClient(EntityPlayer player) {
		if (onSending()) return;
		_sendToClient(this, player);
	}

	public static void _sendToClient(IMessage message, EntityPlayer player) {
		if (player instanceof EntityPlayerMP)
			CursedNet.wrapper.sendTo(message, (EntityPlayerMP) player);
		else
			CursedNet.wrapper.sendToAll(message);
	}

	public static TileEntity findTileEntity(World world, int x, int y, int z, boolean checkOnly) {
		if (world == null || y < 0 || y >= 256 || !world.blockExists(x, y, z))
			return null;
		if (checkOnly) {
			Chunk chunk = world.getChunkFromBlockCoords(x, z);
			return chunk.getTileEntityUnsafe(x & 15, y, z & 15);
		}
		return world.getTileEntity(x, y, z);
	}

	public static class Handler implements IMessageHandler<LeafiaPacket, IMessage> {
		@Override
		public IMessage onMessage(final LeafiaPacket m, final MessageContext ctx) {
			if (ctx.side.isClient()) {
				CursedAddon.proxy.handleLeafiaPacketClient(m);
			} else {
				final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
				LeafiaPassiveServer.queueFunction(new Runnable() {
					@Override
					public void run() {
						TileEntity serverEntity = findTileEntity(player.worldObj, m.x, m.y, m.z, m.checkOnly);
						if (serverEntity instanceof LeafiaPacketReceiver) {
							LeafiaPacketReceiver receiver = (LeafiaPacketReceiver) serverEntity;
							if (receiver.getPacketIdentifier().hashCode() == m.identifier) {
								if (m.signal.isEmpty()) {
									receiver.onPlayerValidate(player);
								} else {
									for (Map.Entry<Byte, Pair<Byte, Object>> mapEntry : m.signal.entrySet()) {
										try {
											receiver.onReceivePacketServer(getKey(mapEntry.getKey()), mapEntry.getValue().getValue(), player);
										} catch (ClassCastException exc) {
											System.err.println("Malformed packet sent by " + player.getCommandSenderName());
											exc.printStackTrace();
										}
									}
								}
							}
						}
					}
				});
			}
			return null;
		}
	}
}
