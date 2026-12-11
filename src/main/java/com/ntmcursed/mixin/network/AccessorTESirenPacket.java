package com.ntmcursed.mixin.network;

import com.hbm.packet.toclient.TESirenPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor exposing coordinates, cassette track index, and active state on {@link TESirenPacket}.
 */
@Mixin(value = TESirenPacket.class, remap = false)
public interface AccessorTESirenPacket {

	@Accessor("x")
	int ntmcursed$getX();

	@Accessor("y")
	int ntmcursed$getY();

	@Accessor("z")
	int ntmcursed$getZ();

	@Accessor("id")
	int ntmcursed$getId();

	@Accessor("active")
	boolean ntmcursed$isActive();
}
