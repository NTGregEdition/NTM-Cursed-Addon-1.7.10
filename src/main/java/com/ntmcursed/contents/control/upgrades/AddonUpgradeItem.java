package com.ntmcursed.contents.control.upgrades;

import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.main.MainRegistry;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacketEncoder;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.init.Wave1BRegistrar;
import com.ntmcursed.llib.technical.FifthString;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class AddonUpgradeItem extends ItemMachineUpgrade {
	public AddonUpgradeItem(String s) {
		super();
		initMeta(s);
	}

	public AddonUpgradeItem(String s, UpgradeType type) {
		super(type);
		initMeta(s);
	}

	public AddonUpgradeItem(String s, UpgradeType type, int tier) {
		super(type, tier);
		initMeta(s);
	}

	private void initMeta(String s) {
		setUnlocalizedName(s);
		setTextureName(CursedAddon.MODID + ":" + s);
		setCreativeTab(MainRegistry.machineTab);
	}

	public static class ControlUpgradeFreqPacket implements LeafiaCustomPacketEncoder {
		public String value;

		public ControlUpgradeFreqPacket() {}

		public ControlUpgradeFreqPacket(String value) {
			this.value = value;
		}

		@Override
		public void encode(LeafiaBuf buf) {
			buf.writeFifthString(new FifthString(value != null ? value : ""));
		}

		@Override
		@Nullable
		public Consumer<MessageContext> decode(LeafiaBuf buf) {
			final String decoded = buf.readFifthString().toString();
			return new Consumer<MessageContext>() {
				@Override
				public void accept(MessageContext ctx) {
					EntityPlayerMP player = ctx.getServerHandler().playerEntity;
					if (player == null) return;
					ItemStack stack = player.getHeldItem();
					if (stack != null && stack.getItem() == Wave1BRegistrar.upgrade_control) {
						NBTTagCompound nbt = stack.getTagCompound();
						if (nbt == null) nbt = new NBTTagCompound();
						nbt.setString("freq", decoded);
						stack.setTagCompound(nbt);
					}
					player.inventoryContainer.detectAndSendChanges();
				}
			};
		}
	}

	@SideOnly(Side.CLIENT)
	public void openGUI(ItemStack stack) {
		NBTTagCompound tag = stack.getTagCompound();
		if (tag == null) tag = new NBTTagCompound();
		Minecraft.getMinecraft().displayGuiScreen(new UpgradeControlGUI(tag.getString("freq")));
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (this == Wave1BRegistrar.upgrade_control) {
			if (world.isRemote) {
				openGUI(stack);
			}
			return stack;
		}
		return super.onItemRightClick(stack, world, player);
	}

	@Override
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
		if (this == Wave1BRegistrar.upgrade_control) {
			NBTTagCompound tag = stack.getTagCompound();
			if (tag == null) tag = new NBTTagCompound();
			list.add(I18nUtil.resolveKey("item.upgrade_control.freq", tag.getString("freq")));
			list.add("");
			list.addAll(Arrays.asList(I18nUtil.resolveKey("item.upgrade_control.desc").split("\\$")));
		} else {
			super.addInformation(stack, player, list, bool);
		}
	}
}
