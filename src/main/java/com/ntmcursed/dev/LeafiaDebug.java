package com.ntmcursed.dev;

import net.minecraft.world.World;

import java.nio.file.Paths;

public class LeafiaDebug {
	public static final boolean isDevEnv;
	static {
		isDevEnv = Paths.get(".").toAbsolutePath().toString().replace("\\", "/").contains("run/client");
	}

	private static boolean flagDebugger = false;

	public static void flagDebug() {
		flagDebugger = true;
	}

	public static void debugLog(World world, Object text) {
		if (!isDevEnv) {
			flagDebugger = false;
			return;
		}
		String msg = text == null ? "NULL" : text.toString();
		String prefix = (world != null && world.isRemote) ? "[REMOTE] " : "[SERVER] ";
		if (flagDebugger)
			prefix = "[VISUAL] ";
		flagDebugger = false;
		System.out.println(prefix + msg);
	}
}
