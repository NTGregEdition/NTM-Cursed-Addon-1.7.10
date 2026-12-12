package com.ntmcursed.hooks.wave4;

import com.hbm.config.BombConfig;
import com.hbm.config.GeneralConfig;
import com.hbm.entity.effect.EntityCloudSolinium;
import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.projectile.EntityChemical;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeRadiation;
import com.hbm.handler.HazmatRegistry;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.interfaces.IBomb;
import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.tileentity.bomb.TileEntityLaunchPadBase;
import com.hbm.tileentity.turret.TileEntityTurretBaseNT;
import com.hbm.util.ChatBuilder;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItem;
import com.ntmcursed.contents.bomb.missile.customnuke.entity.CustomNukeMissileEntity;
import com.ntmcursed.contents.control.fuel.nuclearfuel.BullshitUnits;
import com.ntmcursed.contents.gear.utility.radglasses.RadGlassesItem;
import com.ntmcursed.contents.miscellanous.slop.SlopTE;
import com.ntmcursed.contents.worldgen.biomes.artificial.DigammaCrater;
import com.ntmcursed.controlpanel.BlockControlPanel;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.hazards.AddonOreDictHazards;
import com.ntmcursed.hazards.types.LCERad;
import com.ntmcursed.hazards.types.radiation.Alpha;
import com.ntmcursed.hazards.types.radiation.Beta;
import com.ntmcursed.hazards.types.radiation.Gamma;
import com.ntmcursed.hazards.types.radiation.Neutrons;
import com.ntmcursed.hazards.types.radiation.Radon;
import com.ntmcursed.hazards.types.radiation.XRay;
import com.ntmcursed.init.Wave4CombatRegistrar;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.overwrite_contents.packets.LaserDetonatorPacket;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Common static helpers called by Wave 4F mixins. Strictly free of client-only imports.
 */
public final class Wave4Hooks {

	private static Field hazardBaseLevelField;
	private static Field hazardModsField;
	private static java.lang.reflect.Method laserPollMethod;
	private static boolean laserPollResolved = false;
	private static java.lang.reflect.Method laserAdsMethod;
	private static boolean laserAdsResolved = false;

	private Wave4Hooks() {
	}

	public static boolean pollLaserDetonatorClient(boolean lastKeyDown) {
		try {
			if (!laserPollResolved) {
				laserPollResolved = true;
				Class<?> cls = Class.forName("com.ntmcursed.hooks.wave4.Wave4ClientHooks");
				laserPollMethod = cls.getMethod("pollLaserDetonator", boolean.class);
			}
			if (laserPollMethod != null) {
				Object result = laserPollMethod.invoke(null, Boolean.valueOf(lastKeyDown));
				if (result instanceof Boolean) {
					return ((Boolean) result).booleanValue();
				}
			}
		} catch (Throwable ignored) {
		}
		return lastKeyDown;
	}

	public static float getLaserDetonatorADS() {
		try {
			if (!laserAdsResolved) {
				laserAdsResolved = true;
				Class<?> cls = Class.forName("com.ntmcursed.hooks.wave4.Wave4ClientHooks");
				laserAdsMethod = cls.getMethod("getLaserDetonatorADS");
			}
			if (laserAdsMethod != null) {
				Object result = laserAdsMethod.invoke(null);
				if (result instanceof Float) {
					return ((Float) result).floatValue();
				}
			}
		} catch (Throwable ignored) {
		}
		return 1.0F;
	}

	public static String resolveKeyOrDefault(String key, String fallback) {
		String resolved = I18nUtil.resolveKey(key);
		return (resolved == null || key.equals(resolved)) ? fallback : resolved;
	}

	public static double round3(double v) {
		return Math.round(v * 1000.0D) / 1000.0D;
	}

	public static double getScaledRadValue(double radiation) {
		if (radiation < 1000000.0D) {
			return radiation;
		} else if (radiation < 1000000000.0D) {
			return radiation * 0.000001D;
		} else {
			return radiation * 0.000000001D;
		}
	}

