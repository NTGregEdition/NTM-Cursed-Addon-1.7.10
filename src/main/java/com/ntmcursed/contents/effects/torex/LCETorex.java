package com.ntmcursed.contents.effects.torex;

import com.hbm.items.ModItems;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.dev.optimization.diagnosis.RecordablePacket;
import com.ntmcursed.llib.exceptions.messages.TextWarningLeafia;
import com.ntmcursed.llib.technical.LeafiaEase;
import com.ntmcursed.net.CursedNet;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/*
 * Toroidal Convection Simulation Explosion Effect
 * Tor                            Ex
 */
public class LCETorex extends Entity {
	static final Set<LCETorex> waitingTorexes = new HashSet<>();
	public static Entity bindMe = null;

	public boolean reachedPlayer = false;
	public boolean sound = true;

	public boolean calculationFinished = true;
	Entity boundEntity;
	UUID backupUUID;
	int subt = 0;

	public double initPosX;
	public double initPosY;
	public double initPosZ;
	boolean valid = false;

	public static final int DW_SCALE = 16;
	public static final int DW_TYPE = 17;

	public static final float animationSpeedShk = 6.0F;
	public static final float animationSpeedGeneral = 3.0F;

	public static final int firstCondenseHeight = 130;
	public static final int secondCondenseHeight = 170;
	public static final int blastWaveHeadstart = 5;
	public static final int maxCloudlets = 20000;

	// Nuke colors
	public static final double nr1 = 2.5D;
	public static final double ng1 = 1.3D;
	public static final double nb1 = 0.4D;
	public static final double nr2 = 0.1D;
	public static final double ng2 = 0.075D;
	public static final double nb2 = 0.05D;

	// Balefire colors
	public static final double br1 = 1.0D;
	public static final double bg1 = 2.0D;
	public static final double bb1 = 0.5D;
	public static final double br2 = 0.1D;
	public static final double bg2 = 0.1D;
	public static final double bb2 = 0.1D;

	public double coreHeight = 3.0D;
	public double convectionHeight = 3.0D;
	public double torusWidth = 3.0D;
	public double rollerSize = 1.0D;
	public double heat = 1.0D;
	public double heatScaled = 1.0D;
	public double scaleCurrent = 0.0D;
	public double scaleGrow = 0.0D;
	public double lastSpawnY = -1.0D;
	public ArrayList<Cloudlet> cloudlets = new ArrayList<>();
	public int maxAge = 1000;
	public float humidity = -1.0F;

	float animTick = 0.0F;
	int animTickI = 0;
	final LeafiaEase startBoostEase = new LeafiaEase(LeafiaEase.Ease.EXPO, LeafiaEase.Direction.O);

	private static volatile DebugMessageCallback debugMessageCallback = null;

	public interface DebugMessageCallback {
		void onDebugTick(LCETorex torex, boolean doSpawn, double simSpeed);
	}

	@SideOnly(Side.CLIENT)
	public static void initClientDebug() {
		debugMessageCallback = new DebugMessageCallback() {
			@Override
			public void onDebugTick(LCETorex torex, boolean doSpawn, double simSpeed) {
				EntityPlayer player = Minecraft.getMinecraft().thePlayer;
				if (player == null) return;
				ItemStack held = player.getHeldItem();
				if (held != null && held.getItem() == ModItems.wand_d) {
					player.addChatMessage(new ChatComponentText("spawn: " + doSpawn));
					player.addChatMessage(new ChatComponentText("height: " + torex.coreHeight));
					player.addChatMessage(new ChatComponentText("width: " + torex.torusWidth));
					player.addChatMessage(new ChatComponentText("scale: " + torex.scaleCurrent));
					player.addChatMessage(new ChatComponentText("sim: " + simSpeed));
				}
			}
		};
	}

	public LCETorex(World world) {
		super(world);
		this.setSize(20.0F, 40.0F);
		this.isImmuneToFire = true;
		this.ignoreFrustumCheck = true;
	}

	@Override
	protected void entityInit() {
		this.dataWatcher.addObject(DW_SCALE, Float.valueOf(1.0F));
		this.dataWatcher.addObject(DW_TYPE, Byte.valueOf((byte) 0));
	}

	public boolean isValid() {
		return valid;
	}

