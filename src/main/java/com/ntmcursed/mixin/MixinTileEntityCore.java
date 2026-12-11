package com.ntmcursed.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.machine.TileEntityCore;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.CoreSimulation;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcCore;
import com.ntmcursed.dfc.gui.ContainerDfcCore;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/** Replaces NTM's core tick with the reworked DFC simulation. Vanilla-derived methods are targeted by both their MCP and SRG names. */
@Mixin(value = TileEntityCore.class, remap = false)
public abstract class MixinTileEntityCore extends TileEntityMachineBase implements IDfcCore {

	@Shadow protected int prevConsumption;

	@Unique private final DfcCoreState dfc$state = new DfcCoreState();

	protected MixinTileEntityCore(int slotCount) {
		super(slotCount);
	}

	@Override
	public DfcCoreState dfcState() {
		return dfc$state;
	}

	@Override
	public void dfcSetConsumption(int mb) {
		prevConsumption = mb;
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$update(CallbackInfo ci) {

		if(CursedConfig.disableAddonDFC) return;
		ci.cancel();

		DfcCoreState s = dfc$state;
		s.swapComponents();
		if(s.destroyed) return;

		if(!worldObj.isRemote) {
			CoreSimulation.tickServer((TileEntityCore) (Object) this, s);
		} else {
			CursedAddon.proxy.tickCoreClient((TileEntity) (Object) this, s);
		}
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At("TAIL"), remap = false)
	private void dfc$read(NBTTagCompound nbt, CallbackInfo ci) {
		dfc$state.temperature = nbt.getDouble("dfcTemperature");
		dfc$state.containedEnergy = nbt.getDouble("dfcEnergy");
		dfc$state.wasActive = nbt.getBoolean("dfcActive");
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At("TAIL"), remap = false)
	private void dfc$write(NBTTagCompound nbt, CallbackInfo ci) {
		nbt.setDouble("dfcTemperature", dfc$state.temperature);
		nbt.setDouble("dfcEnergy", dfc$state.containedEnergy);
		nbt.setBoolean("dfcActive", dfc$state.wasActive);
	}

	@Inject(method = "serialize", at = @At("TAIL"), remap = false)
	private void dfc$serialize(ByteBuf buf, CallbackInfo ci) {

		DfcCoreState s = dfc$state;
		buf.writeDouble(s.temperature);
		buf.writeDouble(s.stabilization);
		buf.writeDouble(s.containedEnergy);
		buf.writeDouble(s.expellingEnergy);
		buf.writeDouble(s.potentialGain);
		buf.writeDouble(s.expellingSpk);
		buf.writeDouble(s.collapsing);
		buf.writeInt(s.meltingPoint);
		buf.writeInt(s.colorCatalyst);
		buf.writeByte(s.coreType);
		buf.writeBoolean(s.hasCore);
		buf.writeBoolean(s.detonation);
		buf.writeInt(s.detonationTimer);
		buf.writeInt(s.lastPulserCount);
		buf.writeInt(s.absorberCount);
		buf.writeBoolean(s.hasJammer);
		buf.writeInt(s.jammerX);
		buf.writeInt(s.jammerY);
		buf.writeInt(s.jammerZ);
		buf.writeBoolean(s.destroyed);
	}

	@Inject(method = "deserialize", at = @At("TAIL"), remap = false)
	private void dfc$deserialize(ByteBuf buf, CallbackInfo ci) {

		DfcCoreState s = dfc$state;
		s.temperature = buf.readDouble();
		s.stabilization = buf.readDouble();
		s.containedEnergy = buf.readDouble();
		s.expellingEnergy = buf.readDouble();
		s.potentialGain = buf.readDouble();
		s.expellingSpk = buf.readDouble();
		s.collapsing = buf.readDouble();
		s.meltingPoint = buf.readInt();
		s.colorCatalyst = buf.readInt();
		s.coreType = buf.readByte();
		s.hasCore = buf.readBoolean();
		s.detonation = buf.readBoolean();
		s.detonationTimer = buf.readInt();
		s.lastPulserCount = buf.readInt();
		s.absorberCount = buf.readInt();
		s.hasJammer = buf.readBoolean();
		s.jammerX = buf.readInt();
		s.jammerY = buf.readInt();
		s.jammerZ = buf.readInt();
		s.destroyed = buf.readBoolean();
	}

	@Inject(method = "provideContainer", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$container(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Container> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(new ContainerDfcCore(player.inventory, (TileEntityCore) (Object) this));
	}

	// Client-only in NTM, so the method may be stripped from the class on a dedicated server
	@Inject(method = "provideGUI", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void dfc$gui(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Object> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(CursedAddon.proxy.coreGui(player, (TileEntityCore) (Object) this));
	}

	@Inject(method = "getRenderBoundingBox", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$renderBounds(CallbackInfoReturnable<AxisAlignedBB> cir) {
		// The orb grows with temperature and the jammer and wormhole beams reach far past NTM's 9 block box
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(INFINITE_EXTENT_AABB);
	}
}
