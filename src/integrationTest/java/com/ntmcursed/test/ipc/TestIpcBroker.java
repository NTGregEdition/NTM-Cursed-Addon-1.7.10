package com.ntmcursed.test.ipc;

import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Orchestrator-side TCP loopback JSON-lines RPC broker connecting server, client-1, client-2, or integrated child JVMs.
 */
public final class TestIpcBroker implements Closeable {

	public static final long DEFAULT_TIMEOUT_MS = 60_000L;

	public static final class ObservedEvent {
		public final String participant;
		public final String event;
		public final JsonObject data;

		public ObservedEvent(String participant, String event, JsonObject data) {
			this.participant = participant;
			this.event = event;
			this.data = data;
		}
	}

	private static final class ParticipantSession implements Closeable {
		final String participant;
		final String role;
		final Socket socket;
		final BufferedReader reader;
		final BufferedWriter writer;
		final Object writeLock = new Object();
		final Map<String, CompletableFuture<JsonObject>> pending = new ConcurrentHashMap<String, CompletableFuture<JsonObject>>();
		final AtomicBoolean open = new AtomicBoolean(true);

		ParticipantSession(String participant, String role, Socket socket, BufferedReader reader, BufferedWriter writer) {
			this.participant = participant;
			this.role = role;
			this.socket = socket;
			this.reader = reader;
			this.writer = writer;
		}

		void sendRequest(String id, String command, JsonObject args) throws IOException {
			String line = TestIpcProtocol.encode(TestIpcProtocol.makeRequest(id, command, args));
			synchronized (writeLock) {
				if (!open.get()) {
					throw new IOException("Participant session closed: " + participant);
				}
				writer.write(line);
				writer.newLine();
				writer.flush();
			}
		}

		void failAllPending(Throwable cause) {
			for (Map.Entry<String, CompletableFuture<JsonObject>> entry : pending.entrySet()) {
				entry.getValue().completeExceptionally(cause);
			}
			pending.clear();
		}

		@Override
		public void close() {
			if (open.compareAndSet(false, true)) {
				return;
			}
			failAllPending(new IOException("Session closed for participant: " + participant));
			try {
				socket.close();
			} catch (IOException ignored) {
			}
		}
	}

	private final ServerSocket serverSocket;
	private final int port;
	private final AtomicBoolean closed = new AtomicBoolean(false);
	private final AtomicLong requestSeq = new AtomicLong(1L);
	private final Object monitor = new Object();
	private final Map<String, ParticipantSession> sessions = new ConcurrentHashMap<String, ParticipantSession>();
	private final Map<String, List<ObservedEvent>> eventsByParticipant = new ConcurrentHashMap<String, List<ObservedEvent>>();
	private final Thread acceptThread;

	public TestIpcBroker() throws IOException {
		this.serverSocket = new ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"));
		this.port = serverSocket.getLocalPort();
		this.acceptThread = new Thread(new Runnable() {
			@Override
			public void run() {
				acceptLoop();
			}
		}, "ntmcursed-ipc-broker-accept");
		this.acceptThread.setDaemon(true);
		this.acceptThread.start();
	}

	public int getPort() {
		return port;
	}

	private void acceptLoop() {
		while (!closed.get()) {
			try {
				final Socket socket = serverSocket.accept();
				socket.setTcpNoDelay(true);
				Thread connThread = new Thread(new Runnable() {
					@Override
					public void run() {
						handleConnection(socket);
					}
				}, "ntmcursed-ipc-conn-" + socket.getPort());
				connThread.setDaemon(true);
				connThread.start();
			} catch (IOException e) {
				if (!closed.get()) {
					System.err.println("[ntmcursed_test] IPC accept error: " + e);
				}
				break;
			}
		}
	}

	private void handleConnection(Socket socket) {
		ParticipantSession session = null;
		try {
			BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
			BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));

			String helloLine = reader.readLine();
			if (helloLine == null) {
				socket.close();
				return;
			}
			JsonObject hello = TestIpcProtocol.decode(helloLine);
			if (!TestIpcProtocol.KIND_HELLO.equals(TestIpcProtocol.getString(hello, "kind", ""))) {
				socket.close();
				return;
			}
			String participant = TestIpcProtocol.getString(hello, "participant", "");
			String role = TestIpcProtocol.getString(hello, "role", "");
			if (participant.isEmpty()) {
				socket.close();
				return;
			}

			session = new ParticipantSession(participant, role, socket, reader, writer);
			synchronized (session.writeLock) {
				writer.write(TestIpcProtocol.encode(TestIpcProtocol.makeHelloAck(participant)));
				writer.newLine();
				writer.flush();
			}

			ParticipantSession previous = sessions.put(participant, session);
			if (previous != null) {
				previous.close();
			}
			synchronized (monitor) {
				monitor.notifyAll();
			}

