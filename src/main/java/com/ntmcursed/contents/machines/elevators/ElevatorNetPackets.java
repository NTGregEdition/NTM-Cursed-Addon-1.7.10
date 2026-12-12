package com.ntmcursed.contents.machines.elevators;

import com.hbm.util.EnumUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.BellButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.CloseButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.ElevatorButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.FireButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.FloorButton;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity.OpenButton;
import com.ntmcursed.contents.machines.elevators.items.radio.EvRadioItem.ElevatorMusic;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import com.ntmcursed.llib.technical.FifthString;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;

/**
 * Elevator custom network messages registered on {@link CursedNet#wrapper} IDs 26..29.
 */
public final class ElevatorNetPackets {
	public static volatile ElevatorClientHooks clientHooks;

	private ElevatorNetPackets() {
	}

	public static void sendToClient(IMessage msg, EntityPlayer player) {
		if (player instanceof EntityPlayerMP) {
			CursedNet.wrapper.sendTo(msg, (EntityPlayerMP) player);
		} else {
			CursedNet.wrapper.sendToAll(msg);
		}
	}

	public static void sendToDimensionOrAll(IMessage msg, Entity entity) {
		if (entity != null && entity.worldObj != null) {
			CursedNet.wrapper.sendToDimension(msg, entity.worldObj.provider.dimensionId);
		} else {
			CursedNet.wrapper.sendToAll(msg);
		}
	}

	public static void sendFullSyncToPlayer(ElevatorEntity entity, EntityPlayer player) {
		sendToClient(ElevatorClientPacket.specialFloorsSync(entity), player);
		sendToClient(ElevatorClientPacket.buttonSync(entity), player);
		sendToClient(ElevatorClientPacket.buttonEnable(entity), player);
		sendToClient(ElevatorClientPacket.inventorySync(entity), player);
	}

	public static void sendFullSyncToAll(ElevatorEntity entity) {
		sendToDimensionOrAll(ElevatorClientPacket.buttonSync(entity), entity);
		sendToDimensionOrAll(ElevatorClientPacket.specialFloorsSync(entity), entity);
		sendToDimensionOrAll(ElevatorClientPacket.buttonEnable(entity), entity);
		sendToDimensionOrAll(ElevatorClientPacket.inventorySync(entity), entity);
	}

	public static class ButtonEntry {
		public int type;
		public int floor;
		public String label = "";
		public int x;
		public int y;
	}

	/** Packet ID 26 (Side.CLIENT): elevator cabin sync messages. */
	public static class ElevatorClientPacket extends RecordablePacket {
		public static final int MODE_BUTTON_SYNC = 0;
		public static final int MODE_BUTTON_ENABLE = 1;
		public static final int MODE_BUTTON_CLICK = 2;
		public static final int MODE_SPECIAL_FLOORS = 3;
		public static final int MODE_INVENTORY = 4;

		private int mode;
		private int entityId;
		private List<ButtonEntry> buttonEntries;
		private String[] enabledIds;
		private String clickedId;
		private int[] specialFloors;
		private String[] specialLabels;
		private NBTTagCompound inventoryTag;

		public ElevatorClientPacket() {
		}

		public static ElevatorClientPacket buttonSync(ElevatorEntity entity) {
			ElevatorClientPacket pkt = new ElevatorClientPacket();
			pkt.mode = MODE_BUTTON_SYNC;
			pkt.entityId = entity.getEntityId();
			pkt.buttonEntries = new ArrayList<ButtonEntry>(entity.buttons.size());
			for (int i = 0; i < entity.buttons.size(); i++) {
				ElevatorButton btn = entity.buttons.get(i);
				ButtonEntry entry = new ButtonEntry();
				entry.x = btn.x;
				entry.y = btn.y;
				if (btn instanceof FloorButton) {
					entry.type = 0;
					entry.floor = ((FloorButton) btn).floor;
					entry.label = ((FloorButton) btn).label != null ? ((FloorButton) btn).label : "";
				} else if (btn instanceof FireButton) {
					entry.type = 1;
				} else if (btn instanceof OpenButton) {
					entry.type = 2;
				} else if (btn instanceof CloseButton) {
					entry.type = 3;
				} else if (btn instanceof BellButton) {
					entry.type = 4;
				}
				pkt.buttonEntries.add(entry);
			}
			return pkt;
		}

