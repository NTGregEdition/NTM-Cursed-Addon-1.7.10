package com.ntmcursed.test;

import com.google.gson.JsonObject;
import com.ntmcursed.test.ipc.TestIpcBroker;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Spawns and manages real dedicated server, headless client bots, and integrated SP client JVMs,
 * wired via {@link TestIpcBroker}, isolated under {@code build/test-run/<runId>/}.
 */
public final class HeadlessProcessRunner implements Closeable {

	public static final long STARTUP_TIMEOUT_MS = 180_000L;
	public static final long SHUTDOWN_TIMEOUT_MS = 30_000L;

	public static final class ManagedProcess {
		public final String participant;
		public final String role;
		public final File workingDir;
		public final File logFile;
		public final Process process;
		private final Deque<String> tailLines = new ArrayDeque<String>(80);
		private final Thread pumpThread;

		ManagedProcess(String participant, String role, File workingDir, File logFile, Process process) {
			this.participant = participant;
			this.role = role;
			this.workingDir = workingDir;
			this.logFile = logFile;
			this.process = process;
			this.pumpThread = new Thread(new Runnable() {
				@Override
				public void run() {
					pumpLogs();
				}
			}, "ntmcursed-log-pump-" + participant);
			this.pumpThread.setDaemon(true);
			this.pumpThread.start();
		}

