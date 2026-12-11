package com.ntmcursed.llib;

import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import javax.annotation.Nullable;
import java.util.function.Function;

public class LeafiaLib {

	private static Vec3 scaleVec(Vec3 v, double s) {
		return Vec3.createVectorHelper(v.xCoord * s, v.yCoord * s, v.zCoord * s);
	}

	private static Vec3 addVec(Vec3 a, Vec3 b) {
		return Vec3.createVectorHelper(a.xCoord + b.xCoord, a.yCoord + b.yCoord, a.zCoord + b.zCoord);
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
		if ((dirAbs.xCoord >= dirAbs.yCoord) && (dirAbs.xCoord >= dirAbs.zCoord)) {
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
			addVec(scaleVec(aVector, inclinations[0]), scaleVec(bVector, inclinations[1]))
		);
		LeafiaRayTraceController<T> session = new LeafiaRayTraceController<>();
		T returnValue = null;
		for (int m = 0; m <= Math.abs(maxAxisValue); m++) {
			Vec3 posVec = addVec(
				addVec(
					addVec(start, scaleVec(mVector, m * Math.signum(maxAxisValue))),
					scaleVec(aVector, m * inclinations[0])
				),
				scaleVec(bVector, m * inclinations[1])
			);
			for (int a = (int) Math.floor(Math.abs(inclinations[0] * m)); a <= (int) Math.ceil(Math.abs(inclinations[0] * m)); a++) {
				for (int b = (int) Math.floor(Math.abs(inclinations[1] * m)); b <= (int) Math.ceil(Math.abs(inclinations[1] * m)); b++) {
					Vec3 snappedVec = addVec(
						addVec(
							addVec(start, scaleVec(mVector, m * Math.signum(maxAxisValue))),
							scaleVec(aVector, a * Math.signum(inclinations[0]))
						),
						scaleVec(bVector, b * Math.signum(inclinations[1]))
					);
					BlockPos pos = new BlockPos(snappedVec.xCoord, snappedVec.yCoord, snappedVec.zCoord);
					if (pos.getY() >= 0 && pos.getY() < 256 && world.blockExists(pos.getX(), pos.getY(), pos.getZ())) {
						Block block = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
						int meta = world.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ());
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
		return leafiaRayTraceBlocksCustom(world, start, end, (process, config, current) -> {
			Block block = current.block;
			int meta = current.meta;
			BlockPos pos = current.posSnapped;
			Vec3 posVec = current.posIntended;
			Vec3 unit = config.unitDir;
			if (!ignoreBlockWithoutBoundingBox || current.material == Material.portal || block.getCollisionBoundingBoxFromPool(world, pos.getX(), pos.getY(), pos.getZ()) != null) {
				if (block.canCollideCheck(meta, stopOnLiquid)) {
					MovingObjectPosition result = block.collisionRayTrace(
						world, pos.getX(), pos.getY(), pos.getZ(),
						posVec.addVector(-unit.xCoord * 2, -unit.yCoord * 2, -unit.zCoord * 2),
						posVec.addVector(unit.xCoord * 2, unit.yCoord * 2, unit.zCoord * 2)
					);
					if (result != null) {
						return process.RETURN(result);
					}
				} else if (returnLastUncollidableBlock) {
					return process.CONTINUE(new MovingObjectPosition(pos.getX(), pos.getY(), pos.getZ(), config.pivotAxisFace.ordinal(), posVec, false));
				}
			}
			return process.CONTINUE();
		});
	}

	public static String stringSwap(String s, String a, String b) {
		throw new UnsupportedOperationException("Too painful to make :/");
	}

	public static String stringSwap(String s, char a, char b) {
		StringBuilder builder = new StringBuilder(s.length());
		for (char c : s.toCharArray()) {
			if (c == a)
				builder.append(b);
			else if (c == b)
				builder.append(a);
			else
				builder.append(c);
		}
		return builder.toString();
	}

	public static class NumScale {
		public static final int KILO = 1_000;
		public static final int MEGA = 1_000_000;
		public static final int GIGA = 1_000_000_000;
		public static final long TERRA = 1_000_000_000_000L;
		public static final long PETA = 1_000_000_000_000_000L;
		public static final long EXA = 1_000_000_000_000_000_000L;
	}

	static int brailleStart = 0x2800;
	static int[] brailleMapping = new int[]{1 << 6, 1 << 2, 1 << 1, 1, 1 << 7, 1 << 5, 1 << 4, 1 << 3};

	public static String[] drawGraph(int width, int height, int lfSpacing, double minX, double maxX, double minY, double maxY, Function<Double, Double> callback) {
		double increment = (maxX - minX) / width / 2;
		String[] output = new String[height];
		int dotHeight = height * 4 + lfSpacing * (height - 1);
		for (int i = 0; i < height; i++) output[i] = "";
		Integer prevY = null;
		for (int xb = 0; xb < width * 2; xb += 2) {
			int[] bits = new int[height];
			int column = 0;
			for (int xf = xb; xf <= xb + 1; xf++) {
				double xcal = xf * increment;
				double ycal = callback.apply(xcal);
				int yf = (int) ((ycal - minY) / (maxY - minY) * dotHeight + 0.5);
				int yTgt = yf;
				if (prevY != null) yTgt = prevY;
				if (Math.abs(yf - yTgt) >= 1) {
					int difference = yf - yTgt;
					yTgt += (int) Math.signum(difference);
				}
				int drawY0 = Math.min(yf, yTgt);
				int drawY1 = Math.max(yf, yTgt);
				for (int row = 0; row < height; row++) {
					int y0 = row * (4 + lfSpacing + 1);
					int y1 = y0 + 3;
					if (drawY0 < y0 && drawY1 < y0) continue;
					if (drawY0 > y1 && drawY1 > y1) continue;
					for (int yc = Math.max(drawY0, y0); yc <= Math.min(drawY1, y1); yc++) {
						int offset = yc - y0;
						bits[row] = bits[row] | brailleMapping[offset + column * 4];
					}
				}
				column++;
				prevY = yf;
			}
			for (int i = 0; i < height; i++) {
				output[height - 1 - i] = output[height - 1 - i] + (char) (brailleStart + bits[i]);
			}
		}
		return output;
	}
}