		public static ElevatorClientPacket buttonEnable(ElevatorEntity entity) {
			ElevatorClientPacket pkt = new ElevatorClientPacket();
			pkt.mode = MODE_BUTTON_ENABLE;
			pkt.entityId = entity.getEntityId();
			pkt.enabledIds = entity.enabledButtons.toArray(new String[entity.enabledButtons.size()]);
			return pkt;
		}

		public static ElevatorClientPacket buttonClick(ElevatorEntity entity, String buttonId) {
			ElevatorClientPacket pkt = new ElevatorClientPacket();
			pkt.mode = MODE_BUTTON_CLICK;
			pkt.entityId = entity.getEntityId();
			pkt.clickedId = buttonId;
			return pkt;
		}

		public static ElevatorClientPacket specialFloorsSync(ElevatorEntity entity) {
			ElevatorClientPacket pkt = new ElevatorClientPacket();
			pkt.mode = MODE_SPECIAL_FLOORS;
			pkt.entityId = entity.getEntityId();
			int count = entity.specialDisplayFloors.size();
			pkt.specialFloors = new int[count];
			pkt.specialLabels = new String[count];
			int idx = 0;
			for (Entry<Integer, String> entry : entity.specialDisplayFloors.entrySet()) {
				pkt.specialFloors[idx] = entry.getKey();
				pkt.specialLabels[idx] = entry.getValue() != null ? entry.getValue() : "";
				idx++;
			}
			return pkt;
		}

		public static ElevatorClientPacket inventorySync(ElevatorEntity entity) {
			ElevatorClientPacket pkt = new ElevatorClientPacket();
			pkt.mode = MODE_INVENTORY;
			pkt.entityId = entity.getEntityId();
			pkt.inventoryTag = entity.serializeInventoryNBT();
			return pkt;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.insert(mode, 3);
			buf.writeInt(entityId);
			switch (mode) {
				case MODE_BUTTON_SYNC: {
					int count = buttonEntries != null ? buttonEntries.size() : 0;
					buf.writeInt(count);
					for (int i = 0; i < count; i++) {
						ButtonEntry entry = buttonEntries.get(i);
						buf.insert(entry.type, 3);
						if (entry.type == 0) {
							buf.writeInt(entry.floor);
							buf.writeFifthString(new FifthString(entry.label));
						}
						buf.writeByte(entry.x);
						buf.writeByte(entry.y);
					}
					break;
				}
				case MODE_BUTTON_ENABLE: {
					int count = enabledIds != null ? enabledIds.length : 0;
					buf.writeInt(count);
					for (int i = 0; i < count; i++) {
						buf.writeFifthString(new FifthString(enabledIds[i]));
					}
					break;
				}
				case MODE_BUTTON_CLICK:
					buf.writeFifthString(new FifthString(clickedId != null ? clickedId : ""));
					break;
				case MODE_SPECIAL_FLOORS: {
					int count = specialFloors != null ? specialFloors.length : 0;
					buf.writeInt(count);
					for (int i = 0; i < count; i++) {
						buf.writeInt(specialFloors[i]);
						buf.writeUTF8String(specialLabels[i]);
					}
					break;
				}
				case MODE_INVENTORY:
					buf.writeNBT(inventoryTag != null ? inventoryTag : new NBTTagCompound());
					break;
				default:
					break;
			}
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			mode = buf.extract(3);
			entityId = buf.readInt();
			switch (mode) {
				case MODE_BUTTON_SYNC: {
					int count = buf.readInt();
					buttonEntries = new ArrayList<ButtonEntry>(Math.max(0, count));
					for (int i = 0; i < count; i++) {
						ButtonEntry entry = new ButtonEntry();
						entry.type = buf.extract(3);
						if (entry.type == 0) {
							entry.floor = buf.readInt();
							entry.label = buf.readFifthString().toString();
						}
						entry.x = buf.readByte();
						entry.y = buf.readByte();
						buttonEntries.add(entry);
					}
					break;
				}
				case MODE_BUTTON_ENABLE: {
					int count = buf.readInt();
					enabledIds = new String[Math.max(0, count)];
					for (int i = 0; i < enabledIds.length; i++) {
						enabledIds[i] = buf.readFifthString().toString();
					}
					break;
				}
				case MODE_BUTTON_CLICK:
					clickedId = buf.readFifthString().toString();
					break;
				case MODE_SPECIAL_FLOORS: {
					int count = buf.readInt();
					specialFloors = new int[Math.max(0, count)];
					specialLabels = new String[Math.max(0, count)];
					for (int i = 0; i < count; i++) {
						specialFloors[i] = buf.readInt();
						specialLabels[i] = buf.readUTF8String();
					}
					break;
				}
				case MODE_INVENTORY:
					inventoryTag = buf.readNBT();
					break;
				default:
					break;
			}
		}

