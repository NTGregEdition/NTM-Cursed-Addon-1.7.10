package com.ntmcursed.mixin;

import java.util.HashMap;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort.PortDef;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreInjector;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dfc.DfcAim;
import com.ntmcursed.dfc.IDfcComponent;
import com.ntmcursed.dfc.gui.ContainerDfcInjector;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Injector that feeds the core it is aimed at instead of only the one straight ahead. */
@Mixin(value = TileEntityCoreInjector.class, remap = false)
public abstract class MixinTileEntityCoreInjector extends TileEntityMachineBase implements IDfcComponent, IControllable {

	@Shadow public FluidTank[] tanks;
	@Shadow public int beam;
	@Shadow public abstract PortDef[] getPorts();

	@Unique private final DfcAim dfc$aim = new DfcAim();

	protected MixinTileEntityCoreInjector(int slotCount) {
		super(slotCount);
	}

	@Override
	public DfcAim dfcAim() {
		return dfc$aim;
	}

	@Unique
	private FluidType dfc$identifiedFluid(int slot) {
		ItemStack stack = slots[slot];
		if(stack != null && stack.getItem() instanceof IItemFluidIdentifier) return ((IItemFluidIdentifier) stack.getItem()).getType(worldObj, xCoord, yCoord, zCoord, stack);
		return Fluids.NONE;
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$update(CallbackInfo ci) {

		if(worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
		}
		if(CursedConfig.disableAddonDFC) return;
		ci.cancel();

		DfcAim aim = dfc$aim;

		if(worldObj.isRemote) {
			if(aim.beamActive) aim.findCore(this, CursedConfig.dfcComponentRange);
			CursedAddon.proxy.tickComponentClient(this, this);
			return;
		}

		setupFluidPorts(getPorts());
		updatePortFIFO();

		// A tank only takes the identifier's fluid when the other tank does not already hold it
		if(!dfc$identifiedFluid(0).equals(tanks[1].getTankType())) tanks[0].setType(0, 1, slots);
		if(!dfc$identifiedFluid(2).equals(tanks[0].getTankType())) tanks[1].setType(2, 3, slots);

		beam = 0;
		aim.beamActive = false;

		TileEntityCore core = aim.findCore(this, CursedConfig.dfcComponentRange);

		if(core != null) {

			for(int t = 0; t < 2; t++) {

				FluidTank mine = tanks[t];
				FluidTank theirs = core.tanks[t];

				if(theirs.getTankType() != mine.getTankType()) {
					if(theirs.getFill() != 0) continue;
					theirs.setTankType(mine.getTankType());
				}

				int moved = Math.min(mine.getFill(), theirs.getMaxFill() - theirs.getFill());
				mine.setFill(mine.getFill() - moved);
				theirs.setFill(theirs.getFill() + moved);
				core.markDirty();
			}

			aim.beamActive = true;
			beam = aim.set ? 0 : (int) Math.ceil(aim.lastDistance);
		}

		markDirty();
		networkPackNT(250);
	}

	@Inject(method = "provideContainer", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$container(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Container> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(new ContainerDfcInjector(player.inventory, (TileEntityCoreInjector) (Object) this));
	}

	// Client-only in NTM, so the method may be stripped from the class on a dedicated server
	@Inject(method = "provideGUI", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void dfc$gui(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Object> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(CursedAddon.proxy.injectorGui(player, (TileEntityCoreInjector) (Object) this));
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At("TAIL"), remap = false)
	private void dfc$read(NBTTagCompound nbt, CallbackInfo ci) {
		dfc$aim.readFromNBT(nbt);
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At("TAIL"), remap = false)
	private void dfc$write(NBTTagCompound nbt, CallbackInfo ci) {
		dfc$aim.writeToNBT(nbt);
	}

	@Inject(method = "serialize", at = @At("TAIL"), remap = false)
	private void dfc$serialize(ByteBuf buf, CallbackInfo ci) {
		dfc$aim.serialize(buf);
	}

	@Inject(method = "deserialize", at = @At("TAIL"), remap = false)
	private void dfc$deserialize(ByteBuf buf, CallbackInfo ci) {
		dfc$aim.deserialize(buf);
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("tankA", new DataValueFloat(tanks[0].getFill()));
		map.put("tankB", new DataValueFloat(tanks[1].getFill()));
		return map;
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(xCoord, yCoord, zCoord);
	}

	@Override
	public World getControlWorld() {
		return worldObj;
	}
}
