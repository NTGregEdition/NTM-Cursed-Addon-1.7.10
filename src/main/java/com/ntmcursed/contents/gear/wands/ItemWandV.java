package com.ntmcursed.contents.gear.wands;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.machines.reactors.pwr.PWRDiagnosis;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.dev.LeafiaDebug.Tracker;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket.JumpingRBMKParticle;
import com.ntmcursed.llib.group.LeafiaMap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

import java.util.List;

public class ItemWandV extends AddonItemBase {
	public static boolean remote = false;

	public ItemWandV(String s, String texture) {
		super(s, texture);
	}

	public enum DebuggerMode {
		DEFAULT_TRACKER,
		PWR_SET_CORE,
		PWR_PRINT_CORE,
		PRINT_ROAD_NOISE,
		JUMPING_RBMK_TEST,
		STRUCTURAL_INTEGRITY_TEST
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (stack == null || !(stack.getItem() instanceof ItemWandV)) {
			return false;
		}
		BlockPos pos = new BlockPos(x, y, z);
		switch (getMode(stack)) {
			case STRUCTURAL_INTEGRITY_TEST:
				if (!world.isRemote) {
					com.ntmcursed.misc.StructuralIntegrityHandler.handleBlock(world, pos);
					player.addChatMessage(new ChatComponentText("StructuralIntegrityHandler evaluated " + x + "," + y + "," + z));
				}
				break;
			case JUMPING_RBMK_TEST:
				if (!world.isRemote) {
					Block block = world.getBlock(x, y, z);
					if (block instanceof RBMKBase) {
						int[] core = ((RBMKBase) block).findCore(world, x, y, z);
						if (core != null) {
							new JumpingRBMKParticle(new BlockPos(core[0], core[1], core[2])).emitServer(world);
						}
					}
				}
				break;
			case PRINT_ROAD_NOISE:
				if (!world.isRemote) {
					com.ntmcursed.contents.worldgen.lib.SellacityRoadChunk road =
							new com.ntmcursed.contents.worldgen.lib.SellacityRoadChunk(world.rand);
					int roadCells = 0;
					for (int cell : road.data) {
						if (cell != 0) {
							roadCells++;
						}
					}
					player.addChatMessage(new ChatComponentText("SellacityRoadChunk: " + roadCells + "/" + road.data.length + " road cells"));
				}
				break;
			case PWR_PRINT_CORE:
				if (!world.isRemote) {
					TileEntity te = world.getTileEntity(x, y, z);
					if (te != null) {
						NBTTagCompound tag = new NBTTagCompound();
						te.writeToNBT(tag);
						if (tag.hasKey("corePosX")) {
							LeafiaDebug.debugPos(
									world,
									new BlockPos(tag.getInteger("corePosX"), tag.getInteger("corePosY"), tag.getInteger("corePosZ")),
									3.0F,
									0x00FFFF,
									"Core"
							);
						}
					}
				}
				break;
			case PWR_SET_CORE:
				if (!world.isRemote) {
					PWRDiagnosis.cleanup();
					PWRDiagnosis diagnosis = new PWRDiagnosis(world, pos);
					diagnosis.forcedCorePos = pos;
					diagnosis.addPosition(pos);
					player.addChatMessage(new ChatComponentText("PWR core set!"));
				}
				break;
			case DEFAULT_TRACKER:
			default:
				if (!world.isRemote) {
					if (player.isSneaking()) {
						MovingObjectPosition pos1 = Library.rayTrace(player, 500.0D, 1.0F);
						if (pos1 != null && pos1.typeOfHit == MovingObjectType.BLOCK) {
							BlockPos hitPos = new BlockPos(pos1.blockX, pos1.blockY, pos1.blockZ);
							Tracker.selected = hitPos;
							LeafiaDebug.flagDebug();
							LeafiaMap<BlockPos, String> subjects = Tracker.getSubjects();
							if (!subjects.containsKey(hitPos)) {
								subjects.put(hitPos, Character.toString((char) (97 + subjects.size())));
								Tracker.notifySubjectMapChanges(remote);
								LeafiaDebug.debugLog(world, "Added " + (remote ? "remote" : "server") + " watch \"" + subjects.get(hitPos) + "\"");
							} else {
								LeafiaDebug.debugLog(world, "Selected " + (remote ? "remote" : "server") + " watch \"" + subjects.get(hitPos) + "\"");
							}
							Tracker.notifySelectionChange();
						}
					} else {
						double feetY = player.boundingBox != null ? player.boundingBox.minY : player.posY;
						int px = MathHelper.floor_double(player.posX);
						int py = MathHelper.floor_double(feetY) - 1;
						int pz = MathHelper.floor_double(player.posZ);
						BlockPos below = new BlockPos(px, py, pz);
						Block block = world.getBlock(px, py, pz);
						int meta = world.getBlockMetadata(px, py, pz);
						Material mat = block.getMaterial();
						Object regName = Block.blockRegistry.getNameForObject(block);
						LeafiaDebug.debugPos(world, below, 15.0F, 0x40FF00,
								"CLASS: " + block.getClass().getSimpleName(),
								"REGISTRY: " + regName,
								EnumChatFormatting.YELLOW + "-----------",
								EnumChatFormatting.GREEN + "BLK: !blocksMovement: " + pfx(!block.getBlocksMovement(world, px, py, pz)),
								"BLK: isCollidable: " + pfx(block.isCollidable()),
								"BLK: isNormalCube: " + pfx(block.isNormalCube(world, px, py, pz)),
								"TEST: " + pfx(ModBlocks.fallout.canPlaceBlockAt(world, px, py, pz)),
								EnumChatFormatting.YELLOW + "-----------",
								"STAT: renderAsNormalBlock: " + pfx(block.renderAsNormalBlock()),
								"STAT: isOpaqueCube: " + pfx(block.isOpaqueCube()),
								"STAT: renderType: " + block.getRenderType(),
								EnumChatFormatting.YELLOW + "-----------",
								"MAT: Class: " + mat.getClass().getSimpleName(),
								"MAT: isOpaque: " + pfx(mat.isOpaque()),
								"MAT: isSolid: " + pfx(mat.isSolid()),
								EnumChatFormatting.YELLOW + "-----------",
								"META: " + meta
						);
					}
				} else {
					clickClient(world, player, pos, hitX, hitY, hitZ);
				}
				break;
		}
		return true;
	}

