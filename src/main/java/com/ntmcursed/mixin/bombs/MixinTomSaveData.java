package com.ntmcursed.mixin.bombs;

import com.hbm.saveddata.TomSaveData;
import com.ntmcursed.interfaces.bombs.IMixinTomSaveData;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TomSaveData.class, remap = false)
public class MixinTomSaveData implements IMixinTomSaveData {
	@Unique
	private float leafia$seismic;

	@Override
	public void leafia$setSeismic(float value) {
		this.leafia$seismic = value;
	}

	@Override
	public float leafia$getSeismic() {
		return this.leafia$seismic;
	}

	@Inject(method = {"writeToNBT", "func_76187_b"}, at = @At("HEAD"), require = 1)
	private void leafia$onWriteToNBT(NBTTagCompound nbt, CallbackInfo ci) {
		nbt.setFloat("seismic", this.leafia$seismic);
	}

	@Inject(method = {"readFromNBT", "func_76184_a"}, at = @At("HEAD"), require = 1)
	private void leafia$onReadFromNBT(NBTTagCompound compound, CallbackInfo ci) {
		this.leafia$seismic = compound.getFloat("seismic");
	}
}
