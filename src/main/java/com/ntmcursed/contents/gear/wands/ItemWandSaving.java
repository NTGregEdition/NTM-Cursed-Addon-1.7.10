package com.ntmcursed.contents.gear.wands;

import com.hbm.blocks.BlockDummyable;
import com.hbm.util.Tuple.Pair;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.gear.Wave4GearPackets;
import com.ntmcursed.contents.gear.wands.NTMStructBuffer.NTMStructVersion;
import com.ntmcursed.contents.gear.wands.NTMStructBuffer.SavingProperty;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.init.Wave4GearRegistrar;
import com.ntmcursed.llib.LeafiaLib;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.exceptions.messages.TextWarningLeafia;
import com.ntmcursed.llib.group.LeafiaMap;
import com.ntmcursed.llib.technical.FifthString;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Random;

public class ItemWandSaving extends AddonItemBase {
	public static volatile ClientActions clientActions = null;

	public interface ClientActions {
		void updateSelectionHighlight(int x0, int y0, int z0, int x1, int y1, int z1);
		void setSelectionBlock(int x, int y, int z);
		void hideSelectionHighlight();
		void setSavingHighlight(boolean show, BlockPos min, BlockPos max);
		void saveProductToDisk(String name, byte[] data);
	}

	public abstract static class SavingBuffer {
		final short identifier;
		LeafiaMap<Block, List<Block>> replMap;

		public SavingBuffer(Random rand) {
			short id = (short) rand.nextInt(65536);
			while (waitingTasks.containsKey(id)) {
				id++;
			}
			identifier = id;
			waitingTasks.put(identifier, this);
		}

		public abstract void confirm(LeafiaBuf buf);
	}

	public static final LeafiaMap<Short, SavingBuffer> waitingTasks = new LeafiaMap<Short, SavingBuffer>();

	public ItemWandSaving(String s, String texPath) {
		super(s, texPath);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		tooltip.add(I18nUtil.resolveKey("desc.creative"));
		tooltip.add(I18nUtil.resolveKey("desc.savingwand.1"));
		tooltip.add(I18nUtil.resolveKey("desc.savingwand.2"));
		tooltip.add(I18nUtil.resolveKey("desc.savingwand.3"));
		tooltip.add(I18nUtil.resolveKey("desc.savingwand.4"));
		tooltip.add(I18nUtil.resolveKey("desc.savingwand.5"));
	}

	public void resizeSelection(NBTTagCompound nbt, ForgeDirection side, boolean shift) {
		int x0 = nbt.getInteger("selectionX0");
		int y0 = nbt.getInteger("selectionY0");
		int z0 = nbt.getInteger("selectionZ0");
		int x1 = nbt.getInteger("selectionX1");
		int y1 = nbt.getInteger("selectionY1");
		int z1 = nbt.getInteger("selectionZ1");
		int add = shift ? -1 : 1;
		switch (side.getOpposite()) {
			case EAST:
				x1 = Math.max(x1 + add, x0);
				break;
			case WEST:
				x0 = Math.min(x0 - add, x1);
				break;
			case UP:
				y1 = Math.max(y1 + add, y0);
				break;
			case DOWN:
				y0 = Math.min(y0 - add, y1);
				break;
			case SOUTH:
				z1 = Math.max(z1 + add, z0);
				break;
			case NORTH:
				z0 = Math.min(z0 - add, z1);
				break;
			default:
				break;
		}
		nbt.setInteger("selectionX0", x0);
		nbt.setInteger("selectionY0", y0);
		nbt.setInteger("selectionZ0", z0);
		nbt.setInteger("selectionX1", x1);
		nbt.setInteger("selectionY1", y1);
		nbt.setInteger("selectionZ1", z1);
		if (clientActions != null) {
			clientActions.updateSelectionHighlight(x0, y0, z0, x1 + 1, y1 + 1, z1 + 1);
		}
	}

