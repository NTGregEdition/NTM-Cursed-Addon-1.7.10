package com.ntmcursed.transformer;

import com.hbm.items.tool.ItemToolAbility;
import com.hbm.lib.Library;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.llib.group.LeafiaSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidHandler;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class WorldServerLeafia {
	public static final String SOUND_PICKAXE_ORE = CursedAddon.MODID + ":external.sbpickore";

	public interface SparkEmitter {
		void emit(World world, Vec3 hitVec, Vec3 dirVec, int color, int count, float thickness);
	}

	public interface IgniteCallback {
		void ignite(World world, int x, int y, int z);
	}

	/**
	 * Decoupled hooks populated by later waves (FiaSpark, oily coal, Advisor item loss achievement).
	 */
	public static SparkEmitter sparkEmitter = null;
	public static Predicate<Block> isOilyCoalBlock = null;
	public static IgniteCallback igniteOilyCoalCallback = null;
	public static BiConsumer<EntityPlayer, EntityItem> onItemDroppedHook = null;
	public static BiConsumer<EntityItem, EntityPlayer> onDroppedItemLostHook = null;

	private static final Map<EntityItem, WeakReference<EntityPlayer>> DROPPED_BY_PLAYER =
		Collections.synchronizedMap(new WeakHashMap<EntityItem, WeakReference<EntityPlayer>>());

	public static final LeafiaSet<BlockPos> violatedPositions = new LeafiaSet<>();

	public static void onBreakBlockProgress(World world, BlockPos pos, EntityPlayer player) {
		onBreakBlockProgress(world, pos.getX(), pos.getY(), pos.getZ(), player);
	}

	public static void onBreakBlockProgress(World world, int x, int y, int z, EntityPlayer player) {
		if (world == null || player == null) {
			return;
		}
		ItemStack held = player.getHeldItem();
		if (held == null || held.getItem() == null) {
			return;
		}
		if (!(held.getItem() instanceof ItemTool || held.getItem() instanceof ItemToolAbility)) {
			return;
		}
		ItemTool tool = (ItemTool) held.getItem();
		if (!tool.getToolMaterialName().equals(ToolMaterial.WOOD.toString())) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, SOUND_PICKAXE_ORE, 0.4F + world.rand.nextFloat() * 0.2F, 1.0F);
			if (world.rand.nextBoolean()) {
				MovingObjectPosition res = Library.rayTrace(player, 20, 0);
				if (res != null && res.hitVec != null) {
					ForgeDirection dir = ForgeDirection.getOrientation(res.sideHit);
					Vec3 dirVec = Vec3.createVectorHelper(dir.offsetX, dir.offsetY, dir.offsetZ);
					int count = world.rand.nextInt(3) + 1;
					if (sparkEmitter != null) {
						sparkEmitter.emit(world, res.hitVec, dirVec, 0xFFEE80, count, 0.014F);
					} else if (world instanceof WorldServer) {
						((WorldServer) world).func_147487_a("crit", res.hitVec.xCoord, res.hitVec.yCoord, res.hitVec.zCoord, count, 0.05D, 0.05D, 0.05D, 0.1D);
					}

					Block hitBlock = world.getBlock(x, y, z);
					if (isOilyCoalBlock != null && isOilyCoalBlock.test(hitBlock)) {
						int rand = world.rand.nextInt(4);
						if (world instanceof WorldServer) {
							WorldServer ws = (WorldServer) world;
							for (int i = 0; i <= rand; i++) {
								ws.func_147487_a(
									"smoke",
									res.hitVec.xCoord + world.rand.nextDouble() * 0.2D - 0.1D,
									res.hitVec.yCoord + world.rand.nextDouble() * 0.2D - 0.1D,
									res.hitVec.zCoord + world.rand.nextDouble() * 0.2D - 0.1D,
									1, 0.0D, 0.0D, 0.0D, 0.0D
								);
							}
							if (rand == 3) {
								ws.func_147487_a("lava", res.hitVec.xCoord, res.hitVec.yCoord, res.hitVec.zCoord, 1, 0.0D, 0.0D, 0.0D, 0.0D);
							}
						}
						if (rand == 3 && world.rand.nextInt(3) == 0) {
							world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "mob.ghast.fireball", 0.65F, 0.9F + world.rand.nextFloat() * 0.2F);
							if (igniteOilyCoalCallback != null) {
								igniteOilyCoalCallback.ignite(world, x, y, z);
							}
						}
					}
				}
			}
		}
	}

	public static void player_onBreakBlockProgress(WorldServer world, int breakerId, BlockPos pos, int progress) {
		player_onBreakBlockProgress(world, breakerId, pos.getX(), pos.getY(), pos.getZ(), progress);
	}

	public static void player_onBreakBlockProgress(WorldServer world, int breakerId, int x, int y, int z, int progress) {
		EntityPlayer doxxed = null;
		for (Object obj : world.playerEntities) {
			EntityPlayer entity = (EntityPlayer) obj;
			if (entity.getEntityId() == breakerId) {
				doxxed = entity;
				break;
			}
		}
		if (doxxed != null) {
			Block block = world.getBlock(x, y, z);
			if (block instanceof BlockOre && Math.floorMod(progress, 2) == 0) {
				onBreakBlockProgress(world, x, y, z, doxxed);
			}
		}
	}

	public static void onItemDroppedByPlayer(EntityPlayer player, EntityItem item) {
		if (player == null || item == null) {
			return;
		}
		DROPPED_BY_PLAYER.put(item, new WeakReference<EntityPlayer>(player));
		if (onItemDroppedHook != null) {
			onItemDroppedHook.accept(player, item);
		}
	}

	@Nullable
	public static EntityPlayer getDroppedBy(EntityItem item) {
		WeakReference<EntityPlayer> ref = DROPPED_BY_PLAYER.get(item);
		return ref != null ? ref.get() : null;
	}

	public static void onEntityRemoved(World world, Entity entity) {
		if (world != null && !world.isRemote && entity instanceof EntityItem) {
			EntityItem item = (EntityItem) entity;
			WeakReference<EntityPlayer> ref = DROPPED_BY_PLAYER.remove(item);
			EntityPlayer player = ref != null ? ref.get() : null;
			if (onDroppedItemLostHook != null) {
				onDroppedItemLostHook.accept(item, player);
			}
		}
	}

	public static void onItemDestroyed(EntityItem item) {
	}

	public static void fluid_onFilling(FluidStack stack, IFluidHandler inst) {
		World world = null;
		BlockPos pos = null;
		if (inst instanceof TileEntity) {
			TileEntity te = (TileEntity) inst;
			world = te.getWorldObj();
			pos = new BlockPos(te);
		} else if (inst != null) {
			for (Field field : inst.getClass().getFields()) {
				try {
					Object o = field.get(inst);
					if (o instanceof TileEntity) {
						TileEntity te = (TileEntity) o;
						world = te.getWorldObj();
						pos = new BlockPos(te);
					}
				} catch (IllegalAccessException ignored) {
				}
			}
		}
		if (stack != null && !fluid_checkTraits(stack, inst, world, pos)) {
			stack.amount = 0;
		}
	}

	public static boolean fluid_canContinue(FluidStack stack, TileEntity te) {
		return true;
	}

	static boolean fluid_checkTraits(FluidStack stack, Object inst, World world, BlockPos pos) {
		return true;
	}
}
