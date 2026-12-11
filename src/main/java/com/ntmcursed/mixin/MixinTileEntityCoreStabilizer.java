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

import com.hbm.items.machine.ItemLens;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort.PortDef;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreStabilizer;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dfc.DfcAim;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcCore;
import com.ntmcursed.dfc.IDfcStabilizer;
import com.ntmcursed.dfc.LensStats;
import com.ntmcursed.dfc.gui.ContainerDfcStabilizer;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Stabilizer with focus lenses, aimed at the core; each lens trades field strength against power draw and core energy. */
@Mixin(value = TileEntityCoreStabilizer.class, remap = false)
public abstract class MixinTileEntityCoreStabilizer extends TileEntityMachineBase implements IDfcStabilizer, IControllable {

	/** The reworked demand curve needs far more buffer than NTM's 2.5 GHE. */
	private static final long MAX_POWER = 10000000000000L;

	@Shadow public long power;
	@Shadow public int watts;
	@Shadow public int beam;
	@Shadow public abstract PortDef[] getPorts();

	@Unique private final DfcAim dfc$aim = new DfcAim();
	@Unique private boolean dfc$on;
	@Unique private boolean dfc$hasLens;
	@Unique private int dfc$outer;
	@Unique private int dfc$inner;
	@Unique private int dfc$lensId = -1;

	protected MixinTileEntityCoreStabilizer(int slotCount) {
		super(slotCount);
	}

	@Override
	public DfcAim dfcAim() {
		return dfc$aim;
	}

	@Override
	public boolean dfcActive() {
		return dfc$on;
	}

	@Override
	public boolean dfcHasLens() {
		return dfc$hasLens;
	}

	@Override
	public int dfcLensOuter() {
		return dfc$outer;
	}

	@Override
	public int dfcLensInner() {
		return dfc$inner;
	}

	@Override
	public int dfcLensItemId() {
		return dfc$lensId;
	}

	@Inject(method = "getMaxPower", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$maxPower(CallbackInfoReturnable<Long> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(MAX_POWER);
	}

	@Inject(method = "getPowerScaled", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$powerScaled(long scale, CallbackInfoReturnable<Long> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(power * scale / MAX_POWER);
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
			if(dfc$on) aim.findCore(this, CursedConfig.dfcComponentRange);
			CursedAddon.proxy.tickComponentClient(this, this);
			return;
		}

		setupAllPorts(getPorts());
		updatePortPIFIFO();

		watts = MathHelper.clamp_int(watts, 1, 100);
		long demand = (long) Math.pow(watts, 5);

		beam = 0;
		dfc$on = false;
		aim.beamActive = false;

		ItemStack stack = slots[0];
		LensStats lens = LensStats.of(stack);
		dfc$hasLens = lens != null;
		dfc$outer = lens == null ? 0 : lens.outerColor;
		dfc$inner = lens == null ? 0 : lens.innerColor;
		dfc$lensId = lens == null ? -1 : Item.getIdFromItem(stack.getItem());

		if(lens != null && power >= (long) (demand * lens.drainMod)) {

			TileEntityCore core = aim.findCore(this, CursedConfig.dfcComponentRange);

			if(core != null) {
				DfcCoreState state = ((IDfcCore) core).dfcState();
				state.stabilization += lens.fieldMod * (watts / 100.0D);
				state.stabilizers++;
				state.energyMod = lens.energyMod >= 1.0F ? state.energyMod + (lens.energyMod - 1.0D) : state.energyMod * lens.energyMod;

				power -= (long) (demand * lens.drainMod);
				dfc$on = true;
				aim.beamActive = true;
				beam = aim.set ? 0 : (int) Math.ceil(aim.lastDistance);
				wearLens(stack);
			}
		}

		networkPackNT(250);
	}

	@Inject(method = "provideContainer", at = @At("HEAD"), cancellable = true, remap = false)
	private void dfc$container(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Container> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(new ContainerDfcStabilizer(player.inventory, (TileEntityCoreStabilizer) (Object) this));
	}

	// Client-only in NTM, so the method may be stripped from the class on a dedicated server
	@Inject(method = "provideGUI", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void dfc$gui(int id, EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Object> cir) {
		if(!CursedConfig.disableAddonDFC) cir.setReturnValue(CursedAddon.proxy.stabilizerGui(player, (TileEntityCoreStabilizer) (Object) this));
	}

	@Unique
	private void wearLens(ItemStack stack) {

		long damage = ItemLens.getLensDamage(stack) + watts;

		if(damage >= ((ItemLens) stack.getItem()).maxDamage) slots[0] = null;
		else ItemLens.setLensDamage(stack, damage);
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
		buf.writeBoolean(dfc$on);
		buf.writeBoolean(dfc$hasLens);
		buf.writeInt(dfc$outer);
		buf.writeInt(dfc$inner);
		buf.writeInt(dfc$lensId);
	}

	@Inject(method = "deserialize", at = @At("TAIL"), remap = false)
	private void dfc$deserialize(ByteBuf buf, CallbackInfo ci) {
		dfc$aim.deserialize(buf);
		dfc$on = buf.readBoolean();
		dfc$hasLens = buf.readBoolean();
		dfc$outer = buf.readInt();
		dfc$inner = buf.readInt();
		dfc$lensId = buf.readInt();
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
		if("set_stabilizer_level".equals(e.name)) {
			DataValue v = e.vars.get("level");
			if(v != null) {
				watts = MathHelper.clamp_int(Math.round(v.getNumber()), 1, 100);
				markDirty();
			}
		}
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("active", new DataValueFloat((CursedConfig.disableAddonDFC ? beam > 0 : dfc$on) ? 1 : 0));
		map.put("level", new DataValueFloat(watts));
		float lensHealth = 0.0F;
		if(slots != null && slots.length > 0 && slots[0] != null && slots[0].getItem() instanceof ItemLens) {
			ItemLens lens = (ItemLens) slots[0].getItem();
			lensHealth = 100.0F - ItemLens.getLensDamage(slots[0]) * 100.0F / (float) lens.maxDamage;
		}
		map.put("lens_health", new DataValueFloat(lensHealth));
		map.put("core_temp", new DataValueFloat(0.0F));
		map.put("core_stabilization", new DataValueFloat(0.0F));
		map.put("core_energy", new DataValueFloat(0.0F));
		map.put("core_expel", new DataValueFloat(0.0F));
		map.put("core_potent", new DataValueFloat(0.0F));
		map.put("core_collapse", new DataValueFloat(0.0F));
		if(!CursedConfig.disableAddonDFC && dfc$on) {
			TileEntityCore core = dfc$aim.findCore(this, CursedConfig.dfcComponentRange);
			if(core instanceof IDfcCore) {
				DfcCoreState s = ((IDfcCore) core).dfcState();
				map.put("core_temp", new DataValueFloat((float) s.temperature));
				map.put("core_stabilization", new DataValueFloat((float) s.stabilization));
				map.put("core_energy", new DataValueFloat((float) (s.containedEnergy * 1_000_000.0D)));
				map.put("core_expel", new DataValueFloat((float) (s.expellingEnergy * 1_000_000.0D)));
				map.put("core_potent", new DataValueFloat((float) (s.potentialGain * 100.0D)));
				map.put("core_collapse", new DataValueFloat((float) (Math.pow(s.collapsing, 4) * 100.0D)));
			}
		}
		return map;
	}

	@Override
	public List<String> getInEvents() {
		return Collections.singletonList("set_stabilizer_level");
	}
}