		public static class Handler implements IMessageHandler<ElevatorClientPacket, IMessage> {
			@Override
			public IMessage onMessage(final ElevatorClientPacket message, MessageContext ctx) {
				CursedAddon.proxy.queueClientTask(new Runnable() {
					@Override
					public void run() {
						World world = CursedAddon.proxy.getClientWorld();
						if (world == null) return;
						Entity entity = world.getEntityByID(message.entityId);
						if (!(entity instanceof ElevatorEntity)) return;
						ElevatorEntity ev = (ElevatorEntity) entity;
						switch (message.mode) {
							case MODE_BUTTON_SYNC:
								ev.buttons.clear();
								if (message.buttonEntries != null) {
									for (int i = 0; i < message.buttonEntries.size(); i++) {
										ButtonEntry entry = message.buttonEntries.get(i);
										switch (entry.type) {
											case 0:
												ev.buttons.add(new FloorButton(ev, entry.floor, entry.label, entry.x, entry.y));
												break;
											case 1:
												ev.buttons.add(new FireButton(ev, entry.x, entry.y));
												break;
											case 2:
												ev.buttons.add(new OpenButton(ev, entry.x, entry.y));
												break;
											case 3:
												ev.buttons.add(new CloseButton(ev, entry.x, entry.y));
												break;
											case 4:
												ev.buttons.add(new BellButton(ev, entry.x, entry.y));
												break;
											default:
												break;
										}
									}
								}
								break;
							case MODE_BUTTON_ENABLE:
								ev.enabledButtons.clear();
								if (message.enabledIds != null) {
									ev.enabledButtons.addAll(Arrays.asList(message.enabledIds));
								}
								break;
							case MODE_BUTTON_CLICK:
								if (message.clickedId != null) {
									ev.clickedButtons.put(message.clickedId, 0);
								}
								break;
							case MODE_SPECIAL_FLOORS:
								ev.specialDisplayFloors.clear();
								if (message.specialFloors != null && message.specialLabels != null) {
									for (int i = 0; i < message.specialFloors.length; i++) {
										ev.specialDisplayFloors.put(message.specialFloors[i], message.specialLabels[i]);
									}
								}
								break;
							case MODE_INVENTORY:
								if (message.inventoryTag != null) {
									ev.deserializeInventoryNBT(message.inventoryTag);
								}
								break;
							default:
								break;
						}
					}
				});
				return null;
			}
		}
	}

	/** Packet ID 27 (Side.SERVER): elevator cabin interactions and GUI edits. */
	public static class ElevatorServerPacket extends RecordablePacket {
		public static final int TYPE_BUTTON_INTERACT = 0;
		public static final int TYPE_SYNC_REQUEST = 1;
		public static final int TYPE_BUTTON_MODIFY = 2;

		private int packetType;
		private int entityId;
		private String buttonId;
		private int modifyMode;
		private int modifyTarget;
		private int modifyX;
		private int modifyY;
		private int modifyButtonType;
		private int modifyProperty;
		private int modifyFloor;
		private String modifyLabel;

		public ElevatorServerPacket() {
		}

		public static ElevatorServerPacket buttonInteract(ElevatorEntity entity, String buttonId) {
			ElevatorServerPacket pkt = new ElevatorServerPacket();
			pkt.packetType = TYPE_BUTTON_INTERACT;
			pkt.entityId = entity.getEntityId();
			pkt.buttonId = buttonId;
			return pkt;
		}

