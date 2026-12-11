package com.ntmcursed.init;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.ModSoundType;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.machines.reactors.pwr.IPWRClientBridge;
import com.ntmcursed.contents.machines.reactors.pwr.IPWRUiBridge;
import com.ntmcursed.contents.machines.reactors.pwr.IPWRWreckBridge;
import com.ntmcursed.contents.machines.reactors.pwr.PWRDiagnosis;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.PWRHullBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.PWRReflectorBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRChannelBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRConductorBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.channel.PWRExchangerBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.computer.PWRComputerBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.computer.PWRComputerTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control.PWRControlTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRElementTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element.PWRProxyTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.occs.inlet.PWROCCSInBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.occs.inlet.PWROCCSInTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.occs.outlet.PWROCCSOutBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.occs.outlet.PWROCCSOutTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.port.PWRPortBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.port.PWRPortTE;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal.PWRTerminalBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal.PWRTerminalTE;
import com.ntmcursed.database.ReactorTiers;
import com.ntmcursed.eventbuses.LeafiaClientListener;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.hooks.EarlyMixinHooks;
import com.ntmcursed.hooks.pwr.PWRClientHooks;
import com.ntmcursed.llib.group.LeafiaSet;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class Wave2PwrCoreRegistrar {
	private static final float PWR_CASING_RESISTANCE = 165.0F * 5.0F / 3.0F;
	private static final float PWR_INSIDE_RESISTANCE = 27.0F * 5.0F / 3.0F;
	private static final float CONCRETE_BRICKS_RESISTANCE = 96.0F * 5.0F / 3.0F;

	public static volatile IPWRWreckBridge wreckBridge;
	public static volatile IPWRUiBridge uiBridge;
	public static volatile IPWRClientBridge clientBridge;

	private static boolean preInitialized = false;
	private static boolean initialized = false;
	private static boolean postInitialized = false;
	private static boolean clientInitialized = false;

	private Wave2PwrCoreRegistrar() {
	}

	public static final class PWR {
		public static final int guiID = 273;
		public static final float generalHardness = 24.0F;
		public static final float innerHardness = 8.0F;
		public static final Block.SoundType soundTypePWRTube = ModSoundType.placeBreakStep(
			"hbm:block.pipePlaced", "hbm:step.metalBlock", "hbm:step.metalBlock", 0.5F, 1.0F
		);

		public static final Block hull = new PWRHullBlock().setHardness(generalHardness).setResistance(PWR_CASING_RESISTANCE);
		public static final Block reflector = new PWRReflectorBlock().setHardness(generalHardness).setResistance(PWR_CASING_RESISTANCE);

		public static final Block element = new PWRElementBlock("lwr_element").setHardness(innerHardness).setResistance(PWR_INSIDE_RESISTANCE);
		public static final Block element_old = new PWRElementBlock("reactor_element").setHardness(5.0F).setResistance(10.0F);
		public static final Block element_old_blank = new PWRElementBlock("reactor_element_blank").setHardness(5.0F).setResistance(10.0F);
		public static final Block control = new PWRControlBlock("lwr_control").setHardness(innerHardness).setResistance(PWR_INSIDE_RESISTANCE);
		public static final Block reactor_control = new PWRControlBlock("reactor_control").setHardness(5.0F).setResistance(10.0F);

		public static final Block channel = new PWRChannelBlock().setHardness(innerHardness).setResistance(PWR_INSIDE_RESISTANCE);
		public static final Block conductor = new PWRConductorBlock().setHardness(innerHardness).setResistance(PWR_INSIDE_RESISTANCE);
		public static final Block exchanger = new PWRExchangerBlock().setHardness(innerHardness).setResistance(PWR_INSIDE_RESISTANCE);

		public static final Block terminal = new PWRTerminalBlock("lwr_terminal").setHardness(PWR_CASING_RESISTANCE).setResistance(PWR_CASING_RESISTANCE);
		public static final Block hatch = new PWRTerminalBlock("reactor_hatch").setHardness(5.0F).setResistance(CONCRETE_BRICKS_RESISTANCE);
		public static final Block hatch_alt = new PWRTerminalBlock("reactor_hatch_alt").setHardness(5.0F).setResistance(CONCRETE_BRICKS_RESISTANCE);
		public static final Block port = new PWRPortBlock().setHardness(PWR_CASING_RESISTANCE).setResistance(PWR_CASING_RESISTANCE);
		public static final Block computer = new PWRComputerBlock().setHardness(PWR_CASING_RESISTANCE).setResistance(PWR_CASING_RESISTANCE);

		public static final Block occs_in = new PWROCCSInBlock().setHardness(PWR_CASING_RESISTANCE).setResistance(PWR_CASING_RESISTANCE);
		public static final Block occs_out = new PWROCCSOutBlock().setHardness(PWR_CASING_RESISTANCE).setResistance(PWR_CASING_RESISTANCE);

		private PWR() {
		}
	}

	public static void preInit() {
		if (preInitialized) {
			return;
		}
		preInitialized = true;

		configureCreativeTabs();

		registerPwrBlock(PWR.hull, "lwr_casing");
		registerPwrBlock(PWR.reflector, "lwr_reflector");
		registerPwrBlock(PWR.element, "lwr_element");
		registerPwrBlock(PWR.element_old, "reactor_element");
		registerPwrBlock(PWR.element_old_blank, "reactor_element_blank");
		registerPwrBlock(PWR.control, "lwr_control");
		registerPwrBlock(PWR.reactor_control, "reactor_control");
		registerPwrBlock(PWR.channel, "lwr_channel");
		registerPwrBlock(PWR.conductor, "lwr_conductor");
		registerPwrBlock(PWR.exchanger, "lwr_exchanger");
		registerPwrBlock(PWR.terminal, "lwr_terminal");
		registerPwrBlock(PWR.hatch, "reactor_hatch");
		registerPwrBlock(PWR.hatch_alt, "reactor_hatch_alt");
		registerPwrBlock(PWR.port, "lwr_port");
		registerPwrBlock(PWR.computer, "lwr_signal");
		registerPwrBlock(PWR.occs_in, "lwr_occs_in");
		registerPwrBlock(PWR.occs_out, "lwr_occs_out");

		GameRegistry.registerTileEntity(PWRControlTE.class, "lwr_control_te");
		GameRegistry.registerTileEntity(PWRElementTE.class, "lwr_element_te");
		GameRegistry.registerTileEntity(PWRProxyTE.class, "lwr_proxy_te");
		GameRegistry.registerTileEntity(PWRPortTE.class, "lwr_port_te");
		GameRegistry.registerTileEntity(PWRTerminalTE.class, "lwr_terminal_te");
		GameRegistry.registerTileEntity(PWRComputerTE.class, "lwr_computer_te");
		GameRegistry.registerTileEntity(PWROCCSInTE.class, "lwr_occs_in_te");
		GameRegistry.registerTileEntity(PWROCCSOutTE.class, "lwr_occs_out_te");
	}

	public static void init() {
		if (initialized) {
			return;
		}
		initialized = true;

		registerEventHooks();

		ReactorTiers.register();
		ReactorTiers.addToTier(
			"pwr",
			PWR.element, PWR.element_old, PWR.element_old_blank,
			PWR.control, PWR.reactor_control,
			PWR.channel, PWR.conductor,
			PWR.exchanger,
			PWR.terminal, PWR.hatch, PWR.hatch_alt,
			PWR.port, PWR.occs_in, PWR.occs_out,
			PWR.computer
		);
	}

	public static void postInit() {
		if (postInitialized) {
			return;
		}
		postInitialized = true;
		configureCreativeTabs();
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		if (clientInitialized) {
			return;
		}
		clientInitialized = true;

		clientBridge = new PWRClientHooks();
		if (!LeafiaClientListener.HandlerClient.TOOLTIP_HOOKS.contains(PWRClientHooks.PWR_COMPONENT_TOOLTIP_HOOK)) {
			LeafiaClientListener.HandlerClient.TOOLTIP_HOOKS.add(PWRClientHooks.PWR_COMPONENT_TOOLTIP_HOOK);
		}
	}

	private static void registerPwrBlock(Block block, String registryName) {
		GameRegistry.registerBlock(block, ItemBlockBase.class, registryName);
	}

	private static void configureCreativeTabs() {
		if (!CursedConfig.disableAddonPWR) {
			hideBlockTab(ModBlocks.pwr_block);
			hideBlockTab(ModBlocks.pwr_casing);
			hideBlockTab(ModBlocks.pwr_channel);
			hideBlockTab(ModBlocks.pwr_control);
			hideBlockTab(ModBlocks.pwr_fuel);
			hideBlockTab(ModBlocks.pwr_controller);
			hideBlockTab(ModBlocks.pwr_heatex);
			hideBlockTab(ModBlocks.pwr_heatsink);
			hideBlockTab(ModBlocks.pwr_neutron_source);
			hideBlockTab(ModBlocks.pwr_port);
			hideBlockTab(ModBlocks.pwr_reflector);
		} else {
			hideBlockTab(PWR.occs_in);
			hideBlockTab(PWR.occs_out);
			hideBlockTab(PWR.port);
			hideBlockTab(PWR.hatch);
			hideBlockTab(PWR.hatch_alt);
			hideBlockTab(PWR.terminal);
			hideBlockTab(PWR.computer);
			hideBlockTab(PWR.element);
			hideBlockTab(PWR.element_old);
			hideBlockTab(PWR.element_old_blank);
			hideBlockTab(PWR.channel);
			hideBlockTab(PWR.conductor);
			hideBlockTab(PWR.exchanger);
			hideBlockTab(PWR.control);
			hideBlockTab(PWR.reactor_control);
			hideBlockTab(PWR.hull);
			hideBlockTab(PWR.reflector);
		}
	}

	private static void hideBlockTab(Block block) {
		if (block != null) {
			block.setCreativeTab(null);
		}
	}

	private static void registerEventHooks() {
		EarlyMixinHooks.registerNeighborNotifyHandler(new EarlyMixinHooks.NeighborNotifyHandler() {
			@Override
			public void onNeighborNotify(World world, int x, int y, int z, Block neighborBlock, int skipSide) {
				if (world == null || world.isRemote || PWRElementTE.listeners.isEmpty()) {
					return;
				}
				BlockPos target = new BlockPos(x, y, z);
				List<PWRElementTE> stale = null;
				List<PWRElementTE> snapshot = new ArrayList<PWRElementTE>(PWRElementTE.listeners.keySet());
				for (PWRElementTE listener : snapshot) {
					if (listener == null || listener.isInvalid() || listener.getWorldObj() == null) {
						if (stale == null) stale = new ArrayList<PWRElementTE>();
						stale.add(listener);
						continue;
					}
					if (listener.getWorldObj() == world) {
						LeafiaSet<BlockPos> watch = PWRElementTE.listeners.get(listener);
						if (watch != null && watch.contains(target)) {
							listener.updateObstacleMappings();
						}
					}
				}
				if (stale != null) {
					for (PWRElementTE s : stale) {
						PWRElementTE.listeners.remove(s);
					}
				}
			}
		});

		LeafiaServerListener.HandlerServer.WORLD_CLEANUP_HOOKS.add(new Consumer<World>() {
			@Override
			public void accept(World world) {
				PWRDiagnosis.cleanup();
			}
		});

		FMLCommonHandler.instance().bus().register(new TickCleanupHandler());
	}

	public static final class TickCleanupHandler {
		@SubscribeEvent
		public void onServerTick(TickEvent.ServerTickEvent event) {
			if (event.phase == TickEvent.Phase.START) {
				PWRDiagnosis.preventScan.clear();
			}
		}
	}
}
