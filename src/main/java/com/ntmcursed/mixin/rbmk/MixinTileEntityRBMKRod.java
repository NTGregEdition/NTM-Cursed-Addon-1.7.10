package com.ntmcursed.mixin.rbmk;

import com.hbm.entity.projectile.EntityRBMKDebris.DebrisType;
import com.hbm.items.machine.ItemRBMKRod;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKSlottedBase;
import com.ntmcursed.interfaces.rbmk.IMixinTileEntityRBMKBase;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityRBMKRod.class, remap = false)
public abstract class MixinTileEntityRBMKRod extends TileEntityRBMKSlottedBase {

	@Shadow public boolean hasRod;

	protected MixinTileEntityRBMKRod(int slots) {
		super(slots);
	}

	@Redirect(
		method = {"updateEntity", "func_145845_h"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/tileentity/machine/rbmk/TileEntityRBMKRod;maxHeat()D",
			remap = false
		),
		require = 1,
		remap = false
	)
	private double leafia$onGetMaxHeat(TileEntityRBMKRod instance) {
		if (((IMixinTileEntityRBMKBase) this).leafia$getDamage() > IMixinTileEntityRBMKBase.maxDamage) {
			return -100.0D;
		}
		if (RBMKDials.getMeltdownsDisabled(worldObj)) {
			return maxHeat();
		}
		return Double.POSITIVE_INFINITY;
	}

	@Redirect(
		method = {"updateEntity", "func_145845_h"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/tileentity/machine/rbmk/TileEntityRBMKRod;meltdown()V",
			remap = false
		),
		require = 1,
		remap = false
	)
	private void leafia$onMeltdown(TileEntityRBMKRod instance) {
		// Suppress instant rod meltdown so RBMK damage accumulator governs failure
	}

	@Redirect(
		method = "serialize",
		at = @At(
			value = "FIELD",
			target = "Lcom/hbm/tileentity/machine/rbmk/TileEntityRBMKRod;hasRod:Z",
			opcode = Opcodes.GETFIELD,
			remap = false
		),
		require = 1,
		remap = false
	)
	private boolean leafia$onSerialize(TileEntityRBMKRod instance) {
		if (instance.slots == null || instance.slots.length == 0 || instance.slots[0] == null
			|| !(instance.slots[0].getItem() instanceof ItemRBMKRod)) {
			return false;
		}
		return hasRod;
	}

	@Inject(method = "onMelt", at = @At("HEAD"), require = 1, remap = false)
	private void leafia$onOnMelt(int reduce, CallbackInfo ci) {
		if (this.isModerated()) {
			int count = 2 + worldObj.rand.nextInt(2);
			for (int i = 0; i < count; i++) {
				spawnDebris(DebrisType.GRAPHITE);
			}
		}
	}
}