	public String pfx(boolean flag) {
		return flag ? EnumChatFormatting.DARK_GREEN + "true" : EnumChatFormatting.DARK_RED + "false";
	}

	@SideOnly(Side.CLIENT)
	public void clickClient(World world, EntityPlayer player, BlockPos pos, float hitX, float hitY, float hitZ) {
		// BakedModelUtil / ParticleDecalFlow do not exist in 1.7.10 HBM.
	}

	@Override
	public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer playerIn, EntityLivingBase target) {
		return super.itemInteractionForEntity(stack, playerIn, target);
	}

	public DebuggerMode getMode(ItemStack stack) {
		NBTTagCompound nbt = stack != null ? stack.getTagCompound() : null;
		int mode = nbt != null ? nbt.getInteger("mode") : 0;
		DebuggerMode[] values = DebuggerMode.values();
		if (mode < 0 || mode >= values.length) {
			return DebuggerMode.DEFAULT_TRACKER;
		}
		return values[mode];
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (stack != null && stack.getItem() instanceof ItemWandV) {
			if (player.isSneaking() && getMode(stack) == DebuggerMode.DEFAULT_TRACKER) {
				if (!world.isRemote && Tracker.selected != null) {
					LeafiaDebug.flagDebug();
					Tracker.selected = null;
					LeafiaDebug.debugLog(world, "Unselected watch");
					Tracker.notifySelectionChange();
				}
			} else if (!world.isRemote) {
				NBTTagCompound nbt = stack.getTagCompound();
				if (nbt == null) {
					nbt = new NBTTagCompound();
				}
				int mode = nbt.getInteger("mode") + 1;
				if (mode >= DebuggerMode.values().length) {
					mode = 0;
				}
				nbt.setInteger("mode", mode);
				player.addChatMessage(new ChatComponentText("Set mode " + DebuggerMode.values()[mode].name()));
				stack.setTagCompound(nbt);
				player.inventoryContainer.detectAndSendChanges();
			}
		}
		return stack;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		tooltip.add(I18nUtil.resolveKey("desc.debugwand"));
		tooltip.add("Hold in hotbar / off-item slot to show NTM:LCE debugging info");
	}
}
