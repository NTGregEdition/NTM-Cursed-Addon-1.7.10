package com.ntmcursed.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort.PortDef;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.DfcAim;
import com.ntmcursed.dfc.DfcCoolant;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.dfc.EmitterBeam;
import com.ntmcursed.dfc.IDfcComponent;
import com.ntmcursed.dfc.IDfcCoolant;
import com.ntmcursed.dfc.gui.ContainerDfcEmitter;
import com.ntmcursed.spk.ISPKReceiver;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Aims the emitter beam at a designated target and delivers it to the reworked core. */
@Mixin(value = TileEntityCoreEmitter.class, remap = false)
public abstract class MixinTileEntityCoreEmitter extends TileEntityMachineBase implements IDfcComponent, ISPKReceiver, IDfcCoolant, IFluidStandardSenderMK2 {

	@Shadow public long power;
	@Shadow public int watts;
	@Shadow public int beam;
	@Shadow public long joules;
	@Shadow public boolean isOn;
	@Shadow public long prev;
	@Shadow public FluidTank tank;
	@Shadow public abstract PortDef[] getPorts();

	@Unique private final DfcAim dfc$aim = new DfcAim();
	@Unique private final EmitterBeam dfc$beam = new EmitterBeam();
	@Unique private final FluidTank dfc$output = new FluidTank(CursedFluids.pyrogel, 64000);
	@Unique private final FluidTank[] dfc$sending = {dfc$output};

	protected MixinTileEntityCoreEmitter(int slotCount) {
		super(slotCount);
	}

	@Override
	public DfcAim dfcAim() {
		return dfc$aim;
	}

	@Override
	public FluidTank dfcCoolantIn() {
		return tank;
	}

	@Override
	public FluidTank dfcCoolantOut() {
		return dfc$output;
	}

	@Override
	public FluidTank[] getSendingTanks() {
		return dfc$sending;
	}

	@Inject(method = "getAllTanks", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$allTanks(CallbackInfoReturnable<FluidTank[]> cir) {
		cir.setReturnValue(new FluidTank[] {tank, dfc$output});
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$update(CallbackInfo ci) {

		if(CursedConfig.disableAddonDFC) return;
		ci.cancel();

		DfcAim aim = dfc$aim;

		if(worldObj.isRemote) {
			if(aim.beamActive) aim.findCore(this, CursedConfig.dfcComponentRange);
			CursedAddon.proxy.tickComponentClient(this, this);
			return;
		}

		setupAllPorts(getPorts());
		updatePortPIFIFO();

		ForgeDirection front = ForgeDirection.getOrientation(getBlockMetadata());
		for(ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			if(dir != front) trySubscribeSPK(worldObj, xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ, dir);
		}

		watts = MathHelper.clamp_int(watts, 1, 100);
		long demand = TileEntityCoreEmitter.maxPower * watts / 2000;

		beam = 0;
		aim.beamActive = false;
		aim.resolve(this);

		if(joules > 0 || prev > 0) {
			if(!DfcCoolant.consume(tank, dfc$output)) {
				DfcCoolant.meltdown(worldObj, xCoord, yCoord, zCoord);
				return;
			}
		}

		if(isOn) {

			if(power >= demand) {
				power -= demand;
				long add = watts * 100L;
				joules = add > Long.MAX_VALUE - joules ? Long.MAX_VALUE : joules + add;
			}
			prev = joules;

			if(joules > 0) {
				aim.beamActive = true;
				aim.setBeam(dfc$beam.fire(this, aim, joules, watts, joules, CursedConfig.dfcComponentRange), false);
				beam = aim.set ? 0 : (int) Math.ceil(aim.lastDistance);
				joules = 0;
			}
		} else {
			joules = 0;
			prev = 0;
		}

		markDirty();
		networkPackNT(250);
	}

	@Override
	public long getSPK() {
		return joules;
	}

	@Override
	public void setSPK(long power) {
		joules = power;
	}

	@Override
	public long getMaxSPK() {
		return Long.MAX_VALUE;
	}

	@Override
	public boolean isInputPreferrable(ForgeDirection side) {
		return side.getOpposite().ordinal() != getBlockMetadata();
	}

	@Inject(method = "provideContainer", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$container(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Container> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(new ContainerDfcEmitter(player.inventory, (TileEntityCoreEmitter) (Object) this));
	}

	@Inject(method = "provideGUI", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void dfc$gui(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Object> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(CursedAddon.proxy.emitterGui(player, (TileEntityCoreEmitter) (Object) this));
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At("TAIL"), remap = false)
	private void dfc$read(NBTTagCompound nbt, CallbackInfo ci) {
		dfc$aim.readFromNBT(nbt);
		dfc$output.readFromNBT(nbt, "dfcOutput");
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At("TAIL"), remap = false)
	private void dfc$write(NBTTagCompound nbt, CallbackInfo ci) {
		dfc$aim.writeToNBT(nbt);
		dfc$output.writeToNBT(nbt, "dfcOutput");
	}

	@Inject(method = "serialize", at = @At("TAIL"), remap = false)
	private void dfc$serialize(ByteBuf buf, CallbackInfo ci) {
		dfc$aim.serialize(buf);
		dfc$output.serialize(buf);
	}

	@Inject(method = "deserialize", at = @At("TAIL"), remap = false)
	private void dfc$deserialize(ByteBuf buf, CallbackInfo ci) {
		dfc$aim.deserialize(buf);
		dfc$output.deserialize(buf);
	}
}
