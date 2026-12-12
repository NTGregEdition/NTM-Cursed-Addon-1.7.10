package com.ntmcursed.hooks.zirnox;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.MobConfig;
import com.hbm.entity.projectile.EntityZirnoxDebris;
import com.hbm.entity.projectile.EntityZirnoxDebris.DebrisType;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemZirnoxRod;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import com.ntmcursed.contents.control.fuel.nuclearfuel.LeafiaRodItem;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.interfaces.zirnox.IMixinTileEntityReactorZIRNOX;
import com.ntmcursed.interfaces.zirnox.IMixinTileEntityReactorZIRNOX.packetKeys;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

import static com.hbm.entity.projectile.EntityZirnoxDebris.DebrisType.*;

/**
 * Hooks backing LCA's {@code TileEntityReactorZirnox} simulation, NBT, packet sync, and explosion overhaul.
 */
public final class ZirnoxHooks {

	public static final class ZirnoxState {
		// Server
		public byte rods = 0;
		public byte rodsTarget = 0;
		public boolean lastIsOn = false;
		public double hulltemp = 20.0;
		public double meltingPoint = 800.0;
		public double pressureLCE = 0.0;
		public double lastPressureLCE = 0.0;
		public boolean kill = false;
		public double maxPressureLCE = 30.0;
		public byte compression = 0;
		public int generosityTimer = 5 * 20;
		public double stressTimer = 300.0;
		public boolean valveOpen = false;
		public double avgHeat = 0.0;
		// Client / timing
		public int dialX = 0;
		public int dialY = 0;
		public int valveLevel = 0;
		public int movedelay = 0;
	}

	private ZirnoxHooks() { }

	private static double clampedLerp(double lower, double upper, double t) {
		if (t < 0.0D) {
			return lower;
		}
		if (t > 1.0D) {
			return upper;
		}
		return lower + (upper - lower) * t;
	}

	public static int drain(FluidTank tank, int amount, boolean doDrain) {
		int clamped = Math.min(tank.getFill(), Math.max(0, amount));
		if (doDrain) {
			tank.setFill(tank.getFill() - clamped);
		}
		return clamped;
	}

	private static double getHeatInSlot(TileEntityReactorZirnox te, int slot, LeafiaRodItem rod) {
		if (slot < 0 || slot >= 24 || te.slots[slot] == null) {
			return 0.0;
		}
		return rod.getFlux(te.slots[slot], true);
	}

