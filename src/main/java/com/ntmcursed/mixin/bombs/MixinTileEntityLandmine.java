package com.ntmcursed.mixin.bombs;

import com.hbm.tileentity.bomb.TileEntityLandmine;
import com.ntmcursed.interfaces.bombs.IMixinTileEntityLandmine;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(value = TileEntityLandmine.class, remap = false)
public class MixinTileEntityLandmine extends TileEntity implements IMixinTileEntityLandmine {
	@Unique
	protected UUID leafia$placersUuid = null;

	@Redirect(
			method = {"updateEntity", "func_145845_h"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V", remap = false),
			require = 0
	)
	private void leafia$onUpdateSoundDev(World instance, double x, double y, double z, String sound, float volume, float pitch) {
		instance.playSoundEffect(x, y, z, sound, 0.5F, pitch);
	}

	@Redirect(
			method = {"updateEntity", "func_145845_h"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_72908_a(DDDLjava/lang/String;FF)V", remap = false),
			require = 0
	)
	private void leafia$onUpdateSoundSrg(World instance, double x, double y, double z, String sound, float volume, float pitch) {
		instance.playSoundEffect(x, y, z, sound, 0.5F, pitch);
	}

	@Override
	public void leafia$setPlacersUuid(UUID uuid) {
		this.leafia$placersUuid = uuid;
	}

	@Override
	public UUID leafia$getPlacersUuid() {
		return this.leafia$placersUuid;
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At("HEAD"), require = 1)
	private void leafia$onReadFromNBT(NBTTagCompound compound, CallbackInfo ci) {
		if (compound.hasKey("placerMost") && compound.hasKey("placerLeast")) {
			this.leafia$placersUuid = new UUID(compound.getLong("placerMost"), compound.getLong("placerLeast"));
		} else if (compound.getBoolean("byPlayer")) {
			this.leafia$placersUuid = new UUID(0L, 1L);
		} else {
			this.leafia$placersUuid = null;
		}
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At("HEAD"), require = 1)
	private void leafia$onWriteToNBT(NBTTagCompound compound, CallbackInfo ci) {
		if (this.leafia$placersUuid != null) {
			compound.setLong("placerMost", this.leafia$placersUuid.getMostSignificantBits());
			compound.setLong("placerLeast", this.leafia$placersUuid.getLeastSignificantBits());
			compound.setBoolean("byPlayer", true);
		}
	}
}
