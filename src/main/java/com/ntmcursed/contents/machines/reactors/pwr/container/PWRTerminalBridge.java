package com.ntmcursed.contents.machines.reactors.pwr.container;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlTE;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.llib.group.LeafiaSet;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * Bridges {@link TileEntity} terminals (such as {@code PWRTerminalTE}) and {@code PWRData} cores
 * into {@link IPWRTerminalCore} without brittle compile-time field coupling.
 */
public final class PWRTerminalBridge {

	private PWRTerminalBridge() {
	}

	public static IPWRTerminalCore fromTerminal(TileEntity terminal) {
		if (terminal == null) {
			return null;
		}
		if (terminal instanceof IPWRTerminalCore) {
			return (IPWRTerminalCore) terminal;
		}
		Object rawCore = invokeNoArg(terminal, "getLinkedCoreDiagnosis");
		if (rawCore == null) {
			rawCore = invokeNoArg(terminal, "getCoreByCorePos");
		}
		if (rawCore == null) {
			rawCore = invokeNoArg(terminal, "getCore");
		}
		if (rawCore == null) {
			return null;
		}
		if (rawCore instanceof IPWRTerminalCore) {
			return (IPWRTerminalCore) rawCore;
		}
		return new ReflectedPWRCore(terminal, rawCore);
	}

	private static Object invokeNoArg(Object target, String name) {
		try {
			Method m = target.getClass().getMethod(name);
			m.setAccessible(true);
			return m.invoke(target);
		} catch (Throwable ignored) {
			return null;
		}
	}

	private static Object readField(Object target, String name) {
		Class<?> c = target.getClass();
		while (c != null) {
			try {
				Field f = c.getDeclaredField(name);
				f.setAccessible(true);
				return f.get(target);
			} catch (NoSuchFieldException e) {
				c = c.getSuperclass();
			} catch (Throwable ignored) {
				return null;
			}
		}
		return null;
	}

	private static BlockPos toBlockPos(Object posObj) {
		if (posObj instanceof BlockPos) {
			return (BlockPos) posObj;
		}
		if (posObj == null) {
			return null;
		}
		Object xObj = invokeNoArg(posObj, "getX");
		Object yObj = invokeNoArg(posObj, "getY");
		Object zObj = invokeNoArg(posObj, "getZ");
		if (xObj instanceof Number && yObj instanceof Number && zObj instanceof Number) {
			return new BlockPos(((Number) xObj).intValue(), ((Number) yObj).intValue(), ((Number) zObj).intValue());
		}
		xObj = readField(posObj, "x");
		yObj = readField(posObj, "y");
		zObj = readField(posObj, "z");
		if (xObj instanceof Number && yObj instanceof Number && zObj instanceof Number) {
			return new BlockPos(((Number) xObj).intValue(), ((Number) yObj).intValue(), ((Number) zObj).intValue());
		}
		return null;
	}

	private static Set<BlockPos> readPosSet(Object rawSet) {
		LeafiaSet<BlockPos> out = new LeafiaSet<BlockPos>();
		if (rawSet instanceof Collection) {
			for (Object elem : (Collection<?>) rawSet) {
				BlockPos bp = toBlockPos(elem);
				if (bp != null) {
					out.add(bp);
				}
			}
		}
		return out;
	}

	public static BlockPos computeLocalPos(TileEntity terminal, BlockPos worldPos) {
		World world = terminal.getWorldObj();
		int meta = world != null ? world.getBlockMetadata(terminal.xCoord, terminal.yCoord, terminal.zCoord) : 3;
		int rx = worldPos.getX() - terminal.xCoord;
		int ry = worldPos.getY() - terminal.yCoord;
		int rz = worldPos.getZ() - terminal.zCoord;
		// BlockMachineBase facing metadata: 2=NORTH, 3=SOUTH, 4=WEST, 5=EAST
		// PWRData.terminal_toLocal flips facing to opposite inward vector
		switch (meta) {
			case 2: // front NORTH -> inward SOUTH
				return new BlockPos(-rx, ry, -rz);
			case 4: // front WEST -> inward EAST
				return new BlockPos(rz, ry, -rx);
			case 5: // front EAST -> inward WEST
				return new BlockPos(-rz, ry, rx);
			case 3: // front SOUTH -> inward NORTH
			default:
				return new BlockPos(rx, ry, rz);
		}
	}

	private static class SlotArrayInventory implements IInventory {
		private final ItemStack[] slots;
		private final TileEntity owner;
		private final Object rawCore;
		private final String name;

		SlotArrayInventory(ItemStack[] slots, TileEntity owner, Object rawCore, String name) {
			this.slots = slots;
			this.owner = owner;
			this.rawCore = rawCore;
			this.name = name;
		}

