package com.ntmcursed.mixin.zirnox;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.contents.machines.reactors.zirnox.ZirnoxContainer;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.hooks.zirnox.ZirnoxHooks;
import com.ntmcursed.hooks.zirnox.ZirnoxHooks.ZirnoxState;
import com.ntmcursed.interfaces.zirnox.IMixinTileEntityReactorZIRNOX;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityReactorZirnox.class, priority = 1100, remap = false)
public abstract class MixinTileEntityReactorZirnox2 extends TileEntityMachineBase implements LeafiaPacketReceiver, IMixinTileEntityReactorZIRNOX {

	@Shadow
	public FluidTank steam;
	@Shadow
	public boolean isOn;

	@Shadow
	protected abstract void decay(int id);

	@Unique
	private final ZirnoxState zirnox2$state = new ZirnoxState();

	protected MixinTileEntityReactorZirnox2(int scount) {
		super(scount);
	}

	@Inject(method = "<init>", at = @At("TAIL"), require = 1)
	private void zirnox2$onInit(CallbackInfo ci) {
		if (!CursedConfig.disableAddonZIRNOX) {
			this.steam = new FluidTank(Fluids.STEAM, 8000);
		}
	}

	@Inject(method = {"isItemValidForSlot", "func_94041_b"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void zirnox2$onIsItemValidForSlot(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (!CursedConfig.disableAddonZIRNOX && slot < 24 && stack != null && stack.getItem() instanceof LeafiaRodItem) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = {"canExtractItem", "func_102008_b"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void zirnox2$onCanExtractItem(int slot, ItemStack stack, int side, CallbackInfoReturnable<Boolean> cir) {
		if (!CursedConfig.disableAddonZIRNOX && slot < 24 && stack != null && stack.getItem() instanceof LeafiaRodItem) {
			cir.setReturnValue(((LeafiaRodItem) stack.getItem()).life == 0);
		}
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, require = 1)
	private void zirnox2$onUpdateEntity(CallbackInfo ci) {
		if (!CursedConfig.disableAddonZIRNOX) {
			ZirnoxHooks.updateEntity((TileEntityReactorZirnox) (Object) this, zirnox2$state, this);
			ci.cancel();
		}
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At("TAIL"), require = 1)
	private void zirnox2$onReadFromNBT(NBTTagCompound compound, CallbackInfo ci) {
		if (!CursedConfig.disableAddonZIRNOX) {
			ZirnoxHooks.readFromNBT((TileEntityReactorZirnox) (Object) this, zirnox2$state, compound);
		}
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At("TAIL"), require = 1)
	private void zirnox2$onWriteToNBT(NBTTagCompound compound, CallbackInfo ci) {
		if (!CursedConfig.disableAddonZIRNOX) {
			ZirnoxHooks.writeToNBT((TileEntityReactorZirnox) (Object) this, zirnox2$state, compound);
		}
	}

	@Inject(method = "provideContainer", at = @At("HEAD"), cancellable = true, require = 1)
	private void zirnox2$onProvideContainer(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Container> cir) {
		if (!CursedConfig.disableAddonZIRNOX) {
			cir.setReturnValue(new ZirnoxContainer(player.inventory, (TileEntityReactorZirnox) (Object) this));
		}
	}

	@Inject(method = "provideExtraInfo", at = @At("HEAD"), cancellable = true, require = 1)
	private void zirnox2$onProvideExtraInfo(NBTTagCompound data, CallbackInfo ci) {
		if (!CursedConfig.disableAddonZIRNOX) {
			ZirnoxHooks.provideExtraInfo(zirnox2$state, data);
			ci.cancel();
		}
	}

	@Override
	public void zirnox2$decay(int id) {
		this.decay(id);
	}

	@Override
	public byte zirnox2$getRods() {
		return zirnox2$state.rods;
	}

	@Override
	public byte zirnox2$getRodsTarget() {
		return zirnox2$state.rodsTarget;
	}

	@Override
	public void zirnox2$setRodsTarget(byte target) {
		zirnox2$state.rodsTarget = target;
		this.isOn = target > 0 || zirnox2$state.rods > 0;
		zirnox2$state.lastIsOn = this.isOn;
	}

	@Override
	public double zirnox2$getHullTemp() {
		return zirnox2$state.hulltemp;
	}

	@Override
	public double zirnox2$getMeltingPoint() {
		return zirnox2$state.meltingPoint;
	}

	@Override
	public double zirnox2$getPressure() {
		return zirnox2$state.pressureLCE;
	}

	@Override
	public double zirnox2$getLastPressure() {
		return zirnox2$state.lastPressureLCE;
	}

	@Override
	public double zirnox2$getMaxPressure() {
		return zirnox2$state.maxPressureLCE;
	}

	@Override
	public byte zirnox2$getCompression() {
		return zirnox2$state.compression;
	}

	@Override
	public boolean zirnox2$getValveOpen() {
		return zirnox2$state.valveOpen;
	}

	@Override
	public double zirnox2$getAvgHeat() {
		return zirnox2$state.avgHeat;
	}

	@Override
	public int zirnox2$dialX() {
		return zirnox2$state.dialX;
	}

	@Override
	public int zirnox2$dialY() {
		return zirnox2$state.dialY;
	}

	@Override
	public int zirnox2$valveLevel() {
		return zirnox2$state.valveLevel;
	}

	@Override
	public String getPacketIdentifier() {
		return "zirnox";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		ZirnoxHooks.onReceivePacketLocal((TileEntityReactorZirnox) (Object) this, zirnox2$state, key, value);
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		ZirnoxHooks.onReceivePacketServer((TileEntityReactorZirnox) (Object) this, zirnox2$state, key, value);
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		ZirnoxHooks.onPlayerValidate((TileEntityReactorZirnox) (Object) this, zirnox2$state, plr);
	}
}
