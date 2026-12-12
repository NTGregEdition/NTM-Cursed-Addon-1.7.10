package com.ntmcursed.mixin.wave1b;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Liquid;
import com.hbm.module.machine.ModuleMachineChemplant;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.machine.TileEntityMachineChemicalPlant;
import com.hbm.util.ParticleUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.firestorm.IFirestormTE;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Random;

@Mixin(value = TileEntityMachineChemicalPlant.class, remap = false)
public abstract class MixinTileEntityMachineChemicalPlantFirestorm extends TileEntityMachineBase implements IFirestormTE {
	@Shadow
	public abstract FluidTank[] getAllTanks();

	@Unique
	private boolean leafia$onFire = false;

	@Unique
	private boolean leafia$destroyed = false;

	public MixinTileEntityMachineChemicalPlantFirestorm(int scount) {
		super(scount);
	}

	@Override
	public void catchFire() {
		for (FluidTank tank : getAllTanks()) {
			if (tank.getTankType().hasTrait(FT_Flammable.class) || tank.getTankType().hasTrait(FT_Combustible.class)) {
				if (tank.getFill() > 0) {
					int chance = 200;
					if (tank.getTankType().hasTrait(FT_Gaseous.class)) {
						chance = 15;
					}
					boolean willSetOnFire = tank.getTankType().hasTrait(FT_Liquid.class);
					if (worldObj.rand.nextInt(Math.max(1, chance / 5)) == 0) {
						leafia$destroyed = true;
						for (FluidTank tank2 : getAllTanks()) {
							tank2.setFill(0);
						}
						leafia$onFire = willSetOnFire;
						worldObj.createExplosion(null, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, 5.0F, false);
						break;
					}
				}
			}
		}
	}

	@Override
	public boolean isDestroyed() {
		return leafia$destroyed;
	}

	@Inject(method = "serialize", at = @At(value = "TAIL"), require = 1)
	private void leafia$onSerialize(ByteBuf buf, CallbackInfo ci) {
		buf.writeBoolean(leafia$onFire);
		buf.writeBoolean(leafia$destroyed);
	}

	@Inject(method = "deserialize", at = @At(value = "TAIL"), require = 1)
	private void leafia$onDeserialize(ByteBuf buf, CallbackInfo ci) {
		leafia$onFire = buf.readBoolean();
		leafia$destroyed = buf.readBoolean();
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At(value = "TAIL"), require = 1)
	private void leafia$onReadFromNBT(NBTTagCompound nbt, CallbackInfo ci) {
		if (CursedConfig.enableFirestorm) {
			leafia$destroyed = nbt.getBoolean("firestorm_destroyed");
			leafia$onFire = nbt.getBoolean("firestorm_onFire");
		}
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At(value = "HEAD"), require = 1)
	private void leafia$onWriteToNBT(NBTTagCompound nbt, CallbackInfo ci) {
		nbt.setBoolean("firestorm_destroyed", leafia$destroyed);
		nbt.setBoolean("firestorm_onFire", leafia$onFire);
	}

	@Redirect(
		method = {"updateEntity", "func_145845_h"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/module/machine/ModuleMachineChemplant;update(DDZLnet/minecraft/item/ItemStack;)V",
			remap = false
		),
		require = 1
	)
	private void leafia$onUpdateChemplant(ModuleMachineChemplant instance, double speed, double pow, boolean extraCondition, ItemStack blueprint) {
		if (!leafia$destroyed) {
			instance.update(speed, pow, extraCondition, blueprint);
		} else {
			instance.markDirty = false;
			instance.didProcess = false;
			instance.progress = 0.0D;
			if (leafia$onFire) {
				Random rand = worldObj.rand;
				ParticleUtil.spawnGasFlame(
					worldObj,
					xCoord + rand.nextDouble(),
					yCoord + 0.5D + rand.nextDouble(),
					zCoord + rand.nextDouble(),
					rand.nextGaussian() * 0.2D,
					0.1D,
					rand.nextGaussian() * 0.2D
				);
				@SuppressWarnings("unchecked")
				List<Entity> affected = worldObj.getEntitiesWithinAABB(
					Entity.class,
					AxisAlignedBB.getBoundingBox(xCoord - 1.5D, yCoord, zCoord - 1.5D, xCoord + 2.5D, yCoord + 5.0D, zCoord + 2.5D)
				);
				for (Entity e : affected) {
					e.setFire(5);
				}
				if (worldObj.rand.nextInt(3) == 0) {
					LeafiaUtil.spreadFire(worldObj, xCoord, yCoord, zCoord, 4);
				}
			}
		}
	}

	@Override
	public void tryExtinguish(World world, int x, int y, int z, EnumExtinguishType type) {
		leafia$onFire = false;
	}
}