	protected void assignUUID(UUID uuid) {
		this.entityUniqueID = uuid;
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		if (nbt.hasKey("scale")) {
			setScale(nbt.getFloat("scale"));
		}
		if (nbt.hasKey("type")) {
			this.dataWatcher.updateObject(DW_TYPE, Byte.valueOf(nbt.getByte("type")));
		}
		if (nbt.hasKey("sound")) {
			sound = nbt.getBoolean("sound");
		}
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		nbt.setFloat("scale", this.dataWatcher.getWatchableObjectFloat(DW_SCALE));
		nbt.setByte("type", this.dataWatcher.getWatchableObjectByte(DW_TYPE));
		nbt.setBoolean("sound", this.sound);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean isInRangeToRenderDist(double distance) {
		return true;
	}

	private static double clampedLerp(double a, double b, double t) {
		return a + MathHelper.clamp_double(t, 0.0D, 1.0D) * (b - a);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void onUpdate() {
		this.motionX = 0.0D;
		this.motionY = 0.0D;
		this.motionZ = 0.0D;
		boolean nope = this.addedToChunk;
		if (nope) {
			if (!worldObj.isRemote) {
				this.setDead();
				for (EntityPlayer player : (List<EntityPlayer>) worldObj.playerEntities) {
					player.addChatMessage(new TextWarningLeafia("Please summon entity_effect_torex only by /hbmleaf torex!"));
				}
			}
		}
		if (worldObj.isRemote && !valid) {
			this.setDead();
		}
		if (!nope) {
			if (!worldObj.isRemote) {
				if (boundEntity != null) {
					if (!boundEntity.isDead) {
						subt++;
						calculationFinished = false;
						animTickI = 0;
					} else {
						if (!calculationFinished) {
							if (animTickI++ < 40) {
								calculationFinished = true;
							}
							TorexFinishPacket packet = new TorexFinishPacket();
							packet.uuid = this.getUniqueID();
							CursedNet.wrapper.sendToAll(packet);
						}
					}
				}
			} else {
				animTick = this.ticksExisted * animationSpeedGeneral;
				animTickI = (int) animTick;

				double s = this.getScale();
				double cs = 1.5D;
				if (this.ticksExisted == 1) {
					this.setScale((float) s);
				}

				if (humidity == -1.0F) {
					humidity = worldObj.getBiomeGenForCoords(MathHelper.floor_double(initPosX), MathHelper.floor_double(initPosZ)).rainfall;
				}

				if (lastSpawnY == -1.0D) {
					lastSpawnY = initPosY - 3.0D;
				}

				int spawnTarget = Math.max(worldObj.getHeightValue(MathHelper.floor_double(initPosX), MathHelper.floor_double(initPosZ)) - 3, 1);
				double moveSpeed = 0.5D;

				if (Math.abs(spawnTarget - lastSpawnY) < moveSpeed) {
					lastSpawnY = spawnTarget;
				} else {
					lastSpawnY += moveSpeed * Math.signum(spawnTarget - lastSpawnY);
				}

				double range = (torusWidth - rollerSize) * 0.5D;
				double simSpeed = getSimulationSpeed();
				int lifetime = Math.min((int) Math.pow(Math.min(this.ticksExisted, 1200), 2) + 200, (maxAge + subt) - this.ticksExisted + 200);
				boolean doSpawn = worldObj.rand.nextInt(Math.max(0, (int) Math.floor(1.0D / Math.max(simSpeed, 0.001D) - 0.25D)) + 1) == 0;
				int spawnCount = doSpawn ? (int) (Math.ceil(simSpeed - 0.1D) * 2.0D * (getType() == 3 ? 5 : 1)) : 0;

				for (int i = 0; i < spawnCount; i++) {
					if (getType() != 3) {
						double x = initPosX + rand.nextGaussian() * range;
						double z = initPosZ + rand.nextGaussian() * range;
						Cloudlet cloud = new Cloudlet(x, lastSpawnY, z, (float) (rand.nextDouble() * 2.0D * Math.PI), 0, lifetime);
						cloud.setScale(
							(float) (Math.sqrt(s) * 3.0D + scaleCurrent * s),
							(float) (Math.sqrt(s) * 3.0D + scaleGrow * animationSpeedGeneral * cs * s),
							(float) (Math.sqrt(s) * 3.0D + scaleGrow * cs * s)
						);
						cloudlets.add(cloud);
					} else {
						SequencedCloudlet cloud = new SequencedCloudlet(
							rand.nextDouble() * Math.PI * 2.0D,
							initPosX, initPosY, initPosZ,
							(float) (rand.nextDouble() * 2.0D * Math.PI), 0, (int) ((3.14D * 2.0D) / 4.0D * 20.0D * 4.0D)
						);
						cloud.setScale(
							(float) (Math.sqrt(s) * 3.0D + scaleCurrent * s) / 2.0F,
							(float) (Math.sqrt(s) * 3.0D + scaleGrow * animationSpeedGeneral * cs * s) / 2.0F,
							(float) (Math.sqrt(s) * 3.0D + scaleGrow * cs * s) / 2.0F
						);
						cloud.type = TorexType.ENDOTHERMIC;
						cloud.param0 = rand.nextDouble() + 0.75D;
						cloudlets.add(cloud);
					}
				}
				if (getType() == 3) {
					int pillarCount = doSpawn ? (int) (Math.ceil(simSpeed - 0.1D) * 2.0D * 6.0D) : 0;
					for (int i = 0; i < pillarCount; i++) {
						SequencedCloudlet cloud = new SequencedCloudlet(
							rand.nextDouble() * Math.PI * 2.0D,
							initPosX, initPosY, initPosZ,
							(float) (rand.nextDouble() * 2.0D * Math.PI), 0, (int) ((Math.sqrt(s) * 3.0D + scaleCurrent * s) * 15.0D + 25.0D)
						);
						cloud.setScale((float) (Math.sqrt(s) * 3.0D + scaleCurrent * s), 0.0F);
						cloud.type = TorexType.ENDOTHERMIC_PILLAR;
						cloud.param0 = rand.nextDouble() * 0.15D + 0.6D;
						cloud.param1 = rand.nextDouble() * 0.75D + 0.5D;
						cloudlets.add(cloud);
					}
				}

				if (this.ticksExisted < 120 * s) {
					worldObj.lastLightningBolt = 2;
				}
				double tickOffset = getScale() * 15.0D * 3.65D;
				double ticksExistedO = ticksExisted - tickOffset;
				int animTickIO = animTickI - (int) tickOffset;

				if (this.ticksExisted * animationSpeedShk < 150.0D + tickOffset * animationSpeedShk && this.ticksExisted > tickOffset) {
					int cloudCount = Math.min((int) (ticksExistedO * animationSpeedShk) * 2, 300);
					int shockLife = Math.max(400 - (int) (ticksExistedO * animationSpeedShk) * 20, 50);

					for (int i = 0; i < cloudCount; i++) {
						Vec3 vec = Vec3.createVectorHelper((ticksExistedO + rand.nextDouble() * 2.0D) * 1.5D * animationSpeedShk, 0.0D, 0.0D);
						float rot = (float) (Math.PI * 2.0D * rand.nextDouble());
						vec.rotateAroundY(rot);
						this.cloudlets.add(
							new Cloudlet(
								vec.xCoord + initPosX,
								worldObj.getHeightValue((int) (vec.xCoord + initPosX) + 1, (int) (vec.zCoord + initPosZ)),
								vec.zCoord + initPosZ,
								rot, 0, shockLife, TorexType.SHOCK
							)
							.setScale((float) s * 5.0F * 2.0F, (float) s * 2.0F * 2.0F)
							.setMotion(MathHelper.clamp_double(0.25D * (int) (ticksExistedO * animationSpeedShk) - 5.0D, 0.0D, 1.0D))
						);
					}
				}

				if (this.ticksExisted < 200 && getType() != 3) {
					lifetime *= s;
					for (int i = 0; i < 2; i++) {
						Cloudlet cloud = new Cloudlet(initPosX, initPosY + coreHeight, initPosZ, (float) (rand.nextDouble() * 2.0D * Math.PI), 0, lifetime, TorexType.RING);
						cloud.setScale(
							1.0F + (float) scaleCurrent * 0.0025F * (float) (cs * s),
							1.0F + animTick * 0.0025F * 5.0F * (float) (cs * s),
							1.0F + this.ticksExisted * 0.0025F * 5.0F * (float) (cs * s)
						);
						cloudlets.add(cloud);
					}
				}

				if (this.humidity > 0.0F && animTick < 220.0F + tickOffset && animTick > tickOffset) {
					spawnCondensationClouds(animTickIO, this.humidity, firstCondenseHeight, 80, 4, s, cs);
					spawnCondensationClouds(animTickIO, this.humidity, secondCondenseHeight, 80, 2, s, cs);
				}

				Iterator<Cloudlet> it = cloudlets.iterator();
				while (it.hasNext()) {
					Cloudlet c = it.next();
					if (c.isDead) {
						it.remove();
					} else {
						c.update();
					}
				}

				if (getType() != 3) {
					coreHeight += 0.15D / (Math.max(this.ticksExisted - 240, 0) / (Math.pow(s, 0.6D) * 1.6D) * 1.75D + 1.0D);
				}
				torusWidth += 0.05D / (Math.max(this.ticksExisted - 300, 0) / (Math.pow(s, 0.6D) * 1.75D) * 1.75D + 1.0D);
				rollerSize = torusWidth * 0.35D;
				convectionHeight = coreHeight + rollerSize;
				scaleCurrent += (0.0025D * simSpeed) / (Math.max(this.ticksExisted - 300, 0) / (Math.pow(s, 0.6D) * 1.45D) * 1.75D + 1.0D);
				scaleGrow += (0.0025D * 6.0D) / (Math.max(this.ticksExisted - 600, 0) / 350.0D + 1.0D);

				int maxHeat = (int) (50.0D * s * s);
				if (this.getType() == 3) {
					maxHeat *= 2;
				}
				heat = maxHeat - Math.pow((maxHeat * (double) (this.ticksExisted - subt)) / maxAge, 0.6D);
				heatScaled = (maxHeat - Math.pow((maxHeat * (double) this.ticksExisted) / maxAge, 0.6D)) / maxHeat;

				if (debugMessageCallback != null) {
					debugMessageCallback.onDebugTick(this, doSpawn, simSpeed);
				}
			}
		}

		if (this.ticksExisted - subt > maxAge) {
			this.setDead();
		}
		if (worldObj.isRemote && waitingTorexes.contains(this) && this.isDead) {
			waitingTorexes.remove(this);
		}
	}

	public void spawnCondensationClouds(int age, float humidity, int height, int count, int spreadAngle, double s, double cs) {
		if (age <= 0) return;
		if ((initPosY + age) > height) {
			int total = (int) (5.0F * humidity * count / (double) spreadAngle);
			for (int i = 0; i < total; i++) {
				for (int j = 1; j < spreadAngle; j++) {
					float angle = (float) (Math.PI * 2.0D * rand.nextDouble());
					Vec3 vec = Vec3.createVectorHelper(0.0D, age, 0.0D);
					double ratio = MathHelper.clamp_double((height - initPosY) / (double) age, -1.0D, 1.0D);
					vec.rotateAroundZ((float) Math.acos(ratio) + (float) Math.toRadians(humidity * humidity * 90.0F * j * (0.1D * rand.nextDouble() - 0.05D)));
					vec.rotateAroundY(angle);
					Cloudlet cloud = new Cloudlet(initPosX + vec.xCoord, initPosY + vec.yCoord, initPosZ + vec.zCoord, angle, 0, (int) ((20 + age / 10) * (1.0D + rand.nextDouble() * 0.1D)), TorexType.CONDENSATION);
					cloud.setScale(3.0F * (float) (cs * s), 4.0F * (float) (cs * s));
					cloudlets.add(cloud);
				}
			}
		}
	}

	public LCETorex setScale(float scale) {
		this.dataWatcher.updateObject(DW_SCALE, Float.valueOf(scale));
		this.coreHeight = this.coreHeight * scale;
		this.convectionHeight = this.convectionHeight * scale;
		this.torusWidth = this.torusWidth * scale;
		this.rollerSize = this.rollerSize * scale;
		this.maxAge = (int) (45 * 20 * scale);
		return this;
	}

	public LCETorex setType(int type) {
		this.dataWatcher.updateObject(DW_TYPE, Byte.valueOf((byte) type));
		return this;
	}

	public double getScale() {
		return this.dataWatcher.getWatchableObjectFloat(DW_SCALE);
	}

	public byte getType() {
		return this.dataWatcher.getWatchableObjectByte(DW_TYPE);
	}

	public double getSimulationSpeed() {
		int life = this.ticksExisted - subt;
		int pauseTick = (int) (maxAge * 0.25D);
		int slowTick = (int) (maxAge * 0.75D);
		if (!this.calculationFinished && (this.ticksExisted >= pauseTick)) {
			subt = this.ticksExisted - pauseTick;
			life = pauseTick;
		}
		double out = 1.0D;
		if (life >= slowTick) {
			out *= clampedLerp(1.0D, 0.0D, (life - slowTick) / (float) Math.max(1, maxAge - slowTick));
		}
		double startBoostDuration = 20.0D * 10.0D;
		int slowStart = 20 * 30;
		double slowDuration = 20.0D * 180.0D;
		if (this.ticksExisted <= startBoostDuration) {
			out *= startBoostEase.get(this.ticksExisted / startBoostDuration, MathHelper.clamp_double((this.getScale() - 0.5D) * 2.0D / 3.0D + 1.0D, 1.0D, 2.0D), 1.0D, true);
		} else if (this.ticksExisted >= slowStart) {
			out *= clampedLerp(1.0D, 0.25D, (this.ticksExisted - slowStart) / slowDuration);
		}
		return out;
	}

	public float getAlpha() {
		int fadeOut = maxAge * 3 / 4;
		int life = ticksExisted - subt;
		if (life > fadeOut) {
			float fac = (float) (life - fadeOut) / (float) Math.max(1, maxAge - fadeOut);
			return 1.0F - fac;
		}
		return 1.0F;
	}

	public Vec3 getInterpColor(double interp, byte type) {
		if (type == 0) {
			return Vec3.createVectorHelper(nr2 + (nr1 - nr2) * interp, ng2 + (ng1 - ng2) * interp, nb2 + (nb1 - nb2) * interp);
		}
		if (type == 2) {
			return Vec3.createVectorHelper(bg2 + (bg1 - bg2) * interp, bb2 + (bb1 - bb2) * interp, bb2 + (bb1 - bb2) * interp);
		}
		if (type == 3) {
			return Vec3.createVectorHelper(nb2 + (nb1 - nb2) * interp, ng2 + (ng1 - ng2) * interp, nr2 + (nr1 - nr2) * interp);
		}
		return Vec3.createVectorHelper(br2 + (br1 - br2) * interp, bg2 + (bg1 - bg2) * interp, bb2 + (bb1 - bb2) * interp);
	}

	public class SequencedCloudlet extends Cloudlet {
		public double theta;
		public boolean first = true;
		public double t = 0.0D;
		public double param0 = 1.0D;
		public double param1 = 1.0D;

		public SequencedCloudlet(double theta, double initPosX, double initPosY, double initPosZ, float angle, int age, int maxAge) {
			super(initPosX, initPosY, initPosZ, angle, age, maxAge);
			this.theta = theta;
		}

		public SequencedCloudlet(double theta, double initPosX, double initPosY, double initPosZ, float angle, int age, int maxAge, TorexType type) {
			super(initPosX, initPosY, initPosZ, angle, age, maxAge, type);
			this.theta = theta;
		}

		@Override
		public void update() {
			age++;
			this.curScale += clampedLerp(1.0D, 0.0D, (LCETorex.this.ticksExisted - 600) / 1200.0D)
				/ this.growDiv
				* clampedLerp(this.growingScaleEnd, this.growingScale, LCETorex.this.heatScaled);
			if (age > cloudletLife) {
				this.isDead = true;
			}
			this.prevPosX = this.initPosX;
			this.prevPosY = this.initPosY;
			this.prevPosZ = this.initPosZ;

			double alpha = 0.0D;
			double beta = 0.0D;
			double mul = scaleCurrent * 13.0D;
			switch (type) {
				case ENDOTHERMIC:
					t += 1.0D / 20.0D * 4.0D * getSimulationSpeed();
					double a = Math.cos(t) - 1.0D;
					double b = Math.sin(t);
					alpha = a;
					beta = b;
					if (beta < 0.0D) {
						double sign = Math.signum(alpha);
						alpha = Math.pow(Math.abs(alpha / 2.0D), 0.45D) * sign * 2.0D;
					}
					beta = (b * 0.45D + Math.pow(Math.max(0.0D, -alpha / 2.0D), 1.5D)) / 2.0D * param0;
					break;
				case ENDOTHERMIC_PILLAR:
					t += 1.0D / Math.max(1, cloudletLife - 20) * getSimulationSpeed();
					if (t < 1.0D) {
						alpha = (1.0D - param0 + t * param0) * param1;
						beta = t;
					} else {
						double t1 = (age - cloudletLife + 20) / 20.0D;
						double ma = Math.cos(t1 * Math.PI) / 2.0D + 0.5D;
						double mb = Math.sin(t1 * Math.PI);
						alpha = 1.0D * ma * param1;
						beta = (ma > 0.5D) ? (t + 0.1D * mb) : ((t + 0.1D) * mb);
					}
					beta *= 1.9D;
					break;
				default:
					break;
			}
			initPosX = LCETorex.this.initPosX + alpha * Math.cos(theta) * mul;
			initPosZ = LCETorex.this.initPosZ + alpha * Math.sin(theta) * mul;
			initPosY = LCETorex.this.initPosY + beta * mul;
			if (first) {
				this.prevPosX = this.initPosX;
				this.prevPosY = this.initPosY;
				this.prevPosZ = this.initPosZ;
			}
			first = false;
			this.updateColor();
		}
	}

	public class Cloudlet {
		public double initPosX;
		public double initPosY;
		public double initPosZ;
		public double prevPosX;
		public double prevPosY;
		public double prevPosZ;
		public double motionX;
		public double motionY;
		public double motionZ;
		public int age;
		public int cloudletLife;
		public float angle;
		public boolean isDead = false;
		float rangeMod = 1.0F;
		public float colorMod = 1.0F;
		public Vec3 color;
		public Vec3 prevColor;
		public TorexType type;
		public float startingScale = 3.0F;
		public float growingScale = 5.0F;
		public float growingScaleEnd = 5.0F;
		public double curScale = 0.0D;
		public double growDiv = 1.0D;

		public double motionMult = 1.0D;
		public double motionConvectionMult = 0.5D;
		public double motionLiftMult = 0.625D;
		public double motionRingMult = 0.5D;
		public double motionCondensationMult = 1.0D;
		public double motionShockwaveMult = 1.0D;

		public Cloudlet(double initPosX, double initPosY, double initPosZ, float angle, int age, int maxAge) {
			this(initPosX, initPosY, initPosZ, angle, age, Math.min(maxAge, age + (int) (2400 / Math.max(getSimulationSpeed(), 0.001D))), TorexType.STANDARD);
			this.growDiv = Math.max(1, maxAge);
		}

		public Cloudlet(double initPosX, double initPosY, double initPosZ, float angle, int age, int maxAge, TorexType type) {
			this.initPosX = initPosX;
			this.initPosY = initPosY;
			this.initPosZ = initPosZ;
			this.prevPosX = initPosX;
			this.prevPosY = initPosY;
			this.prevPosZ = initPosZ;
			this.age = age;
			this.cloudletLife = maxAge;
			this.angle = angle;
			this.rangeMod = 0.3F + rand.nextFloat() * 0.7F;
			this.colorMod = 0.8F + rand.nextFloat() * 0.2F;
			this.type = type;
			this.growDiv = Math.max(1, maxAge);
			this.updateColor();
			this.prevColor = this.color;
		}

		public void update() {
			age++;
			this.curScale += clampedLerp(1.0D, 0.0D, (LCETorex.this.ticksExisted - 600) / 1200.0D)
				/ this.growDiv
				* clampedLerp(this.growingScaleEnd, this.growingScale, LCETorex.this.heatScaled);

			if (age > cloudletLife) {
				this.isDead = true;
			}

			this.prevPosX = this.initPosX;
			this.prevPosY = this.initPosY;
			this.prevPosZ = this.initPosZ;

			Vec3 simPos = Vec3.createVectorHelper(LCETorex.this.initPosX - this.initPosX, 0.0D, LCETorex.this.initPosZ - this.initPosZ);
			double simPosX = LCETorex.this.initPosX + simPos.lengthVector();
			double simPosZ = LCETorex.this.initPosZ;

			double mult = this.motionMult;
			if (this.type.isMainEffect) {
				mult *= getSimulationSpeed();
			}
			switch (this.type) {
				case STANDARD:
					Vec3 convection = getConvectionMotion(simPosX, simPosZ);
					Vec3 lift = getLiftMotion(simPosX, simPosZ);
					double factor = MathHelper.clamp_double((this.initPosY - LCETorex.this.initPosY) / Math.max(1.0E-4D, LCETorex.this.coreHeight), 0.0D, 1.0D);
					this.motionX = convection.xCoord * factor + lift.xCoord * (1.0D - factor);
					this.motionY = convection.yCoord * factor + lift.yCoord * (1.0D - factor);
					this.motionZ = convection.zCoord * factor + lift.zCoord * (1.0D - factor);
					break;
				case RING:
					Vec3 ringMotion = getRingMotion(simPosX, simPosZ);
					this.motionX = ringMotion.xCoord;
					this.motionY = ringMotion.yCoord;
					this.motionZ = ringMotion.zCoord;
					break;
				case CONDENSATION:
					Vec3 condMotion = getCondensationMotion();
					this.motionX = condMotion.xCoord;
					this.motionY = condMotion.yCoord;
					this.motionZ = condMotion.zCoord;
					break;
				case SHOCK:
					Vec3 shockMotion = getShockwaveMotion();
					this.motionX = shockMotion.xCoord;
					this.motionY = shockMotion.yCoord;
					this.motionZ = shockMotion.zCoord;
					break;
				default:
					break;
			}

			this.initPosX += this.motionX * mult;
			this.initPosY += this.motionY * mult;
			this.initPosZ += this.motionZ * mult;

			this.updateColor();
		}

		public Vec3 getCondensationMotion() {
			Vec3 delta = Vec3.createVectorHelper(initPosX - LCETorex.this.initPosX, 0.0D, initPosZ - LCETorex.this.initPosZ).normalize();
			double speed = motionCondensationMult * LCETorex.this.getScale() * 0.125D * animationSpeedGeneral;
			delta.xCoord *= speed;
			delta.yCoord = 0.0D;
			delta.zCoord *= speed;
			return delta;
		}

		public Vec3 getShockwaveMotion() {
			Vec3 delta = Vec3.createVectorHelper(initPosX - LCETorex.this.initPosX, 0.0D, initPosZ - LCETorex.this.initPosZ).normalize();
			double speed = motionShockwaveMult * LCETorex.this.getScale() * 0.25D * animationSpeedShk;
			delta.xCoord *= speed;
			delta.yCoord = 0.0D;
			delta.zCoord *= speed;
			return delta;
		}

		public Vec3 getRingMotion(double simPosX, double simPosZ) {
			if (simPosX > LCETorex.this.initPosX + torusWidth * 2.0D) {
				return Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
			}
			Vec3 torusPos = Vec3.createVectorHelper(
				LCETorex.this.initPosX + torusWidth,
				LCETorex.this.initPosY + coreHeight * 0.35D,
				LCETorex.this.initPosZ
			);
			Vec3 delta = Vec3.createVectorHelper(torusPos.xCoord - simPosX, torusPos.yCoord - this.initPosY, torusPos.zCoord - simPosZ);
			double roller = LCETorex.this.rollerSize * this.rangeMod * 0.25D;
			double dist = delta.lengthVector() / Math.max(1.0E-4D, roller) - 1.0D;
			double func = 1.0D - Math.pow(Math.E, -dist);
			float angle = (float) (func * Math.PI * 0.5D);
			double safeDist = Math.abs(dist) < 1.0E-5D ? 1.0E-5D : dist;
			Vec3 rot = Vec3.createVectorHelper(-delta.xCoord / safeDist, -delta.yCoord / safeDist, -delta.zCoord / safeDist);
			rot.rotateAroundZ(angle);
			Vec3 motion = Vec3.createVectorHelper(
				torusPos.xCoord + rot.xCoord - simPosX,
				torusPos.yCoord + rot.yCoord - this.initPosY,
				torusPos.zCoord + rot.zCoord - simPosZ
			).normalize();
			motion.rotateAroundY(this.angle);
			double speed = motionRingMult * 0.5D * animationSpeedGeneral;
			motion.xCoord *= speed;
			motion.yCoord *= speed;
			motion.zCoord *= speed;
			return motion;
		}

		public Vec3 getConvectionMotion(double simPosX, double simPosZ) {
			if (simPosX > LCETorex.this.initPosX + torusWidth * 2.0D) {
				return Vec3.createVectorHelper(0.0D, 0.0D, 0.0D);
			}
			Vec3 torusPos = Vec3.createVectorHelper(
				LCETorex.this.initPosX + torusWidth,
				LCETorex.this.initPosY + coreHeight,
				LCETorex.this.initPosZ
			);
			Vec3 delta = Vec3.createVectorHelper(torusPos.xCoord - simPosX, torusPos.yCoord - this.initPosY, torusPos.zCoord - simPosZ);
			double roller = LCETorex.this.rollerSize * this.rangeMod;
			double dist = delta.lengthVector() / Math.max(1.0E-4D, roller) - 1.0D;
			double func = 1.0D - Math.pow(Math.E, -dist);
			float angle = (float) (func * Math.PI * 0.5D);
			double safeDist = Math.abs(dist) < 1.0E-5D ? 1.0E-5D : dist;
			Vec3 rot = Vec3.createVectorHelper(-delta.xCoord / safeDist, -delta.yCoord / safeDist, -delta.zCoord / safeDist);
			rot.rotateAroundZ(angle);
			Vec3 motion = Vec3.createVectorHelper(
				torusPos.xCoord + rot.xCoord - simPosX,
				torusPos.yCoord + rot.yCoord - this.initPosY,
				torusPos.zCoord + rot.zCoord - simPosZ
			).normalize();
			motion.rotateAroundY(this.angle);
			motion.xCoord *= motionConvectionMult;
			motion.yCoord *= motionConvectionMult;
			motion.zCoord *= motionConvectionMult;
			return motion;
		}

		public Vec3 getLiftMotion(double simPosX, double simPosZ) {
			double scale = MathHelper.clamp_double(1.0D - (simPosX - (LCETorex.this.initPosX + torusWidth)), 0.0D, 1.0D) * motionLiftMult;
			Vec3 motion = Vec3.createVectorHelper(
				LCETorex.this.initPosX - this.initPosX,
				(LCETorex.this.initPosY + convectionHeight) - this.initPosY,
				LCETorex.this.initPosZ - this.initPosZ
			).normalize();
			motion.xCoord *= scale * animationSpeedGeneral;
			motion.yCoord *= scale * animationSpeedGeneral;
			motion.zCoord *= scale * animationSpeedGeneral;
			return motion;
		}

		public void updateColor() {
			this.prevColor = this.color;
			double exX = LCETorex.this.initPosX;
			double exY = LCETorex.this.initPosY + LCETorex.this.coreHeight;
			double exZ = LCETorex.this.initPosZ;

			double distX = exX - initPosX;
			double distY = exY - initPosY;
			double distZ = exZ - initPosZ;

			double distSq = distX * distX + distY * distY + distZ * distZ;
			distSq /= this.type == TorexType.SHOCK ? LCETorex.this.heat * 3.0D : LCETorex.this.heat;

			double div = 2.5D - Math.min(1.0D, LCETorex.this.getScale() / 5.0D) * 1.5D;
			double col = 2.0D / Math.max(distSq / div, 1.0D);

			this.color = LCETorex.this.getInterpColor(col, LCETorex.this.getType());
		}

		public Vec3 getInterpPos(float interp) {
			return Vec3.createVectorHelper(
				this.prevPosX + (this.initPosX - this.prevPosX) * interp,
				this.prevPosY + (this.initPosY - this.prevPosY) * interp,
				this.prevPosZ + (this.initPosZ - this.prevPosZ) * interp
			);
		}

		public Vec3 getInterpColor(float interp) {
			if (this.type == TorexType.CONDENSATION) {
				return Vec3.createVectorHelper(1.0F, 1.0F, 1.0F);
			}
			double greying = (this.type == TorexType.RING) ? 0.05D : 0.0D;
			return Vec3.createVectorHelper(
				(prevColor.xCoord + (color.xCoord - prevColor.xCoord) * interp) + greying,
				(prevColor.yCoord + (color.yCoord - prevColor.yCoord) * interp) + greying,
				(prevColor.zCoord + (color.zCoord - prevColor.zCoord) * interp) + greying
			);
		}

		public float getAlpha() {
			float alpha = (1.0F - ((float) age / (float) Math.max(1, cloudletLife))) * LCETorex.this.getAlpha();
			if (this.type == TorexType.CONDENSATION) alpha *= 0.25F;
			return MathHelper.clamp_float(alpha, 0.0001F, 1.0F);
		}

		public float getScale() {
			return startingScale + (float) curScale;
		}

		public Cloudlet setScale(float start, float grow, float growEnd) {
			this.startingScale = start;
			this.growingScale = grow;
			this.growingScaleEnd = growEnd;
			return this;
		}

		public Cloudlet setScale(float start, float grow) {
			return setScale(start, grow, grow);
		}

		public Cloudlet setMotion(double mult) {
			this.motionMult = mult;
			return this;
		}
	}

	public enum TorexType {
		STANDARD(true),
		RING(true),
		CONDENSATION(false),
		SHOCK(false),
		ENDOTHERMIC(true),
		ENDOTHERMIC_PILLAR(true);

		public final boolean isMainEffect;

		TorexType(boolean isMain) {
			this.isMainEffect = isMain;
		}
	}

	public static void spawnTorex(World world, LCETorex torex) {
		if (torex.boundEntity == null && bindMe != null) {
			if (!bindMe.isDead && bindMe.ticksExisted < 10) {
				if (bindMe.dimension == torex.dimension && bindMe.getDistanceSq(torex.posX, torex.posY, torex.posZ) < 2.25D) {
					torex.boundEntity = bindMe;
					bindMe = null;
				}
			} else {
				bindMe = null;
			}
		}
		torex.initPosX = torex.posX;
		torex.initPosY = torex.posY;
		torex.initPosZ = torex.posZ;
		torex.valid = true;
		world.weatherEffects.add(torex);

		TorexPacket packet = new TorexPacket();
		packet.entityId = torex.getEntityId();
		packet.uuid = torex.getUniqueID();
		packet.x = torex.initPosX;
		packet.y = torex.initPosY;
		packet.z = torex.initPosZ;
		torex.calculationFinished = torex.boundEntity == null;
		packet.doWait = torex.boundEntity != null;
		NBTTagCompound nbt = new NBTTagCompound();
		torex.writeEntityToNBT(nbt);
		packet.nbt = nbt;
		double amp = torex.getScale() * 100.0D;
		packet.range = 200.0D + amp + Math.pow(amp, 0.8D) * 16.0D;
		CursedNet.wrapper.sendToDimension(packet, torex.dimension);
	}

	public static void statFac(World world, double x, double y, double z, float scale) {
		statFac(world, x, y, z, scale, true);
	}

	public static void statFac(World world, double x, double y, double z, float scale, boolean sound) {
		scale = (float) Math.min(Math.pow(scale / 10.0D, 0.9D) * 10.0D, scale);
		LCETorex torex = new LCETorex(world).setScale(MathHelper.clamp_float(scale * 0.01F, 0.25F, 5.0F));
		torex.setPosition(x, y, z);
		torex.sound = sound;
		spawnTorex(world, torex);
	}

	public static void statFacBale(World world, double x, double y, double z, float scale) {
		statFacBale(world, x, y, z, scale, true);
	}

	public static void statFacEndo(World world, double x, double y, double z, float scale) {
		statFacEndo(world, x, y, z, scale, true);
	}

	public static void statFacBale(World world, double x, double y, double z, float scale, boolean sound) {
		LCETorex torex = new LCETorex(world).setScale(MathHelper.clamp_float(scale * 0.01F, 0.25F, 5.0F)).setType(1);
		torex.setPosition(x, y, z);
		torex.sound = sound;
		spawnTorex(world, torex);
	}

	public static void statFacEndo(World world, double x, double y, double z, float scale, boolean sound) {
		LCETorex torex = new LCETorex(world).setScale(MathHelper.clamp_float(scale * 0.01F, 0.25F, 5.0F)).setType(3);
		torex.setPosition(x, y, z);
		torex.sound = sound;
		spawnTorex(world, torex);
	}

	public static void statFacDigamma(World world, double x, double y, double z, float scale) {
		statFacDigamma(world, x, y, z, scale, true);
	}

	public static void statFacDigamma(World world, double x, double y, double z, float scale, boolean sound) {
		LCETorex torex = new LCETorex(world).setScale(MathHelper.clamp_float(scale * 0.01F, 0.25F, 5.0F)).setType(2);
		torex.setPosition(x, y, z);
		torex.sound = sound;
		spawnTorex(world, torex);
	}

	public static class TorexFinishPacket extends RecordablePacket {
		private static volatile Consumer<TorexFinishPacket> clientHandler = null;
		public UUID uuid;

		@Override
		public void fromBits(LeafiaBuf buf) {
			this.uuid = new UUID(buf.readLong(), buf.readLong());
		}

		@Override
		public void toBits(LeafiaBuf buf) {
			buf.writeLong(uuid.getMostSignificantBits());
			buf.writeLong(uuid.getLeastSignificantBits());
		}

		@SideOnly(Side.CLIENT)
		private static final class ClientHandler {
			static {
				clientHandler = new Consumer<TorexFinishPacket>() {
					@Override
					public void accept(TorexFinishPacket msg) {
						for (LCETorex torex : waitingTorexes) {
							if (torex.getUniqueID().equals(msg.uuid) || (torex.backupUUID != null && torex.backupUUID.equals(msg.uuid))) {
								torex.calculationFinished = true;
								waitingTorexes.remove(torex);
								break;
							}
						}
					}
				};
			}
		}

		public static class Handler implements IMessageHandler<TorexFinishPacket, IMessage> {
			@Override
			public IMessage onMessage(final TorexFinishPacket message, MessageContext ctx) {
				if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) return null;
				Consumer<TorexFinishPacket> consumer = clientHandler;
				if (consumer == null) {
					try {
						Class.forName(TorexFinishPacket.class.getName() + "$ClientHandler");
						consumer = clientHandler;
					} catch (ClassNotFoundException ignored) {
						return null;
					}
				}
				if (consumer == null) return null;
				final Consumer<TorexFinishPacket> active = consumer;
				CursedAddon.proxy.queueClientTask(new Runnable() {
					@Override
					public void run() {
						active.accept(message);
					}
				});
				return null;
			}
		}
	}

	public static class TorexPacket extends RecordablePacket {
		private static volatile Consumer<TorexPacket> clientHandler = null;

		public int entityId;
		public double x;
		public double y;
		public double z;
		public NBTTagCompound nbt;
		public double range = 0.0D;
		public UUID uuid;
		public boolean doWait;

		@Override
		public void fromBits(LeafiaBuf buf) {
			this.entityId = buf.readInt();
			this.uuid = new UUID(buf.readLong(), buf.readLong());
			this.x = buf.readDouble();
			this.y = buf.readDouble();
			this.z = buf.readDouble();
			this.doWait = buf.readBoolean();
			this.nbt = buf.readNBT();
			this.range = buf.readDouble();
		}

		@Override
		public void toBits(LeafiaBuf buf) {
			buf.writeInt(this.entityId);
			buf.writeLong(uuid.getMostSignificantBits());
			buf.writeLong(uuid.getLeastSignificantBits());
			buf.writeDouble(this.x);
			buf.writeDouble(this.y);
			buf.writeDouble(this.z);
			buf.writeBoolean(this.doWait);
			buf.writeNBT(nbt);
			buf.writeDouble(range);
		}

		@SideOnly(Side.CLIENT)
		private static final class ClientHandler {
			static {
				clientHandler = new Consumer<TorexPacket>() {
					@Override
					public void accept(TorexPacket msg) {
						Minecraft mc = Minecraft.getMinecraft();
						if (mc.theWorld == null || mc.thePlayer == null) return;
						Vec3 playerXZ = Vec3.createVectorHelper(mc.thePlayer.posX, 0.0D, mc.thePlayer.posZ);
						Vec3 targetXZ = Vec3.createVectorHelper(msg.x, 0.0D, msg.z);
						if (playerXZ.distanceTo(targetXZ) > msg.range) return;

						LCETorex torex = new LCETorex(mc.theWorld);
						torex.setEntityId(msg.entityId);
						torex.assignUUID(msg.uuid);
						torex.valid = true;
						torex.setPosition(msg.x, msg.y, msg.z);
						torex.initPosX = msg.x;
						torex.initPosY = msg.y;
						torex.initPosZ = msg.z;
						torex.serverPosX = MathHelper.floor_double(msg.x * 32.0D);
						torex.serverPosY = MathHelper.floor_double(msg.y * 32.0D);
						torex.serverPosZ = MathHelper.floor_double(msg.z * 32.0D);
						if (msg.nbt != null) {
							torex.readEntityFromNBT(msg.nbt);
						}
						mc.theWorld.addWeatherEffect(torex);
						if (msg.doWait) {
							torex.calculationFinished = false;
							torex.backupUUID = msg.uuid;
							waitingTorexes.add(torex);
						}
					}
				};
			}
		}

		public static class Handler implements IMessageHandler<TorexPacket, IMessage> {
			@Override
			public IMessage onMessage(final TorexPacket message, MessageContext ctx) {
				if (!ctx.side.isClient() || !FMLCommonHandler.instance().getSide().isClient()) return null;
				Consumer<TorexPacket> consumer = clientHandler;
				if (consumer == null) {
					try {
						Class.forName(TorexPacket.class.getName() + "$ClientHandler");
						consumer = clientHandler;
					} catch (ClassNotFoundException ignored) {
						return null;
					}
				}
				if (consumer == null) return null;
				final Consumer<TorexPacket> active = consumer;
				CursedAddon.proxy.queueClientTask(new Runnable() {
					@Override
					public void run() {
						active.accept(message);
					}
				});
				return null;
			}
		}
	}
}
