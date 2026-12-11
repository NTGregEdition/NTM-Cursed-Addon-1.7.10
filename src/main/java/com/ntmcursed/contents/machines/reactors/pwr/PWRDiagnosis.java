package com.ntmcursed.contents.machines.reactors.pwr;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.fluid.CoriumFinite;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentEntity;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRChannelBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRConductorBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRExchangerBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementTE;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.llib.exceptions.messages.TextWarningLeafia;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.llib.group.LeafiaSet;
import com.ntmcursed.llib.math.MathLeafia;
import com.ntmcursed.llib.math.range.RangeInt;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

public class PWRDiagnosis {
	private static final ForgeDirection[] HORIZONTALS = new ForgeDirection[]{
		ForgeDirection.NORTH,
		ForgeDirection.SOUTH,
		ForgeDirection.WEST,
		ForgeDirection.EAST
	};

	// We have to judge by the listener's position instead of changed neighbors position
	//   because that way the separated assemblies triggered by the same block would not update in a corner situation
	// This set is cleared every server tick.
	public static final Set<BlockPos> preventScan = new HashSet<BlockPos>();

	public BlockPos forcedCorePos = null;

	public final boolean isMeltdown;
	public static final Set<PWRDiagnosis> ongoing = new HashSet<PWRDiagnosis>();
	private static boolean cleanupInProgress = false;

	public static void cleanup() {
		if (cleanupInProgress) return;
		cleanupInProgress = true;
		Set<PWRDiagnosis> removalQueue = new HashSet<PWRDiagnosis>();
		for (PWRDiagnosis task : ongoing) {
			if (task.checkTimeElapsed() >= 10_000 || task.closure) {
				removalQueue.add(task);
			}
		}
		for (PWRDiagnosis diagnosis : removalQueue) {
			diagnosis.destroy();
		}
		cleanupInProgress = false;
	}

	public double cr;
	public double cg;
	public double cb;

	public int lastConfirmed;
	public final Set<BlockPos> activePos = new HashSet<BlockPos>();
	public final Set<BlockPos> blockPos = new HashSet<BlockPos>();
	public final Set<BlockPos> corePos = new HashSet<BlockPos>();
	public final Set<BlockPos> potentialPos = new HashSet<BlockPos>();
	public final Set<BlockPos> fuelPositions = new HashSet<BlockPos>();
	public final Set<BlockPos> coriums = new HashSet<BlockPos>();
	public final Set<BlockPos> controlPositions = new HashSet<BlockPos>();
	public final LeafiaMap<Pair<Integer, Integer>, Pair<Integer, Boolean>> projected = new LeafiaMap<Pair<Integer, Integer>, Pair<Integer, Boolean>>();
	RangeInt rangeX = new RangeInt(Integer.MAX_VALUE, Integer.MIN_VALUE);
	RangeInt rangeZ = new RangeInt(Integer.MAX_VALUE, Integer.MIN_VALUE);
	float maxHardness = 0;
	float sumHardness = 0;
	float divide = 0;

	boolean closure = false;
	World world = null;
	final BlockPos triggerPos;

	public PWRDiagnosis(World world, BlockPos trigger) {
		confirmLife();
		this.world = world;
		ongoing.add(this);
		cr = world.rand.nextDouble();
		cg = world.rand.nextDouble();
		cb = world.rand.nextDouble();
		triggerPos = trigger;
		isMeltdown = world.getBlock(trigger.getX(), trigger.getY(), trigger.getZ()) instanceof CoriumFinite;
	}

	private static boolean isValidPos(BlockPos pos) {
		return pos.getY() >= 0 && pos.getY() < 256
			&& pos.getX() >= -30000000 && pos.getZ() >= -30000000
			&& pos.getX() < 30000000 && pos.getZ() < 30000000;
	}

	void gridFill() {
		for (Entry<Pair<Integer, Integer>, Pair<Integer, Boolean>> entry : projected.entrySet()) {
			int fromHeight = entry.getValue().getKey();
			for (ForgeDirection face : HORIZONTALS) {
				List<Pair<Integer, Integer>> buffer = new ArrayList<Pair<Integer, Integer>>();
				for (int i = 1; true; i++) {
					Pair<Integer, Integer> offset = new Pair<Integer, Integer>(
						entry.getKey().getKey() + face.offsetX * i,
						entry.getKey().getValue() + face.offsetZ * i
					);
					if (!rangeX.isInRange(offset.getKey()) || !rangeZ.isInRange(offset.getValue())) {
						break;
					}
					if (projected.containsKey(offset)) {
						if (!buffer.isEmpty()) {
							int toHeight = projected.get(offset).getKey();
							int finalHeight = Math.min(fromHeight, toHeight);
							for (Pair<Integer, Integer> pair : buffer) {
								projected.put(pair, new Pair<Integer, Boolean>(finalHeight, false));
							}
						}
						break;
					} else {
						buffer.add(offset);
					}
				}
			}
		}
	}

