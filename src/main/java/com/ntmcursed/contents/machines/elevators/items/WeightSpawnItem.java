package com.ntmcursed.contents.machines.elevators.items;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.contents.machines.elevators.EvShaftNeo;
import com.ntmcursed.contents.machines.elevators.weight.EvWeightEntity;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

public class WeightSpawnItem extends AddonItemBase {
	public WeightSpawnItem(String s) {
		super(s, "leafia/elevators/chip");
		setMaxStackSize(1);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean flag) {
		MachineTooltip.addBeta(tooltip);
		super.addInformation(stack, player, tooltip, flag);
	}

	public EvPulleyTE findPulley(World world, BlockPos basePos) {
		for (int i = basePos.getY(); i < 255; i++) {
			TileEntity te = world.getTileEntity(basePos.getX(), i, basePos.getZ());
			if (te instanceof EvPulleyTE) {
				return (EvPulleyTE) te;
			}
		}
		return null;
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (world.getBlock(x, y, z) instanceof EvShaftNeo) {
			int meta = world.getBlockMetadata(x, y, z);
			ForgeDirection face = EvShaftNeo.directionFromMeta(meta);
			float angle = EvShaftNeo.horizontalAngleFromMeta(meta);
			BlockPos centerPos = new BlockPos(x + face.offsetX, y + face.offsetY, z + face.offsetZ);
			EvPulleyTE pulley = findPulley(world, centerPos);
			if (pulley != null) {
				if (!world.isRemote) {
					if (!player.capabilities.isCreativeMode) {
						stack.stackSize--;
					}
					EvWeightEntity entity = new EvWeightEntity(world);
					entity.setLocationAndAngles(
							x + 0.5D - face.offsetX * 0.4D,
							y,
							z + 0.5D - face.offsetZ * 0.4D,
							angle - 90.0F,
							0.0F
					);
					world.spawnEntityInWorld(entity);
					player.inventoryContainer.detectAndSendChanges();
				}
			} else if (world.isRemote) {
				player.addChatMessage(new ChatComponentTranslation("item.ev_spawn.error.pulley")
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
			}
		} else if (world.isRemote) {
			player.addChatMessage(new ChatComponentTranslation("item.ev_spawn.error.pulley")
					.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
		}
		return true;
	}
}
