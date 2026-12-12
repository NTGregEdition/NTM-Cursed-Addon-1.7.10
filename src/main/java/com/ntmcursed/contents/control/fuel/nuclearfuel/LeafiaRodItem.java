package com.ntmcursed.contents.control.fuel.nuclearfuel;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityBalefire;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.util.ArmorUtil;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.dev.items.itembase.AddonItemHazardBase;
import com.ntmcursed.hazards.ItemRads.MultiRadContainer;
import com.ntmcursed.hazards.types.radiation.Neutrons;
import com.ntmcursed.llib.LeafiaLib;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dynamic nuclear fuel rod supporting reactivity/emission spectra, piecewise heat functions,
 * decay heat, coolant transfer, meltdowns, and procedural 1.7.10 rendering.
 */
public class LeafiaRodItem extends AddonItemHazardBase {

	public enum ItemType {
		VOID,
		BILLET,
		BONEMEAL,
		DEPLETED
	}

	public enum Purity {
		RAW,      // no icon
		ISOTOPE,  // "I" icon
		FUEL,     // "F" icon
		SOURCE,   // "S" icon
		BREEDER,  // "B" icon
		UNSTABLE  // "X" icon
	}

	public static final Map<String, LeafiaRodItem> fromResourceMap = new LinkedHashMap<>();
	public static Item emptyRodItem = null;

	@SideOnly(Side.CLIENT)
	public static IIcon iconRodLeafia;
	@SideOnly(Side.CLIENT)
	public static IIcon iconOverlay;
	@SideOnly(Side.CLIENT)
	public static IIcon iconOverlayDraconic;

	public Item baseItem = null;
	public int baseMeta = 0;
	public ItemType baseItemType = ItemType.VOID;
	public boolean specialRod = false;
	public String specialRodIcon = null;
	public Purity purity = Purity.RAW;
	public String functionId = "null";
	public final String resourceId;
	public double life = 0;
	public double meltingPoint = 1538;
	public String label = "ERROR!";
	public Item newFuel = null;
	public double emission = 1;
	public double reactivity = 1;
	public boolean splitIntoFast = true;
	public boolean splitWithFast = false;
	public boolean splitWithAny = false;
	public int meltdownPriority = 0;

	public float detonateRadius = 5;
	@Deprecated
	public boolean detonateNuclear = false;
	public boolean detonateVisualsOnly = false;
	public String detonateConfiguration = "default";

	String decayProductBuffer = null;
	public Block corium = ModBlocks.corium_block;

	protected String[] graph = new String[0];
	protected String funcColor = "";
	double lastY = 0;
	public boolean lastDisableDecay = false;
	int meltdownFlash = 0;

	static final MultiRadContainer emptyRad = new MultiRadContainer(0, 0, 0, 0, 0);

	public static final HazardModifier GENERIC_ROD_RAD_MODIFIER = new HazardModifier() {
		@Override
		public float modify(ItemStack stack, EntityLivingBase entityLivingBase, float baseLevel) {
			double add = 0;
			if (baseLevel < 0) {
				baseLevel = 0;
			}
			if (stack != null) {
				NBTTagCompound nbt = stack.getTagCompound();
				if (nbt != null && nbt.hasKey("incoming")) {
					add = Math.pow(Math.max(0.0, nbt.getDouble("incoming")), 0.65) / 2.0;
				}
			}
			return (float) (baseLevel + add);
		}
	};

	public LeafiaRodItem(String s, double heatGenerated, double meltingPoint) {
		super("leafia_rod_" + s.replace("-", "").replace(" ", "").toLowerCase(), "leafia/rod_leafia");
		this.label = s;
		String normalized = s.replace("-", "").replace(" ", "").toLowerCase();
		this.functionId = normalized;
		this.resourceId = "leafia_rod_" + normalized;
		fromResourceMap.put(this.resourceId, this);

		String fnc = HeatFunction(null, false, 0, 0, 0, 0);
		if (!"0".equals(fnc)) {
			graph = LeafiaLib.drawGraph(45, 4, 0, 0, meltingPoint, 0, meltingPoint, (heat) -> {
				HeatFunction(null, false, heat, 0, 0, 0);
				return lastY;
			});
			for (int i = fnc.length() - 1; i >= 0; i--) {
				String sub = fnc.substring(i, Math.min(i + 2, fnc.length()));
				if (sub.startsWith("\u00a7")) {
					funcColor = sub;
					break;
				}
			}
		}

		this.setMaxStackSize(1);
		this.life = heatGenerated;
		this.meltingPoint = meltingPoint;

		if (emptyRodItem != null) {
			this.setContainerItem(emptyRodItem);
		}

		addRad(emptyRad);
		addModifier(Neutrons.class, GENERIC_ROD_RAD_MODIFIER);

		detonate(null, 0, 0, 0);
	}

	double lerp(double a, double b, double t) {
		return a + (b - a) * t;
	}

