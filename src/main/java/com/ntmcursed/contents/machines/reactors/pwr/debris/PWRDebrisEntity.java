package com.ntmcursed.contents.machines.reactors.pwr.debris;

import com.hbm.blocks.machine.pile.BlockGraphite;
import com.hbm.blocks.machine.pile.BlockGraphiteDrilledBase;
import com.hbm.entity.projectile.EntityDebrisBase;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.init.Wave2PwrUiRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import static com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisEntity.DebrisType.*;

public class PWRDebrisEntity extends EntityDebrisBase {

	private static final int WATCHER_TYPE = 20;
	private static final int WATCHER_BLOCK_RSC = 21;
	private static final int WATCHER_BLOCK_META = 22;
	private static final int WATCHER_FLAMMABILITY = 23;
	private static final int WATCHER_COMBUSTION = 24;
	private static final int WATCHER_EXTINGUISHED = 25;

	boolean wasExtinguished = true;

	public PWRDebrisEntity(World world) {
		super(world);
	}

	public PWRDebrisEntity(World world, double x, double y, double z, Block block, int meta) {
		super(world);
		this.setPosition(x, y, z);
		initFromBlock(world, x, y, z, block, meta);
	}

	public PWRDebrisEntity(World world, double x, double y, double z, String blockName, int meta) {
		this(world, x, y, z, PWRMeshedWreck.resolveBlock(blockName), meta);
	}

	private void initFromBlock(World world, double x, double y, double z, Block block, int meta) {
		DebrisType type = DebrisType.BLANK;
		if (block == null) {
			this.dataWatcher.updateObject(WATCHER_BLOCK_RSC, "minecraft:stone");
			this.dataWatcher.updateObject(WATCHER_BLOCK_META, Integer.valueOf(0));
			this.setType(CONCRETE);
			return;
		}
		int bx = MathHelper.floor_double(x);
		int by = MathHelper.floor_double(y);
		int bz = MathHelper.floor_double(z);
		try {
			int encouragement = block.getFireSpreadSpeed(world, bx, by, bz, ForgeDirection.UP);
			int flammability = block.getFlammability(world, bx, by, bz, ForgeDirection.UP);
			if (encouragement > 0) {
				int val = (int) Math.max(Math.pow(300 - flammability - 190, 3), 600);
				this.dataWatcher.updateObject(WATCHER_FLAMMABILITY, Integer.valueOf(val));
			}
		} catch (Throwable ignored) {
		}
		String regName = PWRMeshedWreck.getBlockRegistryName(block);
		this.dataWatcher.updateObject(WATCHER_BLOCK_RSC, regName != null ? regName : "minecraft:stone");
		this.dataWatcher.updateObject(WATCHER_BLOCK_META, Integer.valueOf(meta));

		String simpleName = block.getClass().getSimpleName();
		if (block == Wave2PwrCoreRegistrar.PWR.reactor_control || "PWRControlBlock".equals(simpleName)) {
			type = (world.rand.nextInt(3) == 0) ? CONTROL_FRAME : CONTROL_ROD;
		} else if ("PWRChannelBlock".equals(simpleName) || "PWRConductorBlock".equals(simpleName)) {
			type = (world.rand.nextInt(3) == 0) ? CHANNEL_3X : CHANNEL_1X;
		} else if (block instanceof BlockGraphite || block instanceof BlockGraphiteDrilledBase) {
			type = GRAPHITE;
		} else if (block.getMaterial() == Material.iron) {
			if (world.rand.nextInt(3) == 0) {
				type = BLANK;
			} else if (block.stepSound == Block.soundTypeStone) {
				type = CONCRETE;
			} else {
				type = SHRAPNEL;
			}
		} else {
			type = CONCRETE;
		}
		this.setType(type);
	}

	public String getBlockResource() {
		return this.dataWatcher.getWatchableObjectString(WATCHER_BLOCK_RSC);
	}

	public int getBlockMeta() {
		return this.dataWatcher.getWatchableObjectInt(WATCHER_BLOCK_META);
	}

	public int getFlammability() {
		return this.dataWatcher.getWatchableObjectInt(WATCHER_FLAMMABILITY);
	}

	public int getCombustion() {
		return this.dataWatcher.getWatchableObjectInt(WATCHER_COMBUSTION);
	}

	public boolean isExtinguished() {
		return this.dataWatcher.getWatchableObjectByte(WATCHER_EXTINGUISHED) != 0;
	}

