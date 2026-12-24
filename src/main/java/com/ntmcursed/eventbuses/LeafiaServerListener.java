package com.ntmcursed.eventbuses;

import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.logic.EntityNukeExplosionMK3.ATEntry;
import com.hbm.hazard.HazardSystem;
import com.hbm.saveddata.TomSaveData;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket;
import com.ntmcursed.eventbuses.interfaces.INotifyEventListener;
import com.ntmcursed.hazards.types.HazardTypeSharpEdges;
import com.ntmcursed.init.LeafiaDamageSource;
import com.ntmcursed.interfaces.bombs.IMixinTomSaveData;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.misc.StructuralIntegrityHandler;
import com.ntmcursed.passive.LeafiaPassiveServer;
import com.ntmcursed.net.CursedSoundNames;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class LeafiaServerListener {

	public static void register() {
		Tom tom = new Tom();
		HandlerServer handler = new HandlerServer();
		Unsorted unsorted = new Unsorted();
		SharpEdges sharp = new SharpEdges();

		FMLCommonHandler.instance().bus().register(tom);
		FMLCommonHandler.instance().bus().register(handler);
		MinecraftForge.EVENT_BUS.register(handler);
		MinecraftForge.EVENT_BUS.register(unsorted);
		MinecraftForge.EVENT_BUS.register(sharp);
	}

	public static class Tom {
		public static Function<TomSaveData, Float> seismicGetter = null;
		public static BiConsumer<TomSaveData, Float> seismicSetter = null;
		private static final Map<Integer, Float> FALLBACK_SEISMIC = new ConcurrentHashMap<>();

		public static float getSeismic(World world) {
			if (world == null) return 0.0F;
			if (seismicGetter != null) {
				return seismicGetter.apply(TomSaveData.forWorld(world));
			}
			TomSaveData data = TomSaveData.forWorld(world);
			if (data instanceof IMixinTomSaveData) {
				return ((IMixinTomSaveData) data).leafia$getSeismic();
			}
			Float val = FALLBACK_SEISMIC.get(world.provider.dimensionId);
			return val == null ? 0.0F : val;
		}

		public static void setSeismic(World world, float value) {
			if (world == null) return;
			if (seismicSetter != null) {
				seismicSetter.accept(TomSaveData.forWorld(world), value);
			} else {
				TomSaveData data = TomSaveData.forWorld(world);
				if (data instanceof IMixinTomSaveData) {
					((IMixinTomSaveData) data).leafia$setSeismic(value);
				} else {
					FALLBACK_SEISMIC.put(world.provider.dimensionId, value);
				}
			}
		}

		@SubscribeEvent
		public void worldTick(TickEvent.WorldTickEvent event) {
			if (event.world == null || event.world.isRemote || event.phase != TickEvent.Phase.START) {
				return;
			}
			float settle = 1.0F / 9600000.0F; // 400 days to end shaking
			TomSaveData data = TomSaveData.forWorld(event.world);
			boolean backedByData = seismicSetter != null || data instanceof IMixinTomSaveData;
			if (data.fire > 0) {
				setSeismic(event.world, 1.0F);
				if (backedByData) data.markDirty();
			} else {
				float cur = getSeismic(event.world);
				if (cur > 0.0F) {
					setSeismic(event.world, Math.max(0.0F, cur - settle));
					if (backedByData) data.markDirty();
				}
			}
		}
	}

	public static class HandlerServer {
		public static Supplier<Item> advisorItem = null;
		public static final List<Consumer<EntityPlayerMP>> LOGIN_HOOKS = new ArrayList<>();
		public static final List<Consumer<EntityItem>> ITEM_PICKUP_HOOKS = new ArrayList<>();
		public static final List<Consumer<World>> WORLD_CLEANUP_HOOKS = new ArrayList<>();
		public static final List<Consumer<LivingDeathEvent>> DEATH_HOOKS = new ArrayList<>();

		@SubscribeEvent
		public void onPlayerLogin(PlayerLoggedInEvent evt) {
			if (evt.player instanceof EntityPlayerMP) {
				EntityPlayerMP player = (EntityPlayerMP) evt.player;
				if (advisorItem != null && advisorItem.get() != null) {
					if (!player.getEntityData().hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
						player.getEntityData().setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
					}
					NBTTagCompound tag = player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
					if (!tag.hasKey("receivedAdvisor") || !tag.getBoolean("receivedAdvisor")) {
						tag.setBoolean("receivedAdvisor", true);
						player.inventory.addItemStackToInventory(new ItemStack(advisorItem.get()));
						player.inventoryContainer.detectAndSendChanges();
					}
				}
				for (Consumer<EntityPlayerMP> hook : LOGIN_HOOKS) {
					hook.accept(player);
				}
				LeafiaPassiveServer.syncWorldGlobalToPlayer(player, false);
			}
		}

		@SubscribeEvent
		public void onPlayerChangedDimension(PlayerChangedDimensionEvent evt) {
			if (evt.player instanceof EntityPlayerMP) {
				LeafiaPassiveServer.syncWorldGlobalToPlayer(
					(EntityPlayerMP) evt.player,
					LeafiaPassiveServer.wasDimensionSeismicActive(evt.fromDim)
				);
			}
		}

		@SubscribeEvent
		public void onEntityDied(LivingDeathEvent evt) {
			for (Consumer<LivingDeathEvent> hook : DEATH_HOOKS) {
				hook.accept(evt);
			}
		}

		@SubscribeEvent
		public void onEntityItemPickup(EntityItemPickupEvent evt) {
			if (evt.item != null) {
				for (Consumer<EntityItem> hook : ITEM_PICKUP_HOOKS) {
					hook.accept(evt.item);
				}
			}
		}

		@SubscribeEvent
		public void worldTick(TickEvent.WorldTickEvent evt) {
			if (evt.world != null && !evt.world.isRemote && evt.phase == TickEvent.Phase.START) {
				if (evt.world.getTotalWorldTime() % 100 == 97) {
					for (Consumer<World> hook : WORLD_CLEANUP_HOOKS) {
						hook.accept(evt.world);
					}
				}
			}
		}
	}

	public static class Unsorted {
		public interface ShieldImpactHandler {
			boolean handleImpact(EntityPlayer player, ItemStack held, Entity cause, float amount);
		}

		public static int digammaRainCounter = 0;
		public static Predicate<BiomeGenBase> isAcidicRainBiome = null;
		public static Predicate<BiomeGenBase> isDigammaBiome = null;
		public static Predicate<EntityLivingBase> isDigammaNullEntity = null;
		public static final List<BiConsumer<World, BlockEvent.PlaceEvent>> BLOCK_PLACE_HOOKS = new ArrayList<>();
		public static Supplier<Potion> skinDamagePotion = null;
		public static ToIntFunction<EntityLivingBase> skinDamageGetter = null;
		public static BiConsumer<EntityLivingBase, Integer> skinHurter = null;
		public static final List<ShieldImpactHandler> SHIELD_HANDLERS = new ArrayList<>();
		public static final Map<INotifyEventListener, Long> notifyEventListeners = new ConcurrentHashMap<>();

		public static void registerNotifyListener(INotifyEventListener listener) {
			if (listener == null) return;
			if (listener instanceof TileEntity && ((TileEntity) listener).isInvalid()) return;
			notifyEventListeners.put(listener, Long.valueOf(System.currentTimeMillis()));
		}

		public static void dispatchNotifyListeners(World world, int x, int y, int z, Block neighborBlock) {
			if (notifyEventListeners.isEmpty()) return;
			List<INotifyEventListener> snapshot = new ArrayList<INotifyEventListener>(notifyEventListeners.keySet());
			for (int i = 0; i < snapshot.size(); i++) {
				INotifyEventListener listener = snapshot.get(i);
				if (listener == null) {
					continue;
				}
				if (listener instanceof TileEntity && ((TileEntity) listener).isInvalid()) {
					notifyEventListeners.remove(listener);
					continue;
				}
				listener.onNeighborChange(world, x, y, z, neighborBlock);
			}
		}

		public static void expireNotifyListeners() {
			if (!notifyEventListeners.isEmpty()) {
				long cutoff = System.currentTimeMillis() - 60_000L;
				List<INotifyEventListener> listeners = new ArrayList<INotifyEventListener>(notifyEventListeners.keySet());
				for (int i = 0; i < listeners.size(); i++) {
					INotifyEventListener listener = listeners.get(i);
					Long timestamp = notifyEventListeners.get(listener);
					if (timestamp == null || timestamp.longValue() < cutoff) {
						notifyEventListeners.remove(listener);
						continue;
					}
					if (listener instanceof TileEntity && ((TileEntity) listener).isInvalid()) {
						notifyEventListeners.remove(listener);
					}
				}
			}
			if (!INotifyEventListener.LISTENERS.isEmpty()) {
				List<WeakReference<INotifyEventListener>> stale = null;
				for (WeakReference<INotifyEventListener> ref : INotifyEventListener.LISTENERS) {
					INotifyEventListener listener = ref.get();
					if (listener == null || (listener instanceof TileEntity && ((TileEntity) listener).isInvalid())) {
						if (stale == null) stale = new ArrayList<WeakReference<INotifyEventListener>>();
						stale.add(ref);
					}
				}
				if (stale != null) {
					synchronized (INotifyEventListener.LISTENERS) {
						INotifyEventListener.LISTENERS.removeAll(stale);
					}
				}
			}
		}

		public void handleRains(EntityLivingBase entity) {
			World world = entity.worldObj;
			if (world == null || world.isRemote) return;
			int ix = MathHelper.floor_double(entity.posX + 0.5D);
			int iy = MathHelper.floor_double(entity.posY + entity.height - 0.1D);
			int iz = MathHelper.floor_double(entity.posZ + 0.5D);
			if (!world.blockExists(ix, Math.max(0, Math.min(255, iy)), iz)) return;
			BiomeGenBase biome = world.getBiomeGenForCoords(ix, iz);
			if (isAcidicRainBiome != null && isAcidicRainBiome.test(biome)) {
				if (world.isRaining() && world.canBlockSeeTheSky(ix, iy, iz) && world.getPrecipitationHeight(ix, iz) <= iy) {
					boolean active = false;
					PotionEffect effect = entity.getActivePotionEffect(Potion.poison);
					if (effect != null && effect.getDuration() > 5) {
						active = true;
					}
					if (!active) {
						entity.addPotionEffect(new PotionEffect(Potion.poison.id, 35, 1, false));
					}
					ContaminationUtil.contaminate(entity, HazardType.RADIATION, ContaminationType.CREATIVE, 0.5F);
				}
			} else if (isDigammaBiome != null && isDigammaBiome.test(biome)) {
				if (world.canBlockSeeTheSky(ix, iy, iz)
					&& digammaRainCounter == 0
					&& (isDigammaNullEntity == null || !isDigammaNullEntity.test(entity))) {
					ContaminationUtil.contaminate(entity, HazardType.DIGAMMA, ContaminationType.CREATIVE, 0.01F + world.rand.nextFloat() * 0.02F);
				}
			}
		}

		@SubscribeEvent
		public void onLivingUpdate(LivingUpdateEvent evt) {
			if (evt.entityLiving != null) {
				handleRains(evt.entityLiving);
			}
		}

		@SubscribeEvent
		public void onBlockPlaced(BlockEvent.PlaceEvent evt) {
			if (!evt.isCanceled() && evt.world != null && !evt.world.isRemote && Tom.getSeismic(evt.world) > 0.0F) {
				final World world = evt.world;
				final int x = evt.x;
				final int y = evt.y;
				final int z = evt.z;
				LeafiaPassiveServer.queueFunction(new Runnable() {
					@Override
					public void run() {
						StructuralIntegrityHandler.handleBlock(world, x, y, z);
					}
				});
			}
			for (BiConsumer<World, BlockEvent.PlaceEvent> hook : BLOCK_PLACE_HOOKS) {
				hook.accept(evt.world, evt);
			}
		}

		@SubscribeEvent
		public void worldInit(WorldEvent.Load evt) {
			if (evt.world == null || evt.world.isRemote) return;
			int dim = evt.world.provider.dimensionId;
			List<ATEntry> entries = new ArrayList<>(EntityNukeExplosionMK3.at.keySet());
			for (ATEntry entry : entries) {
				if (entry.dim == dim) {
					EntityNukeExplosionMK3.at.remove(entry);
				}
			}
		}

		@SubscribeEvent
		public void worldUnload(WorldEvent.Unload evt) {
			if (evt.world == null || evt.world.isRemote) return;
			LeafiaPassiveServer.clearDimensionSyncState(evt.world.provider.dimensionId);
		}

		@SubscribeEvent(priority = EventPriority.LOWEST)
		public void onEntityHurt(LivingHurtEvent evt) {
			if (evt.isCanceled() || evt.ammount <= 0.0F) return;
			DamageSource src = evt.source;
			EntityLivingBase entity = evt.entityLiving;
			if (src == null || entity == null || entity.worldObj == null || entity.worldObj.isRemote) return;
			Random rng = entity.getRNG();
			if (src.isFireDamage()) {
				int skinDmg = 0;
				if (skinDamageGetter != null) {
					skinDmg = skinDamageGetter.applyAsInt(entity);
				} else if (skinDamagePotion != null && skinDamagePotion.get() != null) {
					PotionEffect eff = entity.getActivePotionEffect(skinDamagePotion.get());
					if (eff != null) skinDmg = eff.getAmplifier() + 1;
				}
				if (rng.nextInt(Math.max(1, 5 + 5 * skinDmg)) == 0) {
					if (skinHurter != null) {
						skinHurter.accept(entity, 3);
					} else if (skinDamagePotion != null && skinDamagePotion.get() != null) {
						entity.addPotionEffect(new PotionEffect(skinDamagePotion.get().id, 20 * 60, Math.min(3, skinDmg), false));
					}
				}
			}
		}

		public boolean isBlocking(EntityLivingBase a, Entity b) {
			Vec3 look = a.getLook(1.0F);
			double dx = a.posX - b.posX;
			double dz = a.posZ - b.posZ;
			double len = Math.sqrt(dx * dx + dz * dz);
			if (len < 1.0E-6D) return false;
			dx /= len;
			dz /= len;
			return dx * look.xCoord + dz * look.zCoord < 0.0D;
		}

		@SubscribeEvent
		public void onEntityHit(LivingAttackEvent evt) {
			if (evt.isCanceled()) return;
			EntityLivingBase entity = evt.entityLiving;
			if (entity == null || entity.worldObj == null || entity.worldObj.isRemote) return;
			Entity cause = evt.source != null ? evt.source.getSourceOfDamage() : null;
			if (entity instanceof EntityPlayer && cause != null && !SHIELD_HANDLERS.isEmpty()) {
				EntityPlayer player = (EntityPlayer) entity;
				if (player.isBlocking() && isBlocking(entity, cause)) {
					ItemStack held = player.getHeldItem();
					if (held != null) {
						boolean cancel = false;
						for (ShieldImpactHandler handler : SHIELD_HANDLERS) {
							if (handler.handleImpact(player, held, cause, evt.ammount)) {
								cancel = true;
								break;
							}
						}
						if (cancel) {
							evt.setCanceled(true);
							player.worldObj.playSoundAtEntity(player, "random.anvil_land", 0.5F, 1.2F);
						}
					}
				}
			}
		}
	}

	public static class SharpEdges {
		public static final LeafiaMap<Entity, Float> damageCache = new LeafiaMap<>();

		public static void pruneDeadCache() {
			if (damageCache.isEmpty()) return;
			List<Entity> keys = new ArrayList<Entity>(damageCache.keySet());
			for (int i = 0; i < keys.size(); i++) {
				Entity e = keys.get(i);
				if (e == null || e.isDead || e.worldObj == null) {
					damageCache.remove(e);
				}
			}
		}

		@SubscribeEvent(priority = EventPriority.LOWEST)
		public void onEntityHurt(LivingHurtEvent evt) {
			if (evt.isCanceled() || evt.ammount <= 0.0F) return;
			if (evt.entity == null || evt.entity.worldObj == null || evt.entity.worldObj.isRemote || evt.source == null) return;
			DamageSource src = evt.source;
			if (!src.equals(LeafiaDamageSource.pointed)) {
				damageCache.put(evt.entity, evt.ammount);
				// Forge 1.7.10 lacks LivingKnockBackEvent; EntityLivingBase.attackEntityFrom invokes knockBack
				// whenever DamageSource.getEntity() != null, so trigger sharp-inventory cuts here safely after blocking.
				if (src.equals(DamageSource.fall) || src.getEntity() != null) {
					sharpDamageEntity(evt.entity, evt.ammount, getItems(evt.entity));
				}
			}
		}

		@SubscribeEvent
		public void onEntityHit(LivingAttackEvent evt) {
			if (evt.isCanceled() || evt.ammount <= 0.0F) return;
			if (evt.entity == null || evt.entity.worldObj == null || evt.entity.worldObj.isRemote || evt.source == null) return;
			if (evt.source.equals(LeafiaDamageSource.pointed)) return;
			Entity attacker = evt.source.getSourceOfDamage();
			if (attacker instanceof EntityLivingBase) {
				ItemStack held = ((EntityLivingBase) attacker).getHeldItem();
				if (held != null) {
					sharpDamageEntity(evt.entity, evt.ammount, Collections.singletonList(held));
				}
			}
		}

		@SubscribeEvent
		public void onItemPickup(EntityItemPickupEvent evt) {
			if (evt.isCanceled()) return;
			if (evt.entity == null || evt.entity.worldObj == null || evt.entity.worldObj.isRemote || evt.item == null) return;
			ItemStack stack = evt.item.getEntityItem();
			if (stack != null) {
				sharpDamageEntity(evt.entity, 1.0F, Collections.singletonList(stack));
			}
		}

		/** Hook for entity knockback callers/tests in 1.7.10 (Forge 1.7.10 has no LivingKnockBackEvent). */
		public static void onEntityKnockback(Entity entity, float strength) {
			if (entity != null && entity.worldObj != null && !entity.worldObj.isRemote && strength > 0.0F && damageCache.containsKey(entity)) {
				Float damage = damageCache.get(entity);
				if (damage != null && damage.floatValue() > 0.0F) {
					new SharpEdges().sharpDamageEntity(entity, damage.floatValue(), getItemsStatic(entity));
				}
			}
		}

		private static List<ItemStack> getItemsStatic(Entity entity) {
			List<ItemStack> stacks = new ArrayList<>();
			if (entity instanceof EntityPlayer) {
				InventoryPlayer inventory = ((EntityPlayer) entity).inventory;
				for (int i = 0; i < inventory.getSizeInventory(); i++) {
					ItemStack stack = inventory.getStackInSlot(i);
					if (stack != null) stacks.add(stack);
				}
			} else {
				ItemStack[] active = entity.getLastActiveItems();
				if (active != null) {
					for (ItemStack stack : active) {
						if (stack != null) stacks.add(stack);
					}
				}
			}
			return stacks;
		}

		List<ItemStack> getItems(Entity entity) {
			return getItemsStatic(entity);
		}

		public void sharpDamageEntity(final Entity entity, float baseDamage, List<ItemStack> stacks) {
			if (entity == null || stacks == null || stacks.isEmpty()) return;
			float modifier = 0.0F;
			float max = 0.0F;
			for (ItemStack stack : stacks) {
				if (stack != null && stack.stackSize > 0) {
					float level = HazardSystem.getHazardLevelFromStack(stack, HazardTypeSharpEdges.INSTANCE);
					if (level > 0.0F) {
						modifier += (level / 100.0F) * stack.stackSize;
						max = Math.max(max, level / 100.0F);
					}
				}
			}
			final float additionalDamage = baseDamage * (modifier * (1.0F - HazardTypeSharpEdges.sharpStackNerf) + max * HazardTypeSharpEdges.sharpStackNerf);
			if (additionalDamage > 0.0F) {
				LeafiaPassiveServer.queueFunction(new Runnable() {
					@Override
					public void run() {
						if (entity.worldObj == null || entity.isDead) return;
						entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, "hbm:weapon.bodysplat", 0.25F, entity.worldObj.rand.nextFloat() * 0.2F + 0.9F);
						entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, CursedSoundNames.POINTED, 0.25F, entity.worldObj.rand.nextFloat() * 0.2F + 0.9F);
						LeafiaParticlePacket.Sweat particle = new LeafiaParticlePacket.Sweat(entity, Blocks.redstone_block, entity.worldObj.rand.nextInt(4) + 2);
						particle.emit(
							Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ),
							Vec3.createVectorHelper(0.0D, 0.0D, 0.0D),
							entity.worldObj.provider.dimensionId
						);
						entity.hurtResistantTime = 0;
						entity.attackEntityFrom(LeafiaDamageSource.pointed, additionalDamage);
					}
				});
			}
		}
	}
}