	public boolean tryRemove(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		if (stack == null || stack.getItem() != Wave4GearRegistrar.wand_leaf) {
			return false;
		}
		stack.setTagCompound(null);
		player.inventoryContainer.detectAndSendChanges();
		Wave4GearPackets.sendSavingWandRemove(player);
		return true;
	}

	public int trySave(final EntityPlayer player, final String name) {
		ItemStack stack = player.getHeldItem();
		if (stack == null || stack.getItem() != Wave4GearRegistrar.wand_leaf) {
			return 1;
		}
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt == null || !nbt.hasKey("selectionX0") || !nbt.hasKey("selectionX1")) {
			return 2;
		}
		if (player.worldObj == null || player.worldObj.isRemote) {
			return 3;
		}
		final BlockPos start = new BlockPos(nbt.getInteger("selectionX0"), nbt.getInteger("selectionY0"), nbt.getInteger("selectionZ0"));
		final BlockPos size = new BlockPos(
				nbt.getInteger("selectionX1") - nbt.getInteger("selectionX0"),
				nbt.getInteger("selectionY1") - nbt.getInteger("selectionY0"),
				nbt.getInteger("selectionZ1") - nbt.getInteger("selectionZ0")
		);
		double feetY = player.boundingBox != null ? player.boundingBox.minY : player.posY;
		BlockPos playerPos = new BlockPos(
				MathHelper.floor_double(player.posX),
				MathHelper.floor_double(feetY),
				MathHelper.floor_double(player.posZ)
		);
		final BlockPos offset = new BlockPos(
				start.getX() - playerPos.getX(),
				start.getY() - playerPos.getY(),
				start.getZ() - playerPos.getZ()
		);
		final ForgeDirection face = ItemWandLoading.getPlayerHorizontalFacing(player);
		Wave4GearPackets.sendSavingWandSave(player, start, start.add(size));