		@Override
		public int getSizeInventory() {
			return slots.length;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			return (slot >= 0 && slot < slots.length) ? slots[slot] : null;
		}

		@Override
		public ItemStack decrStackSize(int slot, int count) {
			if (slot < 0 || slot >= slots.length || slots[slot] == null) {
				return null;
			}
			ItemStack stack;
			if (slots[slot].stackSize <= count) {
				stack = slots[slot];
				slots[slot] = null;
			} else {
				stack = slots[slot].splitStack(count);
				if (slots[slot].stackSize == 0) {
					slots[slot] = null;
				}
			}
			markDirtyForSlot(slot);
			return stack;
		}

		@Override
		public ItemStack getStackInSlotOnClosing(int slot) {
			if (slot >= 0 && slot < slots.length && slots[slot] != null) {
				ItemStack stack = slots[slot];
				slots[slot] = null;
				return stack;
			}
			return null;
		}

		@Override
		public void setInventorySlotContents(int slot, ItemStack stack) {
			if (slot < 0 || slot >= slots.length) {
				return;
			}
			slots[slot] = stack;
			if (stack != null && stack.stackSize > getInventoryStackLimit()) {
				stack.stackSize = getInventoryStackLimit();
			}
			markDirtyForSlot(slot);
		}

		private void markDirtyForSlot(int slot) {
			markDirty();
			if (slot == 0 && rawCore != null && slots[0] != null) {
				try {
					Method m = rawCore.getClass().getDeclaredMethod("updateCoolantTypeFromItem", ItemStack.class);
					m.setAccessible(true);
					m.invoke(rawCore, slots[0]);
				} catch (Throwable ignored) {
				}
			}
		}

		@Override
		public String getInventoryName() {
			return name;
		}

		@Override
		public boolean hasCustomInventoryName() {
			return false;
		}

		@Override
		public int getInventoryStackLimit() {
			return 64;
		}

		@Override
		public void markDirty() {
			if (owner != null) {
				owner.markDirty();
			}
		}

		@Override
		public boolean isUseableByPlayer(EntityPlayer player) {
			return owner == null || !owner.isInvalid();
		}

		@Override
		public void openInventory() {
		}

		@Override
		public void closeInventory() {
		}

		@Override
		public boolean isItemValidForSlot(int slot, ItemStack stack) {
			return true;
		}
	}

	private static final class ReflectedPWRCore implements IPWRTerminalCore {
		private final TileEntity terminal;
		private final Object rawCore;
		private IInventory cachedResourceInventory;

		ReflectedPWRCore(TileEntity terminal, Object rawCore) {
			this.terminal = terminal;
			this.rawCore = rawCore;
		}

		@Override
		public World getWorld() {
			Object w = invokeNoArg(rawCore, "getWorld");
			if (w instanceof World) {
				return (World) w;
			}
			TileEntity comp = getCompanion();
			return comp != null ? comp.getWorldObj() : terminal.getWorldObj();
		}

		@Override
		public TileEntity getCompanion() {
			Object comp = readField(rawCore, "companion");
			return comp instanceof TileEntity ? (TileEntity) comp : terminal;
		}

		@Override
		public boolean isCoreValidFor(TileEntity entity) {
			if (entity == null || entity.isInvalid()) {
				return false;
			}
			TileEntity comp = getCompanion();
			if (comp == null || comp.isInvalid()) {
				return false;
			}
			Object currentCore = invokeNoArg(entity, "getCore");
			if (currentCore == null) {
				currentCore = invokeNoArg(entity, "getCoreByCorePos");
			}
			if (currentCore != null && currentCore != rawCore) {
				return false;
			}
			Object compCore = invokeNoArg(comp, "getCore");
			return compCore == null || compCore == rawCore;
		}

		@Override
		public Object getRemoteToken() {
			Object rc = readField(rawCore, "remoteContainer");
			if (rc != null) {
				return rc;
			}
			Object rs = readField(rawCore, "remoteSize");
			return rs != null ? rs : rawCore;
		}

		@Override
		public IInventory getResourceInventory() {
			if (cachedResourceInventory != null) {
				return cachedResourceInventory;
			}
			Object rc = readField(rawCore, "resourceContainer");
			if (rc instanceof IInventory) {
				cachedResourceInventory = (IInventory) rc;
				return cachedResourceInventory;
			}
			if (rc instanceof ItemStack[]) {
				cachedResourceInventory = new SlotArrayInventory((ItemStack[]) rc, getCompanion(), rawCore, "pwr.resources");
				return cachedResourceInventory;
			}
			TileEntity comp = getCompanion();
			if (comp instanceof IInventory) {
				cachedResourceInventory = (IInventory) comp;
				return cachedResourceInventory;
			}
			cachedResourceInventory = new InventoryBasic("pwr.resources", false, 3);
			return cachedResourceInventory;
		}