	public static ItemStack comparePriority(ItemStack a, ItemStack b) {
		boolean validA = a != null && a.getItem() instanceof LeafiaRodItem;
		if (b == null) {
			return validA ? a : null;
		}
		boolean validB = b.getItem() instanceof LeafiaRodItem;
		if (!validA && !validB) {
			return null;
		} else if (validA && !validB) {
			return a;
		} else if (!validA) {
			return b;
		}
		int myPriority = ((LeafiaRodItem) a.getItem()).meltdownPriority;
		if (((LeafiaRodItem) b.getItem()).meltdownPriority > myPriority) {
			return b;
		} else {
			return a;
		}
	}

	public LeafiaRodItem resetDetonate() {
		detonateRadius = 5;
		detonateNuclear = false;
		detonateVisualsOnly = false;
		detonateConfiguration = "default";
		return this;
	}

	public void nuke(World world, BlockPos pos) {
		nuke(world, pos.getX(), pos.getY(), pos.getZ());
	}

	public void nuke(World world, int bx, int by, int bz) {
		float x = bx + 0.5F;
		float y = by + 0.5F;
		float z = bz + 0.5F;
		if ("balefire".equals(functionId) || "blazingbalefire".equals(functionId)) {
			EntityNukeTorex.statFacBale(world, x, y, z, 180.0F);
			EntityBalefire bf = new EntityBalefire(world);
			bf.posX = x;
			bf.posY = y;
			bf.posZ = z;
			bf.destructionRange = 280;
			world.spawnEntityInWorld(bf);
		} else if ("dgomega".equals(functionId)) {
			List<?> entities = new ArrayList<Object>(world.loadedEntityList);
			for (Object obj : entities) {
				if (obj instanceof EntityLivingBase) {
					EntityLivingBase living = (EntityLivingBase) obj;
					Vec3 entityPos = Vec3.createVectorHelper(living.posX, living.posY, living.posZ);
					Vec3 myPos = Vec3.createVectorHelper(x, y, z);
					double distance = entityPos.distanceTo(myPos);
					double dg = HbmLivingProps.getDigamma(living);
					double dgLevel = Math.max(dg, Math.min(50.0 - distance / 20.0, 9.99999999));
					HbmLivingProps.setDigamma(living, (float) dgLevel);
					if (living instanceof EntityPlayer && dgLevel > dg && MainRegistry.achOmega12 != null) {
						((EntityPlayer) living).triggerAchievement(MainRegistry.achOmega12);
					}
				}
			}
			EntityNukeTorex.statFacStandard(world, x, y, z, 50.0F);
			world.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(world, 50, x, y, z));
		} else if ("sa326".equals(functionId)) {
			EntityNukeExplosionMK3 entity = EntityNukeExplosionMK3.statFacFleija(world, x, y, z, 50);
			if (!entity.isDead) {
				world.spawnEntityInWorld(entity);
				EntityCloudFleija cloud = new EntityCloudFleija(world, 50);
				cloud.posX = x;
				cloud.posY = y;
				cloud.posZ = z;
				world.spawnEntityInWorld(cloud);
			}
		} else {
			EntityNukeTorex.statFacStandard(world, x, y, z, 100.0F);
			world.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(world, 100, x, y, z));
		}
	}

	public float detonate(World world, BlockPos pos) {
		if (pos == null) {
			return detonate(world, 0, 0, 0);
		}
		return detonate(world, pos.getX(), pos.getY(), pos.getZ());
	}

	public float detonate(World world, int bx, int by, int bz) {
		boolean explode = (world != null);
		if ("flashgold".equals(functionId) || "flashlead".equals(functionId)) {
			meltdownPriority = 10;
			if (explode) {
				float x = bx + 0.5F;
				float y = by + 0.5F;
				float z = bz + 0.5F;
				detonateRadius *= 1.5F;
				EntityNukeTorex.statFacStandard(world, x, y, z, detonateRadius);
				if (!detonateVisualsOnly) {
					world.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(world, (int) detonateRadius, x, y, z));
				}
			}
		} else if ("balefire".equals(functionId) || "blazingbalefire".equals(functionId)) {
			meltdownPriority = 20;
			if (explode) {
				float x = bx + 0.5F;
				float y = by + 0.5F;
				float z = bz + 0.5F;
				detonateRadius *= 2.5F;
				EntityNukeTorex.statFacBale(world, x, y, z, detonateRadius);
				if (!detonateVisualsOnly) {
					EntityBalefire bf = new EntityBalefire(world);
					bf.posX = x;
					bf.posY = y;
					bf.posZ = z;
					bf.destructionRange = (int) detonateRadius;
					world.spawnEntityInWorld(bf);
				}
			}
		}
		if (explode && !detonateVisualsOnly) {
			ChunkRadiationManager.proxy.incrementRad(world, bx, by, bz, 1000.0F);
			if (!detonateNuclear) {
				world.createExplosion(null, bx, by, bz, detonateRadius * 1.5F, true);
				ExplosionNukeGeneric.waste(world, bx, by, bz, (int) detonateRadius * 2);
			}
		}
		return detonateRadius;
	}

	public String HeatFunction(ItemStack stack, boolean updateHeat, double x, double cool, double desiredTemp, double coolingRate) {
		return HeatFunction(stack, updateHeat, x, cool, desiredTemp, coolingRate, 0);
	}

	public String HeatFunction(ItemStack stack, boolean updateHeat, double x, double cool, double desiredTemp, double coolingRate, double minimumRequired) {
		return HeatFunction(stack, updateHeat, x, cool, desiredTemp, coolingRate, minimumRequired, 1);
	}

	public String HeatFunction(ItemStack stack, boolean updateHeat, double x, double cool, double desiredTemp, double coolingRate, double minimumRequired, double heatMultiplier) {
		NBTTagCompound data = null;
		String flux = EnumChatFormatting.RED + "0\u00b0C" + EnumChatFormatting.YELLOW;
		String temp = EnumChatFormatting.GOLD + "ERROR\u00b0C" + EnumChatFormatting.YELLOW;
		double heat = 0;
		if (stack != null) {
			data = stack.getTagCompound();
			if (data != null) {
				heat = data.getDouble("heat") - 20;
				flux = EnumChatFormatting.RED + String.format("%01.2f", data.getDouble("incoming")) + "\u00b0C" + EnumChatFormatting.YELLOW;
				temp = EnumChatFormatting.GOLD + "(" + String.format("%01.2f", data.getDouble("heat")) + "\u00b0C-20)" + EnumChatFormatting.YELLOW;
			}
		}
		boolean disableDecay = false;
		String n = "0";
		double y = 0;
		switch (functionId) {
			case "depleteduranium":
			case "depletedmox":
			case "depletednaturaluranium":
			case "depleteduranium233":
			case "depleteduranium235":
			case "depleteduranium238":
				y = 80 - 20;
				n = "80-20";
				disableDecay = true;
				break;
			case "depletedplutonium":
				y = 90 - 20;
				n = "90-20";
				disableDecay = true;
				break;
			case "depletedthorium":
				y = 60 - 20;
				n = "60-20";
				disableDecay = true;
				break;
			case "depletedschrabidium":
			case "depletedmesa326":
			case "depletedhesa326":
			case "depletedsa326":
			case "depletedsa327":
				y = 100 - 20;
				n = "100-20";
				disableDecay = true;
				break;

			case "confusium":
				y = Math.abs(Math.tan(x)) * 1000;
				n = "abs(tan(" + flux + "))\u00d71000 " + EnumChatFormatting.GRAY + "(??????)";
				break;
			case "catsmilium":
				disableDecay = true;
				// fall-through preserves upstream formula behavior
			case "meu235":
			case "nu":
				y = Math.pow(x * 8, 0.56) * 3;
				n = "(" + flux + "\u00d78)^0.56\u00d73 " + EnumChatFormatting.DARK_GREEN + "(FINE)";
				break;
			case "heu235":
			case "heu233":
				y = Math.pow(x * 8, 0.56) * 3 + Math.pow(Math.max(x - 2500, 0) / 1000, 3);
				n = "(" + flux + "\u00d78)^0.56\u00d73 " + EnumChatFormatting.DARK_GREEN + "(FINE)";
				break;
			case "mox":
				y = Math.pow(x * 8, 0.56) * 2;
				n = "(" + flux + "\u00d78)^0.56\u00d72 " + EnumChatFormatting.DARK_GREEN + "(FINE)";
				break;

			case "thmeu":
				y = Math.pow(x * 65, 0.35) * 3;
				n = "(" + flux + "\u00d764)^0.35\u00d73 " + EnumChatFormatting.DARK_AQUA + "(POOR)";
				break;

			case "lepu239":
			case "mepu239":
			case "npu":
			case "pu240":
				y = Math.pow(x * 8, 0.6) * 3;
				n = "(" + flux + "\u00d78)^0.6\u00d73 " + EnumChatFormatting.DARK_GREEN + "(FINE)";
				break;
			case "hepu239":
			case "hepu241":
				y = Math.pow(x * 8, 0.6) * 3 + Math.pow(Math.max(x - 2500, 0) / 800, 3);
				n = "(" + flux + "\u00d78)^0.6\u00d73 " + EnumChatFormatting.DARK_GREEN + "(FINE)";
				break;

			case "leam242":
			case "meam242":
			case "heam242":
				y = Math.pow(x * 8, 0.64) * 3;
				n = "(" + flux + "\u00d78)^0.64\u00d73 " + EnumChatFormatting.GOLD + "(RISKY)";
				break;
			case "heam241":
				y = Math.pow(x * 8, 0.64) * 3 + Math.pow(Math.max(x - 2500, 0) / 800, 3);
				n = "(" + flux + "\u00d78)^0.64\u00d73 " + EnumChatFormatting.GOLD + "(RISKY)";
				break;

			case "menp237":
			case "henp237":
				y = Math.pow(x * 8, 0.52) * 3;
				n = "(" + flux + "\u00d78)^0.52\u00d73 " + EnumChatFormatting.DARK_GREEN + "(FINE)";
				break;

			case "lesa326":
			case "mesa326":
			case "hesa326":
			case "sa326":
			case "sa327":
				y = Math.pow(x, 0.65) * 12 + Math.pow(Math.max(x - 2500, 0) / 1600, 3);
				n = "" + flux + "^0.65\u00d712 " + EnumChatFormatting.GOLD + "(RISKY)";
				break;

			case "ra226be":
				y = 300 / (1 + Math.pow(Math.E, -0.02 * x)) - 150;
				n = "300/(1+e^(-0.02\u00d7" + flux + "))-150 " + EnumChatFormatting.DARK_AQUA + "(POOR)";
				break;

			case "potentialinstantblowoutapplicator":
				y = Math.tan(Math.min(heat / 400, 0.5) * Math.PI) + x / 4;
				n = "tan(min(" + temp + "/400,0.5)*PI)\n + " + flux + "/4 " + EnumChatFormatting.DARK_RED + "(JUST NO)";
				break;

			case "balefire":
				y = 100 * Math.pow(x / 1000 - 2, 3) - 500 * Math.pow(x / 1000 - 2, 2) + x / 600 + 2800;
				n = "100((" + flux + "/1000-2)\u00b3)-500((" + flux + "/1000-2)\u00b2)+" + flux + "/600+2800 " + EnumChatFormatting.RED + "(DANGEROUS)";
				break;
			case "blazingbalefire":
				double z = x + 1000;
				y = 100 * Math.pow(z / 1000 - 2, 3) - 500 * Math.pow(z / 1000 - 2, 2) + z / 600 + 2800;
				n = "100((" + flux + "/1000-1)\u00b3)-500((" + flux + "/1000-1)\u00b2)+(" + flux + "+1000)/600+2800 " + EnumChatFormatting.RED + "(DANGEROUS)";
				break;

			case "po210":
			case "po210be":
				y = 700 + Math.pow(x * 2, 0.69);
				n = "700 + (" + flux + "\u00d72)^0.69 " + EnumChatFormatting.GOLD + "(RISKY)";
				break;
			case "au198":
				y = 1580 + Math.pow(x, 0.75) * 2.5;
				n = "1580 + " + flux + "^0.75 * 2.5 " + EnumChatFormatting.GOLD + "(RISKY)";
				break;
			case "pb209":
				y = 2300 + x * 0.4;
				n = "2300 + " + flux + "\u00d70.4 " + EnumChatFormatting.DARK_RED + "(DANGEROUS)";
				break;

			case "pu238":
			case "pu238be":
				y = 1330 + Math.pow(x * 2, 0.62);
				n = "1330 + (" + flux + "*2)^0.62 " + EnumChatFormatting.GOLD + "(RISKY)";
				break;

			case "leaus":
			case "heaus":
				y = Math.pow(x * 5, 0.65) * 2;
				n = "(" + flux + "\u00d75)^0.65\u00d72 " + EnumChatFormatting.DARK_GREEN + "(FINE)";
				break;

			case "debug":
				y = Math.max(heat, 0) + Math.sqrt(x);
				n = temp + "+20+\u221a" + flux + EnumChatFormatting.GRAY + " (DEBUG)";
				disableDecay = true;
				break;

			case "yhxxx":
				y = Math.pow(x, 0.75) * 8;
				n = "" + flux + "^0.75\u00d78 " + EnumChatFormatting.RED + "(DANGEROUS)";
				disableDecay = true;
				break;
			case "dgomega":
				y = Math.pow(1.01916169, x);
				n = "1.01916169^" + flux + " " + EnumChatFormatting.DARK_RED + "(JUST NO)";
				disableDecay = true;
				break;
			case "kys3000":
				y = Math.tan(x);
				n = "tan(" + flux + ") " + EnumChatFormatting.LIGHT_PURPLE + "(KYS)";
				break;

			case "shitfuckium":
				y = (double) ShitfuckiumData.evalute(x / 3200 * 0.6) * 3200 / ShitfuckiumData.height * 1.25;
				n = EnumChatFormatting.DARK_RED + "Indescribable";
				break;
		}
		lastY = y;
		if (updateHeat && stack != null) {
			double decay = 0;
			if (data == null) {
				data = new NBTTagCompound();
				stack.setTagCompound(data);
				data.setDouble("heat", 20);
				data.setDouble("depletion", 0);
				data.setBoolean("melting", false);
				data.setInteger("generosityTimer", 90);
				data.setInteger("spillage", 0);
				data.setDouble("decay", decay);
			}
			boolean meltdown = data.getBoolean("melting");
			data.setDouble("incoming", x);
			if (meltdown) {
				data.setInteger("spillage", data.getInteger("spillage") + 1);
			}
			if (data.getDouble("depletion") >= life && life > 0) {
				y = 0;
			}
			heat = data.getDouble("heat");
			decay = data.getDouble("decay");
			double heatX = Math.max(heat, 20);
			double heatMg = Math.pow(Math.abs((20 + y) - heat) + 1, 0.25) - 1;
			if (heatX > 20 + y) {
				heatMg = heatMg * -1;
			}
			if (Math.abs(heatMg) < 0.00001) {
				heatMg = 0;
			}
			if (!meltdown && (heatMg != 0 || x > 0)) {
				double curDepletion = data.getDouble("depletion") + Math.max(heatMg / 2 + Math.pow(x, 0.95) / 2000, 0);
				data.setDouble("depletion", curDepletion);
			}
			if (heatMg > 0) {
				heatMg *= heatMultiplier;
			}
			double decayBase = Math.min(heatMg / 2, x);
			if (decayBase > decay) {
				decay += (decayBase - decay) * 0.01;
			}
			if (disableDecay) {
				decay = 0;
			}
			decay *= 0.99992694932;
			data.setDouble("decay", decay);
			double fuckoff = 1 - Math.pow(Math.min(decay * 20 / 12, 1), 0.5);
			if (heatMg < 0) {
				heatMg *= fuckoff;
			}
			double newTemp = heat + heatMg + Math.max(decay - Math.max(heatMg, 0), 0);
			if (Double.isNaN(newTemp)) {
				newTemp = Double.MAX_VALUE;
			}
			double cooled = (Math.pow(Math.max(newTemp - desiredTemp, 0) + 1, Math.pow(coolingRate, 0.5) / 100) - 1) * cool;
			if (cooled < minimumRequired) {
				cooled = 0;
			}
			double newCooledTemp = Math.max(newTemp - cooled, -273.15);
			data.setDouble("cooled", cooled);
			if (Double.isNaN(newCooledTemp)) {
				newCooledTemp = Double.MAX_VALUE;
			}
			data.setDouble("heat", newCooledTemp);
			if (newCooledTemp >= 10_000_000) {
				data.setBoolean("nuke", true);
			}
			if (!meltdown && meltingPoint != 0) {
				int timer = data.getInteger("generosityTimer");
				int initial = timer;
				if (newCooledTemp >= meltingPoint) {
					if (newCooledTemp - heatX >= 0) {
						timer = timer - 1;
					} else {
						timer = Math.min(timer + 20, 90);
					}
					if (timer <= 0) {
						timer = 0;
						data.setBoolean("melting", true);
					}
				} else {
					timer = 90;
					data.setInteger("spillage", Math.max(data.getInteger("spillage") - 1, 0));
				}
				if (timer != initial) {
					data.setInteger("generosityTimer", timer);
				}
			}
			if (meltdown && newCooledTemp < meltingPoint) {
				data.setBoolean("melting", false);
				data.setInteger("spillage", 0);
			}
		}
		lastDisableDecay = disableDecay;
		return n;
	}

	@Override
	public boolean showDurabilityBar(ItemStack stack) {
		return getDurabilityForDisplay(stack) > 0;
	}

	@Override
	public double getDurabilityForDisplay(ItemStack stack) {
		if (stack == null || life <= 0) {
			return 0;
		}
		NBTTagCompound data = stack.getTagCompound();
		if (data != null) {
			return Math.min(data.getDouble("depletion") / life, 1.0);
		}
		return 0;
	}

	public double getFlux(ItemStack stack) {
		if (stack == null) {
			return 0;
		}
		if (stack.getItem() instanceof LeafiaRodItem) {
			LeafiaRodItem otherRod = (LeafiaRodItem) stack.getItem();
			double compat = 0.5;
			if (this.splitWithAny || otherRod.splitIntoFast == this.splitWithFast) {
				compat = 3;
			}
			compat = compat * otherRod.emission * this.reactivity;
			NBTTagCompound data = stack.getTagCompound();
			if (data != null) {
				return Math.max(data.getDouble("heat"), 20) * compat;
			}
		}
		return 0;
	}

	public double getFlux(ItemStack stack, boolean moderated) {
		if (stack == null) {
			return 0;
		}
		if (stack.getItem() instanceof LeafiaRodItem) {
			LeafiaRodItem otherRod = (LeafiaRodItem) stack.getItem();
			double compat = 0.5;
			if (this.splitWithAny || (moderated != this.splitWithFast)) {
				compat = 3;
			}
			compat = compat * otherRod.emission * this.reactivity;
			NBTTagCompound data = stack.getTagCompound();
			if (data != null) {
				return Math.max(data.getDouble("heat"), 20) * compat;
			}
		}
		return 0;
	}

	public ItemStack getDecayProduct(ItemStack stack) {
		if (stack == null) {
			return null;
		}
		NBTTagCompound data = stack.getTagCompound();
		if (data == null) {
			return null;
		}
		if (!data.getBoolean("melting")) {
			boolean isDepleted = (life > 0 && data.getDouble("depletion") >= life);
			if (isDepleted && newFuel != null) {
				NBTTagCompound newData = (NBTTagCompound) data.copy();
				newData.setDouble("depletion", 0);
				ItemStack newStack = new ItemStack(newFuel, 1, 0);
				newStack.setTagCompound(newData);
				return newStack;
			}
		}
		return null;
	}

	public boolean decay(ItemStack stack, ItemStack[] slots, int slot) {
		ItemStack next = getDecayProduct(stack);
		if (next != null) {
			slots[slot] = next;
			return true;
		}
		return false;
	}

	public boolean decay(ItemStack stack, IInventory inventory, int slot) {
		ItemStack next = getDecayProduct(stack);
		if (next != null) {
			inventory.setInventorySlotContents(slot, next);
			return true;
		}
		return false;
	}

	public String formatHeatMultiplier(double x) {
		boolean isDiv = false;
		if (x < 1) {
			isDiv = true;
			x = 1 / x;
		}
		x = Math.round(x * 1000) / 1000.0;
		String s = Double.toString(x);
		if (s.endsWith(".0")) {
			s = s.substring(0, s.length() - 2);
		}
		return (isDiv ? "/" : "\u00d7") + s;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		NBTTagCompound data = stack.getTagCompound();
		double heat = 20;
		double depletion = 0;
		double decay = 0;
		boolean meltdown = false;
		if (data != null) {
			heat = data.getDouble("heat");
			depletion = data.getDouble("depletion");
			meltdown = data.getBoolean("melting");
			decay = data.getDouble("decay");
		}
		if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
			list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("item.leafiarod.heatfunc_shift"));
			for (String s : graph) {
				list.add("  " + funcColor + s);
			}
		} else {
			if (this.baseItem != null) {
				list.add(EnumChatFormatting.DARK_GRAY + I18nUtil.resolveKey(this.baseItem.getUnlocalizedName() + ".name")
						+ ((life != 0) ? ("  " + EnumChatFormatting.DARK_GREEN + "[" + (int) Math.max(Math.ceil((1 - depletion / life) * 100), 0) + "%]") : ""));
			} else if (life != 0) {
				list.add(EnumChatFormatting.DARK_GREEN + "[" + (int) Math.max(Math.ceil((1 - depletion / life) * 100), 0) + "%]");
			}
			if (newFuel != null) {
				if (newFuel instanceof LeafiaRodItem) {
					list.add(EnumChatFormatting.DARK_GRAY + "  " + I18nUtil.resolveKey("item.leafiarod.decays", ((LeafiaRodItem) newFuel).label));
				} else {
					list.add(EnumChatFormatting.DARK_GRAY + "  " + I18nUtil.resolveKey("item.leafiarod.decays", I18nUtil.resolveKey(newFuel.getUnlocalizedName() + ".name")));
				}
			}
			if (life != 0) {
				if (!CursedConfig.bullshitUnits) {
					list.add(EnumChatFormatting.DARK_GREEN + "  " + I18nUtil.resolveKey("item.leafiarod.life", life + "\u00b0C"));
				} else {
					list.add(EnumChatFormatting.DARK_GREEN + "  " + I18nUtil.resolveKey("item.leafiarod.life", BullshitUnits.celsiusToG(life) + "grille"));
				}
			}
			String fnc = this.HeatFunction(stack, false, 0, 0, 0, 0);
			if (!"0".equals(fnc) && !lastDisableDecay) {
				if (!CursedConfig.bullshitUnits) {
					list.add(EnumChatFormatting.GOLD + "  " + I18nUtil.resolveKey("item.leafiarod.decayheat", "+" + String.format("%01.3f", decay * 20) + "\u00b0C/s"));
				} else {
					list.add(EnumChatFormatting.GOLD + "  " + I18nUtil.resolveKey("item.leafiarod.decayheat", "+" + String.format("%01.3f", BullshitUnits.pSToPSj(BullshitUnits.celsiusToG(decay * 20))) + "grille/stevejob"));
				}
			}
			if (emission != 1) {
				list.add(EnumChatFormatting.AQUA + "  " + I18nUtil.resolveKey("item.leafiarod.reac.out", formatHeatMultiplier(emission)));
			}
			if (reactivity != 1) {
				list.add(EnumChatFormatting.AQUA + "  " + I18nUtil.resolveKey("item.leafiarod.reac.in", formatHeatMultiplier(reactivity)));
			}
			if (splitWithAny) {
				list.add(EnumChatFormatting.AQUA + "  " + I18nUtil.resolveKey("item.leafiarod.pref.all"));
			} else if (splitWithFast) {
				list.add(EnumChatFormatting.LIGHT_PURPLE + "  " + I18nUtil.resolveKey("item.leafiarod.pref.fast"));
			}
			if (!splitIntoFast) {
				list.add(EnumChatFormatting.AQUA + "  " + I18nUtil.resolveKey("item.leafiarod.moderated"));
			}
			super.addInformation(stack, player, list, ext);
			list.add("");
			list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("item.leafiarod.heatfunc", fnc));
			if (!CursedConfig.bullshitUnits) {
				list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("item.leafiarod.temp", String.format("%01.1f", heat) + "\u00b0C"));
			} else {
				list.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("item.leafiarod.temp", String.format("%01.1f", BullshitUnits.celsiusToG(heat)) + "grille"));
			}
		}
		if (meltingPoint != 0) {
			if (!CursedConfig.bullshitUnits) {
				list.add(EnumChatFormatting.DARK_RED + I18nUtil.resolveKey("item.leafiarod.meltingpt", String.format("%01.1f", meltingPoint) + "\u00b0C"));
			} else {
				list.add(EnumChatFormatting.DARK_RED + I18nUtil.resolveKey("item.leafiarod.meltingpt", String.format("%01.1f", BullshitUnits.celsiusToG(meltingPoint)) + "grille"));
			}
			double percent = heat / meltingPoint;
			int barLength = 60;
			StringBuilder bar = new StringBuilder();
			boolean dark = false;
			double barPercent = (heat >= 0) ? percent : 1 - heat / -273.15;
			for (int i = 0; i < barLength; i++) {
				if ((i >= Math.floor(barLength * barPercent)) && !dark) {
					dark = true;
					bar.append((heat >= 0) ? EnumChatFormatting.DARK_GRAY : EnumChatFormatting.WHITE);
				}
				bar.append("|");
			}
			int status = 0;
			if (heat > 300) status = 1;
			if (percent > 0.65) status = 2;
			if (heat < 0) status = -1;
			if (meltdown) status = 3;
			if ("dgomega".equals(functionId)) {
				switch (status) {
					case 0:
						list.add(EnumChatFormatting.RED + "[" + bar + EnumChatFormatting.RED + "]");
						list.add(EnumChatFormatting.RED + "  " + I18nUtil.resolveKey("item.leafiarod.status.1dg"));
						break;
					case 1:
						list.add(EnumChatFormatting.DARK_RED + "[" + bar + EnumChatFormatting.DARK_RED + "]");
						list.add(EnumChatFormatting.DARK_RED + "  " + I18nUtil.resolveKey("item.leafiarod.status.2dg"));
						break;
					case 2:
						list.add(EnumChatFormatting.GRAY + "[" + bar + EnumChatFormatting.GRAY + "]");
						list.add(EnumChatFormatting.GRAY + "  " + I18nUtil.resolveKey("item.leafiarod.status.3dg"));
						break;
					case 3:
						list.add(EnumChatFormatting.GRAY + "[" + bar + EnumChatFormatting.GRAY + "]");
						meltdownFlash = Math.floorMod(meltdownFlash + 1, 20);
						list.add((meltdownFlash >= 11) ? "" : EnumChatFormatting.GRAY + "  " + I18nUtil.resolveKey("item.leafiarod.status.4dg"));
						break;
					case -1:
						list.add(EnumChatFormatting.DARK_GREEN + "[" + EnumChatFormatting.DARK_GRAY + bar + EnumChatFormatting.DARK_GREEN + "]");
						list.add(EnumChatFormatting.GREEN + "  " + I18nUtil.resolveKey("item.leafiarod.status.0dg"));
						break;
				}
			} else {
				switch (status) {
					case 0:
						list.add(EnumChatFormatting.LIGHT_PURPLE + "[" + bar + EnumChatFormatting.LIGHT_PURPLE + "]");
						list.add(EnumChatFormatting.LIGHT_PURPLE + "  " + I18nUtil.resolveKey("item.leafiarod.status.1"));
						break;
					case 1:
						list.add(EnumChatFormatting.GREEN + "[" + bar + EnumChatFormatting.GREEN + "]");
						list.add(EnumChatFormatting.GREEN + "  " + I18nUtil.resolveKey("item.leafiarod.status.2"));
						break;
					case 2:
						list.add(EnumChatFormatting.RED + "[" + bar + EnumChatFormatting.RED + "]");
						list.add(EnumChatFormatting.RED + "  " + I18nUtil.resolveKey("item.leafiarod.status.3"));
						break;
					case 3:
						list.add(EnumChatFormatting.DARK_RED + "[" + bar + EnumChatFormatting.DARK_RED + "]");
						meltdownFlash = Math.floorMod(meltdownFlash + 1, 20);
						list.add((meltdownFlash >= 11) ? "" : EnumChatFormatting.DARK_RED + "  " + I18nUtil.resolveKey("item.leafiarod.status.4"));
						break;
					case -1:
						list.add(EnumChatFormatting.DARK_AQUA + "[" + EnumChatFormatting.DARK_GRAY + bar + EnumChatFormatting.DARK_AQUA + "]");
						list.add(EnumChatFormatting.AQUA + "  " + I18nUtil.resolveKey("item.leafiarod.status.0"));
						break;
				}
			}
		}
	}

	@Override
	public void onUpdate(ItemStack stack, World worldIn, Entity entity, int itemSlot, boolean isSelected) {
		super.onUpdate(stack, worldIn, entity, itemSlot, isSelected);
		this.HeatFunction(stack, true, 0, 0, 0, 0);

		NBTTagCompound data = stack.getTagCompound();
		if (data != null) {
			double heat = data.getDouble("heat");
			boolean reacher = false;
			if (entity instanceof EntityPlayer && !GeneralConfig.enable528 && heat < 900) {
				reacher = Library.checkForHeld((EntityPlayer) entity, ModItems.reacher);
			}
			if (heat >= 1500) {
				entity.attackEntityFrom(DamageSource.onFire, 6);
			}
			if (heat >= 3200) {
				entity.attackEntityFrom(DamageSource.onFire, 9);
			}
			if (heat >= 80 && !reacher && (!(entity instanceof EntityPlayer) || !ArmorUtil.checkForAsbestos((EntityPlayer) entity))) {
				entity.setFire(2 + (int) Math.floor(heat / 100));
			}
		}

		ItemStack nextItem = this.getDecayProduct(stack);
		if (nextItem != null && entity instanceof EntityPlayer) {
			EntityPlayer player = (EntityPlayer) entity;
			if (itemSlot >= 0 && itemSlot < player.inventory.mainInventory.length && player.inventory.getStackInSlot(itemSlot) == stack) {
				player.inventory.setInventorySlotContents(itemSlot, nextItem);
			}
		}
	}

	public int getRGBDurabilityForDisplay(ItemStack stack) {
		double green = 255;
		if (stack != null && life > 0) {
			NBTTagCompound data = stack.getTagCompound();
			if (data != null) {
				green = Math.pow(MathHelper.clamp_double(1 - data.getDouble("depletion") / life, 0, 1), 1.25) * 155 + 100;
			}
		}
		return ((int) green) << 8;
	}

	public LeafiaRodItem overrideLabel(String label) {
		this.label = label;
		return this;
	}

	public LeafiaRodItem setAppearance(Item baseItem, ItemType baseItemType, Purity purity) {
		return setAppearance(baseItem, 0, baseItemType, purity);
	}

	public LeafiaRodItem setAppearance(Item baseItem, int baseMeta, ItemType baseItemType, Purity purity) {
		this.baseItem = baseItem;
		this.baseMeta = baseMeta;
		this.baseItemType = baseItemType;
		this.purity = purity;
		return this;
	}

	public LeafiaRodItem setBaseItem(Item baseItem) { this.baseItem = baseItem; return this; }
	public LeafiaRodItem setEmission(double emission) { this.emission = emission; return this; }
	public LeafiaRodItem setReactivity(double reactivity) { this.reactivity = reactivity; return this; }

	public LeafiaRodItem setSpecialRodModel() {
		this.specialRod = true;
		if ("balefire".equals(functionId)) {
			this.specialRodIcon = CursedAddon.MODID + ":leafia/textured_rods/rod_balefire";
		} else if ("blazingbalefire".equals(functionId)) {
			this.specialRodIcon = CursedAddon.MODID + ":leafia/textured_rods/rod_balefire_blazing";
		} else if ("dgomega".equals(functionId)) {
			this.specialRodIcon = CursedAddon.MODID + ":leafia/textured_rods/rod_dg_omega";
		} else if ("catsmilium".equals(functionId)) {
			this.specialRodIcon = CursedAddon.MODID + ":catsmile";
		} else if ("confusium".equals(functionId)) {
			this.specialRodIcon = CursedAddon.MODID + ":confused";
		} else {
			this.specialRodIcon = CursedAddon.MODID + ":leafia/rod_leafia";
		}
		return this;
	}

	public LeafiaRodItem setSpecialRodModel(String iconName) {
		this.specialRod = true;
		this.specialRodIcon = iconName;
		return this;
	}

	public LeafiaRodItem setModerated() { this.splitIntoFast = false; return this; }
	public LeafiaRodItem setDecayProduct(String funcName) { decayProductBuffer = funcName; return this; }
	public LeafiaRodItem preferFast() { this.splitWithFast = true; return this; }
	public LeafiaRodItem preferAny() { this.splitWithAny = true; return this; }
	public LeafiaRodItem setCorium(Block block) { this.corium = block; return this; }

	@Override
	public AddonItemHazardBase addRad(MultiRadContainer container) {
		container = container.multiply(0.5);
		if (container.neutrons == 0) {
			container.neutrons = -1;
		}
		return super.addRad(container);
	}

	public static void confirmDecayProducts() {
		for (LeafiaRodItem item : fromResourceMap.values()) {
			if (item.decayProductBuffer != null) {
				item.newFuel = fromResourceMap.get("leafia_rod_" + item.decayProductBuffer);
			}
		}
	}

	@Override
	public int getItemStackLimit(ItemStack stack) {
		return 1;
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		return I18nUtil.resolveKey("item.leafiarod", label);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		iconRodLeafia = reg.registerIcon(CursedAddon.MODID + ":leafia/rod_leafia");
		iconOverlay = reg.registerIcon(CursedAddon.MODID + ":leafia/rod_leafia_overlay");
		iconOverlayDraconic = reg.registerIcon(CursedAddon.MODID + ":leafia/rod_leafia_overlay_draconic");
		if (specialRodIcon != null) {
			this.itemIcon = reg.registerIcon(specialRodIcon);
		} else {
			this.itemIcon = iconRodLeafia;
		}
	}

	public static class EmptyLeafiaRod extends AddonItemBase {

		public EmptyLeafiaRod() {
			super("leafia_rod", "leafia/rod_leafia_empty");
			LeafiaRodItem.emptyRodItem = this;
		}

		@Override
		public String getItemStackDisplayName(ItemStack stack) {
			return I18nUtil.resolveKey("item.leafiarodempty");
		}

		@Override
		@SideOnly(Side.CLIENT)
		@SuppressWarnings({"rawtypes", "unchecked"})
		public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
			super.addInformation(stack, player, list, ext);
			list.add(EnumChatFormatting.DARK_GRAY + I18nUtil.resolveKey("info.leafiarod.empty"));
		}
	}
}
