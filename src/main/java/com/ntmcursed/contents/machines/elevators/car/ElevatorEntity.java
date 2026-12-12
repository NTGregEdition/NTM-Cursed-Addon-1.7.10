package com.ntmcursed.contents.machines.elevators.car;

import api.hbm.block.IToolable.ToolType;
import com.hbm.blocks.BlockDummyable;
import com.hbm.items.tool.ItemTooling;
import com.hbm.util.EnumUtil;
import com.hbm.util.Tuple.Triplet;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.ElevatorClientPacket;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.ElevatorServerPacket;
import com.ntmcursed.contents.machines.elevators.EvBuffer;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.contents.machines.elevators.EvShaftNeo;
import com.ntmcursed.contents.machines.elevators.car.chips.EvChipBase;
import com.ntmcursed.contents.machines.elevators.car.chips.EvChipItem;
import com.ntmcursed.contents.machines.elevators.car.styles.EvStyleItem;
import com.ntmcursed.contents.machines.elevators.car.styles.EvStyleItem.StyleType;
import com.ntmcursed.contents.machines.elevators.car.styles.EvWallBase;
import com.ntmcursed.contents.machines.elevators.car.styles.panels.ElevatorPanelBase;
import com.ntmcursed.contents.machines.elevators.car.styles.panels.EvGenericDoorBase;
import com.ntmcursed.contents.machines.elevators.car.styles.panels.S6Door;
import com.ntmcursed.contents.machines.elevators.floors.EvFloor;
import com.ntmcursed.contents.machines.elevators.floors.EvFloorTE;
import com.ntmcursed.contents.machines.elevators.items.radio.EvRadioItem;
import com.ntmcursed.contents.machines.elevators.items.radio.EvRadioItem.ElevatorMusic;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import com.ntmcursed.unsorted.IEntityCustomCollision;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class ElevatorEntity extends Entity implements IEntityMultiPart, IEntityCustomCollision {
	// DataWatcher IDs 10..24 (within 1.7.10 max 31; Entity uses 0..1)
	public static final int STYLE_FLOOR = 10;
	public static final int STYLE_CEILING = 11;
	public static final int STYLE_FRONT = 12;
	public static final int STYLE_LEFT = 13;
	public static final int STYLE_BACK = 14;
	public static final int STYLE_RIGHT = 15;
	public static final int[] styleParams = new int[]{
			STYLE_FLOOR, STYLE_CEILING, STYLE_FRONT, STYLE_LEFT, STYLE_BACK, STYLE_RIGHT
	};
	public static final int FLOOR = 16;
	public static final int FLOOR_DISPLAY = 17;
	public static final int ARROW = 18;
	public static final int DOOR_IN = 19;
	public static final int DOOR_OUT = 20;
	public static final int PULLEY_X = 21;
	public static final int PULLEY_Y = 22;
	public static final int PULLEY_Z = 23;
	public static final int MUSIC = 24;

	private static final ForgeDirection[] HORIZONTALS = new ForgeDirection[]{
			ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.NORTH, ForgeDirection.EAST
	};

	public static final String[] ALLOWED_DIGITS = new String[]{
			"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "-", "L", "R", "B", "E"
	};

	public static boolean isDigitAllowed(String s) {
		for (String allowedDigit : ALLOWED_DIGITS) {
			if (allowedDigit.equals(s)) return true;
		}
		return false;
	}

	public NBTTagCompound loadData = null;
	public final Map<Integer, String> specialDisplayFloors = new HashMap<Integer, String>();
	public BlockPos lastLight = new BlockPos(0, 0, 0);
	public boolean doorOpen = false;
	public boolean down = false;
	public HashSet<Integer> targetFloors = new HashSet<Integer>();
	public int timeSinceStart = 0;
	public double targetHeight = -1;
	public boolean braking = false;
	public int parkFloor = 1;
	public boolean parking = false;

	public EvPulleyTE pulley = null;
	public HashSet<String> enabledButtons = new HashSet<String>();
	public HashMap<String, Integer> clickedButtons = new HashMap<String, Integer>();
	public EvChipBase controller = null;
	private String curController = "";
	public List<ElevatorButton> buttons = new ArrayList<ElevatorButton>();
	public final CabinInventory inventory;
	public static ElevatorEntity lastEntityEw;

	public boolean shouldUpdateItems = true;
	public HashMap<String, List<HitSrf>> surfaces = new HashMap<String, List<HitSrf>>();
	private int lastPanelCount = 0;
	private final String[] localLastWalls = new String[4];
	private boolean sync = true;
	private Boolean lightState = null;
	private Object musicWrapper;
	private int lastMusic = -1;

	public ElevatorEntity(World worldIn) {
		super(worldIn);
		this.inventory = new CabinInventory();
		this.setSize(36.0F / 16.0F, (worldIn != null && worldIn.isRemote) ? 0.1F : 2.5F);
		updateHitSurfaces();
	}

	@Override
	protected void entityInit() {
		this.dataWatcher.addObject(STYLE_FLOOR, "");
		this.dataWatcher.addObject(STYLE_CEILING, "");
		this.dataWatcher.addObject(STYLE_FRONT, "");
		this.dataWatcher.addObject(STYLE_LEFT, "");
		this.dataWatcher.addObject(STYLE_BACK, "");
		this.dataWatcher.addObject(STYLE_RIGHT, "");
		this.dataWatcher.addObject(FLOOR, 1);
		this.dataWatcher.addObject(FLOOR_DISPLAY, "1");
		this.dataWatcher.addObject(ARROW, 1);
		this.dataWatcher.addObject(DOOR_IN, 0.0F);
		this.dataWatcher.addObject(DOOR_OUT, 0.0F);
		this.dataWatcher.addObject(PULLEY_X, 0);
		this.dataWatcher.addObject(PULLEY_Y, -1);
		this.dataWatcher.addObject(PULLEY_Z, 0);
		this.dataWatcher.addObject(MUSIC, -1);
	}

	public String getDataString(int id) {
		return this.dataWatcher.getWatchableObjectString(id);
	}

	public Integer getDataInteger(int id) {
		return this.dataWatcher.getWatchableObjectInt(id);
	}

	public Float getDataFloat(int id) {
		return this.dataWatcher.getWatchableObjectFloat(id);
	}

	public void setDataString(int id, String value) {
		this.dataWatcher.updateObject(id, value != null ? value : "");
	}

	public void setDataInteger(int id, int value) {
		this.dataWatcher.updateObject(id, value);
	}

	public void setDataFloat(int id, float value) {
		this.dataWatcher.updateObject(id, value);
	}

	public HashSet<Integer> getTargetFloorsFromEnabledButtons() {
		HashSet<Integer> floors = new HashSet<Integer>();
		for (String id : enabledButtons) {
			if (id.startsWith("floor")) {
				try {
					floors.add(Integer.parseInt(id.substring(5)));
				} catch (NumberFormatException ignored) {
				}
			}
		}
		return floors;
	}

	public boolean isOnTargetFloor() {
		int floor = getDataInteger(FLOOR);
		for (Integer targetFloor : targetFloors) {
			if (targetFloor == floor) return true;
		}
		return false;
	}

	public Integer getNextFloor(boolean down) {
		int floor = getDataInteger(FLOOR);
		Integer nextFloor = null;
		for (Integer targetFloor : targetFloors) {
			if (targetFloor == floor && !braking) continue;
			if (!down) {
				if (targetFloor >= floor) {
					nextFloor = (nextFloor == null) ? targetFloor : Math.min(nextFloor, targetFloor);
				}
			} else {
				if (targetFloor <= floor) {
					nextFloor = (nextFloor == null) ? targetFloor : Math.max(nextFloor, targetFloor);
				}
			}
		}
		return nextFloor;
	}

	public Integer getNextFloor() {
		return getNextFloor(down);
	}

	public boolean isFloorOnReverseDirection() {
		int floor = getDataInteger(FLOOR);
		for (Integer targetFloor : targetFloors) {
			if (targetFloor == floor && !braking) continue;
			if (!down) {
				if (targetFloor < floor) return true;
			} else {
				if (targetFloor > floor) return true;
			}
		}
		return false;
	}

	@Nullable
	public Integer getFloorAtPos(BlockPos pos) {
		for (int i = 0; i < HORIZONTALS.length; i++) {
			ForgeDirection dir = HORIZONTALS[i];
			int fx = pos.getX() + dir.offsetX;
			int fy = pos.getY() + dir.offsetY;
			int fz = pos.getZ() + dir.offsetZ;
			if (worldObj.getBlock(fx, fy, fz) instanceof EvFloor) {
				TileEntity te = worldObj.getTileEntity(fx, fy, fz);
				if (te instanceof EvFloorTE) {
					return ((EvFloorTE) te).floor;
				}
			}
		}
		return null;
	}

	public Map<Integer, Integer> getFloorsInRange(int offset) {
		Map<Integer, Integer> map = new HashMap<Integer, Integer>();
		int sig = (int) Math.signum(offset);
		for (int i = 0; i <= Math.abs(offset); i++) {
			BlockPos pos = new BlockPos(posX, posY + 0.5D + i * sig, posZ);
			Integer floor = getFloorAtPos(pos);
			if (floor != null) {
				map.put(floor, pos.getY());
			}
		}
		return map;
	}

	public boolean isEnd(boolean down) {
		int floor = getDataInteger(FLOOR);
		for (ElevatorButton btn : buttons) {
			if (btn instanceof FloorButton) {
				FloorButton fb = (FloorButton) btn;
				if (fb.floor > floor && !down) return false;
				if (fb.floor < floor && down) return false;
			}
		}
		return true;
	}

	public Triplet<Integer, Integer, Integer> getMusic() {
		int upMusic = -1;
		int downMusic = -1;
		int idleMusic = -1;
		ItemStack stack = inventory.getStackInSlot(7);
		if (stack != null && stack.getItem() instanceof EvRadioItem) {
			if (stack.hasTagCompound()) {
				NBTTagCompound tag = stack.getTagCompound();
				try {
					if (tag != null && tag.hasKey("up")) {
						upMusic = ElevatorMusic.valueOf(tag.getString("up")).ordinal();
					}
				} catch (IllegalArgumentException ignored) {
				}
				try {
					if (tag != null && tag.hasKey("down")) {
						downMusic = ElevatorMusic.valueOf(tag.getString("down")).ordinal();
					}
				} catch (IllegalArgumentException ignored) {
				}
				try {
					if (tag != null && tag.hasKey("idle")) {
						idleMusic = ElevatorMusic.valueOf(tag.getString("idle")).ordinal();
					}
				} catch (IllegalArgumentException ignored) {
				}
			}
		}
		return new Triplet<Integer, Integer, Integer>(upMusic, downMusic, idleMusic);
	}

	@Nullable
	public EvPulleyTE getPulley() {
		int py = getDataInteger(PULLEY_Y);
		if (py < 0) return null;
		TileEntity te = worldObj.getTileEntity(getDataInteger(PULLEY_X), py, getDataInteger(PULLEY_Z));
		if (te instanceof EvPulleyTE) {
			return (EvPulleyTE) te;
		}
		return null;
	}

	public void findPulley() {
		if (worldObj.isRemote) {
			EvPulleyTE synced = getPulley();
			if (synced != null) {
				pulley = synced;
				return;
			}
		}
		int bx = MathHelper.floor_double(posX);
		int bz = MathHelper.floor_double(posZ);
		for (int i = MathHelper.floor_double(posY); i < 255; i++) {
			TileEntity te = worldObj.getTileEntity(bx, i, bz);
			if (te instanceof EvPulleyTE) {
				pulley = (EvPulleyTE) te;
				if (!worldObj.isRemote) {
					setDataInteger(PULLEY_X, te.xCoord);
					setDataInteger(PULLEY_Y, te.yCoord);
					setDataInteger(PULLEY_Z, te.zCoord);
				}
				break;
			}
		}
	}

	@Override
	public World func_82194_d() {
		return worldObj;
	}

	@Override
	public boolean attackEntityFromPart(EntityDragonPart part, DamageSource source, float damage) {
		return false;
	}

	public List<ElevatorPanelBase> getPanels() {
		List<ElevatorPanelBase> list = new ArrayList<ElevatorPanelBase>();
		for (int i = 0; i < 4; i++) {
			ElevatorPanelBase panel = getPanel(i);
			if (panel != null) {
				list.add(panel);
			}
		}
		return list;
	}

	@Nullable
	public ElevatorPanelBase getPanel(int side) {
		String style = getDataString(styleParams[side + 2]);
		if ("s6door".equals(style) || "skyliftdoor".equals(style)) {
			return new S6Door(side);
		}
		return null;
	}

	@Nullable
	public EvWallBase getWallInstance(int side) {
		ElevatorPanelBase panel = getPanel(side);
		if (panel != null) return panel;
		String style = getDataString(styleParams[side + 2]);
		if (style.isEmpty()) return null;
		return new EvWallBase(side);
	}

	@Override
	public Entity[] getParts() {
		if (!worldObj.isRemote) return super.getParts();
		List<ElevatorPanelBase> panels = getPanels();
		if (panels.size() != lastPanelCount) {
			lastPanelCount = panels.size();
			for (int i = 0; i < buttons.size(); i++) {
				buttons.get(i).updateHitboxes();
			}
		}
		List<Entity> collected = new ArrayList<Entity>(buttons.size() * Math.max(1, panels.size()));
		for (int i = 0; i < buttons.size(); i++) {
			ElevatorButton btn = buttons.get(i);
			for (int j = 0; j < btn.hitboxes.size(); j++) {
				EntityDragonPart part = btn.hitboxes.get(j);
				if (part != null) {
					collected.add(part);
				}
			}
		}
		if (collected.isEmpty()) return null;
		return collected.toArray(new Entity[collected.size()]);
	}

	public static class ElevatorButton {
		public int x;
		public int y;
		final ElevatorEntity entity;
		final List<EntityDragonPart> hitboxes = new ArrayList<EntityDragonPart>();
		List<ElevatorPanelBase> panels;
		public String id;

		ElevatorButton(ElevatorEntity elevator, String id, int x, int y) {
			this.entity = elevator;
			this.panels = elevator.getPanels();
			this.id = id;
			this.x = x;
			this.y = y;
			if (elevator.worldObj != null && elevator.worldObj.isRemote) {
				updateHitboxes();
			}
		}

		void updateHitboxes() {
			panels = entity.getPanels();
			hitboxes.clear();
			for (int i = 0; i < panels.size(); i++) {
				hitboxes.add(new EntityDragonPart(entity, "button", 1.0F / 16.0F, 1.0F / 16.0F) {
					@Override
					public boolean interactFirst(EntityPlayer player) {
						return onInteract(player);
					}
				});
			}
		}

		void onUpdate() {
			if (hitboxes.size() != panels.size()) {
				updateHitboxes();
			}
			for (int i = 0; i < panels.size() && i < hitboxes.size(); i++) {
				EntityDragonPart hitbox = hitboxes.get(i);
				ElevatorPanelBase panel = panels.get(i);
				FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ))
						.rotateY(-entity.rotationYaw)
						.rotateY(panel.rotation * 90);
				double offset = 0.5D;
				if (this instanceof FireButton) offset *= -1.0D;
				Vec3 pos = mat.translate(panel.getStaticX() / 16.0D + x / 16.0D + offset / 16.0D, y / 16.0D, -panel.getStaticZ()).position;
				hitbox.setPosition(pos.xCoord, pos.yCoord, pos.zCoord);
				hitbox.onUpdate();
			}
		}

		public boolean onInteract(EntityPlayer player) {
			return entity.onButtonPressed(id, player);
		}
	}

	public static class FloorButton extends ElevatorButton {
		public String label;
		public int floor;

		public FloorButton(ElevatorEntity e, int floor, String label, int x, int y) {
			super(e, "floor" + floor, x, y);
			this.floor = floor;
			this.label = label;
		}
	}

	public static class OpenButton extends ElevatorButton {
		public OpenButton(ElevatorEntity e, int x, int y) {
			super(e, "open", x, y);
		}
	}

	public static class CloseButton extends ElevatorButton {
		public CloseButton(ElevatorEntity e, int x, int y) {
			super(e, "close", x, y);
		}
	}

	public static class BellButton extends ElevatorButton {
		public BellButton(ElevatorEntity e, int x, int y) {
			super(e, "bell", x, y);
		}
	}

	public static class FireButton extends ElevatorButton {
		public FireButton(ElevatorEntity e, int x, int y) {
			super(e, "fire", x, y);
		}
	}

	public boolean onButtonPressed(String id, EntityPlayer player) {
		player.swingItem();
		if (worldObj.isRemote) {
			CursedNetWrapperHelper.sendToServer(ElevatorServerPacket.buttonInteract(this, id));
		}
		return true;
	}

	private static final class CursedNetWrapperHelper {
		static void sendToServer(ElevatorServerPacket packet) {
			com.ntmcursed.net.CursedNet.wrapper.sendToServer(packet);
		}
	}

	void updateController() {
		ItemStack stack = inventory.getStackInSlot(0);
		if (stack != null && stack.getItem() instanceof EvChipItem) {
			EvChipItem chip = (EvChipItem) stack.getItem();
			if (!chip.getChipId().equals(curController)) {
				curController = chip.getChipId();
				controller = chip.getController(this);
			}
		} else {
			curController = "";
			controller = null;
		}
	}

	void updateWallParameters() {
		for (int i = 1; i < 7; i++) {
			String style = "";
			ItemStack stack = inventory.getStackInSlot(i);
			if (stack != null && stack.getItem() instanceof EvStyleItem) {
				style = ((EvStyleItem) stack.getItem()).getStyleId();
			}
			setDataString(styleParams[i - 1], style);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean isInRangeToRender3d(double camX, double camY, double camZ) {
		double dx = this.posX - camX;
		double dy = this.posY - camY;
		double dz = this.posZ - camZ;
		return dx * dx + dy * dy + dz * dz < 128.0D * 128.0D;
	}

	@Override
	public boolean interactFirst(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() instanceof ItemTooling) {
			ToolType toolType = ToolType.getType(held);
			if (toolType == ToolType.SCREWDRIVER) {
				player.swingItem();
				if (worldObj.isRemote) {
					lastEntityEw = this;
				} else {
					player.openGui(CursedAddon.instance, Wave3ElevatorRegistrar.guiIdCabin, worldObj, this.getEntityId(), 0, 0);
				}
				return true;
			} else if (toolType == ToolType.HAND_DRILL) {
				if (this.isEntityAlive() && !worldObj.isRemote) {
					ItemStack stacc = new ItemStack(Wave3ElevatorRegistrar.ev_spawn);
					NBTTagCompound tag = new NBTTagCompound();
					NBTTagCompound entityData = new NBTTagCompound();
					writeEntityToNBT(entityData);
					entityData.removeTag("enableds");
					entityData.removeTag("chipData");
					entityData.removeTag("parkFloor");
					entityData.removeTag("floor");
					tag.setTag("configuration", entityData);
					stacc.setTagCompound(tag);
					entityDropItem(stacc, 0.0F);
					for (int i = 0; i < inventory.getSizeInventory(); i++) {
						inventory.setInventorySlotContents(i, null);
					}
					this.setDead();
				}
				return true;
			}
		}
		return false;
	}

	void updateHitSurfaces() {
		surfaces.clear();
		HitSrf floorSrf = new HitSrf(new FiaMatrix().rotateX(90), -15.0D / 16.0D, -15.0D / 16.0D, 15.0D / 16.0D, 15.0D / 16.0D, 3.0D / 16.0D).setType(-1);
		HitSrf ceilingSrf = new HitSrf(new FiaMatrix().rotateX(-90).translateWorld(0.0D, 36.0D / 16.0D, 0.0D), -15.0D / 16.0D, -15.0D / 16.0D, 15.0D / 16.0D, 15.0D / 16.0D, 3.0D).setType(1);
		surfaces.put("floor", java.util.Collections.singletonList(floorSrf));
		surfaces.put("ceiling", java.util.Collections.singletonList(ceilingSrf));
		for (int i = 0; i < 4; i++) {
			EvWallBase wall = getWallInstance(i);
			if (wall != null) {
				List<HitSrf> srfs = wall.getHitSurfaces();
				for (int j = 0; j < srfs.size(); j++) {
					HitSrf srf = srfs.get(j);
					srf.mat = new FiaMatrix().rotateY(90 * i).travel(srf.mat);
				}
				surfaces.put("wall" + i, srfs);
			}
		}
	}

	void updateDoorCollisions() {
		boolean open = getDataFloat(DOOR_IN) > 0;
		for (int i = 0; i < 4; i++) {
			EvWallBase wall = getWallInstance(i);
			if (wall instanceof EvGenericDoorBase) {
				if (hasExteriorDoor(i)) {
					List<HitSrf> srfs = surfaces.get("wall" + i);
					if (srfs != null && !srfs.isEmpty()) {
						srfs.get(0).enabled = !open;
					}
				}
			}
		}
	}

	public boolean hasExteriorDoor(int side) {
		FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(posX, posY + 0.5D, posZ)).rotateY(side * 90 - rotationYaw);
		Vec3 posVec = mat.translate(0.0D, 0.0D, -1.0D).position;
		BlockPos pos = new BlockPos(posVec.xCoord, posVec.yCoord, posVec.zCoord);
		if (worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ()) instanceof EvFloor) {
			return worldObj.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ()) >= 12;
		}
		return false;
	}

	public static class HitSrf {
		public FiaMatrix mat;
		public double x0;
		public double x1;
		public double y0;
		public double y1;
		double depth;
		public boolean enabled = true;
		public int type = 0; // 0 = wall, -1 = floor, 1 = ceiling

		public HitSrf(FiaMatrix mat, double x0, double y0, double x1, double y1, double depth) {
			this.mat = mat;
			this.x0 = x0;
			this.x1 = x1;
			this.y0 = y0;
			this.y1 = y1;
			this.depth = depth;
		}

		public HitSrf setType(int t) {
			this.type = t;
			return this;
		}
	}

	public static Vec3 collideVector(Vec3 pt, Vec3 vel, double length, HitSrf srf, double x, double y, double z, double yaw) {
		FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(x, y, z)).rotateY(-yaw).travel(srf.mat).translate(0.0D, 0.0D, srf.depth / 2.0D);
		FiaMatrix relative = mat.toObjectSpace(new FiaMatrix(pt));
		if (relative.getX() < srf.x0) return null;
		if (relative.getX() > srf.x1) return null;
		if (relative.getY() < srf.y0) return null;
		if (relative.getY() > srf.y1) return null;
		if (relative.getZ() < 0 && relative.getZ() > -srf.depth / 2.0D - length) {
			return mat.toWorldSpace(new FiaMatrix(Vec3.createVectorHelper(relative.getX(), relative.getY(), -srf.depth / 2.0D - length))).position;
		} else if (relative.getZ() > 0 && relative.getZ() < srf.depth / 2.0D + length) {
			return mat.toWorldSpace(new FiaMatrix(Vec3.createVectorHelper(relative.getX(), relative.getY(), srf.depth / 2.0D + length))).position;
		}
		return null;
	}

	public static Vec3 killVelocity(Vec3 velocity, HitSrf srf, double yaw) {
		FiaMatrix mat = new FiaMatrix().rotateY(-yaw).rotateAlong(srf.mat);
		FiaMatrix relative = mat.toObjectSpace(new FiaMatrix(velocity));
		return mat.toWorldSpace(new FiaMatrix(Vec3.createVectorHelper(relative.getX(), relative.getY(), 0.0D))).position;
	}

	public void processEntity(Entity e) {
		AxisAlignedBB selfBox = this.boundingBox;
		if (selfBox != null) {
			AxisAlignedBB expanded = selfBox.expand(0.0D, -Math.min(0.0D, motionY) * 4.0D - e.height, 0.0D);
			if (expanded.isVecInside(Vec3.createVectorHelper(e.posX, e.posY, e.posZ))) {
				e.fallDistance = 0.0F;
				e.setPosition(e.posX + motionX, e.posY + motionY, e.posZ + motionZ);
				if (e.posY < posY + motionY) {
					e.setPosition(e.posX, posY + motionY, e.posZ);
					setMotion(e, e.motionX, Math.max(e.motionY, motionY), e.motionZ);
				}
			}
		}
		for (List<HitSrf> srfs : surfaces.values()) {
			for (int i = 0; i < srfs.size(); i++) {
				HitSrf srf = srfs.get(i);
				if (!srf.enabled) continue;
				Vec3 pushed = null;
				if (srf.type == -1) {
					pushed = collideVector(
							Vec3.createVectorHelper(e.posX, e.posY, e.posZ),
							Vec3.createVectorHelper(e.motionX, e.motionY, e.motionZ),
							0.0D, srf, posX, posY, posZ, rotationYaw
					);
				} else if (srf.type == 0) {
					AxisAlignedBB bounding = e.boundingBox;
					double thickness = (bounding.maxX - bounding.minX) / 4.0D + (bounding.maxZ - bounding.minZ) / 4.0D;
					pushed = collideVector(
							Vec3.createVectorHelper(e.posX, e.posY + e.height / 2.0D, e.posZ),
							Vec3.createVectorHelper(e.motionX, e.motionY, e.motionZ),
							thickness, srf, posX, posY, posZ, rotationYaw
					);
					if (pushed != null) {
						pushed = Vec3.createVectorHelper(pushed.xCoord, pushed.yCoord - e.height / 2.0D, pushed.zCoord);
					}
				} else if (srf.type == 1) {
					pushed = collideVector(
							Vec3.createVectorHelper(e.posX, e.posY + e.height, e.posZ),
							Vec3.createVectorHelper(e.motionX, e.motionY, e.motionZ),
							0.0D, srf, posX, posY, posZ, rotationYaw
					);
					if (pushed != null) {
						pushed = Vec3.createVectorHelper(pushed.xCoord, pushed.yCoord - e.height, pushed.zCoord);
					}
				}
				if (pushed != null) {
					e.setPosition(pushed.xCoord, pushed.yCoord, pushed.zCoord);
					Vec3 vel = killVelocity(Vec3.createVectorHelper(e.motionX, e.motionY, e.motionZ), srf, rotationYaw);
					setMotion(e, vel.xCoord, vel.yCoord, vel.zCoord);
				}
			}
		}
	}

	public void setMotion(Entity e, double x, double y, double z) {
		e.motionX = x;
		e.motionY = y;
		e.motionZ = z;
		if (worldObj != null && worldObj.isRemote) {
			e.setVelocity(x, y, z);
		}
	}

	public void setMotion(double x, double y, double z) {
		setMotion(this, x, y, z);
	}

	@Override
	public void onUpdate() {
		if (!worldObj.isRemote) {
			BlockPos newLight = new BlockPos(posX, posY + 1.5D, posZ);
			boolean newLightState = pulley != null && pulley.getPower() >= EvPulleyTE.consumption;
			if (!lastLight.equals(newLight) || lightState == null || !lightState.equals(newLightState)) {
				if (worldObj.getBlock(lastLight.getX(), lastLight.getY(), lastLight.getZ()) instanceof ElevatorLight) {
					worldObj.setBlockToAir(lastLight.getX(), lastLight.getY(), lastLight.getZ());
				}
				lastLight = newLight;
				if (pulley != null && newLightState && worldObj.isAirBlock(lastLight.getX(), lastLight.getY(), lastLight.getZ())) {
					worldObj.setBlock(lastLight.getX(), lastLight.getY(), lastLight.getZ(), Wave3ElevatorRegistrar.elevator_light, 0, 3);
				}
			}
			lightState = newLightState;
		}
		super.onUpdate();
		if (!worldObj.isRemote) {
			if (loadData != null) {
				readEntityFromNBT(loadData);
			}
			loadData = null;
		}
		if (pulley != null && pulley.isInvalid()) {
			pulley = null;
		}
		try {
			if (worldObj.isRemote) {
				if (sync) {
					sync = false;
					CursedNetWrapperHelper.sendToServer(ElevatorServerPacket.syncRequest(this));
				}
				if (pulley == null) {
					findPulley();
				}
				for (int i = 0; i < buttons.size(); i++) {
					buttons.get(i).onUpdate();
				}
				Iterator<Entry<String, Integer>> it = clickedButtons.entrySet().iterator();
				while (it.hasNext()) {
					Entry<String, Integer> entry = it.next();
					int nextVal = entry.getValue() + 1;
					if (nextVal > 4) {
						it.remove();
					} else {
						entry.setValue(nextVal);
					}
				}
				EntityPlayer player = ElevatorNetPackets.clientHooks != null ? ElevatorNetPackets.clientHooks.getClientPlayer() : null;
				if (player != null) {
					processEntity(player);
				}
				moveEntity(motionX, motionY, motionZ);
				boolean updateSurfaces = false;
				for (int i = 0; i < 4; i++) {
					String style = getDataString(styleParams[i + 2]);
					if (!style.equals(localLastWalls[i])) {
						localLastWalls[i] = style;
						updateSurfaces = true;
					}
				}
				if (updateSurfaces) {
					updateHitSurfaces();
				}
				int curMusic = getDataInteger(MUSIC);
				if (lastMusic != curMusic) {
					lastMusic = curMusic;
					if (musicWrapper != null && ElevatorNetPackets.clientHooks != null) {
						ElevatorNetPackets.clientHooks.stopMusic(musicWrapper);
						musicWrapper = null;
					}
				}
				if (curMusic >= 0 && musicWrapper == null && ElevatorNetPackets.clientHooks != null) {
					ElevatorMusic data = EnumUtil.grabEnumSafely(ElevatorMusic.class, curMusic);
					musicWrapper = ElevatorNetPackets.clientHooks.startLoopingMusic(
							worldObj, data.loop, data.end, (float) posX, (float) posY, (float) posZ
					);
				}
				if (musicWrapper != null && ElevatorNetPackets.clientHooks != null) {
					ElevatorNetPackets.clientHooks.updateMusicPosition(musicWrapper, (float) posX, (float) posY, (float) posZ);
				}
			} else {
				if (shouldUpdateItems) {
					updateController();
					updateWallParameters();
					updateHitSurfaces();
					shouldUpdateItems = false;
				}
				if (sync) {
					sync = false;
					ElevatorNetPackets.sendFullSyncToAll(this);
				}
				AxisAlignedBB area = AxisAlignedBB.getBoundingBox(posX - 1.5D, posY - 0.2D, posZ - 1.5D, posX + 1.5D, posY + 2.5D, posZ + 1.5D);
				List<?> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this, area);
				for (int i = 0; i < entities.size(); i++) {
					Entity entity = (Entity) entities.get(i);
					if (!(entity instanceof EntityPlayer)) {
						processEntity(entity);
					} else {
						entity.fallDistance = 0.0F;
					}
				}
				int bufferHeight = -1;
				boolean foundBuffer = false;
				for (int i = -1; i <= 1 && !foundBuffer; i++) {
					for (int j = -1; j <= 1 && !foundBuffer; j++) {
						for (int yo = 0; yo >= -4; yo--) {
							int bx = MathHelper.floor_double(posX + i);
							int by = MathHelper.floor_double(posY - 0.5D + yo);
							int bz = MathHelper.floor_double(posZ + j);
							Block b = worldObj.getBlock(bx, by, bz);
							if (b instanceof EvBuffer) {
								int[] core = ((EvBuffer) b).findCore(worldObj, bx, by, bz);
								if (core != null) {
									foundBuffer = true;
									bufferHeight = core[1] + 3;
									break;
								}
							}
						}
					}
				}
				if (foundBuffer) {
					double dist = posY - bufferHeight;
					double mul = Math.pow(MathHelper.clamp_double(dist / 3.0D, 0.0D, 1.0D), 0.5D);
					if (motionY < 0.0D) {
						motionY *= mul;
					}
				}
				if (pulley == null) {
					findPulley();
					if (pulley == null && !foundBuffer) {
						setMotion(motionX, motionY - 9.8D / 400.0D, motionZ);
					}
				}
				if (pulley != null) {
					boolean guided = false;
					if (pulley.setupDistCabin < 0) {
						pulley.setupDistCabin = pulley.yCoord - posY;
					}
					int cx = MathHelper.floor_double(posX);
					int cy = MathHelper.floor_double(posY + 0.5D);
					int cz = MathHelper.floor_double(posZ);
					for (int i = 0; i < HORIZONTALS.length; i++) {
						ForgeDirection face = HORIZONTALS[i];
						if (worldObj.getBlock(cx + face.offsetX, cy + face.offsetY, cz + face.offsetZ) instanceof EvShaftNeo) {
							guided = true;
							setMotion(0.0D, motionY, 0.0D);
							setPosition(pulley.xCoord + 0.5D, posY, pulley.zCoord + 0.5D);
							break;
						}
					}
					if (!guided) {
						setMotion((pulley.xCoord + 0.5D - posX) / 20.0D, motionY, (pulley.zCoord + 0.5D - posZ) / 20.0D);
					}
				}
				if (controller != null) {
					controller.passiveTick();
				}
				if (pulley != null && pulley.elevator != null && pulley.counterweight != null && pulley.getPower() >= EvPulleyTE.consumption) {
					if (controller != null) {
						controller.onUpdate();
					}
				} else {
					setDataInteger(MUSIC, -1);
					if (pulley != null) {
						motionY = 0.0D;
					}
				}
				int floor = getDataInteger(FLOOR);
				if (specialDisplayFloors.containsKey(floor)) {
					setDataString(FLOOR_DISPLAY, specialDisplayFloors.get(floor));
				} else {
					setDataString(FLOOR_DISPLAY, Integer.toString(floor));
				}
				if (pulley != null && pulley.counterweight == null) {
					setDataString(FLOOR_DISPLAY, "Er");
				}
				double prevSpeedSq = motionX * motionX + motionY * motionY + motionZ * motionZ;
				moveEntity(motionX, motionY, motionZ);
				if (isCollided && Math.sqrt(prevSpeedSq) > 15.0D / 20.0D) {
					if (!foundBuffer) {
						worldObj.createExplosion(null, posX, posY, posZ, 3.0F, true);
						for (int i = 0; i < inventory.getSizeInventory(); i++) {
							ItemStack stack = inventory.getStackInSlot(i);
							if (stack != null) {
								EntityItem item = entityDropItem(stack, 0.0F);
								if (item != null) {
									setMotion(item, worldObj.rand.nextGaussian() * 0.5D, worldObj.rand.nextGaussian() * 0.5D, worldObj.rand.nextGaussian() * 0.5D);
								}
								inventory.setInventorySlotContents(i, null);
							}
						}
						setDead();
						return;
					}
				}
				int ex = MathHelper.floor_double(posX);
				int ey = MathHelper.floor_double(posY + 0.5D);
				int ez = MathHelper.floor_double(posZ);
				for (int i = 0; i < HORIZONTALS.length; i++) {
					ForgeDirection dir = HORIZONTALS[i];
					int fx = ex + dir.offsetX;
					int fy = ey + dir.offsetY;
					int fz = ez + dir.offsetZ;
					if (worldObj.getBlock(fx, fy, fz) instanceof EvFloor) {
						TileEntity te = worldObj.getTileEntity(fx, fy, fz);
						if (te instanceof EvFloorTE) {
							((EvFloorTE) te).open.cur = getDataFloat(DOOR_OUT);
						}
					}
				}
			}
			if (pulley != null) {
				pulley.elevator = this;
			}
			updateDoorCollisions();
		} catch (ConcurrentModificationException ignored) {
		}
	}

	@Override
	public void setDead() {
		super.setDead();
		if (worldObj != null && !worldObj.isRemote && lastLight != null) {
			if (worldObj.getBlock(lastLight.getX(), lastLight.getY(), lastLight.getZ()) instanceof ElevatorLight) {
				worldObj.setBlockToAir(lastLight.getX(), lastLight.getY(), lastLight.getZ());
			}
		}
		if (musicWrapper != null && ElevatorNetPackets.clientHooks != null) {
			ElevatorNetPackets.clientHooks.stopMusic(musicWrapper);
			musicWrapper = null;
			lastMusic = -1;
		}
	}

	public void onButtonServer(String id, @Nullable EntityPlayer player) {
		if ("fire".equals(id)) {
			buttons.clear();
			setDataString(STYLE_FRONT, "s6door");
			buttons.add(new FloorButton(this, 1, "\u2605L", -2, 14));
			buttons.add(new FloorButton(this, 2, "2", 1, 14));
			buttons.add(new FloorButton(this, 3, "3", -2, 17));
			buttons.add(new FloorButton(this, 4, "4", 1, 17));
			buttons.add(new FireButton(this, -2, 20));
			buttons.add(new OpenButton(this, 1, 9));
			buttons.add(new CloseButton(this, -2, 9));
			ElevatorNetPackets.sendToDimensionOrAll(ElevatorClientPacket.buttonSync(this), this);
		} else {
			ElevatorNetPackets.sendToDimensionOrAll(ElevatorClientPacket.buttonClick(this, id), this);
		}
		if (controller != null) {
			controller.onButtonServer(id, player);
		}
		ElevatorNetPackets.sendToDimensionOrAll(ElevatorClientPacket.buttonEnable(this), this);
	}

	@Override
	public boolean canBeCollidedWith() {
		return !this.isDead;
	}

	@Override
	public AxisAlignedBB getCollisionBox(Entity entityIn) {
		return null;
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return AxisAlignedBB.getBoundingBox(
				posX - 19.0D / 16.0D, posY - 3.0D / 16.0D, posZ - 19.0D / 16.0D,
				posX + 19.0D / 16.0D, posY, posZ + 19.0D / 16.0D
		);
	}

	@Override
	public List<AxisAlignedBB> getCollisionBoxes(World world, Entity other, AxisAlignedBB queryBox) {
		double dx = posX - other.posX;
		double dy = (posY + 39.0D / 32.0D) - (other.posY + other.height / 2.0D);
		double dz = posZ - other.posZ;
		if (dx * dx + dy * dy + dz * dz < 1.25D * 1.25D) {
			return new ArrayList<AxisAlignedBB>();
		}
		return null;
	}

	public NBTTagCompound serializeInventoryNBT() {
		NBTTagCompound nbt = new NBTTagCompound();
		NBTTagList items = new NBTTagList();
		for (int i = 0; i < inventory.slots.length; i++) {
			if (inventory.slots[i] != null) {
				NBTTagCompound slotTag = new NBTTagCompound();
				slotTag.setByte("Slot", (byte) i);
				inventory.slots[i].writeToNBT(slotTag);
				items.appendTag(slotTag);
			}
		}
		nbt.setTag("Items", items);
		return nbt;
	}

	public void deserializeInventoryNBT(NBTTagCompound nbt) {
		for (int i = 0; i < inventory.slots.length; i++) {
			inventory.slots[i] = null;
		}
		if (nbt != null && nbt.hasKey("Items", 9)) {
			NBTTagList items = nbt.getTagList("Items", 10);
			for (int i = 0; i < items.tagCount(); i++) {
				NBTTagCompound slotTag = items.getCompoundTagAt(i);
				int slot = slotTag.getByte("Slot") & 255;
				if (slot >= 0 && slot < inventory.slots.length) {
					inventory.slots[slot] = ItemStack.loadItemStackFromNBT(slotTag);
				}
			}
		}
		shouldUpdateItems = true;
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound) {
		NBTBase list0 = compound.getTag("buttons");
		if (list0 instanceof NBTTagList) {
			NBTTagList list = (NBTTagList) list0;
			buttons.clear();
			for (int i = 0; i < list.tagCount(); i++) {
				NBTTagCompound tag = list.getCompoundTagAt(i);
				int bx = tag.getByte("x");
				int by = tag.getByte("y");
				String type = tag.getString("type");
				if ("floor".equals(type)) {
					buttons.add(new FloorButton(this, tag.getByte("floor"), tag.getString("label"), bx, by));
				} else if ("fire".equals(type)) {
					buttons.add(new FireButton(this, bx, by));
				} else if ("open".equals(type)) {
					buttons.add(new OpenButton(this, bx, by));
				} else if ("close".equals(type)) {
					buttons.add(new CloseButton(this, bx, by));
				} else if ("bell".equals(type)) {
					buttons.add(new BellButton(this, bx, by));
				}
			}
		}
		if (compound.hasKey("displays")) {
			NBTTagCompound displays = compound.getCompoundTag("displays");
			specialDisplayFloors.clear();
			for (Object keyObj : displays.func_150296_c()) {
				String key = (String) keyObj;
				try {
					specialDisplayFloors.put(Integer.parseInt(key), displays.getString(key));
				} catch (NumberFormatException ignored) {
				}
			}
		}
		if (compound.hasKey("enableds")) {
			NBTTagList enableds = compound.getTagList("enableds", 8);
			enabledButtons.clear();
			for (int i = 0; i < enableds.tagCount(); i++) {
				enabledButtons.add(enableds.getStringTagAt(i));
			}
		}
		setDataInteger(FLOOR, (int) compound.getByte("floor"));
		parkFloor = compound.getByte("parkFloor");
		if (compound.hasKey("inventory")) {
			deserializeInventoryNBT(compound.getCompoundTag("inventory"));
		}
		updateController();
		if (controller != null && compound.hasKey("chipData")) {
			controller.readEntityFromNBT(compound.getCompoundTag("chipData"));
		}
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound) {
		NBTTagList list = new NBTTagList();
		for (int i = 0; i < buttons.size(); i++) {
			ElevatorButton button = buttons.get(i);
			NBTTagCompound tag = new NBTTagCompound();
			tag.setByte("x", (byte) button.x);
			tag.setByte("y", (byte) button.y);
			if (button instanceof FloorButton) {
				tag.setString("type", "floor");
				tag.setString("label", ((FloorButton) button).label);
				tag.setByte("floor", (byte) ((FloorButton) button).floor);
			} else if (button instanceof FireButton) {
				tag.setString("type", "fire");
			} else if (button instanceof OpenButton) {
				tag.setString("type", "open");
			} else if (button instanceof CloseButton) {
				tag.setString("type", "close");
			} else if (button instanceof BellButton) {
				tag.setString("type", "bell");
			}
			list.appendTag(tag);
		}
		compound.setTag("buttons", list);

		NBTTagCompound displays = new NBTTagCompound();
		for (Entry<Integer, String> entry : specialDisplayFloors.entrySet()) {
			displays.setString(entry.getKey().toString(), entry.getValue());
		}
		compound.setTag("displays", displays);

		NBTTagList enableds = new NBTTagList();
		for (String enabled : enabledButtons) {
			enableds.appendTag(new NBTTagString(enabled));
		}
		compound.setTag("enableds", enableds);
		compound.setByte("floor", getDataInteger(FLOOR).byteValue());
		compound.setByte("parkFloor", (byte) parkFloor);
		compound.setTag("inventory", serializeInventoryNBT());
		if (controller != null) {
			NBTTagCompound chipData = new NBTTagCompound();
			controller.writeEntityToNBT(chipData);
			compound.setTag("chipData", chipData);
		}
	}

	public class CabinInventory implements IInventory {
		public final ItemStack[] slots = new ItemStack[8];

		@Override
		public int getSizeInventory() {
			return slots.length;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			return (slot >= 0 && slot < slots.length) ? slots[slot] : null;
		}

		@Override
		public ItemStack decrStackSize(int slot, int amount) {
			if (slots[slot] != null) {
				ItemStack out;
				if (slots[slot].stackSize <= amount) {
					out = slots[slot];
					slots[slot] = null;
				} else {
					out = slots[slot].splitStack(amount);
					if (slots[slot].stackSize == 0) {
						slots[slot] = null;
					}
				}
				markDirty();
				return out;
			}
			return null;
		}

		@Override
		public ItemStack getStackInSlotOnClosing(int slot) {
			if (slots[slot] != null) {
				ItemStack stack = slots[slot];
				slots[slot] = null;
				return stack;
			}
			return null;
		}

		@Override
		public void setInventorySlotContents(int slot, ItemStack stack) {
			slots[slot] = stack;
			if (stack != null && stack.stackSize > getInventoryStackLimit()) {
				stack.stackSize = getInventoryStackLimit();
			}
			markDirty();
		}

		@Override
		public String getInventoryName() {
			return "container.elevator_cabin";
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
			shouldUpdateItems = true;
		}

		@Override
		public boolean isUseableByPlayer(EntityPlayer player) {
			return ElevatorEntity.this.isEntityAlive();
		}

		@Override
		public void openInventory() {
		}

		@Override
		public void closeInventory() {
		}

		@Override
		public boolean isItemValidForSlot(int slot, ItemStack stack) {
			if (stack == null) return true;
			if (slot == 0) {
				return stack.getItem() instanceof EvChipItem;
			} else if (slot >= 1 && slot < 7) {
				if (stack.getItem() instanceof EvStyleItem) {
					EvStyleItem style = (EvStyleItem) stack.getItem();
					if (slot == 1) return style.type == StyleType.FLOOR;
					if (slot == 2) return style.type == StyleType.CEILING;
					return style.type == StyleType.WALL;
				}
				return false;
			}
			return true;
		}
	}
}
