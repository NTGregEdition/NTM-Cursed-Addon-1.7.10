package com.ntmcursed.test;

import com.google.gson.JsonObject;
import com.ntmcursed.test.ipc.TestIpcProtocol;
import com.ntmcursed.test.ipc.TestIpcProtocol.IpcClient;
import com.ntmcursed.test.ipc.TestIpcProtocol.RequestReceiver;
import com.ntmcursed.test.ipc.TestIpcProtocol.TestCommandHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.server.MinecraftServer;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Self-test harness mod loaded only during integration tests.
 * Completely dormant (no-op) when {@code -Dntmcursed.selftest.role} is unset.
 */
@Mod(modid = CursedSelfTestMod.MODID, name = "NTM Cursed Self-Test", version = "1.0", dependencies = "required-after:ntmcursed")
public final class CursedSelfTestMod {

	public static final String MODID = "ntmcursed_test";

	public interface PendingTask {
		/** @return true when finished (already sent response or threw). */
		boolean tick() throws Exception;
	}

	private static final class QueuedRequest {
		final String id;
		final String command;
		final JsonObject args;

		QueuedRequest(String id, String command, JsonObject args) {
			this.id = id;
			this.command = command;
			this.args = args;
		}
	}

	private static final Map<String, TestCommandHandler> SERVER_HANDLERS = new ConcurrentHashMap<String, TestCommandHandler>();
	private static final Map<String, TestCommandHandler> CLIENT_HANDLERS = new ConcurrentHashMap<String, TestCommandHandler>();
	private static final ConcurrentLinkedQueue<QueuedRequest> SERVER_QUEUE = new ConcurrentLinkedQueue<QueuedRequest>();
	private static final List<PendingTask> SERVER_PENDING = new LinkedList<PendingTask>();

	private static volatile String role;
	private static volatile String participant;
	private static volatile IpcClient ipcClient;
	private static volatile Object clientRuntime;
	private static volatile boolean initialized;

	public static boolean isSelfTestActive() {
		return role != null && !role.isEmpty();
	}

	public static String getRole() {
		return role;
	}

	public static String getParticipant() {
		return participant;
	}

	public static IpcClient getIpcClient() {
		return ipcClient;
	}

	public static void registerServerHandler(String command, TestCommandHandler handler) {
		SERVER_HANDLERS.put(command, handler);
	}

	public static void registerClientHandler(String command, TestCommandHandler handler) {
		CLIENT_HANDLERS.put(command, handler);
	}

	public static Map<String, TestCommandHandler> getClientHandlersView() {
		return CLIENT_HANDLERS;
	}

	public static void addServerPendingTask(PendingTask task) {
		SERVER_PENDING.add(task);
	}

	@EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		String r = System.getProperty("ntmcursed.selftest.role", "").trim();
		if (r.isEmpty()) {
			return;
		}
		role = r;
		participant = System.getProperty("ntmcursed.selftest.participant", r).trim();
		int ipcPort = Integer.getInteger("ntmcursed.selftest.ipcPort", 0).intValue();
		if (ipcPort <= 0) {
			throw new IllegalStateException("ntmcursed.selftest.role=" + role + " set without valid ntmcursed.selftest.ipcPort");
		}

		// Attach client Log4j watcher & client runtime reflectively ONLY on client side
		if (("client".equals(role) || "integrated".equals(role)) && FMLCommonHandler.instance().getSide().isClient()) {
			initClientRuntime();
		}

		ServerTestCommands.registerAll();

		try {
			ipcClient = new IpcClient(ipcPort, participant, role, new RequestReceiver() {
				@Override
				public void onRequest(String requestId, String command, JsonObject args) {
					dispatchIncomingRequest(requestId, command, args);
				}
			});
		} catch (Exception e) {
			throw new RuntimeException("Failed connecting CursedSelfTestMod IPC to port " + ipcPort, e);
		}