	public static String getRadSuffix(double radiation) {
		if (radiation < 1000000.0D) {
			return "";
		} else if (radiation < 1000000000.0D) {
			return resolveKeyOrDefault("desc.mil", "M");
		} else {
			return resolveKeyOrDefault("desc.bil", "B");
		}
	}

	public static double radToEx(double v) {
		return (v / 100.0D) / 0.8571429D;
	}

	public static double svToDy(double v) {
		return v / 6.0D;
	}

	private static float getHazardBaseLevel(HazardEntry entry) {
		try {
			if (hazardBaseLevelField == null) {
				hazardBaseLevelField = HazardEntry.class.getDeclaredField("baseLevel");
				hazardBaseLevelField.setAccessible(true);
			}
			return hazardBaseLevelField.getFloat(entry);
		} catch (Exception ignored) {
			return 0.0F;
		}
	}

	@SuppressWarnings("unchecked")
	private static List<HazardModifier> getHazardMods(HazardEntry entry) {
		try {
			if (hazardModsField == null) {
				hazardModsField = HazardEntry.class.getDeclaredField("mods");
				hazardModsField.setAccessible(true);
			}
			return (List<HazardModifier>) hazardModsField.get(entry);
		} catch (Exception ignored) {
			return null;
		}
	}

	private static String formatRadAmount(double value, String unit) {
		return round3(getScaledRadValue(value)) + getRadSuffix(value) + " " + unit;
	}

	public static void addClassifiedRadiationTooltip(ItemStack stack, EntityPlayer player, List<String> list) {
		if (stack == null || list == null) {
			return;
		}
		List<HazardEntry> hazards = HazardSystem.getHazardsFromStack(stack);
		if (hazards == null || hazards.isEmpty()) {
			return;
		}
		double total = 0.0D;
		double alpha = 0.0D;
		double beta = 0.0D;
		double x = 0.0D;
		double gamma = 0.0D;
		double neutrons = 0.0D;
		double activation = 0.0D;
		double radon = 0.0D;

		for (int i = 0; i < hazards.size(); i++) {
			HazardEntry hazard = hazards.get(i);
			if (hazard == null) {
				continue;
			}
			Object type = hazard.getType();
			if (type instanceof HazardTypeRadiation || type instanceof LCERad) {
				List<HazardModifier> mods = getHazardMods(hazard);
				float base = getHazardBaseLevel(hazard);
				double level = mods != null ? HazardModifier.evalAllModifiers(stack, player, base, mods) : base;
				total += level * stack.stackSize;
				if (type instanceof Alpha) {
					alpha += level;
				} else if (type instanceof Beta) {
					beta += level;
				} else if (type instanceof XRay) {
					x += level;
				} else if (type instanceof Gamma) {
					gamma += level;
				} else if (type instanceof Neutrons) {
					neutrons += level;
				} else if (type instanceof HazardTypeRadiation) {
					activation += level;
				} else if (type instanceof Radon) {
					radon += level;
				}
			}
		}

		if (total <= 0.0D) {
			return;
		}

		String unit = CursedConfig.bullshitUnits ? "expie" : "RAD";
		list.add(EnumChatFormatting.GREEN + "[" + resolveKeyOrDefault("trait.radioactive", "Radioactive") + "]");

		if (CursedConfig.bullshitUnits) {
			alpha = radToEx(alpha);
			beta = radToEx(beta);
			x = radToEx(x);
			gamma = radToEx(gamma);
			neutrons = radToEx(neutrons);
			activation = radToEx(activation);
			total = radToEx(total);
			radon = radToEx(radon);
		}

		if (alpha > 0.0D) {
			list.add(EnumChatFormatting.GREEN + " -::" + EnumChatFormatting.RED
					+ resolveKeyOrDefault("trait._hazarditem.radioactive.alpha", "Alpha rays:") + " " + formatRadAmount(alpha, unit));
		}
		if (beta > 0.0D) {
			list.add(EnumChatFormatting.GREEN + " -::" + EnumChatFormatting.AQUA
					+ resolveKeyOrDefault("trait._hazarditem.radioactive.beta", "Beta rays:") + " " + formatRadAmount(beta, unit));
		}
		if (x > 0.0D) {
			list.add(EnumChatFormatting.GREEN + " -::" + EnumChatFormatting.DARK_AQUA
					+ resolveKeyOrDefault("trait._hazarditem.radioactive.x", "X rays:") + " " + formatRadAmount(x, unit));
		}
		if (gamma > 0.0D) {
			list.add(EnumChatFormatting.GREEN + " -::" + EnumChatFormatting.DARK_GREEN
					+ resolveKeyOrDefault("trait._hazarditem.radioactive.gamma", "Gamma rays:") + " " + formatRadAmount(gamma, unit));
		}
		if (neutrons > 0.0D) {
			list.add(EnumChatFormatting.GREEN + " -::" + EnumChatFormatting.YELLOW
					+ resolveKeyOrDefault("trait._hazarditem.radioactive.neutrons", "Neutrons:") + " " + formatRadAmount(neutrons, unit));
		}
		if (activation > 0.0D) {
			list.add(EnumChatFormatting.GREEN + " -::" + EnumChatFormatting.DARK_GRAY
					+ resolveKeyOrDefault("trait._hazarditem.radioactive.activation", "Contamination:") + " " + formatRadAmount(activation, unit));
		}
		if (stack.stackSize > 1) {
			list.add(EnumChatFormatting.GREEN + " -::" + EnumChatFormatting.GOLD
					+ resolveKeyOrDefault("desc.stack", "Stack:") + " " + formatRadAmount(total, unit));
		}
		if (radon > 0.0D) {
			list.add(EnumChatFormatting.GREEN + " -::"
					+ resolveKeyOrDefault("trait._hazarditem.radioactive.radon", "Radon Gas:") + " " + formatRadAmount(radon, unit));
		}
	}