	private static double handleLeafiaFuel(TileEntityReactorZirnox te, ZirnoxState state, int slot, double cool) {
		ItemStack stack = te.slots[slot];
		LeafiaRodItem rod = (LeafiaRodItem) stack.getItem();
		double detectedHeat = 0.0;
		for (int offset = 1; slot - offset * 7 >= 0; offset += 1) {
			detectedHeat += getHeatInSlot(te, slot - offset * 7, rod) / Math.pow(2.0, offset - 1);
		}
		for (int offset = 1; slot + offset * 7 < 24; offset += 1) {
			detectedHeat += getHeatInSlot(te, slot + offset * 7, rod) / Math.pow(2.0, offset - 1);
		}
		int smod = Math.floorMod(slot, 7);
		if (smod <= 2) {
			for (int offset = 1; slot - offset >= 0; offset += 1) {
				detectedHeat += getHeatInSlot(te, slot - offset, rod) / Math.pow(2.0, offset - 1);
			}
			for (int offset = 1; slot + offset <= 2; offset += 1) {
				detectedHeat += getHeatInSlot(te, slot + offset, rod) / Math.pow(2.0, offset - 1);
			}
			if (slot - 4 > 0) {
				detectedHeat += getHeatInSlot(te, slot - 4, rod) / 2.0;
			}
			if (slot - 3 > 0) {
				detectedHeat += getHeatInSlot(te, slot - 3, rod) / 2.0;
			}
			if (slot + 4 < 24) {
				detectedHeat += getHeatInSlot(te, slot + 4, rod) / 2.0;
			}
			if (slot + 3 < 24) {
				detectedHeat += getHeatInSlot(te, slot + 3, rod) / 2.0;
			}
		} else {
			for (int offset = 1; slot - offset >= 3; offset += 1) {
				detectedHeat += getHeatInSlot(te, slot - offset, rod) / Math.pow(2.0, offset - 1);
			}
			for (int offset = 1; slot + offset <= 7; offset += 1) {
				detectedHeat += getHeatInSlot(te, slot + offset, rod) / Math.pow(2.0, offset - 1);
			}
			if (smod != 3) {
				if (slot - 4 > 0) {
					detectedHeat += getHeatInSlot(te, slot - 4, rod) / 2.0;
				}
				if (slot + 3 < 24) {
					detectedHeat += getHeatInSlot(te, slot + 3, rod) / 2.0;
				}
			}
			if (smod != 6) {
				if (slot - 3 > 0) {
					detectedHeat += getHeatInSlot(te, slot - 3, rod) / 2.0;
				}
				if (slot + 4 < 24) {
					detectedHeat += getHeatInSlot(te, slot + 4, rod) / 2.0;
				}
			}
		}

		rod.HeatFunction(stack, true, detectedHeat * (state.rods / 100.0F), cool, 20.0, Math.pow(state.pressureLCE / 30.0, 2.0) * 1000.0);
		rod.decay(stack, te.slots, slot);
		NBTTagCompound data = stack.getTagCompound();
		if (data != null) {
			state.avgHeat += (data.getDouble("heat") - 20.0) / 24.0;
			if (data.getBoolean("nuke")) {
				state.kill = true;
				explode(te);
				final World world = te.getWorldObj();
				final int nx = te.xCoord;
				final int ny = te.yCoord + 3;
				final int nz = te.zCoord;
				LeafiaPassiveServer.queueFunction(new Runnable() {
					@Override
					public void run() {
						rod.nuke(world, nx, ny, nz);
					}
				});
			}
			if (data.getInteger("spillage") > 200) {
				state.kill = true;
				explode(te);
			}
			return data.getDouble("cooled");
		}
		return 0.0;
	}

