package com.ntmcursed.misc;

import com.hbm.tileentity.machine.TileEntityMachineSiren;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * 1.7.10 port of upstream {@code TileEntityMachineSirenSounder}.
 * Computronics is not on the compile classpath in 1.7.10, so all host lookups and optional
 * audio methods are guarded via reflection and {@link Optional.Method}.
 */
public class TileEntityMachineSirenSounder extends TileEntity {

	private static MethodHandle getSoundWorld = null;
	private static MethodHandle getSoundPos = null;
	private static MethodHandle getSoundDistance = null;
	private static MethodHandle getID = null;

	static {
		if (Loader.isModLoaded("computronics")) {
			MethodHandles.Lookup lookup = MethodHandles.publicLookup();
			getSoundWorld = findOptionalVirtual(lookup, TileEntityMachineSiren.class, "getSoundWorld", MethodType.methodType(World.class));
			getSoundPos = findOptionalVirtual(lookup, TileEntityMachineSiren.class, "getSoundPos", MethodType.methodType(Vec3.class));
			getSoundDistance = findOptionalVirtual(lookup, TileEntityMachineSiren.class, "getSoundDistance", MethodType.methodType(int.class));
			getID = findOptionalVirtual(lookup, TileEntityMachineSiren.class, "getID", MethodType.methodType(String.class));
		}
	}

	private static MethodHandle findOptionalVirtual(MethodHandles.Lookup lookup, Class<?> target, String name, MethodType type) {
		try {
			return lookup.findVirtual(target, name, type);
		} catch (Throwable ignored) {
			return null;
		}
	}

	private final TileEntityMachineSiren host;
	private final int id;

	public TileEntityMachineSirenSounder() {
		this(null, 0);
	}

	public TileEntityMachineSirenSounder(TileEntityMachineSiren host, int id) {
		this.host = host;
		this.id = id;
	}

	@Optional.Method(modid = "computronics")
	public World getSoundWorld() {
		if (host == null) {
			return null;
		}
		if (getSoundWorld == null) {
			return host.getWorldObj();
		}
		try {
			return (World) getSoundWorld.invokeExact(host);
		} catch (Throwable e) {
			throw new LeafiaDevFlaw(e);
		}
	}

	@Optional.Method(modid = "computronics")
	public Vec3 getSoundPos() {
		if (host == null) {
			return Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
		}
		if (getSoundPos == null) {
			return Vec3.createVectorHelper(host.xCoord + 0.5D, host.yCoord + 0.5D, host.zCoord + 0.5D);
		}
		try {
			return (Vec3) getSoundPos.invokeExact(host);
		} catch (Throwable e) {
			throw new LeafiaDevFlaw(e);
		}
	}

	@Optional.Method(modid = "computronics")
	public int getSoundDistance() {
		if (host == null) {
			return 0;
		}
		if (getSoundDistance == null) {
			return 128;
		}
		try {
			return (int) getSoundDistance.invokeExact(host);
		} catch (Throwable e) {
			throw new LeafiaDevFlaw(e);
		}
	}

	public void receivePacket(Object audioPacket, ForgeDirection dir) {
	}

	@Optional.Method(modid = "computronics")
	public String getID() {
		if (host == null) {
			return "siren [" + id + "]";
		}
		if (getID == null) {
			return host.xCoord + "," + host.yCoord + "," + host.zCoord + " [" + id + "]";
		}
		try {
			return ((String) getID.invokeExact(host)) + " [" + id + "]";
		} catch (Throwable e) {
			throw new LeafiaDevFlaw(e);
		}
	}

	@Optional.Method(modid = "computronics")
	public boolean connectsAudio(ForgeDirection dir) {
		return false;
	}
}
