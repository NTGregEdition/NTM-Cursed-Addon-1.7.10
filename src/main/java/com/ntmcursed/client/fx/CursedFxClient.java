package com.ntmcursed.client.fx;

import java.util.concurrent.ConcurrentLinkedQueue;

import com.ntmcursed.dfc.IDfcCore;
import com.ntmcursed.dfc.explosion.DfcExplosion;
import com.ntmcursed.dfc.gui.GuiPulser;
import com.ntmcursed.net.FxPacket;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;

/** Client side of FxPacket: queues effects off the network thread, then spawns and renders them on the client thread. */
@SideOnly(Side.CLIENT)
public final class CursedFxClient {

	private static final int MAX_SPARKS = 250;

	private static final ConcurrentLinkedQueue<FxPacket> QUEUE = new ConcurrentLinkedQueue<FxPacket>();
	private static final CursedFxClient HANDLER = new CursedFxClient();

	private CursedFxClient() { }

	public static void register() {
		MinecraftForge.EVENT_BUS.register(HANDLER);
		FMLCommonHandler.instance().bus().register(HANDLER);
		FMLCommonHandler.instance().bus().register(new GlitchJitter());
	}

	/** Clears active Shakecam instances (e.g. on server stop / world exit). */
	public static void clearShakecam() {
		Shakecam.clear();
	}

	/** Called from the network thread. */
	public static void enqueue(FxPacket packet) {
		QUEUE.add(packet);
	}

	@SubscribeEvent
	public void onClientTick(ClientTickEvent event) {

		if(event.phase != Phase.END) return;

		Minecraft mc = Minecraft.getMinecraft();

		if(mc.theWorld == null) {
			QUEUE.clear();
			FlashOverlay.clear();
			Shakecam.clear();
			NukeVfx.clear();
			return;
		}

		FxPacket packet;
		while((packet = QUEUE.poll()) != null) dispatch(mc, packet);

		FlashOverlay.tick();
		Shakecam.tick();
		if(mc.thePlayer != null) NukeVfx.tick(mc);
	}

	@SubscribeEvent
	public void onRenderTick(RenderTickEvent event) {
		if(event.phase == Phase.START) Shakecam.arm();
		else PostFx.render();
	}

	/** 1.7.10 has no camera setup event; the first fog event of a frame comes right after the camera matrix is built. */
	@SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
	public void onFog(EntityViewRenderEvent.FogDensity event) {
		Shakecam.applyCamera();
	}

	@SubscribeEvent
	public void onOverlay(RenderGameOverlayEvent.Post event) {
		if(event.type == RenderGameOverlayEvent.ElementType.ALL) FlashOverlay.render(event.resolution, event.partialTicks);
	}

	private static void dispatch(Minecraft mc, FxPacket p) {

		World world = mc.theWorld;

		switch(p.type) {
		case FxPacket.BLAST:
			blast(mc, world, p);
			break;
		case FxPacket.FLASH:
			mc.effectRenderer.addEffect(new ParticleFlash(world, p.x, p.y, p.z, p.a, p.i0, p.i1));
			break;
		case FxPacket.NUKE:
			mc.effectRenderer.addEffect(new ParticleNuke(world, p.x, p.y, p.z, p.i0, p.i1, p.i2));
			break;
		case FxPacket.SHAKE:
			Shakecam.add(p.x, p.y, p.z, p.args);
			break;
		case FxPacket.SHOCK:
			mc.effectRenderer.addEffect(new ParticleShock(world, p.x, p.y, p.z, p.points));
			break;
		case FxPacket.CORE_SOUND:
			coreSound(world, p);
			break;
		case FxPacket.PULSER_AUTH:
			GuiPulser.onAuth(p.i0 != 0);
			break;
		case FxPacket.EXPLOSION:
			DfcExplosion.clientEffects(world, p.x, p.y, p.z, p.a, p.i0, p.i1);
			break;
		case FxPacket.SMOKE_SHOCKWAVE:
			mc.effectRenderer.addEffect(new ParticleSmokeShockwave(world, p.x, p.y, p.z, p.a, p.b, p.c, p.i0));
			break;
		default:
			break;
		}
	}

	private static void blast(Minecraft mc, World world, FxPacket p) {
		int count = Math.min(p.i0, MAX_SPARKS);
		for(int i = 0; i < count; i++) mc.effectRenderer.addEffect(new ParticleDfc(world, p.x, p.y, p.z, p.a, p.b, p.c));
	}

	private static void coreSound(World world, FxPacket p) {

		int x = (int) Math.floor(p.x);
		int y = (int) Math.floor(p.y);
		int z = (int) Math.floor(p.z);

		TileEntity te = world.getTileEntity(x, y, z);
		if(te instanceof IDfcCore) CoreClientLogic.command(((IDfcCore) te).dfcState(), p.i0, world, x, y, z);
	}
}