	private static String formatGeigerDouble(double raw, double display, int decimals) {
		double ar = Math.abs(raw);
		double lowThresh = decimals == 6 ? 1.0E-6D : (decimals == 2 ? 1.0E-2D : 1.0E-3D);
		if (ar >= 1.0E6D || (ar > 0.0D && ar < lowThresh)) {
			return String.format("%." + decimals + "e", display);
		}
		return String.format("%." + decimals + "f", display);
	}

	public static void printGeigerData(EntityPlayer player) {
		if (player == null || player.worldObj == null) {
			return;
		}
		double rawRadMod = ContaminationUtil.calculateRadiationMod(player);
		double eRad = HbmLivingProps.getRadiation(player);
		int px = MathHelper.floor_double(player.posX);
		int py = MathHelper.floor_double(player.posY);
		int pz = MathHelper.floor_double(player.posZ);
		double rads = ChunkRadiationManager.proxy.getRadiation(player.worldObj, px, py, pz);
		double env = HbmLivingProps.getRadBuf(player);
		double res = (1.0D - rawRadMod) * 100.0D;
		double resKoeff = HazmatRegistry.getResistance(player) * 100.0D;
		double rec = env * rawRadMod;

		double radsD = rads;
		double eRadD = eRad;
		double envD = env;
		double recD = rec;

		String unitRAD = CursedConfig.bullshitUnits ? "expie" : "RAD";
		String unitPS = CursedConfig.bullshitUnits ? "/stevejob" : "/s";
		String unit = unitRAD;

		if (CursedConfig.bullshitUnits) {
			radsD = BullshitUnits.pSToPSj(radToEx(radsD));
			eRadD = radToEx(eRadD);
			envD = BullshitUnits.pSToPSj(radToEx(envD));
			recD = BullshitUnits.pSToPSj(radToEx(recD));
		}

		String eRadS = formatGeigerDouble(eRad, eRadD, 3);
		String radsS = formatGeigerDouble(rads, radsD, 3);
		String envS = formatGeigerDouble(env, envD, 3);
		String recS = formatGeigerDouble(rec, recD, 3);
		String resS = formatGeigerDouble(res, res, 6);
		String resKoeffS = formatGeigerDouble(resKoeff, resKoeff, 2);

		String chunkPrefix = ContaminationUtil.getPreffixFromRad(rads);
		String envPrefix = ContaminationUtil.getPreffixFromRad(env);
		String recPrefix = ContaminationUtil.getPreffixFromRad(rec);
		String radPrefix;
		if (eRad < 200.0D) {
			radPrefix = "" + EnumChatFormatting.GREEN;
		} else if (eRad < 400.0D) {
			radPrefix = "" + EnumChatFormatting.YELLOW;
		} else if (eRad < 600.0D) {
			radPrefix = "" + EnumChatFormatting.GOLD;
		} else if (eRad < 800.0D) {
			radPrefix = "" + EnumChatFormatting.RED;
		} else if (eRad < 1000.0D) {
			radPrefix = "" + EnumChatFormatting.DARK_RED;
		} else {
			radPrefix = "" + EnumChatFormatting.DARK_GRAY;
		}
		String resPrefix = resKoeff > 0.0D ? ("" + EnumChatFormatting.GREEN) : ("" + EnumChatFormatting.WHITE);

		player.addChatMessage(
				new ChatComponentText("===== \u2622 ")
						.appendSibling(new ChatComponentTranslation("geiger.title"))
						.appendSibling(new ChatComponentText(" \u2622 ====="))
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD))
		);
		player.addChatMessage(
				new ChatComponentTranslation("geiger.chunkRad")
						.appendSibling(new ChatComponentText(" " + chunkPrefix + radsS + " " + unitRAD + unitPS))
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
		);
		player.addChatMessage(
				new ChatComponentTranslation("geiger.envRad")
						.appendSibling(new ChatComponentText(" " + envPrefix + envS + " " + unit + unitPS))
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
		);
		player.addChatMessage(
				(StatCollector.canTranslate("geiger.recievedRad")
						? new ChatComponentTranslation("geiger.recievedRad")
						: new ChatComponentText("Effective radiation exposure:"))
						.appendSibling(new ChatComponentText(" " + recPrefix + recS + " " + unit + unitPS))
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
		);
		player.addChatMessage(
				new ChatComponentTranslation("geiger.playerRad")
						.appendSibling(new ChatComponentText(" " + radPrefix + eRadS + " " + unit))
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
		);
		player.addChatMessage(
				new ChatComponentTranslation("geiger.playerRes")
						.appendSibling(new ChatComponentText(" " + resPrefix + resS + "% (" + resKoeffS + ")"))
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
		);
	}

	public static void onChunkRadiationIncrement(World world, int x, int y, int z, float amount) {
		RadGlassesItem.onChunkRadiationIncrement(world, x, y, z, amount);
	}

	public static void onDictFrameMakeObject(DictFrame frame, MaterialShapes shape, String[] mats, float hazMult) {
		if (frame == null || shape == null || mats == null || shape.prefixes == null) {
			return;
		}
		Map<String, Float> map = AddonOreDictHazards.dictMap.get(frame);
		if (map == null) {
			map = new HashMap<String, Float>();
			AddonOreDictHazards.dictMap.put(frame, map);
		}
		for (int i = 0; i < mats.length; i++) {
			String mat = mats[i];
			if (mat == null) {
				continue;
			}
			for (int j = 0; j < shape.prefixes.length; j++) {
				String prefix = shape.prefixes[j];
				if (prefix == null) {
					continue;
				}
				map.put(prefix + mat, Float.valueOf(hazMult));
				if (!AddonOreDictHazards.prefixToHazMultMap.containsKey(prefix)) {
					AddonOreDictHazards.prefixToHazMultMap.put(prefix, Float.valueOf(hazMult));
				}
			}
			AddonOreDictHazards.matList.put(mat, frame);
		}
	}

	public static void onEntityChemicalImpact(EntityChemical entity, MovingObjectPosition mop) {
		if (entity == null || mop == null || entity.worldObj == null || entity.worldObj.isRemote) {
			return;
		}
		if (entity.getType() == Fluids.CONCRETE && mop.typeOfHit == MovingObjectType.BLOCK && CursedBlocks.fluid_concrete != null) {
			int bx = MathHelper.floor_double(entity.posX);
			int by = MathHelper.floor_double(entity.posY);
			int bz = MathHelper.floor_double(entity.posZ);
			if (by >= 0 && by < entity.worldObj.getHeight() && entity.worldObj.blockExists(bx, by, bz)) {
				Block existing = entity.worldObj.getBlock(bx, by, bz);
				if (existing != null && existing.getMaterial().isReplaceable() && existing.isReplaceable(entity.worldObj, bx, by, bz)) {
					entity.worldObj.setBlock(bx, by, bz, CursedBlocks.fluid_concrete, 0, 3);
					entity.setDead();
				}
			}
		}
	}

	public static Entity instantiateCustomNukeMissile(TileEntityLaunchPadBase pad, int targetX, int targetZ, double launchOffset) {
		if (pad == null || pad.slots == null || pad.slots.length == 0) {
			return null;
		}
		ItemStack stack = pad.slots[0];
		if (stack == null || !(stack.getItem() instanceof CustomNukeMissileItem)) {
			return null;
		}
		NBTTagCompound tag = stack.getTagCompound();
		if (tag != null && tag.hasKey("Inventory")) {
			NBTTagCompound inv = tag.getCompoundTag("Inventory");
			float tnt = inv.getFloat("tnt");
			if (tnt > 0.0F) {
				float amat = inv.hasKey("amat") ? inv.getFloat("amat") : inv.getFloat("bale");
				return new CustomNukeMissileEntity(
						pad.getWorldObj(),
						pad.xCoord + 0.5F,
						pad.yCoord + (float) launchOffset,
						pad.zCoord + 0.5F,
						targetX,
						targetZ,
						tnt,
						inv.getFloat("nuke"),
						inv.getFloat("hydro"),
						amat,
						inv.getFloat("dirty"),
						inv.getFloat("schrab"),
						inv.getFloat("euph")
				);
			}
		}
		return null;
	}

	public static boolean isCustomNukeMissileSlot(TileEntityLaunchPadBase pad) {
		return pad != null && pad.slots != null && pad.slots.length > 0
				&& pad.slots[0] != null && pad.slots[0].getItem() instanceof CustomNukeMissileItem;
	}

	public static void onShimmerSledgeDestroyBlock(EntityPlayer player, World world, int x, int y, int z) {
		if (world != null && !world.isRemote && player instanceof EntityPlayerMP) {
			Block block = world.getBlock(x, y, z);
			if (block instanceof BlockControlPanel) {
				DigammaCrater.sendForceSchizoToClient((EntityPlayerMP) player);
			}
		}
	}

	public static void onGeigerUpdate(World world, Entity entity) {
		if (!(entity instanceof EntityLivingBase) || world == null || world.isRemote) {
			return;
		}
		double x = HbmLivingProps.getRadBuf((EntityLivingBase) entity);
		if (world.getTotalWorldTime() % 5L != 0L) {
			return;
		}
		if (x > 1.0E-5D) {
			List<Integer> list = new ArrayList<Integer>();
			float pitch = 1.0F;
			if (x < 1.0D) list.add(Integer.valueOf(0));
			if (x < 5.0D) list.add(Integer.valueOf(0));
			if (x < 10.0D) list.add(Integer.valueOf(1));
			if (x >= 10.0D && x < 40.0D) list.add(Integer.valueOf(2));
			if (x >= 20.0D && x < 60.0D) list.add(Integer.valueOf(3));
			if (x >= 40.0D && x < 90.0D) list.add(Integer.valueOf(4));
			if (x >= 70.0D && x < 130.0D) list.add(Integer.valueOf(5));
			if (x >= 100.0D && x <= 350.0D) list.add(Integer.valueOf(6));
			if (x >= 300.0D && x <= 800.0D) list.add(Integer.valueOf(7));
			if (x >= 700.0D && x <= 1600.0D) list.add(Integer.valueOf(8));
			if (x >= 1300.0D) list.add(Integer.valueOf(9));
			if (x > 50.0D) {
				pitch = Math.min(pitch + (float) ((x - 200.0D) / 35000.0D), 1.1F);
			}
			if (!list.isEmpty()) {
				int r = list.get(world.rand.nextInt(list.size())).intValue();
				if (r > 0) {
					world.playSoundAtEntity(entity, CursedSoundNames.GEIGER_SOUNDS[r - 1], 1.0F, pitch);
				}
			}
		} else if (world.rand.nextInt(100) == 0) {
			world.playSoundAtEntity(entity, CursedSoundNames.GEIGER1, 1.0F, 1.0F);
		}
	}

	public static MovingObjectPosition rayTraceDiscord(EntityPlayer player, double length, float interpolation) {
		if (player != null && player.worldObj != null && player.capabilities != null && player.capabilities.isCreativeMode) {
			Vec3 start = Library.getPosition(interpolation, player);
			Vec3 look = player.getLook(interpolation);
			Vec3 end = Vec3.createVectorHelper(
					start.xCoord + look.xCoord * 500.0D,
					start.yCoord + look.yCoord * 500.0D,
					start.zCoord + look.zCoord * 500.0D
			);
			return LeafiaUtil.leafiaRayTraceBlocks(player.worldObj, start, end, false, false, true);
		}
		return Library.rayTrace(player, length, interpolation);
	}

	public static void doLaserDetonate(World world, EntityPlayer player, boolean detonate) {
		if (world == null || player == null || world.isRemote) {
			return;
		}
		int distance = player.isSneaking() ? 512 : 128;
		Vec3 startPos = Library.getPosition(1.0F, player);
		Vec3 vecLook = player.getLook(1.0F);
		Vec3 vecRight = Vec3.createVectorHelper(
				-MathHelper.cos(player.rotationYawHead * 0.017453292F),
				0.0D,
				-MathHelper.sin(player.rotationYawHead * 0.017453292F)
		);
		Vec3 vecUp = Vec3.createVectorHelper(
				vecLook.yCoord * (-vecRight.zCoord) - vecLook.zCoord * (-vecRight.yCoord),
				vecLook.zCoord * (-vecRight.xCoord) - vecLook.xCoord * (-vecRight.zCoord),
				vecLook.xCoord * (-vecRight.yCoord) - vecLook.yCoord * (-vecRight.xCoord)
		);
		double sideOffset = distance < 200 ? 0.1D : 0.0D;
		Vec3 rayStart = Vec3.createVectorHelper(
				startPos.xCoord + vecLook.xCoord * 0.5D + vecRight.xCoord * sideOffset + vecUp.xCoord * -0.16D,
				startPos.yCoord + vecLook.yCoord * 0.5D + vecRight.yCoord * sideOffset + vecUp.yCoord * -0.16D,
				startPos.zCoord + vecLook.zCoord * 0.5D + vecRight.zCoord * sideOffset + vecUp.zCoord * -0.16D
		);
		Vec3 rayEnd = Vec3.createVectorHelper(
				startPos.xCoord + vecLook.xCoord * distance,
				startPos.yCoord + vecLook.yCoord * distance,
				startPos.zCoord + vecLook.zCoord * distance
		);

		MovingObjectPosition ray = LeafiaUtil.leafiaRayTraceBlocks(world, rayStart, rayEnd, false, false, true);
		if (ray != null && ray.typeOfHit == MovingObjectType.BLOCK) {
			int bx = ray.blockX;
			int by = ray.blockY;
			int bz = ray.blockZ;
			Vec3 beamDir = Vec3.createVectorHelper(
					(bx + 0.5D) - rayStart.xCoord,
					(by + 0.5D) - rayStart.yCoord,
					(bz + 0.5D) - rayStart.zCoord
			);
			CursedNet.wrapper.sendToAllAround(
					new LaserDetonatorPacket().set(rayStart, beamDir),
					new NetworkRegistry.TargetPoint(player.dimension, bx + 0.5D, by + 0.5D, bz + 0.5D, distance * 2.0D)
			);

			if (detonate) {
				Block targetBlock = world.getBlock(bx, by, bz);
				if (targetBlock instanceof IBomb) {
					IBomb.BombReturnCode code = ((IBomb) targetBlock).explode(world, bx, by, bz);
					if (GeneralConfig.enableExtendedLogging) {
						MainRegistry.logger.log(Level.INFO, "[DET] Tried to detonate block at " + bx + " / " + by + " / " + bz + " by " + player.getDisplayName() + "!");
					}
					world.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
					if (player instanceof EntityPlayerMP && code != null) {
						PacketDispatcher.wrapper.sendTo(
								new PlayerInformPacket(
										ChatBuilder.start("")
												.nextTranslation(code.getUnlocalizedMessage())
												.color(code.wasSuccessful() ? EnumChatFormatting.YELLOW : EnumChatFormatting.RED)
												.flush(),
										MainRegistry.proxy.ID_DETONATOR
								),
								(EntityPlayerMP) player
						);
					}
				} else {
					world.playSoundAtEntity(player, "hbm:item.techBoop", 1.0F, 1.0F);
					if (player instanceof EntityPlayerMP) {
						PacketDispatcher.wrapper.sendTo(
								new PlayerInformPacket(
										ChatBuilder.start("")
												.nextTranslation(IBomb.BombReturnCode.ERROR_NO_BOMB.getUnlocalizedMessage())
												.color(EnumChatFormatting.RED)
												.flush(),
										MainRegistry.proxy.ID_DETONATOR
								),
								(EntityPlayerMP) player
						);
					}
				}
			} else {
				world.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
			}
		} else {
			world.playSoundAtEntity(player, "hbm:item.techBoop", 1.0F, 1.0F);
			if (detonate && player instanceof EntityPlayerMP) {
				PacketDispatcher.wrapper.sendTo(
						new PlayerInformPacket(
								ChatBuilder.start("")
										.nextTranslation(IBomb.BombReturnCode.ERROR_NO_BOMB.getUnlocalizedMessage())
										.color(EnumChatFormatting.RED)
										.flush(),
								MainRegistry.proxy.ID_DETONATOR
						),
						(EntityPlayerMP) player
				);
			}
		}
	}

	@SuppressWarnings("rawtypes")
	public static boolean detectTurretFriendlyFire(TileEntityTurretBaseNT turret, Entity target) {
		if (turret == null || turret.getWorldObj() == null) {
			return false;
		}
		Vec3 pos = turret.getTurretPos();
		Vec3 ent = turret.getEntityPos(target);
		if (pos == null || ent == null) {
			return false;
		}
		World world = turret.getWorldObj();
		Vec3 start = Vec3.createVectorHelper(pos.xCoord, pos.yCoord, pos.zCoord);
		Vec3 end = Vec3.createVectorHelper(ent.xCoord, ent.yCoord, ent.zCoord);
		MovingObjectPosition blockHit = world.func_147447_a(
				Vec3.createVectorHelper(pos.xCoord, pos.yCoord, pos.zCoord),
				Vec3.createVectorHelper(ent.xCoord, ent.yCoord, ent.zCoord),
				false,
				true,
				false
		);
		Vec3 rayEnd = end;
		double bestDist = start.distanceTo(end);
		if (blockHit != null && blockHit.hitVec != null) {
			bestDist = start.distanceTo(blockHit.hitVec);
			rayEnd = blockHit.hitVec;
		}
		double minX = Math.min(start.xCoord, rayEnd.xCoord) - 1.0D;
		double minY = Math.min(start.yCoord, rayEnd.yCoord) - 1.0D;
		double minZ = Math.min(start.zCoord, rayEnd.zCoord) - 1.0D;
		double maxX = Math.max(start.xCoord, rayEnd.xCoord) + 1.0D;
		double maxY = Math.max(start.yCoord, rayEnd.yCoord) + 1.0D;
		double maxZ = Math.max(start.zCoord, rayEnd.zCoord) + 1.0D;
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
		List entities = world.getEntitiesWithinAABBExcludingEntity(target, box);
		Entity hitEntity = null;
		for (int i = 0; i < entities.size(); i++) {
			Object raw = entities.get(i);
			if (!(raw instanceof Entity)) {
				continue;
			}
			Entity candidate = (Entity) raw;
			if (!candidate.canBeCollidedWith() || candidate == target) {
				continue;
			}
			float border = candidate.getCollisionBorderSize();
			AxisAlignedBB aabb = candidate.boundingBox.expand(border, border, border);
			MovingObjectPosition intercept = aabb.calculateIntercept(start, rayEnd);
			if (aabb.isVecInside(start)) {
				if (bestDist >= 0.0D) {
					hitEntity = candidate;
					bestDist = 0.0D;
				}
			} else if (intercept != null && intercept.hitVec != null) {
				double dist = start.distanceTo(intercept.hitVec);
				if (dist < bestDist || bestDist == 0.0D) {
					hitEntity = candidate;
					bestDist = dist;
				}
			}
		}
		if (hitEntity != null) {
			return !turret.entityAcceptableTarget(hitEntity);
		}
		return false;
	}

	public static Consumer<EntityGrenadeUniversal> createNullGrenadeConsumer() {
		return new Consumer<EntityGrenadeUniversal>() {
			@Override
			public void accept(EntityGrenadeUniversal grenade) {
				explodeNullGrenade(grenade);
			}
		};
	}

	public static Consumer<EntityGrenadeUniversal> createSolGrenadeConsumer() {
		return new Consumer<EntityGrenadeUniversal>() {
			@Override
			public void accept(EntityGrenadeUniversal grenade) {
				explodeSolGrenade(grenade);
			}
		};
	}

	public static boolean isAmRifle(ItemStack stack) {
		return stack != null && Wave4CombatRegistrar.am_rifle != null && stack.getItem() == Wave4CombatRegistrar.am_rifle;
	}

	@SuppressWarnings("rawtypes")
	public static void explodeNullGrenade(EntityGrenadeUniversal grenade) {
		if (grenade == null || grenade.worldObj == null || grenade.worldObj.isRemote) {
			return;
		}
		World world = grenade.worldObj;
		int bx = MathHelper.floor_double(grenade.posX);
		int by = MathHelper.floor_double(grenade.posY);
		int bz = MathHelper.floor_double(grenade.posZ);
		for (int dx = -3; dx <= 3; dx++) {
			for (int dy = -3; dy <= 3; dy++) {
				for (int dz = -3; dz <= 3; dz++) {
					int ty = by + dy;
					if (ty >= 0 && ty < world.getHeight()) {
						world.setBlockToAir(bx + dx, ty, bz + dz);
					}
				}
			}
		}
		AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(bx - 3, by - 3, bz - 3, bx + 4, by + 4, bz + 4);
		List list = world.getEntitiesWithinAABBExcludingEntity(null, aabb);
		for (int i = 0; i < list.size(); i++) {
			Object obj = list.get(i);
			if (obj instanceof Entity) {
				SlopTE.tryKill((Entity) obj);
			}
		}
	}

	public static void explodeSolGrenade(EntityGrenadeUniversal grenade) {
		if (grenade == null || grenade.worldObj == null || grenade.worldObj.isRemote) {
			return;
		}
		World world = grenade.worldObj;
		world.playSoundEffect(grenade.posX, grenade.posY, grenade.posZ, "random.explode", 10.0F, world.rand.nextFloat() * 0.1F + 0.9F);
		EntityNukeExplosionMK3 entity = new EntityNukeExplosionMK3(world);
		entity.posX = grenade.posX;
		entity.posY = grenade.posY;
		entity.posZ = grenade.posZ;
		entity.destructionRange = 25;
		entity.speed = BombConfig.blastSpeed;
		entity.coefficient = 1.0F;
		entity.waste = false;
		entity.extType = 1;
		world.spawnEntityInWorld(entity);

		EntityCloudSolinium cloud = new EntityCloudSolinium(world, 25);
		cloud.posX = grenade.posX;
		cloud.posY = grenade.posY;
		cloud.posZ = grenade.posZ;
		world.spawnEntityInWorld(cloud);
	}
}
