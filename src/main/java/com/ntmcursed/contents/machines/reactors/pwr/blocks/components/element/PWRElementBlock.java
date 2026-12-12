package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.element;

import api.hbm.block.IToolable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.machine.BlockMachineBase;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PWRElementBlock extends BlockMachineBase implements ITooltipProvider, ILookOverlay, PWRComponentBlock {
	private final String variantName;
	@SideOnly(Side.CLIENT)
	private IIcon endIcon;

	public PWRElementBlock(String s) {
		super(Material.iron, 0);
		this.rotatable = false;
		this.variantName = s;
		this.setBlockName("lwr_element");
		if ("reactor_element".equals(s)) {
			this.setBlockTextureName(CursedAddon.MODID + ":reactor_element_side");
		} else if ("reactor_element_blank".equals(s)) {
			this.setBlockTextureName(CursedAddon.MODID + ":reactor_element_base");
		} else {
			this.setBlockTextureName(CursedAddon.MODID + ":pwr/pwr_fuel_side");
		}
		this.setStepSound(Wave2PwrCoreRegistrar.PWR.soundTypePWRTube);
		this.setCreativeTab(MainRegistry.machineTab);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		if ("reactor_element".equals(variantName)) {
			this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":reactor_element_side");
			this.endIcon = reg.registerIcon(CursedAddon.MODID + ":reactor_element_top");
		} else if ("reactor_element_blank".equals(variantName)) {
			this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":reactor_element_base");
			this.endIcon = reg.registerIcon(CursedAddon.MODID + ":reactor_element_top");
		} else {
			this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/pwr_fuel_side");
			this.endIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/pwr_fuel_top");
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return (side == 0 || side == 1) ? this.endIcon : this.blockIcon;
	}

	static void spawnDrop(World world, double x, double y, double z, ItemStack stack) {
		if (world == null || world.isRemote || stack == null || stack.stackSize <= 0) {
			return;
		}
		EntityItem drop = new EntityItem(world, x, y, z, stack.copy());
		if (stack.hasTagCompound()) {
			drop.getEntityItem().setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
		}
		world.spawnEntityInWorld(drop);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (tileEntityShouldCreate(world, new BlockPos(x, y, z))) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof PWRElementTE) {
				PWRElementTE element = (PWRElementTE) te;
				ItemStack stack = element.getStackInSlot(0);
				if (stack != null) {
					spawnDrop(world, x + 0.5, y + 0.5, z + 0.5, stack);
					element.setInventorySlotContents(0, null);
				}
			}
		}
		world.removeTileEntity(x, y, z);
	}

	@Override
	public boolean shouldRenderOnGUI() {
		return true;
	}

	public void check(World world, int x, int y, int z) {
		if (!world.blockExists(x, y, z)) return;
		Chunk chunk = world.getChunkFromBlockCoords(x, z);
		TileEntity entity = chunk.getTileEntityUnsafe(x & 15, y, z & 15);
		if (entity != null) {
			if (entity instanceof PWRElementTE && !entity.isInvalid()) {
				((PWRElementTE) entity).connectUpper();
			}
		} else if (y + 1 >= 256 || !(world.getBlock(x, y + 1, z) instanceof PWRElementBlock)) {
			chunk.func_150806_e(x & 15, y, z & 15);
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighborBlock) {
		super.onNeighborBlockChange(world, x, y, z, neighborBlock);
		if (!world.isRemote) {
			check(world, x, y, z);
			updateState(world, x, y, z);
			BlockPos pos = new BlockPos(x, y, z);
			beginDiagnosis(world, pos, pos);
		}
	}

	@Override
	public void onBlockAdded(final World world, final int x, final int y, final int z) {
		super.onBlockAdded(world, x, y, z);
		updateState(world, x, y, z);
		if (!world.isRemote) {
			LeafiaPassiveServer.queueFunction(new Runnable() {
				@Override
				public void run() {
					BlockPos pos = new BlockPos(x, y, z);
					beginDiagnosis(world, pos, pos);
				}
			});
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		MachineTooltip.addNuclear(tooltip);
		this.addStandardInfo(stack, player, tooltip, ext);
		MachineTooltip.addUpdate(tooltip, "tile.reactor_element.name");
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		if (meta >= 1) {
			return new PWRProxyTE();
		}
		return new PWRElementTE();
	}

	public void updateState(World world, int x, int y, int z) {
		if (world.isRemote) return;
		int meta = world.getBlockMetadata(x, y, z);
		boolean shouldCreateTEbefore = meta == 0;
		boolean shouldCreateTE = tileEntityShouldCreate(world, new BlockPos(x, y, z));
		if (shouldCreateTE != shouldCreateTEbefore) {
			world.setBlockMetadataWithNotify(x, y, z, shouldCreateTE ? 0 : 1, 3);
		}
		Block upBlock = (y + 1 < 256) ? world.getBlock(x, y + 1, z) : null;
		if (upBlock instanceof PWRElementBlock && !this.equals(upBlock)) {
			world.func_147480_a(x, y, z, true);
		}
	}

	public BlockPos getTopElement(World world, BlockPos pos) {
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		int upY = y + 1;
		while (upY < 256) {
			Block block = world.getBlock(x, upY, z);
			if (block instanceof PWRElementBlock && block.equals(world.getBlock(x, y, z))) {
				y = upY;
			} else {
				break;
			}
			upY = y + 1;
		}
		return new BlockPos(x, y, z);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		BlockPos top = getTopElement(world, new BlockPos(x, y, z));
		if (top.getY() + 1 < 256 && world.getBlock(top.getX(), top.getY() + 1, top.getZ()) instanceof PWRElementBlock) {
			return false;
		}
		TileEntity entity = world.getTileEntity(top.getX(), top.getY(), top.getZ());
		if (!(entity instanceof PWRElementTE)) {
			return false;
		}
		PWRElementTE element = (PWRElementTE) entity;

		ItemStack held = player.getHeldItem();
		ItemStack stack = element.getStackInSlot(0);
		if (held == null || held.stackSize <= 0) {
			return false;
		}
		if (stack == null) {
			if (IToolable.ToolType.getType(held) != null) {
				return false;
			}
			if (world.isRemote) return true;
			ItemStack inserted = held.copy();
			inserted.stackSize = 1;
			element.setInventorySlotContents(0, inserted);
			held.stackSize--;
			if (held.stackSize <= 0) {
				player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
			}
			world.playSoundEffect(top.getX() + 0.5, top.getY() + 0.5, top.getZ() + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
			entity.markDirty();
			return true;
		} else if (IToolable.ToolType.getType(held) == IToolable.ToolType.SCREWDRIVER) {
			if (world.isRemote) return true;
			element.setInventorySlotContents(0, null);
			spawnDrop(world, player.posX, player.posY, player.posZ, stack);
			held.damageItem(1, player);
			world.playSoundEffect(top.getX() + 0.5, top.getY() + 0.5, top.getZ() + 0.5, "hbm:block.lockHang", 0.85F, 1.0F);
			world.playSoundEffect(top.getX() + 0.5, top.getY() + 0.5, top.getZ() + 0.5, "hbm:block.pipePlaced", 0.65F, 0.8F);
			entity.markDirty();
			return true;
		}
		return false;
	}

	@Override
	public int getRenderType() {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		BlockPos top = getTopElement(world, new BlockPos(x, y, z));
		if (top.getY() + 1 < 256 && world.getBlock(top.getX(), top.getY() + 1, top.getZ()) instanceof PWRElementBlock) {
			return;
		}
		TileEntity entity = world.getTileEntity(top.getX(), top.getY(), top.getZ());
		if (!(entity instanceof PWRElementTE)) {
			return;
		}
		List<String> texts = new ArrayList<String>();
		PWRElementTE element = (PWRElementTE) entity;

		ItemStack stack = element.getStackInSlot(0);
		if (stack == null) {
			texts.add(I18nUtil.resolveKey("tile.lwr_element.overlay.empty"));
		} else {
			texts.add(stack.getDisplayName());
			if (Wave2PwrCoreRegistrar.clientBridge != null) {
				Wave2PwrCoreRegistrar.clientBridge.addElementOverlayItemInfo(stack, null, texts);
			}
		}

		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFF55FF, 0x3F153F, texts);
	}

	@Override
	public boolean tileEntityShouldCreate(World world, BlockPos pos) {
		int upY = pos.getY() + 1;
		return upY >= 256 || !(world.getBlock(pos.getX(), upY, pos.getZ()) instanceof PWRElementBlock);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
		super.randomDisplayTick(world, x, y, z, rand);
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof PWRElementTE) {
			PWRElementTE element = (PWRElementTE) te;
			ItemStack stack = element.getStackInSlot(0);
			if (stack != null && stack.getItem() != null) {
				String regName = String.valueOf(Item.itemRegistry.getNameForObject(stack.getItem())).toLowerCase();
				String unloc = stack.getItem().getUnlocalizedName().toLowerCase();
				if (regName.contains("blazingbalefire") || unloc.contains("blazingbalefire")) {
					if (Wave2PwrCoreRegistrar.clientBridge != null) {
						Wave2PwrCoreRegistrar.clientBridge.spawnBalefireParticles(world, x, y, z, rand);
					}
				}
			}
		}
	}
}
