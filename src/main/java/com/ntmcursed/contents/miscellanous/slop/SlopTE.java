package com.ntmcursed.contents.miscellanous.slop;

import api.hbm.energymk2.IEnergyProviderMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TilePort;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.miscellanous.slop.container.SlopContainer;
import com.ntmcursed.contents.miscellanous.slop.container.SlopGUI;
import com.ntmcursed.dev.LeafiaDebug.Tracker.Action;
import com.ntmcursed.dev.LeafiaDebug.Tracker.LeafiaTrackerPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.machine.LCETileEntityMachineBase;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.init.Wave1BRegistrar;
import com.ntmcursed.llib.technical.FifthString;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SlopTE extends LCETileEntityMachineBase implements IGUIProvider, LeafiaPacketReceiver, IEnergyProviderMK2 {
	public boolean formed = false;
	public int damage = 0;
	public static int maxDamage = 20 * 30;
	public int partialConsumption = 0;
	public static int maxPartialConsumption = 20 * 50 * 9 / 3;
	public int dynaMaxPartialConsumption = 0;
	public int fuel = 0;
	public boolean on = false;
	public long power = 0L;
	public static long generation = 50000L / 20L;
	public static long maxPower = generation * 30L * 20L;
	public int cool = 0;
	public static int maxCool = 20 * 5;

	public final List<EntityPlayer> listeners = new ArrayList<EntityPlayer>();
	private TilePort.PortDef[] cachedPorts;
	private int cachedMeta = -1;

	public SlopTE() {
		super(2);
	}

	@Override
	public int[] getAccessibleSlotsFromSide(int side) {
		if (side == 0) {
			return new int[]{0};
		}
		return new int[]{1};
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (stack == null) {
			return false;
		}
		if (slot == 0) {
			return stack.getItem() == ModItems.ingot_uranium;
		}
		if (slot == 1) {
			return stack.getItem() == Items.snowball;
		}
		return false;
	}

	@Override
	public boolean canInsertItem(int slot, ItemStack itemStack, int side) {
		if (side == 0) {
			return slot == 0 && isItemValidForSlot(slot, itemStack);
		}
		return slot == 1 && isItemValidForSlot(slot, itemStack);
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
		return false;
	}

	@Override
	public String getName() {
		return "tile.slop_reactor.name";
	}

	private static int abs(int a) {
		return Math.abs(a);
	}

	private ForgeDirection getFacing() {
		int meta = getBlockMetadata();
		ForgeDirection dir = ForgeDirection.getOrientation(meta);
		if (dir != ForgeDirection.NORTH && dir != ForgeDirection.SOUTH && dir != ForgeDirection.EAST && dir != ForgeDirection.WEST) {
			return ForgeDirection.NORTH;
		}
		return dir;
	}

	public void print(final BlockPos p) {
		LeafiaTrackerPacket packet = new LeafiaTrackerPacket();
		packet.mode = Action.SHOW_BOX;
		packet.writer = new Consumer<LeafiaBuf>() {
			@Override
			public void accept(LeafiaBuf buf) {
				buf.writeFloat(5.0F);
				buf.writeInt(0xFF0000);
				buf.writeByte(1);
				buf.writeFifthString(new FifthString("Invalid Block"));
				buf.writePos(p);
			}
		};
		@SuppressWarnings("unchecked")
		List<EntityPlayer> players = worldObj.playerEntities;
		for (EntityPlayer plr : players) {
			if (plr.getDistance(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) < 30.0D) {
				LeafiaCustomPacket.__start(packet).__sendToClient(plr);
			}
		}
	}

	public boolean checkFormed(boolean printInvalidBlocks) {
		ForgeDirection face = getFacing();
		ForgeDirection forward = face.getOpposite();
		int cx = xCoord + forward.offsetX * 2;
		int cy = yCoord + 2;
		int cz = zCoord + forward.offsetZ * 2;
		boolean correct = true;
		for (int xo = -2; xo <= 2; xo++) {
			for (int zo = -2; zo <= 2; zo++) {
				for (int yo = -2; yo <= 2; yo++) {
					int px = cx + xo;
					int py = cy + yo;
					int pz = cz + zo;
					boolean isSelf = (px == xCoord && py == yCoord && pz == zCoord);
					Block blk = worldObj.getBlock(px, py, pz);
					if (abs(xo) <= 1 && abs(yo) <= 1 && abs(zo) <= 1) {
						if (blk != ModBlocks.toxic_block && !worldObj.isAirBlock(px, py, pz)) {
							correct = false;
							if (printInvalidBlocks) {
								print(new BlockPos(px, py, pz));
							}
						}
					} else {
						if (!isSelf && ((abs(xo) == 2 && abs(yo) == 2) || (abs(zo) == 2 && abs(yo) == 2) || (abs(xo) == 2 && abs(zo) == 2))) {
							if (blk != Wave1BRegistrar.slop_reactor_casing) {
								correct = false;
								if (printInvalidBlocks) {
									print(new BlockPos(px, py, pz));
								}
							}
						} else if (!isSelf) {
							if (blk != Wave1BRegistrar.slop_reactor_glass) {
								correct = false;
								if (printInvalidBlocks) {
									print(new BlockPos(px, py, pz));
								}
							}
						}
					}
				}
			}
		}
		return correct;
	}

	public boolean isValidFuel(int x, int y, int z) {
		return worldObj.getBlock(x, y, z) == ModBlocks.toxic_block && worldObj.getBlockMetadata(x, y, z) == 0;
	}

	public void updateFuel() {
		ForgeDirection face = getFacing();
		ForgeDirection forward = face.getOpposite();
		ForgeDirection right = forward.getRotation(ForgeDirection.UP);
		fuel = 0;
		for (int xo = -1; xo <= 1; xo++) {
			for (int yo = 1; yo <= 3; yo++) {
				for (int zo = 1; zo <= 3; zo++) {
					int px = xCoord + forward.offsetX * zo + right.offsetX * xo;
					int py = yCoord + yo;
					int pz = zCoord + forward.offsetZ * zo + right.offsetZ * xo;
					if (isValidFuel(px, py, pz)) {
						fuel++;
					}
				}
			}
		}
	}

	public void clearFuelLayer() {
		ForgeDirection face = getFacing();
		ForgeDirection forward = face.getOpposite();
		ForgeDirection right = forward.getRotation(ForgeDirection.UP);
		int yo = (int) Math.ceil(fuel / 9.0D);
		for (int xo = -1; xo <= 1; xo++) {
			for (int zo = 1; zo <= 3; zo++) {
				int px = xCoord + forward.offsetX * zo + right.offsetX * xo;
				int py = yCoord + yo;
				int pz = zCoord + forward.offsetZ * zo + right.offsetZ * xo;
				worldObj.setBlockToAir(px, py, pz);
			}
		}
	}

	public void fillFuelLayer() {
		ForgeDirection face = getFacing();
		ForgeDirection forward = face.getOpposite();
		ForgeDirection right = forward.getRotation(ForgeDirection.UP);
		int yo = fuel / 9 + 1;
		for (int xo = -1; xo <= 1; xo++) {
			for (int zo = 1; zo <= 3; zo++) {
				int px = xCoord + forward.offsetX * zo + right.offsetX * xo;
				int py = yCoord + yo;
				int pz = zCoord + forward.offsetZ * zo + right.offsetZ * xo;
				worldObj.setBlock(px, py, pz, ModBlocks.toxic_block, 0, 3);
			}
		}
	}

	public void meltdown() {
		ForgeDirection face = getFacing();
		ForgeDirection forward = face.getOpposite();
		int cx = xCoord + forward.offsetX * 2;
		int cy = yCoord + 2;
		int cz = zCoord + forward.offsetZ * 2;
		int range = 8;
		for (int xo = -range; xo <= range; xo++) {
			for (int yo = -range; yo <= range; yo++) {
				for (int zo = -range; zo <= range; zo++) {
					worldObj.setBlockToAir(cx + xo, cy + yo, cz + zo);
				}
			}
		}
		@SuppressWarnings("unchecked")
		List<Entity> list = worldObj.getEntitiesWithinAABBExcludingEntity(
			null,
			AxisAlignedBB.getBoundingBox(cx - range, cy - range, cz - range, cx + range + 1, cy + range + 1, cz + range + 1)
		);
		for (Entity entity : list) {
			tryKill(entity);
		}
	}

	public static void tryKill(final Entity toKill) {
		if (toKill instanceof EntityDragonPart) {
			EntityDragonPart part = (EntityDragonPart) toKill;
			if (part.entityDragonObj instanceof Entity) {
				tryKill((Entity) part.entityDragonObj);
				return;
			}
		}
		if (toKill instanceof EntityLivingBase) {
			((EntityLivingBase) toKill).setHealth(0.0F);
		} else {
			toKill.setDead();
		}
		LeafiaPassiveServer.queueFunction(new Runnable() {
			@Override
			public void run() {
				if (!toKill.isDead && toKill.isEntityAlive() && toKill.worldObj instanceof WorldServer) {
					WorldServer ws = (WorldServer) toKill.worldObj;
					if (toKill instanceof EntityPlayer) {
						ws.removeEntity(toKill);
						return;
					}
					if (toKill.riddenByEntity != null) {
						toKill.riddenByEntity.mountEntity(null);
					}
					if (toKill.ridingEntity != null) {
						toKill.mountEntity(null);
					}
					Entity[] parts = toKill.getParts();
					if (parts != null) {
						for (Entity p : parts) {
							if (p != null) {
								if (p.riddenByEntity != null) p.riddenByEntity.mountEntity(null);
								if (p.ridingEntity != null) p.mountEntity(null);
								ws.removeEntity(p);
							}
						}
					}
					ws.removeEntity(toKill);
				}
			}
		});
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setInteger("damage", damage);
		compound.setInteger("partial", partialConsumption);
		compound.setLong("power", power);
		compound.setBoolean("on", on);
		compound.setInteger("cool", cool);
		super.writeToNBT(compound);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		damage = compound.getInteger("damage");
		partialConsumption = compound.getInteger("partial");
		power = compound.getLong("power");
		on = compound.getBoolean("on");
		cool = compound.getInteger("cool");
	}

	protected TilePort.PortDef[] getPorts() {
		int meta = getBlockMetadata();
		if (cachedPorts == null || cachedMeta != meta) {
			cachedMeta = meta;
			cachedPorts = new TilePort.PortDef[]{
				TilePort.PortDef.make(xCoord, yCoord, zCoord, getFacing(), ForgeDirection.DOWN)
			};
		}
		return cachedPorts;
	}

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			formed = checkFormed(false);
			if (formed) {
				updateFuel();
				ItemStack stack = slots[0];
				if (stack != null && stack.getItem() == ModItems.ingot_uranium && fuel < 27) {
					int demand = 9 - fuel % 9;
					if (stack.stackSize >= demand) {
						decrStackSize(0, demand);
						fillFuelLayer();
					}
				}
				int mod = fuel % 9;
				if (fuel == 0) {
					mod = 0;
				} else if (mod == 0) {
					mod = 9;
				}
				dynaMaxPartialConsumption = maxPartialConsumption * mod / 9;
				if (on) {
					if (fuel > 0) {
						power = Math.min(power + generation, maxPower);
						partialConsumption++;
						if (partialConsumption > dynaMaxPartialConsumption) {
							partialConsumption = 0;
							clearFuelLayer();
						}
					}
					if (cool <= 0) {
						ItemStack stack1 = slots[1];
						if (stack1 != null && stack1.getItem() == Items.snowball && stack1.stackSize >= 1) {
							decrStackSize(1, 1);
							cool = maxCool;
						}
					} else {
						cool--;
					}
					if (cool <= 0) {
						damage++;
						if (damage > maxDamage) {
							meltdown();
							return;
						}
					} else {
						damage = 0;
					}
				}
				setupPowerPorts(getPorts());
				providePower();
				LeafiaPacket._start(this)
					.__write(0, fuel)
					.__write(1, damage)
					.__write(2, partialConsumption)
					.__write(3, dynaMaxPartialConsumption)
					.__write(4, on)
					.__write(5, power)
					.__sendToListeners();
			} else {
				on = false;
			}
		}
	}

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return formed && super.isUseableByPlayer(player);
	}

	@Override
	public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new SlopContainer(player.inventory, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new SlopGUI(player.inventory, this);
	}

	@Override
	public String getPacketIdentifier() {
		return "SLOP_NUKE";
	}

	@Override
	public double affectionRange() {
		return 0.0D;
	}

	@Override
	public List<EntityPlayer> getListeners() {
		return listeners;
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case 0:
				fuel = (Integer) value;
				break;
			case 1:
				damage = (Integer) value;
				break;
			case 2:
				partialConsumption = (Integer) value;
				break;
			case 3:
				dynaMaxPartialConsumption = (Integer) value;
				break;
			case 4:
				on = (Boolean) value;
				break;
			case 5:
				power = ((Number) value).longValue();
				break;
			default:
				break;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (key == 0 && value instanceof Boolean) {
			on = (Boolean) value;
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}

	@Override
	public long getPower() {
		return power;
	}

	@Override
	public void setPower(long l) {
		power = l;
	}

	@Override
	public long getMaxPower() {
		return maxPower;
	}
}
