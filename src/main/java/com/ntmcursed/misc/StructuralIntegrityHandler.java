package com.ntmcursed.misc;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.BlockHatch;
import com.hbm.blocks.machine.FusionHatch;
import com.hbm.blocks.machine.MachineChungus;
import com.hbm.blocks.machine.MachineCoker;
import com.hbm.blocks.machine.MachineElectrolyser;
import com.hbm.blocks.machine.MachineExcavator;
import com.hbm.blocks.machine.MachineFrackingTower;
import com.hbm.blocks.machine.MachineICF;
import com.hbm.blocks.machine.MachineMiningLaser;
import com.hbm.blocks.machine.MachineOilWell;
import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.machines.elevators.floors.EvFloor;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.hooks.EarlyMixinHooks;
import com.ntmcursed.hooks.EarlyMixinHooks.NeighborNotifyHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * 1.7.10 port of upstream {@code StructuralIntegrityHandler}.
 */
public class StructuralIntegrityHandler {

	public static final StructuralIntegrityHandler SERVER = new StructuralIntegrityHandler();
	public static final StructuralIntegrityHandler LOCAL = new StructuralIntegrityHandler();
	public static boolean AUTOMATIC = CursedConfig.structuralIntegrity;

	private static final int MAX_DEPTH = 50;
	private static final ForgeDirection[] HORIZONTALS = {
		ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST
	};

	public static int calculations = 0;
	public static final LongHashSet blockedPoses = new LongHashSet();
	public static final Set<Integer> blacklistedDimensions = new HashSet<Integer>();

	private static boolean hooksRegistered = false;

	public static void register() {
		AUTOMATIC = CursedConfig.structuralIntegrity;
		if (hooksRegistered) {
			return;
		}
		hooksRegistered = true;

		EarlyMixinHooks.registerNeighborNotifyHandler(new NeighborNotifyHandler() {
			@Override
			public void onNeighborNotify(World world, int x, int y, int z, Block neighborBlock, int skipSide) {
				if (!AUTOMATIC || world == null || world.isRemote) {
					return;
				}
				for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
					if (dir.ordinal() == skipSide) {
						continue;
					}
					handleBlock(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
				}
			}
		});

		FMLCommonHandler.instance().bus().register(new TickResetter());
	}

	public static final class TickResetter {
		@SubscribeEvent
		public void onServerTick(ServerTickEvent event) {
			if (event.phase == Phase.START) {
				calculations = 0;
				blockedPoses.clear();
			}
		}
	}

	/** Compact primitive {@code long} hash set avoiding boxed {@code Long} churn on hot BFS paths. */
	public static final class LongHashSet {
		private static final long EMPTY = Long.MIN_VALUE;
		private long[] keys;
		private int mask;
		private int size;
		private int threshold;
		private boolean containsEmptyKey = false;

		public LongHashSet() {
			init(16);
		}

		private void init(int cap) {
			keys = new long[cap];
			Arrays.fill(keys, EMPTY);
			mask = cap - 1;
			threshold = (cap * 3) >> 2;
		}

		private static int mix(long z) {
			z = (z ^ (z >>> 33)) * 0xff51afd7ed558ccdL;
			z = (z ^ (z >>> 33)) * 0xc4ceb9fe1a85ec53L;
			return (int) (z ^ (z >>> 33));
		}

		public boolean contains(long k) {
			if (k == EMPTY) {
				return containsEmptyKey;
			}
			int idx = mix(k) & mask;
			while (true) {
				long cur = keys[idx];
				if (cur == EMPTY) {
					return false;
				}
				if (cur == k) {
					return true;
				}
				idx = (idx + 1) & mask;
			}
		}

		public boolean add(long k) {
			if (k == EMPTY) {
				if (containsEmptyKey) {
					return false;
				}
				containsEmptyKey = true;
				return true;
			}
			if (size >= threshold) {
				rehash(keys.length << 1);
			}
			int idx = mix(k) & mask;
			while (true) {
				long cur = keys[idx];
				if (cur == EMPTY) {
					keys[idx] = k;
					size++;
					return true;
				}
				if (cur == k) {
					return false;
				}
				idx = (idx + 1) & mask;
			}
		}

		public void addAll(LongHashSet other) {
			if (other.containsEmptyKey) {
				add(EMPTY);
			}
			long[] arr = other.keys;
			for (int i = 0; i < arr.length; i++) {
				if (arr[i] != EMPTY) {
					add(arr[i]);
				}
			}
		}

