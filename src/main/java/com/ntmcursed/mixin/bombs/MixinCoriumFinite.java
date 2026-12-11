package com.ntmcursed.mixin.bombs;

import com.hbm.blocks.fluid.CoriumFinite;
import com.hbm.blocks.fluid.GenericFiniteFluid;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.ntmcursed.hooks.bombs.CoriumHooks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(value = CoriumFinite.class, remap = false)
public class MixinCoriumFinite extends GenericFiniteFluid {
	public MixinCoriumFinite(Fluid fluid, Material material, String still, String flowing) {
		super(fluid, material, still, flowing);
	}

	@Inject(method = "canDisplace", at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onCanDisplace(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (this.rand.nextInt(3) == 0) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = {"onEntityCollidedWithBlock", "func_149670_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
		if (entity instanceof EntityPlayer && ((EntityPlayer) entity).capabilities.isCreativeMode) {
			ci.cancel();
			return;
		}
		entity.setInWeb();
		entity.setFire(3);
		entity.attackEntityFrom(DamageSource.lava, 3.0F);
		if (entity instanceof EntityLivingBase) {
			ContaminationUtil.contaminate((EntityLivingBase) entity, HazardType.RADIATION, ContaminationType.CREATIVE, 500.0F);
		}
		ci.cancel();
	}

	@Inject(method = {"updateTick", "func_149674_a"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void leafia$onUpdateTick(World world, int x, int y, int z, Random rand, CallbackInfo ci) {
		try {
			super.updateTick(world, x, y, z, rand);
		} catch (ClassCastException e) {
			if (!world.isRemote) {
				world.setBlockToAir(x, y, z);
			}
		}
		CoriumHooks.onUpdateTick(this, world, x, y, z, rand);
		ci.cancel();
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		super.onBlockAdded(world, x, y, z);
		CoriumHooks.checkForMixing(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		super.onNeighborBlockChange(world, x, y, z, neighbor);
		CoriumHooks.checkForMixing(world, x, y, z);
	}
}
