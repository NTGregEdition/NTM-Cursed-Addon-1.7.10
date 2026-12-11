package com.ntmcursed.mixin;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort.PortDef;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.dfc.DfcAim;
import com.ntmcursed.dfc.DfcCoolant;
import com.ntmcursed.dfc.IDfcCore;
import com.ntmcursed.dfc.IDfcCoolant;
import com.ntmcursed.dfc.IDfcReceiver;
import com.ntmcursed.dfc.debris.ShrapnelBurst;
import com.ntmcursed.dfc.gui.ContainerDfcReceiver;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.spk.ISPKProvider;
import com.ntmcursed.spk.ISPKReceiver;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Absorber that registers with the aimed core, draws a configurable share of its output and bursts when overheated. */
@Mixin(value = TileEntityCoreReceiver.class, remap = false)
public abstract class MixinTileEntityCoreReceiver extends TileEntityMachineBase implements IDfcReceiver, IControlReceiver, ISPKProvider, ISPKReceiver, IDfcCoolant, IFluidStandardSenderMK2, IControllable {

	private static final long MAX_JOULES = Long.MAX_VALUE / 5000L;

	@Shadow public long joules;
	@Shadow public long power;
	@Shadow public FluidTank tank;
	@Shadow public abstract PortDef[] getPorts();

	@Unique private final DfcAim dfc$aim = new DfcAim();
	@Unique private double dfc$level = 1.0D;
	@Unique private int dfc$stress;
	@Unique private long dfc$received;
	@Unique private long dfc$relayed;
	@Unique private long dfc$relayAcc;
	@Unique private final FluidTank dfc$output = new FluidTank(CursedFluids.pyrogel, 64000);
	@Unique private final FluidTank[] dfc$sending = {dfc$output};

	protected MixinTileEntityCoreReceiver(int slotCount) {
		super(slotCount);
	}

	@Override
	public DfcAim dfcAim() {
		return dfc$aim;
	}

	@Override
	public double dfcLevel() {
		return dfc$level;
	}

	@Override
	public void dfcSetLevel(double level) {
		dfc$level = Math.min(Math.max(level, 0.0D), 1.0D);
	}

	@Override
	public int dfcStress() {
		return dfc$stress;
	}

	@Override
	public long dfcReceived() {
		return dfc$received;
	}

