package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element;

import com.hbm.blocks.IRadResistantBlock;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.fluid.CoriumFinite;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_PWRModerator;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous;
import com.hbm.tileentity.TileEntityInventoryBase;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.PWRReflectorBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentEntity;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRChannelBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRConductorBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlTE;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.types.DataValue;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.LeafiaDebug.Tracker;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.llib.math.range.RangeDouble;
import com.ntmcursed.llib.math.range.RangeInt;
import com.ntmcursed.sound.LCEAudioWrapper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.ForgeDirection;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class PWRElementTE extends TileEntityInventoryBase implements PWRComponentEntity, LeafiaPacketReceiver, IControllable {
	private static final ForgeDirection[] HORIZONTALS = new ForgeDirection[]{
		ForgeDirection.NORTH,
		ForgeDirection.SOUTH,
		ForgeDirection.WEST,
		ForgeDirection.EAST
	};

	public static final LeafiaMap<PWRElementTE, LeafiaSet<BlockPos>> listeners = new LeafiaMap<PWRElementTE, LeafiaSet<BlockPos>>();
	BlockPos corePos = null;
	PWRData data = null;
	private boolean clientValidated = false;
	int height = 1;
	LCEAudioWrapper sound = null;

	public float channelScale = 0;
	public float exchangerScale = 1;

	public final Set<HeatRetrival> linearFuelMap = new HashSet<HeatRetrival>();
	public final Set<Pair<HeatRetrival, HeatRetrival>> cornerFuelMap = new HashSet<Pair<HeatRetrival, HeatRetrival>>();

	public PWRElementTE() {
		super(1);
	}

	private static boolean isValidY(int y) {
		return y >= 0 && y < 256;
	}

	private static boolean isValidPos(BlockPos pos) {
		return pos.getY() >= 0 && pos.getY() < 256
			&& pos.getX() >= -30000000 && pos.getZ() >= -30000000
			&& pos.getX() < 30000000 && pos.getZ() < 30000000;
	}

	private static boolean isGraphiteOrModeratorBlock(Block block) {
		if (block instanceof PWRChannelBlock || block instanceof PWRConductorBlock || block == Blocks.water || block == Blocks.flowing_water) {
			return true;
		}
		Object rawName = Block.blockRegistry.getNameForObject(block);
		if (rawName != null) {
			String s = rawName.toString().toLowerCase(Locale.ROOT);
			int colon = s.indexOf(':');
			String path = (colon >= 0) ? s.substring(colon + 1) : s;
			if (path.startsWith("tile.")) {
				path = path.substring(5);
			}
			if (("_" + path + "_").matches(".*[^a-z]graphite[^a-z].*")) {
				return true;
			}
		}
		String unloc = block.getUnlocalizedName().toLowerCase(Locale.ROOT);
		return ("_" + unloc + "_").matches(".*[^a-z]graphite[^a-z].*");
	}

	@Override
	public boolean canAssignCore() {
		return true;
	}

	LeafiaSet<BlockPos> listenPositions() {
		if (this.isInvalid()) return new LeafiaSet<BlockPos>();
		if (!listeners.containsKey(this)) {
			listeners.put(this, new LeafiaSet<BlockPos>());
		}
		return listeners.get(this);
	}

	@Override
	public void onDiagnosis() {
		height = getHeight();
		updateObstacleMappings();
	}

	public void updateObstacleMappings() {
		listenPositions().clear();
		updateCornerMap();
		updateLinearMap();
	}

	public int getHeight() {
		Tracker._startProfile(this, "getHeight");
		int h = 1;
		for (int py = yCoord - 1; isValidY(py); py--) {
			Tracker._tracePosition(this, new BlockPos(xCoord, py, zCoord));
			if (worldObj.getBlock(xCoord, py, zCoord) instanceof PWRElementBlock) {
				h++;
			} else {
				break;
			}
		}
		Tracker._endProfile(this);
		return h;
	}

	@Override
	public BlockPos getControlPos() {
		return new BlockPos(xCoord, yCoord, zCoord);
	}

	@Override
	public World getControlWorld() {
		return worldObj;
	}

	static abstract class MapConsumer {
		int i = 0;

		abstract HeatRetrival accept(BlockPos fuelPos, Map<BlockPos, Pair<RangeDouble, RangeDouble>> controls, Set<RangeDouble> areas);

		MapConsumer() {
		}

		MapConsumer(int i) {
			this.i = i;
		}
	}

	void updateCornerMap() {
		Tracker._startProfile(this, "updateCornerMap");
		cornerFuelMap.clear();
		RangeInt range = new RangeInt(0, height - 1);
		for (int bin = 0; bin <= 0b11; bin++) {
			final Pair<HeatRetrival, HeatRetrival> pair = new Pair<HeatRetrival, HeatRetrival>(null, null);
			final Pair<HeatRetrival, HeatRetrival> pairRef = new Pair<HeatRetrival, HeatRetrival>(null, null);
			for (int bin2 = 0b01; bin2 <= 0b10; bin2++) {
				final Map<BlockPos, Pair<RangeDouble, RangeDouble>> controls = new HashMap<BlockPos, Pair<RangeDouble, RangeDouble>>();
				List<RangeInt> areas = new ArrayList<RangeInt>();
				areas.add(range.clone());
				Set<Integer> moderatedRows = new HashSet<Integer>();
				int xMul = bin2 >> 1;
				int zMul = bin2 & 1;
				BlockPos stepPos = new BlockPos(
					xCoord + (((bin >> 1) & 1) * 2 - 1) * xMul,
					yCoord,
					zCoord + ((bin & 1) * 2 - 1) * zMul
				);
				linetraceNeutrons(stepPos, areas, controls, moderatedRows, new MapConsumer() {
					@Override
					HeatRetrival accept(BlockPos fuelPos, Map<BlockPos, Pair<RangeDouble, RangeDouble>> ctrls, Set<RangeDouble> a) {
						HeatRetrival retrival = new HeatRetrival(fuelPos, ctrls, a);
						retrival.entity = PWRElementTE.this;
						if (pairRef.key == null) {
							pairRef.key = retrival;
						} else {
							pairRef.value = retrival;
							cornerFuelMap.add(pairRef);
						}
						return retrival;
					}
				});
				BlockPos diagPos = new BlockPos(
					xCoord + ((bin >> 1) & 1) * 2 - 1,
					yCoord,
					zCoord + (bin & 1) * 2 - 1
				);
				searchFuelAndAdd(diagPos, areas, controls, moderatedRows, new MapConsumer() {
					@Override
					HeatRetrival accept(BlockPos fuelPos, Map<BlockPos, Pair<RangeDouble, RangeDouble>> ctrls, Set<RangeDouble> a) {
						HeatRetrival retrival = new HeatRetrival(fuelPos, ctrls, a);
						retrival.entity = PWRElementTE.this;
						if (pair.key == null) {
							pair.key = retrival;
						} else {
							pair.value = retrival;
							cornerFuelMap.add(pair);
						}
						return retrival;
					}
				});
			}
		}
		Tracker._endProfile(this);
	}

	void updateLinearMap() {
		Tracker._startProfile(this, "updateLinearMap");
		linearFuelMap.clear();
		RangeInt range = new RangeInt(0, height - 1);
		for (ForgeDirection facing : HORIZONTALS) {
			final LeafiaMap<BlockPos, Pair<RangeDouble, RangeDouble>> controls = new LeafiaMap<BlockPos, Pair<RangeDouble, RangeDouble>>();
			List<RangeInt> areas = new ArrayList<RangeInt>();
			areas.add(range.clone());
			showRangesInt(new BlockPos(xCoord + facing.offsetX, yCoord, zCoord + facing.offsetZ), areas, "areas start");
			Set<Integer> moderatedRows = new HashSet<Integer>();
			for (int i = 1; (!areas.isEmpty()) && (i < 20); i++) {
				BlockPos basePos = new BlockPos(xCoord + facing.offsetX * i, yCoord, zCoord + facing.offsetZ * i);
				if (!isValidPos(basePos)) break;
				Tracker._tracePosition(this, basePos, "basePos");
				linetraceNeutrons(basePos, areas, controls, moderatedRows, new MapConsumer(i) {
					@Override
					HeatRetrival accept(BlockPos fuelPos, Map<BlockPos, Pair<RangeDouble, RangeDouble>> ctrls, Set<RangeDouble> a) {
						HeatRetrival retrival = new HeatRetrival(fuelPos, ctrls, a, this.i);
						retrival.entity = PWRElementTE.this;
						linearFuelMap.add(retrival);
						return retrival;
					}
				});
				showRangesInt(basePos, areas, "areas");
				searchFuelAndAdd(basePos, new ArrayList<RangeInt>(areas), controls.clone(), moderatedRows, new MapConsumer(i) {
					@Override
					HeatRetrival accept(BlockPos fuelPos, Map<BlockPos, Pair<RangeDouble, RangeDouble>> ctrls, Set<RangeDouble> a) {
						HeatRetrival retrival = new HeatRetrival(fuelPos, ctrls, a, this.i);
						retrival.entity = PWRElementTE.this;
						linearFuelMap.add(retrival);
						return retrival;
					}
				});
			}
		}
		Tracker._endProfile(this);
	}

	static Set<RangeDouble> intersectRanges(Set<RangeDouble> a, Set<RangeDouble> b) {
		Set<RangeDouble> intersection = new HashSet<RangeDouble>();
		for (RangeDouble rangeA : a) {
			for (RangeDouble rangeB : b) {
				RangeDouble range = new RangeDouble(Math.max(rangeA.min, rangeB.min), Math.min(rangeA.max, rangeB.max));
				if (range.min <= range.max) {
					intersection.add(range);
				}
			}
		}
		return intersection;
	}

	void showRanges(BlockPos horizontalPos, Collection<RangeDouble> areas, String name) {
		double bx = horizontalPos.getX() + 0.5 + Math.signum(xCoord - horizontalPos.getX()) * 0.6;
		double by = yCoord;
		double bz = horizontalPos.getZ() + 0.5 + Math.signum(zCoord - horizontalPos.getZ()) * 0.6;
		for (RangeDouble area : areas) {
			Tracker._traceLine(
				this,
				Vec3.createVectorHelper(bx, by + 1 - area.min * height, bz),
				Vec3.createVectorHelper(bx, by + 1 - area.max * height, bz),
				name
			);
		}
	}

	void showRangesInt(BlockPos horizontalPos, Collection<RangeInt> areas, String name) {
		double bx = horizontalPos.getX() + 0.5 + Math.signum(xCoord - horizontalPos.getX()) * 0.6;
		double by = yCoord;
		double bz = horizontalPos.getZ() + 0.5 + Math.signum(zCoord - horizontalPos.getZ()) * 0.6;
		for (RangeInt area : areas) {
			Tracker._traceLine(
				this,
				Vec3.createVectorHelper(bx, by + 1 - area.min, bz),
				Vec3.createVectorHelper(bx, by - area.max, bz),
				name
			);
		}
	}

	void searchFuelAndAdd(BlockPos basePos, List<RangeInt> areas, Map<BlockPos, Pair<RangeDouble, RangeDouble>> controls, Set<Integer> moderatedRows, MapConsumer callback) {
		Tracker._startProfile(this, "searchFuelAndAdd");
		Tracker._tracePosition(this, basePos, "basePos");
		Set<RangeDouble> scaledAreas = new HashSet<RangeDouble>();
		for (RangeInt area : areas) {
			scaledAreas.add(new RangeDouble(area.min / (double) height, (area.max + 1) / (double) height));
		}
		List<Integer> blocked = new ArrayList<Integer>();
		for (RangeInt area : areas) {
			for (Integer depth : area) {
				int curDepth = depth;
				while (!blocked.contains(curDepth) && isValidY(basePos.getY() - curDepth)) {
					blocked.add(curDepth);
					int checkY = basePos.getY() - curDepth;
					Block block = worldObj.getBlock(basePos.getX(), checkY, basePos.getZ());
					BlockPos curPos = new BlockPos(basePos.getX(), checkY, basePos.getZ());
					Tracker._tracePosition(this, curPos, "Searching fuels");
					if (block instanceof PWRElementBlock) {
						if (((PWRElementBlock) block).tileEntityShouldCreate(worldObj, curPos)) {
							int bottomDepth = depth;
							while (isValidY(basePos.getY() - (bottomDepth + 1))) {
								if (worldObj.getBlock(basePos.getX(), basePos.getY() - (bottomDepth + 1), basePos.getZ()) instanceof PWRElementBlock) {
									bottomDepth++;
									blocked.add(bottomDepth);
								} else {
									break;
								}
							}
							int elementHeight = bottomDepth - curDepth + 1;
							int moderation = 0;
							for (int depthMod = curDepth; depthMod <= bottomDepth; depthMod++) {
								if (moderatedRows.contains(depthMod)) {
									moderation++;
								}
							}
							Set<RangeDouble> myArea = new HashSet<RangeDouble>();
							myArea.add(new RangeDouble(curDepth / (double) height, (bottomDepth + 1) / (double) height));
							Tracker._tracePosition(this, curPos, "Detected fuel");
							showRanges(basePos, scaledAreas, "scaledAreas");
							showRanges(basePos, myArea, "myArea");
							showRanges(basePos, intersectRanges(scaledAreas, myArea), "intersectRanges");
							callback.accept(curPos, controls, intersectRanges(scaledAreas, myArea)).moderation = moderation / (double) elementHeight;
							break;
						}
					} else {
						break;
					}
					curDepth--;
				}
			}
		}
		Tracker._endProfile(this);
	}

	void linetraceNeutrons(BlockPos basePos, List<RangeInt> areas, Map<BlockPos, Pair<RangeDouble, RangeDouble>> controls, Set<Integer> moderatedRows, MapConsumer reflectionCall) {
		Tracker._startProfile(this, "linetraceNeutrons");
		Tracker._tracePosition(this, basePos, "basePos");
		RangeInt range = new RangeInt(0, height - 1);
		Set<RangeDouble> reflectAreas = new HashSet<RangeDouble>();
		for (RangeInt area : areas) {
			reflectAreas.add(new RangeDouble(area.min / (double) height, (area.max + 1) / (double) height));
		}
		boolean doReflect = false;
		boolean[] reflectors = new boolean[height];

		for (Integer depth : range) {
			BlockPos searchPos = new BlockPos(basePos.getX(), basePos.getY() - depth, basePos.getZ());

			RangeInt subject = null;
			for (RangeInt area : areas) {
				if (area.isInRange(depth)) {
					subject = area;
					break;
				}
			}
			if (subject == null) continue;
			listenPositions().add(searchPos);

			Block block = isValidPos(searchPos) ? worldObj.getBlock(searchPos.getX(), searchPos.getY(), searchPos.getZ()) : Blocks.air;
			if (isValidPos(searchPos)) {
				Tracker._tracePosition(this, searchPos, "Looking for graphite");
				if (isGraphiteOrModeratorBlock(block)) {
					moderatedRows.add(depth);
				}
			}
			if (block instanceof PWRReflectorBlock) {
				Tracker._tracePosition(this, searchPos, "Detected reflector");
				reflectors[depth] = true;
				doReflect = true;
			}

			if (block instanceof IRadResistantBlock) {
				if (((IRadResistantBlock) block).getResistance() <= 0) {
					continue;
				}
			} else {
				continue;
			}

			areas.remove(subject);
			int condition = ((subject.min == depth) ? 0b10 : 0) + ((subject.max == depth) ? 0b01 : 0);
			Tracker._tracePosition(this, searchPos, EnumChatFormatting.RED + "Carving out neutron");
			switch (condition) {
				case 0b00:
					areas.add(new RangeInt(subject.min, depth - 1));
					areas.add(new RangeInt(depth + 1, subject.max));
					break;
				case 0b01:
					subject.max--;
					areas.add(subject);
					break;
				case 0b10:
					subject.min++;
					areas.add(subject);
					break;
				case 0b11:
					break;
			}
			showRangesInt(basePos, areas, "carved areas");
		}

		if (doReflect) {
			LeafiaSet<RangeDouble> ranges = new LeafiaSet<RangeDouble>();
			int moderation = 0;
			boolean nextCreate = true;
			for (Integer depth : range) {
				if (!reflectors[depth]) {
					nextCreate = true;
				} else {
					if (nextCreate) {
						ranges.add(0, new RangeDouble(depth / (double) height, (depth + 1d) / height));
						nextCreate = false;
					}
					ranges.get(0).max = (depth + 1d) / height;
					if (moderatedRows.contains(depth)) {
						moderation++;
					}
				}
			}
			if (!ranges.isEmpty()) {
				reflectionCall.accept(new BlockPos(xCoord, yCoord, zCoord), controls, intersectRanges(reflectAreas, ranges)).moderation = moderation / (double) height;
			}
		}

		Integer rodTop = null;
		if (isValidPos(basePos) && worldObj.getBlock(basePos.getX(), basePos.getY(), basePos.getZ()) instanceof PWRControlBlock) {
			rodTop = 0;
			for (int sy = basePos.getY() + 1; isValidY(sy); sy++) {
				if (worldObj.getBlock(basePos.getX(), sy, basePos.getZ()) instanceof PWRControlBlock) {
					rodTop -= 1;
				} else {
					break;
				}
			}
		}
		int depth = 0;
		for (int sy = basePos.getY(); isValidY(sy) || rodTop != null; sy--) {
			boolean isControl = isValidY(sy) && (worldObj.getBlock(basePos.getX(), sy, basePos.getZ()) instanceof PWRControlBlock);
			if (rodTop == null) {
				if (isControl) {
					rodTop = depth;
				}
			} else if (!isControl) {
				int rodBottom = depth - 1;
				BlockPos rodTopPos = new BlockPos(basePos.getX(), basePos.getY() - rodTop, basePos.getZ());
				BlockPos rodBottomPos = new BlockPos(basePos.getX(), basePos.getY() - rodBottom, basePos.getZ());
				Tracker._tracePosition(this, rodTopPos, "rodTop");
				Tracker._tracePosition(this, rodBottomPos, "rodBottom");
				double rodHeight = rodBottom - rodTop + 1;
				if (rodBottom < height + rodHeight) {
					int rodPeak = height - rodTop;
					int rodUnderneath = rodTop - height;
					Tracker._tracePosition(this, rodTopPos.add(0, rodPeak, 0), "rodPeak");
					Tracker._tracePosition(this, rodTopPos.add(0, rodUnderneath, 0), "rodUnderneath");
					double topStart = rodTop / rodHeight;
					double bottomStart = (rodBottom + 1 - height) / rodHeight;
					RangeDouble rangeBottom = new RangeDouble(bottomStart, bottomStart + height / rodHeight);
					RangeDouble rangeTop = new RangeDouble(topStart, topStart - height / rodHeight);
					Tracker._traceLine(
						this,
						Vec3.createVectorHelper(rodTopPos.getX() + 0.5, rodTopPos.getY() + 1 + rangeBottom.min * rodHeight, rodTopPos.getZ() + 0.5),
						Vec3.createVectorHelper(rodTopPos.getX() + 0.5, rodTopPos.getY() + 1 + rangeBottom.max * rodHeight, rodTopPos.getZ() + 0.5),
						"rangeBottom", String.format("%01.2f%% ~ %01.2f%%", rangeBottom.min * 100, rangeBottom.max * 100)
					);
					Tracker._traceLine(
						this,
						Vec3.createVectorHelper(rodBottomPos.getX() + 0.5, rodBottomPos.getY() + rangeTop.min * rodHeight, rodBottomPos.getZ() + 0.5),
						Vec3.createVectorHelper(rodBottomPos.getX() + 0.5, rodBottomPos.getY() + rangeTop.max * rodHeight, rodBottomPos.getZ() + 0.5),
						"rangeTop", String.format("%01.2f%% ~ %01.2f%%", rangeTop.min * 100, rangeTop.max * 100)
					);
					controls.put(rodTopPos, new Pair<RangeDouble, RangeDouble>(rangeBottom, rangeTop));
				}
				rodTop = null;
			}
			depth++;
		}
		Tracker._endProfile(this);
	}

	public static class HeatRetrival {
		public final Map<BlockPos, Pair<RangeDouble, RangeDouble>> controls;
		public final BlockPos fuelPos;
		public final double divisor;
		public final Set<RangeDouble> areas;
		public double moderation;
		PWRElementTE entity;

		public HeatRetrival(BlockPos fuelPos, Map<BlockPos, Pair<RangeDouble, RangeDouble>> controls, Set<RangeDouble> copiedAreas, int distance) {
			this.fuelPos = fuelPos;
			this.divisor = Math.pow(2, distance / 2d - 1);
			this.areas = copiedAreas;
			this.controls = copyControlMap(controls);
		}

		public HeatRetrival(BlockPos fuelPos, Map<BlockPos, Pair<RangeDouble, RangeDouble>> controls, Set<RangeDouble> copiedAreas) {
			this.fuelPos = fuelPos;
			this.divisor = 2;
			this.areas = copiedAreas;
			this.controls = copyControlMap(controls);
		}

		Map<BlockPos, Pair<RangeDouble, RangeDouble>> copyControlMap(Map<BlockPos, Pair<RangeDouble, RangeDouble>> controls) {
			Map<BlockPos, Pair<RangeDouble, RangeDouble>> copiedControls = new LeafiaMap<BlockPos, Pair<RangeDouble, RangeDouble>>();
			for (Entry<BlockPos, Pair<RangeDouble, RangeDouble>> entry : controls.entrySet()) {
				copiedControls.put(
					entry.getKey(),
					new Pair<RangeDouble, RangeDouble>(entry.getValue().key.clone(), entry.getValue().value.clone())
				);
			}
			return copiedControls;
		}

		void traceAreas(Vec3 vec, Set<RangeDouble> ranges, Object... messages) {
			double h = entity.height;
			for (RangeDouble range : ranges) {
				Tracker._traceLine(
					entity,
					Vec3.createVectorHelper(vec.xCoord, vec.yCoord - range.min * h, vec.zCoord),
					Vec3.createVectorHelper(vec.xCoord, vec.yCoord - range.max * h, vec.zCoord),
					messages
				);
			}
		}

		public double getControlMin(World world) {
			Tracker._startProfile(entity, "getControlMin");
			Set<RangeDouble> intersection = new LeafiaSet<RangeDouble>();
			double h = entity.height;
			Vec3 midPos = Vec3.createVectorHelper(
				(entity.xCoord + fuelPos.getX()) * 0.5 + 0.5,
				entity.yCoord + 1.0,
				(entity.zCoord + fuelPos.getZ()) * 0.5 + 0.5
			);
			for (RangeDouble area : areas) {
				Tracker._traceLine(
					entity,
					Vec3.createVectorHelper(midPos.xCoord, midPos.yCoord - area.min * h, midPos.zCoord),
					Vec3.createVectorHelper(midPos.xCoord, midPos.yCoord - area.max * h, midPos.zCoord),
					"areaTest"
				);
				intersection.add(area.clone());
			}
			for (Entry<BlockPos, Pair<RangeDouble, RangeDouble>> entry : controls.entrySet()) {
				Tracker._tracePosition(entity, entry.getKey(), "Accounting control...");
				Vec3 vec = Vec3.createVectorHelper(entry.getKey().getX() + 0.5, entity.yCoord + 1, entry.getKey().getZ() + 0.5);
				double rodPos = getControl(world, entry.getKey());
				double normalizedPosB = Math.max(entry.getValue().key.ratio(rodPos), 0);
				double normalizedPosT = Math.max(entry.getValue().value.ratio(rodPos), 0);
				Tracker._traceLine(
					entity,
					Vec3.createVectorHelper(vec.xCoord, vec.yCoord - (1 - normalizedPosB) * h, vec.zCoord),
					Vec3.createVectorHelper(vec.xCoord, vec.yCoord - normalizedPosT * h, vec.zCoord),
					"Blockage test", "Bottom: " + normalizedPosB, "Top: " + normalizedPosT
				);

				Set<RangeDouble> openAreas = new LeafiaSet<RangeDouble>();
				if (normalizedPosT > 0) {
					openAreas.add(new RangeDouble(0, normalizedPosT));
				}
				if (normalizedPosB > 0) {
					openAreas.add(new RangeDouble(1 - normalizedPosB, 1));
				}
				traceAreas(vec, openAreas, "openAreas");
				if (openAreas.isEmpty()) {
					Tracker._endProfile(entity);
					return 0;
				} else {
					intersection = intersectRanges(intersection, openAreas);
				}
			}
			traceAreas(midPos, intersection, "Final intersection");
			double control = 0;
			for (RangeDouble range : intersection) {
				control += Math.abs(range.max - range.min);
			}
			Tracker._tracePosition(entity, new BlockPos(fuelPos.getX(), entity.yCoord, fuelPos.getZ()), "Final control: " + control);
			Tracker._endProfile(entity);
			return control;
		}

		public double getControlAvg(World world) {
			throw new LeafiaDevFlaw("getControlAvg is scrapped");
		}

		public double getControl(World world, BlockPos pos) {
			TileEntity entity = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
			if (entity instanceof PWRControlTE) {
				return ((PWRControlTE) entity).position;
			}
			Block block = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
			if (block instanceof IRadResistantBlock) {
				return ((IRadResistantBlock) block).getResistance() > 0 ? 0 : 1;
			}
			return 1;
		}
	}

	public double getHeatFromHeatRetrival(HeatRetrival retrival, LeafiaRodItem rod) {
		BlockPos pos = retrival.fuelPos;
		Tracker._startProfile(this, "getHeatFromRetrival");
		Block block = worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ());
		if (block instanceof PWRElementBlock && ((PWRElementBlock) block).tileEntityShouldCreate(worldObj, pos)) {
			TileEntity entity = worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
			if (entity instanceof PWRElementTE) {
				ItemStack targetStack = ((PWRElementTE) entity).getStackInSlot(0);
				Tracker._endProfile(this);
				double value = rod.getFlux(targetStack) * (1 - retrival.moderation) + rod.getFlux(targetStack, true) * retrival.moderation;
				Tracker._tracePosition(this, pos, value, "moderation: " + retrival.moderation);
				if (data != null) {
					FluidType type = Fluids.fromID(data.coolantId);
					if (type != null && type.hasTrait(FT_PWRModerator.class)) {
						value *= type.getTrait(FT_PWRModerator.class).getMultiplier();
					}
				}
				return value;
			}
		}
		Tracker._endProfile(this);
		return 0;
	}

	public void connectUpper() {
		if (!this.isInvalid() && worldObj != null && worldObj.blockExists(xCoord, yCoord, zCoord)) {
			Chunk chunk = worldObj.getChunkFromBlockCoords(xCoord, zCoord);
			if (worldObj.isRemote) {
				if (yCoord - 1 >= 0 && worldObj.getBlock(xCoord, yCoord - 1, zCoord) instanceof PWRElementBlock) {
					TileEntity entityBelow = chunk.getTileEntityUnsafe(xCoord & 15, yCoord - 1, zCoord & 15);
					if (entityBelow instanceof PWRElementTE) {
						((PWRElementTE) entityBelow).connectUpper();
					}
				}
				if (yCoord + 1 < 256 && worldObj.getBlock(xCoord, yCoord + 1, zCoord) instanceof PWRElementBlock) {
					slots[0] = null;
					invalidate();
				}
				return;
			}
			boolean mustTransmit = false;
			PWRElementTE target = null;
			for (int upY = yCoord + 1; isValidY(upY); upY++) {
				if (worldObj.getBlock(xCoord, upY, zCoord) instanceof PWRElementBlock) {
					mustTransmit = true;
					TileEntity entity = chunk.getTileEntityUnsafe(xCoord & 15, upY, zCoord & 15);
					target = null;
					if (entity instanceof PWRElementTE && !entity.isInvalid()) {
						target = (PWRElementTE) entity;
						if (target.getStackInSlot(0) != null) {
							target = null;
						}
					}
				} else {
					break;
				}
			}
			if (mustTransmit) {
				if (target != null) {
					target.setInventorySlotContents(0, getStackInSlot(0));
					slots[0] = null;
				} else {
					PWRElementBlock.spawnDrop(worldObj, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, getStackInSlot(0));
					slots[0] = null;
				}
				this.invalidate();
			}
		}
	}

	@Override
	public void setCoreLink(@Nullable BlockPos pos) {
		corePos = pos;
	}

	@Override
	public PWRData getCoreByCorePos() {
		return PWRComponentEntity.getCoreFromPos(worldObj, corePos);
	}

	@Override
	public void assignCore(@Nullable PWRData data) {
		if (this.data != data) {
			PWRData.addDataToPacket(LeafiaPacket._start(this), data).__sendToAffectedClients();
		}
		this.data = data;
	}

	@Override
	public PWRData getCore() {
		return data;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		if (compound.hasKey("corePosX")) {
			corePos = new BlockPos(
				compound.getInteger("corePosX"),
				compound.getInteger("corePosY"),
				compound.getInteger("corePosZ")
			);
		}
		super.readFromNBT(compound);
		if (compound.hasKey("data")) {
			data = new PWRData(this);
			data.readFromNBT(compound);
		}
	}

	@Override
	public String getName() {
		return I18nUtil.resolveKey("tile.pwr_fuel.name");
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		if (corePos != null) {
			compound.setInteger("corePosX", corePos.getX());
			compound.setInteger("corePosY", corePos.getY());
			compound.setInteger("corePosZ", corePos.getZ());
		}
		if (data != null) {
			data.writeToNBT(compound);
		}
		super.writeToNBT(compound);
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		super.setInventorySlotContents(slot, stack);
		this.markDirty();
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		ItemStack res = super.decrStackSize(slot, amount);
		this.markDirty();
		return res;
	}

	@Override
	public void markDirty() {
		super.markDirty();
		if (worldObj != null && !worldObj.isRemote) {
			syncLocals();
		}
	}

	@Override
	public void invalidate() {
		clientValidated = false;
		listeners.remove(this);
		if (sound != null) {
			sound.stopSound();
		}
		sound = null;
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).removeControllable(this);
		}
		super.invalidate();
		if (this.data != null) {
			this.data.invalidate(worldObj);
		}
	}

	@Override
	public void onChunkUnload() {
		clientValidated = false;
		if (sound != null) {
			sound.stopSound();
		}
		sound = null;
		super.onChunkUnload();
	}

	@Override
	public void validate() {
		super.validate();
		if (worldObj != null && !worldObj.isRemote) {
			ControlEventSystem.get(worldObj).addControllable(this);
		}
		connectUpper();
	}

	@Nullable
	PWRData gatherData() {
		return this.getCoreByCorePos();
	}

	public double getHeat() {
		ItemStack stack = getStackInSlot(0);
		if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
			if (stack.getTagCompound() != null) {
				return stack.getTagCompound().getDouble("heat");
			}
		}
		return 20;
	}

	public void setHeat(double heat) {
		ItemStack stack = getStackInSlot(0);
		if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
			if (stack.getTagCompound() != null) {
				stack.getTagCompound().setDouble("heat", heat);
			}
		}
	}

	public static Block getCorium(LeafiaRodItem rod) {
		return rod.corium;
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		if (worldObj != null && worldObj.isRemote && !clientValidated) {
			clientValidated = true;
			LeafiaPacket._validate(this);
		}
		if (this.data != null) {
			this.data.update();
		}
		if (worldObj.isRemote) {
			ItemStack stack = getStackInSlot(0);
			boolean play = false;
			if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
				NBTTagCompound nbt = stack.getTagCompound();
				if (nbt != null && nbt.getDouble("incoming") > 0) {
					play = true;
				}
			}
			if (play && sound == null && Wave2PwrCoreRegistrar.clientBridge != null) {
				sound = Wave2PwrCoreRegistrar.clientBridge.createElementAudioLoop(
					worldObj, xCoord + 0.5F, yCoord + 0.5F, zCoord + 0.5F
				);
				if (sound != null) {
					sound.startSound();
				}
			} else if (!play && sound != null) {
				sound.stopSound();
				sound = null;
			}
		} else {
			ItemStack stack = getStackInSlot(0);
			if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
				Tracker._startProfile(this, "update");
				int h = getHeight();
				double coolin = 0;
				PWRData gathered = gatherData();
				double coolantTemp = 400;
				double required = 0;
				if (gathered != null) {
					coolin = Math.pow(gathered.tanks[0].getFill() / (double) Math.max(gathered.tanks[0].getMaxFill(), 1), 0.4);
					coolantTemp = gathered.tankTypes[1].temperature;
					required = 1 / gathered.multiplier / (PWRData.transferMultiplier / gathered.multiplier);
				}
				LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
				double heatDetection = 0;
				for (Pair<HeatRetrival, HeatRetrival> pair : cornerFuelMap) {
					if (pair.key != null) {
						heatDetection += getHeatFromHeatRetrival(pair.key, rod) * pair.key.getControlMin(worldObj) * h / 2;
					}
					if (pair.value != null) {
						heatDetection += getHeatFromHeatRetrival(pair.value, rod) * pair.value.getControlMin(worldObj) * h / 2;
					}
				}
				for (HeatRetrival retrival : linearFuelMap) {
					heatDetection += getHeatFromHeatRetrival(retrival, rod) * retrival.getControlMin(worldObj) * h;
				}

				rod.HeatFunction(stack, true, heatDetection, channelScale * coolin, coolantTemp, 400 * exchangerScale, required, Math.pow(h, 0.25));
				double rad = Math.pow(heatDetection, 0.65) / 2;
				if (rad > 0) {
					ChunkRadiationManager.proxy.incrementRad(worldObj, xCoord, yCoord, zCoord, (float) rad / 8F);
				}

				rod.decay(stack, slots, 0);
				NBTTagCompound tag = stack.getTagCompound();
				double cooled = 0;
				Tracker._endProfile(this);
				if (tag != null) {
					if (tag.getBoolean("nuke")) {
						if (gathered != null) {
							gathered.explode(worldObj, stack, rod, 1);
						}
						slots[0] = null;
						return;
					} else if (tag.getInteger("spillage") > 100) {
						if (gathered != null && gathered.tankTypes[1].hasTrait(FT_Gaseous.class)) {
							for (int i = 0; i < h; i++) {
								if (isValidY(yCoord - i)) {
									worldObj.setBlock(xCoord, yCoord - i, zCoord, rod.corium);
								}
							}
							gathered.explode(worldObj, stack, null, 0);
						} else {
							int cy = yCoord - h;
							int tries = h;
							while (tries >= 0 && isValidY(cy)) {
								tries--;
								Block curBlock = worldObj.getBlock(xCoord, cy, zCoord);
								if (curBlock == ModBlocks.block_corium || curBlock == ModBlocks.block_corium_cobble || curBlock instanceof CoriumFinite) {
									cy++;
								} else if (curBlock == rod.corium) {
									if (isValidY(cy - 1) && worldObj.getBlock(xCoord, cy - 1, zCoord).getMaterial().isSolid()) {
										worldObj.setBlockToAir(xCoord, cy - 1, zCoord);
									}
									break;
								} else {
									int meta = worldObj.getBlockMetadata(xCoord, cy, zCoord);
									worldObj.playAuxSFX(2001, xCoord, cy, zCoord, Block.getIdFromBlock(curBlock) + (meta << 12));
									worldObj.setBlock(xCoord, cy, zCoord, rod.corium);
								}
							}
						}
					}
					cooled = tag.getDouble("cooled");
				}
				if (cooled > 0 && gathered != null) {
					gathered.spendCoolant(cooled, stack);
				}
				NBTTagCompound nbt = stack.getTagCompound();
				if (nbt != null) {
					LeafiaPacket packet = LeafiaPacket._start(this);
					if (nbt.hasKey("heat")) {
						packet.__write(1, nbt.getDouble("heat"));
					}
					if (nbt.hasKey("depletion")) {
						packet.__write(2, nbt.getDouble("depletion"));
					}
					if (nbt.hasKey("incoming")) {
						packet.__write(3, nbt.getDouble("incoming"));
					}
					if (nbt.hasKey("melting")) {
						packet.__write(4, nbt.getBoolean("melting"));
					}
					packet.__sendToAffectedClients();
				}
			}
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "PWR_FUEL";
	}

	public LeafiaPacket generateSyncPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		writeToNBT(nbt);
		if (nbt.hasKey("data")) {
			nbt.removeTag("data");
		}
		return LeafiaPacket._start(this).__write((byte) 0, nbt);
	}

	public void syncLocals() {
		generateSyncPacket().__sendToAffectedClients();
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case 0:
				if (value instanceof NBTTagCompound) {
					NBTTagCompound nbt = (NBTTagCompound) value;
					nbt.setBoolean("_isSyncSignal", true);
					readFromNBT(nbt);
				}
				break;
			case 1:
			case 2:
			case 3: {
				String[] doubleArray = new String[]{"heat", "depletion", "incoming"};
				if (value instanceof Double) {
					ItemStack stack = getStackInSlot(0);
					if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
						NBTTagCompound nbt = stack.getTagCompound();
						if (nbt == null) nbt = new NBTTagCompound();
						nbt.setDouble(doubleArray[key - 1], (Double) value);
						stack.setTagCompound(nbt);
					}
				}
				break;
			}
			case 4: {
				if (value instanceof Boolean) {
					ItemStack stack = getStackInSlot(0);
					if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
						NBTTagCompound nbt = stack.getTagCompound();
						if (nbt == null) nbt = new NBTTagCompound();
						nbt.setBoolean("melting", (Boolean) value);
						stack.setTagCompound(nbt);
					}
				}
				break;
			}
			case 31:
				if (data != null && value instanceof NBTTagCompound) {
					data.readFromNBT((NBTTagCompound) value);
				} else {
					data = PWRData.tryLoadFromPacket(this, value);
				}
				break;
		}
		if (this.data != null) {
			this.data.onReceivePacketLocal(key, value);
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (this.data != null) {
			this.data.onReceivePacketServer(key, value, plr);
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket packet = generateSyncPacket();
		if (this.data != null) {
			PWRData.addDataToPacket(packet, this.data);
		}
		packet.__sendToClient(plr);
	}

	@Override
	public Map<String, DataValue> getQueryData() {
		Map<String, DataValue> map = new HashMap<String, DataValue>();
		map.put("temperature", new DataValueFloat(20));
		map.put("meltingPoint", new DataValueFloat(0));
		map.put("depletion", new DataValueFloat(100));
		ItemStack stack = getStackInSlot(0);
		if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
			LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
			NBTTagCompound tag = stack.getTagCompound();
			if (tag != null) {
				map.put("temperature", new DataValueFloat((float) tag.getDouble("heat")));
				map.put("meltingPoint", new DataValueFloat((float) rod.meltingPoint));
				if (rod.life > 0) {
					map.put("depletion", new DataValueFloat((float) (tag.getDouble("depletion") * 100 / rod.life)));
				}
			}
		}
		return map;
	}
}
