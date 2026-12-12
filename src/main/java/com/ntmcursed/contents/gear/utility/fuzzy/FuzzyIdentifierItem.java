package com.ntmcursed.contents.gear.utility.fuzzy;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.blocks.BlockDummyable;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import com.ntmcursed.contents.network.ff_duct.FFDuctTE;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.interfaces.wave1b.IFuzzyCompatible;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

import java.util.List;

public class FuzzyIdentifierItem extends AddonItemBase implements IItemFluidIdentifier {
	static int index = 0;

	public FuzzyIdentifierItem(String s) {
		super(s, "leafia/" + s);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void getSubItems(Item item, CreativeTabs tab, List items) {
		if (tab == this.getCreativeTab()) {
			items.add(new ItemStack(this));
		}
	}

	public static FluidType getType(ItemStack stack) {
		if (stack == null || !stack.hasTagCompound()) {
			return Fluids.NONE;
		}
		String type = stack.getTagCompound().getString("fluidtype");
		FluidType resolved = Fluids.fromName(type);
		return resolved != null ? resolved : Fluids.NONE;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		if (stack == null || !(stack.getItem() instanceof FuzzyIdentifierItem)) {
			return;
		}
		FluidType f = getType(stack);
		list.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("desc.leafia.fuzzy.howto"));
		list.add("");
		if (f != null && f != Fluids.NONE) {
			list.add(I18nUtil.resolveKey("desc.leafia.fuzzy.set"));
			list.add("   " + f.getLocalizedName());
		} else {
			list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("desc.leafia.fuzzy.unset"));
		}
	}

	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (stack != null && stack.getItem() instanceof FuzzyIdentifierItem) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof TileEntityPipeBaseNT) {
				TileEntityPipeBaseNT duct = (TileEntityPipeBaseNT) te;
				FluidType handType = getType(world, x, y, z, stack);
				if (handType != duct.getType()) {
					if (player.isSneaking()) {
						NBTTagCompound nbt = stack.getTagCompound();
						if (nbt == null) {
							nbt = new NBTTagCompound();
						}
						nbt.setString("fluidtype", duct.getType().getName());
						stack.setTagCompound(nbt);
						if (!world.isRemote) {
							world.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
						} else {
							player.addChatMessage(new ChatComponentTranslation("item.fuzzy_identifier.message", duct.getType().getLocalizedName())
									.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW)));
						}
					} else {
						spreadType(world, x, y, z, handType, duct.getType(), 256);
					}
				}
				return true;
			} else if (te instanceof FFDuctTE) {
				FFDuctTE duct = (FFDuctTE) te;
				FluidType handType = getType(world, x, y, z, stack);
				if (handType != duct.getType()) {
					if (player.isSneaking()) {
						NBTTagCompound nbt = stack.getTagCompound();
						if (nbt == null) {
							nbt = new NBTTagCompound();
						}
						nbt.setString("fluidtype", duct.getType().getName());
						stack.setTagCompound(nbt);
						if (!world.isRemote) {
							world.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
						} else {
							player.addChatMessage(new ChatComponentTranslation("item.fuzzy_identifier.message", duct.getType().getLocalizedName())
									.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW)));
						}
					} else {
						spreadTypeFF(world, x, y, z, handType, duct.getType(), 256);
					}
				}
				return true;
			} else if (player.isSneaking()) {
				Block block = world.getBlock(x, y, z);
				if (block instanceof BlockDummyable) {
					int[] core = ((BlockDummyable) block).findCore(world, x, y, z);
					if (core != null) {
						te = world.getTileEntity(core[0], core[1], core[2]);
					}
				}
				if (te != null) {
					if (te instanceof IFuzzyCompatible) {
						FluidType fluid = ((IFuzzyCompatible) te).getOutputType();
						if (fluid == null) {
							fluid = Fluids.NONE;
						}
						NBTTagCompound nbt = stack.getTagCompound();
						if (nbt == null) {
							nbt = new NBTTagCompound();
						}
						nbt.setString("fluidtype", fluid.getName());
						stack.setTagCompound(nbt);
						if (!world.isRemote) {
							world.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
						} else {
							player.addChatMessage(new ChatComponentTranslation("item.fuzzy_identifier.message", fluid.getLocalizedName())
									.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW)));
						}
						return true;
					} else if (te instanceof IFluidStandardSenderMK2) {
						if (!world.isRemote) {
							IFluidStandardSenderMK2 mk2 = (IFluidStandardSenderMK2) te;
							FluidTank[] sending = mk2.getSendingTanks();
							if (sending == null || sending.length <= 0) {
								return false;
							}
							if (index >= sending.length) {
								index = 0;
							}
							FluidType fluid = sending[index].getTankType();
							index++;
							NBTTagCompound nbt = stack.getTagCompound();
							if (nbt == null) {
								nbt = new NBTTagCompound();
							}
							nbt.setString("fluidtype", fluid.getName());
							stack.setTagCompound(nbt);
							player.inventoryContainer.detectAndSendChanges();
							world.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
							Wave4GearPackets.sendFuzzyResponse(player, fluid);
						}
						return true;
					}
				}
			}
		}
		return false;
	}

	public static void spreadType(World world, int x, int y, int z, FluidType hand, FluidType pipe, int depth) {
		if (depth > 0) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof TileEntityPipeBaseNT) {
				TileEntityPipeBaseNT duct = (TileEntityPipeBaseNT) te;
				if (duct.getType() == pipe) {
					duct.setType(hand);
					duct.markDirty();
					spreadType(world, x + 1, y, z, hand, pipe, depth - 1);
					spreadType(world, x, y + 1, z, hand, pipe, depth - 1);
					spreadType(world, x, y, z + 1, hand, pipe, depth - 1);
					spreadType(world, x - 1, y, z, hand, pipe, depth - 1);
					spreadType(world, x, y - 1, z, hand, pipe, depth - 1);
					spreadType(world, x, y, z - 1, hand, pipe, depth - 1);
				}
			}
		}
	}

	public static void spreadTypeFF(World world, int x, int y, int z, FluidType hand, FluidType pipe, int depth) {
		if (depth > 0) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof FFDuctTE) {
				FFDuctTE duct = (FFDuctTE) te;
				if (duct.getType() == pipe) {
					duct.setType(hand);
					duct.markDirty();
					spreadTypeFF(world, x + 1, y, z, hand, pipe, depth - 1);
					spreadTypeFF(world, x, y + 1, z, hand, pipe, depth - 1);
					spreadTypeFF(world, x, y, z + 1, hand, pipe, depth - 1);
					spreadTypeFF(world, x - 1, y, z, hand, pipe, depth - 1);
					spreadTypeFF(world, x, y - 1, z, hand, pipe, depth - 1);
					spreadTypeFF(world, x, y, z - 1, hand, pipe, depth - 1);
				}
			}
		}
	}

	@Override
	public FluidType getType(World world, int x, int y, int z, ItemStack stack) {
		return getType(stack);
	}

	public static void handleServerSetFluid(EntityPlayerMP player, String fluidName) {
		ItemStack stack = player.inventory.getItemStack();
		if (stack != null && stack.getItem() instanceof FuzzyIdentifierItem) {
			NBTTagCompound nbt = stack.getTagCompound();
			if (nbt == null) {
				nbt = new NBTTagCompound();
			}
			nbt.setString("fluidtype", fluidName == null ? Fluids.NONE.getName() : fluidName);
			stack.setTagCompound(nbt);
			player.updateHeldItem();
			player.worldObj.playSoundAtEntity(player, "hbm:item.techBleep", 1.0F, 1.0F);
		}
	}
}