		public static ElevatorServerPacket syncRequest(ElevatorEntity entity) {
			ElevatorServerPacket pkt = new ElevatorServerPacket();
			pkt.packetType = TYPE_SYNC_REQUEST;
			pkt.entityId = entity.getEntityId();
			return pkt;
		}

		public static ElevatorServerPacket buttonMove(ElevatorEntity entity, int target, int x, int y) {
			ElevatorServerPacket pkt = new ElevatorServerPacket();
			pkt.packetType = TYPE_BUTTON_MODIFY;
			pkt.entityId = entity.getEntityId();
			pkt.modifyMode = 0;
			pkt.modifyTarget = target;
			pkt.modifyX = x;
			pkt.modifyY = y;
			return pkt;
		}

		public static ElevatorServerPacket buttonAdd(ElevatorEntity entity, int buttonType) {
			ElevatorServerPacket pkt = new ElevatorServerPacket();
			pkt.packetType = TYPE_BUTTON_MODIFY;
			pkt.entityId = entity.getEntityId();
			pkt.modifyMode = 1;
			pkt.modifyButtonType = buttonType;
			return pkt;
		}

		public static ElevatorServerPacket buttonRemove(ElevatorEntity entity, int target) {
			ElevatorServerPacket pkt = new ElevatorServerPacket();
			pkt.packetType = TYPE_BUTTON_MODIFY;
			pkt.entityId = entity.getEntityId();
			pkt.modifyMode = 2;
			pkt.modifyTarget = target;
			return pkt;
		}

		public static ElevatorServerPacket buttonEditFloor(ElevatorEntity entity, int target, int floor) {
			ElevatorServerPacket pkt = new ElevatorServerPacket();
			pkt.packetType = TYPE_BUTTON_MODIFY;
			pkt.entityId = entity.getEntityId();
			pkt.modifyMode = 3;
			pkt.modifyTarget = target;
			pkt.modifyProperty = 0;
			pkt.modifyFloor = floor;
			return pkt;
		}

		public static ElevatorServerPacket buttonEditText(ElevatorEntity entity, int target, int property, String label) {
			ElevatorServerPacket pkt = new ElevatorServerPacket();
			pkt.packetType = TYPE_BUTTON_MODIFY;
			pkt.entityId = entity.getEntityId();
			pkt.modifyMode = 3;
			pkt.modifyTarget = target;
			pkt.modifyProperty = property;
			pkt.modifyLabel = label != null ? label : "";
			return pkt;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.insert(packetType, 2);
			buf.writeInt(entityId);
			if (packetType == TYPE_BUTTON_INTERACT) {
				buf.writeFifthString(new FifthString(buttonId != null ? buttonId : ""));
			} else if (packetType == TYPE_BUTTON_MODIFY) {
				buf.insert(modifyMode, 2);
				if (modifyMode != 1) {
					buf.writeInt(modifyTarget);
				}
				if (modifyMode == 0) {
					buf.writeByte(modifyX);
					buf.writeByte(modifyY);
				} else if (modifyMode == 1) {
					buf.insert(modifyButtonType, 3);
				} else if (modifyMode == 3) {
					buf.insert(modifyProperty, 2);
					if (modifyProperty == 0) {
						buf.writeByte(modifyFloor);
					} else {
						buf.writeUTF8String(modifyLabel != null ? modifyLabel : "");
					}
				}
			}
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			packetType = buf.extract(2);
			entityId = buf.readInt();
			if (packetType == TYPE_BUTTON_INTERACT) {
				buttonId = buf.readFifthString().toString();
			} else if (packetType == TYPE_BUTTON_MODIFY) {
				modifyMode = buf.extract(2);
				if (modifyMode != 1) {
					modifyTarget = buf.readInt();
				}
				if (modifyMode == 0) {
					modifyX = buf.readByte();
					modifyY = buf.readByte();
				} else if (modifyMode == 1) {
					modifyButtonType = buf.extract(3);
				} else if (modifyMode == 3) {
					modifyProperty = buf.extract(2);
					if (modifyProperty == 0) {
						modifyFloor = buf.readByte();
					} else {
						modifyLabel = buf.readUTF8String();
					}
				}
			}
		}

