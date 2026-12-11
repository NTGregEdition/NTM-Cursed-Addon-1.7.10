package com.ntmcursed.dfc.tile;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort.PortDef;
import com.hbm.tileentity.TilePortShapes;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.DfcAim;
import com.ntmcursed.dfc.IDfcComponent;
import com.ntmcursed.dfc.gui.ContainerDfcPart;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/** Shared plumbing of the addon's own DFC parts: aim, sync, GUI hookup and the control packet permission check. */
public abstract class TileDfcBase extends TileEntityMachineBase implements IDfcComponent, IGUIProvider, IControlReceiver {

	protected final DfcAim aim = new DfcAim();
	protected PortDef[] cachedPorts;

	protected TileDfcBase(int slotCount) {
		super(slotCount);
	}

	@Override
	public DfcAim dfcAim() {
		return aim;
	}

	public PortDef[] getPorts() {
		if(cachedPorts == null) cachedPorts = TilePortShapes.around(xCoord, yCoord, zCoord);
		return cachedPorts;
	}

	/** Client half of every tick: finds the core while the server reports a beam, then lets the proxy run looped sounds. */
	protected final void tickClient() {
		if(aim.beamActive) aim.findCore(this, CursedConfig.dfcComponentRange);
		CursedAddon.proxy.tickComponentClient(this, this);
	}

	@Override
	public boolean hasPermission(EntityPlayer player) {
		return player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 256.0D;
	}

	/** x/y pairs of the machine's inventory slots in the GUI, one pair per slot. */
	public int[] slotLayout() {
		return new int[0];
	}

	/** Top edge of the player inventory in the GUI; the hotbar sits 58 below it. */
	public int inventoryTop() {
		return 88;
	}

	@Override
	public Container provideContainer(int id, EntityPlayer player, World world, int x, int y, int z) {
		return new ContainerDfcPart(player.inventory, this);
	}

	@Override
	public Object provideGUI(int id, EntityPlayer player, World world, int x, int y, int z) {
		return CursedAddon.proxy.partGui(player, this);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		aim.readFromNBT(nbt);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		aim.writeToNBT(nbt);
	}

	@Override
	public void serialize(ByteBuf buf) {
		super.serialize(buf);
		aim.serialize(buf);
	}

	@Override
	public void deserialize(ByteBuf buf) {
		super.deserialize(buf);
		aim.deserialize(buf);
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return TileEntity.INFINITE_EXTENT_AABB;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public double getMaxRenderDistanceSquared() {
		return 65536.0D;
	}
}
