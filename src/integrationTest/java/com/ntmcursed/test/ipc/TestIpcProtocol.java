package com.ntmcursed.test.ipc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Zero-external-dependency TCP loopback JSON-lines RPC protocol built on Java 8 stdlib + Gson 2.2.4.
 */
public final class TestIpcProtocol {

	public static final String KIND_HELLO = "hello";
	public static final String KIND_HELLO_ACK = "hello_ack";
	public static final String KIND_EVENT = "event";
	public static final String KIND_REQUEST = "request";
	public static final String KIND_RESPONSE = "response";

	private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

	private TestIpcProtocol() {
	}

	@FunctionalInterface
	public interface TestCommandHandler {
		JsonObject handle(JsonObject args) throws Exception;
	}

	public interface RequestReceiver {
		void onRequest(String requestId, String command, JsonObject args);
	}

	public static String encode(JsonObject obj) {
		return GSON.toJson(obj);
	}

	public static JsonObject decode(String line) {
		JsonElement el = new JsonParser().parse(line);
		if (el == null || !el.isJsonObject()) {
			throw new IllegalArgumentException("Expected JSON object line, got: " + line);
		}
		return el.getAsJsonObject();
	}

	public static String getString(JsonObject obj, String key, String defaultValue) {
		if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
			return defaultValue;
		}
		return obj.get(key).getAsString();
	}

	public static int getInt(JsonObject obj, String key, int defaultValue) {
		if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
			return defaultValue;
		}
		return obj.get(key).getAsInt();
	}

	public static double getDouble(JsonObject obj, String key, double defaultValue) {
		if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
			return defaultValue;
		}
		return obj.get(key).getAsDouble();
	}

	public static boolean getBoolean(JsonObject obj, String key, boolean defaultValue) {
		if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
			return defaultValue;
		}
		return obj.get(key).getAsBoolean();
	}

	public static JsonObject getObject(JsonObject obj, String key) {
		if (obj == null || !obj.has(key) || !obj.get(key).isJsonObject()) {
			return new JsonObject();
		}
		return obj.getAsJsonObject(key);
	}

	public static String stackTraceToString(Throwable t) {
		if (t == null) {
			return "";
		}
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);
		t.printStackTrace(pw);
		pw.flush();
		return sw.toString();
	}

	public static JsonObject makeHello(String participant, String role) {
		JsonObject msg = new JsonObject();
		msg.addProperty("kind", KIND_HELLO);
		msg.addProperty("participant", participant);
		msg.addProperty("role", role);
		return msg;
	}

	public static JsonObject makeHelloAck(String participant) {
		JsonObject msg = new JsonObject();
		msg.addProperty("kind", KIND_HELLO_ACK);
		msg.addProperty("participant", participant);
		msg.addProperty("ok", true);
		return msg;
	}

	public static JsonObject makeEvent(String participant, String eventName, JsonObject data) {
		JsonObject msg = new JsonObject();
		msg.addProperty("kind", KIND_EVENT);
		msg.addProperty("participant", participant);
		msg.addProperty("event", eventName);
		msg.add("data", data != null ? data : new JsonObject());
		return msg;
	}

	public static JsonObject makeRequest(String id, String command, JsonObject args) {
		JsonObject msg = new JsonObject();
		msg.addProperty("kind", KIND_REQUEST);
		msg.addProperty("id", id);
		msg.addProperty("command", command);
		msg.add("args", args != null ? args : new JsonObject());
		return msg;
	}

	public static JsonObject makeOkResponse(String id, JsonObject result) {
		JsonObject msg = new JsonObject();
		msg.addProperty("kind", KIND_RESPONSE);
		msg.addProperty("id", id);
		msg.addProperty("ok", true);
		msg.add("result", result != null ? result : new JsonObject());
		return msg;
	}

	public static JsonObject makeErrorResponse(String id, Throwable error) {
		JsonObject msg = new JsonObject();
		msg.addProperty("kind", KIND_RESPONSE);
		msg.addProperty("id", id);
		msg.addProperty("ok", false);
		msg.addProperty("error", error.getClass().getName() + ": " + error.getMessage());
		msg.addProperty("stackTrace", stackTraceToString(error));
		return msg;
	}

	public static final class IpcClient implements Closeable {
		private final String participant;
		private final String role;
		private final Socket socket;
		private final BufferedReader reader;
		private final BufferedWriter writer;
		private final Object writeLock = new Object();
		private final AtomicBoolean closed = new AtomicBoolean(false);
		private final RequestReceiver receiver;
		private final Thread readerThread;

		public IpcClient(int port, String participant, String role, RequestReceiver receiver) throws IOException {
			this.participant = participant;
			this.role = role;
			this.receiver = receiver;
			this.socket = new Socket();
			this.socket.setTcpNoDelay(true);
			this.socket.connect(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 15000);
			this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
			this.writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));

			writeLine(makeHello(participant, role));
			String ackLine = reader.readLine();
			if (ackLine == null) {
				close();
				throw new IOException("IPC broker closed connection during hello for " + participant);
			}
			JsonObject ack = decode(ackLine);
			if (!KIND_HELLO_ACK.equals(getString(ack, "kind", "")) || !getBoolean(ack, "ok", false)) {
				close();
				throw new IOException("Unexpected IPC hello ack: " + ackLine);
			}

			this.readerThread = new Thread(new Runnable() {
				@Override
				public void run() {
					readLoop();
				}
			}, "ntmcursed-ipc-client-" + participant);
			this.readerThread.setDaemon(true);
			this.readerThread.start();
		}

		private void readLoop() {
			try {
				String line;
				while (!closed.get() && (line = reader.readLine()) != null) {
					if (line.isEmpty()) {
						continue;
					}
					JsonObject msg = decode(line);
					String kind = getString(msg, "kind", "");
					if (KIND_REQUEST.equals(kind)) {
						String id = getString(msg, "id", "");
						String command = getString(msg, "command", "");
						JsonObject args = getObject(msg, "args");
						try {
							receiver.onRequest(id, command, args);
						} catch (Throwable t) {
							sendError(id, t);
						}
					}
				}
			} catch (Throwable ignored) {
				// Socket closed during shutdown
			} finally {
				closed.set(true);
			}
		}

		public void sendEvent(String eventName, JsonObject data) {
			try {
				writeLine(makeEvent(participant, eventName, data));
			} catch (IOException e) {
				if (!closed.get()) {
					System.err.println("[ntmcursed_test] Failed to send IPC event " + eventName + ": " + e);
				}
			}
		}

		public void sendOk(String requestId, JsonObject result) {
			try {
				writeLine(makeOkResponse(requestId, result));
			} catch (IOException e) {
				if (!closed.get()) {
					System.err.println("[ntmcursed_test] Failed to send IPC ok response for " + requestId + ": " + e);
				}
			}
		}

		public void sendError(String requestId, Throwable error) {
			try {
				writeLine(makeErrorResponse(requestId, error));
			} catch (IOException e) {
				if (!closed.get()) {
					System.err.println("[ntmcursed_test] Failed to send IPC error response for " + requestId + ": " + e);
				}
			}
		}

		private void writeLine(JsonObject obj) throws IOException {
			if (closed.get()) {
				throw new IOException("IPC client already closed");
			}
			String encoded = encode(obj);
			synchronized (writeLock) {
				writer.write(encoded);
				writer.newLine();
				writer.flush();
			}
		}

		public boolean isClosed() {
			return closed.get();
		}

		@Override
		public void close() {
			if (closed.compareAndSet(false, true)) {
				try {
					socket.close();
				} catch (IOException ignored) {
				}
			}
		}
	}
}
