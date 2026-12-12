package com.ntmcursed.contents.gear;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.gear.advisor.AdvisorItem;
import com.ntmcursed.contents.gear.advisor.AdvisorItem.AdvisorSignalType;
import com.ntmcursed.contents.gear.utility.fuzzy.FuzzyIdentifierItem;
import com.ntmcursed.contents.gear.wands.ItemWandLoading;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.llib.technical.FifthString;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom packets for Wave 4B gear using strictly reserved CursedNet IDs 42 and 43.
 */
public final class Wave4GearPackets {
	public static final int PACKET_ID_SERVER = 42;
	public static final int PACKET_ID_CLIENT = 43;

	public static volatile ClientBridge clientBridge = null;

	public interface ClientBridge {
		void onAdvisorSync(List<String> warnings);
		void onAdvisorWarning(int warningId);
		void onFuzzyResponse(int fluidId);
		void onSavingWandRemove();
		void onSavingWandSave(boolean hasBounds, BlockPos min, BlockPos max);
		void onSavingWandProduct(String name, byte[] data);
	}

	private static boolean registered = false;

	private Wave4GearPackets() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		CursedNet.wrapper.registerMessage(Wave4GearServerPacket.Handler.class, Wave4GearServerPacket.class, PACKET_ID_SERVER, Side.SERVER);
		CursedNet.wrapper.registerMessage(Wave4GearClientPacket.Handler.class, Wave4GearClientPacket.class, PACKET_ID_CLIENT, Side.CLIENT);
	}

	public static void sendToClient(IMessage msg, EntityPlayer player) {
		if (player instanceof EntityPlayerMP) {
			CursedNet.wrapper.sendTo(msg, (EntityPlayerMP) player);
		}
	}

	public static void sendAdvisorActionToServer(AdvisorSignalType signal, String warningKey, int dismissIndex) {
		Wave4GearServerPacket pkt = new Wave4GearServerPacket();
		pkt.kind = Wave4GearServerPacket.KIND_ADVISOR;
		pkt.advisorSignal = signal.id;
		pkt.warningKey = warningKey == null ? "" : warningKey;
		pkt.dismissIndex = dismissIndex;
		CursedNet.wrapper.sendToServer(pkt);
	}

	public static void sendFuzzySetToServer(String fluidName) {
		Wave4GearServerPacket pkt = new Wave4GearServerPacket();
		pkt.kind = Wave4GearServerPacket.KIND_FUZZY;
		pkt.fluidName = fluidName == null ? Fluids.NONE.getName() : fluidName;
		CursedNet.wrapper.sendToServer(pkt);
	}

	public static void sendWandLoadSetToServer(int index, String name) {
		Wave4GearServerPacket pkt = new Wave4GearServerPacket();
		pkt.kind = Wave4GearServerPacket.KIND_WAND_LOAD;
		pkt.wandIndex = index;
		pkt.wandName = name;
		CursedNet.wrapper.sendToServer(pkt);
	}

	public static void sendAdvisorSync(EntityPlayer player, List<String> warnings) {
		Wave4GearClientPacket pkt = new Wave4GearClientPacket();
		pkt.kind = Wave4GearClientPacket.KIND_ADVISOR_SYNC;
		pkt.warnings = new ArrayList<String>(warnings);
		sendToClient(pkt, player);
	}

	public static void sendAdvisorWarning(EntityPlayer player, int warningId) {
		Wave4GearClientPacket pkt = new Wave4GearClientPacket();
		pkt.kind = Wave4GearClientPacket.KIND_ADVISOR_WARN;
		pkt.intArg = warningId;
		sendToClient(pkt, player);
	}

	public static void sendFuzzyResponse(EntityPlayer player, FluidType fluid) {
		Wave4GearClientPacket pkt = new Wave4GearClientPacket();
		pkt.kind = Wave4GearClientPacket.KIND_FUZZY_RESP;
		pkt.intArg = fluid != null ? fluid.getID() : Fluids.NONE.getID();
		sendToClient(pkt, player);
	}

	public static void sendSavingWandRemove(EntityPlayer player) {
		Wave4GearClientPacket pkt = new Wave4GearClientPacket();
		pkt.kind = Wave4GearClientPacket.KIND_SAVING_REMOVE;
		sendToClient(pkt, player);
	}

	public static void sendSavingWandSave(EntityPlayer player, BlockPos min, BlockPos max) {
		Wave4GearClientPacket pkt = new Wave4GearClientPacket();
		pkt.kind = Wave4GearClientPacket.KIND_SAVING_SAVE;
		pkt.hasBounds = min != null && max != null;
		pkt.min = min;
		pkt.max = max;
		sendToClient(pkt, player);
	}

	public static void sendSavingWandProduct(EntityPlayer player, String name, byte[] data) {
		Wave4GearClientPacket pkt = new Wave4GearClientPacket();
		pkt.kind = Wave4GearClientPacket.KIND_SAVING_PRODUCT;
		pkt.strArg = name == null ? "" : name;
		pkt.data = data == null ? new byte[0] : data;
		sendToClient(pkt, player);
	}

	public static class Wave4GearServerPacket extends RecordablePacket {
		public static final byte KIND_ADVISOR = 0;
		public static final byte KIND_FUZZY = 1;
		public static final byte KIND_WAND_LOAD = 2;

		byte kind;
		byte advisorSignal;
		String warningKey = "";
		int dismissIndex;
		String fluidName = "";
		int wandIndex;
		String wandName;

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeByte(kind);
			if (kind == KIND_ADVISOR) {
				buf.writeByte(advisorSignal);
				AdvisorSignalType sig = AdvisorSignalType.fromId(advisorSignal);
				if (sig == AdvisorSignalType.WARN) {
					buf.writeFifthString(new FifthString(warningKey != null ? warningKey : ""));
				} else if (sig == AdvisorSignalType.DISMISS) {
					buf.writeInt(dismissIndex);
				}
			} else if (kind == KIND_FUZZY) {
				buf.writeFifthString(new FifthString(fluidName != null ? fluidName : ""));
			} else if (kind == KIND_WAND_LOAD) {
				buf.writeInt(wandIndex);
				if (wandIndex < 0 || wandIndex > ItemWandLoading.MAX_BUILTIN) {
					buf.writeUTF8String(wandName != null ? wandName : "");
				}
			}
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			kind = buf.readByte();
			if (kind == KIND_ADVISOR) {
				advisorSignal = buf.readByte();
				AdvisorSignalType sig = AdvisorSignalType.fromId(advisorSignal);
				if (sig == AdvisorSignalType.WARN) {
					warningKey = buf.readFifthString().toString();
				} else if (sig == AdvisorSignalType.DISMISS) {
					dismissIndex = buf.readInt();
				}
			} else if (kind == KIND_FUZZY) {
				fluidName = buf.readFifthString().toString();
			} else if (kind == KIND_WAND_LOAD) {
				wandIndex = buf.readInt();
				if (wandIndex < 0 || wandIndex > ItemWandLoading.MAX_BUILTIN) {
					wandName = buf.readUTF8String();
				}
			}
		}

		public static class Handler implements IMessageHandler<Wave4GearServerPacket, IMessage> {
			@Override
			public IMessage onMessage(final Wave4GearServerPacket message, final MessageContext ctx) {
				if (ctx.side != Side.SERVER) {
					return null;
				}
				final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
				if (player == null) {
					return null;
				}
				LeafiaPassiveServer.queueFunction(new Runnable() {
					@Override
					public void run() {
						if (message.kind == KIND_ADVISOR) {
							AdvisorItem.handleServerPacket(player, message.advisorSignal, message.warningKey, message.dismissIndex);
						} else if (message.kind == KIND_FUZZY) {
							FuzzyIdentifierItem.handleServerSetFluid(player, message.fluidName);
						} else if (message.kind == KIND_WAND_LOAD) {
							ItemWandLoading.handleServerSelectPacket(player, message.wandIndex, message.wandName);
						}
					}
				});
				return null;
			}
		}
	}

	public static class Wave4GearClientPacket extends RecordablePacket {
		public static final byte KIND_ADVISOR_SYNC = 0;
		public static final byte KIND_ADVISOR_WARN = 1;
		public static final byte KIND_FUZZY_RESP = 2;
		public static final byte KIND_SAVING_REMOVE = 3;
		public static final byte KIND_SAVING_SAVE = 4;
		public static final byte KIND_SAVING_PRODUCT = 5;

		byte kind;
		List<String> warnings = new ArrayList<String>();
		int intArg;
		boolean hasBounds;
		BlockPos min;
		BlockPos max;
		String strArg = "";
		byte[] data = new byte[0];

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeByte(kind);
			if (kind == KIND_ADVISOR_SYNC) {
				buf.writeInt(warnings.size());
				for (String s : warnings) {
					buf.writeFifthString(new FifthString(s != null ? s : ""));
				}
			} else if (kind == KIND_ADVISOR_WARN || kind == KIND_FUZZY_RESP) {
				buf.writeInt(intArg);
			} else if (kind == KIND_SAVING_SAVE) {
				buf.writeBoolean(hasBounds);
				if (hasBounds && min != null && max != null) {
					buf.writeVec3i(min);
					buf.writeVec3i(max);
				}
			} else if (kind == KIND_SAVING_PRODUCT) {
				buf.writeUTF8String(strArg != null ? strArg : "");
				buf.writeInt(data != null ? data.length : 0);
				if (data != null && data.length > 0) {
					buf.writeBytes(data);
				}
			}
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			kind = buf.readByte();
			if (kind == KIND_ADVISOR_SYNC) {
				int len = Math.max(0, buf.readInt());
				warnings = new ArrayList<String>(len);
				for (int i = 0; i < len; i++) {
					warnings.add(buf.readFifthString().toString());
				}
			} else if (kind == KIND_ADVISOR_WARN || kind == KIND_FUZZY_RESP) {
				intArg = buf.readInt();
			} else if (kind == KIND_SAVING_SAVE) {
				hasBounds = buf.readBoolean();
				if (hasBounds) {
					min = buf.readPos();
					max = buf.readPos();
				}
			} else if (kind == KIND_SAVING_PRODUCT) {
				strArg = buf.readUTF8String();
				int len = Math.max(0, buf.readInt());
				data = new byte[len];
				if (len > 0) {
					buf.readBytes(data);
				}
			}
		}

		public static class Handler implements IMessageHandler<Wave4GearClientPacket, IMessage> {
			@Override
			public IMessage onMessage(final Wave4GearClientPacket message, final MessageContext ctx) {
				if (ctx.side != Side.CLIENT) {
					return null;
				}
				CursedAddon.proxy.queueClientTask(new Runnable() {
					@Override
					public void run() {
						ClientBridge bridge = clientBridge;
						if (bridge == null) {
							return;
						}
						switch (message.kind) {
							case KIND_ADVISOR_SYNC:
								bridge.onAdvisorSync(message.warnings);
								break;
							case KIND_ADVISOR_WARN:
								bridge.onAdvisorWarning(message.intArg);
								break;
							case KIND_FUZZY_RESP:
								bridge.onFuzzyResponse(message.intArg);
								break;
							case KIND_SAVING_REMOVE:
								bridge.onSavingWandRemove();
								break;
							case KIND_SAVING_SAVE:
								bridge.onSavingWandSave(message.hasBounds, message.min, message.max);
								break;
							case KIND_SAVING_PRODUCT:
								bridge.onSavingWandProduct(message.strArg, message.data);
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
}
