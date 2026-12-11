package com.ntmcursed;

import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.tileentity.machine.TileEntityCoreInjector;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.hbm.tileentity.machine.TileEntityCoreStabilizer;
import com.ntmcursed.client.DfcTooltips;
import com.ntmcursed.client.fx.ComponentSounds;
import com.ntmcursed.client.fx.CoreClientLogic;
import com.ntmcursed.client.fx.CursedFxClient;
import com.ntmcursed.client.fx.PulserFx;
import com.ntmcursed.client.render.CursedRenderers;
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

import cpw.mods.fml.common.event.FMLInitializationEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {

	@Override
	public void init(FMLInitializationEvent event) {
		CursedRenderers.register();
		CursedFxClient.register();
		MinecraftForge.EVENT_BUS.register(new DfcTooltips());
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
