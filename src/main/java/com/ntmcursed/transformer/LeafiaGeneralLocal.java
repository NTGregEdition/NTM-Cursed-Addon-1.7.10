package com.ntmcursed.transformer;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.llib.math.SIPfx;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@SideOnly(Side.CLIENT)
public class LeafiaGeneralLocal {
	public static final ResourceLocation acidRain = new ResourceLocation(CursedAddon.MODID, "textures/acidicrain.png");

	public interface AcidRainParticleSpawner {
		void spawn(World world, double x, double y, double z, float scale);
	}

	/**
	 * Hook populated when HasAcidicRain biome interface & ParticleCloudSmall are ported in Wave 2.
	 */
	public static Predicate<BiomeGenBase> acidicRainPredicate = null;
	public static AcidRainParticleSpawner acidRainParticleSpawner = null;

	/**
	 * Flag toggled by client easter-egg handler when ported.
	 */
	public static boolean actuallySeenEasterEgg = false;

	public static void injectDebugInfoLeft(List<String> list) {
		int index = -1;
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i) != null && list.get(i).isEmpty()) {
				index = i;
				break;
			}
		}
		if (index >= 0) {
			list.add(index, "LCE packet network: " + SIPfx.format("%01.2f", RecordablePacket.previousByteUsageSec, true).toLowerCase() + "bytes/sec");
			list.add(index + 1, "(" + SIPfx.format("%01.2f", RecordablePacket.previousByteUsageMin, true).toLowerCase() + "bytes/min, " + SIPfx.format("%01.2f", RecordablePacket.previousByteUsage, true).toLowerCase() + "bytes/tick)");
		}
	}

	public static boolean acidRainParticles(Entity entity, BiomeGenBase biome, Block block, int downX, int downY, int downZ, double rx, double rz, AxisAlignedBB bb) {
		double maxY = bb != null ? bb.maxY : (block != null ? block.getBlockBoundsMaxY() : 1.0D);
		double x = (double) downX + rx;
		double y = (double) ((float) downY + 0.1F) + maxY;
		double z = (double) downZ + rz;
		World world = entity.worldObj;
		if (acidicRainPredicate != null && acidicRainPredicate.test(biome)) {
			if (world.rand.nextInt(10) == 0) {
				int rand = world.rand.nextInt(2) + 1;
				for (int i = 0; i < rand; i++) {
					if (acidRainParticleSpawner != null) {
						acidRainParticleSpawner.spawn(world, x, y, z, 0.25f);
					} else {
						world.spawnParticle("smoke", x, y, z, 0.0D, 0.0D, 0.0D);
					}
				}
			}
			if (world.rand.nextInt(900) == 0) {
				world.playSound(downX + 0.5D, downY + 0.5D, downZ + 0.5D, "random.fizz", 0.1F, world.rand.nextFloat() * 0.2F + 0.6F, false);
			}
			return false;
		}
		return true;
	}

	static final Map<String, String> splash = new HashMap<>();
	static {
		// https://www.ibm.com/docs/en/wamt?topic=binaries-jvm-command-line-properties-options
		splash.put("en", "I know where you live, %s.");
		splash.put("es", "S\u00e9 d\u00f3nde vives, %s.");
		splash.put("ja", "\u304a\u524d\u306e\u4f4f\u51e6\u306f\u77e5\u3063\u3066\u3044\u308b\u3001%s\u3002");
		splash.put("ru", "\u042f \u0437\u043d\u0430\u044e, \u0433\u0434\u0435 \u0442\u044b \u0436\u0438\u0432\u0451\u0448\u044c, %s.");
		splash.put("zh", "\u6211\u77e5\u9053\u4f60\u7684\u4f4f\u5904\uff0c%s\u3002");
	}

	public static void injectWackySplashes(List<String> splashes) {
		splashes.add("Floppenheimer!");
		splashes.add("i should dip my balls in sulfuric acid");
		splashes.add("All answers are popbob!");
		splashes.add("None may enter The Orb!");
		splashes.add("Wacarb was here");
		splashes.add("SpongeBoy me Bob I am overdosing on keramine agagagagaga");
		String lang = System.getProperty("user.language");
		String spl = splash.get(lang);
		if (spl == null) {
			spl = splash.get("en");
		}
		splashes.add(EnumChatFormatting.RED + spl.replace("%s", System.getProperty("user.name", "Player")));
		splashes.add("Nice toes, now hand them over.");
		splashes.add("I smell burnt toast!");
		splashes.add("There are bugs under your skin!");
		splashes.add("Fentanyl!");
		splashes.add("Don't do drugs!"); // for legal reasons :)
		splashes.add("Imagine being scared by splash texts!");
		splashes.add("Redditors aren't people!");
		splashes.add("Can someone tell me what corrosive fumes the people on Reddit are huffing so I can avoid those more effectively?");
		splashes.add("This addon sends string characters in just 5 bits!");
		splashes.add("Core game community nowadays is really toxic!");
		splashes.add("OWO MEOW, MEOWMEOWMEOW, OWOOWOOWOOWO, MEOWMEOWMEOW, MEOWMEOWMEOW, MEOW MEOW MEOW MEOWMEOWMEOWM");
		if (actuallySeenEasterEgg) {
			splashes.clear();
		}
		splashes.add("Remove 1.7.10");
	}
}
