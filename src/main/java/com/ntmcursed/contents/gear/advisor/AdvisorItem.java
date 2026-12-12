package com.ntmcursed.contents.gear.advisor;

import com.hbm.blocks.gas.BlockGasAsbestos;
import com.hbm.blocks.gas.BlockGasCoal;
import com.hbm.blocks.gas.BlockGasMeltdown;
import com.hbm.blocks.gas.BlockGasRadon;
import com.hbm.blocks.gas.BlockGasRadonDense;
import com.hbm.blocks.gas.BlockGasRadonTomb;
import com.hbm.main.MainRegistry;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorRegistry.HazardClass;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AdvisorItem extends AddonItemBase {
	public static final String msgRoot = "item.advisor.message.";
	static final int len = 10000;
	static final int gasCooldown = 20 * 60;

	public static volatile ClientActions clientActions = null;

	public interface ClientActions {
		void openAdvisorGui();
		void playWarningSound();
	}

	public AdvisorItem(String s) {
		super(s);
		setTextureName(CursedAddon.MODID + ":component_limiter");
	}

	public static void setCover(EntityPlayer player, boolean open) {
		if (player == null) {
			return;
		}
		if (open) {
			ItemStack held = player.getHeldItem();
			if (held != null && held.getItem() instanceof AdvisorItem) {
				NBTTagCompound nbt = held.getTagCompound();
				if (nbt == null) {
					nbt = new NBTTagCompound();
				}
				nbt.setBoolean("open", true);
				held.setTagCompound(nbt);
			}
			player.inventoryContainer.detectAndSendChanges();
		} else {
			for (int i = 0; i < player.inventory.mainInventory.length; i++) {
				ItemStack stack = player.inventory.mainInventory[i];
				if (stack != null && stack.getItem() instanceof AdvisorItem) {
					stack.setTagCompound(null);
				}
			}
			for (int i = 0; i < player.inventory.armorInventory.length; i++) {
				ItemStack stack = player.inventory.armorInventory[i];
				if (stack != null && stack.getItem() instanceof AdvisorItem) {
					stack.setTagCompound(null);
				}
			}
			player.inventoryContainer.detectAndSendChanges();
		}
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			setCover(player, true);
		} else if (clientActions != null) {
			clientActions.openAdvisorGui();
		}
		return stack;
	}

	private static NBTTagCompound getOrCreateAdvisorTag(EntityPlayer player) {
		NBTTagCompound entityData = player.getEntityData();
		NBTTagCompound persisted = entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
		if (!entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
			entityData.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
		}
		NBTTagCompound tag = persisted.getCompoundTag("leafia_advisor");
		if (!persisted.hasKey("leafia_advisor", 10)) {
			persisted.setTag("leafia_advisor", tag);
		}
		return tag;
	}

	public static void addWarningHistory(EntityPlayer player, String id) {
		NBTTagCompound tag = getOrCreateAdvisorTag(player);
		NBTTagList list = tag.hasKey("history", 9) ? tag.getTagList("history", 8) : new NBTTagList();
		list.appendTag(new NBTTagString(id));
		tag.setTag("history", list);

		List<String> warnings = new ArrayList<String>(list.tagCount());
		for (int i = 0; i < list.tagCount(); i++) {
			warnings.add(list.getStringTagAt(i));
		}
		Wave4GearPackets.sendAdvisorSync(player, warnings);
	}

	public static void removeWarningHistory(EntityPlayer player, int index) {
		NBTTagCompound tag = getOrCreateAdvisorTag(player);
		NBTTagList list = tag.hasKey("history", 9) ? tag.getTagList("history", 8) : new NBTTagList();
		if (index >= 0 && index < list.tagCount()) {
			list.removeTag(index);
		}
		tag.setTag("history", list);

		List<String> warnings = new ArrayList<String>(list.tagCount());
		for (int i = 0; i < list.tagCount(); i++) {
			warnings.add(list.getStringTagAt(i));
		}
		Wave4GearPackets.sendAdvisorSync(player, warnings);
	}

	public static List<String> getWarningHistory(EntityPlayer player, List<String> target) {
		NBTTagCompound entityData = player.getEntityData();
		if (entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
			NBTTagCompound persisted = entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
			if (persisted.hasKey("leafia_advisor", 10)) {
				NBTTagCompound tag = persisted.getCompoundTag("leafia_advisor");
				if (tag.hasKey("history", 9)) {
					NBTTagList list = tag.getTagList("history", 8);
					for (int i = 0; i < list.tagCount(); i++) {
						target.add(list.getStringTagAt(i));
					}
				}
			}
		}
		return target;
	}

	public static void handleServerPacket(EntityPlayer player, byte signalType, String warningKey, int dismissIndex) {
		switch (AdvisorSignalType.fromId(signalType)) {
			case CLOSE:
				setCover(player, false);
				break;
			case WARN:
				addWarningHistory(player, warningKey);
				break;
			case SYNC_REQUEST:
				Wave4GearPackets.sendAdvisorSync(player, getWarningHistory(player, new ArrayList<String>()));
				break;
			case DISMISS:
				removeWarningHistory(player, dismissIndex);
				break;
			default:
				break;
		}
	}

	public enum AdvisorSignalType {
		CLOSE(0),
		WARN(1),
		SYNC_REQUEST(2),
		SYNC_LOCAL(3),
		DISMISS(4);

		public final byte id;

		AdvisorSignalType(int id) {
			this.id = (byte) id;
		}

		public static AdvisorSignalType fromId(byte id) {
			for (AdvisorSignalType value : values()) {
				if (value.id == id) {
					return value;
				}
			}
			throw new LeafiaDevFlaw("Unknown AdvisorSignalType id: " + id);
		}
	}

	public static void showMessage(IChatComponent msg, int millisec, int id) {
		id *= 10;
		MainRegistry.proxy.displayTooltip(msg.getFormattedText(), millisec, 1121 + id);
	}

	public static void showMessage(String msg, int millisec, int id) {
		id *= 10;
		for (String s : msg.split("\\$")) {
			MainRegistry.proxy.displayTooltip(EnumChatFormatting.GOLD + s, millisec, 1121 + id);
			id++;
		}
	}

	public static void warnPlayer(boolean playSound, String key) {
		Wave4GearPackets.sendAdvisorActionToServer(AdvisorSignalType.WARN, key, 0);
		if (playSound && clientActions != null) {
			clientActions.playWarningSound();
		}
	}

	public static class Warns {
		public static int gas = 0;
		public static boolean pyro = false;
		public static int pyroCooldown = 0;
		public static boolean skinDmg2 = false;
		public static boolean skinDmg3 = false;
		public static boolean toxic = false;
		public static boolean toxicStrong = false;
		public static int toxicCooldown = 0;
		public static int lava = 0;

		public static void preTick() {
			gas = decrement(gas);
			pyro = false;
			pyroCooldown = decrement(pyroCooldown);
			skinDmg2 = false;
			skinDmg3 = false;
			lava = decrement(lava);
			toxic = false;
			toxicStrong = false;
			toxicCooldown = decrement(toxicCooldown);
		}

		public static void applyWarningId(int warningId) {
			if (warningId == 0) {
				pyro = true;
			} else if (warningId == 1) {
				skinDmg2 = true;
			} else if (warningId == 2) {
				skinDmg3 = true;
			} else if (warningId == 3) {
				toxic = true;
			} else if (warningId == 4) {
				toxicStrong = true;
			}
		}

		static int decrement(int v) {
			return Math.max(v - 1, 0);
		}
	}

	static String msg(String key) {
		return I18nUtil.resolveKey(msgRoot + key + ".message");
	}

	public void gasAlert(World world, int x, int y, int z, EntityPlayer player) {
		Block block = world.getBlock(x, y, z);
		if (block instanceof BlockGasCoal) {
			if (!ArmorRegistry.hasProtection(player, 3, HazardClass.PARTICLE_COARSE)) {
				if (Warns.gas <= 0) {
					warnPlayer(true, "coal");
				}
				showMessage(msg("coal"), len, 0);
				Warns.gas = gasCooldown;
			}
		}
		if (block instanceof BlockGasAsbestos) {
			if (!ArmorRegistry.hasProtection(player, 3, HazardClass.PARTICLE_FINE)) {
				if (Warns.gas <= 0) {
					warnPlayer(true, "asbestos");
				}
				showMessage(msg("asbestos"), len, 1);
				Warns.gas = gasCooldown;
			}
		}
		if (block instanceof BlockGasRadon || block instanceof BlockGasRadonDense || block instanceof BlockGasRadonTomb || block instanceof BlockGasMeltdown) {
			if (!ArmorRegistry.hasProtection(player, 3, HazardClass.PARTICLE_FINE)) {
				if (Warns.gas <= 0) {
					warnPlayer(true, "radon");
				}
				showMessage(msg("radon"), len, 7);
				Warns.gas = gasCooldown;
			}
		}
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
		if (world.isRemote && clientActions != null && entity instanceof EntityPlayer) {
			EntityPlayer player = (EntityPlayer) entity;
			double feetY = entity.boundingBox != null ? entity.boundingBox.minY : entity.posY;
			int px = MathHelper.floor_double(entity.posX);
			int py = MathHelper.floor_double(feetY);
			int pz = MathHelper.floor_double(entity.posZ);

			gasAlert(world, px, py, pz, player);
			gasAlert(world, px, py + 1, pz, player);

			if (Warns.pyro) {
				if (Warns.pyroCooldown <= 0) {
					warnPlayer(true, "pyro");
				}
				Warns.pyroCooldown = gasCooldown;
				showMessage(msg("pyro"), len, 2);
			}
			if (Warns.skinDmg2) {
				warnPlayer(true, "skindmg2");
				showMessage(msg("skindmg2"), len, 3);
			}
			if (Warns.skinDmg3) {
				warnPlayer(true, "skindmg3");
				showMessage(msg("skindmg3"), len, 3);
			}
			if (Warns.toxic && !Warns.toxicStrong) {
				if (Warns.toxicCooldown <= 0) {
					warnPlayer(true, "toxic1");
				}
				Warns.toxicCooldown = gasCooldown;
				showMessage(msg("toxic1"), len, 5);
			}
			if (Warns.toxicStrong) {
				if (Warns.toxicCooldown <= 0) {
					warnPlayer(true, "toxic2");
				}
				Warns.toxicCooldown = gasCooldown;
				showMessage(msg("toxic2"), len, 6);
			}

			// Behind-lava check
			FiaMatrix facing = new FiaMatrix(Vec3.createVectorHelper(player.posX + 0.5D, feetY + 0.5D, player.posZ + 0.5D))
					.rotateY(-player.rotationYawHead);
			Vec3 motionVec = Vec3.createVectorHelper(player.motionX, 0.0D, player.motionZ);
			if (motionVec.lengthVector() > 1.0E-5D) {
				Vec3 relativeVelocity = facing.toObjectSpace(facing.add(motionVec)).position.normalize();
				if (relativeVelocity.zCoord < -0.707D) {
					boolean lavaWarn = false;
					for (int i = 1; i <= 4; i++) {
						Vec3 lookPos = facing.translate(0.0D, 0.0D, -i).position;
						int lx = MathHelper.floor_double(lookPos.xCoord);
						int ly = MathHelper.floor_double(lookPos.yCoord);
						int lz = MathHelper.floor_double(lookPos.zCoord);
						if (!isAir(world, lx, ly, lz)) {
							break;
						}
						for (int j = 0; j < 10; j++) {
							int dy = ly - j;
							if (dy < 0) {
								break;
							}
							if (world.getBlock(lx, dy, lz).getMaterial() == Material.lava) {
								lavaWarn = true;
								break;
							}
							if (!isAir(world, lx, dy, lz)) {
								break;
							}
						}
						if (lavaWarn) {
							break;
						}
					}
					if (lavaWarn) {
						if (Warns.lava <= 0) {
							warnPlayer(true, "lava");
						}
						Warns.lava = 200;
						showMessage(msg("lava"), 4000, 4);
					}
				}
			}
		}
	}

	public boolean isAir(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		AxisAlignedBB bb = block.getCollisionBoundingBoxFromPool(world, x, y, z);
		return bb == null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		tooltip.addAll(Arrays.asList(I18nUtil.resolveKey("item.advisor.desc").split("\\$")));
		super.addInformation(stack, player, tooltip, ext);
	}
}