	void addProjection(BlockPos pos, boolean isFuel) {
		Pair<Integer, Integer> pos2d = new Pair<Integer, Integer>(pos.getX(), pos.getZ());
		int height = -1;
		boolean hasToBeFuel = false;
		if (projected.containsKey(pos2d)) {
			height = projected.get(pos2d).getKey();
			hasToBeFuel = projected.get(pos2d).getValue();
		}
		if ((pos.getY() > height || (isFuel && !hasToBeFuel)) && (isFuel || !hasToBeFuel)) {
			projected.put(pos2d, new Pair<Integer, Boolean>(pos.getY(), isFuel));
			rangeX.min = Math.min(rangeX.min, pos.getX());
			rangeX.max = Math.max(rangeX.max, pos.getX());
			rangeZ.min = Math.min(rangeZ.min, pos.getZ());
			rangeZ.max = Math.max(rangeZ.max, pos.getZ());
		}
	}

	PWRComponentBlock getPWRBlock(BlockPos pos) {
		Block block = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
		if (block instanceof PWRComponentBlock) {
			return (PWRComponentBlock) block;
		}
		return null;
	}

	PWRComponentEntity getPWREntity(BlockPos pos) {
		PWRComponentBlock pwr = getPWRBlock(pos);
		if (pwr != null) {
			return pwr.getPWR(world, pos);
		}
		return null;
	}

