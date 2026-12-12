package com.ntmcursed.contents.gear.wands;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import com.ntmcursed.contents.gear.wands.NTMStructBuffer.StructData;
import com.ntmcursed.contents.gear.wands.NTMStructBuffer.StructLoader;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.init.Wave4GearRegistrar;
import com.ntmcursed.llib.exceptions.messages.TextWarningLeafia;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ItemWandLoading extends AddonItemBase {
	public static final int MAX_BUILTIN = 0;

	public ItemWandLoading(String s, String texturePath) {
		super(s, texturePath);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		tooltip.add(I18nUtil.resolveKey("desc.creative"));
		tooltip.add(I18nUtil.resolveKey("desc.structurewand.1"));
		tooltip.add(I18nUtil.resolveKey("desc.structurewand.2"));
		tooltip.add(I18nUtil.resolveKey("desc.structurewand.3"));
		if (stack != null && stack.getTagCompound() != null) {
			switch (stack.getTagCompound().getInteger("building")) {
				case 0:
					tooltip.add(I18nUtil.resolveKey("desc.structurewand.factory"));
					break;
				case 1:
					tooltip.add(I18nUtil.resolveKey("desc.structurewand.factoryadvanced"));
					break;
				case 2:
					tooltip.add(I18nUtil.resolveKey("desc.structurewand.nuclear"));
					break;
				case 3:
					tooltip.add(I18nUtil.resolveKey("desc.structurewand.hadron"));
					break;
				case 4:
					tooltip.add(I18nUtil.resolveKey("desc.structurewand.watz"));
					break;
				case 5:
					tooltip.add(I18nUtil.resolveKey("desc.structurewand.safe"));
					break;
				default:
					tooltip.add(I18nUtil.resolveKey("desc.structurewand", stack.getTagCompound().getString("filename")));
					break;
			}
		}
	}

	public static ForgeDirection getPlayerHorizontalFacing(EntityPlayer player) {
		int dir = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
		return NTMStructBuffer.horizontalFromIndex(dir);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (stack.getTagCompound() == null) {
			stack.setTagCompound(new NBTTagCompound());
			stack.getTagCompound().setInteger("building", 0);
		}
		if (!world.isRemote) {
			int building = stack.getTagCompound().getInteger("building");
			if (building != 0 && stack.getTagCompound().hasKey("filename")) {
				String filename = stack.getTagCompound().getString("filename");
				String path = "ntmstructs/" + filename;
				ForgeDirection face = getPlayerHorizontalFacing(player);
				BlockPos targetPos = new BlockPos(x, y, z).offset(ForgeDirection.getOrientation(side));
				if (!Files.exists(Paths.get(path))) {
					StructData data = StructLoader.structs.get(filename);
					if (data != null) {
						NTMStructBuffer.fromMetadata(data).rotateToFace(face).build(world, targetPos);
					} else {
						player.addChatMessage(new TextWarningLeafia("Structure " + path + " doesn't exist in the server file system!"));
					}
				} else {
					NTMStructBuffer.fromFiles(path).rotateToFace(face).build(world, targetPos);
				}
			}
		}
		return true;
	}

	public static void handleServerSelectPacket(EntityPlayerMP player, int index, String name) {
		ItemStack stack = player.getHeldItem();
		if (stack == null || stack.getItem() != Wave4GearRegistrar.wand_l) {
			player.playerNetServerHandler.kickPlayerFromServer("Chill bro");
			return;
		}
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt == null) {
			nbt = new NBTTagCompound();
		}
		nbt.setInteger("building", index);
		if (name != null) {
			nbt.setString("filename", name);
		} else {
			nbt.removeTag("filename");
		}
		LeafiaDebug.debugLog(player.worldObj, "BUILDING: " + index);
		LeafiaDebug.debugLog(player.worldObj, "FILENAME: " + name);
		stack.setTagCompound(nbt);
		player.inventoryContainer.detectAndSendChanges();
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (player.isSneaking() && world.isRemote) {
			int index = 0;
			if (stack != null && stack.getTagCompound() != null) {
				index = stack.getTagCompound().getInteger("building");
				if (index < 0) {
					index--;
				} else {
					index++;
				}
			}
			String filename = null;
			String displayName = null;
			if (index > MAX_BUILTIN + StructLoader.structs.size() || index < 0) {
				if (index > 0) {
					index = -1;
				}
				List<String> structs = new ArrayList<String>();
				File dir = new File("ntmstructs");
				File[] files = dir.listFiles();
				if (files != null) {
					for (File file : files) {
						if (file.canRead() && file.getName().endsWith(".ntmstruct")) {
							structs.add(file.getName());
						}
					}
				}
				if (-index - 1 < structs.size()) {
					filename = structs.get(-index - 1);
					displayName = filename;
				} else {
					index = 0;
				}
			} else if (index > MAX_BUILTIN) {
				List<String> structKeys = new ArrayList<String>(StructLoader.structs.keySet());
				filename = structKeys.get(index - MAX_BUILTIN - 1);
				displayName = StructLoader.structs.get(filename).getName();
			}
			LeafiaDebug.debugLog(world, "INDEX: " + index);
			LeafiaDebug.debugLog(world, "FILENAME: " + filename);
			Wave4GearPackets.sendWandLoadSetToServer(index, filename);
			if (index == 0) {
				player.addChatMessage(new ChatComponentTranslation("chat.loadingwand.set", "Nothing"));
			} else {
				player.addChatMessage(new ChatComponentTranslation("chat.loadingwand.set", displayName));
			}
		}
		return super.onItemRightClick(stack, world, player);
	}
}
