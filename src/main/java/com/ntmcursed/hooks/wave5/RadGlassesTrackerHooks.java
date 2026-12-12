package com.ntmcursed.hooks.wave5;

import com.hbm.util.ArmorUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.dev.LeafiaDebug.Tracker.Action;
import com.ntmcursed.dev.LeafiaDebug.Tracker.LeafiaTrackerPacket;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.init.Wave4GearRegistrar;
import com.ntmcursed.llib.technical.FifthString;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.util.function.Consumer;

/**
 * Common helper for broadcasting chunk radiation tracker highlights to {@code radglasses} wearers.
 */
public final class RadGlassesTrackerHooks {

	private RadGlassesTrackerHooks() {
	}

	public static void onChunkRadiationIncrement(World world, int x, int y, int z, float amount) {
		if (world == null || world.isRemote || Wave4GearRegistrar.radglasses == null) {
			return;
		}
		LeafiaTrackerPacket packet = null;
		final BlockPos radPos = new BlockPos(x, y, z);
		final String label = String.format("+%01.1fRAD", amount);
		for (int i = 0; i < world.playerEntities.size(); i++) {
			Object raw = world.playerEntities.get(i);
			if (!(raw instanceof EntityPlayer)) {
				continue;
			}
			EntityPlayer plr = (EntityPlayer) raw;
			if (!ArmorUtil.checkArmorPiece(plr, Wave4GearRegistrar.radglasses, 3)) {
				continue;
			}
			double dx = plr.posX - (x + 0.5D);
			double dy = (plr.posY + plr.getEyeHeight()) - (y + 0.5D);
			double dz = plr.posZ - (z + 0.5D);
			if (dx * dx + dy * dy + dz * dz < 256.0D * 256.0D) {
				if (packet == null) {
					packet = new LeafiaTrackerPacket();
					packet.mode = Action.SHOW_BOX;
					packet.writer = new Consumer<LeafiaBuf>() {
						@Override
						public void accept(LeafiaBuf buf) {
							buf.writeFloat(10.0F);
							buf.writeInt(0xAAFF11);
							buf.writeByte((byte) 1);
							buf.writeFifthString(new FifthString(label));
							buf.writePos(radPos);
						}
					};
				}
				LeafiaCustomPacket.__start(packet).__sendToClient(plr);
			}
		}
	}
}