	public static void updateEntity(TileEntityReactorZirnox te, ZirnoxState state, IMixinTileEntityReactorZIRNOX access) {
		World world = te.getWorldObj();
		if (world == null) {
			return;
		}
		if (world.isRemote) {
			if (state.valveOpen && state.valveLevel < 6) {
				state.valveLevel++;
			}
			if (!state.valveOpen && state.valveLevel > 0) {
				state.valveLevel--;
			}
			if (world.rand.nextInt(5) == 0) {
				state.dialX = 1;
			} else {
				state.dialX = world.rand.nextInt(3);
			}
			if (world.rand.nextInt(3) == 0) {
				state.dialY = world.rand.nextInt(2);
			} else {
				state.dialY = 1;
			}
			return;
		}

		// Sync external Control Panel on/off updates into rodsTarget
		if (te.redstonePowered) {
			te.isOn = true;
		}
		if (te.isOn != state.lastIsOn) {
			state.rodsTarget = (byte) (te.isOn ? 100 : 0);
			state.lastIsOn = te.isOn;
		}

		state.movedelay = (state.movedelay + 1) % 2;
		if (state.movedelay == 0) {
			if (state.rods > state.rodsTarget) {
				state.rods--;
			} else if (state.rods < state.rodsTarget) {
				state.rods++;
			}
		}
		te.isOn = state.rodsTarget > 0 || state.rods > 0;
		state.lastIsOn = te.isOn;

		te.checkTilt(TileEntityLoadedBase.TiltType.CONFIG, true);
		te.setupFluidPorts(te.getPorts());
		te.updatePortFIFO();

		te.carbonDioxide.loadTank(24, 25, te.slots);
		te.water.loadTank(26, 27, te.slots);

		if (state.rods >= 100) {
			for (int i = 0; i < 24; i++) {
				ItemStack stack = te.slots[i];
				if (stack != null) {
					if (stack.getItem() instanceof ItemZirnoxRod) {
						access.zirnox2$decay(i);
					} else if (stack.getItem() == ModItems.meteorite_sword_bred) {
						te.slots[i] = new ItemStack(ModItems.meteorite_sword_irradiated);
					}
				}
			}
		}

		state.lastPressureLCE = state.pressureLCE;
		state.pressureLCE = ((te.carbonDioxide.getFill() * 2)
				+ (state.hulltemp - 20.0) * 125.0 * ((float) te.carbonDioxide.getFill() / (float) te.carbonDioxide.getMaxFill())) / 3333.0;
		if (state.valveOpen) {
			drain(te.carbonDioxide, (int) Math.ceil(Math.pow(Math.max(state.pressureLCE - 5.0, 0.0), 3.0) / 30.0 + 10.0), true);
		}
		state.stressTimer -= Math.pow(Math.max(state.pressureLCE - 22.0, 0.0) / 6.0, 0.9) * 64.0;
		if (state.stressTimer <= 0.0) {
			state.stressTimer = 300.0;
			world.playSoundEffect(
					te.xCoord + 0.5, te.yCoord + 2.5, te.zCoord + 0.5,
					CursedSoundNames.STRESS_SOUNDS[world.rand.nextInt(CursedSoundNames.STRESS_SOUNDS.length)],
					(float) clampedLerp(0.25, 4.0, Math.pow((state.pressureLCE - 16.0) / 14.0, 4.0)),
					1.0F
			);
		}
		if ((state.pressureLCE >= state.maxPressureLCE) && (state.pressureLCE >= state.lastPressureLCE - 0.2)) {
			state.generosityTimer--;
			if (state.generosityTimer <= 0) {
				explode(te);
				return;
			}
		} else {
			state.generosityTimer = 5 * 20;
		}
		if (state.hulltemp >= 1300.0) {
			explode(te);
			return;
		}

		double coolin = (float) Math.pow(te.carbonDioxide.getFill() / 16000.0F, 0.4);
		state.hulltemp += (te.heat * 0.00001 * 780.0) * coolin / 3.5;
		te.heat = 0;

		double feedwatr = (float) Math.pow(te.water.getFill() / 32000.0F, 0.4);
		double cooledSum = 0.0;
		state.avgHeat = 20.0;
		for (int i = 0; i < 24; i++) {
			if (state.kill) {
				return;
			}
			ItemStack stack = te.slots[i];
			if (stack != null && stack.getItem() instanceof LeafiaRodItem) {
				cooledSum += handleLeafiaFuel(te, state, i, coolin * 1.5);
			}
		}
		if (state.kill) {
			return;
		}

		double difference = Math.abs(state.avgHeat - state.hulltemp);
		byte sign = (byte) (state.hulltemp > state.avgHeat ? -1 : 1);
		state.hulltemp += Math.pow(difference, 0.25) * sign + cooledSum / 24.0;

		double steamtemp = te.steam.getTankType().temperature;
		double boilBase = Math.pow(Math.max(state.hulltemp - steamtemp, 0.0), 0.25)
				* Math.pow(steamtemp / 100.0, 0.75) * feedwatr;
		boilBase /= 3.0;
		int boiling = (int) (boilBase * 24.0);
		state.hulltemp = Math.max(state.hulltemp - boilBase, 20.0);
		switch (state.compression) {
			case 0:
				drain(te.water, boiling / 100, true);
				break;
			case 1:
				drain(te.water, boiling / 10, true);
				break;
			case 2:
				drain(te.water, boiling, true);
				break;
			case 3:
				drain(te.water, boiling * 10, true);
				break;
		}
		te.steam.setFill(Math.min(te.steam.getMaxFill(), te.steam.getFill() + boiling));

		sendStatePacket(te, state, null);
	}