	public void explorePosition(BlockPos pos) {
		if (closure) return;
		activePos.add(pos);
		for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
			for (int i = 0; i <= 1; i++) {
				BlockPos neighbor = pos.offset(facing, i + 1);
				if (!isValidPos(neighbor)) break;
				Block block = world.getBlock(neighbor.getX(), neighbor.getY(), neighbor.getZ());
				if (i == 0) {
					if (block instanceof PWRComponentBlock) {
						addPosition(neighbor);
					} else if (block instanceof CoriumFinite) {
						if (!coriums.contains(neighbor)) {
							coriums.add(neighbor);
							if (!activePos.contains(neighbor)) {
								explorePosition(neighbor);
							}
						}
					} else if (block == ModBlocks.block_corium) {
						addPosition(neighbor);
					} else if (block == ModBlocks.block_corium_cobble) {
						addPosition(neighbor);
					}
				}
				if (block instanceof PWRComponentBlock) continue;
				Material material = block.getMaterial();
				divide++;
				if (material.isSolid()) {
					float strength = block.getExplosionResistance(null, world, neighbor.getX(), neighbor.getY(), neighbor.getZ(), neighbor.getX(), neighbor.getY(), neighbor.getZ());
					sumHardness += strength;
					maxHardness = Math.max(strength, maxHardness);
				}
			}
		}
		activePos.remove(pos);
		if (activePos.isEmpty()) {
			close();
		}
	}

	public void addPosition(BlockPos pos) {
		if (closure) return;
		if (!blockPos.contains(pos)) {
			blockPos.add(pos);
			if (!world.isRemote) {
				preventScan.add(pos);
			}
			confirmLife();
			PWRComponentBlock pwr = getPWRBlock(pos);
			boolean isFuel = false;
			if (pwr != null) {
				if (pwr.tileEntityShouldCreate(world, pos)) {
					TileEntity entity = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
					if (entity instanceof PWRComponentEntity) {
						PWRComponentEntity component = (PWRComponentEntity) entity;
						if (component.canAssignCore()) {
							boolean doNotAdd = false;
							if (forcedCorePos != null && !pos.equals(forcedCorePos)) {
								doNotAdd = true;
							}
							if (!doNotAdd) {
								potentialPos.add(pos);
							}
						}
					}
					if (pwr instanceof PWRElementBlock) {
						fuelPositions.add(pos);
						isFuel = true;
					}
					if (pwr instanceof PWRControlBlock) {
						controlPositions.add(pos);
					}
				}
				if (pwr.shouldRenderOnGUI()) {
					addProjection(pos, isFuel);
				}
			}
			PWRComponentEntity entity = getPWREntity(pos);
			if (entity != null) {
				if (entity.getCore() != null) {
					if (potentialPos.contains(pos)) {
						corePos.add(pos);
					} else {
						entity.assignCore(null);
					}
				}
			}
			try {
				explorePosition(pos);
			} catch (StackOverflowError error) {
				closure = true;
				for (Object obj : world.playerEntities) {
					EntityPlayer player = (EntityPlayer) obj;
					if (LeafiaDebug.isHoldingDebugWand(player)) {
						player.addChatMessage(new TextWarningLeafia("STACK OVERFLOW! PWR too gigantic!"));
					}
				}
			}
		}
	}

	void close() {
		if (closure) return;
		closure = true;
		List<BlockPos> members = new ArrayList<BlockPos>(blockPos);

		BlockPos outCorePos = null;
		if (!world.isRemote) {
			if (corePos.size() >= 2) {
				Object[] array = corePos.toArray();
				outCorePos = (BlockPos) array[world.rand.nextInt(array.length)];
				for (BlockPos pos : corePos) {
					if (!pos.equals(outCorePos)) {
						PWRComponentEntity entity = getPWREntity(pos);
						if (entity != null) {
							entity.assignCore(null);
						}
					}
				}
			} else if (corePos.isEmpty()) {
				Object[] array = potentialPos.toArray();
				if (array.length > 0) {
					outCorePos = (BlockPos) array[world.rand.nextInt(array.length)];
				}
			} else {
				outCorePos = (BlockPos) corePos.toArray()[0];
			}
		} else {
			outCorePos = triggerPos;
		}

		Set<BlockPos> channels = new LeafiaSet<BlockPos>();
		Set<BlockPos> exchangers = new LeafiaSet<BlockPos>();
		Set<PWRElementTE> teElements = new LeafiaSet<PWRElementTE>();
		int conductors = 0;
		for (BlockPos pos : members) {
			boolean shouldHaveCoreCoords = false;
			PWRComponentBlock pwr = getPWRBlock(pos);
			if (pwr != null) {
				shouldHaveCoreCoords = pwr.tileEntityShouldCreate(world, pos);
				if (pwr instanceof PWRChannelBlock) {
					channels.add(pos);
				}
				if (pwr instanceof PWRConductorBlock) {
					channels.add(pos);
					conductors++;
				}
				if (pwr instanceof PWRExchangerBlock) {
					exchangers.add(pos);
				}
			}
			PWRComponentEntity entity = getPWREntity(pos);
			if (entity != null) {
				if (!world.isRemote) {
					PWRData link = entity.getCoreByCorePos();
					if (link != null && !members.contains(link.corePos)) {
						if (isMeltdown) {
							link.explode(world, null, null, 1);
							return;
						}
					}
					if (entity instanceof PWRElementTE) {
						teElements.add((PWRElementTE) entity);
					}
				}
				entity.setCoreLink(shouldHaveCoreCoords ? outCorePos : null);
			}
		}

		if (outCorePos != null) {
			PWRComponentEntity entity = getPWREntity(outCorePos);
			if (entity != null) {
				if (entity.getCore() == null && !world.isRemote) {
					entity.assignCore(new PWRData((TileEntity) entity));
				}
				PWRData core = entity.getCore();
				if (core != null) {
					core.members = blockPos;
					core.controls = controlPositions;
					core.fuels = fuelPositions;
					if (!world.isRemote) {
						core.coriums = this.coriums.size();
						float avg = sumHardness / Math.max(divide, 1);
						float hardness = avg * 0.8f + maxHardness * 0.2f;
						core.toughness = (int) (Math.pow(hardness, 0.25) * 4800);
						core.lastChannels = channels.size();
						core.lastConductors = conductors;
						core.resizeTanks(channels.size(), conductors);
						gridFill();
						LeafiaSet<BlockPos> projection = new LeafiaSet<BlockPos>();
						for (Entry<Pair<Integer, Integer>, Pair<Integer, Boolean>> entry : projected.entrySet()) {
							projection.add(new BlockPos(entry.getKey().getKey(), entry.getValue().getKey(), entry.getKey().getValue()));
						}
						core.projection = projection;
						core.onDiagnosis(world);
					}
				}
			}
		}

		if (!world.isRemote) {
			for (BlockPos pos : members) {
				PWRComponentEntity entity = getPWREntity(pos);
				if (entity != null) {
					entity.onDiagnosis();
				}
			}
		}

		float channelRange = 3f;
		float channelExponent = 0.2f;
		for (PWRElementTE elm : teElements) {
			if (!elm.isInvalid()) {
				BlockPos pos = new BlockPos(elm.xCoord, elm.yCoord, elm.zCoord);
				int height = elm.getHeight();
				float ch = 0;
				float ex = 0;
				for (BlockPos channel : channels) {
					int lx = channel.getX() - pos.getX();
					int ly = channel.getY() - pos.getY();
					int lz = channel.getZ() - pos.getZ();
					ly += MathHelper.clamp_int(-ly, 0, height);
					double dist = Math.sqrt(lx * lx + ly * ly + lz * lz);
					ch += Math.pow(Math.max(1 - dist / channelRange, 0), channelExponent);
				}
				for (BlockPos exchanger : exchangers) {
					int lx = exchanger.getX() - pos.getX();
					int ly = exchanger.getY() - pos.getY();
					int lz = exchanger.getZ() - pos.getZ();
					ly += MathHelper.clamp_int(-ly, 0, height);
					double dist = Math.sqrt(lx * lx + ly * ly + lz * lz);
					ex += Math.pow(Math.max(1 - dist / channelRange, 0), channelExponent);
				}
				elm.channelScale = (float) (Math.pow(ch, 0.35) / Math.pow(height, 0.35));
				elm.exchangerScale = 1 + ex / height;
			}
		}
		LeafiaDebug.debugLog(world, "PWR Diagnosis complete, core position " + ((outCorePos == null) ? "removed" : "set"));
	}

	public void confirmLife() {
		lastConfirmed = MathLeafia.getTime32s();
	}

	public int checkTimeElapsed() {
		return MathLeafia.getTimeDifference32s(MathLeafia.getTime32s(), lastConfirmed);
	}

	public void destroy() {
		ongoing.remove(this);
		if (world == null || world.playerEntities == null) return;
		LeafiaDebug.debugLog(world, "PWR Diagnosis instance removed");
	}
}
