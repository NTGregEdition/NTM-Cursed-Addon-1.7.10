package com.ntmcursed.mixin.rbmk;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControl;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlAuto;
import com.ntmcursed.hooks.rbmk.RBMKRenderHooks;
import com.ntmcursed.hooks.rbmk.RBMKServerHooks;
import com.ntmcursed.interfaces.rbmk.IMixinTileEntityRBMKControlAuto;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityRBMKControlAuto.class, remap = false)
public abstract class MixinTileEntityRBMKControlAuto extends TileEntityRBMKControl implements IMixinTileEntityRBMKControlAuto {

	@Unique private boolean leafia$scrammed = false;

	@Override
	public boolean leafia$getScrammed() {
		return leafia$scrammed;
	}

	@Override
	public void leafia$setScrammed(boolean scrammed) {
		leafia$scrammed = scrammed;
	}

	@SideOnly(Side.CLIENT)
	@Inject(method = "provideGUI", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void leafia$provideGUI(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Object> cir) {
		cir.setReturnValue(RBMKRenderHooks.createControlAutoGui(player, (TileEntityRBMKControlAuto) (Object) this));
	}

	@Inject(method = "receiveControl", at = @At("HEAD"), remap = false, require = 1, cancellable = true)
	private void leafia$onReceiveControl(EntityPlayer player, NBTTagCompound data, CallbackInfo ci) {
		if (data != null && data.hasKey("acknowledge")) {
			RBMKServerHooks.acknowledgeAutoRods(worldObj, xCoord, yCoord, zCoord, data.getBoolean("acknowledge"), this);
			ci.cancel();
		}
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At("HEAD"), require = 1, remap = false)
	private void leafia$onWriteToNBT(NBTTagCompound nbt, CallbackInfo ci) {
		nbt.setBoolean("leafia_scrammed", leafia$scrammed);
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At("HEAD"), require = 1, remap = false)
	private void leafia$onReadFromNBT(NBTTagCompound nbt, CallbackInfo ci) {
		leafia$scrammed = nbt.getBoolean("leafia_scrammed");
	}

	@Inject(method = "serialize", at = @At("TAIL"), require = 1, remap = false)
	private void leafia$onSerialize(ByteBuf buf, CallbackInfo ci) {
		buf.writeBoolean(leafia$scrammed);
	}

	@Inject(method = "deserialize", at = @At("TAIL"), require = 1, remap = false)
	private void leafia$onDeserialize(ByteBuf buf, CallbackInfo ci) {
		leafia$scrammed = buf.readBoolean();
	}

	@Override
	public NBTTagCompound getNBTForConsole() {
		NBTTagCompound nbt = super.getNBTForConsole();
		if (nbt != null) {
			nbt.setBoolean("leafia_scrammed", leafia$scrammed);
		}
		return nbt;
	}

	@Inject(
		method = {"updateEntity", "func_145845_h"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/tileentity/machine/rbmk/TileEntityRBMKControl;updateEntity()V",
			remap = false
		),
		require = 0,
		remap = false
	)
	private void leafia$onUpdateDev(CallbackInfo ci) {
		if (leafia$scrammed) {
			targetLevel = 0.0D;
		}
	}

	@Inject(
		method = {"updateEntity", "func_145845_h"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/tileentity/machine/rbmk/TileEntityRBMKControl;func_145845_h()V",
			remap = false
		),
		require = 0,
		remap = false
	)
	private void leafia$onUpdateObf(CallbackInfo ci) {
		if (leafia$scrammed) {
			targetLevel = 0.0D;
		}
	}
}