		FMLCommonHandler.instance().bus().register(this);
		initialized = true;
	}

	@EventHandler
	public void init(FMLInitializationEvent event) {
		if (!initialized) {
			return;
		}
		if (clientRuntime != null) {
			invokeClientLifecycle("onInit");
		}
	}

	@EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		if (!initialized) {
			return;
		}
		if (clientRuntime != null) {
			invokeClientLifecycle("onPostInit");
		}
	}

	@EventHandler
	public void serverStarted(FMLServerStartedEvent event) {
		if (!initialized) {
			return;
		}
		if ("server".equals(role)) {
			JsonObject info = new JsonObject();
			info.addProperty("role", role);
			info.addProperty("participant", participant);
			MinecraftServer srv = MinecraftServer.getServer();
			if (srv != null) {
				info.addProperty("port", srv.getPort());
				info.addProperty("worldName", srv.getFolderName());
			}
			ipcClient.sendEvent("SERVER_READY", info);
		} else if ("integrated".equals(role)) {
			JsonObject info = new JsonObject();
			info.addProperty("role", role);
			info.addProperty("participant", participant);
			ipcClient.sendEvent("INTEGRATED_SERVER_STARTED", info);
		}
	}

	@EventHandler
	public void serverStopped(FMLServerStoppedEvent event) {
		if (!initialized) {
			return;
		}
		if ("server".equals(role) && ipcClient != null) {
			ipcClient.close();
		}
	}

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (!initialized || event.phase != Phase.END) {
			return;
		}

		// Tick pending multi-tick server tasks first
		Iterator<PendingTask> it = SERVER_PENDING.iterator();
		while (it.hasNext()) {
			PendingTask task = it.next();
			try {
				if (task.tick()) {
					it.remove();
				}
			} catch (Throwable t) {
				it.remove();
				System.err.println("[ntmcursed_test] Server pending task error: " + t);
			}
		}

		QueuedRequest req;
		while ((req = SERVER_QUEUE.poll()) != null) {
			executeServerRequest(req);
		}
	}

	private static void executeServerRequest(final QueuedRequest req) {
		if ("waitTicks".equals(req.command)) {
			final int targetTicks = Math.max(1, TestIpcProtocol.getInt(req.args, "ticks", 1));
			SERVER_PENDING.add(new PendingTask() {
				int remaining = targetTicks;

				@Override
				public boolean tick() {
					remaining--;
					if (remaining <= 0) {
						JsonObject res = new JsonObject();
						res.addProperty("waitedTicks", targetTicks);
						ipcClient.sendOk(req.id, res);
						return true;
					}
					return false;
				}
			});
			return;
		}

		TestCommandHandler handler = SERVER_HANDLERS.get(req.command);
		if (handler == null) {
			ipcClient.sendError(req.id, new IllegalArgumentException("Unknown server test command: " + req.command));
			return;
		}
		try {
			JsonObject result = handler.handle(req.args);
			ipcClient.sendOk(req.id, result);
		} catch (Throwable t) {
			ipcClient.sendError(req.id, t);
		}
	}

	private static void dispatchIncomingRequest(String requestId, String command, JsonObject args) {
		if ("server".equals(role)) {
			SERVER_QUEUE.add(new QueuedRequest(requestId, command, args));
			return;
		}

		if ("integrated".equals(role) && command.startsWith("server:")) {
			String serverCmd = command.substring("server:".length());
			SERVER_QUEUE.add(new QueuedRequest(requestId, serverCmd, args));
			return;
		}

		if (clientRuntime != null) {
			try {
				clientRuntime.getClass()
						.getMethod("enqueueRequest", String.class, String.class, JsonObject.class)
						.invoke(clientRuntime, requestId, command, args);
			} catch (Throwable t) {
				ipcClient.sendError(requestId, t);
			}
		} else {
			ipcClient.sendError(requestId, new IllegalStateException("Client runtime unavailable for role=" + role));
		}
	}

	private static void initClientRuntime() {
		try {
			Class<?> cls = Class.forName("com.ntmcursed.test.ClientSelfTestRuntime");
			Object instance = cls.getConstructor().newInstance();
			cls.getMethod("onPreInit").invoke(instance);
			clientRuntime = instance;
		} catch (Throwable t) {
			throw new RuntimeException("Failed initializing ClientSelfTestRuntime", t);
		}
	}

	private static void invokeClientLifecycle(String methodName) {
		try {
			clientRuntime.getClass().getMethod(methodName).invoke(clientRuntime);
		} catch (Throwable t) {
			throw new RuntimeException("Failed invoking ClientSelfTestRuntime." + methodName, t);
		}
	}
}
