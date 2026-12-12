package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.computer;

import com.hbm.util.Tuple.Triplet;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRAssignableEntity;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementTE;
import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import cpw.mods.fml.common.Optional;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Optional.InterfaceList({
	@Optional.Interface(iface = "li.cil.oc.api.network.SimpleComponent", modid = "OpenComputers")
})
public class PWRComputerTE extends PWRAssignableEntity implements SimpleComponent, IControllable {
	@Override
	public String getPacketIdentifier() {
		return "PWR_COMPUTER";
	}

	@Override
	@Optional.Method(modid = "OpenComputers")
	public String getComponentName() {
		return "pwr";
	}

	@Callback
	@Optional.Method(modid = "OpenComputers")
	public Object[] getControl(Context context, Arguments args) {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			String name = args.checkString(0);
			if (core.controlDemand.containsKey(name)) {
				return new Object[]{core.controlDemand.get(name) * 100};
			}
		}
		return new Object[]{null};
	}

	@Callback
	@Optional.Method(modid = "OpenComputers")
	public Object[] setControl(Context context, Arguments args) {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			String name = args.checkString(0);
			double value = MathHelper.clamp_double(args.checkDouble(1) / 100, 0, 1);
			if (!core.controlDemand.containsKey(name)) {
				boolean exists = false;
				for (BlockPos pos : core.controls) {
					TileEntity entity = worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
					if (entity instanceof PWRControlTE && ((PWRControlTE) entity).name.equals(name)) {
						exists = true;
						break;
					}
				}
				if (!exists) {
					return new Object[]{};
				}
			}
			core.controlDemand.put(name, value);
			core.manipulateRod(name);
			core.sendControlPositions();
		}
		return new Object[]{};
	}

	@Callback
	@Optional.Method(modid = "OpenComputers")
	public Object[] getMasterControl(Context context, Arguments args) {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return new Object[]{core.masterControl * 100};
		}
		return new Object[]{null};
	}

	@Callback
	@Optional.Method(modid = "OpenComputers")
	public Object[] setMasterControl(Context context, Arguments args) {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			core.masterControl = MathHelper.clamp_double(args.checkDouble(0) / 100, 0, 1);
			core.manipulateRod(null);
			core.sendControlPositions();
		}
		return new Object[]{};
	}

	@Callback(doc = "Returns lowest fuel temperature, highest fuel temperature, and average fuel temperature in order.")
	@Optional.Method(modid = "OpenComputers")
	public Object[] getFuelTemperatures(Context context, Arguments args) {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			Triplet<Double, Double, Double> temps = getTemperatures(core);
			return new Object[]{temps.getX(), temps.getY(), temps.getZ()};
		}
		return new Object[]{20, 20, 0};
	}

	@Callback(doc = "Returns coolant tank fill, hot coolant tank fill, and emergency buffer fill in order.")
	@Optional.Method(modid = "OpenComputers")
	public Object[] getTankFills(Context context, Arguments args) {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return new Object[]{core.tanks[0].getFill(), core.tanks[1].getFill(), core.tanks[2].getFill()};
		}
		return new Object[]{0, 0, 0};
	}

	@Callback(doc = "Returns coolant tank capacity, hot coolant tank capacity, and emergency buffer capacity in order.")
	@Optional.Method(modid = "OpenComputers")
	public Object[] getTankCapacities(Context context, Arguments args) {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return new Object[]{core.tanks[0].getMaxFill(), core.tanks[1].getMaxFill(), core.tanks[2].getMaxFill()};
		}
		return new Object[]{0, 0, 0};
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		PWRData core = getCoreByCorePos();
		if (core == null) return;
		if ("pwr_computer_set_master".equals(e.name) && e.vars.containsKey("level")) {
			core.masterControl = MathHelper.clamp_double(e.vars.get("level").getNumber() / 100, 0, 1);
			core.manipulateRod(null);
			core.sendControlPositions();
		} else if ("pwr_computer_set_level".equals(e.name) && e.vars.containsKey("name") && e.vars.containsKey("level")) {
			String name = e.vars.get("name").toString();
			double value = MathHelper.clamp_double(e.vars.get("level").getNumber() / 100, 0, 1);
			if (!core.controlDemand.containsKey(name)) {
				boolean exists = false;
				for (BlockPos pos : core.controls) {
					TileEntity entity = worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
					if (entity instanceof PWRControlTE && ((PWRControlTE) entity).name.equals(name)) {
						exists = true;
						break;
					}
				}
				if (!exists) return;
			}
			core.controlDemand.put(name, value);
			core.manipulateRod(name);
			core.sendControlPositions();
		}
	}

	@Override
	public List<String> getInEvents() {
		return Arrays.asList("pwr_computer_set_master", "pwr_computer_set_level");
	}

	Triplet<Double, Double, Double> getTemperatures(PWRData core) {
		boolean firstMin = true;
		boolean firstMax = true;
		double min = 20;
		double max = 20;
		double avg = 0;
		double divide = 0;
		for (BlockPos fuel : core.fuels) {
			TileEntity te = worldObj.getTileEntity(fuel.getX(), fuel.getY(), fuel.getZ());
			if (te instanceof PWRElementTE) {
				ItemStack rod = ((PWRElementTE) te).getStackInSlot(0);
				if (rod != null && rod.getItem() instanceof LeafiaRodItem) {
					NBTTagCompound compound = rod.getTagCompound();
					double heat = (compound != null && compound.hasKey("heat")) ? compound.getDouble("heat") : 20;
					divide++;
					avg += heat;
					if (firstMin) {
						min = heat;
						firstMin = false;
					} else {
						min = Math.min(heat, min);
					}
					if (firstMax) {
						max = heat;
						firstMax = false;
					} else {
						max = Math.max(heat, max);
					}
				}
			}
		}
		if (divide > 0) {
			avg /= divide;
		}
		return new Triplet<Double, Double, Double>(min, max, avg);
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		PWRData core = getCoreByCorePos();
		map.put("master_level", new DataValueFloat(0));
		map.put("temp_lowest", new DataValueFloat(20));
		map.put("temp_highest", new DataValueFloat(20));
		map.put("temp_average", new DataValueFloat(0));
		map.put("tank_coolant", new DataValueFloat(0));
		map.put("tank_hotcoolant", new DataValueFloat(0));
		map.put("tank_e_buffer", new DataValueFloat(0));
		map.put("capacity_coolant", new DataValueFloat(0));
		map.put("capacity_hotcoolant", new DataValueFloat(0));
		map.put("capacity_e_buffer", new DataValueFloat(0));
		if (core != null) {
			map.put("master_level", new DataValueFloat((float) (core.masterControl * 100)));
			Triplet<Double, Double, Double> temps = getTemperatures(core);
			map.put("temp_lowest", new DataValueFloat(temps.getX().floatValue()));
			map.put("temp_highest", new DataValueFloat(temps.getY().floatValue()));
			map.put("temp_average", new DataValueFloat(temps.getZ().floatValue()));
			map.put("tank_coolant", new DataValueFloat(core.tanks[0].getFill()));
			map.put("tank_hotcoolant", new DataValueFloat(core.tanks[1].getFill()));
			map.put("tank_e_buffer", new DataValueFloat(core.tanks[2].getFill()));
			map.put("capacity_coolant", new DataValueFloat(core.tanks[0].getMaxFill()));
			map.put("capacity_hotcoolant", new DataValueFloat(core.tanks[1].getMaxFill()));
			map.put("capacity_e_buffer", new DataValueFloat(core.tanks[2].getMaxFill()));
		}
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

	@Override
	public void validate() {
		super.validate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
		}
	}

	@Override
	public void invalidate() {
		super.invalidate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
	}
}