		final Runnable callback = new Runnable() {
			@Override
			public void run() {
				final World world = player.worldObj;
				if (world == null) {
					throw new RuntimeException("EntityPlayer.worldObj is null during Saving Wand save!");
				}
				int sx = size.getX() + 1;
				int sy = size.getY() + 1;
				int sz = size.getZ() + 1;
				final LeafiaMap<Block, List<Block>> blocks = new LeafiaMap<Block, List<Block>>();
				final List<Pair<SavingProperty, Integer>> tiles = new ArrayList<Pair<SavingProperty, Integer>>();
				final NBTTagList entities = new NBTTagList();

				for (int i = 0; i < sx * sy * sz; i++) {
					int x = Math.floorMod(i, sx);
					int y = Math.floorMod(i / sx, sy);
					int z = Math.floorMod(i / sx / sy, sz);
					int wx = start.getX() + x;
					int wy = start.getY() + y;
					int wz = start.getZ() + z;

					SavingProperty property = new SavingProperty();
					Block block = world.getBlock(wx, wy, wz);
					int meta = world.getBlockMetadata(wx, wy, wz);
					property.block = block;
					property.meta = meta;

					if (block instanceof BlockDummyable && meta < BlockDummyable.offset) {
						property.ignore = true;
					}

					if (!property.ignore) {
						TileEntity entity = world.getTileEntity(wx, wy, wz);
						if (entity != null && !entity.isInvalid()) {
							NBTTagCompound tag = new NBTTagCompound();
							entity.writeToNBT(tag);
							entities.appendTag(tag);
							property.entity = entities.tagCount() - 1;
						}
					}

					if (!tiles.isEmpty()) {
						Pair<SavingProperty, Integer> pair = tiles.get(tiles.size() - 1);
						if (pair.getKey().equals(property) && pair.getValue() <= 8191) {
							pair.value = pair.getValue() + 1;
							continue;
						}
					}

					tiles.add(new Pair<SavingProperty, Integer>(property, 1));
					if (!blocks.containsKey(block)) {
						blocks.put(block, new ArrayList<Block>());
					}
				}

				SavingBuffer task = new SavingBuffer(world.rand) {
					@Override
					public void confirm(LeafiaBuf buf) {
						buf.writeByte(NTMStructVersion.latest.ordinal());
						buf.writeVec3i(offset);
						buf.writeVec3i(size);
						buf.writeByte(NTMStructBuffer.horizontalIndex(face));
						buf.writeShort(blocks.size());
						for (Entry<Block, List<Block>> entry : blocks.entrySet()) {
							Block block = entry.getKey();
							for (int i = 0; i < entry.getValue().size() + 1; i++) {
								if (i > 0) {
									block = entry.getValue().get(i - 1);
									buf.insert(1, 1);
								}
								Object regObj = Block.blockRegistry.getNameForObject(block);
								String regName = regObj != null ? regObj.toString() : "minecraft:air";
								buf.writeFifthString(new FifthString(LeafiaLib.stringSwap(regName, ':', ' ')));
							}
							buf.insert(0, 1);
						}
						if (entities.tagCount() <= 0) {
							buf.writeInt(0);
						} else {
							NBTTagCompound tag = new NBTTagCompound();
							tag.setTag("te", entities);
							ByteArrayOutputStream stream = new ByteArrayOutputStream(0);
							try {
								CompressedStreamTools.writeCompressed(tag, stream);
							} catch (IOException error) {
								player.addChatMessage(new TextWarningLeafia(error.toString()));
								error.printStackTrace();
								return;
							}
							byte[] bytes = stream.toByteArray();
							buf.writeInt(bytes.length);
							buf.writeBytes(bytes);
						}
						for (Pair<SavingProperty, Integer> pair : tiles) {
							SavingProperty property = pair.getKey();
							Integer meta = null;
							buf.insert(pair.getValue(), 13);
							if (property.ignore) {
								buf.insert(0b01, 2);
							} else if (property.replaceAirOnly) {
								buf.insert(0b10, 2);
							} else if (property.entity != null) {
								buf.insert(0b11, 2);
							} else {
								buf.insert(0b00, 2);
							}
							if (property.meta != 0) {
								meta = property.meta;
								buf.insert(1, 1);
							} else {
								buf.insert(0, 1);
							}
							int idx = blocks.indexOf(property.block);
							if (idx == -1) {
								Object regObj = Block.blockRegistry.getNameForObject(property.block);
								throw new LeafiaDevFlaw("Block " + regObj + " couldn't be found!");
							}
							if (!property.ignore) {
								buf.writeShort(idx);
								if (meta != null) {
									buf.insert(meta, 4);
								}
								if (property.entity != null) {
									buf.writeShort(property.entity);
								}
							}
						}
						Wave4GearPackets.sendSavingWandProduct(player, name, buf.toByteArray());
						Wave4GearPackets.sendSavingWandSave(player, null, null);
					}
				};
				try {
					task.confirm(new LeafiaBuf(null));
				} finally {
					waitingTasks.remove(task.identifier);
				}
			}
		};

		// Defer by one server tick so the client displays the gold saving highlight before saving runs.
		LeafiaPassiveServer.queueFunction(new Runnable() {
			@Override
			public void run() {
				LeafiaPassiveServer.queueFunction(callback);
			}
		});
		return 0;
	}

	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		NBTTagCompound nbt = stack != null ? stack.getTagCompound() : null;
		boolean sneak = player.isSneaking();
		if (nbt != null && nbt.hasKey("selectionX0") && nbt.hasKey("selectionX1")) {
			resizeSelection(nbt, ForgeDirection.getOrientation(side), sneak);
			stack.setTagCompound(nbt);
			return true;
		}
		if (nbt == null) {
			nbt = new NBTTagCompound();
		}
		if (sneak && stack != null) {
			nbt.setInteger("selectionX0", x);
			nbt.setInteger("selectionY0", y);
			nbt.setInteger("selectionZ0", z);
			nbt.setInteger("selectionX1", x);
			nbt.setInteger("selectionY1", y);
			nbt.setInteger("selectionZ1", z);
			stack.setTagCompound(nbt);
			if (world.isRemote && clientActions != null) {
				clientActions.setSelectionBlock(x, y, z);
			}
			return true;
		}
		return false;
	}
}
