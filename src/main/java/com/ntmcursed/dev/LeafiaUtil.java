package com.ntmcursed.dev;

import api.hbm.fluidmk2.IFluidConnectorMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.TileEntityProxyBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.dev.firestorm.IFirestormBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.IFluidHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class LeafiaUtil {
	public static int colorFromTextFormat(EnumChatFormatting formatting) {
		int index = formatting.ordinal();
		if (index > 15) return 0xFFFFFF;
		int offset = (index >> 3) * 0x55;
		return (offset << 16) + (offset << 8) + offset
			+ ((index >> 2 & 1) * 0xAA << 16)
			+ ((index >> 1 & 1) * 0xAA << 8)
			+ ((index & 1) * 0xAA);
	}

	public static boolean isSolidVisibleCube(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block.isOpaqueCube() && block.renderAsNormalBlock() && block.getMaterial().isSolid() && !block.getMaterial().isReplaceable();
	}

	public static AxisAlignedBB createAABB(Vec3 min, Vec3 max) {
		return AxisAlignedBB.getBoundingBox(min.xCoord, min.yCoord, min.zCoord, max.xCoord, max.yCoord, max.zCoord);
	}

	public static Vec3 getKnockback(Vec3 entityPos, Vec3 blastPos, double amplitude) {
		// Explicit (entityPos - blastPos) because 1.7.10 Vec3.subtract(b) computes (b - this).
		double dx = entityPos.xCoord - blastPos.xCoord;
		double dy = entityPos.yCoord - blastPos.yCoord;
		double dz = entityPos.zCoord - blastPos.zCoord;
		double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (dist < 1e-6) return Vec3.createVectorHelper(0, 0, 0);
		float force = (float) Math.pow(Math.pow(Math.max(amplitude - dist * 0.5, 0) / amplitude, 2) * amplitude, 0.9) / 4f;
		return Vec3.createVectorHelper(dx / dist * force, dy / dist * force, dz / dist * force);
	}

	public static boolean isRegexValid(String regex) {
		try {
			Pattern.compile(regex);
			return true;
		} catch (PatternSyntaxException ignored) {
			return false;
		}
	}

	public static boolean matchesRegex(String value, String regex) {
		try {
			return value.matches(regex);
		} catch (PatternSyntaxException ignored) {
			return false;
		}
	}

	private static Vec3 vecAdd(Vec3 a, Vec3 b) {
		return Vec3.createVectorHelper(a.xCoord + b.xCoord, a.yCoord + b.yCoord, a.zCoord + b.zCoord);
	}

	private static Vec3 vecScale(Vec3 v, double s) {
		return Vec3.createVectorHelper(v.xCoord * s, v.yCoord * s, v.zCoord * s);
	}

	public static class LeafiaRayTraceConfig {
		public final World world;
		public final Vec3 start;
		public final Vec3 end;
		public final Vec3 unitDir;
		public final ForgeDirection pivotAxisFace;
		public final Vec3 secondaryVector;

		LeafiaRayTraceConfig(World world, Vec3 start, Vec3 end, Vec3 unitDir, ForgeDirection pivotAxisFace, Vec3 secondaryVector) {
			this.world = world;
			this.start = start;
			this.end = end;
			this.unitDir = unitDir;
			this.pivotAxisFace = pivotAxisFace;
			this.secondaryVector = secondaryVector;
		}
	}

	public static class LeafiaRayTraceProgress {
		public final int distanceAlongPivot;
		public final Vec3 posIntended;
		public final BlockPos posSnapped;
		public final Block block;
		public final int meta;
		public final Material material;
		public boolean stop = false;

		LeafiaRayTraceProgress(int distanceAlongPivot, Vec3 posIntended, BlockPos posSnapped, Block block, int meta, Material material) {
			this.distanceAlongPivot = distanceAlongPivot;
			this.posIntended = posIntended;
			this.posSnapped = posSnapped;
			this.block = block;
			this.meta = meta;
			this.material = material;
		}
	}

	public static class LeafiaRayTraceControl<T> {
		final T value;
		final boolean stop;
		final boolean overwrite;

		private LeafiaRayTraceControl(T value, boolean stop, boolean overwrite) {
			this.value = value;
			this.stop = stop;
			this.overwrite = overwrite;
		}
	}

	public static class LeafiaRayTraceController<T> {
		public LeafiaRayTraceControl<T> RETURN(T value) { return new LeafiaRayTraceControl<>(value, true, true); }
		public LeafiaRayTraceControl<T> BREAK() { return new LeafiaRayTraceControl<>(null, true, false); }
		public LeafiaRayTraceControl<T> CONTINUE(T value) { return new LeafiaRayTraceControl<>(value, false, true); }
		public LeafiaRayTraceControl<T> CONTINUE() { return new LeafiaRayTraceControl<>(null, false, false); }
		private LeafiaRayTraceController() {}
	}

	@FunctionalInterface
	public interface LeafiaRayTraceFunction<T> {
		LeafiaRayTraceControl<T> process(LeafiaRayTraceController<T> process, LeafiaRayTraceConfig config, LeafiaRayTraceProgress current);
	}

	public static <T> T leafiaRayTraceBlocksCustom(World world, Vec3 start, Vec3 end, LeafiaRayTraceFunction<T> callback) {
		Vec3 direction = Vec3.createVectorHelper(end.xCoord - start.xCoord, end.yCoord - start.yCoord, end.zCoord - start.zCoord);
		Vec3 unit = direction.normalize();
		double[] inclinations = new double[2];
		double maxAxisValue;

		Vec3 dirAbs = Vec3.createVectorHelper(Math.abs(direction.xCoord), Math.abs(direction.yCoord), Math.abs(direction.zCoord));
		Vec3 mVector;
		Vec3 aVector;
		Vec3 bVector;
		ForgeDirection facing;
		if (dirAbs.xCoord == 0 && dirAbs.yCoord == 0 && dirAbs.zCoord == 0) {
			facing = ForgeDirection.EAST;
			mVector = Vec3.createVectorHelper(1, 0, 0);
			aVector = Vec3.createVectorHelper(0, 1, 0);
			bVector = Vec3.createVectorHelper(0, 0, 1);
			inclinations[0] = 0;
			inclinations[1] = 0;
			maxAxisValue = 0;
		} else if ((dirAbs.xCoord >= dirAbs.yCoord) && (dirAbs.xCoord >= dirAbs.zCoord)) {
			facing = (direction.xCoord > 0) ? ForgeDirection.EAST : ForgeDirection.WEST;
			mVector = Vec3.createVectorHelper(1, 0, 0);
			aVector = Vec3.createVectorHelper(0, 1, 0);
			bVector = Vec3.createVectorHelper(0, 0, 1);
			inclinations[0] = direction.yCoord / dirAbs.xCoord;
			inclinations[1] = direction.zCoord / dirAbs.xCoord;
			maxAxisValue = direction.xCoord;
		} else if ((dirAbs.yCoord >= dirAbs.xCoord) && (dirAbs.yCoord >= dirAbs.zCoord)) {
			facing = (direction.yCoord > 0) ? ForgeDirection.UP : ForgeDirection.DOWN;
			mVector = Vec3.createVectorHelper(0, 1, 0);
			aVector = Vec3.createVectorHelper(1, 0, 0);
			bVector = Vec3.createVectorHelper(0, 0, 1);
			inclinations[0] = direction.xCoord / dirAbs.yCoord;
			inclinations[1] = direction.zCoord / dirAbs.yCoord;
			maxAxisValue = direction.yCoord;
		} else if ((dirAbs.zCoord >= dirAbs.xCoord) && (dirAbs.zCoord >= dirAbs.yCoord)) {
			facing = (direction.zCoord > 0) ? ForgeDirection.SOUTH : ForgeDirection.NORTH;
			mVector = Vec3.createVectorHelper(0, 0, 1);
			aVector = Vec3.createVectorHelper(1, 0, 0);
			bVector = Vec3.createVectorHelper(0, 1, 0);
			inclinations[0] = direction.xCoord / dirAbs.zCoord;
			inclinations[1] = direction.yCoord / dirAbs.zCoord;
			maxAxisValue = direction.zCoord;
		} else {
			throw new RuntimeException("Cannot find maximum axis :/");
		}

		LeafiaRayTraceConfig config = new LeafiaRayTraceConfig(
			world, start, end, unit, facing,
			vecAdd(vecScale(aVector, inclinations[0]), vecScale(bVector, inclinations[1]))
		);
		LeafiaRayTraceController<T> session = new LeafiaRayTraceController<>();
		T returnValue = null;
		int maxSteps = (int) Math.floor(Math.abs(maxAxisValue));
		for (int m = 0; m <= maxSteps; m++) {
			Vec3 posVec = vecAdd(
				vecAdd(start, vecScale(mVector, m * Math.signum(maxAxisValue))),
				vecAdd(vecScale(aVector, m * inclinations[0]), vecScale(bVector, m * inclinations[1]))
			);
			int aMin = (int) Math.floor(Math.abs(inclinations[0] * m));
			int aMax = (int) Math.ceil(Math.abs(inclinations[0] * m));
			int bMin = (int) Math.floor(Math.abs(inclinations[1] * m));
			int bMax = (int) Math.ceil(Math.abs(inclinations[1] * m));
			for (int a = aMin; a <= aMax; a++) {
				for (int b = bMin; b <= bMax; b++) {
					Vec3 snappedVec = vecAdd(
						vecAdd(start, vecScale(mVector, m * Math.signum(maxAxisValue))),
						vecAdd(vecScale(aVector, a * Math.signum(inclinations[0])), vecScale(bVector, b * Math.signum(inclinations[1])))
					);
					BlockPos pos = new BlockPos(snappedVec.xCoord, snappedVec.yCoord, snappedVec.zCoord);
					int px = pos.getX(), py = pos.getY(), pz = pos.getZ();
					if (py >= 0 && py < world.getHeight() && world.blockExists(px, py, pz)) {
						Block block = world.getBlock(px, py, pz);
						int meta = world.getBlockMetadata(px, py, pz);
						LeafiaRayTraceProgress progress = new LeafiaRayTraceProgress(
							m, posVec, pos, block, meta, block.getMaterial()
						);
						LeafiaRayTraceControl<T> signal = callback.process(session, config, progress);
						if (signal.overwrite) returnValue = signal.value;
						if (signal.stop) return returnValue;
					}
				}
			}
		}
		return returnValue;
	}

	@Nullable
	public static MovingObjectPosition leafiaRayTraceBlocks(World world, Vec3 start, Vec3 end, boolean stopOnLiquid, boolean ignoreBlockWithoutBoundingBox, boolean returnLastUncollidableBlock) {
		return leafiaRayTraceBlocksCustom(world, start, end, new LeafiaRayTraceFunction<MovingObjectPosition>() {
			@Override
			public LeafiaRayTraceControl<MovingObjectPosition> process(LeafiaRayTraceController<MovingObjectPosition> process, LeafiaRayTraceConfig config, LeafiaRayTraceProgress current) {
				Block block = current.block;
				BlockPos pos = current.posSnapped;
				int px = pos.getX(), py = pos.getY(), pz = pos.getZ();
				Vec3 posVec = current.posIntended;
				Vec3 unit = config.unitDir;
				if (!ignoreBlockWithoutBoundingBox || current.material == Material.portal || block.getCollisionBoundingBoxFromPool(world, px, py, pz) != null) {
					if (block.canCollideCheck(current.meta, stopOnLiquid)) {
						Vec3 segStart = Vec3.createVectorHelper(
							posVec.xCoord - unit.xCoord * 2,
							posVec.yCoord - unit.yCoord * 2,
							posVec.zCoord - unit.zCoord * 2
						);
						Vec3 segEnd = Vec3.createVectorHelper(
							posVec.xCoord + unit.xCoord * 2,
							posVec.yCoord + unit.yCoord * 2,
							posVec.zCoord + unit.zCoord * 2
						);
						MovingObjectPosition result = block.collisionRayTrace(world, px, py, pz, segStart, segEnd);
						if (result != null) {
							return process.RETURN(result);
						}
					} else if (returnLastUncollidableBlock) {
						return process.CONTINUE(new MovingObjectPosition(px, py, pz, config.pivotAxisFace.ordinal(), posVec, false));
					}
				}
				return process.CONTINUE();
			}
		});
	}

	public static AxisAlignedBB getAABBRadius(Vec3 center, double radius) {
		return AxisAlignedBB.getBoundingBox(
			center.xCoord - radius, center.yCoord - radius, center.zCoord - radius,
			center.xCoord + radius, center.yCoord + radius, center.zCoord + radius
		);
	}

	public static Vec3 getBlockPosCenter(BlockPos pos) {
		return Vec3.createVectorHelper(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
	}

	public interface FFConnectHook {
		@Nullable
		Boolean canConnect(IBlockAccess world, BlockPos pos, TileEntity te, TileEntity mainTE, @Nullable FluidType type, @Nullable ForgeDirection facing);
	}

	public static final List<FFConnectHook> FF_CONNECT_HOOKS = new ArrayList<>();
	public static final List<BiConsumer<net.minecraftforge.fluids.FluidTank, net.minecraftforge.fluids.FluidTank>> FF_TAG_TRANSFER_HOOKS = new ArrayList<>();

	public static boolean canConnectFF(IBlockAccess world, int x, int y, int z, ForgeDirection dir, FluidType type) {
		return canConnectFF(world, new BlockPos(x, y, z), type, dir.getOpposite());
	}

	public static boolean canConnectFF(IBlockAccess world, BlockPos pos, @Nullable FluidType type, @Nullable ForgeDirection facing) {
		TileEntity tileentity = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (tileentity == null) return false;
		TileEntity mainTE = tileentity;
		if (tileentity instanceof TileEntityProxyBase) {
			mainTE = ((TileEntityProxyBase) tileentity).getTE();
		}
		for (FFConnectHook hook : FF_CONNECT_HOOKS) {
			Boolean res = hook.canConnect(world, pos, tileentity, mainTE, type, facing);
			if (res != null) return res.booleanValue();
		}
		if (tileentity instanceof IFluidConnectorMK2 && type != null && facing != null) {
			return ((IFluidConnectorMK2) tileentity).canConnect(type, facing);
		}
		if (mainTE instanceof IFluidHandler) {
			return true;
		}
		return false;
	}

	public static boolean canConnectFF(IBlockAccess world, BlockPos pos, @Nullable Fluid fluid, @Nullable ForgeDirection facing) {
		TileEntity tileentity = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
		if (tileentity == null) return false;
		TileEntity mainTE = tileentity;
		if (tileentity instanceof TileEntityProxyBase) {
			mainTE = ((TileEntityProxyBase) tileentity).getTE();
		}
		for (FFConnectHook hook : FF_CONNECT_HOOKS) {
			Boolean res = hook.canConnect(world, pos, tileentity, mainTE, null, facing);
			if (res != null) return res.booleanValue();
		}
		if (mainTE instanceof IFluidHandler) {
			if (fluid == null || facing == null) return true;
			IFluidHandler handler = (IFluidHandler) mainTE;
			return handler.canFill(facing, fluid) || handler.canDrain(facing, fluid);
		}
		return false;
	}

	public static int fillFF(net.minecraftforge.fluids.FluidTank sending, net.minecraftforge.fluids.FluidTank receiving, int amount) {
		if (sending == null || receiving == null || sending.getFluid() == null) return 0;
		if (amount <= 0) return 0;
		net.minecraftforge.fluids.FluidStack sendingStack = sending.getFluid();
		net.minecraftforge.fluids.FluidStack receivingStack = receiving.getFluid();
		if (receivingStack != null && !receivingStack.isFluidEqual(sendingStack)) return 0;

		int available = Math.min(amount, sending.getFluidAmount());
		int space = receiving.getCapacity() - receiving.getFluidAmount();
		int toFill = Math.min(available, space);
		if (toFill <= 0) return 0;

		if (receivingStack == null) {
			net.minecraftforge.fluids.FluidStack stack = sendingStack.copy();
			stack.amount = toFill;
			receiving.setFluid(stack);
		} else {
			receivingStack.amount += toFill;
			transferFluidTags(sendingStack, receivingStack);
		}
		for (BiConsumer<net.minecraftforge.fluids.FluidTank, net.minecraftforge.fluids.FluidTank> hook : FF_TAG_TRANSFER_HOOKS) {
			hook.accept(sending, receiving);
		}
		sending.drain(toFill, true);
		return toFill;
	}

	@SuppressWarnings("unchecked")
	public static void transferFluidTags(net.minecraftforge.fluids.FluidStack sending, net.minecraftforge.fluids.FluidStack receiving) {
		if (sending == null || receiving == null || sending.tag == null) return;
		if (receiving.tag == null) {
			NBTTagCompound copy = new NBTTagCompound();
			for (Object keyObj : sending.tag.func_150296_c()) {
				String key = (String) keyObj;
				NBTBase tagVal = sending.tag.getTag(key);
				if (tagVal != null) {
					copy.setTag(key, tagVal.copy());
				}
			}
			receiving.tag = copy;
		}
	}

	public static boolean setTypeExcluding(FluidTank tank, int in, int out, ItemStack[] slots, FluidType... excludeTypes) {
		if (slots[in] != null && slots[in].getItem() instanceof IItemFluidIdentifier) {
			IItemFluidIdentifier id = (IItemFluidIdentifier) slots[in].getItem();
			FluidType newType = id.getType(null, 0, 0, 0, slots[in]);
			for (FluidType excludeType : excludeTypes) {
				if (excludeType.equals(newType))
					return false;
			}
			if (in == out) {
				if (tank.getTankType() != newType) {
					tank.setTankType(newType);
					tank.setFill(0);
					return true;
				}
			} else if (slots[out] == null) {
				if (tank.getTankType() != newType) {
					tank.setTankType(newType);
					slots[out] = slots[in].copy();
					slots[out].stackSize = 1;
					slots[in].stackSize--;
					if (slots[in].stackSize <= 0)
						slots[in] = null;
					tank.setFill(0);
					return true;
				}
			}
		}
		return false;
	}

	public static boolean setTypeOnly(FluidTank tank, int in, int out, ItemStack[] slots, FluidType... allowedTypes) {
		if (slots[in] != null && slots[in].getItem() instanceof IItemFluidIdentifier) {
			IItemFluidIdentifier id = (IItemFluidIdentifier) slots[in].getItem();
			FluidType newType = id.getType(null, 0, 0, 0, slots[in]);
			boolean allow = false;
			for (FluidType usableType : allowedTypes) {
				if (usableType.equals(newType)) {
					allow = true;
					break;
				}
			}
			if (!allow) return false;
			if (in == out) {
				if (tank.getTankType() != newType) {
					tank.setTankType(newType);
					tank.setFill(0);
					return true;
				}
			} else if (slots[out] == null) {
				if (tank.getTankType() != newType) {
					tank.setTankType(newType);
					slots[out] = slots[in].copy();
					slots[out].stackSize = 1;
					slots[in].stackSize--;
					if (slots[in].stackSize <= 0)
						slots[in] = null;
					tank.setFill(0);
					return true;
				}
			}
		}
		return false;
	}

	public static boolean setTypeBy(FluidTank tank, int in, int out, ItemStack[] slots, Function<FluidType, Boolean> processor, FluidType... excludeTypes) {
		if (slots[in] != null && slots[in].getItem() instanceof IItemFluidIdentifier) {
			IItemFluidIdentifier id = (IItemFluidIdentifier) slots[in].getItem();
			FluidType newType = id.getType(null, 0, 0, 0, slots[in]);
			if (!Boolean.TRUE.equals(processor.apply(newType))) return false;
			for (FluidType excludeType : excludeTypes) {
				if (excludeType.equals(newType))
					return false;
			}
			if (in == out) {
				if (tank.getTankType() != newType) {
					tank.setTankType(newType);
					tank.setFill(0);
					return true;
				}
			} else if (slots[out] == null) {
				if (tank.getTankType() != newType) {
					tank.setTankType(newType);
					slots[out] = slots[in].copy();
					slots[out].stackSize = 1;
					slots[in].stackSize--;
					if (slots[in].stackSize <= 0)
						slots[in] = null;
					tank.setFill(0);
					return true;
				}
			}
		}
		return false;
	}

	public static String getFormatDecimal(double value, int minDecimals, int maxDecimals) {
		value -= Math.floor(value);
		String s = Double.toString(value);
		if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
		boolean startCounting = false;
		int decimals = 0;
		for (char c : s.toCharArray()) {
			if (c == '.')
				startCounting = true;
			else if (startCounting)
				decimals++;
		}
		decimals = MathHelper.clamp_int(decimals, minDecimals, maxDecimals);
		return "1." + decimals + "f";
	}

	public static boolean getCanBlockBurn(World worldIn, int x, int y, int z) {
		if (y < 0 || y >= 256 || !worldIn.blockExists(x, y, z))
			return false;
		return worldIn.getBlock(x, y, z).getMaterial().getCanBurn();
	}

	public static boolean isSurroundingBlockFlammable(World worldIn, int x, int y, int z) {
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			if (getCanBlockBurn(worldIn, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ))
				return true;
		}
		return false;
	}

	public static void spreadFire(World worldIn, int x, int y, int z, int radius) {
		Random rand = worldIn.rand;
		if (worldIn.getGameRules().getGameRuleBooleanValue("doFireTick")) {
			int i = rand.nextInt(3);
			if (i > 0) {
				int bx = x, by = y, bz = z;
				for (int j = 0; j < i; ++j) {
					bx += rand.nextInt(radius * 2 + 1) - radius;
					by += 1;
					bz += rand.nextInt(radius * 2 + 1) - radius;
					if (by < 0 || by >= 256 || !worldIn.blockExists(bx, by, bz))
						return;
					Block block = worldIn.getBlock(bx, by, bz);
					if (block.isAir(worldIn, bx, by, bz)) {
						if (isSurroundingBlockFlammable(worldIn, bx, by, bz)) {
							worldIn.setBlock(bx, by, bz, Blocks.fire);
							return;
						}
					} else if (block.getMaterial().blocksMovement()) {
						return;
					}
					IFirestormBlock.ignite(worldIn, bx, by, bz);
				}
			} else {
				for (int k = 0; k < 3; ++k) {
					int bx = x + rand.nextInt(radius * 2 + 1) - radius;
					int bz = z + rand.nextInt(radius * 2 + 1) - radius;
					if (y < 0 || y >= 256 || !worldIn.blockExists(bx, y, bz))
						return;
					if (worldIn.isAirBlock(bx, y + 1, bz) && getCanBlockBurn(worldIn, bx, y, bz)) {
						worldIn.setBlock(bx, y + 1, bz, Blocks.fire);
					}
					IFirestormBlock.ignite(worldIn, bx, y, bz);
				}
			}
		}
	}

	public static class ScrollUtil {
		public static int _getScrollOffset(int scrollBarSize, int scrollAreaSize, double relativePosition, int maxScroll) {
			return MathHelper.clamp_int((int) (_getScrollRatio(scrollBarSize, scrollAreaSize, relativePosition) * maxScroll + 0.5), 0, maxScroll);
		}

		public static double _getScrollRatio(int scrollBarSize, int scrollAreaSize, double relativePosition) {
			return MathHelper.clamp_double((relativePosition - scrollBarSize / 2d) / (scrollAreaSize - scrollBarSize), 0, 1);
		}

		public static double _getScrollRatio(int offset, int maxScroll) {
			return (double) offset / maxScroll;
		}

		public static int getScrollBarPos(int scrollBarSize, int scrollAreaSize, double ratio) {
			return (int) getScrollBarPosDouble(scrollBarSize, scrollAreaSize, ratio);
		}

		public static double getScrollBarPosDouble(int scrollBarSize, int scrollAreaSize, double ratio) {
			return ratio * (scrollAreaSize - scrollBarSize);
		}
	}

	public static AxisAlignedBB createAABBLayer(ForgeDirection direction, double thickness, double minY, double maxY) {
		switch (direction) {
			case UP: return AxisAlignedBB.getBoundingBox(0, 1 - thickness, 0, 1, 1, 1);
			case DOWN: return AxisAlignedBB.getBoundingBox(0, 0, 0, 1, thickness, 1);
			case NORTH: return AxisAlignedBB.getBoundingBox(0, minY, 0, 1, maxY, thickness);
			case SOUTH: return AxisAlignedBB.getBoundingBox(0, minY, 1 - thickness, 1, maxY, 1);
			case WEST: return AxisAlignedBB.getBoundingBox(0, minY, 0, thickness, maxY, 1);
			case EAST: return AxisAlignedBB.getBoundingBox(1 - thickness, minY, 0, 1, maxY, 1);
			default: return AxisAlignedBB.getBoundingBox(0, 0, 0, 1, 1, 1);
		}
	}
}
