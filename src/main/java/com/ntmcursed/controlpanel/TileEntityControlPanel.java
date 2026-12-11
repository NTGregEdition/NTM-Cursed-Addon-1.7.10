package com.ntmcursed.controlpanel;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.net.CursedNet;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

public class TileEntityControlPanel extends TileEntity implements IControllable, IControlReceiver, IGUIProvider, IInventory, LeafiaPacketReceiver, IPersistentNBT {

	public ControlPanel panel;
	public BlockControlPanelType panelType = BlockControlPanelType.CUSTOM_PANEL;

	private final ItemStack[] slots = new ItemStack[1];
	private Block skin = null;
	private int skinMeta = 0;

	private boolean loaded = false;

	private final int[] redstoneInputPower = new int[6];
	private final int[] redstoneInputWeak = new int[6];
	private final int[] redstoneInputStrong = new int[6];
	private final int[] redstoneOutputWeak = new int[6];
	private final int[] redstoneOutputStrong = new int[6];
	private final int[] redstoneOutputWeakPending = new int[6];
	private final int[] redstoneOutputStrongPending = new int[6];
	private final Deque<RedstoneInputSnapshot> pendingRedstoneInputSnapshots = new ArrayDeque<RedstoneInputSnapshot>();
	private RedstoneInputSnapshot activeRedstoneInputSnapshot;
	private int redstoneOutputCollectionDepth = 0;

	public TileEntityControlPanel() {
		this.panel = new ControlPanel(this, 0.25F, (float) Math.toRadians(20), 0, 0, 0.25F, 0);
		Arrays.fill(redstoneInputPower, -1);
		Arrays.fill(redstoneInputWeak, -1);
		Arrays.fill(redstoneInputStrong, -1);
	}

	public Block getSkin() {
		return skin;
	}

	public int getSkinMeta() {
		return skinMeta;
	}

	public void setSkin(Block block, int meta) {
		this.skin = block;
		this.skinMeta = block == null ? 0 : meta;
	}

	public void onPanelRestoredFromItem() {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		if (!loaded) {
			ensureLoaded();
			return;
		}
		subscribeAllLinks();
		reinitializePanelState();
		if (hasAnyRedstoneOutput()) {
			notifyRedstoneNeighbors();
		}
	}

	private void ensureLoaded() {
		if (loaded || worldObj == null) {
			return;
		}
		loaded = true;
		if (!worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
			subscribeAllLinks();
			reinitializePanelState();
			if (hasAnyRedstoneOutput()) {
				notifyRedstoneNeighbors();
			}
		} else {
			updateTransform();
			LeafiaPacket._validate(this);
		}
	}

	private void subscribeAllLinks() {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		ControlEventSystem system = ControlEventSystem.get(worldObj);
		for (Control c : panel.controls) {
			for (BlockPos b : c.taggedLinks.values()) {
				system.subscribeTo(this, b);
			}
		}
	}

