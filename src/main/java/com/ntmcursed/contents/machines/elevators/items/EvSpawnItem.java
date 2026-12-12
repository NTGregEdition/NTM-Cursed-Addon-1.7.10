package com.ntmcursed.contents.machines.elevators.items;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.dev.math.FiaMatrix;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Arrays;
import java.util.List;

public class EvSpawnItem extends AddonItemBase {
	public EvSpawnItem(String s) {
		super(s, "leafia/elevators/chip");
		setMaxStackSize(1);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean flag) {
		MachineTooltip.addBeta(tooltip);
		tooltip.addAll(Arrays.asList(I18nUtil.resolveKey("item.ev_spawn.desc").split("\\$")));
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
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(player.posX, player.posY, player.posZ))
				.rotateY(-player.rotationYaw)
				.translate(0.0D, 0.0D, 1.5D);
		FiaMatrix mat2 = new FiaMatrix()
				.rotateY(-player.rotationYaw)
				.rotateX(player.rotationPitch)
				.translate(0.0D, 0.0D, 1.0D);
		BlockPos pos = new BlockPos(mat.position.xCoord, mat.position.yCoord + 0.5D + mat2.position.yCoord, mat.position.zCoord);
		EvPulleyTE pulley = findPulley(world, pos);
		if (pulley != null) {
			int facingIdx = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
			ForgeDirection playerFacing;
			switch (facingIdx) {
				case 0:
					playerFacing = ForgeDirection.SOUTH;
					break;
				case 1:
					playerFacing = ForgeDirection.WEST;
					break;
				case 2:
					playerFacing = ForgeDirection.NORTH;
					break;
				case 3:
				default:
					playerFacing = ForgeDirection.EAST;
					break;
			}
			float horizontalAngle = facingIdx * 90.0F;
			if (playerFacing.ordinal() == pulley.getBlockMetadata() - 10) {
				if (!world.isRemote) {
					ElevatorEntity elevator = new ElevatorEntity(world);
					if (stack.hasTagCompound()) {
						NBTTagCompound compound = stack.getTagCompound();
						if (compound.hasKey("configuration")) {
							elevator.loadData = compound.getCompoundTag("configuration");
						}
					}
					elevator.setLocationAndAngles(
							pos.getX() + 0.5D,
							pos.getY() + 0.1D,
							pos.getZ() + 0.5D,
							horizontalAngle + 180.0F,
							0.0F
					);
					world.spawnEntityInWorld(elevator);
				}
				if (!player.capabilities.isCreativeMode) {
					stack.stackSize--;
				}
				return stack.stackSize <= 0 ? null : stack;
			} else if (world.isRemote) {
				player.addChatMessage(new ChatComponentTranslation("item.ev_spawn.error.direction")
						.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
			}
		} else if (world.isRemote) {
			player.addChatMessage(new ChatComponentTranslation("item.ev_spawn.error.pulley")
					.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
		}
		return super.onItemRightClick(stack, world, player);
	}
}
