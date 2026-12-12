package com.ntmcursed.mixin.wave4.client;

import com.hbm.particle.ParticleCoolingTower;
import com.ntmcursed.hooks.wave4.Wave4ClientHooks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SideOnly(Side.CLIENT)
@Mixin(value = ParticleCoolingTower.class, remap = false)
public abstract class MixinParticleCoolingTower extends EntityFX {

	@Shadow
	private boolean windDir;

	protected MixinParticleCoolingTower(World world, double x, double y, double z) {
		super(world, x, y, z);
	}

	@Redirect(
		method = {"onUpdate", "func_70071_h_"},
		at = @At(
			value = "FIELD",
			target = "Lcom/hbm/particle/ParticleCoolingTower;windDir:Z",
			opcode = Opcodes.GETFIELD,
			remap = false
		),
		require = 1
	)
	private boolean leafia$applyDynamicWind(ParticleCoolingTower instance) {
		if (this.windDir) {
			Wave4ClientHooks.applyCoolingTowerWind(instance);
		}
		return false;
	}
}
