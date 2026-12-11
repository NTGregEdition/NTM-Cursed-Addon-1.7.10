package com.ntmcursed.controlpanel;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.ItemRBMKRod;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBase;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBoiler;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControl;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlManual;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlManual.RBMKColor;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKCooler;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKHeater;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKOutgasser;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.controlpanel.types.DataValueString;

import net.minecraft.item.ItemStack;

/** Dispatches control panel queries and events across HBM's RBMK column hierarchy. */
public final class RBMKControllableHelper {

	private RBMKControllableHelper() {
	}

	public static List<String> getInEvents(TileEntityRBMKBase te) {
		if(te instanceof TileEntityRBMKControlManual) {
			return Arrays.asList("rbmk_ctrl_set_level", "rbmk_ctrl_set_color");
		}
		return Collections.emptyList();
	}

	public static Map<String, DataValue> getQueryData(TileEntityRBMKBase te) {
		Map<String, DataValue> data = new HashMap<String, DataValue>();
		data.put("heat", new DataValueFloat((float) te.heat));
		data.put("RSIM_feed", new DataValueFloat(te.reasimWater));
		data.put("RSIM_steam", new DataValueFloat(te.reasimSteam));

		if(te instanceof TileEntityRBMKBoiler) {
			TileEntityRBMKBoiler b = (TileEntityRBMKBoiler) te;
			data.put("feed", new DataValueFloat((float) b.feed.getFill()));
			data.put("steam", new DataValueFloat((float) b.steam.getFill()));
			data.put("steamType", new DataValueString(b.steam.getTankType().getName()));
		}

		if(te instanceof TileEntityRBMKControl) {
			TileEntityRBMKControl c = (TileEntityRBMKControl) te;
			data.put("level", new DataValueFloat((float) (c.level * 100.0D)));
			data.put("targetLevel", new DataValueFloat((float) (c.targetLevel * 100.0D)));
		}

		if(te instanceof TileEntityRBMKControlManual) {
			TileEntityRBMKControlManual cm = (TileEntityRBMKControlManual) te;
			if(cm.color != null) {
				data.put("color", new DataValueFloat(cm.color.ordinal()));
			}
		}

		if(te instanceof TileEntityRBMKCooler) {
			TileEntityRBMKCooler cooler = (TileEntityRBMKCooler) te;
			FluidTank[] tanks = cooler.getAllTanks();
			if(tanks != null && tanks.length >= 2) {
				data.put("t0_fluidType", new DataValueString(tanks[0].getTankType().getName()));
				data.put("t0_fluidAmount", new DataValueFloat(tanks[0].getFill()));
				data.put("t1_fluidType", new DataValueString(tanks[1].getTankType().getName()));
				data.put("t1_fluidAmount", new DataValueFloat(tanks[1].getFill()));
			}
		}

		if(te instanceof TileEntityRBMKHeater) {
			TileEntityRBMKHeater h = (TileEntityRBMKHeater) te;
			data.put("t0_fluidType", new DataValueString(h.feed.getTankType().getName()));
			data.put("t0_fluidAmount", new DataValueFloat((float) h.feed.getFill()));
			data.put("t1_fluidType", new DataValueString(h.steam.getTankType().getName()));
			data.put("t1_fluidAmount", new DataValueFloat((float) h.steam.getFill()));
		}

		if(te instanceof TileEntityRBMKOutgasser) {
			TileEntityRBMKOutgasser o = (TileEntityRBMKOutgasser) te;
			data.put("gas", new DataValueFloat(o.gas.getFill()));
			data.put("progress", new DataValueFloat((float) o.progress));
			data.put("maxProgress", new DataValueFloat((float) TileEntityRBMKOutgasser.duration));
		}

		if(te instanceof TileEntityRBMKRod) {
			TileEntityRBMKRod rodTe = (TileEntityRBMKRod) te;
			data.put("enrichment", new DataValueFloat(0.0F));
			data.put("xenon", new DataValueFloat(0.0F));
			data.put("c_heat", new DataValueFloat(0.0F));
			data.put("c_coreHeat", new DataValueFloat(0.0F));
			data.put("c_maxHeat", new DataValueFloat(0.0F));

			if(rodTe.slots != null && rodTe.slots.length > 0 && rodTe.slots[0] != null && rodTe.slots[0].getItem() instanceof ItemRBMKRod) {
				ItemStack stack = rodTe.slots[0];
				ItemRBMKRod rod = (ItemRBMKRod) stack.getItem();
				data.put("enrichment", new DataValueFloat((float) ItemRBMKRod.getEnrichment(stack)));
				data.put("xenon", new DataValueFloat((float) ItemRBMKRod.getPoison(stack)));
				data.put("c_heat", new DataValueFloat((float) ItemRBMKRod.getHullHeat(stack)));
				data.put("c_coreHeat", new DataValueFloat((float) ItemRBMKRod.getCoreHeat(stack)));
				data.put("c_maxHeat", new DataValueFloat((float) rod.meltingPoint));
			}
		}

		return data;
	}

	public static void receiveEvent(TileEntityRBMKBase te, BlockPos from, ControlEvent e) {
		if(!(te instanceof TileEntityRBMKControlManual)) {
			return;
		}
		TileEntityRBMKControlManual cm = (TileEntityRBMKControlManual) te;
		if("rbmk_ctrl_set_level".equals(e.name)) {
			DataValue v = e.vars.get("level");
			if(v != null) {
				cm.setTarget(Math.min(1.0D, Math.max(0.0D, v.getNumber() / 100.0D)));
				cm.markDirty();
			}
		} else if("rbmk_ctrl_set_color".equals(e.name)) {
			DataValue v = e.vars.get("color");
			if(v != null) {
				RBMKColor[] vals = RBMKColor.values();
				cm.color = vals[Math.floorMod((int) v.getNumber(), vals.length)];
				cm.markDirty();
			}
		}
	}
}