	@Override
	public long dfcRelayed() {
		return dfc$relayed;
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

	@Override
	public void dfcAddJoules(long amount) {
		joules = amount > MAX_JOULES - joules ? MAX_JOULES : joules + amount;
	}

	@Override
	public void dfcExplode() {

		if(worldObj.isRemote) return;

		double x = xCoord + 0.5D;
		double y = yCoord + 0.5D;
		double z = zCoord + 0.5D;
		ForgeDirection front = ForgeDirection.getOrientation(getBlockMetadata());

		worldObj.setBlockToAir(xCoord, yCoord, zCoord);

		ShrapnelBurst.spawn(worldObj, x, y, z, front);

		ExplosionLarge.spawnBurst(worldObj, x, yCoord, z, 12, 3.0D);
		worldObj.playSoundEffect(x, y, z, CursedSoundNames.MACHINE_EXPLODE, 10.0F, 1.0F);
		worldObj.newExplosion(null, x, y, z, 2.0F, true, true);
	}

	@Override
	public boolean hasPermission(EntityPlayer player) {
		return player.getDistanceSq(xCoord, yCoord, zCoord) <= 256.0D;
	}

	@Override
	public void receiveControl(EntityPlayer player, NBTTagCompound data) {
		if(!data.hasKey("level")) return;
		dfcSetLevel(data.getDouble("level"));
		markDirty();
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$update(CallbackInfo ci) {

		if(worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
		}
		if(CursedConfig.disableAddonDFC) return;

		DfcAim aim = dfc$aim;

		if(worldObj.isRemote) {
			if(aim.beamActive) aim.findCore(this, CursedConfig.dfcComponentRange);
			CursedAddon.proxy.tickComponentClient(this, this);
			return;
		}

		// The addon hands on last tick's leftovers first and only then adds what arrived this tick
		dfc$relay();

		TileEntityCore core = aim.findCore(this, CursedConfig.dfcComponentRange);
		aim.beamActive = core != null;
		if(core != null) ((IDfcCore) core).dfcState().absorbers.add(this);

		dfc$received = joules;

		if(joules >= STRESS_JOULES && worldObj.getBlock(xCoord, yCoord, zCoord) == ModBlocks.dfc_receiver) {
			dfc$stress = Math.min(dfc$stress + worldObj.rand.nextInt(2) + 1, MAX_STRESS);
			if(dfc$stress > BURST_STRESS && worldObj.rand.nextInt(100) == 0) {
				dfcExplode();
				ci.cancel();
				return;
			}
		} else {
			dfc$stress = Math.max(dfc$stress - 1, 0);
		}

		// NTM's own tick, replaced so the coolant loop can feed the output tank
		setupAllPorts(getPorts());
		updatePortPOFIFO();

		// What the cables could not take stays in the buffer for the next tick
		if(Long.MAX_VALUE - power < joules * 5000L) power = Long.MAX_VALUE;
		else power += joules * 5000L;

		if(joules > 0 && !DfcCoolant.consume(tank, dfc$output)) {
			DfcCoolant.meltdown(worldObj, xCoord, yCoord, zCoord);
			ci.cancel();
			return;
		}

		networkPackNT(50);
		joules = 0L;
		ci.cancel();
	}

	@Unique
	private void dfc$relay() {
		dfc$relayAcc = 0L;
		if(power / 5000L > 0L) {
			ForgeDirection out = ForgeDirection.getOrientation(getBlockMetadata()).getOpposite();
			tryProvideSPK(worldObj, xCoord + out.offsetX, yCoord + out.offsetY, zCoord + out.offsetZ, out);
		}
		dfc$relayed = dfc$relayAcc;
	}

	@Override
	public long getSPK() {
		return joules;
	}

	@Override
	public void setSPK(long amount) {
		joules = amount;
	}

	@Override
	public long getMaxSPK() {
		return Long.MAX_VALUE;
	}

	@Override
	public long getSendable() {
		return power / 5000L;
	}

	@Override
	public void setTransferredSpk(long amount) {
		power = Math.max(power - amount * 5000L, 0L);
		dfc$relayAcc += amount;
	}

	@Override
	public boolean isInputPreferrable(ForgeDirection side) {
		ForgeDirection opposite = side.getOpposite();
		return opposite.offsetX * dfc$aim.dirX + opposite.offsetY * dfc$aim.dirY + opposite.offsetZ * dfc$aim.dirZ > 0.707D;
	}

	@Inject(method = "provideContainer", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$container(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Container> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(new ContainerDfcReceiver(player.inventory, (TileEntityCoreReceiver) (Object) this));
	}

	@Inject(method = "provideGUI", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void dfc$gui(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Object> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(CursedAddon.proxy.receiverGui(player, (TileEntityCoreReceiver) (Object) this));
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At("TAIL"), remap = false)
	private void dfc$read(NBTTagCompound nbt, CallbackInfo ci) {
		dfc$aim.readFromNBT(nbt);
		dfc$level = nbt.hasKey("dfcLevel") ? nbt.getDouble("dfcLevel") : 1.0D;
		dfc$output.readFromNBT(nbt, "dfcOutput");
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At("TAIL"), remap = false)
	private void dfc$write(NBTTagCompound nbt, CallbackInfo ci) {
		dfc$aim.writeToNBT(nbt);
		nbt.setDouble("dfcLevel", dfc$level);
		dfc$output.writeToNBT(nbt, "dfcOutput");
	}

	@Inject(method = "serialize", at = @At("TAIL"), remap = false)
	private void dfc$serialize(ByteBuf buf, CallbackInfo ci) {
		dfc$aim.serialize(buf);
		buf.writeDouble(dfc$level);
		buf.writeInt(dfc$stress);
		buf.writeLong(dfc$received);
		buf.writeLong(dfc$relayed);
		dfc$output.serialize(buf);
	}

	@Inject(method = "deserialize", at = @At("TAIL"), remap = false)
	private void dfc$deserialize(ByteBuf buf, CallbackInfo ci) {
		dfc$aim.deserialize(buf);
		dfc$level = buf.readDouble();
		dfc$stress = buf.readInt();
		dfc$received = buf.readLong();
		dfc$relayed = buf.readLong();
		dfc$output.deserialize(buf);
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(xCoord, yCoord, zCoord);
	}

	@Override
	public World getControlWorld() {
		return worldObj;
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if("set_absorber_level".equals(e.name)) {
			DataValue v = e.vars.get("level");
			if(v != null) {
				dfcSetLevel(v.getNumber() / 100.0D);
				markDirty();
			}
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("level", new DataValueFloat((float) (dfc$level * 100.0D)));
		map.put("stress", new DataValueFloat(dfc$stress * 100.0F / 300.0F));
		map.put("received", new DataValueFloat(CursedConfig.disableAddonDFC ? (float) joules : (float) dfc$received));
		map.put("power", new DataValueFloat((float) power));
		return map;
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("set_absorber_level");
	}
}
