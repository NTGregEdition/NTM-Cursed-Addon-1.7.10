package com.ntmcursed.init;

import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.main.CraftingManager;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.bomb.TileEntityLaunchPadBase;
import com.hbm.util.CompatExternal;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.bomb.missile.AirburstLogic;
import com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItem;
import com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItem.CustomNukeMissileInventory;
import com.ntmcursed.contents.bomb.missile.customnuke.container.CustomNukeMissileContainer;
import com.ntmcursed.contents.bomb.missile.customnuke.entity.CustomNukeMissileEntity;
import com.ntmcursed.contents.gear.ILockonWeapon;
import com.ntmcursed.contents.gear.ILockonWeapon.GetLockonRequestPacket;
import com.ntmcursed.contents.gear.ILockonWeapon.GetLockonResponsePacket;
import com.ntmcursed.contents.gear.combat.guns.GunInit;
import com.ntmcursed.contents.gear.combat.guns.am_rifle.AMRifleBeam;
import com.ntmcursed.contents.gear.combat.shields.AddonShieldCraftingRecipe;
import com.ntmcursed.contents.gear.combat.shields.AddonShieldItem;
import com.ntmcursed.database.AirbustMissiles;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.overwrite_contents.packets.LaserDetonatorPacket;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.oredict.RecipeSorter;

import java.util.UUID;

/**
 * Registrar for Wave 4A: Custom Nuke Missile, Airburst logic, Shields, AM Rifle, and related packets.
 */
