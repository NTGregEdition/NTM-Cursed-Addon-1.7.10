package com.ntmcursed.mixin.wave4;

import com.hbm.blocks.gas.BlockGasBase;
import com.hbm.blocks.gas.BlockGasRadonDense;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorRegistry.HazardClass;
import com.hbm.util.ArmorUtil;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockGasRadonDense.class, remap = false)
public abstract class MixinBlockGasRadonDense extends BlockGasBase {

	protected MixinBlockGasRadonDense(float r, float g, float b) {
		super(r, g, b);
	}

	@Inject(method = {"onEntityCollidedWithBlock", "func_149670_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
		if (!(entity instanceof EntityLivingBase)) {
			ci.cancel();
			return;
		}
		EntityLivingBase entityLiving = (EntityLivingBase) entity;
		if (ArmorRegistry.hasAllProtection(entityLiving, 3, HazardClass.PARTICLE_FINE)) {
			ArmorUtil.damageGasMaskFilter(entityLiving, 2);
		} else {
			ContaminationUtil.contaminate(entityLiving, HazardType.RADIATION, ContaminationType.RAD_BYPASS, 0.5F);
		}
		ci.cancel();
	}
}