	private static void sendStatePacket(TileEntityReactorZirnox te, ZirnoxState state, EntityPlayer targetPlayer) {
		NBTTagCompound compound = new NBTTagCompound();
		te.water.writeToNBT(compound, "water");
		te.carbonDioxide.writeToNBT(compound, "carbondioxide");
		te.steam.writeToNBT(compound, "steam");
		LeafiaPacket packet = LeafiaPacket._start(te)
				.__write(packetKeys.HULL_TEMP.key, state.hulltemp)
				.__write(packetKeys.PRESSURE.key, state.pressureLCE)
				.__write(packetKeys.CONTROL_RODS.key, state.rods)
				.__write(packetKeys.COMPRESSION.key, state.compression)
				.__write(packetKeys.CONTROL_RODS_TARGET.key, state.rodsTarget)
				.__write(packetKeys.OPENVALVE.key, state.valveOpen)
				.__write(packetKeys.TANKS.key, compound);
		if (targetPlayer != null) {
			packet.__sendToClient(targetPlayer);
		} else {
			packet.__sendToClients(15.0);
		}
	}

	private static short getCompressionLevel(FluidType fluid) {
		if (fluid == Fluids.STEAM) {
			return 1;
		} else if (fluid == Fluids.HOTSTEAM) {
			return 10;
		} else if (fluid == Fluids.SUPERHOTSTEAM) {
			return 100;
		} else if (fluid == Fluids.ULTRAHOTSTEAM) {
			return 1000;
		}
		return 1;
	}

	private static void setCompression(TileEntityReactorZirnox te, FluidType newType) {
		short curCompression = getCompressionLevel(te.steam.getTankType());
		short newCompression = getCompressionLevel(newType);
		int amount = te.steam.getFill();
		te.steam.setTankType(newType);
		te.steam.setFill(amount * curCompression / newCompression);
	}

	public static void updateCompression(TileEntityReactorZirnox te, ZirnoxState state) {
		switch (state.compression) {
			case 0:
				setCompression(te, Fluids.STEAM);
				break;
			case 1:
				setCompression(te, Fluids.HOTSTEAM);
				break;
			case 2:
				setCompression(te, Fluids.SUPERHOTSTEAM);
				break;
			case 3:
				setCompression(te, Fluids.ULTRAHOTSTEAM);
				break;
		}
	}

	private static void spawnDebris(World world, int x, int y, int z, DebrisType type) {
		EntityZirnoxDebris debris = new EntityZirnoxDebris(world, x + 0.5D, y + 4.0D, z + 0.5D, type);
		debris.motionX = world.rand.nextGaussian() * 0.75D;
		debris.motionZ = world.rand.nextGaussian() * 0.75D;
		debris.motionY = 0.01D + world.rand.nextDouble() * 1.25D;

		if (type == DebrisType.CONCRETE) {
			debris.motionX *= 0.25D;
			debris.motionY += world.rand.nextDouble();
			debris.motionZ *= 0.25D;
		}
		if (type == EXCHANGER) {
			debris.motionX += 0.5D;
			debris.motionY *= 0.1D;
			debris.motionZ += 0.5D;
		}

		world.spawnEntityInWorld(debris);
	}

	private static void zirnoxDebris(World world, int x, int y, int z) {
		for (int i = 0; i < 2; i++) {
			spawnDebris(world, x, y, z, EXCHANGER);
		}
		for (int i = 0; i < 50; i++) {
			spawnDebris(world, x, y, z, CONCRETE);
			spawnDebris(world, x, y, z, BLANK);
		}
		for (int i = 0; i < 30; i++) {
			spawnDebris(world, x, y, z, SHRAPNEL);
		}
		for (int i = 0; i < 10; i++) {
			spawnDebris(world, x, y, z, ELEMENT);
			spawnDebris(world, x, y, z, GRAPHITE);
		}
	}

