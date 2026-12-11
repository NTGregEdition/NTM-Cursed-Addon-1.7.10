package com.ntmcursed.net;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.client.fx.CursedFxClient;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.llib.exceptions.messages.TextWarningLeafia;
import com.ntmcursed.llib.technical.LeafiaEase;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandException;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class ShakecamPacket extends RecordablePacket {

	private static final Set<String> VALID_PRESETS = new HashSet<>(Arrays.asList(
		"RUPTURE", "EXPLOSION", "QUAKE", "PWR_NEAR", "PWR_FAR"
	));
	private static volatile Consumer<ShakecamPacket> clientMessageConsumer = null;

	public String[] params;
	public BlockPos pos = null;

	public ShakecamPacket() {
		this.params = new String[0];
	}

	public ShakecamPacket(String[] args) {
		this.params = args != null ? args : new String[0];
	}

	public ShakecamPacket setPos(BlockPos pos) {
		this.pos = pos;
		return this;
	}

	@Override
	public void fromBits(LeafiaBuf buf) {
		int len = buf.readUnsignedByte();
		params = new String[len];
		for (int i = 0; i < len; i++) {
			params[i] = buf.readUTF8String();
		}
		if (buf.readableBits() >= 32 * 3) {
			pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
		}
	}

	@Override
	public void toBits(LeafiaBuf buf) {
		int len = params == null ? 0 : params.length;
		buf.writeByte(len);
		for (int i = 0; i < len; i++) {
			buf.writeUTF8String(params[i]);
		}
		if (pos != null) {
			buf.writeInt(pos.getX());
			buf.writeInt(pos.getY());
			buf.writeInt(pos.getZ());
		}
	}

	@SideOnly(Side.CLIENT)
	private static final class ClientHandler {
		static {
			clientMessageConsumer = new Consumer<ShakecamPacket>() {
				@Override
				public void accept(ShakecamPacket packet) {
					handle(packet);
				}
			};
		}

		private static final String[] NUMERICS = {
			"range", "intensity", "curve", "speed", "duration",
			"blurDulling", "blurExponent", "bloomDulling", "bloomExponent"
		};

		static void handle(ShakecamPacket message) {
			Minecraft mc = Minecraft.getMinecraft();
			EntityPlayer player = mc.thePlayer;
			String[] rawParams = message.params == null ? new String[0] : message.params;

			boolean hasRange = false;
			for (String raw : rawParams) {
				if (raw == null) continue;
				String arg = raw;
				if (arg.startsWith("type=")) {
					String type = arg.substring(5);
					if (!"simple".equals(type) && !"smooth".equals(type)) {
						if (player != null) {
							player.addChatMessage(new TextWarningLeafia("Invalid type: " + type));
						}
						return;
					}
					continue;
				}
				if (arg.startsWith("ease=")) {
					String easeArg = arg.substring(5);
					if (!"none".equals(easeArg)) {
						try {
							LeafiaEase.parseEase(easeArg);
						} catch (CommandException e) {
							if (player != null) {
								player.addChatMessage(new TextWarningLeafia(e.getMessage()));
							}
						}
					}
					continue;
				}
				if (arg.startsWith("preset=")) {
					String presetName = arg.substring(7);
					if (!VALID_PRESETS.contains(presetName) && player != null) {
						player.addChatMessage(new TextWarningLeafia("Unknown preset: " + presetName));
					}
					continue;
				}
				for (String key : NUMERICS) {
					if (arg.startsWith(key)) {
						if ("range".equals(key)) {
							hasRange = true;
						}
						String rest = arg.substring(key.length());
						if (rest.length() >= 2) {
							char op = rest.charAt(0);
							String numStr = rest.substring(1);
							if (op != '=' && op != '+' && op != '-' && op != '*' && op != '/') {
								if (player != null) {
									player.addChatMessage(new TextWarningLeafia("Invalid operator: " + op));
								}
							} else {
								try {
									Double.parseDouble(numStr);
								} catch (NumberFormatException e) {
									if (player != null) {
										player.addChatMessage(new TextWarningLeafia("Invalid number: " + numStr));
									}
								}
							}
						} else if (player != null) {
							player.addChatMessage(new TextWarningLeafia("Malformed numeric parameter!"));
						}
						break;
					}
				}
			}

			double x = 0.0D;
			double y = 0.0D;
			double z = 0.0D;
			String[] forwardArgs = rawParams;
			if (message.pos != null) {
				x = message.pos.getX() + 0.5D;
				y = message.pos.getY() + 0.5D;
				z = message.pos.getZ() + 0.5D;
			} else {
				if (player != null) {
					x = player.posX;
					y = player.boundingBox.minY;
					z = player.posZ;
				}
				if (!hasRange) {
					forwardArgs = new String[rawParams.length + 1];
					forwardArgs[0] = "range=1000000";
					System.arraycopy(rawParams, 0, forwardArgs, 1, rawParams.length);
				}
			}

			FxPacket fx = new FxPacket(FxPacket.SHAKE, x, y, z);
			fx.args = forwardArgs;
			CursedFxClient.enqueue(fx);
		}
	}

	public static class Handler implements IMessageHandler<ShakecamPacket, IMessage> {
		@Override
		public IMessage onMessage(final ShakecamPacket message, MessageContext ctx) {
			if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) return null;
			Consumer<ShakecamPacket> consumer = clientMessageConsumer;
			if (consumer == null) {
				try {
					Class.forName(ShakecamPacket.class.getName() + "$ClientHandler");
					consumer = clientMessageConsumer;
				} catch (ClassNotFoundException ignored) {
					return null;
				}
			}
			if (consumer == null) return null;
			final Consumer<ShakecamPacket> activeConsumer = consumer;
			CursedAddon.proxy.queueClientTask(new Runnable() {
				@Override
				public void run() {
					activeConsumer.accept(message);
				}
			});
			return null;
		}
	}
}
