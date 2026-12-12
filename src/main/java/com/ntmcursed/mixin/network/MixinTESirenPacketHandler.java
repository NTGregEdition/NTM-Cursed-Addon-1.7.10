package com.ntmcursed.mixin.network;

import com.hbm.items.machine.ItemCassette.SoundType;
import com.hbm.items.machine.ItemCassette.TrackType;
import com.hbm.packet.toclient.TESirenPacket;
import com.ntmcursed.interfaces.network.ISirenSoundAccess;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Routes incoming {@link TESirenPacket} (such as Control Panel siren triggers) through Leafia's custom attenuation audio wrapper.
 */
@SideOnly(Side.CLIENT)
@Mixin(value = TESirenPacket.Handler.class, remap = false)
public class MixinTESirenPacketHandler {

	@Inject(
		method = "onMessage(Lcom/hbm/packet/toclient/TESirenPacket;Lcpw/mods/fml/common/network/simpleimpl/MessageContext;)Lcpw/mods/fml/common/network/simpleimpl/IMessage;",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void ntmcursed$onMessage(TESirenPacket message, MessageContext ctx, CallbackInfoReturnable<IMessage> cir) {
		if (Minecraft.getMinecraft().theWorld == null || message == null) {
			return;
		}
		AccessorTESirenPacket acc = (AccessorTESirenPacket) (Object) message;
		TileEntity te = Minecraft.getMinecraft().theWorld.getTileEntity(acc.ntmcursed$getX(), acc.ntmcursed$getY(), acc.ntmcursed$getZ());
		if (te instanceof ISirenSoundAccess) {
			int id = acc.ntmcursed$getId();
			TrackType track = TrackType.getEnum(id);
			boolean looped = track != null && track.getType() == SoundType.LOOP;
			((ISirenSoundAccess) te).ntmcursed$handleSirenPacket(id, looped, acc.ntmcursed$isActive());
			cir.setReturnValue(null);
		}
	}
}