		public static class Handler implements IMessageHandler<ElevatorServerPacket, IMessage> {
			@Override
			public IMessage onMessage(final ElevatorServerPacket message, MessageContext ctx) {
				final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
				LeafiaPassiveServer.queueFunction(new Runnable() {
					@Override
					public void run() {
						if (player == null || player.worldObj == null) return;
						Entity raw = player.worldObj.getEntityByID(message.entityId);
						if (!(raw instanceof ElevatorEntity)) return;
						ElevatorEntity ev = (ElevatorEntity) raw;
						if (message.packetType == TYPE_BUTTON_INTERACT) {
							ev.onButtonServer(message.buttonId, player);
						} else if (message.packetType == TYPE_SYNC_REQUEST) {
							sendFullSyncToPlayer(ev, player);
						} else if (message.packetType == TYPE_BUTTON_MODIFY) {
							handleModify(ev, message);
						}
					}
				});
				return null;
			}

			private static void handleModify(ElevatorEntity ev, ElevatorServerPacket msg) {
				switch (msg.modifyMode) {
					case 0:
						if (msg.modifyTarget >= 0 && msg.modifyTarget < ev.buttons.size()) {
							ev.buttons.get(msg.modifyTarget).x = msg.modifyX;
							ev.buttons.get(msg.modifyTarget).y = msg.modifyY;
							sendToDimensionOrAll(ElevatorClientPacket.buttonSync(ev), ev);
						}
						break;
					case 1:
						switch (msg.modifyButtonType) {
							case 0:
								ev.buttons.add(new FloorButton(ev, 1, "1", 0, 3));
								break;
							case 1:
								ev.buttons.add(new FireButton(ev, 0, 3));
								break;
							case 2:
								ev.buttons.add(new OpenButton(ev, 0, 3));
								break;
							case 3:
								ev.buttons.add(new CloseButton(ev, 0, 3));
								break;
							case 4:
								ev.buttons.add(new BellButton(ev, 0, 3));
								break;
							default:
								break;
						}
						sendToDimensionOrAll(ElevatorClientPacket.buttonSync(ev), ev);
						break;
					case 2:
						if (msg.modifyTarget >= 0 && msg.modifyTarget < ev.buttons.size()) {
							ev.buttons.remove(msg.modifyTarget);
							sendToDimensionOrAll(ElevatorClientPacket.buttonSync(ev), ev);
						}
						break;
					case 3:
						if (msg.modifyTarget >= 0 && msg.modifyTarget < ev.buttons.size()) {
							ElevatorButton btn = ev.buttons.get(msg.modifyTarget);
							if (btn instanceof FloorButton) {
								FloorButton fb = (FloorButton) btn;
								switch (msg.modifyProperty) {
									case 0:
										fb.floor = msg.modifyFloor;
										fb.id = "floor" + msg.modifyFloor;
										break;
									case 1: {
										String s = msg.modifyLabel != null ? msg.modifyLabel : "";
										if (s.isEmpty() || s.equals(Integer.toString(fb.floor))) {
											ev.specialDisplayFloors.remove(fb.floor);
										} else {
											ev.specialDisplayFloors.put(fb.floor, s);
										}
										sendToDimensionOrAll(ElevatorClientPacket.specialFloorsSync(ev), ev);
										break;
									}
									case 2:
										fb.label = msg.modifyLabel != null ? msg.modifyLabel : "";
										break;
									default:
										break;
								}
								sendToDimensionOrAll(ElevatorClientPacket.buttonSync(ev), ev);
							}
						}
						break;
					default:
						break;
				}
			}
		}
	}

	/** Packet ID 28 (Side.CLIENT): Elevator Radio UI sync from server. */
	public static class EvRadioClientPacket extends RecordablePacket {
		public int upOrdinal = -1;
		public int downOrdinal = -1;
		public int idleOrdinal = -1;

		public EvRadioClientPacket() {
		}