	private void unsubscribeAllLinks() {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		ControlEventSystem system = ControlEventSystem.get(worldObj);
		for (Control c : panel.controls) {
			for (BlockPos b : c.taggedLinks.values()) {
				system.unsubscribeFrom(this, b);
			}
		}
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) {
			return;
		}
		if (!loaded) {
			ensureLoaded();
		}
		if (!worldObj.isRemote) {
			captureRedstoneInputChanges();
			dispatchPendingRedstoneInputEvents(false);
		}
		panel.update();
		if (!worldObj.isRemote && !panel.changedVars.isEmpty()) {
			markDirty();
			CursedNet.wrapper.sendToAllAround(
					new ControlPanelUpdatePacket(getControlPos(), panel.changedVars),
					new NetworkRegistry.TargetPoint(worldObj.provider.dimensionId, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, 128)
			);
		}
	}

	@Override
	public void invalidate() {
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		loaded = false;
		super.invalidate();
	}

	@Override
	public void onChunkUnload() {
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		loaded = false;
		super.onChunkUnload();
	}

	@SideOnly(Side.CLIENT)
	public void updateTransform() {
		Matrix4f mat = new Matrix4f();

		int meta = getBlockMetadata();
		boolean isDown = ((meta >> 2) & 1) > 0;
		boolean isUp = ((meta >> 3) & 1) > 0;

		if (isUp) {
			mat.translate(new Vector3f(0.5F, panel.height, 0.5F));
			rotateByMetadata(mat, meta);
			mat.rotate(-panel.angle, new Vector3f(0, 0, 1));
			mat.rotate((float) Math.toRadians(90), new Vector3f(0, 1, 0));
		} else if (isDown) {
			mat.translate(new Vector3f(0.5F, 1 - panel.height, 0.5F));
			rotateByMetadata(mat, meta);
			mat.rotate((float) Math.toRadians(180), new Vector3f(1, 0, 0));
			mat.rotate(-panel.angle, new Vector3f(0, 0, 1));
			mat.rotate((float) Math.toRadians(90), new Vector3f(0, 1, 0));
		} else {
			mat.translate(new Vector3f(0.5F, 0, 0.5F));
			rotateByMetadata(mat, meta);
			mat.rotate((float) Math.toRadians(-90), new Vector3f(1, 0, 0));
			mat.rotate((float) Math.toRadians(-90), new Vector3f(0, 0, 1));
			mat.translate(new Vector3f(0, panel.height - 0.5F, 0.5F));
			mat.rotate((float) Math.toRadians(-180), new Vector3f(0, 1, 0));
			mat.rotate(panel.angle, new Vector3f(1, 0, 0));
		}

		mat.scale(new Vector3f(0.1F, 0.1F, 0.1F));
		mat.translate(new Vector3f(0.5F, 0, 0.5F));
		panel.setTransform(mat);
	}

	@SideOnly(Side.CLIENT)
	private static void rotateByMetadata(Matrix4f mat, int meta) {
		switch ((meta & 3) + 2) {
			case 4:
				mat.rotate((float) Math.toRadians(180), new Vector3f(0, 1, 0));
				break;
			case 2:
				mat.rotate((float) Math.toRadians(90), new Vector3f(0, 1, 0));
				break;
			case 3:
				mat.rotate((float) Math.toRadians(270), new Vector3f(0, 1, 0));
				break;
			default:
				break;
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setTag("panel", panel.writeToNBT(new NBTTagCompound()));
		if (skin != null) {
			Object regName = Block.blockRegistry.getNameForObject(skin);
			if (regName != null) {
				compound.setString("skin", regName.toString());
				compound.setInteger("skinMeta", skinMeta);
			}
		}
		NBTTagCompound weakOutput = new NBTTagCompound();
		NBTTagCompound strongOutput = new NBTTagCompound();
		for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
			weakOutput.setInteger(facing.name(), redstoneOutputWeak[facing.ordinal()]);
			strongOutput.setInteger(facing.name(), redstoneOutputStrong[facing.ordinal()]);
		}
		compound.setTag("redstoneWeakOut", weakOutput);
		compound.setTag("redstoneStrongOut", strongOutput);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		skin = null;
		skinMeta = 0;
		if (compound.hasKey("skin")) {
			skin = Block.getBlockFromName(compound.getString("skin"));
			skinMeta = compound.getInteger("skinMeta");
		}
		panel.readFromNBT(compound.getCompoundTag("panel"));
		NBTTagCompound weakOutput = compound.getCompoundTag("redstoneWeakOut");
		NBTTagCompound strongOutput = compound.getCompoundTag("redstoneStrongOut");
		for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
			redstoneOutputWeak[facing.ordinal()] = clampRedstoneStrength(weakOutput.getInteger(facing.name()));
			redstoneOutputStrong[facing.ordinal()] = clampRedstoneStrength(strongOutput.getInteger(facing.name()));
		}
		if (worldObj != null && worldObj.isRemote) {
			updateTransform();
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		}
	}

	@Override
	public void writeNBT(NBTTagCompound nbtTagCompound) {
		if (skin != null) {
			Object regName = Block.blockRegistry.getNameForObject(skin);
			if (regName != null) {
				nbtTagCompound.setString("skin", regName.toString());
				nbtTagCompound.setInteger("skinMeta", skinMeta);
			}
		}
		nbtTagCompound.setTag("panel", panel.writeToNBT(new NBTTagCompound()));
	}

	@Override
	public void readNBT(NBTTagCompound nbtTagCompound) {
		skin = null;
		skinMeta = 0;
		if (nbtTagCompound.hasKey("skin")) {
			skin = Block.getBlockFromName(nbtTagCompound.getString("skin"));
			skinMeta = nbtTagCompound.getInteger("skinMeta");
		}
		panel.readFromNBT(nbtTagCompound.getCompoundTag("panel"));
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound tag = new NBTTagCompound();
		this.writeToNBT(tag);
		return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
		this.readFromNBT(pkt.func_148857_g());
	}

	@Override
	public String getPacketIdentifier() {
		return "CTRL_PNL";
	}

	public void sendSkinPackets() {
		writeSkin(LeafiaPacket._start(this)).__sendToAffectedClients();
	}

	public LeafiaPacket writeSkin(LeafiaPacket packet) {
		if (skin != null) {
			Object regName = Block.blockRegistry.getNameForObject(skin);
			packet.__write(0, regName != null ? regName.toString() : null);
			packet.__write(1, skinMeta);
		} else {
			packet.__write(0, null);
			packet.__write(1, 0);
		}
		return packet;
	}

	@Override
	public double affectionRange() {
		return 256;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0) {
			skin = value == null ? null : Block.getBlockFromName(value.toString());
			if (worldObj != null) {
				worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
			}
		} else if (key == 1) {
			skinMeta = value instanceof Integer ? ((Integer) value).intValue() : 0;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		writeSkin(LeafiaPacket._start(this)).__sendToClient(plr);
	}

	@Override
	public void receiveEvent(BlockPos from, ControlEvent e) {
		if ("setGlobalVar".equals(e.name)) {
			DataValue nameVal = e.vars.get("name");
			if (nameVal != null) {
				String varName = nameVal.toString();
				if (panel.globalVars.containsKey(varName)) {
					DataValue val = e.vars.get("value");
					if (val != null) {
						if (panel.globalVars.get(varName) instanceof DataValueFloat) {
							panel.globalVars.put(varName, new DataValueFloat(val.getNumber()));
						} else {
							panel.globalVars.put(varName, val);
						}
					}
				}
			}
		}
		panel.receiveEvent(from, e);
	}

	@Override
	public List<String> getInEvents() {
		return Arrays.asList("setGlobalVar", "tick");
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
	public boolean hasPermission(EntityPlayer player) {
		return true;
	}

	@Override
	public void receiveControl(EntityPlayer player, NBTTagCompound data) {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		if (data.hasKey("full_set")) {
			markDirty();
			unsubscribeAllLinks();
			this.panel.readFromNBT(data);
			subscribeAllLinks();
			reinitializePanelState();
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
			CursedNet.wrapper.sendToAllAround(
					new ControlPanelUpdatePacket(getControlPos(), data),
					new NetworkRegistry.TargetPoint(worldObj.provider.dimensionId, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, 128)
			);
		} else if (data.hasKey("click_control")) {
			int idx = data.getInteger("click_control");
			if (idx >= 0 && idx < panel.controls.size()) {
				ControlEvent evt = ControlEvent.readFromNBT(data);
				panel.receiveDirectEvent(panel.controls.get(idx), evt);
			}
		}
	}

	public void captureRedstoneInputChanges() {
		captureRedstoneInputChanges(false);
	}

	private void captureRedstoneInputChanges(boolean forceEventDispatch) {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}

		int[] nextPower = Arrays.copyOf(redstoneInputPower, redstoneInputPower.length);
		int[] nextWeak = Arrays.copyOf(redstoneInputWeak, redstoneInputWeak.length);
		int[] nextStrong = Arrays.copyOf(redstoneInputStrong, redstoneInputStrong.length);
		List<ForgeDirection> changedFaces = new ArrayList<ForgeDirection>();

		for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
			int idx = facing.ordinal();
			int nx = xCoord + facing.offsetX;
			int ny = yCoord + facing.offsetY;
			int nz = zCoord + facing.offsetZ;
			int effectivePower = 0;
			int weakPower = 0;
			int strongPower = 0;
			if (worldObj.blockExists(nx, ny, nz)) {
				Block neighborBlock = worldObj.getBlock(nx, ny, nz);
				effectivePower = worldObj.getIndirectPowerLevelTo(nx, ny, nz, idx);
				weakPower = neighborBlock.isProvidingWeakPower(worldObj, nx, ny, nz, idx);
				strongPower = neighborBlock.isProvidingStrongPower(worldObj, nx, ny, nz, idx);
			}

			boolean changed = effectivePower != redstoneInputPower[idx]
					|| weakPower != redstoneInputWeak[idx]
					|| strongPower != redstoneInputStrong[idx];
			nextPower[idx] = effectivePower;
			nextWeak[idx] = weakPower;
			nextStrong[idx] = strongPower;
			if (changed || forceEventDispatch) {
				changedFaces.add(facing);
			}
		}

		System.arraycopy(nextPower, 0, redstoneInputPower, 0, redstoneInputPower.length);
		System.arraycopy(nextWeak, 0, redstoneInputWeak, 0, redstoneInputWeak.length);
		System.arraycopy(nextStrong, 0, redstoneInputStrong, 0, redstoneInputStrong.length);
		for (ForgeDirection facing : changedFaces) {
			pendingRedstoneInputSnapshots.addLast(new RedstoneInputSnapshot(facing, nextPower, nextWeak, nextStrong));
		}
	}

	private static ControlEvent createRedstoneInputEvent(ForgeDirection facing, int effectivePower, int weakPower, int strongPower) {
		return ControlEvent.newEvent("redstone_input")
				.setVar("facing", facing)
				.setVar("power", effectivePower)
				.setVar("weak", weakPower)
				.setVar("strong", strongPower)
				.setVar("isPowered", effectivePower > 0)
				.setVar("isWeaklyPowered", weakPower > 0)
				.setVar("isStronglyPowered", strongPower > 0);
	}

	private void dispatchPendingRedstoneInputEvents(boolean clearOutputsFirst) {
		if (worldObj == null || worldObj.isRemote || pendingRedstoneInputSnapshots.isEmpty()) {
			return;
		}

		beginRedstoneOutputCollection(clearOutputsFirst);
		try {
			BlockPos controlPos = getControlPos();
			while (!pendingRedstoneInputSnapshots.isEmpty()) {
				activeRedstoneInputSnapshot = pendingRedstoneInputSnapshots.removeFirst();
				panel.receiveEvent(controlPos, activeRedstoneInputSnapshot.toControlEvent());
			}
		} finally {
			activeRedstoneInputSnapshot = null;
			finishRedstoneOutputCollection();
		}
	}

	private void reinitializePanelState() {
		if (worldObj == null || worldObj.isRemote) {
			return;
		}

		pendingRedstoneInputSnapshots.clear();
		beginRedstoneOutputCollection(true);
		try {
			for (Control control : panel.controls) {
				control.receiveEvent(ControlEvent.newEvent("initialize"));
			}
			captureRedstoneInputChanges(true);
			dispatchPendingRedstoneInputEvents(false);
		} finally {
			finishRedstoneOutputCollection();
		}
	}

	public int getWeakRedstoneOutput(ForgeDirection facing) {
		int idx = facing.ordinal();
		return idx >= 0 && idx < redstoneOutputWeak.length ? redstoneOutputWeak[idx] : 0;
	}

	public int getStrongRedstoneOutput(ForgeDirection facing) {
		int idx = facing.ordinal();
		return idx >= 0 && idx < redstoneOutputStrong.length ? redstoneOutputStrong[idx] : 0;
	}

	private void notifyRedstoneNeighbors() {
		if (worldObj == null) {
			return;
		}
		Block block = getBlockType();
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, block);
		for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
			worldObj.notifyBlocksOfNeighborChange(xCoord + facing.offsetX, yCoord + facing.offsetY, zCoord + facing.offsetZ, block);
		}
	}

	private boolean hasAnyRedstoneOutput() {
		for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
			if (redstoneOutputWeak[facing.ordinal()] > 0 || redstoneOutputStrong[facing.ordinal()] > 0) {
				return true;
			}
		}
		return false;
	}

	public void beginRedstoneOutputCollection() {
		beginRedstoneOutputCollection(false);
	}

	public void beginRedstoneOutputCollection(boolean clearPending) {
		if (redstoneOutputCollectionDepth++ == 0) {
			if (clearPending) {
				Arrays.fill(redstoneOutputWeakPending, 0);
				Arrays.fill(redstoneOutputStrongPending, 0);
			} else {
				System.arraycopy(redstoneOutputWeak, 0, redstoneOutputWeakPending, 0, redstoneOutputWeak.length);
				System.arraycopy(redstoneOutputStrong, 0, redstoneOutputStrongPending, 0, redstoneOutputStrong.length);
			}
		}
	}

	public void finishRedstoneOutputCollection() {
		if (redstoneOutputCollectionDepth == 0) {
			return;
		}
		if (--redstoneOutputCollectionDepth == 0) {
			applyRedstoneOutputs(redstoneOutputWeakPending, redstoneOutputStrongPending);
		}
	}

	public int getRedstoneInputPower(ForgeDirection facing) {
		if (activeRedstoneInputSnapshot != null) {
			return activeRedstoneInputSnapshot.getPower(facing);
		}
		int idx = facing.ordinal();
		return (idx < 0 || idx >= redstoneInputPower.length || redstoneInputPower[idx] < 0) ? 0 : redstoneInputPower[idx];
	}

	public int getRedstoneInputWeak(ForgeDirection facing) {
		if (activeRedstoneInputSnapshot != null) {
			return activeRedstoneInputSnapshot.getWeak(facing);
		}
		int idx = facing.ordinal();
		return (idx < 0 || idx >= redstoneInputWeak.length || redstoneInputWeak[idx] < 0) ? 0 : redstoneInputWeak[idx];
	}

	public int getRedstoneInputStrong(ForgeDirection facing) {
		if (activeRedstoneInputSnapshot != null) {
			return activeRedstoneInputSnapshot.getStrong(facing);
		}
		int idx = facing.ordinal();
		return (idx < 0 || idx >= redstoneInputStrong.length || redstoneInputStrong[idx] < 0) ? 0 : redstoneInputStrong[idx];
	}

	public void setWeakRedstoneOutput(ForgeDirection facing, int strength) {
		int idx = facing.ordinal();
		if (idx < 0 || idx >= redstoneOutputWeak.length) {
			return;
		}
		int clamped = clampRedstoneStrength(strength);
		if (redstoneOutputCollectionDepth > 0) {
			redstoneOutputWeakPending[idx] = clamped;
			return;
		}
		int[] weakOutputs = Arrays.copyOf(redstoneOutputWeak, redstoneOutputWeak.length);
		weakOutputs[idx] = clamped;
		applyRedstoneOutputs(weakOutputs, redstoneOutputStrong);
	}

	public void setStrongRedstoneOutput(ForgeDirection facing, int strength) {
		int idx = facing.ordinal();
		if (idx < 0 || idx >= redstoneOutputStrong.length) {
			return;
		}
		int clamped = clampRedstoneStrength(strength);
		if (redstoneOutputCollectionDepth > 0) {
			redstoneOutputStrongPending[idx] = clamped;
			return;
		}
		int[] strongOutputs = Arrays.copyOf(redstoneOutputStrong, redstoneOutputStrong.length);
		strongOutputs[idx] = clamped;
		applyRedstoneOutputs(redstoneOutputWeak, strongOutputs);
	}

	private void applyRedstoneOutputs(int[] weakOutputs, int[] strongOutputs) {
		boolean changed = false;
		for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
			int idx = facing.ordinal();
			int weak = clampRedstoneStrength(weakOutputs[idx]);
			int strong = clampRedstoneStrength(strongOutputs[idx]);
			if (redstoneOutputWeak[idx] != weak) {
				redstoneOutputWeak[idx] = weak;
				changed = true;
			}
			if (redstoneOutputStrong[idx] != strong) {
				redstoneOutputStrong[idx] = strong;
				changed = true;
			}
		}
		if (changed) {
			markDirty();
			notifyRedstoneNeighbors();
		}
	}

	private static int clampRedstoneStrength(int strength) {
		return Math.max(0, Math.min(15, strength));
	}

	public float[] getBox() {
		float baseSizeX = 1 - (panel.b_off + panel.d_off);
		float baseSizeY = 1 - (panel.a_off + panel.c_off);

		double base_hyp = 1 / Math.cos(Math.abs(panel.angle));
		double panel_hyp = baseSizeY / Math.cos(Math.abs(panel.angle));

		float box_width = 10;
		float box_height = (float) (base_hyp * 10);
		float minX = (-box_width / 2) + (panel.d_off * box_width);
		float minY = (-box_height / 2) + (panel.a_off * box_height);

		return new float[] { minX, minY, minX + baseSizeX * 10, (float) (minY + panel_hyp * 10) };
	}

	public AxisAlignedBB getBoundingBox(int meta) {
		boolean isUp = ((meta >> 3) & 1) > 0;
		boolean isDown = ((meta >> 2) & 1) > 0;
		ForgeDirection facing = ForgeDirection.getOrientation((meta & 3) + 2);
		return getBoundingBox(isUp, isDown, facing);
	}

	public AxisAlignedBB getBoundingBox(boolean isUp, boolean isDown, ForgeDirection facing) {
		AxisAlignedBB defAABB;
		float height1 = ControlPanel.getSlopeHeightFromZ(1 - panel.c_off, panel.height, -panel.angle);
		float height0 = ControlPanel.getSlopeHeightFromZ(panel.a_off, panel.height, -panel.angle);

		if (isUp) {
			defAABB = makeSortedAABB(panel.d_off, 0, panel.a_off, 1 - panel.b_off, Math.max(height0, height1), 1 - panel.c_off);
		} else if (isDown) {
			defAABB = makeSortedAABB(1 - panel.d_off, 1, panel.a_off, panel.b_off, 1 - Math.max(height0, height1), 1 - panel.c_off);
		} else {
			defAABB = makeSortedAABB(panel.d_off, 1 - panel.a_off, 0, 1 - panel.b_off, panel.c_off, Math.max(height0, height1));
		}
		return rotateAABB(defAABB, facing);
	}

	public static AxisAlignedBB rotateAABB(AxisAlignedBB box, ForgeDirection facing) {
		switch (facing) {
			case NORTH:
				return makeSortedAABB(1 - box.minX, box.minY, 1 - box.maxZ, 1 - box.maxX, box.maxY, 1 - box.minZ);
			case SOUTH:
				return box;
			case EAST:
				return makeSortedAABB(box.minZ, box.minY, 1 - box.minX, box.maxZ, box.maxY, 1 - box.maxX);
			case WEST:
				return makeSortedAABB(1 - box.minZ, box.minY, box.minX, 1 - box.maxZ, box.maxY, box.maxX);
			default:
				return box;
		}
	}

	private static AxisAlignedBB makeSortedAABB(double x1, double y1, double z1, double x2, double y2, double z2) {
		return AxisAlignedBB.getBoundingBox(
				Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2),
				Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2)
		);
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 1, zCoord + 1);
	}

	@Override
	public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new ContainerControlEdit(player.inventory, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public GuiScreen provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new GuiControlEdit(player.inventory, this);
	}

	// IInventory (1-slot Multi-Detonator linker slot)

	@Override
	public int getSizeInventory() {
		return slots.length;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return slot >= 0 && slot < slots.length ? slots[slot] : null;
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		if (slot < 0 || slot >= slots.length || slots[slot] == null) {
			return null;
		}
		if (slots[slot].stackSize <= amount) {
			ItemStack stack = slots[slot];
			slots[slot] = null;
			markDirty();
			return stack;
		}
		ItemStack split = slots[slot].splitStack(amount);
		if (slots[slot].stackSize == 0) {
			slots[slot] = null;
		}
		markDirty();
		return split;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		if (slot < 0 || slot >= slots.length || slots[slot] == null) {
			return null;
		}
		ItemStack stack = slots[slot];
		slots[slot] = null;
		return stack;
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
		markDirty();
	}

	@Override
	public String getInventoryName() {
		return "container.controlPanel";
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
	public boolean isUseableByPlayer(EntityPlayer player) {
		if (worldObj == null || worldObj.getTileEntity(xCoord, yCoord, zCoord) != this) {
			return false;
		}
		return player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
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

	private static final class RedstoneInputSnapshot {
		private final ForgeDirection changedFace;
		private final int[] powerByFace;
		private final int[] weakByFace;
		private final int[] strongByFace;

		private RedstoneInputSnapshot(ForgeDirection changedFace, int[] powerByFace, int[] weakByFace, int[] strongByFace) {
			this.changedFace = changedFace;
			this.powerByFace = Arrays.copyOf(powerByFace, powerByFace.length);
			this.weakByFace = Arrays.copyOf(weakByFace, weakByFace.length);
			this.strongByFace = Arrays.copyOf(strongByFace, strongByFace.length);
		}

		private int getPower(ForgeDirection facing) {
			int idx = facing.ordinal();
			return (idx < 0 || idx >= powerByFace.length) ? 0 : Math.max(0, powerByFace[idx]);
		}

		private int getWeak(ForgeDirection facing) {
			int idx = facing.ordinal();
			return (idx < 0 || idx >= weakByFace.length) ? 0 : Math.max(0, weakByFace[idx]);
		}

		private int getStrong(ForgeDirection facing) {
			int idx = facing.ordinal();
			return (idx < 0 || idx >= strongByFace.length) ? 0 : Math.max(0, strongByFace[idx]);
		}

		private ControlEvent toControlEvent() {
			return createRedstoneInputEvent(changedFace, getPower(changedFace), getWeak(changedFace), getStrong(changedFace));
		}
	}
}