	@SuppressWarnings("unchecked")
	public static void explode(TileEntityReactorZirnox te) {
		World world = te.getWorldObj();
		if (world == null) {
			return;
		}

		ItemStack prevStack = null;
		for (int i = 0; i < te.slots.length; i++) {
			prevStack = LeafiaRodItem.comparePriority(te.slots[i], prevStack);
			te.slots[i] = null;
		}

		NBTTagCompound data = new NBTTagCompound();
		data.setString("type", "rbmkmush");
		data.setFloat("scale", 4.0F);
		PacketThreading.createAllAroundThreadedPacket(
				new AuxParticlePacketNT(data, te.xCoord + 0.5, te.yCoord + 0.5, te.zCoord + 0.5),
				new NetworkRegistry.TargetPoint(world.provider.dimensionId, te.xCoord + 0.5, te.yCoord + 0.5, te.zCoord + 0.5, 250.0)
		);

		int meta = te.getBlockMetadata();
		BlockDummyable.safeRem = true;
		try {
			for (int ox = -2; ox <= 2; ox++) {
				for (int oz = -2; oz <= 2; oz++) {
					for (int oy = 2; oy <= 5; oy++) {
						world.setBlockToAir(te.xCoord + ox, te.yCoord + oy, te.zCoord + oz);
					}
				}
			}
		} finally {
			BlockDummyable.safeRem = false;
		}

		world.playSoundEffect(te.xCoord + 0.5, te.yCoord + 2.5, te.zCoord + 0.5, "hbm:block.rbmk_explosion", 50.0F, 1.0F);

		boolean nope = true;
		if (prevStack != null && prevStack.getItem() instanceof LeafiaRodItem) {
			nope = false;
			LeafiaRodItem rod = (LeafiaRodItem) prevStack.getItem();
			rod.resetDetonate();
			rod.detonateRadius = 18;
			rod.detonateVisualsOnly = true;
			rod.detonate(world, te.xCoord, te.yCoord, te.zCoord);
		}
		if (nope) {
			ExplosionNukeGeneric.waste(world, te.xCoord, te.yCoord, te.zCoord, 35);
			ChunkRadiationManager.proxy.incrementRad(world, te.xCoord, te.yCoord, te.zCoord, 3000.0F);
		}

		int[] dimensions = {1, 0, 2, 2, 2, 2};
		BlockDummyable.safeRem = true;
		try {
			world.setBlock(te.xCoord, te.yCoord, te.zCoord, ModBlocks.zirnox_destroyed, meta, 3);
			MultiblockHandlerXR.fillSpace(world, te.xCoord, te.yCoord, te.zCoord, dimensions, ModBlocks.zirnox_destroyed,
					ForgeDirection.getOrientation(meta - BlockDummyable.offset));
		} finally {
			BlockDummyable.safeRem = false;
		}

		world.createExplosion(null, te.xCoord + 0.5, te.yCoord + 2.5, te.zCoord + 0.5, 24.0F, true);
		zirnoxDebris(world, te.xCoord, te.yCoord, te.zCoord);

		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
				te.xCoord - 100.0, te.yCoord - 100.0, te.zCoord - 100.0,
				te.xCoord + 101.0, te.yCoord + 101.0, te.zCoord + 101.0
		);
		List<EntityPlayer> players = world.getEntitiesWithinAABB(EntityPlayer.class, box);
		for (EntityPlayer player : players) {
			if (MainRegistry.achZIRNOXBoom != null) {
				player.triggerAchievement(MainRegistry.achZIRNOXBoom);
			}
		}