		@Override
		public FluidTank[] getTanks() {
			Object t = readField(rawCore, "tanks");
			if (t instanceof FluidTank[]) {
				return (FluidTank[]) t;
			}
			return new FluidTank[0];
		}

		@Override
		public int getCompression() {
			Object c = readField(rawCore, "compression");
			return c instanceof Number ? ((Number) c).intValue() : 0;
		}

		@Override
		public int getWarnTicks() {
			Object w = readField(rawCore, "warnTicks");
			return w instanceof Number ? ((Number) w).intValue() : 0;
		}

		@Override
		public double getMasterControl() {
			Object m = readField(rawCore, "masterControl");
			return m instanceof Number ? ((Number) m).doubleValue() : 0.0D;
		}

		@Override
		public double getControlDemand(String name) {
			Object mapObj = readField(rawCore, "controlDemand");
			if (mapObj instanceof Map) {
				Object v = ((Map<?, ?>) mapObj).get(name);
				if (v instanceof Number) {
					return ((Number) v).doubleValue();
				}
			}
			return 0.0D;
		}

		@Override
		public Set<BlockPos> getProjectionPositions() {
			return readPosSet(readField(rawCore, "projection"));
		}

		@Override
		public Set<BlockPos> getControlPositions() {
			return readPosSet(readField(rawCore, "controls"));
		}

		@Override
		public Set<BlockPos> getFuelPositions() {
			Object res = invokeNoArg(rawCore, "getProjectionFuelAndControlPositions");
			if (res instanceof Pair) {
				Set<BlockPos> fuels = readPosSet(((Pair<?, ?>) res).getKey());
				if (!fuels.isEmpty()) {
					return fuels;
				}
			}
			return scanProjection(true);
		}

		@Override
		public Set<BlockPos> getProjectionControlPositions() {
			Object res = invokeNoArg(rawCore, "getProjectionFuelAndControlPositions");
			if (res instanceof Pair) {
				Set<BlockPos> ctrls = readPosSet(((Pair<?, ?>) res).getValue());
				if (!ctrls.isEmpty()) {
					return ctrls;
				}
			}
			return scanProjection(false);
		}

		private Set<BlockPos> scanProjection(boolean wantFuels) {
			LeafiaSet<BlockPos> result = new LeafiaSet<BlockPos>();
			World world = getWorld();
			if (world == null) {
				return result;
			}
			for (BlockPos pos : getProjectionPositions()) {
				Block block = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
				TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
				String blockName = block.getClass().getSimpleName();
				String teName = te != null ? te.getClass().getSimpleName() : "";
				boolean isControl = (te instanceof PWRControlTE)
						|| block == Wave2PwrCoreRegistrar.PWR.reactor_control
						|| "PWRControlBlock".equals(blockName);
				boolean isFuel = !isControl && ("PWRElementBlock".equals(blockName) || "PWRElementTE".equals(teName));
				if (wantFuels ? isFuel : isControl) {
					result.add(pos);
				}
			}
			return result;
		}

		@Override
		public IInventory getElementInventory(BlockPos fuelPos) {
			World world = getWorld();
			if (world == null || fuelPos == null) {
				return null;
			}
			TileEntity te = world.getTileEntity(fuelPos.getX(), fuelPos.getY(), fuelPos.getZ());
			if (te == null) {
				return null;
			}
			if (te instanceof IInventory) {
				return (IInventory) te;
			}
			Object inv = readField(te, "inventory");
			if (inv instanceof IInventory) {
				return (IInventory) inv;
			}
			if (inv instanceof ItemStack[]) {
				return new SlotArrayInventory((ItemStack[]) inv, te, null, "pwr.element");
			}
			Object slots = readField(te, "slots");
			if (slots instanceof ItemStack[]) {
				return new SlotArrayInventory((ItemStack[]) slots, te, null, "pwr.element");
			}
			return null;
		}

		@Override
		public BlockPos terminalToLocal(TileEntity term, BlockPos worldPos) {
			return computeLocalPos(term, worldPos);
		}

		@Override
		public void sendRodControlPacket(String nameOrNull, double level) {
			TileEntity comp = getCompanion();
			if (comp == null) {
				return;
			}
			NBTTagCompound data = new NBTTagCompound();
			if (nameOrNull != null) {
				data.setString("name", nameOrNull);
			}
			data.setDouble("level", level);
			LeafiaPacket._start(comp).__write(30, data).__sendToServer();
		}

		@Override
		public void sendCompressionPacket(int nextCompression) {
			TileEntity comp = getCompanion();
			if (comp == null) {
				return;
			}
			LeafiaPacket._start(comp).__write(29, Integer.valueOf(nextCompression)).__sendToServer();
		}
	}
}