		public void clear() {
			if (size > 0) {
				Arrays.fill(keys, EMPTY);
				size = 0;
			}
			containsEmptyKey = false;
		}

		private void rehash(int newCap) {
			long[] old = keys;
			init(newCap);
			size = 0;
			for (int i = 0; i < old.length; i++) {
				if (old[i] != EMPTY) {
					add(old[i]);
				}
			}
		}
	}

	private static long packPos(int x, int y, int z) {
		return (((long) (x & 0x3FFFFFF)) << 38) | (((long) (z & 0x3FFFFFF)) << 12) | (y & 0xFFFL);
	}

	public static void collapse(World world, BlockPos pos) {
		collapse(world, pos.getX(), pos.getY(), pos.getZ());
	}

	public static void collapse(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block instanceof BlockAir) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		if (LeafiaUtil.isSolidVisibleCube(world, x, y, z)) {
			EntityFallingBlock fallingBlock = new EntityFallingBlock(world, x + 0.5D, y + 0.5D, z + 0.5D, block, meta);
			fallingBlock.field_145812_b = 1; // fallTime = 1 so it falls immediately
			world.setBlockToAir(x, y, z);
			world.spawnEntityInWorld(fallingBlock);
		} else {
			world.func_147480_a(x, y, z, true);
		}
	}

	private static final class GM {
		final int glue;
		final int mass;

		GM(int g, int m) {
			this.glue = g;
			this.mass = m;
		}
	}

	private static final IdentityHashMap<Material, GM> GLUE_MASS_MAP = new IdentityHashMap<Material, GM>();

	static {
		GM iron = new GM(40, 5);
		GLUE_MASS_MAP.put(Material.anvil, iron);
		GLUE_MASS_MAP.put(Material.iron, iron);
		GLUE_MASS_MAP.put(Material.wood, new GM(6, 1));
		blacklistedDimensions.add(-1);
		blacklistedDimensions.add(1);
	}

	public static int getGlue(Block block, int meta, @Nullable World world, int x, int y, int z) {
		if (block instanceof BlockDummyable) {
			if (meta >= 12) {
				return 0;
			}
			if (block instanceof MachineElectrolyser) return 22;
			if (block instanceof RBMKBase) return 20;
			if (block instanceof MachineFrackingTower) return 62;
			if (block instanceof MachineICF) return 22;
			if (block instanceof MachineCoker) return 32;
			if (block instanceof MachineOilWell) return 22;
			if (block instanceof MachineExcavator) return 42;
			if (block instanceof BlockHatch || block instanceof FusionHatch
				|| block == ModBlocks.silo_hatch || block == ModBlocks.silo_hatch_large) {
				return 22;
			}
			if (block instanceof MachineMiningLaser) return 22;
			if (block instanceof MachineChungus) return 22;
			return 0;
		}
		if (block == ModBlocks.dfc_core) {
			return 0;
		}
		if (block instanceof EvFloor) {
			return 1;
		}
		Material mat = block.getMaterial();
		if (mat == Material.rock) {
			return 25;
		}
		GM gm = GLUE_MASS_MAP.get(mat);
		int glue = gm == null ? 12 : gm.glue;
		if (block == ModBlocks.concrete_rebar) {
			glue *= 8;
		}
		if (block == ModBlocks.steel_scaffold) {
			glue *= 4;
		}
		return glue;
	}

	public static int getMass(Block block, int meta, @Nullable World world, int x, int y, int z) {
		if (block instanceof BlockDummyable) {
			if (block instanceof RBMKBase) {
				return 1;
			}
			return 10;
		}
		if (block == ModBlocks.dfc_core || block instanceof EvFloor) {
			return 0;
		}
		Material mat = block.getMaterial();
		if (mat == Material.rock) {
			return 1 + Math.min((int) Math.pow(Math.max(0.0F, block.getExplosionResistance(null)), 0.45D) / 2, 15);
		}
		GM gm = GLUE_MASS_MAP.get(mat);
		int mass = gm == null ? 1 : gm.mass;
		if (!block.renderAsNormalBlock()) {
			mass /= 3;
		}
		return Math.max(mass, 1);
	}

	public static class SimulationData {
		public double maxRatio = 0.0D;
		public double maxMass = 0.0D;
		public double maxGlue = 0.0D;
	}

	public static class CalStack {
		public int mass;
		public int glue;
		public int count;
		public boolean terminate;
		public boolean bottomReached;
		LongHashSet ignore;
		LongHashSet supporteds;
		final LongHashSet newIgnore = new LongHashSet();
		CalStack parent;
		SimulationData simulation = null;
		Set<BlockPos> checkPoses = new HashSet<BlockPos>();

		public CalStack(int mass) {
			this.mass = mass;
		}

		void reset(int mass, int count, LongHashSet ignore, LongHashSet supporteds, CalStack parent) {
			this.mass = mass;
			this.glue = 0;
			this.count = count;
			this.terminate = false;
			this.bottomReached = false;
			this.ignore = ignore;
			this.supporteds = supporteds;
			this.parent = parent;
			this.newIgnore.clear();
			this.simulation = parent.simulation;
			this.checkPoses = parent.checkPoses;
		}
	}

	private final CalStack[] framePool = new CalStack[MAX_DEPTH + 2];
	private final LongHashSet rootIgnore = new LongHashSet();
	private final LongHashSet rootSupporteds = new LongHashSet();

	private CalStack frame(int depth) {
		CalStack f = framePool[depth];
		if (f == null) {
			framePool[depth] = f = new CalStack(0);
		}
		return f;
	}

	static boolean needsSupport(Block block) {
		return block != null && block.getMaterial().isSolid();
	}

	void calculate(CalStack stack, World world, int baseX, int baseY, int baseZ) {
		int maxRelativeY = 0;
		int minRelativeY = 0;
		LongHashSet newIgnore = stack.newIgnore;
		LongHashSet ignore = stack.ignore;
		LongHashSet supporteds = stack.supporteds;

		Block rootBlock = world.getBlock(baseX, baseY, baseZ);
		int rootMeta = world.getBlockMetadata(baseX, baseY, baseZ);
		stack.mass += getMass(rootBlock, rootMeta, world, baseX, baseY, baseZ);
		newIgnore.add(packPos(baseX, baseY, baseZ));

		int extraMass = 0;

		int upY = baseY;
		while (true) {
			upY++;
			if (upY < 0 || upY >= 256) {
				break;
			}
			long key = packPos(baseX, upY, baseZ);
			if (ignore.contains(key)) {
				break;
			}
			Block b = world.getBlock(baseX, upY, baseZ);
			if (!needsSupport(b)) {
				break;
			}
			int m = world.getBlockMetadata(baseX, upY, baseZ);
			newIgnore.add(key);
			maxRelativeY++;
			extraMass += Math.max(getMass(b, m, world, baseX, upY, baseZ) - getGlue(b, m, world, baseX, upY, baseZ), 0);
		}

		int downY = baseY;
		while (true) {
			downY--;
			if (downY < 0 || downY >= 256) {
				stack.bottomReached = true;
				ignore.addAll(newIgnore);
				stack.glue = Integer.MAX_VALUE;
				return;
			}
			long key = packPos(baseX, downY, baseZ);
			if (ignore.contains(key)) {
				break;
			}
			Block b = world.getBlock(baseX, downY, baseZ);
			if (!needsSupport(b)) {
				break;
			}
			int m = world.getBlockMetadata(baseX, downY, baseZ);
			newIgnore.add(key);
			minRelativeY--;
			extraMass += Math.max(getMass(b, m, world, baseX, downY, baseZ) - getGlue(b, m, world, baseX, downY, baseZ), 0);
		}
		ignore.addAll(newIgnore);
		stack.mass += extraMass;

		if (stack.count > MAX_DEPTH) {
			return;
		}

		int cachedCx = Integer.MIN_VALUE;
		int cachedCz = Integer.MIN_VALUE;
		boolean cachedLoaded = false;

		int mass = stack.mass;
		int glue = stack.glue;

		outer:
		for (int yo = minRelativeY; yo <= maxRelativeY; yo++) {
			for (ForgeDirection face : HORIZONTALS) {
				int nx = baseX + face.offsetX;
				int ny = baseY + yo;
				int nz = baseZ + face.offsetZ;

				int cx = nx >> 4;
				int cz = nz >> 4;
				if (cx != cachedCx || cz != cachedCz) {
					cachedCx = cx;
					cachedCz = cz;
					cachedLoaded = world.getChunkProvider().chunkExists(cx, cz);
				}
				if (!cachedLoaded) {
					stack.terminate = true;
					return;
				}
				if (ny < 0 || ny >= 256) {
					continue;
				}

				Block nBlock = world.getBlock(nx, ny, nz);
				if (!needsSupport(nBlock)) {
					continue;
				}
				int nMeta = world.getBlockMetadata(nx, ny, nz);
				int glueAdd = getGlue(nBlock, nMeta, world, nx, ny, nz);
				long neighborLong = packPos(nx, ny, nz);

				if (!ignore.contains(neighborLong)) {
					CalStack next = frame(stack.count + 1);
					stack.mass = mass;
					stack.glue = glue;
					next.reset(stack.mass, stack.count + 1, ignore, supporteds, stack);
					calculate(next, world, nx, ny, nz);
					if (next.terminate) {
						stack.terminate = true;
						return;
					}
					if (next.mass <= next.glue) {
						supporteds.addAll(next.newIgnore);
					}
				}
				if (supporteds.contains(neighborLong)) {
					stack.glue += glueAdd;
					supporteds.addAll(newIgnore);
					stack.checkPoses.add(new BlockPos(baseX, baseY + minRelativeY, baseZ));
					if (stack.glue >= stack.mass) {
						break outer;
					}
				}
			}
		}

		if (stack.parent == null) {
			if (stack.mass > stack.glue) {
				if (stack.simulation == null) {
					collapse(world, baseX, baseY + minRelativeY, baseZ);
				} else {
					stack.simulation.maxRatio = 1.0D;
				}
			}
		} else {
			stack.parent.mass = Math.max(stack.mass, stack.parent.mass);
		}
		if (stack.simulation != null) {
			if (stack.parent == null && stack.mass > stack.glue) {
				stack.simulation.maxRatio = 1.0D;
			}
			stack.simulation.maxMass = Math.max(stack.simulation.maxMass, stack.mass);
			stack.simulation.maxGlue = Math.max(stack.simulation.maxGlue, stack.glue);
		}
	}

	static boolean isChunkLoaded(World world, int x, int z) {
		return world.getChunkProvider().chunkExists(x >> 4, z >> 4);
	}

	public static void handleBlock(World world, BlockPos pos) {
		SERVER.handleBlock(world, pos.getX(), pos.getY(), pos.getZ(), false, false, null);
	}

	public static void handleBlock(World world, int x, int y, int z) {
		SERVER.handleBlock(world, x, y, z, false, false, null);
	}

	public static SimulationData handleBlockSimulate(World world, BlockPos pos, @Nullable Block forcedBlock) {
		return LOCAL.handleBlock(world, pos.getX(), pos.getY(), pos.getZ(), true, false, forcedBlock);
	}

	public SimulationData handleBlock(World world, BlockPos pos, boolean simulate, boolean verifyMode, @Nullable Block forcedBlock) {
		return handleBlock(world, pos.getX(), pos.getY(), pos.getZ(), simulate, verifyMode, forcedBlock);
	}

	public SimulationData handleBlock(World world, int x, int y, int z, boolean simulate, boolean verifyMode, @Nullable Block forcedBlock) {
		if (world == null || (world.isRemote && !simulate)) {
			return null;
		}
		if (blacklistedDimensions.contains(world.provider.dimensionId)) {
			return null;
		}
		if (y < 0 || y >= 256) {
			return null;
		}
		if (!verifyMode && calculations > 200 && !simulate) {
			return null;
		}
		if (!isChunkLoaded(world, x, z)) {
			return null;
		}
		Block block = forcedBlock != null ? forcedBlock : world.getBlock(x, y, z);
		if (!needsSupport(block)) {
			return null;
		}
		long key = packPos(x, y, z);
		if (blockedPoses.contains(key)) {
			return null;
		}
		if (!simulate) {
			blockedPoses.add(key);
		}
		if (!simulate && !verifyMode) {
			calculations++;
		}
		rootIgnore.clear();
		rootSupporteds.clear();
		CalStack stacc = new CalStack(0);
		stacc.ignore = rootIgnore;
		stacc.supporteds = rootSupporteds;
		if (simulate) {
			stacc.simulation = new SimulationData();
		}
		calculate(stacc, world, x, y, z);
		if (stacc.simulation != null && stacc.simulation.maxRatio <= 0.0D) {
			if (stacc.simulation.maxGlue == 0.0D) {
				stacc.simulation.maxRatio = stacc.simulation.maxMass <= 0.0D ? 0.0D : 1.0D;
			} else {
				stacc.simulation.maxRatio = Math.min(stacc.simulation.maxMass / stacc.simulation.maxGlue, 0.99D);
			}
		}
		return stacc.simulation;
	}
}
