package com.ntmcursed.contents.worldgen.biomes.artificial;

import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.contents.worldgen.AddonBiome;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.net.CursedNet;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Artificial Digamma Crater biome with pitch-black sky/fog, blood rain support,
 * client-side {@link NullEntity} stalking hallucinations, and digamma backstab/schizo packets.
 */
public class DigammaCrater extends AddonBiome {
	public static final List<NullEntity> NULL_LIST = new ArrayList<NullEntity>();

	public static volatile Consumer<NullEntity> clientNullUpdateHook = null;
	public static volatile Function<NullEntity, EntityPlayer> clientLookTargetHook = null;
	public static volatile Consumer<Byte> clientPacketHook = null;

	public static boolean isDigammaBiome(BiomeGenBase biome) {
		if (CursedConfig.schizoMode) {
			return true;
		}
		return biome instanceof DigammaCrater;
	}

	public DigammaCrater(String resource) {
		super(195, resource, "Digamma Crater");
		this.setTemperatureRainfall(0.5F, 0.0F);
		this.setDisableRain();
		this.waterColorMultiplier = 0xFF0000;
		this.spawnableCreatureList.clear();

		this.postInit = new Runnable() {
			@Override
			public void run() {
				BiomeDictionary.registerBiomeType(DigammaCrater.this, Type.SWAMP, Type.WET);
			}
		};
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getSkyColorByTemp(float currentTemperature) {
		return 0;
	}

	@Override
	public int getFogColor() {
		return 0;
	}

	@Override
	public float getFogStart(float original) {
		return 0.0F;
	}

	@Override
	public float getFogEnd(float original) {
		return original * 0.4F;
	}

	@Override
	public int getBiomeGrassColorRaw() {
		return 0x666666;
	}

	@Override
	public int getBiomeFoliageColorRaw() {
		return 0x666666;
	}

	public static void sendBackstabToServer() {
		if (CursedNet.wrapper != null) {
			CursedNet.wrapper.sendToServer(new DigammaServerPacket(DigammaServerPacket.ACTION_BACKSTAB));
		}
	}

	public static void sendForceSchizoToServer() {
		if (CursedNet.wrapper != null) {
			CursedNet.wrapper.sendToServer(new DigammaServerPacket(DigammaServerPacket.ACTION_FORCE_SCHIZO));
		}
	}

	public static void sendForceSchizoToClient(EntityPlayerMP player) {
		if (CursedNet.wrapper != null && player != null) {
			CursedNet.wrapper.sendTo(new DigammaClientPacket(DigammaClientPacket.ACTION_FORCE_SCHIZO), player);
		}
	}

	public static class NullEntity extends EntityLiving {
		int timer = 0;

		public static class EntityAIWatchForever extends EntityAIBase {
			final EntityLiving self;

			public EntityAIWatchForever(EntityLiving self) {
				this.self = self;
			}

			@Override
			public boolean shouldExecute() {
				return true;
			}

			@Override
			public void updateTask() {
				if (self.worldObj != null && self.worldObj.isRemote && clientLookTargetHook != null && self instanceof NullEntity) {
					EntityPlayer player = clientLookTargetHook.apply((NullEntity) self);
					if (player != null) {
						self.getLookHelper().setLookPosition(
							player.posX,
							player.posY + player.getEyeHeight(),
							player.posZ,
							10.0F,
							(float) self.getVerticalFaceSpeed()
						);
					}
				}
			}
		}

		public NullEntity(World worldIn) {
			super(worldIn);
			this.tasks.addTask(0, new EntityAIWatchForever(this));
			this.renderDistanceWeight *= 10.0D;
			this.noClip = true;
		}

		@Override
		protected boolean isAIEnabled() {
			return true;
		}

		@Override
		public boolean isEntityInvulnerable() {
			return true;
		}

		@Override
		public boolean attackEntityFrom(DamageSource source, float amount) {
			return false;
		}

		@Override
		public boolean canBePushed() {
			return false;
		}

		@Override
		protected void collideWithEntity(Entity entity) { }

		@Override
		protected void collideWithNearbyEntities() { }

		@Override
		protected void fall(float distance) { }

		@Override
		protected boolean canDespawn() {
			return false;
		}

		@Override
		public void moveEntityWithHeading(float strafe, float forward) {
			// Zero-gravity hallucination entity stays stationary at its spawn coordinates
			this.motionX = 0.0D;
			this.motionY = 0.0D;
			this.motionZ = 0.0D;
		}

		public void tickAIOnClient() {
			this.updateAITasks();
		}

		@Override
		public void onUpdate() {
			super.onUpdate();
			if (worldObj == null) return;
			BiomeGenBase biome = worldObj.getBiomeGenForCoords(MathHelper.floor_double(posX), MathHelper.floor_double(posZ));
			if (!isDigammaBiome(biome)) {
				this.setDead();
				return;
			}
			if (worldObj.isRemote) {
				if (clientNullUpdateHook != null) {
					clientNullUpdateHook.accept(this);
				}
			} else {
				timer++;
				if (timer >= 20) {
					this.setDead();
				}
			}
		}
	}

	/**
	 * Client -> Server action packet for Digamma backstab damage and schizo digamma contamination.
	 */
	public static class DigammaServerPacket extends RecordablePacket {
		public static final byte ACTION_BACKSTAB = 0;
		public static final byte ACTION_FORCE_SCHIZO = 1;

		public byte action;

		public DigammaServerPacket() { }

		public DigammaServerPacket(byte action) {
			this.action = action;
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			this.action = buf.readByte();
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeByte(this.action);
		}

		public static class Handler implements IMessageHandler<DigammaServerPacket, IMessage> {
			@Override
			public IMessage onMessage(DigammaServerPacket message, MessageContext ctx) {
				if (ctx.side != Side.SERVER) return null;
				EntityPlayerMP player = ctx.getServerHandler().playerEntity;
				if (player == null) return null;
				if (message.action == ACTION_BACKSTAB) {
					player.setHealth(player.getHealth() - 4.0F);
					player.velocityChanged = false;
					if (CursedNet.wrapper != null) {
						CursedNet.wrapper.sendTo(new DigammaClientPacket(DigammaClientPacket.ACTION_BACKSTAB), player);
					}
				} else if (message.action == ACTION_FORCE_SCHIZO) {
					ContaminationUtil.contaminate(player, HazardType.DIGAMMA, ContaminationType.CREATIVE, 0.2F);
				}
				return null;
			}
		}
	}

	/**
	 * Server -> Client effect packet for Digamma backstab knockback and ForceSchizo trigger.
	 */
	public static class DigammaClientPacket extends RecordablePacket {
		public static final byte ACTION_BACKSTAB = 0;
		public static final byte ACTION_FORCE_SCHIZO = 1;

		public byte action;

		public DigammaClientPacket() { }

		public DigammaClientPacket(byte action) {
			this.action = action;
		}

		@Override
		protected void fromBits(LeafiaBuf buf) {
			this.action = buf.readByte();
		}

		@Override
		protected void toBits(LeafiaBuf buf) {
			buf.writeByte(this.action);
		}

		public static class Handler implements IMessageHandler<DigammaClientPacket, IMessage> {
			@Override
			public IMessage onMessage(final DigammaClientPacket message, MessageContext ctx) {
				if (ctx.side != Side.CLIENT || !FMLCommonHandler.instance().getSide().isClient()) return null;
				final Consumer<Byte> hook = clientPacketHook;
				if (hook != null) {
					CursedAddon.proxy.queueClientTask(new Runnable() {
						@Override
						public void run() {
							hook.accept(message.action);
						}
					});
				}
				return null;
			}
		}
	}
}