		private void pumpLogs() {
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
					PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(logFile, false), StandardCharsets.UTF_8), true)) {
				String line;
				while ((line = reader.readLine()) != null) {
					out.println(line);
					synchronized (tailLines) {
						if (tailLines.size() >= 80) {
							tailLines.removeFirst();
						}
						tailLines.addLast(line);
					}
				}
			} catch (IOException ignored) {
			}
		}

		public String tail() {
			StringBuilder sb = new StringBuilder();
			synchronized (tailLines) {
				for (String l : tailLines) {
					sb.append(l).append('\n');
				}
			}
			return sb.toString();
		}

		public void joinPump(long maxMs) {
			try {
				pumpThread.join(maxMs);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
	}

	private final String javaBin;
	private final String serverClasspath;
	private final String clientClasspath;
	private final File workRoot;
	private final File reportDir;
	private final File runDir;
	private final int mcPort;
	private final TestIpcBroker broker;
	private final Map<String, ManagedProcess> processes = Collections.synchronizedMap(new LinkedHashMap<String, ManagedProcess>());
	private final AtomicBoolean closed = new AtomicBoolean(false);
	private final Thread shutdownHook;

	public HeadlessProcessRunner(String runPrefix) throws IOException {
		this.javaBin = readProp("ntmcursed.test.javaBin", "javaBin",
				new File(System.getProperty("java.home"), "bin/java").getAbsolutePath());
		this.serverClasspath = readProp("ntmcursed.test.serverClasspath", "serverClasspath",
				System.getProperty("java.class.path"));
		this.clientClasspath = readProp("ntmcursed.test.clientClasspath", "clientClasspath",
				System.getProperty("java.class.path"));
		this.workRoot = new File(readProp("ntmcursed.test.workDir", "workDir", "build/test-run"));
		this.reportDir = new File(readProp("ntmcursed.test.reportDir", "reportDir", "build/reports/integrationTest"));

		String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss-SSS").format(new Date());
		String safePrefix = (runPrefix == null || runPrefix.isEmpty()) ? "run" : runPrefix;
		this.runDir = new File(workRoot, safePrefix + "-" + stamp);
		if (!this.runDir.exists() && !this.runDir.mkdirs()) {
			throw new IOException("Failed to create test run directory: " + this.runDir);
		}
		new File(this.runDir, "screenshots").mkdirs();
		if (!this.reportDir.exists()) {
			this.reportDir.mkdirs();
		}

		this.mcPort = allocateEphemeralLoopbackPort();
		this.broker = new TestIpcBroker();

		this.shutdownHook = new Thread(new Runnable() {
			@Override
			public void run() {
				forceKillAll();
				broker.close();
			}
		}, "ntmcursed-test-cleanup-" + safePrefix);
		Runtime.getRuntime().addShutdownHook(this.shutdownHook);
	}

	private static String readProp(String primary, String secondary, String fallback) {
		String v = System.getProperty(primary);
		if (v != null && !v.trim().isEmpty()) {
			return v.trim();
		}
		v = System.getProperty(secondary);
		if (v != null && !v.trim().isEmpty()) {
			return v.trim();
		}
		return fallback;
	}

	private static int allocateEphemeralLoopbackPort() throws IOException {
		try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
			return socket.getLocalPort();
		}
	}

	public File getRunDir() {
		return runDir;
	}

	public File getReportDir() {
		return reportDir;
	}

	public int getMcPort() {
		return mcPort;
	}

	public TestIpcBroker getBroker() {
		return broker;
	}

	public ManagedProcess startDedicatedServer() throws IOException {
		File serverDir = new File(runDir, "server");
		if (!serverDir.exists() && !serverDir.mkdirs()) {
			throw new IOException("Failed to create server directory: " + serverDir);
		}

		writeTextFile(new File(serverDir, "eula.txt"), "eula=true\n");
		StringBuilder props = new StringBuilder();
		props.append("online-mode=false\n");
		props.append("server-ip=127.0.0.1\n");
		props.append("server-port=").append(mcPort).append('\n');
		props.append("level-type=FLAT\n");
		props.append("generator-settings=2;7,2x3,2;1;\n");
		props.append("generate-structures=false\n");
		props.append("gamemode=1\n");
		props.append("force-gamemode=true\n");
		props.append("allow-flight=true\n");
		props.append("difficulty=0\n");
		props.append("spawn-npcs=false\n");
		props.append("spawn-animals=false\n");
		props.append("spawn-monsters=false\n");
		props.append("view-distance=4\n");
		props.append("snooper-enabled=false\n");
		props.append("spawn-protection=0\n");
		props.append("level-name=world\n");
		writeTextFile(new File(serverDir, "server.properties"), props.toString());

		List<String> cmd = new ArrayList<String>();
		cmd.add(javaBin);
		cmd.add("-Xms128m");
		cmd.add("-Xmx768m");
		cmd.add("-Djava.awt.headless=true");
		cmd.add("-Dapple.awt.UIElement=true");
		cmd.add("-Dapple.awt.BackgroundOnly=true");
		cmd.add("-Dntmcursed.selftest.role=server");
		cmd.add("-Dntmcursed.selftest.participant=server");
		cmd.add("-Dntmcursed.selftest.ipcPort=" + broker.getPort());
		if (hasClassOnClasspath(serverClasspath, "com/ntmcursed/CursedEarlyMixins.class")) {
			cmd.add("-Dfml.coreMods.load=com.ntmcursed.CursedEarlyMixins");
		}
		cmd.add("-cp");
		cmd.add(serverClasspath);
		cmd.add("GradleStartServer");
		cmd.add("nogui");
		cmd.add("--tweakClass");
		cmd.add("org.spongepowered.asm.launch.MixinTweaker");

		ManagedProcess proc = launch("server", "server", serverDir, cmd);
		waitForParticipantAndEvent("server", "SERVER_READY", STARTUP_TIMEOUT_MS);
		return proc;
	}

	public ManagedProcess startDedicatedClient(int botId, String username) throws IOException {
		String participant = "client-" + botId;
		return startClientInternal(participant, "client", botId, username, true);
	}

	public ManagedProcess startIntegratedClient(String username) throws IOException {
		return startClientInternal("integrated", "integrated", 0, username, false);
	}

	private ManagedProcess startClientInternal(String participant, String role, int botId, String username, boolean autoConnect) throws IOException {
		File clientDir = new File(runDir, participant);
		if (!clientDir.exists() && !clientDir.mkdirs()) {
			throw new IOException("Failed to create client directory: " + clientDir);
		}
		File configDir = new File(clientDir, "config");
		configDir.mkdirs();
		writeTextFile(new File(configDir, "splash.properties"), "enabled=false\n");

		StringBuilder opts = new StringBuilder();
		opts.append("soundCategory_master:0.0\n");
		opts.append("pauseOnLostFocus:false\n");
		opts.append("enableVsync:false\n");
		opts.append("maxFps:260\n");
		opts.append("fboEnable:true\n");
		opts.append("renderDistance:4\n");
		opts.append("fancyGraphics:false\n");
		opts.append("clouds:false\n");
		opts.append("particles:0\n");
		opts.append("mipmapLevels:0\n");
		opts.append("snooperEnabled:false\n");
		opts.append("guiScale:2\n");
		writeTextFile(new File(clientDir, "options.txt"), opts.toString());

		String offlineUuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8))
				.toString().replace("-", "");

		List<String> cmd = new ArrayList<String>();
		cmd.add(javaBin);
		cmd.add("-Xms128m");
		cmd.add("-Xmx1024m");
		cmd.add("-Dapple.awt.UIElement=true");
		cmd.add("-Dapple.awt.BackgroundOnly=true");
		cmd.add("-Dorg.lwjgl.opengl.Display.allowSoftwareOpenGL=true");
		cmd.add("-Dntmcursed.selftest.role=" + role);
		cmd.add("-Dntmcursed.selftest.participant=" + participant);
		cmd.add("-Dntmcursed.selftest.botId=" + botId);
		cmd.add("-Dntmcursed.selftest.ipcPort=" + broker.getPort());
		cmd.add("-Dntmcursed.selftest.screenshotBaseDir=" + runDir.getAbsolutePath());
		if (hasClassOnClasspath(clientClasspath, "com/ntmcursed/CursedEarlyMixins.class")) {
			cmd.add("-Dfml.coreMods.load=com.ntmcursed.CursedEarlyMixins");
		}
		cmd.add("-cp");
		cmd.add(clientClasspath);
		cmd.add("GradleStart");
		cmd.add("--username");
		cmd.add(username);
		cmd.add("--uuid");
		cmd.add(offlineUuid);
		cmd.add("--gameDir");
		cmd.add(clientDir.getAbsolutePath());
		cmd.add("--width");
		cmd.add("854");
		cmd.add("--height");
		cmd.add("480");
		if (autoConnect) {
			cmd.add("--server");
			cmd.add("127.0.0.1");
			cmd.add("--port");
			cmd.add(Integer.toString(mcPort));
		}
		cmd.add("--tweakClass");
		cmd.add("org.spongepowered.asm.launch.MixinTweaker");
		cmd.add("--tweakClass");
		cmd.add("com.ntmcursed.test.headless.HeadlessClientTweaker");

		ManagedProcess proc = launch(participant, role, clientDir, cmd);
		String readyEvent = autoConnect ? "CLIENT_IN_WORLD" : "CLIENT_READY_FOR_SP";
		waitForParticipantAndEvent(participant, readyEvent, STARTUP_TIMEOUT_MS);
		return proc;
	}

	private ManagedProcess launch(String participant, String role, File workingDir, List<String> cmd) throws IOException {
		File logFile = new File(runDir, participant + ".log");
		ProcessBuilder pb = new ProcessBuilder(cmd);
		pb.directory(workingDir);
		pb.redirectErrorStream(true);
		Process process = pb.start();
		ManagedProcess managed = new ManagedProcess(participant, role, workingDir, logFile, process);
		processes.put(participant, managed);
		return managed;
	}

	public void waitForParticipantAndEvent(final String participant, String eventName, long timeoutMs) {
		final ManagedProcess proc = processes.get(participant);
		Runnable liveness = new Runnable() {
			@Override
			public void run() {
				checkProcessHealth(proc);
				// Also check if any other registered process crashed early
				synchronized (processes) {
					for (ManagedProcess other : processes.values()) {
						if (other != proc) {
							checkProcessHealth(other);
						}
					}
				}
			}
		};
		broker.waitForParticipant(participant, timeoutMs, liveness);
		broker.waitForEvent(participant, eventName, timeoutMs, liveness);
	}

	public void checkAllAlive() {
		synchronized (processes) {
			for (ManagedProcess proc : processes.values()) {
				checkProcessHealth(proc);
			}
		}
	}

	private void checkProcessHealth(ManagedProcess proc) {
		if (proc == null) {
			return;
		}
		String crash = readFirstCrashReport(proc.workingDir);
		if (crash != null) {
			throw new AssertionError("Crash report detected in '" + proc.participant + "':\n" + crash + "\nLog tail:\n" + proc.tail());
		}
		if (!proc.process.isAlive()) {
			int code = proc.process.exitValue();
			proc.joinPump(500L);
			throw new AssertionError("Process '" + proc.participant + "' exited prematurely with code " + code
					+ " (log: " + proc.logFile.getAbsolutePath() + ")\nLog tail:\n" + proc.tail());
		}
	}

	public int stopParticipantGracefully(String participant, long timeoutMs) {
		ManagedProcess proc = processes.get(participant);
		if (proc == null) {
			return 0;
		}
		if (proc.process.isAlive()) {
			if (broker.isParticipantConnected(participant)) {
				try {
					broker.sendCommand(participant, "shutdown", new JsonObject(), 10_000L);
				} catch (Throwable ignored) {
				}
			}
			try {
				boolean exited = proc.process.waitFor(timeoutMs, TimeUnit.MILLISECONDS);
				if (!exited) {
					proc.process.destroyForcibly();
					proc.joinPump(500L);
					throw new AssertionError("Process '" + participant + "' did not exit within " + timeoutMs
							+ "ms after shutdown.\nLog tail:\n" + proc.tail());
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				proc.process.destroyForcibly();
				throw new AssertionError("Interrupted waiting for shutdown of " + participant);
			}
		}
		proc.joinPump(1000L);
		int code = proc.process.exitValue();
		String crash = readFirstCrashReport(proc.workingDir);
		synchronized (processes) {
			processes.remove(participant);
		}
		if (crash != null) {
			throw new AssertionError("Crash report generated before exit in '" + participant + "':\n" + crash);
		}
		return code;
	}

	public void shutdownAllAndAssertClean() {
		List<String> order = new ArrayList<String>();
		synchronized (processes) {
			for (String key : processes.keySet()) {
				if (!"server".equals(key)) {
					order.add(key);
				}
			}
			if (processes.containsKey("server")) {
				order.add("server");
			}
		}
		List<String> failures = new ArrayList<String>();
		for (String participant : order) {
			try {
				int exitCode = stopParticipantGracefully(participant, SHUTDOWN_TIMEOUT_MS);
				if (exitCode != 0) {
					ManagedProcess proc = processes.get(participant);
					failures.add("Participant '" + participant + "' exited with non-zero code " + exitCode
							+ "\nLog tail:\n" + (proc != null ? proc.tail() : ""));
				}
			} catch (Throwable t) {
				failures.add(t.getMessage());
			}
		}
		if (!failures.isEmpty()) {
			throw new AssertionError("Clean shutdown failed:\n" + String.join("\n---\n", failures));
		}
	}

	private void forceKillAll() {
		synchronized (processes) {
			for (ManagedProcess proc : processes.values()) {
				if (proc.process.isAlive()) {
					proc.process.destroyForcibly();
				}
			}
		}
	}

	@Override
	public void close() {
		if (!closed.compareAndSet(false, true)) {
			return;
		}
		try {
			Runtime.getRuntime().removeShutdownHook(this.shutdownHook);
		} catch (IllegalStateException ignored) {
		}
		forceKillAll();
		broker.close();
	}

	private static String readFirstCrashReport(File workingDir) {
		File crashDir = new File(workingDir, "crash-reports");
		if (!crashDir.isDirectory()) {
			return null;
		}
		File[] files = crashDir.listFiles();
		if (files == null || files.length == 0) {
			return null;
		}
		Arrays.sort(files);
		File first = files[0];
		try (FileInputStream fis = new FileInputStream(first);
				BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8))) {
			StringBuilder sb = new StringBuilder();
			String line;
			int lines = 0;
			while ((line = reader.readLine()) != null && lines < 60) {
				sb.append(line).append('\n');
				lines++;
			}
			return sb.toString();
		} catch (IOException e) {
			return "Unreadable crash report: " + first.getAbsolutePath();
		}
	}

	private static void writeTextFile(File file, String content) throws IOException {
		File parent = file.getParentFile();
		if (parent != null && !parent.exists()) {
			parent.mkdirs();
		}
		try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8)) {
			writer.write(content);
		}
	}

	private static boolean hasClassOnClasspath(String classpath, String entryName) {
		if (classpath == null || classpath.isEmpty()) {
			return false;
		}
		String[] entries = classpath.split(java.util.regex.Pattern.quote(File.pathSeparator));
		for (String raw : entries) {
			if (raw == null || raw.isEmpty()) {
				continue;
			}
			File f = new File(raw);
			if (f.isDirectory()) {
				if (new File(f, entryName).isFile()) {
					return true;
				}
			} else if (f.isFile() && raw.endsWith(".jar")) {
				try (ZipFile zip = new ZipFile(f)) {
					ZipEntry entry = zip.getEntry(entryName);
					if (entry != null) {
						return true;
					}
				} catch (IOException ignored) {
				}
			}
		}
		return false;
	}
}
