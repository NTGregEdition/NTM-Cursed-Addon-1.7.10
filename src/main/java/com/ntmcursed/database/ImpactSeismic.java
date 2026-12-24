package com.ntmcursed.database;

import com.hbm.blocks.IRadResistantBlock;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.misc.StructuralIntegrityHandler;
import com.ntmcursed.net.CursedNet;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class ImpactSeismic {
	public static volatile float seismic = 0.0F;

	public interface CollapseChecker {
		boolean shouldCollapse(World world, int x, int y, int z);
	}

	/** Hook evaluating whether a shaken block should collapse; defaults to StructuralIntegrityHandler simulation. */
	public static CollapseChecker collapseChecker = new CollapseChecker() {
		@Override
		public boolean shouldCollapse(World world, int x, int y, int z) {
			StructuralIntegrityHandler.SimulationData sim = StructuralIntegrityHandler.SERVER.handleBlock(world, x, y, z, true, false, null);
			return sim != null && sim.maxRatio >= 1.0D;
		}
	};

	public static void tryCollapseBlock(World world, int x, int y, int z, Block block) {
		if (world == null || world.isRemote || block == null) return;
		if (collapseChecker == null) return;

		boolean canCollapse = true;
		if (block instanceof IRadResistantBlock) {
			if (((IRadResistantBlock) block).getResistance() > 0) {
				canCollapse = false;
			}
		}
		if (!canCollapse) return;

		boolean airBelow = y > 0 && world.isAirBlock(x, y - 1, z);
		if (world.rand.nextInt(100) == 0 && (airBelow || !block.isOpaqueCube() || !block.renderAsNormalBlock())) {
			if (!collapseChecker.shouldCollapse(world, x, y, z)) return;

			if (!block.renderAsNormalBlock() || !block.isOpaqueCube()) {
				world.func_147480_a(x, y, z, true);
				return;
			}

			int meta = world.getBlockMetadata(x, y, z);
			int newY = y;
			while (true) {
				int downY = newY - 1;
				if (downY < 0 || !world.blockExists(x, downY, z)) {
					break;
				}
				if (world.isAirBlock(x, downY, z)) {
					newY = downY;
				} else {
					Block downBlock = world.getBlock(x, downY, z);
					if (!downBlock.isOpaqueCube() || !downBlock.renderAsNormalBlock()) {
						world.func_147480_a(x, downY, z, true);
						newY = downY;
					} else {
						break;
					}
				}
			}
			if (newY != y) {
				world.setBlock(x, newY, z, block, meta, 3);
				world.setBlockToAir(x, y, z);
				world.playSoundEffect(x + 0.5D, newY + 0.5D, z + 0.5D, block.stepSound.func_150496_b(), 1.0F, 1.0F);
				TomImpactCollapsePacket packet = new TomImpactCollapsePacket();
				packet.x = x;
				packet.y0 = y;
				packet.y1 = newY;
				packet.z = z;
				CursedNet.wrapper.sendToAllAround(
					packet,
					new TargetPoint(world.provider.dimensionId, x + 0.5D, y + 0.5D, z + 0.5D, 128.0D)
				);
			}
		}
	}

	public static class TomImpactCollapsePacket extends RecordablePacket {
		private static volatile Consumer<TomImpactCollapsePacket> clientHandler = null;

		public int x;
		public int y0;
		public int y1;
		public int z;

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeInt(x);
			buf.writeInt(y0);
			buf.writeInt(y1);
			buf.writeInt(z);
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			x = buf.readInt();
			y0 = buf.readInt();
			y1 = buf.readInt();
			z = buf.readInt();
		}

		@SideOnly(Side.CLIENT)
		private static final class ClientHandler {
			static {
				clientHandler = new Consumer<TomImpactCollapsePacket>() {
					@Override
					public void accept(TomImpactCollapsePacket msg) {
						handle(msg);
					}
				};
			}

			static void handle(TomImpactCollapsePacket msg) {
				Minecraft mc = Minecraft.getMinecraft();
				World world = mc.theWorld;
				if (world == null) return;
				Block block = world.getBlock(msg.x, msg.y1, msg.z);
				int meta = world.getBlockMetadata(msg.x, msg.y1, msg.z);
				if (world.isAirBlock(msg.x, msg.y1, msg.z) && !world.isAirBlock(msg.x, msg.y0, msg.z)) {
					block = world.getBlock(msg.x, msg.y0, msg.z);
					meta = world.getBlockMetadata(msg.x, msg.y0, msg.z);
				}
				int blockId = Block.getIdFromBlock(block);
				String particleName = "blockcrack_" + blockId + "_" + meta;
				int steps = Math.min(32, Math.max(0, msg.y0 - msg.y1));
				for (int i = 1; i <= steps; i++) {
					for (int j2 = 0; j2 < 3; ++j2) {
						for (int k2 = 0; k2 < 3; ++k2) {
							for (int l2 = 0; l2 < 3; ++l2) {
								double d0 = ((double) j2 + 0.5D) / 3.0D;
								double d1 = ((double) k2 + 0.5D) / 3.0D;
								double d2 = ((double) l2 + 0.5D) / 3.0D;
								world.spawnParticle(
									particleName,
									msg.x + d0,
									msg.y1 + i + d1,
									msg.z + d2,
									(d0 - 0.5D) / i,
									d1 - 0.75D,
									(d2 - 0.5D) / i
								);
							}
						}
					}
				}
			}
		}

		public static class Handler implements IMessageHandler<TomImpactCollapsePacket, IMessage> {
			@Override
			public IMessage onMessage(final TomImpactCollapsePacket message, MessageContext ctx) {
				if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) return null;
				Consumer<TomImpactCollapsePacket> consumer = clientHandler;
				if (consumer == null) {
					try {
						Class.forName(TomImpactCollapsePacket.class.getName() + "$ClientHandler");
						consumer = clientHandler;
					} catch (ClassNotFoundException ignored) {
						return null;
					}
				}
				if (consumer == null) return null;
				final Consumer<TomImpactCollapsePacket> active = consumer;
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
