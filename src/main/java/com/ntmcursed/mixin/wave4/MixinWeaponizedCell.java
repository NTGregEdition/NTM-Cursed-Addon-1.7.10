package com.ntmcursed.mixin.wave4;

import com.hbm.items.weapon.WeaponizedCell;
import com.ntmcursed.interfaces.bombs.IMixinEntityCloudFleija;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = WeaponizedCell.class, remap = false)
public class MixinWeaponizedCell {

	@Redirect(
		method = "onEntityItemUpdate",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z",
			ordinal = 1,
			remap = true
		),
		remap = false,
		require = 1
	)
	private boolean leafia$markAntischrabCloud(World world, Entity entity) {
		if (entity instanceof IMixinEntityCloudFleija) {
			((IMixinEntityCloudFleija) entity).setAntischrab();
		}
		return world.spawnEntityInWorld(entity);
	}
}