public final class Wave4CombatRegistrar {
	public interface ClientGuiBridge {
		Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z);
	}

	public static ClientGuiBridge clientGuiBridge;

	public static final int guiIdCustomNukeMissile = 367;

	// Reserved entity IDs: 30..39
	public static final int ENTITY_ID_CUSTOM_NUKE_MISSILE = 30;
	public static final int ENTITY_ID_AM_BEAM = 31;

	// Reserved packet IDs on CursedNet.wrapper: 36..41
	public static final int PACKET_ID_LASER_DETONATOR = 36;
	public static final int PACKET_ID_GET_LOCKON_REQ = 37;
	public static final int PACKET_ID_GET_LOCKON_RES = 38;

	public static ToolMaterial tmMysticite;
	public static ToolMaterial tmFissite;
	public static ToolMaterial tmPu238;

	public static Item missile_customnuke;
	public static Item am_rifle;
	public static Item steel_shield;
	public static Item titanium_shield;
	public static Item elec_shield;
	public static Item pu238_shield;
	public static Item fissite_shield;
	public static Item mysticite_shield;

	private static boolean preInited = false;
	private static boolean inited = false;
	private static boolean postInited = false;
	private static boolean assemblerListenerRegistered = false;
	private static boolean craftingRegistered = false;
	private static boolean handlersRegistered = false;

	private Wave4CombatRegistrar() {
	}

	public static void preInit() {
		if (preInited) {
			return;
		}
		preInited = true;

		tmMysticite = EnumHelper.addToolMaterial(CursedAddon.MODID + ":MYSTICITE", 5, 0, 15.0F, 5.0F, 20);
		tmFissite = EnumHelper.addToolMaterial(CursedAddon.MODID + ":FISSITE", 3, 2500, 8.0F, 3.0F, 10);
		tmPu238 = EnumHelper.addToolMaterial(CursedAddon.MODID + ":PU238", 3, 300, 6.0F, 2.0F, 5);

		missile_customnuke = new CustomNukeMissileItem("missile_customnuke");
		GameRegistry.registerItem(missile_customnuke, "missile_customnuke");

		GunInit.init();
		am_rifle = GunInit.am_rifle;
		GameRegistry.registerItem(am_rifle, "gun_leafia_amrifle");

		steel_shield = registerShield(new AddonShieldItem(OreDictManager.STEEL.ingot(), MainRegistry.tMatSteel, "steel_shield", "shields/mysticite_shield"), "steel_shield");
		titanium_shield = registerShield(new AddonShieldItem(OreDictManager.TI.ingot(), MainRegistry.tMatTitan, "titanium_shield", "shields/mysticite_shield"), "titanium_shield");
		elec_shield = registerShield(new AddonShieldItem(OreDictManager.POLYMER.ingot(), 450, "elec_shield", "shields/mysticite_shield"), "elec_shield");
		pu238_shield = registerShield(new AddonShieldItem(OreDictManager.PU238.ingot(), tmPu238, "pu238_shield", "shields/mysticite_shield"), "pu238_shield");
		fissite_shield = registerShield(new AddonShieldItem(CursedOreDict.FSALLOY.ingot(), tmFissite, "fissite_shield", "shields/mysticite_shield"), "fissite_shield");
		mysticite_shield = registerShield(new AddonShieldItem(CursedOreDict.MYSTICITE.ingot(), tmMysticite, "mysticite_shield", "shields/mysticite_shield"), "mysticite_shield");

		EntityRegistry.registerModEntity(CustomNukeMissileEntity.class, "entity_missile_customnuke", ENTITY_ID_CUSTOM_NUKE_MISSILE, CursedAddon.instance, 1000, 1, true);
		EntityRegistry.registerModEntity(AMRifleBeam.class, "entity_am_beam", ENTITY_ID_AM_BEAM, CursedAddon.instance, 1000, 1, true);

		CursedNet.wrapper.registerMessage(LaserDetonatorPacket.Handler.class, LaserDetonatorPacket.class, PACKET_ID_LASER_DETONATOR, Side.CLIENT);
		CursedNet.wrapper.registerMessage(GetLockonRequestPacket.Handler.class, GetLockonRequestPacket.class, PACKET_ID_GET_LOCKON_REQ, Side.CLIENT);
		CursedNet.wrapper.registerMessage(GetLockonResponsePacket.Handler.class, GetLockonResponsePacket.class, PACKET_ID_GET_LOCKON_RES, Side.SERVER);

		registerEventHandlers();
	}

	private static Item registerShield(Item item, String name) {
		GameRegistry.registerItem(item, name);
		return item;
	}

	public static void init() {
		if (!inited) {
			inited = true;
			if (CursedItems.ingot_fissite != null) {
				tmFissite.setRepairItem(new ItemStack(CursedItems.ingot_fissite));
			}
			tmPu238.setRepairItem(new ItemStack(ModItems.ingot_pu238));

			AirbustMissiles.init();
			GunInit.initMods();
			TileEntityLaunchPadBase.missiles.put(new ComparableStack(missile_customnuke), CustomNukeMissileEntity.class);

			registerCraftingRecipes();
			registerAssemblerListener();
		}
	}

	public static void postInit() {
		if (!postInited) {
			postInited = true;
			AirbustMissiles.init();
			GunInit.initMods();
		}
		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		Wave4CombatClient.initClient();
	}

	public static Object provideServerGui(int id, EntityPlayer player, World world, int x, int y, int z) {
		if (id == guiIdCustomNukeMissile && player != null) {
			ItemStack held = player.getHeldItem();
			if (held != null && held.getItem() instanceof CustomNukeMissileItem) {
				return new CustomNukeMissileContainer(player.inventory, new CustomNukeMissileInventory(player, held));
			}
		}
		return null;
	}

	public static Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
		return clientGuiBridge != null ? clientGuiBridge.provideClientGui(id, player, world, x, y, z) : null;
	}

	private static void registerAssemblerListener() {
		if (!assemblerListenerRegistered) {
			assemblerListenerRegistered = true;
			CompatExternal.registerRecipeRegisterListener(new IRecipeRegisterListener() {
				@Override
				public void onRecipeLoad(String className) {
					if ("AssemblyMachineRecipes".equals(className)) {
						applyAssemblerRecipes();
					}
				}
			});
		}
		if (AssemblyMachineRecipes.INSTANCE != null && !AssemblyMachineRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			applyAssemblerRecipes();
		}
	}

	private static void applyAssemblerRecipes() {
		AssemblyMachineRecipes instance = AssemblyMachineRecipes.INSTANCE;
		if (instance == null || missile_customnuke == null) {
			return;
		}
		String key = "ass.leafia.customnukemissile";
		if (instance.recipeNameMap != null && instance.recipeNameMap.containsKey(key)) {
			return;
		}
		instance.register(
				new GenericRecipe(key)
						.setup(100, 100L)
						.outputItems(new ItemStack(missile_customnuke))
						.inputItems(
								new ComparableStack(ModItems.missile_assembly),
								new ComparableStack(ModItems.circuit, 8, EnumCircuitType.CONTROLLER_ADVANCED.ordinal()),
								new OreDictStack(OreDictManager.KEY_GRAY, 4)
						)
		);
	}

	@SuppressWarnings("unchecked")
	private static void registerCraftingRecipes() {
		if (craftingRegistered) {
			return;
		}
		craftingRegistered = true;

		RecipeSorter.register(
				CursedAddon.MODID + ":shield_and_rifle",
				AddonShieldCraftingRecipe.class,
				RecipeSorter.Category.SHAPED,
				"after:minecraft:shaped"
		);
		net.minecraft.item.crafting.CraftingManager.getInstance().getRecipeList().add(new AddonShieldCraftingRecipe());

		CraftingManager.addRecipeAuto(new ItemStack(steel_shield, 1), "IAI", "III", " I ", 'I', OreDictManager.STEEL.ingot(), 'A', OreDictManager.IRON.ingot());
		CraftingManager.addRecipeAuto(new ItemStack(titanium_shield, 1), "IAI", "III", " I ", 'I', OreDictManager.TI.ingot(), 'A', OreDictManager.IRON.ingot());
		CraftingManager.addRecipeAuto(new ItemStack(elec_shield, 1), "IAI", "IAI", "IAI", 'I', OreDictManager.POLYMER.ingot(), 'A', "paneGlassColorless");
		CraftingManager.addRecipeAuto(new ItemStack(pu238_shield, 1), "IXI", "PIP", " P ", 'I', ModItems.plate_polymer, 'P', OreDictManager.POLYMER.ingot(), 'X', OreDictManager.PU238.ingot());
		CraftingManager.addRecipeAuto(new ItemStack(fissite_shield, 1), "IAI", "III", " I ", 'I', OreDictManager.ANY_HARDPLASTIC.ingot(), 'A', CursedOreDict.FSALLOY.ingot());
	}

	private static void registerEventHandlers() {
		if (handlersRegistered) {
			return;
		}
		handlersRegistered = true;

		LeafiaServerListener.Unsorted.SHIELD_HANDLERS.add(new LeafiaServerListener.Unsorted.ShieldImpactHandler() {
			@Override
			public boolean handleImpact(EntityPlayer player, ItemStack held, Entity cause, float amount) {
				if (held != null && held.getItem() instanceof AddonShieldItem) {
					return ((AddonShieldItem) held.getItem()).handleImpact(player, held, cause, amount);
				}
				return false;
			}
		});

		MinecraftForge.EVENT_BUS.register(new CombatEventHandler());
		FMLCommonHandler.instance().bus().register(new CombatTickHandler());
	}

	private static boolean isFacingAttacker(EntityPlayer player, Entity attacker) {
		Vec3 look = player.getLook(1.0F);
		double dx = player.posX - attacker.posX;
		double dz = player.posZ - attacker.posZ;
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len < 1.0E-6D) {
			return false;
		}
		return (dx / len) * look.xCoord + (dz / len) * look.zCoord < 0.0D;
	}

	public static final class CombatEventHandler {
		@SubscribeEvent(priority = EventPriority.HIGH)
		public void onLivingHurt(LivingHurtEvent evt) {
			if (evt.isCanceled() || evt.ammount <= 0.0F || !(evt.entityLiving instanceof EntityPlayer)) {
				return;
			}
			EntityPlayer player = (EntityPlayer) evt.entityLiving;
			if (player.worldObj.isRemote || !player.isBlocking() || evt.source == null || evt.source.isUnblockable()) {
				return;
			}
			ItemStack held = player.getHeldItem();
			if (held == null || !(held.getItem() instanceof AddonShieldItem)) {
				return;
			}
			Entity attacker = evt.source.getSourceOfDamage() != null ? evt.source.getSourceOfDamage() : evt.source.getEntity();
			if (attacker == null || !isFacingAttacker(player, attacker)) {
				return;
			}

			float blockedDamage = evt.ammount;
			evt.ammount = 0.0F;
			evt.setCanceled(true);

			if (held.getMaxDamage() > 0 && blockedDamage >= 3.0F) {
				held.damageItem(1 + MathHelper.floor_float(blockedDamage), player);
				if (held.stackSize <= 0) {
					player.destroyCurrentEquippedItem();
				}
			}
			player.worldObj.playSoundAtEntity(player, "random.anvil_land", 0.5F, 0.8F + player.getRNG().nextFloat() * 0.4F);

			if (evt.source.getSourceOfDamage() == evt.source.getEntity() && attacker instanceof EntityLivingBase) {
				((EntityLivingBase) attacker).knockBack(player, 0.5F, player.posX - attacker.posX, player.posZ - attacker.posZ);
			}
		}

		@SubscribeEvent
		public void onEntityJoinWorld(EntityJoinWorldEvent evt) {
			if (evt.world == null || evt.world.isRemote || !(evt.entity instanceof CustomNukeMissileEntity)) {
				return;
			}
			CustomNukeMissileEntity missile = (CustomNukeMissileEntity) evt.entity;
			if (missile.payloadInitialized) {
				return;
			}
			int bx = MathHelper.floor_double(missile.posX);
			int by = MathHelper.floor_double(missile.posY);
			int bz = MathHelper.floor_double(missile.posZ);
			for (int dy = 0; dy >= -4; dy--) {
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						int ty = by + dy;
						if (ty < 0 || ty > 255) {
							continue;
						}
						TileEntity te = evt.world.getTileEntity(bx + dx, ty, bz + dz);
						if (te instanceof TileEntityLaunchPadBase) {
							TileEntityLaunchPadBase pad = (TileEntityLaunchPadBase) te;
							if (pad.slots != null && pad.slots.length > 0) {
								ItemStack stack = pad.slots[0];
								if (stack != null && stack.getItem() instanceof CustomNukeMissileItem) {
									NBTTagCompound tag = stack.getTagCompound();
									if (tag != null && tag.hasKey("Inventory")) {
										NBTTagCompound inv = tag.getCompoundTag("Inventory");
										float tnt = inv.getFloat("tnt");
										if (tnt > 0.0F) {
											missile.setPayload(
													tnt,
													inv.getFloat("nuke"),
													inv.getFloat("hydro"),
													inv.getFloat("amat"),
													inv.getFloat("dirty"),
													inv.getFloat("schrab"),
													inv.getFloat("euph")
											);
											return;
										}
									}
									missile.payloadInitialized = true;
									return;
								}
							}
						}
					}
				}
			}
			missile.payloadInitialized = true;
		}
	}

	public static final class CombatTickHandler {
		@SubscribeEvent
		public void onWorldTick(TickEvent.WorldTickEvent evt) {
			if (evt.phase == TickEvent.Phase.END && evt.world != null && !evt.world.isRemote) {
				AirburstLogic.tickWorldAirbursts(evt.world);
			}
		}

		@SubscribeEvent
		public void onPlayerLogout(PlayerLoggedOutEvent evt) {
			if (evt.player != null) {
				UUID id = evt.player.getUniqueID();
				AddonShieldItem.chargePrepare.remove(id);
				AddonShieldItem.chargeCooldown.remove(id);
				AddonShieldItem.chargeCooldownUntil.remove(id);
				ILockonWeapon.GetLockonResponsePacket.lockons.remove(id);
			}
		}
	}
}
