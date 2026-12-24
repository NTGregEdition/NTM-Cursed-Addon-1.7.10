package com.ntmcursed.hooks;

import com.ntmcursed.interfaces.IMixinEntityItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;

import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.eventbuses.interfaces.INotifyEventListener;
import com.ntmcursed.misc.StructuralIntegrityHandler;
import com.ntmcursed.passive.LeafiaPassiveServer;
import com.ntmcursed.unsorted.IEntityCustomCollision;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Runtime extension points invoked by Wave 0 vanilla early mixins.
 * Later waves register biome, reactor, advisor, structural integrity, and VFX callbacks here
 * without introducing compile-time dependencies from early mixins onto unported modules.
 */
public final class EarlyMixinHooks {

	private EarlyMixinHooks() {
	}

	@FunctionalInterface
	public interface NeighborNotifyHandler {
		void onNeighborNotify(World world, int x, int y, int z, Block neighborBlock, int skipSide);
	}

	@FunctionalInterface
	public interface JukeboxOverrideHandler {
		/** @return true to cancel vanilla AuxSFX record playback/stop. */
		boolean onJukeboxPlay(World world, EntityPlayer player, int x, int y, int z, int data);
	}

	@FunctionalInterface
	public interface BlockBreakProgressHandler {
		void onBlockBreakProgress(WorldServer world, int breakerId, int x, int y, int z, int progress);
	}

	private static final List<NeighborNotifyHandler> NEIGHBOR_NOTIFY_HANDLERS = new CopyOnWriteArrayList<NeighborNotifyHandler>();
	private static final List<BiConsumer<World, Entity>> ENTITY_REMOVED_HANDLERS = new CopyOnWriteArrayList<BiConsumer<World, Entity>>();
	private static final List<JukeboxOverrideHandler> JUKEBOX_OVERRIDE_HANDLERS = new CopyOnWriteArrayList<JukeboxOverrideHandler>();
	private static final List<BiConsumer<EntityPlayer, EntityItem>> ITEM_DROPPED_HANDLERS = new CopyOnWriteArrayList<BiConsumer<EntityPlayer, EntityItem>>();
	private static final List<BiConsumer<EntityItem, DamageSource>> ITEM_DESTROYED_HANDLERS = new CopyOnWriteArrayList<BiConsumer<EntityItem, DamageSource>>();
	private static final List<BlockBreakProgressHandler> BLOCK_BREAK_PROGRESS_HANDLERS = new CopyOnWriteArrayList<BlockBreakProgressHandler>();
	private static volatile Predicate<BiomeGenBase> digammaBiomePredicate;

	public static void registerNeighborNotifyHandler(NeighborNotifyHandler handler) {
		if (handler != null && !NEIGHBOR_NOTIFY_HANDLERS.contains(handler)) {
			NEIGHBOR_NOTIFY_HANDLERS.add(handler);
		}
	}

	public static void registerEntityRemovedHandler(BiConsumer<World, Entity> handler) {
		if (handler != null && !ENTITY_REMOVED_HANDLERS.contains(handler)) {
			ENTITY_REMOVED_HANDLERS.add(handler);
		}
	}

	public static void registerJukeboxOverrideHandler(JukeboxOverrideHandler handler) {
		if (handler != null && !JUKEBOX_OVERRIDE_HANDLERS.contains(handler)) {
			JUKEBOX_OVERRIDE_HANDLERS.add(handler);
		}
	}

	public static void registerItemDroppedHandler(BiConsumer<EntityPlayer, EntityItem> handler) {
		if (handler != null && !ITEM_DROPPED_HANDLERS.contains(handler)) {
			ITEM_DROPPED_HANDLERS.add(handler);
		}
	}

	public static void registerItemDestroyedHandler(BiConsumer<EntityItem, DamageSource> handler) {
		if (handler != null && !ITEM_DESTROYED_HANDLERS.contains(handler)) {
			ITEM_DESTROYED_HANDLERS.add(handler);
		}
	}

	public static void registerBlockBreakProgressHandler(BlockBreakProgressHandler handler) {
		if (handler != null && !BLOCK_BREAK_PROGRESS_HANDLERS.contains(handler)) {
			BLOCK_BREAK_PROGRESS_HANDLERS.add(handler);
		}
	}

	public static void setDigammaBiomePredicate(Predicate<BiomeGenBase> predicate) {
		digammaBiomePredicate = predicate;
	}

	public static boolean isDigammaBiome(BiomeGenBase biome) {
		Predicate<BiomeGenBase> pred = digammaBiomePredicate;
		return biome != null && pred != null && pred.test(biome);
	}

	public static void onNeighborNotify(World world, int x, int y, int z, Block neighborBlock) {
		onNeighborNotify(world, x, y, z, neighborBlock, -1);
	}

