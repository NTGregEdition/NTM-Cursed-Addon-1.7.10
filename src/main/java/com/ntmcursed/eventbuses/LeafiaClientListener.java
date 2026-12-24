package com.ntmcursed.eventbuses;

import com.hbm.blocks.BlockDummyable;
import com.hbm.config.ClientConfig;
import com.hbm.config.GeneralConfig;
import com.hbm.config.MobConfig;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.ImpactWorldHandler;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.client.fx.CursedFxClient;
import com.ntmcursed.controlpanel.BlockControlPanel;
import com.ntmcursed.controlpanel.IControllable;
import com.ntmcursed.controlpanel.TileEntityControlPanel;
import com.ntmcursed.database.ImpactSeismic;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.dev.render.LeafiaBrush;
import com.ntmcursed.dev.render.LeafiaBrush.BrushMode;
import com.ntmcursed.misc.StructuralIntegrityHandler;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.passive.AddonRainRender;
import com.ntmcursed.passive.EntityAttachedSounds;
import com.ntmcursed.passive.TopRender;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

@SideOnly(Side.CLIENT)
public class LeafiaClientListener {

	private static final int OVERLAY_ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;
	private static final FloatBuffer FOG_BUFFER = GLAllocation.createDirectFloatBuffer(16);
	private static final FloatBuffer CAM_MATRIX = GLAllocation.createDirectFloatBuffer(16);

	public static void register() {
		Digamma digamma = new Digamma();
		HandlerClient handler = new HandlerClient();
		Unsorted unsorted = new Unsorted();

		MinecraftForge.EVENT_BUS.register(digamma);
		MinecraftForge.EVENT_BUS.register(handler);
		FMLCommonHandler.instance().bus().register(handler);
		MinecraftForge.EVENT_BUS.register(unsorted);
	}

	@SideOnly(Side.CLIENT)
	public static class Tom {
		static float shakeX = 0.0F;
		static float shakeY = 0.0F;
		public static int dustDisplayTicks = 0;
		static final Random rand = new Random();
		public static float fovM = 1.0F;
		public static Supplier<Float> seismicSupplier = new Supplier<Float>() {
			@Override
			public Float get() {
				return Float.valueOf(ImpactSeismic.seismic);
			}
		};

		private static final ResourceLocation DUST = new ResourceLocation(CursedAddon.MODID, "textures/dust.png");
		private static final ResourceLocation DUST2 = new ResourceLocation(CursedAddon.MODID, "textures/dust2.png");

		public static float getShakeX() {
			return shakeX;
		}

		public static float getShakeY() {
			return shakeY;
		}

		public static void localTick() {
			EntityPlayer player = Minecraft.getMinecraft().thePlayer;
			if (player == null || player.worldObj == null) return;
			int px = MathHelper.floor_double(player.posX);
			int py = MathHelper.floor_double(player.posY + player.getEyeHeight());
			int pz = MathHelper.floor_double(player.posZ);
			if (ImpactWorldHandler.dust > 0 && player.worldObj.canBlockSeeTheSky(px, py, pz)) {
				dustDisplayTicks = MathHelper.clamp_int(dustDisplayTicks + 1, 0, 30);
			} else {
				dustDisplayTicks = MathHelper.clamp_int(dustDisplayTicks - 1, 0, 30);
			}
			Float supplied = seismicSupplier != null ? seismicSupplier.get() : null;
			float seismic = supplied != null ? supplied.floatValue() : ImpactSeismic.seismic;
			if (seismic > 0.0F && player.onGround) {
				float mul = 1.0F;
				fovM = 1.0F - (rand.nextInt(2) * 0.02F) * mul;
				shakeX = (rand.nextFloat() - 0.5F) * mul;
				shakeY = (rand.nextFloat() - 0.5F) * mul;
			} else {
				fovM = 1.0F;
				shakeX = 0.0F;
				shakeY = 0.0F;
			}
		}

		public static void shakeCam() {
			if (shakeX != 0.0F || shakeY != 0.0F) {
				GL11.glTranslatef(shakeX * 0.05F, shakeY * 0.005F, 0.0F);
			}
		}

		static void drawDust(double time, Gui gui, ScaledResolution resolution, double speed) {
			speed = speed / 60.0D;
			gui.drawTexturedModalRect(
				0,
				0,
				(int) Math.floorMod((long) (time * 60.0D * speed), 256),
				-(int) Math.floorMod((long) (time * 40.0D * speed), 256),
				resolution.getScaledWidth(),
				resolution.getScaledHeight()
			);
		}

		public static void renderTomDust(ScaledResolution resolution, Gui gui) {
			float intensity = ImpactWorldHandler.dust * (dustDisplayTicks / 30.0F);
			if (intensity > 0.0F) {
				GL11.glPushMatrix();
				GL11.glPushAttrib(OVERLAY_ATTRIB_BITS);
				GL11.glDisable(GL11.GL_DEPTH_TEST);
				GL11.glDepthMask(false);
				GL11.glEnable(GL11.GL_BLEND);
				GL11.glDisable(GL11.GL_ALPHA_TEST);
				GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
				double time = Math.floorMod(System.currentTimeMillis(), 2147483647L) / 1.0E3D;

				GL11.glColor4f(0.75F, 0.75F, 0.75F, 0.9F * intensity);
				Minecraft.getMinecraft().renderEngine.bindTexture(DUST2);
				drawDust(time, gui, resolution, 30.0D);
				GL11.glColor4f(0.75F, 0.75F, 0.75F, 0.6F * intensity);
				Minecraft.getMinecraft().renderEngine.bindTexture(DUST);
				drawDust(time, gui, resolution, 100.0D);
				GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F * intensity);
				Minecraft.getMinecraft().renderEngine.bindTexture(DUST2);
				drawDust(time, gui, resolution, 60.0D);
				GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.2F * intensity);
				Minecraft.getMinecraft().renderEngine.bindTexture(DUST);
				drawDust(time, gui, resolution, 150.0D);

				GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
				GL11.glPopAttrib();
				GL11.glPopMatrix();
				Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public static class Digamma {
		public static MusicTicker.MusicType silence;
		public static final ResourceLocation vg = new ResourceLocation(CursedAddon.MODID, "textures/vignette.png");
		public static Predicate<BiomeGenBase> isDigammaBiome = null;

		static int vgTicks = 0;
		static final int vgMaxTicks = 10;
		public static float digammaDose = 0.0F;
		static final Random rand = new Random();
		static final List<DigammaText> texts = new ArrayList<>();
		static float timer = 0.0F;
		static float timerMax = 5.0F;
		public static int messageVariants = 10;
		public static DigammaAmbienceSound ambience;
		public static double ambienceVolume = 0.0D;
		static int beatTimer = 0;

		public Digamma() {
			try {
				silence = EnumHelper.addEnum(
					MusicTicker.MusicType.class,
					"LEAFIA_SILENCE",
					new Class<?>[] { ResourceLocation.class, int.class, int.class },
					new Object[] { new ResourceLocation(CursedSoundNames.LITERALLY_NOTHING), 12000, 24000 }
				);
			} catch (Throwable ignored) {
				silence = null;
			}
		}

		public static void backstab(EntityPlayer player) {
			float strength = 0.4F;
			float yaw = player.rotationYaw + player.worldObj.rand.nextFloat() * 90.0F - 45.0F;
			float xRatio = (float) Math.sin(yaw / 180.0F * Math.PI);
			float zRatio = (float) (-Math.cos(yaw / 180.0F * Math.PI));
			player.isAirBorne = true;
			float f = MathHelper.sqrt_float(xRatio * xRatio + zRatio * zRatio);
			player.motionX /= 2.0D;
			player.motionZ /= 2.0D;
			player.motionX -= xRatio / (double) f * (double) strength;
			player.motionZ -= zRatio / (double) f * (double) strength;
			if (player.onGround) {
				player.motionY /= 2.0D;
				player.motionY += strength;
				if (player.motionY > 0.4000000059604645D) {
					player.motionY = 0.4000000059604645D;
				}
			}
		}

		public static void drawVignette(ScaledResolution resolution, float partialTicks) {
			if (vgTicks <= 0) return;
			LeafiaBrush brush = LeafiaBrush.instance;
			Minecraft.getMinecraft().renderEngine.bindTexture(vg);
			float ratio = (vgTicks - partialTicks) / vgMaxTicks;
			GL11.glPushAttrib(OVERLAY_ATTRIB_BITS);
			GL11.glDisable(GL11.GL_ALPHA_TEST);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, (float) Math.sin(ratio * Math.PI) / 2.5F);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			brush.startDrawingQuads();
			brush.addVertexWithUV(0.0D, resolution.getScaledHeight_double(), 0.0D, 0.0D, 1.0D);
			brush.addVertexWithUV(resolution.getScaledWidth_double(), resolution.getScaledHeight_double(), 0.0D, 1.0D, 1.0D);
			brush.addVertexWithUV(resolution.getScaledWidth_double(), 0.0D, 0.0D, 1.0D, 0.0D);
			brush.addVertexWithUV(0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
			brush.draw();
			GL11.glPopAttrib();
		}

		public static void shakeCam() {
			if (digammaDose > 0.25F) {
				float ratio = (digammaDose - 0.25F) / 0.75F;
				GL11.glTranslated(rand.nextGaussian() * ratio * 0.065D, 0.0D, 0.0D);
			}
		}

		@SubscribeEvent
		public void onOverlayRender(RenderGameOverlayEvent.Pre event) {
			if (event.type == ElementType.CROSSHAIRS && !texts.isEmpty()) {
				ScaledResolution resolution = event.resolution;
				FontRenderer font = Minecraft.getMinecraft().fontRenderer;
				for (DigammaText text : texts) {
					int w = font.getStringWidth(text.message);
					int h = font.FONT_HEIGHT;
					GL11.glPushMatrix();
					float shakex = rand.nextFloat() * 4.0F - 2.0F;
					float shakey = rand.nextFloat() * 4.0F - 2.0F;
					GL11.glTranslatef(resolution.getScaledWidth() * text.x + shakex, resolution.getScaledHeight() * text.y + shakey, 0.0F);
					GL11.glScalef(text.scale, text.scale, text.scale);
					GL11.glTranslatef(-w / 2.0F, -h / 2.0F, 0.0F);
					font.drawString(text.message, 0, 0, 0xFFFFFF);
					GL11.glPopMatrix();
				}
			}
		}

		public static void update(World world) {
			Minecraft mc = Minecraft.getMinecraft();
			if (ambience != null && (ambience.world != world || !mc.getSoundHandler().isSoundPlaying(ambience))) {
				ambience.stop();
				ambience = null;
			}
			if (vgTicks > 0) {
				vgTicks--;
			}
			EntityPlayer player = mc.thePlayer;
			if (player == null || world == null) return;
			int px = MathHelper.floor_double(player.posX);
			int pz = MathHelper.floor_double(player.posZ);
			BiomeGenBase biome = world.getBiomeGenForCoords(px, pz);
			if (isDigammaBiome != null && isDigammaBiome.test(biome)) {
				ambienceVolume = Math.min(ambienceVolume + 0.01D, 1.0D);
				beatTimer++;
				if (beatTimer >= 17) {
					beatTimer = 0;
					vgTicks = vgMaxTicks;
					mc.getSoundHandler().playSound(
						PositionedSoundRecord.func_147674_a(new ResourceLocation(CursedSoundNames.EVERSIONSONG7_CUT), 1.0F)
					);
				}
				if (ambience == null) {
					ambience = new DigammaAmbienceSound(world, new ResourceLocation(CursedSoundNames.SBMOON_SURFACE));
					mc.getSoundHandler().playSound(ambience);
				}
				ambience.setVolume((float) ambienceVolume / 1.5F);
			} else {
				ambienceVolume = Math.max(ambienceVolume - 0.01D, 0.0D);
				if (ambience != null) {
					ambience.setVolume((float) ambienceVolume / 1.5F);
					if (ambienceVolume <= 0.0D) {
						ambience.stop();
						mc.getSoundHandler().stopSound(ambience);
						ambience = null;
					}
				}
			}

			float rawDigamma = Math.max(0.0F, HbmLivingProps.getDigamma(player));
			digammaDose = (float) Math.pow(rawDigamma / 10.0F, 0.666D);
			int needle = 0;
			while (needle < texts.size()) {
				DigammaText text = texts.get(needle);
				text.timeElapsed += 0.05F;
				if (text.timeElapsed > text.lifetime) {
					texts.remove(needle);
				} else {
					needle++;
				}
			}
			timer += 0.05F;
			if (timer >= timerMax) {
				timer = 0.0F;
				timerMax = rand.nextFloat() * 3.0F + 1.0F;
				if (rand.nextFloat() + 0.1F < digammaDose) {
					String msg = I18nUtil.resolveKey("gui.digamma_message." + rand.nextInt(messageVariants));
					float offset = rand.nextFloat() - 0.5F;
					texts.add(new DigammaText(
						msg,
						0.5F + offset * Math.max(0.0F, 1.0F - msg.length() / 60.0F),
						0.1F + rand.nextFloat() * 0.8F,
						1.0F + rand.nextFloat(),
						5.0F + rand.nextFloat() * 4.0F
					));
				}
			}
		}

		public static class DigammaAmbienceSound extends MovingSound {
			public final World world;

			public DigammaAmbienceSound(World world, ResourceLocation loc) {
				super(loc);
				this.world = world;
				this.repeat = true;
				this.field_147666_i = ISound.AttenuationType.NONE;
				this.volume = 0.01F;
				this.field_147663_c = 1.0F;
			}

			public void setVolume(float vol) {
				this.volume = vol;
			}

			public void stop() {
				this.donePlaying = true;
			}

			@Override
			public void update() {
				EntityPlayer player = Minecraft.getMinecraft().thePlayer;
				if (player != null) {
					this.xPosF = (float) player.posX;
					this.yPosF = (float) player.posY;
					this.zPosF = (float) player.posZ;
				}
			}
		}

		public static class DigammaText {
			final float x;
			final float y;
			final float scale;
			final String message;
			float timeElapsed = 0.0F;
			final float lifetime;

			public DigammaText(String message, float x, float y, float scale, float lifetime) {
				this.message = message;
				this.x = x;
				this.y = y;
				this.scale = scale;
				this.lifetime = lifetime;
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public static class HandlerClient {

		public interface BiomeFogProvider {
			float getFogDensity(BiomeGenBase biome, float defaultDensity);

			float getFogStart(BiomeGenBase biome, float defaultStart);

			float getFogEnd(BiomeGenBase biome, float defaultEnd);

			int getFogColor(BiomeGenBase biome);
		}

		public static BiomeFogProvider biomeFogProvider = null;
		public static final List<BiConsumer<ItemTooltipEvent, Block>> TOOLTIP_HOOKS = new ArrayList<>();
		public static final List<Consumer<Float>> WORLD_RENDER_HOOKS = new ArrayList<>();
		public static final List<Runnable> CLIENT_TICK_HOOKS = new ArrayList<>();
		public static final List<Consumer<GuiScreenEvent.InitGuiEvent.Post>> GUI_INIT_HOOKS = new ArrayList<>();
		public static Predicate<EntityPlayer> wandVHeldCheck = null;
		public static Function<EntityPlayer, Float> adsFovMultiplier = null;
		public static BooleanSupplier structuralIntegrityActive = null;

		private static final ResourceLocation NOISE = new ResourceLocation(CursedAddon.MODID, "textures/bigbadstatic.png");
		private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
		public static final ResourceLocation ADDON_BADGES = new ResourceLocation(CursedAddon.MODID, "textures/badges.png");

		public static int dfcFlashTicks = 0;
		public static int staticTicks = 0;
		public static float rx = 0.0F;
		public static float ry = 0.0F;
		public static float rz = 0.0F;
		public static boolean screenshot = false;
		private static boolean cameraArmed = false;

		final Set<TileEntity> validatedTEs = new HashSet<>();
		final Map<Block, Boolean> ccpSupported = new HashMap<>();

		public static void iQuit(FMLServerStoppedEvent evt) {
			Digamma.texts.clear();
			Digamma.digammaDose = 0.0F;
			Digamma.vgTicks = 0;
			Digamma.ambienceVolume = 0.0D;
			if (Digamma.ambience != null) {
				Digamma.ambience.stop();
				Digamma.ambience = null;
			}
			Tom.dustDisplayTicks = 0;
			Tom.fovM = 1.0F;
			Tom.shakeX = 0.0F;
			Tom.shakeY = 0.0F;
			ImpactSeismic.seismic = 0.0F;
			dfcFlashTicks = 0;
			staticTicks = 0;
			CursedFxClient.clearShakecam();
		}

		private static boolean hasGlContext() {
			try {
				return GLContext.getCapabilities() != null;
			} catch (Throwable ignored) {
				return false;
			}
		}

		private Map<BiomeGenBase, Float> getBiomeRatios(Entity entity) {
			World world = entity.worldObj;
			Map<BiomeGenBase, Float> ratios = new HashMap<>();
			if (world == null || biomeFogProvider == null) return ratios;
			int mops = 0;
			Map<BiomeGenBase, Integer> counts = new HashMap<>();
			int ex = MathHelper.floor_double(entity.posX);
			int ez = MathHelper.floor_double(entity.posZ);
			for (int ox = -3; ox <= 3; ox++) {
				for (int oz = -3; oz <= 3; oz++) {
					BiomeGenBase biome = world.getBiomeGenForCoords(ex + ox * 5, ez + oz * 5);
					if (biome != null) {
						Integer c = counts.get(biome);
						counts.put(biome, c == null ? 1 : c + 1);
					}
					mops++;
				}
			}
			for (Entry<BiomeGenBase, Integer> entry : counts.entrySet()) {
				ratios.put(entry.getKey(), entry.getValue().floatValue() / mops);
			}
			return ratios;
		}

		private static float getGlFogFloat(int pname) {
			FOG_BUFFER.clear();
			GL11.glGetFloat(pname, FOG_BUFFER);
			return FOG_BUFFER.get(0);
		}

		@SubscribeEvent(priority = EventPriority.HIGH, receiveCanceled = true)
		public void onFogCamera(EntityViewRenderEvent.FogDensity event) {
			if (!cameraArmed) return;
			cameraArmed = false;
			boolean hasTom = Tom.shakeX != 0.0F || Tom.shakeY != 0.0F;
			boolean hasDigamma = Digamma.digammaDose > 0.25F;
			if ((!hasTom && !hasDigamma) || !hasGlContext()) return;

			CAM_MATRIX.clear();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, CAM_MATRIX);
			GL11.glLoadIdentity();
			Tom.shakeCam();
			Digamma.shakeCam();
			GL11.glMultMatrix(CAM_MATRIX);
		}

		@SubscribeEvent
		public void overrideFog(EntityViewRenderEvent.RenderFogEvent event) {
			if (event.entity == null || !hasGlContext()) return;
			float density = getGlFogFloat(GL11.GL_FOG_DENSITY);
			float start = getGlFogFloat(GL11.GL_FOG_START);
			float end = getGlFogFloat(GL11.GL_FOG_END);
			float ogDensity = density;
			float ogStart = start;
			float ogEnd = end;

			if (biomeFogProvider != null) {
				for (Entry<BiomeGenBase, Float> entry : getBiomeRatios(event.entity).entrySet()) {
					BiomeGenBase biome = entry.getKey();
					float weight = entry.getValue();
					density += (biomeFogProvider.getFogDensity(biome, ogDensity) - density) * weight;
					start += (biomeFogProvider.getFogStart(biome, ogStart) - start) * weight;
					end += (biomeFogProvider.getFogEnd(biome, ogEnd) - end) * weight;
				}
			}

			float tomfog = (float) (1.0D - Math.pow(ImpactWorldHandler.dust * (Tom.dustDisplayTicks / 30.0F), 0.1D));
			density = Math.max((1.0F - tomfog) * 4.0F, density);
			start *= (tomfog * 0.75F + 0.25F);
			end *= (tomfog * 0.5F + 0.5F);
			if (density != ogDensity) GL11.glFogf(GL11.GL_FOG_DENSITY, density);
			if (start != ogStart) GL11.glFogf(GL11.GL_FOG_START, start);
			if (end != ogEnd) GL11.glFogf(GL11.GL_FOG_END, end);
		}

		@SubscribeEvent
		public void setFogColor(EntityViewRenderEvent.FogColors event) {
			EntityLivingBase entity = event.entity;
			if (entity == null) return;
			double r = event.red;
			double g = event.green;
			double b = event.blue;

			if (biomeFogProvider != null) {
				for (Entry<BiomeGenBase, Float> entry : getBiomeRatios(entity).entrySet()) {
					int code = biomeFogProvider.getFogColor(entry.getKey());
					double targetR = ((code >>> 16) & 0xFF) / 255.0D;
					double targetG = ((code >>> 8) & 0xFF) / 255.0D;
					double targetB = (code & 0xFF) / 255.0D;
					double alpha = (1.0D - ((code >> 24) & 0xFF) / 255.0D) * entry.getValue();
					r += (targetR - r) * alpha;
					g += (targetG - g) * alpha;
					b += (targetB - b) * alpha;
				}
			}

			double fireTint = (1.0F - ImpactWorldHandler.dust) * ImpactWorldHandler.fire / 1.5D;
			event.red = (float) MathHelper.clamp_double(r + fireTint * 0.7D, 0.0D, 1.0D);
			event.green = (float) MathHelper.clamp_double(g + fireTint * 0.4D, 0.0D, 1.0D);
			event.blue = (float) MathHelper.clamp_double(b + fireTint * 0.1D, 0.0D, 1.0D);
		}

		@SubscribeEvent
		public void drawTooltip(ItemTooltipEvent event) {
			if (event.itemStack == null) return;
			List<String> list = event.toolTip;
			Item item = event.itemStack.getItem();
			if (item != null) {
				List<String> header = new ArrayList<>();
				MachineTooltip.addInfoASM(item, header);
				if (!header.isEmpty()) {
					list.addAll(Math.min(1, list.size()), header);
				}
			}
			if (item instanceof ItemBlock) {
				Block block = Block.getBlockFromItem(item);
				for (BiConsumer<ItemTooltipEvent, Block> hook : TOOLTIP_HOOKS) {
					hook.accept(event, block);
				}
				if (block != null && StructuralIntegrityHandler.AUTOMATIC) {
					int meta = item.getMetadata(event.itemStack.getItemDamage());
					int mass = StructuralIntegrityHandler.getMass(block, meta, null, 0, 0, 0);
					int glue = StructuralIntegrityHandler.getGlue(block, meta, null, 0, 0, 0);
					list.add(EnumChatFormatting.RED + "Structural Integrity:");
					list.add(EnumChatFormatting.DARK_RED + " - Mass: " + (mass != -1 ? String.valueOf(mass) : "?"));
					list.add(EnumChatFormatting.DARK_RED + " - Glue: " + (glue != -1 ? String.valueOf(glue) : "?"));
				}
				if (block instanceof ITileEntityProvider) {
					if (!ccpSupported.containsKey(block)) {
						boolean supported = false;
						if (!(block instanceof BlockControlPanel)) {
							TileEntity te = null;
							try {
								te = ((ITileEntityProvider) block).createNewTileEntity(Minecraft.getMinecraft().theWorld, 12);
							} catch (Throwable ignored) {}
							supported = te instanceof IControllable;
						}
						ccpSupported.put(block, supported);
					}
					if (Boolean.TRUE.equals(ccpSupported.get(block))) {
						list.add(EnumChatFormatting.GREEN + "[CCP Compatible]");
					}
				}
			}
			if (event.showAdvancedItemTooltips && item.getCreativeTab() != null) {
				list.add(EnumChatFormatting.GREEN + "Creative Tab ID:");
				list.add(EnumChatFormatting.DARK_GREEN + " - " + item.getCreativeTab().getTabLabel());
			}
		}

		public static void renderBox(double ratio, float alpha) {
			LeafiaBrush brush = LeafiaBrush.instance;
			brush.startDrawing(BrushMode.LINES);
			float gbBottom = ratio <= 0.0D ? 0.0F : 1.0F;
			brush.addVertexWithColor(-0.5D, -0.5D, -0.5D, 1.0F, gbBottom, gbBottom, alpha);
			brush.addVertexWithColor(0.5D, -0.5D, -0.5D, 1.0F, gbBottom, gbBottom, alpha);
			brush.addVertexWithColor(0.5D, -0.5D, -0.5D, 1.0F, gbBottom, gbBottom, alpha);
			brush.addVertexWithColor(0.5D, -0.5D, 0.5D, 1.0F, gbBottom, gbBottom, alpha);
			brush.addVertexWithColor(0.5D, -0.5D, 0.5D, 1.0F, gbBottom, gbBottom, alpha);
			brush.addVertexWithColor(-0.5D, -0.5D, 0.5D, 1.0F, gbBottom, gbBottom, alpha);
			brush.addVertexWithColor(-0.5D, -0.5D, 0.5D, 1.0F, gbBottom, gbBottom, alpha);
			brush.addVertexWithColor(-0.5D, -0.5D, -0.5D, 1.0F, gbBottom, gbBottom, alpha);

			for (int xo = -1; xo <= 1; xo += 2) {
				for (int zo = -1; zo <= 1; zo += 2) {
					double vx = xo / 2.0D;
					double vz = zo / 2.0D;
					if (ratio > 0.0D) {
						brush.addVertexWithColor(vx, -0.5D, vz, 1.0F, 1.0F, 1.0F, alpha);
						brush.addVertexWithColor(vx, -0.5D + ratio, vz, 1.0F, 1.0F, 1.0F, alpha);
					}
					if (ratio < 1.0D) {
						brush.addVertexWithColor(vx, -0.5D + ratio, vz, 1.0F, 0.0F, 0.0F, alpha);
						brush.addVertexWithColor(vx, 0.5D, vz, 1.0F, 0.0F, 0.0F, alpha);
					}
				}
			}

			float gbTop = ratio >= 1.0D ? 1.0F : 0.0F;
			brush.addVertexWithColor(-0.5D, 0.5D, -0.5D, 1.0F, gbTop, gbTop, alpha);
			brush.addVertexWithColor(0.5D, 0.5D, -0.5D, 1.0F, gbTop, gbTop, alpha);
			brush.addVertexWithColor(0.5D, 0.5D, -0.5D, 1.0F, gbTop, gbTop, alpha);
			brush.addVertexWithColor(0.5D, 0.5D, 0.5D, 1.0F, gbTop, gbTop, alpha);
			brush.addVertexWithColor(0.5D, 0.5D, 0.5D, 1.0F, gbTop, gbTop, alpha);
			brush.addVertexWithColor(-0.5D, 0.5D, 0.5D, 1.0F, gbTop, gbTop, alpha);
			brush.addVertexWithColor(-0.5D, 0.5D, 0.5D, 1.0F, gbTop, gbTop, alpha);
			brush.addVertexWithColor(-0.5D, 0.5D, -0.5D, 1.0F, gbTop, gbTop, alpha);
			brush.draw();
		}

		@SubscribeEvent(priority = EventPriority.LOWEST)
		public void renderWorld(RenderWorldLastEvent evt) {
			if (CursedConfig.schizoMode) {
				Minecraft.getMinecraft().renderEngine.bindTexture(SOLID);
				GL11.glPushMatrix();
				GL11.glColor3f(0.0F, 0.0F, 0.0F);
				GL11.glScalef(-400.0F, -400.0F, -400.0F);
				ResourceManager.sphere_ruv.renderAll();
				GL11.glColor3f(1.0F, 1.0F, 1.0F);
				GL11.glPopMatrix();
			}
			for (Consumer<Float> hook : WORLD_RENDER_HOOKS) {
				hook.accept(evt.partialTicks);
			}
			AddonRainRender.INSTANCE.render(evt.partialTicks);
			if ((StructuralIntegrityHandler.AUTOMATIC || ImpactSeismic.seismic > 0.0F) && hasGlContext()) {
				Minecraft mc = Minecraft.getMinecraft();
				EntityPlayer player = mc.thePlayer;
				World world = mc.theWorld;
				EntityLivingBase viewEntity = mc.renderViewEntity;
				if (player != null && world != null && viewEntity != null) {
					ItemStack held = player.getHeldItem();
					if (held != null && held.getItem() instanceof ItemBlock) {
						Block block = Block.getBlockFromItem(held.getItem());
						MovingObjectPosition mop = mc.objectMouseOver;
						if (block != null && mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
							ForgeDirection side = ForgeDirection.getOrientation(mop.sideHit);
							BlockPos pos = new BlockPos(mop.blockX + side.offsetX, mop.blockY + side.offsetY, mop.blockZ + side.offsetZ);
							StructuralIntegrityHandler.SimulationData data = StructuralIntegrityHandler.handleBlockSimulate(world, pos, block);
							if (data != null) {
								double vx = viewEntity.lastTickPosX + (viewEntity.posX - viewEntity.lastTickPosX) * (double) evt.partialTicks;
								double vy = viewEntity.lastTickPosY + (viewEntity.posY - viewEntity.lastTickPosY) * (double) evt.partialTicks;
								double vz = viewEntity.lastTickPosZ + (viewEntity.posZ - viewEntity.lastTickPosZ) * (double) evt.partialTicks;
								GL11.glPushMatrix();
								GL11.glTranslated(pos.getX() + 0.5D - vx, pos.getY() + 0.5D - vy, pos.getZ() + 0.5D - vz);
								GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);
								GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
								GL11.glEnable(GL11.GL_ALPHA_TEST);
								GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
								GL11.glDisable(GL11.GL_LIGHTING);
								GL11.glEnable(GL11.GL_BLEND);
								GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
								GL11.glDisable(GL11.GL_TEXTURE_2D);
								double offset = Math.floorMod(System.currentTimeMillis(), 1000L) / 1000.0D;
								double r = 1.0D - data.maxRatio;
								if (data.maxRatio < 1.0D) {
									GL11.glPushMatrix();
									GL11.glScaled(0.75D, 0.75D, 0.75D);
									renderBox(r, 0.75F);
									GL11.glPopMatrix();
									double pulsate = offset / 0.75D;
									if (pulsate <= 1.0D) {
										GL11.glPushMatrix();
										double s = 0.75D + pulsate * 0.15D;
										GL11.glScaled(s, s, s);
										renderBox(r, (float) Math.pow(0.5D - pulsate / 2.0D, 1.5D));
										GL11.glPopMatrix();
									}
								} else {
									GL11.glPushMatrix();
									double psin = Math.max(Math.sin(offset * Math.PI / 0.75D), 0.0D);
									double s = 0.75D + 0.1D * psin;
									GL11.glScaled(s, s, s);
									renderBox(r, 0.75F);
									GL11.glPopMatrix();
								}
								GL11.glPopAttrib();
								GL11.glPopMatrix();
							}
						}
					}
				}
			}
			TopRender.main(evt);
		}

		@SubscribeEvent
		public void onOverlayRenderPost(RenderGameOverlayEvent.Post evt) {
			if (evt.type == ElementType.ALL) {
				Minecraft mc = Minecraft.getMinecraft();
				ScaledResolution resolution = evt.resolution;
				Tom.renderTomDust(resolution, mc.ingameGUI);
				if (staticTicks > 0 && mc.theWorld != null) {
					mc.renderEngine.bindTexture(NOISE);
					LeafiaBrush brush = LeafiaBrush.instance;
					brush.startDrawingQuads();
					float u = resolution.getScaledWidth() / 1280.0F;
					float v = resolution.getScaledHeight() / 2160.0F;
					float vo = mc.theWorld.rand.nextInt(1280) / 2160.0F;
					brush.addVertexWithUV(0.0D, resolution.getScaledHeight_double(), 0.0D, 0.0D, v + vo);
					brush.addVertexWithUV(resolution.getScaledWidth_double(), resolution.getScaledHeight_double(), 0.0D, u, v + vo);
					brush.addVertexWithUV(resolution.getScaledWidth_double(), 0.0D, 0.0D, u, vo);
					brush.addVertexWithUV(0.0D, 0.0D, 0.0D, 0.0D, vo);
					brush.draw();
				}
				Digamma.drawVignette(resolution, evt.partialTicks);
				if (dfcFlashTicks > 0) {
					LeafiaBrush brush = LeafiaBrush.instance;
					mc.renderEngine.bindTexture(SOLID);
					GL11.glPushAttrib(OVERLAY_ATTRIB_BITS);
					GL11.glDisable(GL11.GL_ALPHA_TEST);
					GL11.glColor4f(1.0F, 1.0F, 1.0F, Math.max(0.0F, Math.min(1.0F, (dfcFlashTicks - evt.partialTicks) / 100.0F)));
					GL11.glEnable(GL11.GL_BLEND);
					GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
					brush.startDrawingQuads();
					brush.addVertexWithUV(0.0D, resolution.getScaledHeight_double(), 0.0D, 0.0D, 1.0D);
					brush.addVertexWithUV(resolution.getScaledWidth_double(), resolution.getScaledHeight_double(), 0.0D, 1.0D, 1.0D);
					brush.addVertexWithUV(resolution.getScaledWidth_double(), 0.0D, 0.0D, 1.0D, 0.0D);
					brush.addVertexWithUV(0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
					brush.draw();
					GL11.glPopAttrib();
				}
			}
		}

		public static void renderBadges(ScaledResolution res, Gui gui) {
			Minecraft mc = Minecraft.getMinecraft();
			GL11.glPushMatrix();
			mc.entityRenderer.setupOverlayRendering();
			GL11.glPushAttrib(OVERLAY_ATTRIB_BITS);

			GL11.glEnable(GL11.GL_BLEND);
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glDisable(GL11.GL_DEPTH_TEST);
			GL11.glDepthMask(false);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
			GL11.glDisable(GL11.GL_ALPHA_TEST);

			mc.renderEngine.bindTexture(ADDON_BADGES);

			int offsetX = 2;
			int offsetY = 2;
			int width = 26;

			boolean true528 = GeneralConfig.true528();
			boolean trueExp = GeneralConfig.trueExp();
			boolean trueRam = MobConfig.trueRam();
			boolean true328 = true528 && trueExp && trueRam;

			if (true528) offsetX += width;
			if (trueExp) offsetX += width;
			if (trueRam) offsetX += width;
			if (true328) offsetX += width;

			boolean schz = CursedConfig.schizoMode;
			boolean grav = structuralIntegrityActive != null ? structuralIntegrityActive.getAsBoolean() : StructuralIntegrityHandler.AUTOMATIC;
			boolean is128 = true328 && schz && grav;
			boolean ctcl = GeneralConfig.enableCataclysm;
			boolean isNeg72 = is128 && ctcl;

			if (schz) { gui.drawTexturedModalRect(offsetX, offsetY, 0, 0, 24, 8); offsetX += width; }
			if (grav) { gui.drawTexturedModalRect(offsetX, offsetY, 24, 0, 24, 8); offsetX += width; }
			if (is128) { gui.drawTexturedModalRect(offsetX, offsetY, 0, 8, 24, 8); offsetX += width; }
			if (ctcl) { gui.drawTexturedModalRect(offsetX, offsetY, 48, 0, 24, 8); offsetX += width; }
			if (isNeg72) { gui.drawTexturedModalRect(offsetX, offsetY, 24, 8, 24, 8); offsetX += width; }

			mc.renderEngine.bindTexture(Gui.icons);
			GL11.glPopAttrib();
			GL11.glPopMatrix();
		}

		private static final class NbtEntry {
			final String key;
			final NBTBase tag;

			NbtEntry(String key, NBTBase tag) {
				this.key = key;
				this.tag = tag;
			}
		}

		private static final class NbtStackFrame {
			final int kind;
			int index;
			final List<NbtEntry> entries;

			NbtStackFrame(int kind, List<NbtEntry> entries) {
				this.kind = kind;
				this.index = 0;
				this.entries = entries;
			}
		}

		@SubscribeEvent
		public void onOverlayRender(RenderGameOverlayEvent.Pre event) {
			Minecraft mc = Minecraft.getMinecraft();
			if (event.type == ElementType.TEXT) {
				if (ClientConfig.BADGES_HUD != null && Boolean.TRUE.equals(ClientConfig.BADGES_HUD.get())) {
					renderBadges(event.resolution, mc.ingameGUI);
				}
			}
			if (event.type == ElementType.CROSSHAIRS && mc.theWorld != null && mc.thePlayer != null) {
				MovingObjectPosition mop = mc.objectMouseOver;
				if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
					ItemStack held = mc.thePlayer.getHeldItem();
					if (held != null && held.getItem() == ModItems.detonator_multi) {
						int cx = mop.blockX;
						int cy = mop.blockY;
						int cz = mop.blockZ;
						Block block = mc.theWorld.getBlock(cx, cy, cz);
						if (block instanceof BlockDummyable) {
							int[] core = ((BlockDummyable) block).findCore(mc.theWorld, cx, cy, cz);
							if (core != null) {
								cx = core[0];
								cy = core[1];
								cz = core[2];
							} else {
								cx = Integer.MIN_VALUE;
							}
						}
						if (cx != Integer.MIN_VALUE) {
							TileEntity entity = mc.theWorld.getTileEntity(cx, cy, cz);
							if (entity instanceof IControllable && !(entity instanceof TileEntityControlPanel)) {
								String s = "Custom Control Panel compatible";
								mc.fontRenderer.drawString(
									s,
									(int) (event.resolution.getScaledWidth() / 2.0F - mc.fontRenderer.getStringWidth(s) / 2.0F),
									(int) (event.resolution.getScaledHeight() / 6.0F * 2.0F),
									0x55FF55,
									true
								);
								GL11.glColor3f(1.0F, 1.0F, 1.0F);
							}
						}
					}
					if (wandVHeldCheck != null && wandVHeldCheck.test(mc.thePlayer)) {
						TileEntity entity = mc.theWorld.getTileEntity(mop.blockX, mop.blockY, mop.blockZ);
						if (entity != null) {
							renderEntityNbtInspector(mc, entity);
						}
					}
				}
			}
		}

		@SuppressWarnings("unchecked")
		private static void renderEntityNbtInspector(Minecraft mc, TileEntity entity) {
			NBTTagCompound nbt = new NBTTagCompound();
			entity.writeToNBT(nbt);
			GL11.glPushMatrix();
			GL11.glScalef(0.6F, 0.6F, 1.0F);
			mc.fontRenderer.drawStringWithShadow("Replicated blockdata", 4, 4, LeafiaUtil.colorFromTextFormat(EnumChatFormatting.GREEN));
			int textX = 10;
			int textY = 4;
			List<NbtStackFrame> stack = new ArrayList<>();
			List<NbtEntry> rootEntries = new ArrayList<>();
			for (Object k : nbt.func_150296_c()) {
				String key = String.valueOf(k);
				rootEntries.add(new NbtEntry(key, nbt.getTag(key)));
			}
			stack.add(new NbtStackFrame(0, rootEntries));
			while (!stack.isEmpty()) {
				NbtStackFrame top = stack.get(stack.size() - 1);
				if (!top.entries.isEmpty()) {
					NbtEntry entry = top.entries.remove(0);
					textY += 10;
					StringBuilder lineTxt = new StringBuilder(
						entry.key != null ? EnumChatFormatting.YELLOW + "[" + entry.key + "] " : "[" + top.index + "] "
					);
					top.index++;
					NBTBase value = entry.tag;
					if (value instanceof NBTTagByte) lineTxt.append(EnumChatFormatting.BLUE).append(((NBTTagByte) value).func_150290_f());
					else if (value instanceof NBTTagShort) lineTxt.append(EnumChatFormatting.DARK_AQUA).append(((NBTTagShort) value).func_150289_e());
					else if (value instanceof NBTTagInt) lineTxt.append(EnumChatFormatting.AQUA).append(((NBTTagInt) value).func_150287_d());
					else if (value instanceof NBTTagLong) lineTxt.append(EnumChatFormatting.GOLD).append(((NBTTagLong) value).func_150291_c());
					else if (value instanceof NBTTagFloat) lineTxt.append(EnumChatFormatting.GREEN).append(((NBTTagFloat) value).func_150288_h()).append("f");
					else if (value instanceof NBTTagDouble) lineTxt.append(EnumChatFormatting.RED).append(((NBTTagDouble) value).func_150286_g()).append("d");
					else if (value instanceof NBTTagByteArray) lineTxt.append(EnumChatFormatting.DARK_GRAY).append(value);
					else if (value instanceof NBTTagIntArray) lineTxt.append(EnumChatFormatting.DARK_GRAY).append(value);
					else if (value instanceof NBTTagString) lineTxt.append(EnumChatFormatting.LIGHT_PURPLE).append(((NBTTagString) value).func_150285_a_());
					else if (value instanceof NBTTagList) {
						lineTxt.append(EnumChatFormatting.RESET).append("[");
						NBTTagList tagList = (NBTTagList) value;
						List<NbtEntry> sub = new ArrayList<>();
						int tagType = tagList.func_150303_d();
						for (int i = 0; i < tagList.tagCount(); i++) {
							NBTBase itemTag;
							if (tagType == 10) itemTag = tagList.getCompoundTagAt(i);
							else if (tagType == 8) itemTag = new NBTTagString(tagList.getStringTagAt(i));
							else if (tagType == 5) itemTag = new NBTTagFloat(tagList.func_150308_e(i));
							else if (tagType == 6) itemTag = new NBTTagDouble(tagList.func_150309_d(i));
							else if (tagType == 11) itemTag = new NBTTagIntArray(tagList.func_150306_c(i));
							else itemTag = new NBTTagString("...");
							sub.add(new NbtEntry(null, itemTag));
						}
						stack.add(new NbtStackFrame(1, sub));
					} else if (value instanceof NBTTagCompound) {
						lineTxt.append("{");
						NBTTagCompound comp = (NBTTagCompound) value;
						List<NbtEntry> sub = new ArrayList<>();
						for (Object k : comp.func_150296_c()) {
							String key = String.valueOf(k);
							sub.add(new NbtEntry(key, comp.getTag(key)));
						}
						stack.add(new NbtStackFrame(2, sub));
					} else if (value != null) {
						lineTxt.append(EnumChatFormatting.GRAY).append(value);
					}
					mc.fontRenderer.drawStringWithShadow(lineTxt.toString(), textX, textY, -1);
					if (value instanceof NBTTagCompound || value instanceof NBTTagList) {
						textX += 6;
					}
				}
				if (stack.get(stack.size() - 1).entries.isEmpty()) {
					int kind = stack.get(stack.size() - 1).kind;
					if (kind == 1) {
						textX -= 6;
						textY += 10;
						mc.fontRenderer.drawStringWithShadow("]", textX, textY, LeafiaUtil.colorFromTextFormat(EnumChatFormatting.WHITE));
					} else if (kind == 2) {
						textX -= 6;
						textY += 10;
						mc.fontRenderer.drawStringWithShadow("}", textX, textY, LeafiaUtil.colorFromTextFormat(EnumChatFormatting.YELLOW));
					}
					stack.remove(stack.size() - 1);
				}
			}
			GL11.glPopMatrix();
		}

		@SubscribeEvent
		public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
			for (Consumer<GuiScreenEvent.InitGuiEvent.Post> hook : GUI_INIT_HOOKS) {
				hook.accept(event);
			}
		}

		@SubscribeEvent
		public void fovUpdate(FOVUpdateEvent e) {
			EntityPlayer player = e.entity;
			float multiplier = 1.0F;
			if (adsFovMultiplier != null && player != null) {
				float viewADS = adsFovMultiplier.apply(player);
				if (viewADS != 0.0F) {
					multiplier *= Math.abs(viewADS);
				}
			}
			multiplier *= Tom.fovM;
			float fovMultiplier = 1.0F - Digamma.digammaDose * 0.21428571428F;
			e.newfov = e.newfov * multiplier * fovMultiplier;
		}

		@SubscribeEvent
		public void renderTick(RenderTickEvent e) {
			if (e.phase == Phase.START) {
				cameraArmed = true;
				return;
			}
			Minecraft mc = Minecraft.getMinecraft();
			if (mc.thePlayer != null && (rx != 0.0F || ry != 0.0F || rz != 0.0F)) {
				GL11.glMatrixMode(GL11.GL_TEXTURE);
				GL11.glLoadIdentity();
				GL11.glTranslatef(rx, ry, rz);
				rx = 0.0F;
				ry = 0.0F;
				rz = 0.0F;
				GL11.glMatrixMode(GL11.GL_MODELVIEW);
			}
			if (screenshot) {
				mc.ingameGUI.getChatGUI().printChatMessage(
					ScreenShotHelper.saveScreenshot(mc.mcDataDir, mc.displayWidth, mc.displayHeight, mc.getFramebuffer())
				);
				screenshot = false;
			}
		}

		@SubscribeEvent
		public void clientTick(ClientTickEvent e) {
			if (e.phase != Phase.END) return;
			Minecraft mc = Minecraft.getMinecraft();
			if (mc.thePlayer == null || mc.theWorld == null) {
				validatedTEs.clear();
				return;
			}

			List<?> entities = mc.theWorld.loadedTileEntityList;
			if (!validatedTEs.isEmpty()) {
				Set<TileEntity> removalQueue = new HashSet<>();
				for (TileEntity entity : validatedTEs) {
					if (!entities.contains(entity) || !(entity instanceof LeafiaPacketReceiver)) {
						removalQueue.add(entity);
					} else if (!entity.isInvalid()) {
						LeafiaPacketReceiver receiver = (LeafiaPacketReceiver) entity;
						double dist = mc.thePlayer.getDistance(entity.xCoord + 0.5D, entity.yCoord + 0.5D, entity.zCoord + 0.5D);
						if (dist > receiver.affectionRange() * 1.25D) {
							removalQueue.add(entity);
						}
					}
				}
				validatedTEs.removeAll(removalQueue);
			}
			for (int i = 0; i < entities.size(); i++) {
				Object obj = entities.get(i);
				if (!(obj instanceof TileEntity)) continue;
				TileEntity entity = (TileEntity) obj;
				if (!entity.isInvalid() && entity instanceof LeafiaPacketReceiver && !validatedTEs.contains(entity)) {
					LeafiaPacketReceiver receiver = (LeafiaPacketReceiver) entity;
					double dist = mc.thePlayer.getDistance(entity.xCoord + 0.5D, entity.yCoord + 0.5D, entity.zCoord + 0.5D);
					if (dist <= receiver.affectionRange()) {
						validatedTEs.add(entity);
						LeafiaPacket._validate(entity);
					}
				}
			}

			Tom.localTick();
			Digamma.update(mc.theWorld);
			AddonRainRender.INSTANCE.update();
			EntityAttachedSounds.update(mc.theWorld.provider.dimensionId);
			if (dfcFlashTicks > 0) dfcFlashTicks--;
			if (staticTicks > 0) staticTicks--;
			for (Runnable hook : CLIENT_TICK_HOOKS) {
				hook.run();
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public static class Unsorted {
		public static final List<Consumer<World>> WORLD_LOAD_HOOKS = new ArrayList<>();
		public static final List<Consumer<World>> WORLD_UNLOAD_HOOKS = new ArrayList<>();
		public static final List<Consumer<Chunk>> CHUNK_LOAD_HOOKS = new ArrayList<>();
		public static final List<Consumer<Chunk>> CHUNK_UNLOAD_HOOKS = new ArrayList<>();
		public static final List<Consumer<RenderGameOverlayEvent.Text>> DEBUG_TEXT_HOOKS = new ArrayList<>();
		public static final List<Consumer<TextureStitchEvent.Post>> TEXTURE_STITCH_POST_HOOKS = new ArrayList<>();

		@SubscribeEvent
		public void worldInit(Load evt) {
			if (evt.world != null && evt.world.isRemote) {
				for (Consumer<World> hook : WORLD_LOAD_HOOKS) {
					hook.accept(evt.world);
				}
			}
		}

		@SubscribeEvent
		public void worldUnload(Unload evt) {
			if (evt.world != null && evt.world.isRemote) {
				ImpactSeismic.seismic = 0.0F;
				Tom.shakeX = 0.0F;
				Tom.shakeY = 0.0F;
				Tom.fovM = 1.0F;
				for (Consumer<World> hook : WORLD_UNLOAD_HOOKS) {
					hook.accept(evt.world);
				}
			}
		}

		@SubscribeEvent
		public void chunkLoad(ChunkEvent.Load evt) {
			if (evt.world != null && evt.world.isRemote && evt.getChunk() != null) {
				for (Consumer<Chunk> hook : CHUNK_LOAD_HOOKS) {
					hook.accept(evt.getChunk());
				}
			}
		}

		@SubscribeEvent
		public void chunkUnload(ChunkEvent.Unload evt) {
			if (evt.world != null && evt.world.isRemote && evt.getChunk() != null) {
				for (Consumer<Chunk> hook : CHUNK_UNLOAD_HOOKS) {
					hook.accept(evt.getChunk());
				}
			}
		}

		@SubscribeEvent
		public void dammit(RenderGameOverlayEvent.Text debug) {
			for (Consumer<RenderGameOverlayEvent.Text> hook : DEBUG_TEXT_HOOKS) {
				hook.accept(debug);
			}
		}

		@SubscribeEvent
		public void textureStitchPost(TextureStitchEvent.Post evt) {
			for (Consumer<TextureStitchEvent.Post> hook : TEXTURE_STITCH_POST_HOOKS) {
				hook.accept(evt);
			}
		}
	}
}
