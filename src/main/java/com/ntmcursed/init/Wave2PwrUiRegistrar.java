package com.ntmcursed.init;

import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardSystem;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.IPWRUiBridge;
import com.ntmcursed.contents.machines.reactors.pwr.IPWRWreckBridge;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlRender;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal.PWRTerminalTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck.Erosion;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreckEntity;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRWreckMetal;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRWreckStone;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.RenderPWRMeshedWreck;
import com.ntmcursed.contents.machines.reactors.pwr.container.IPWRTerminalCore;
import com.ntmcursed.contents.machines.reactors.pwr.container.PWRTerminalBridge;
import com.ntmcursed.contents.machines.reactors.pwr.container.PWRTerminalContainer;
import com.ntmcursed.contents.machines.reactors.pwr.container.PWRTerminalUI;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisCrafting;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisEntity;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisEntity.DebrisType;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisItem;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisItemRender;
import com.ntmcursed.contents.machines.reactors.pwr.debris.RenderPWRDebris;
import com.ntmcursed.hazards.types.HazardTypeSharpEdges;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.RecipeSorter;

public final class Wave2PwrUiRegistrar {

	public static final int ENTITY_ID_LWR_DEBRIS = 1;

	public static PWRMeshedWreck wreck_stone;
	public static PWRMeshedWreck wreck_metal;

	public static Item pwr_piece;
	public static Item pwr_shrapnel;
	public static Item pwr_shard;

	private static boolean preInited = false;
	private static boolean inited = false;
	private static boolean postInited = false;
	private static boolean clientInited = false;

	private Wave2PwrUiRegistrar() {
	}

	public static void preInit() {
		if (preInited) {
			return;
		}
		preInited = true;

		wreck_stone = new PWRWreckStone();
		GameRegistry.registerBlock(wreck_stone, "lwrwreck_stone");
		wreck_metal = new PWRWreckMetal();
		GameRegistry.registerBlock(wreck_metal, "lwrwreck_metal");

		GameRegistry.registerTileEntity(PWRMeshedWreckEntity.class, "ntmcursed_pwr_meshed_wreck");

		pwr_piece = new PWRDebrisItem("lwr_piece", DebrisType.CONCRETE);
		GameRegistry.registerItem(pwr_piece, "lwr_piece");
		pwr_shrapnel = new PWRDebrisItem("lwr_shrapnel", DebrisType.SHRAPNEL);
		GameRegistry.registerItem(pwr_shrapnel, "lwr_shrapnel");
		pwr_shard = new PWRDebrisItem("lwr_shard", DebrisType.BLANK).disableCrafting();
		GameRegistry.registerItem(pwr_shard, "lwr_shard");

		EntityRegistry.registerModEntity(
				PWRDebrisEntity.class,
				"entity_lwr_debris",
				ENTITY_ID_LWR_DEBRIS,
				CursedAddon.instance,
				1000,
				1,
				true
		);
	}

	public static void init() {
		if (inited) {
			return;
		}
		inited = true;

		RecipeSorter.register(
				CursedAddon.MODID + ":pwr_debris_crafting",
				PWRDebrisCrafting.class,
				RecipeSorter.Category.SHAPED,
				"after:minecraft:shaped"
		);
		GameRegistry.addRecipe(new PWRDebrisCrafting());

		Wave2PwrCoreRegistrar.uiBridge = new IPWRUiBridge() {
			@Override
			public Container provideTerminalContainer(InventoryPlayer playerInventory, PWRTerminalTE terminal, PWRData core) {
				return createTerminalContainer(playerInventory, terminal);
			}

			@Override
			@SideOnly(Side.CLIENT)
			public Object provideTerminalGui(InventoryPlayer playerInventory, PWRTerminalTE terminal, PWRData core) {
				return createTerminalGui(playerInventory, terminal);
			}
		};

		Wave2PwrCoreRegistrar.wreckBridge = new IPWRWreckBridge() {
			@Override
			public void createWreck(World world, int x, int y, int z, boolean metal, int faceOrdinal, Block originalBlock, int originalMeta, WreckErosion erosion, int scorchHeat) {
				ForgeDirection face = ForgeDirection.getOrientation(faceOrdinal);
				int erosionOrdinal = erosion != null ? erosion.ordinal() : 0;
				if (metal) {
					placeWreckMetal(world, x, y, z, face, originalBlock, originalMeta, erosionOrdinal, scorchHeat);
				} else {
					placeWreckStone(world, x, y, z, face, originalBlock, originalMeta, erosionOrdinal, scorchHeat);
				}
			}

			@Override
			public Entity createDebris(World world, double x, double y, double z, Block block, int meta, double motionX, double motionY, double motionZ) {
				PWRDebrisEntity debris = Wave2PwrUiRegistrar.createDebris(world, x, y, z, block, meta);
				if (debris != null) {
					debris.motionX = motionX;
					debris.motionY = motionY;
					debris.motionZ = motionZ;
				}
				return debris;
			}
		};
	}

