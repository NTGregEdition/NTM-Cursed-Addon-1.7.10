package com.ntmcursed.mixin.early;
import com.ntmcursed.hooks.EarlyMixinHooks;
import com.ntmcursed.interfaces.IMixinEntityItem;

import java.lang.ref.WeakReference;
import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardSystem;
import com.ntmcursed.hazards.types.HazardTypeContainmentBase;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;

@Mixin(EntityItem.class)
public abstract class MixinEntityItem implements IMixinEntityItem {

	@Unique
	private WeakReference<EntityPlayer> leafia$droppedByRef;

	@Unique
	private UUID leafia$dropperUuid;

	@Unique
	private String leafia$dropper;

	@Unique
	private boolean leafia$addonWasPickedUp;

	@Override
	public EntityPlayer leafia$getDroppedBy() {
		EntityPlayer player = leafia$droppedByRef != null ? leafia$droppedByRef.get() : null;
		if (player != null) {
			return player;
		}
		EntityItem self = (EntityItem) (Object) this;
		if (self.worldObj != null) {
			if (leafia$dropperUuid != null) {
				player = self.worldObj.func_152378_a(leafia$dropperUuid);
				if (player != null) {
					leafia$droppedByRef = new WeakReference<EntityPlayer>(player);
					return player;
				}
			}
			if (leafia$dropper != null) {
				player = self.worldObj.getPlayerEntityByName(leafia$dropper);
				if (player != null) {
					leafia$droppedByRef = new WeakReference<EntityPlayer>(player);
					return player;
				}
			}
		}
		return null;
	}

	@Override
	public void leafia$setDroppedBy(EntityPlayer player) {
		if (player == null) {
			this.leafia$droppedByRef = null;
			this.leafia$dropperUuid = null;
			this.leafia$dropper = null;
		} else {
			this.leafia$droppedByRef = new WeakReference<EntityPlayer>(player);
			this.leafia$dropperUuid = player.getUniqueID();
			this.leafia$dropper = player.getCommandSenderName();
		}
	}

	@Override
	public UUID leafia$getDropperUUID() {
		return leafia$dropperUuid;
	}

	@Override
	public void leafia$setDropperUUID(UUID uuid) {
		this.leafia$dropperUuid = uuid;
		this.leafia$droppedByRef = null;
	}

	@Override
	public String leafia$getDropper() {
		return leafia$dropper;
	}

	@Override
	public void leafia$setDropper(String dropper) {
		this.leafia$dropper = dropper;
		this.leafia$droppedByRef = null;
	}

	@Override
	public boolean leafia$getWasPickedUp() {
		return leafia$addonWasPickedUp;
	}

	@Override
	public void leafia$setWasPickedUp(boolean pickedUp) {
		this.leafia$addonWasPickedUp = pickedUp;
	}

	@Inject(
		method = "onCollideWithPlayer(Lnet/minecraft/entity/player/EntityPlayer;)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;onItemPickup(Lnet/minecraft/entity/Entity;I)V")
	)
	private void leafia$onItemPickedUp(EntityPlayer player, CallbackInfo ci) {
		EntityItem self = (EntityItem) (Object) this;
		ItemStack stack = self.getEntityItem();
		if (stack != null && stack.stackSize <= 0) {
			this.leafia$addonWasPickedUp = true;
		}
	}

	@Inject(
		method = "attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItem;setDead()V", shift = At.Shift.AFTER)
	)
	private void leafia$onAttackEntityFrom(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		EntityItem entity = (EntityItem) (Object) this;
		ItemStack stack = entity.getEntityItem();
		if (stack != null) {
			for (HazardEntry entry : HazardSystem.getHazardsFromStack(stack)) {
				if (entry.getType() instanceof HazardTypeContainmentBase) {
					HazardTypeContainmentBase contain = (HazardTypeContainmentBase) entry.getType();
					contain.onDestroyed(
						source,
						entity.worldObj,
						Vec3.createVectorHelper(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ),
						HazardSystem.getHazardLevelFromStack(stack, entry.getType())
					);
				}
			}
		}
		EarlyMixinHooks.onItemDestroyed(entity, source);
	}
}
