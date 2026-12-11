package com.ntmcursed.dev;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.ntmcursed.dev.firestorm.IFirestormBlock;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;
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
