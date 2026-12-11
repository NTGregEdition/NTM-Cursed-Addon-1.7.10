package com.ntmcursed;

import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.tileentity.machine.TileEntityCoreInjector;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.hbm.tileentity.machine.TileEntityCoreStabilizer;
import com.ntmcursed.controlpanel.ControlPanelUpdatePacket;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcComponent;
import com.ntmcursed.dfc.tile.TileDfcBase;
import com.ntmcursed.net.FxPacket;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class CommonProxy {

	public void preInit(FMLPreInitializationEvent event) { }

	public void init(FMLInitializationEvent event) { }

	public void postInit(FMLPostInitializationEvent event) { }

	public void onServerStopped(FMLServerStoppedEvent event) { }

	/** Client tick of a DFC core (particles, looped sounds, shock arcs); no-op on a dedicated server. */
	public void tickCoreClient(TileEntity core, DfcCoreState state) { }

	/** Client tick of a beam component (emitter, stabilizer, injector, absorber) for its looped sound. */
	public void tickComponentClient(TileEntity te, IDfcComponent component) { }

	public void handleFx(FxPacket packet) { }

	public void queueClientTask(Runnable task) { }

	public World getClientWorld() {
		return null;
	}

	public void handleLeafiaPacketClient(LeafiaPacket packet) { }

	public void handleControlPanelUpdate(ControlPanelUpdatePacket packet) { }

	public void setClientPlayerVelocity(double x, double y, double z) { }

	public void disconnectClient(IChatComponent reason) { }

	public Object coreGui(EntityPlayer player, TileEntityCore core) {
		return null;
	}

	public Object receiverGui(EntityPlayer player, TileEntityCoreReceiver receiver) {
		return null;
	}

	public Object emitterGui(EntityPlayer player, TileEntityCoreEmitter emitter) {
		return null;
	}

	public Object injectorGui(EntityPlayer player, TileEntityCoreInjector injector) {
		return null;
	}

	public Object stabilizerGui(EntityPlayer player, TileEntityCoreStabilizer stabilizer) {
		return null;
	}

	public Object partGui(EntityPlayer player, TileDfcBase tile) {
		return null;
	}
}
