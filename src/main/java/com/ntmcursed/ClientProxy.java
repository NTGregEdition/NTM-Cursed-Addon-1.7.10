package com.ntmcursed;

import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.tileentity.machine.TileEntityCoreInjector;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.hbm.tileentity.machine.TileEntityCoreStabilizer;
import com.hbm.util.Tuple.Pair;
import com.ntmcursed.client.DfcTooltips;
import com.ntmcursed.client.fx.ComponentSounds;
import com.ntmcursed.client.fx.CoreClientLogic;
import com.ntmcursed.client.fx.CursedFxClient;
import com.ntmcursed.client.fx.PulserFx;
import com.ntmcursed.client.render.CursedRenderers;
import com.ntmcursed.controlpanel.ControlPanelUpdatePacket;
import com.ntmcursed.controlpanel.client.ControlPanelClientEvents;
import com.ntmcursed.controlpanel.client.ControlPanelModels;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcComponent;
import com.ntmcursed.dfc.gui.CoreGUI;
import com.ntmcursed.dfc.gui.CoreReceiverGUI;
import com.ntmcursed.dfc.gui.GuiCEmitter;
import com.ntmcursed.dfc.gui.GuiEmitter;
import com.ntmcursed.dfc.gui.GuiExchanger;
import com.ntmcursed.dfc.gui.GuiInjector;
import com.ntmcursed.dfc.gui.GuiPulser;
import com.ntmcursed.dfc.gui.GuiStabilizer;
import com.ntmcursed.dfc.tile.TileCEmitter;
import com.ntmcursed.dfc.tile.TileDfcBase;
import com.ntmcursed.dfc.tile.TileExchanger;
import com.ntmcursed.dfc.tile.TilePulser;
import com.ntmcursed.net.FxPacket;
import com.ntmcursed.passive.LeafiaPassiveLocal;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import java.nio.FloatBuffer;
import java.util.Map;

public class ClientProxy extends CommonProxy {

	public static final FloatBuffer AUX_GL_BUFFER = GLAllocation.createDirectFloatBuffer(16);

	@Override
	public void init(FMLInitializationEvent event) {
		ControlPanelModels.init();
		com.ntmcursed.controlpanel.instruments.AddonInstrumentModels.init();
		StockNodesRegister.registerClient();
		com.ntmcursed.controlpanel.addon.AddonNodesRegister.registerClient();
		com.ntmcursed.controlpanel.GuiControlEdit.EXTRA_HOOKS.add(new com.ntmcursed.controlpanel.ic10.IC10GuiHook());
		CursedRenderers.register();
		CursedFxClient.register();
		MinecraftForge.EVENT_BUS.register(new ControlPanelClientEvents());
		MinecraftForge.EVENT_BUS.register(new DfcTooltips());
		FMLCommonHandler.instance().bus().register(new ClientTickHandler());
	}

	@Override
	public void queueClientTask(Runnable task) {
		LeafiaPassiveLocal.queueFunctionPost(task);
	}

	@Override
	public World getClientWorld() {
		return Minecraft.getMinecraft().theWorld;
	}

	@Override
	public void handleLeafiaPacketClient(final LeafiaPacket m) {
		LeafiaPassiveLocal.queueFunctionPost(new Runnable() {
			@Override
			public void run() {
				World world = Minecraft.getMinecraft().theWorld;
				TileEntity localEntity = LeafiaPacket.findTileEntity(world, m.x, m.y, m.z, m.checkOnly);
				if (localEntity instanceof LeafiaPacketReceiver) {
					LeafiaPacketReceiver receiver = (LeafiaPacketReceiver) localEntity;
					if (receiver.getPacketIdentifier().hashCode() == m.identifier) {
						for (Map.Entry<Byte, Pair<Byte, Object>> entry : m.signal.entrySet()) {
							receiver.onReceivePacketLocal(LeafiaPacket.getKey(entry.getKey()), entry.getValue().getValue());
						}
					}
				}
			}
		});
	}

	@Override
	public void handleControlPanelUpdate(final ControlPanelUpdatePacket packet) {
		LeafiaPassiveLocal.queueFunctionPost(new Runnable() {
			@Override
			public void run() {
				try {
					packet.applyOnClient(Minecraft.getMinecraft().theWorld);
				} catch (Exception e) {
					com.hbm.main.MainRegistry.logger.catching(e);
				}
			}
		});
	}

	@Override
	public void setClientPlayerVelocity(double x, double y, double z) {
		if (Minecraft.getMinecraft().thePlayer != null) {
			Minecraft.getMinecraft().thePlayer.setVelocity(x, y, z);
		}
	}

	@Override
	public void disconnectClient(IChatComponent reason) {
		if (Minecraft.getMinecraft().thePlayer != null && Minecraft.getMinecraft().thePlayer.sendQueue != null) {
			Minecraft.getMinecraft().thePlayer.sendQueue.getNetworkManager().closeChannel(reason);
		}
	}

	public static class ClientTickHandler {
		@SubscribeEvent
		public void onClientTick(TickEvent.ClientTickEvent event) {
			Minecraft mc = Minecraft.getMinecraft();
			if (mc.theWorld == null) return;
			if (event.phase == TickEvent.Phase.START) {
				LeafiaPassiveLocal.priorTick(mc.theWorld);
			} else if (event.phase == TickEvent.Phase.END) {
				LeafiaPassiveLocal.onTick(mc.theWorld);
			}
		}
	}

	@Override
	public void tickCoreClient(TileEntity core, DfcCoreState state) {
		CoreClientLogic.tick(core, state);
	}

	@Override
	public void tickComponentClient(TileEntity te, IDfcComponent component) {
		ComponentSounds.tick(te, component);
		if(te instanceof TilePulser) PulserFx.tick((TilePulser) te);
	}

	@Override
	public void handleFx(FxPacket packet) {
		CursedFxClient.enqueue(packet);
	}

	@Override
	public Object coreGui(EntityPlayer player, TileEntityCore core) {
		return new CoreGUI(player.inventory, core);
	}

	@Override
	public Object receiverGui(EntityPlayer player, TileEntityCoreReceiver receiver) {
		return new CoreReceiverGUI(player.inventory, receiver);
	}

	@Override
	public Object emitterGui(EntityPlayer player, TileEntityCoreEmitter emitter) {
		return new GuiEmitter(player.inventory, emitter);
	}

	@Override
	public Object injectorGui(EntityPlayer player, TileEntityCoreInjector injector) {
		return new GuiInjector(player.inventory, injector);
	}

	@Override
	public Object stabilizerGui(EntityPlayer player, TileEntityCoreStabilizer stabilizer) {
		return new GuiStabilizer(player.inventory, stabilizer);
	}

	@Override
	public Object partGui(EntityPlayer player, TileDfcBase tile) {
		if(tile instanceof TilePulser) return new GuiPulser(player.inventory, (TilePulser) tile);
		if(tile instanceof TileExchanger) return new GuiExchanger(player.inventory, (TileExchanger) tile);
		if(tile instanceof TileCEmitter) return new GuiCEmitter(player.inventory, (TileCEmitter) tile);
		return null;
	}
}
