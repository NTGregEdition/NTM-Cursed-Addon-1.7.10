package com.ntmcursed.mixin.wave4;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.ntmcursed.dfc.IDfcReceiver;
import cpw.mods.fml.common.Optional;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = TileEntityCoreReceiver.class, priority = 1100, remap = false)
public abstract class MixinTileEntityCoreReceiverOC extends TileEntity {

	@Shadow
	public long power;

	@Shadow
	public FluidTank tank;

	@Callback
	@Optional.Method(modid = "OpenComputers")
	public Object[] incomingEnergy(Context context, Arguments args) {
		return new Object[] { Long.valueOf(((IDfcReceiver) (Object) this).dfcReceived()) };
	}

	@Callback
	@Optional.Method(modid = "OpenComputers")
	public Object[] outgoingPower(Context context, Arguments args) {
		return new Object[] { Long.valueOf(power) };
	}

	@Callback
	@Optional.Method(modid = "OpenComputers")
	public Object[] storedCoolant(Context context, Arguments args) {
		return new Object[] { Integer.valueOf(tank.getFill()) };
	}

	@Callback
	@Optional.Method(modid = "OpenComputers")
	public Object[] getStress(Context context, Arguments args) {
		return new Object[] { Float.valueOf(((IDfcReceiver) (Object) this).dfcStress() * 100.0F / 300.0F) };
	}

	@Callback(doc = "setLevel(newLevel: number [0~100])->(previousLevel: number)")
	@Optional.Method(modid = "OpenComputers")
	public Object[] setLevel(Context context, Arguments args) {
		double level = Math.max(0.0D, Math.min(100.0D, args.checkDouble(0)));
		IDfcReceiver receiver = (IDfcReceiver) (Object) this;
		double prevLevel = receiver.dfcLevel() * 100.0D;
		receiver.dfcSetLevel(level / 100.0D);
		return new Object[] { Double.valueOf(prevLevel) };
	}

	@Callback(doc = "getLevel()->(level: number [0-100])")
	@Optional.Method(modid = "OpenComputers")
	public Object[] getLevel(Context context, Arguments args) {
		return new Object[] { Double.valueOf(((IDfcReceiver) (Object) this).dfcLevel() * 100.0D) };
	}
}