	public static void onNeighborNotify(World world, int x, int y, int z, Block neighborBlock, int skipSide) {
		if (world == null || world.isRemote) return;
		INotifyEventListener.dispatchNeighborChange(world, x, y, z, neighborBlock);
		LeafiaServerListener.Unsorted.dispatchNotifyListeners(world, x, y, z, neighborBlock);
		for (NeighborNotifyHandler handler : NEIGHBOR_NOTIFY_HANDLERS) {
			handler.onNeighborNotify(world, x, y, z, neighborBlock, skipSide);
		}
		if (StructuralIntegrityHandler.AUTOMATIC) {
			final World targetWorld = world;
			final int bx = x;
			final int by = y;
			final int bz = z;
			LeafiaPassiveServer.queueFunction(new Runnable() {
				@Override
				public void run() {
					if (StructuralIntegrityHandler.AUTOMATIC) {
						StructuralIntegrityHandler.handleBlock(targetWorld, bx, by, bz);
					}
				}
			});
		}
	}

	@SuppressWarnings("rawtypes")
	public static void onGetCollidingBoundingBoxes(World world, Entity collider, AxisAlignedBB queryBox, List boxes) {
		if (world == null || collider == null || queryBox == null || boxes == null) return;
		List nearby = world.getEntitiesWithinAABBExcludingEntity(collider, queryBox.expand(0.25D, 0.25D, 0.25D));
		for (int i = 0; i < nearby.size(); i++) {
			Object entry = nearby.get(i);
			if (!(entry instanceof IEntityCustomCollision)) continue;
			Entity other = (Entity) entry;
			if (isRidingSameEntity(collider, other)) continue;
			List<AxisAlignedBB> customBoxes = ((IEntityCustomCollision) other).getCollisionBoxes(world, collider, queryBox);
			if (customBoxes == null) continue;
			for (int j = 0; j < customBoxes.size(); j++) {
				AxisAlignedBB aabb = customBoxes.get(j);
				if (aabb != null && aabb.intersectsWith(queryBox)) {
					boxes.add(aabb);
				}
			}
		}
	}

	private static boolean isRidingSameEntity(Entity a, Entity b) {
		if (a == b) return true;
		Entity rootA = a;
		while (rootA.ridingEntity != null) {
			rootA = rootA.ridingEntity;
		}
		Entity rootB = b;
		while (rootB.ridingEntity != null) {
			rootB = rootB.ridingEntity;
		}
		return rootA == rootB;
	}

	public static void onEntityRemoved(World world, Entity entity) {
		if (world == null || entity == null) return;
		for (BiConsumer<World, Entity> handler : ENTITY_REMOVED_HANDLERS) {
			handler.accept(world, entity);
		}
	}

	public static boolean onJukeboxPlay(World world, EntityPlayer player, int x, int y, int z, int data) {
		if (world == null) return false;
		for (JukeboxOverrideHandler handler : JUKEBOX_OVERRIDE_HANDLERS) {
			if (handler.onJukeboxPlay(world, player, x, y, z, data)) {
				return true;
			}
		}
		return false;
	}

	public static void onItemDroppedByPlayer(EntityPlayer player, EntityItem item) {
		if (item == null) return;
		if (item instanceof IMixinEntityItem) {
			((IMixinEntityItem) item).leafia$setDroppedBy(player);
		}
		for (BiConsumer<EntityPlayer, EntityItem> handler : ITEM_DROPPED_HANDLERS) {
			handler.accept(player, item);
		}
	}

	public static void onItemDestroyed(EntityItem item, DamageSource source) {
		if (item == null) return;
		for (BiConsumer<EntityItem, DamageSource> handler : ITEM_DESTROYED_HANDLERS) {
			handler.accept(item, source);
		}
	}

	public static void onBlockBreakProgress(WorldServer world, int breakerId, int x, int y, int z, int progress) {
		if (world == null) return;
		for (BlockBreakProgressHandler handler : BLOCK_BREAK_PROGRESS_HANDLERS) {
			handler.onBlockBreakProgress(world, breakerId, x, y, z, progress);
		}
	}

	@SideOnly(Side.CLIENT)
	public static final class Client {

		public static final ResourceLocation ACID_RAIN_TEXTURE = new ResourceLocation("ntmcursed", "textures/acidicrain.png");

		private static final Map<String, String> LOCALE_SPLASHES = new HashMap<String, String>();

		static {
			LOCALE_SPLASHES.put("en", "I know where you live, %s.");
			LOCALE_SPLASHES.put("es", "S\u00e9 d\u00f3nde vives, %s.");
			LOCALE_SPLASHES.put("ja", "\u304a\u524d\u306e\u4f4f\u51e6\u306f\u77e5\u3063\u3066\u3044\u308b\u3001%s\u3002");
			LOCALE_SPLASHES.put("ru", "\u042f \u0437\u043d\u0430\u044e, \u0433\u0434\u0435 \u0442\u044b \u0436\u0438\u0432\u0451\u0448\u044c, %s.");
			LOCALE_SPLASHES.put("zh", "\u6211\u77e5\u9053\u4f60\u7684\u4f4f\u5904\uff0c%s\u3002");
		}

