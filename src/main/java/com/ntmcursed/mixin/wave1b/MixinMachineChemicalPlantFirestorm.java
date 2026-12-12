package com.ntmcursed.mixin.wave1b;

import com.hbm.blocks.machine.MachineChemicalPlant;
import com.ntmcursed.dev.firestorm.IFirestormBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MachineChemicalPlant.class, remap = false)
public class MixinMachineChemicalPlantFirestorm implements IFirestormBlock {
	@Inject(method = {"onBlockActivated", "func_149727_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if (isDestroyed(world, x, y, z)) {
			cir.setReturnValue(false);
		}
	}
}
