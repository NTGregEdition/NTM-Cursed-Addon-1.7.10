package com.ntmcursed.interfaces.wave4;

import com.hbm.items.ModItems;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacketEncoder;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public interface IMixinItemLaserDetonator {

	class RequestLaserPointPacket implements LeafiaCustomPacketEncoder {
		@Override
		public void encode(LeafiaBuf buf) {
		}

		@Override
		@Nullable
		public Consumer<MessageContext> decode(LeafiaBuf buf) {
			return new Consumer<MessageContext>() {
				@Override
				public void accept(final MessageContext ctx) {
					LeafiaPassiveServer.queueFunction(new Runnable() {
						@Override
						public void run() {
							EntityPlayer player = ctx.getServerHandler().playerEntity;
							if (player != null && ModItems.detonator_laser instanceof IMixinItemLaserDetonator) {
								((IMixinItemLaserDetonator) ModItems.detonator_laser).leafia$doDetonate(player.worldObj, player, false);
							}
						}
					});
				}
			};
		}
	}

	void leafia$doDetonate(World world, EntityPlayer player, boolean detonate);
}