	@Override
	public void onUpdate() {
		if (!this.hasSizeSet) {
			setSizeForType();
			this.hasSizeSet = true;
		}

		super.onUpdate();

		int flammability = getFlammability();
		int combustion = getCombustion();
		boolean extinguished = isExtinguished();
		int bx = MathHelper.floor_double(this.posX);
		int by = MathHelper.floor_double(this.posY);
		int bz = MathHelper.floor_double(this.posZ);

		if (!this.worldObj.isRemote) {
			if (this.ticksExisted > getLifetime() + Math.abs(this.getEntityId()) % 50) {
				this.setDead();
				return;
			}
			if (flammability > 0) {
				if (combustion < flammability && !extinguished) {
					if (this.worldObj.rand.nextInt(10) > 0) {
						this.dataWatcher.updateObject(WATCHER_COMBUSTION, Integer.valueOf(combustion + 1));
					}
					if (this.worldObj.blockExists(bx, by, bz)) {
						Block inBlock = this.worldObj.getBlock(bx, by, bz);
						if (inBlock.getMaterial() == Material.water) {
							this.dataWatcher.updateObject(WATCHER_EXTINGUISHED, Byte.valueOf((byte) 1));
							this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.fizz", 1.0F, 1.0F);
						}
					}
				}
			}
		} else {
			remoteUpdate(flammability, combustion, extinguished, bx, by, bz);
		}

		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;

		this.motionY -= 0.04D;
		this.moveEntity(this.motionX, this.motionY, this.motionZ);

		this.lastRot = this.rot;

		if (this.onGround) {
			this.motionX *= 0.85D;
			this.motionZ *= 0.85D;
			this.motionY *= -0.5D;
		} else {
			this.rot += 10.0F;
			if (this.rot >= 360.0F) {
				this.rot -= 360.0F;
				this.lastRot -= 360.0F;
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public void remoteUpdate(int flammability, int combustion, boolean extinguished, int bx, int by, int bz) {
		if (extinguished && !wasExtinguished) {
			for (int i = this.worldObj.rand.nextInt(3); i < 5; i++) {
				this.worldObj.spawnParticle("cloud", this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
				this.worldObj.spawnParticle("bubble", this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
			}
		}
		wasExtinguished = extinguished;
		if (flammability > 0 && !extinguished) {
			if (this.worldObj.rand.nextInt(50) == 0) {
				if (flammability >= 1000000) {
					if (this.worldObj.rand.nextInt(5) == 0) {
						NBTTagCompound data = new NBTTagCompound();
						data.setString("type", "rbmkflame");
						data.setInteger("maxAge", 300);
						data.setDouble("posX", this.posX);
						data.setDouble("posY", this.posY + 1.75D);
						data.setDouble("posZ", this.posZ + 0.5D);
						MainRegistry.proxy.effectNT(data);
					}
				} else {
					for (int i = this.worldObj.rand.nextInt(2); i < 3; i++) {
						this.worldObj.spawnParticle("flame", this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
					}
					for (int i = this.worldObj.rand.nextInt(2); i < 2; i++) {
						this.worldObj.spawnParticle("lava", this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
					}
				}
				this.worldObj.playSound(bx + 0.5D, by + 0.5D, bz + 0.5D, "fire.fire",
						1.0F + this.rand.nextFloat(), this.rand.nextFloat() * 0.7F + 0.3F, false);
			}
		}
	}

	@Override
	public boolean isBurning() {
		int flammability = getFlammability();
		int combustion = getCombustion();
		boolean extinguished = isExtinguished();
		return flammability > 0 && combustion < flammability && !extinguished;
	}

	@Override
	public boolean interactFirst(EntityPlayer player) {
		if (!this.worldObj.isRemote && !this.isDead) {
			switch (this.getType()) {
				case CONTROL_FRAME:
					if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.debris_metal, 3))) {
						this.setDead();
					}
					break;
				case CONTROL_ROD:
					if (player.inventory.addItemStackToInventory(
							this.worldObj.rand.nextInt(20) == 0 ? new ItemStack(ModItems.nugget_pb209) : new ItemStack(ModItems.nugget_lead, 4))) {
						this.setDead();
					}
					break;
				case GRAPHITE:
					if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.debris_graphite))) {
						this.setDead();
					}
					break;
				case CHANNEL_1X:
					if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.plate_steel))) {
						this.setDead();
					}
					break;
				case CHANNEL_3X:
					if (player.inventory.addItemStackToInventory(new ItemStack(ModItems.pipe, 2, Mats.MAT_STEEL.id))) {
						this.setDead();
					}
					break;
				default:
					String blockRsc = getBlockResource();
					Block block = PWRMeshedWreck.resolveBlock(blockRsc);
					if (block == null) {
						break;
					}
					Item blockItem = Item.getItemFromBlock(block);
					if (blockItem != null) {
						ComparableStack stack = new ComparableStack(blockItem, 1, getBlockMeta());
						ItemStack out = ShredderRecipes.shredderRecipes.get(stack);
						if (out == null && getBlockMeta() != 0) {
							out = ShredderRecipes.shredderRecipes.get(new ComparableStack(blockItem));
						}
						if (out != null) {
							if (player.inventory.addItemStackToInventory(out.copy())) {
								this.setDead();
							}
						}
					}
					if (!this.isDead) {
						Item item;
						switch (this.getType()) {
							case BLANK:
							case SHRAPNEL:
								item = Wave2PwrUiRegistrar.pwr_shrapnel;
								break;
							case CONCRETE:
							default:
								item = Wave2PwrUiRegistrar.pwr_piece;
								break;
						}
						if (blockRsc != null && blockRsc.contains("glass")) {
							item = Wave2PwrUiRegistrar.pwr_shard;
						}
						ItemStack out = new ItemStack(item);
						NBTTagCompound nbt = new NBTTagCompound();
						nbt.setString("block", blockRsc != null ? blockRsc : "minecraft:stone");
						nbt.setInteger("meta", getBlockMeta());
						out.setTagCompound(nbt);
						if (player.inventory.addItemStackToInventory(out)) {
							this.setDead();
						}
					}
					break;
			}
			player.inventoryContainer.detectAndSendChanges();
		}
		return false;
	}

	private void setSizeForType() {
		switch (this.getType()) {
			case BLANK:
			case CONCRETE:
			case SHRAPNEL:
				this.setSize(0.5F, 0.5F);
				break;
			case GRAPHITE:
				this.setSize(0.25F, 0.25F);
				break;
			default:
				this.setSize(1.0F, 1.0F);
				break;
		}
	}

	@Override
	protected int getLifetime() {
		return 10 * 60 * 20;
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		this.dataWatcher.addObject(WATCHER_BLOCK_RSC, "minecraft:tnt");
		this.dataWatcher.addObject(WATCHER_BLOCK_META, Integer.valueOf(0));
		this.dataWatcher.addObject(WATCHER_FLAMMABILITY, Integer.valueOf(0));
		this.dataWatcher.addObject(WATCHER_COMBUSTION, Integer.valueOf(0));
		this.dataWatcher.addObject(WATCHER_EXTINGUISHED, Byte.valueOf((byte) 0));
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (nbt.hasKey("block_rsc")) {
			this.dataWatcher.updateObject(WATCHER_BLOCK_RSC, nbt.getString("block_rsc"));
		}
		this.dataWatcher.updateObject(WATCHER_BLOCK_META, Integer.valueOf(nbt.getInteger("block_meta")));
		if (nbt.hasKey("flammability")) {
			this.dataWatcher.updateObject(WATCHER_FLAMMABILITY, Integer.valueOf(nbt.getInteger("flammability")));
			this.dataWatcher.updateObject(WATCHER_COMBUSTION, Integer.valueOf(nbt.getInteger("combustion")));
			this.dataWatcher.updateObject(WATCHER_EXTINGUISHED, Byte.valueOf(nbt.getBoolean("extinguished") ? (byte) 1 : (byte) 0));
		}
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setString("block_rsc", getBlockResource());
		nbt.setInteger("block_meta", getBlockMeta());
		int flammability = getFlammability();
		if (flammability > 0) {
			nbt.setInteger("flammability", flammability);
			nbt.setInteger("combustion", getCombustion());
			nbt.setBoolean("extinguished", isExtinguished());
		}
	}

	public void setType(DebrisType type) {
		this.dataWatcher.updateObject(WATCHER_TYPE, Integer.valueOf(type.ordinal()));
	}

	public DebrisType getType() {
		DebrisType[] values = DebrisType.values();
		return values[Math.abs(this.dataWatcher.getWatchableObjectInt(WATCHER_TYPE)) % values.length];
	}

	public enum DebrisType {
		BLANK,
		CONCRETE(4.0D),
		SHRAPNEL,
		GRAPHITE,
		CONTROL_FRAME(2.0D),
		CONTROL_ROD,
		CHANNEL_3X,
		CHANNEL_1X;

		public final double weight;

		DebrisType() {
			this.weight = 1.0D;
		}

		DebrisType(double weight) {
			this.weight = weight;
		}
	}
}
