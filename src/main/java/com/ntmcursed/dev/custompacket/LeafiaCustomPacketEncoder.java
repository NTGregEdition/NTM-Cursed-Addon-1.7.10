package com.ntmcursed.dev.custompacket;

import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public interface LeafiaCustomPacketEncoder {
	void encode(LeafiaBuf buf);

	@Nullable
	Consumer<MessageContext> decode(LeafiaBuf buf);
}