		public EvRadioClientPacket(int upOrdinal, int downOrdinal, int idleOrdinal) {
			this.upOrdinal = upOrdinal;
			this.downOrdinal = downOrdinal;
			this.idleOrdinal = idleOrdinal;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeByte(upOrdinal);
			buf.writeByte(downOrdinal);
			buf.writeByte(idleOrdinal);
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			upOrdinal = buf.readByte();
			downOrdinal = buf.readByte();
			idleOrdinal = buf.readByte();
		}

		public static class Handler implements IMessageHandler<EvRadioClientPacket, IMessage> {
			@Override
			public IMessage onMessage(final EvRadioClientPacket message, MessageContext ctx) {
				CursedAddon.proxy.queueClientTask(new Runnable() {
					@Override
					public void run() {
						if (clientHooks != null) {
							clientHooks.handleRadioSync(message.upOrdinal, message.downOrdinal, message.idleOrdinal);
						}
					}
				});
				return null;
			}
		}
	}

	/** Packet ID 29 (Side.SERVER): Elevator Radio sync request / save to held item NBT. */
	public static class EvRadioServerPacket extends RecordablePacket {
		public boolean isSave;
		public int upOrdinal = -1;
		public int downOrdinal = -1;
		public int idleOrdinal = -1;

		public EvRadioServerPacket() {
		}

		public static EvRadioServerPacket requestSync() {
			EvRadioServerPacket pkt = new EvRadioServerPacket();
			pkt.isSave = false;
			return pkt;
		}

		public static EvRadioServerPacket save(int upOrdinal, int downOrdinal, int idleOrdinal) {
			EvRadioServerPacket pkt = new EvRadioServerPacket();
			pkt.isSave = true;
			pkt.upOrdinal = upOrdinal;
			pkt.downOrdinal = downOrdinal;
			pkt.idleOrdinal = idleOrdinal;
			return pkt;
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeBoolean(isSave);
			if (isSave) {
				buf.writeByte(upOrdinal);
				buf.writeByte(downOrdinal);
				buf.writeByte(idleOrdinal);
			}
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			isSave = buf.readBoolean();
			if (isSave) {
				upOrdinal = buf.readByte();
				downOrdinal = buf.readByte();
				idleOrdinal = buf.readByte();
			}
		}

		public static class Handler implements IMessageHandler<EvRadioServerPacket, IMessage> {
			@Override
			public IMessage onMessage(final EvRadioServerPacket message, MessageContext ctx) {
				final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
				LeafiaPassiveServer.queueFunction(new Runnable() {
					@Override
					public void run() {
						if (player == null) return;
						ItemStack stack = player.getHeldItem();
						if (stack == null || stack.getItem() != Wave3ElevatorRegistrar.ev_radio) return;
						if (!message.isSave) {
							NBTTagCompound compound = stack.getTagCompound();
							int up = -1;
							int down = -1;
							int idle = -1;
							if (compound != null) {
								if (compound.hasKey("up")) {
									try {
										up = ElevatorMusic.valueOf(compound.getString("up")).ordinal();
									} catch (IllegalArgumentException ignored) {
									}
								}
								if (compound.hasKey("down")) {
									try {
										down = ElevatorMusic.valueOf(compound.getString("down")).ordinal();
									} catch (IllegalArgumentException ignored) {
									}
								}
								if (compound.hasKey("idle")) {
									try {
										idle = ElevatorMusic.valueOf(compound.getString("idle")).ordinal();
									} catch (IllegalArgumentException ignored) {
									}
								}
							}
							sendToClient(new EvRadioClientPacket(up, down, idle), player);
						} else {
							NBTTagCompound compound = new NBTTagCompound();
							if (message.upOrdinal >= 0) {
								compound.setString("up", EnumUtil.grabEnumSafely(ElevatorMusic.class, message.upOrdinal).name());
							}
							if (message.downOrdinal >= 0) {
								compound.setString("down", EnumUtil.grabEnumSafely(ElevatorMusic.class, message.downOrdinal).name());
							}
							if (message.idleOrdinal >= 0) {
								compound.setString("idle", EnumUtil.grabEnumSafely(ElevatorMusic.class, message.idleOrdinal).name());
							}
							stack.setTagCompound(compound);
							player.inventoryContainer.detectAndSendChanges();
						}
					}
				});
				return null;
			}
		}
	}
}