		if (MobConfig.enableElementals) {
			for (EntityPlayer player : players) {
				player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).setBoolean("radMark", true);
			}
		}
	}

	public static void readFromNBT(TileEntityReactorZirnox te, ZirnoxState state, NBTTagCompound compound) {
		if (compound.hasKey("hulltemp")) {
			state.hulltemp = compound.getDouble("hulltemp");
		}
		if (compound.hasKey("pressureLCE")) {
			state.pressureLCE = compound.getDouble("pressureLCE");
		} else if (compound.hasKey("pressure")) {
			state.pressureLCE = compound.getDouble("pressure");
		}
		state.rods = compound.getByte("rods");
		state.rodsTarget = compound.getByte("rodsD");
		state.lastIsOn = te.isOn;
		if (compound.hasKey("compression")) {
			state.compression = compound.getByte("compression");
		} else {
			syncCompressionFromTank(te, state);
		}
	}

	public static void writeToNBT(TileEntityReactorZirnox te, ZirnoxState state, NBTTagCompound compound) {
		compound.setDouble("hulltemp", state.hulltemp);
		compound.setDouble("pressureLCE", state.pressureLCE);
		compound.setByte("rods", state.rods);
		compound.setByte("rodsD", state.rodsTarget);
		compound.setByte("compression", state.compression);
	}

	public static void provideExtraInfo(ZirnoxState state, NBTTagCompound data) {
		data.setDouble("heat", Math.round(state.hulltemp));
		data.setDouble("maxHeat", state.meltingPoint);
		data.setDouble("bar", Math.round(state.pressureLCE * 100.0) / 100.0);
	}

	private static void syncCompressionFromTank(TileEntityReactorZirnox te, ZirnoxState state) {
		if (te.steam.getTankType() == Fluids.STEAM) {
			state.compression = 0;
		} else if (te.steam.getTankType() == Fluids.HOTSTEAM) {
			state.compression = 1;
		} else if (te.steam.getTankType() == Fluids.SUPERHOTSTEAM) {
			state.compression = 2;
		} else if (te.steam.getTankType() == Fluids.ULTRAHOTSTEAM) {
			state.compression = 3;
		}
	}

	public static void onReceivePacketLocal(TileEntityReactorZirnox te, ZirnoxState state, byte key, Object value) {
		if (key == packetKeys.HULL_TEMP.key) {
			state.hulltemp = (Double) value;
		}
		if (key == packetKeys.PRESSURE.key) {
			state.pressureLCE = (Double) value;
		}
		if (key == packetKeys.CONTROL_RODS.key) {
			state.rods = (Byte) value;
		}
		if (key == packetKeys.COMPRESSION.key) {
			state.compression = (Byte) value;
		}
		if (key == packetKeys.CONTROL_RODS_TARGET.key) {
			state.rodsTarget = (Byte) value;
		}
		if (key == packetKeys.TANKS.key) {
			NBTTagCompound tag = (NBTTagCompound) value;
			te.water.readFromNBT(tag, "water");
			te.carbonDioxide.readFromNBT(tag, "carbondioxide");
			te.steam.readFromNBT(tag, "steam");
			syncCompressionFromTank(te, state);
		}
		if (key == packetKeys.OPENVALVE.key) {
			state.valveOpen = (Boolean) value;
		}
	}

	public static void onReceivePacketServer(TileEntityReactorZirnox te, ZirnoxState state, byte key, Object value) {
		if (key == packetKeys.CONTROL_RODS.key) {
			state.rodsTarget = (Byte) value;
			te.isOn = state.rodsTarget > 0 || state.rods > 0;
			state.lastIsOn = te.isOn;
		}
		if (key == packetKeys.COMPRESSION.key) {
			state.compression = (Byte) value;
			updateCompression(te, state);
		}
		if (key == packetKeys.OPENVALVE.key) {
			if (te.getWorldObj() != null) {
				te.getWorldObj().playSoundEffect(te.xCoord + 0.5, te.yCoord + 0.5, te.zCoord + 0.5, "hbm:block.rbmk_az5_cover", 0.5F, 0.5F);
			}
			state.valveOpen = (Boolean) value;
		}
	}

	public static void onPlayerValidate(TileEntityReactorZirnox te, ZirnoxState state, EntityPlayer player) {
		sendStatePacket(te, state, player);
	}
}