	public static void postInit() {
		if (postInited) {
			return;
		}
		postInited = true;

		HazardSystem.register(pwr_shrapnel, new HazardData().addEntry(HazardTypeSharpEdges.INSTANCE, 35.0F));
		HazardSystem.register(pwr_shard, new HazardData().addEntry(HazardTypeSharpEdges.INSTANCE, 85.0F));
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		if (clientInited) {
			return;
		}
		clientInited = true;

		ClientRegistry.bindTileEntitySpecialRenderer(PWRControlTE.class, new PWRControlRender());
		ClientRegistry.bindTileEntitySpecialRenderer(PWRMeshedWreckEntity.class, new RenderPWRMeshedWreck());

		RenderingRegistry.registerEntityRenderingHandler(PWRDebrisEntity.class, new RenderPWRDebris());

		PWRDebrisItemRender debrisItemRender = new PWRDebrisItemRender();
		MinecraftForgeClient.registerItemRenderer(pwr_piece, debrisItemRender);
		MinecraftForgeClient.registerItemRenderer(pwr_shrapnel, debrisItemRender);
		MinecraftForgeClient.registerItemRenderer(pwr_shard, debrisItemRender);
	}

	/**
	 * Creates the {@link PWRTerminalContainer} for a PWR terminal {@link TileEntity}.
	 * Called by {@code PWRTerminalTE.provideContainer(...)}.
	 */
	public static Container createTerminalContainer(InventoryPlayer playerInventory, TileEntity terminal) {
		IPWRTerminalCore core = PWRTerminalBridge.fromTerminal(terminal);
		if (core != null) {
			return new PWRTerminalContainer(playerInventory, terminal, core);
		}
		return null;
	}

	/**
	 * Creates the {@link PWRTerminalUI} for a PWR terminal {@link TileEntity}.
	 * Returns {@code Object} to match HBM 1.7.10 {@code IGUIProvider.provideGUI(...)}.
	 */
	@SideOnly(Side.CLIENT)
	public static Object createTerminalGui(InventoryPlayer playerInventory, TileEntity terminal) {
		IPWRTerminalCore core = PWRTerminalBridge.fromTerminal(terminal);
		if (core != null) {
			return new PWRTerminalUI(playerInventory, terminal, core);
		}
		return null;
	}

	/**
	 * Creates an unspawned {@link PWRDebrisEntity} for batch explosion spawning.
	 */
	public static PWRDebrisEntity createDebris(World world, double x, double y, double z, Block block, int meta) {
		return new PWRDebrisEntity(world, x, y, z, block, meta);
	}

	/**
	 * Spawns a {@link PWRDebrisEntity} with initial velocity.
	 */
	public static PWRDebrisEntity spawnDebris(World world, double x, double y, double z, Block block, int meta, double vx, double vy, double vz) {
		PWRDebrisEntity debris = new PWRDebrisEntity(world, x, y, z, block, meta);
		debris.motionX = vx;
		debris.motionY = vy;
		debris.motionZ = vz;
		if (world != null && !world.isRemote) {
			world.spawnEntityInWorld(debris);
		}
		return debris;
	}

	/**
	 * Places a {@link PWRWreckStone} block with full tile entity wreckage metadata.
	 */
	public static void placeWreckStone(World world, int x, int y, int z, ForgeDirection face, Block sourceBlock, int sourceMeta, int erosionOrdinal, int heat) {
		if (wreck_stone != null) {
			Erosion[] values = Erosion.values();
			Erosion erosion = values[Math.max(0, Math.min(erosionOrdinal, values.length - 1))];
			wreck_stone.create(world, x, y, z, face, sourceBlock, sourceMeta, erosion, heat);
		}
	}

	/**
	 * Places a {@link PWRWreckMetal} block with full tile entity wreckage metadata.
	 */
	public static void placeWreckMetal(World world, int x, int y, int z, ForgeDirection face, Block sourceBlock, int sourceMeta, int erosionOrdinal, int heat) {
		if (wreck_metal != null) {
			Erosion[] values = Erosion.values();
			Erosion erosion = values[Math.max(0, Math.min(erosionOrdinal, values.length - 1))];
			wreck_metal.create(world, x, y, z, face, sourceBlock, sourceMeta, erosion, heat);
		}
	}
}