			String line;
			while (!closed.get() && (line = reader.readLine()) != null) {
				if (line.isEmpty()) {
					continue;
				}
				JsonObject msg = TestIpcProtocol.decode(line);
				String kind = TestIpcProtocol.getString(msg, "kind", "");
				if (TestIpcProtocol.KIND_EVENT.equals(kind)) {
					String eventName = TestIpcProtocol.getString(msg, "event", "");
					JsonObject data = TestIpcProtocol.getObject(msg, "data");
					List<ObservedEvent> list = eventsByParticipant.get(participant);
					if (list == null) {
						List<ObservedEvent> created = Collections.synchronizedList(new ArrayList<ObservedEvent>());
						List<ObservedEvent> existing = eventsByParticipant.putIfAbsent(participant, created);
						list = existing != null ? existing : created;
					}
					list.add(new ObservedEvent(participant, eventName, data));
					synchronized (monitor) {
						monitor.notifyAll();
					}
				} else if (TestIpcProtocol.KIND_RESPONSE.equals(kind)) {
					String id = TestIpcProtocol.getString(msg, "id", "");
					CompletableFuture<JsonObject> future = session.pending.remove(id);
					if (future != null) {
						boolean ok = TestIpcProtocol.getBoolean(msg, "ok", false);
						if (ok) {
							future.complete(TestIpcProtocol.getObject(msg, "result"));
						} else {
							String err = TestIpcProtocol.getString(msg, "error", "Remote command failed");
							String trace = TestIpcProtocol.getString(msg, "stackTrace", "");
							future.completeExceptionally(new AssertionError("[" + participant + "] " + err + (trace.isEmpty() ? "" : "\nRemote stack:\n" + trace)));
						}
					}
				}
			}
		} catch (Throwable t) {
			if (!closed.get()) {
				System.err.println("[ntmcursed_test] IPC connection error: " + t);
			}
		} finally {
			if (session != null) {
				session.close();
				sessions.remove(session.participant, session);
			} else {
				try {
					socket.close();
				} catch (IOException ignored) {
				}
			}
		}
	}

	public boolean isParticipantConnected(String participant) {
		ParticipantSession session = sessions.get(participant);
		return session != null && session.open.get();
	}

	public boolean hasEvent(String participant, String eventName) {
		return findEvent(participant, eventName) != null;
	}

	public ObservedEvent findEvent(String participant, String eventName) {
		List<ObservedEvent> list = eventsByParticipant.get(participant);
		if (list == null) {
			return null;
		}
		synchronized (list) {
			for (ObservedEvent ev : list) {
				if (eventName.equals(ev.event)) {
					return ev;
				}
			}
		}
		return null;
	}

	public void clearEvents(String participant, String eventName) {
		List<ObservedEvent> list = eventsByParticipant.get(participant);
		if (list == null) {
			return;
		}
		synchronized (list) {
			for (int i = list.size() - 1; i >= 0; i--) {
				if (eventName.equals(list.get(i).event)) {
					list.remove(i);
				}
			}
		}
	}

	public void waitForParticipant(String participant, long timeoutMs, Runnable livenessCheck) {
		long deadline = System.currentTimeMillis() + timeoutMs;
		synchronized (monitor) {
			while (!isParticipantConnected(participant)) {
				if (livenessCheck != null) {
					livenessCheck.run();
				}
				long remaining = deadline - System.currentTimeMillis();
				if (remaining <= 0L) {
					throw new AssertionError("Timed out waiting for IPC participant '" + participant + "' after " + timeoutMs + "ms");
				}
				try {
					monitor.wait(Math.min(remaining, 250L));
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new AssertionError("Interrupted while waiting for participant " + participant);
				}
			}
		}
	}

	public ObservedEvent waitForEvent(String participant, String eventName, long timeoutMs, Runnable livenessCheck) {
		long deadline = System.currentTimeMillis() + timeoutMs;
		synchronized (monitor) {
			while (true) {
				ObservedEvent found = findEvent(participant, eventName);
				if (found != null) {
					return found;
				}
				if (livenessCheck != null) {
					livenessCheck.run();
				}
				long remaining = deadline - System.currentTimeMillis();
				if (remaining <= 0L) {
					throw new AssertionError("Timed out waiting for IPC event '" + eventName + "' from '" + participant + "' after " + timeoutMs + "ms");
				}
				try {
					monitor.wait(Math.min(remaining, 250L));
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new AssertionError("Interrupted while waiting for event " + eventName + " from " + participant);
				}
			}
		}
	}

	public JsonObject sendCommand(String participant, String command, JsonObject args) {
		return sendCommand(participant, command, args, DEFAULT_TIMEOUT_MS);
	}

	public JsonObject sendCommand(String participant, String command, JsonObject args, long timeoutMs) {
		ParticipantSession session = sessions.get(participant);
		if (session == null || !session.open.get()) {
			throw new AssertionError("IPC participant '" + participant + "' is not connected for command '" + command + "'");
		}
		String id = "req-" + requestSeq.getAndIncrement();
		CompletableFuture<JsonObject> future = new CompletableFuture<JsonObject>();
		session.pending.put(id, future);
		try {
			session.sendRequest(id, command, args);
			return future.get(timeoutMs, TimeUnit.MILLISECONDS);
		} catch (TimeoutException e) {
			session.pending.remove(id);
			throw new AssertionError("Command '" + command + "' to '" + participant + "' timed out after " + timeoutMs + "ms", e);
		} catch (ExecutionException e) {
			Throwable cause = e.getCause();
			if (cause instanceof AssertionError) {
				throw (AssertionError) cause;
			}
			throw new AssertionError("Command '" + command + "' to '" + participant + "' failed: " + cause, cause);
		} catch (InterruptedException e) {
			session.pending.remove(id);
			Thread.currentThread().interrupt();
			throw new AssertionError("Interrupted waiting for command '" + command + "' to '" + participant + "'", e);
		} catch (IOException e) {
			session.pending.remove(id);
			throw new AssertionError("Failed sending command '" + command + "' to '" + participant + "': " + e.getMessage(), e);
		}
	}

	@Override
	public void close() {
		if (!closed.compareAndSet(false, true)) {
			return;
		}
		for (ParticipantSession session : sessions.values()) {
			session.close();
		}
		sessions.clear();
		try {
			serverSocket.close();
		} catch (IOException ignored) {
		}
		synchronized (monitor) {
			monitor.notifyAll();
		}
	}
}