		@FunctionalInterface
		public interface AcidRainParticleHandler {
			/** @return true to allow vanilla EntityRainFX spawn, false to suppress it. */
			boolean onRainParticle(EntityFX vanillaRainFx, BiomeGenBase biome);
		}

		@FunctionalInterface
		public interface RenderEntitiesHandler {
			void onRenderEntities(RenderGlobal renderGlobal, EntityLivingBase renderViewEntity, ICamera camera, float partialTicks);
		}

		private static volatile Consumer<List<String>> wackySplashesHandler;
		private static volatile BooleanSupplier actuallySeenEasterEgg;
		private static volatile Predicate<BiomeGenBase> acidRainBiomePredicate;
		private static volatile AcidRainParticleHandler acidRainParticleHandler;
		private static volatile Predicate<Minecraft> screenshotHandler;
		private static final List<RenderEntitiesHandler> RENDER_ENTITIES_HANDLERS = new CopyOnWriteArrayList<RenderEntitiesHandler>();

		private Client() {
		}

		public static void setWackySplashesHandler(Consumer<List<String>> handler) {
			wackySplashesHandler = handler;
		}

		public static void setEasterEggSeenSupplier(BooleanSupplier supplier) {
			actuallySeenEasterEgg = supplier;
		}

		public static void injectWackySplashes(List<String> splashes) {
			if (splashes == null) return;
			Consumer<List<String>> custom = wackySplashesHandler;
			if (custom != null) {
				custom.accept(splashes);
				return;
			}
			splashes.add("Floppenheimer!");
			splashes.add("i should dip my balls in sulfuric acid");
			splashes.add("All answers are popbob!");
			splashes.add("None may enter The Orb!");
			splashes.add("Wacarb was here");
			splashes.add("SpongeBoy me Bob I am overdosing on keramine agagagagaga");
			String lang = System.getProperty("user.language");
			String template = LOCALE_SPLASHES.get(lang);
			if (template == null) template = LOCALE_SPLASHES.get("en");
			String user = System.getProperty("user.name");
			if (user == null) user = "Player";
			splashes.add(EnumChatFormatting.RED + template.replace("%s", user));
			splashes.add("Nice toes, now hand them over.");
			splashes.add("I smell burnt toast!");
			splashes.add("There are bugs under your skin!");
			splashes.add("Fentanyl!");
			splashes.add("Don't do drugs!");
			splashes.add("Imagine being scared by splash texts!");
			splashes.add("Redditors aren't people!");
			splashes.add("Can someone tell me what corrosive fumes the people on Reddit are huffing so I can avoid those more effectively?");
			splashes.add("This addon sends string characters in just 5 bits!");
			splashes.add("Core game community nowadays is really toxic!");
			splashes.add("OWO MEOW, MEOWMEOWMEOW, OWOOWOOWOOWO, MEOWMEOWMEOW, MEOWMEOWMEOW, MEOW MEOW MEOW MEOWMEOWMEOWM");
			BooleanSupplier seen = actuallySeenEasterEgg;
			if (seen != null && seen.getAsBoolean()) {
				splashes.clear();
			}
			splashes.add("Remove 1.7.10");
		}

		public static void setAcidRainBiomePredicate(Predicate<BiomeGenBase> predicate) {
			acidRainBiomePredicate = predicate;
		}

		public static void setAcidRainParticleHandler(AcidRainParticleHandler handler) {
			acidRainParticleHandler = handler;
		}

		public static boolean hasAcidRainHooks() {
			return acidRainBiomePredicate != null || acidRainParticleHandler != null;
		}

		public static boolean isAcidRainBiome(BiomeGenBase biome) {
			Predicate<BiomeGenBase> pred = acidRainBiomePredicate;
			return biome != null && pred != null && pred.test(biome);
		}

		public static ResourceLocation getAcidRainTexture() {
			return ACID_RAIN_TEXTURE;
		}

		public static boolean onAcidRainParticle(EntityFX vanillaRainFx, BiomeGenBase biome) {
			AcidRainParticleHandler handler = acidRainParticleHandler;
			if (handler != null) {
				return handler.onRainParticle(vanillaRainFx, biome);
			}
			return true;
		}

		public static void setScreenshotHandler(Predicate<Minecraft> handler) {
			screenshotHandler = handler;
		}

		public static boolean onScreenshotKeypress(Minecraft mc) {
			Predicate<Minecraft> handler = screenshotHandler;
			return handler != null && handler.test(mc);
		}

		public static void registerRenderEntitiesHandler(RenderEntitiesHandler handler) {
			if (handler != null && !RENDER_ENTITIES_HANDLERS.contains(handler)) {
				RENDER_ENTITIES_HANDLERS.add(handler);
			}
		}

		public static void onRenderEntities(RenderGlobal renderGlobal, EntityLivingBase renderViewEntity, ICamera camera, float partialTicks) {
			for (RenderEntitiesHandler handler : RENDER_ENTITIES_HANDLERS) {
				handler.onRenderEntities(renderGlobal, renderViewEntity, camera, partialTicks);
			}
		}
	}
}
