package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.control;

import api.hbm.block.IToolable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemNameTag;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PWRControlBlock extends AddonBlockBase implements ITooltipProvider, ITileEntityProvider, ILookOverlay, PWRComponentBlock, IToolable {
	private final String variantName;
	@SideOnly(Side.CLIENT)
	private IIcon topIcon;

	public PWRControlBlock(String s) {
		super(Material.iron, Block.soundTypeMetal, s);
		this.variantName = s;
		this.setBlockName("lwr_control");
		if ("reactor_control".equals(s)) {
			this.setBlockTextureName(CursedAddon.MODID + ":reactor_control_side");
		} else {
			this.setBlockTextureName(CursedAddon.MODID + ":pwr/pwr_control_side");
		}
		this.setCreativeTab(MainRegistry.machineTab);
		this.isBlockContainer = true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		if ("reactor_control".equals(variantName)) {
			this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":reactor_control_side");
			this.topIcon = reg.registerIcon(CursedAddon.MODID + ":reactor_control_top");
		} else {
			this.blockIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/pwr_control_side");
			this.topIcon = reg.registerIcon(CursedAddon.MODID + ":pwr/pwr_control_top");
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return (side == 0 || side == 1) ? this.topIcon : this.blockIcon;
	}

	@Override
	public boolean shouldRenderOnGUI() {
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"rawtypes", "unchecked"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addModular(tooltip);
		this.addStandardInfo(stack, player, tooltip, ext);
		MachineTooltip.addUpdate(tooltip, "tile.reactor_control.name");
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
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		super.breakBlock(world, x, y, z, block, meta);
		world.removeTileEntity(x, y, z);
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return meta != 1;
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		if (meta == 1) return null;
		return new PWRControlTE();
	}

	@Override
	public int getRenderType() {
		return -1;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public boolean isNormalCube() {
		return false;
	}

	@Override
	public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		BlockPos top = getTopControl(world, new BlockPos(x, y, z));
		TileEntity entity = world.getTileEntity(top.getX(), top.getY(), top.getZ());
		if (!(entity instanceof PWRControlTE)) {
			return true;
		}
		PWRControlTE control = (PWRControlTE) entity;
		control.updateHeight();
		ItemStack held = player.getHeldItem();
		if (held != null && IToolable.ToolType.getType(held) != null) {
			return false;
		}
		if (held != null && held.getItem() instanceof ItemNameTag) {
			if (!world.isRemote) {
				world.playSoundEffect(top.getX() + 0.5, top.getY() + 0.5, top.getZ() + 0.5, "hbm:item.techBleep", 1.0F, 1.0F);
				if (held.hasDisplayName()) {
					control.name = held.getDisplayName();
				} else {
					control.name = PWRControlTE.defaultName;
				}
				LeafiaPacket._start(entity).__write(2, control.name).__sendToAffectedClients();
				control.markDirty();
			}
			return true;
		}
		return false;
	}

	public BlockPos getTopControl(World world, BlockPos pos) {
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		int upY = y + 1;
		while (upY < 256) {
			if (world.getBlock(x, upY, z) instanceof PWRControlBlock) {
				y = upY;
			} else {
				break;
			}
			upY = y + 1;
		}
		return new BlockPos(x, y, z);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		BlockPos top = getTopControl(world, new BlockPos(x, y, z));
		if (top.getY() + 1 < 256 && world.getBlock(top.getX(), top.getY() + 1, top.getZ()) instanceof PWRControlBlock) {
			return;
		}
		TileEntity entity = world.getTileEntity(top.getX(), top.getY(), top.getZ());
		if (!(entity instanceof PWRControlTE)) {
			return;
		}
		List<String> texts = new ArrayList<String>();
		PWRControlTE control = (PWRControlTE) entity;

		texts.add("§e" + String.format("%01.2f", control.position * control.height) + "m");
		texts.addAll(Arrays.asList(I18nUtil.resolveKey("tile.lwr_control.overlay.desc1").split("\\$")));
		texts.add("");
		texts.add("§8" + control.name);
		texts.addAll(Arrays.asList(I18nUtil.resolveKey("tile.lwr_control.overlay.desc2").split("\\$")));

		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(getUnlocalizedName() + ".name"), 0xFF55FF, 0x3F153F, texts);
	}

	@Override
	public boolean tileEntityShouldCreate(World world, BlockPos pos) {
		int y = pos.getY() + 1;
		return y >= 256 || !(world.getBlock(pos.getX(), y, pos.getZ()) instanceof PWRControlBlock);
	}

	public void updateState(World world, int x, int y, int z) {
		if (world.isRemote) return;
		int meta = world.getBlockMetadata(x, y, z);
		boolean shouldCreateTEbefore = meta != 1;
		boolean shouldCreateTE = tileEntityShouldCreate(world, new BlockPos(x, y, z));
		if (shouldCreateTE != shouldCreateTEbefore) {
			world.setBlockMetadataWithNotify(x, y, z, shouldCreateTE ? 0 : 1, 3);
		}
		Block upBlock = (y + 1 < 256) ? world.getBlock(x, y + 1, z) : null;
		if (upBlock instanceof PWRControlBlock && !this.equals(upBlock)) {
			world.func_147480_a(x, y, z, true);
			return;
		}
		if (y + 1 < 256) updateHeight(world, x, y + 1, z);
		if (y - 1 >= 0) updateHeight(world, x, y - 1, z);
	}

	public void updateHeight(World world, int x, int y, int z) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof PWRControlTE) {
			((PWRControlTE) te).updateHeight();
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighborBlock) {
		super.onNeighborBlockChange(world, x, y, z, neighborBlock);
		updateState(world, x, y, z);
		BlockPos pos = new BlockPos(x, y, z);
		beginDiagnosis(world, pos, pos);
	}

	@Override
	public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, ToolType tool) {
		BlockPos top = getTopControl(world, new BlockPos(x, y, z));
		TileEntity entity = world.getTileEntity(top.getX(), top.getY(), top.getZ());
		if (!(entity instanceof PWRControlTE)) {
			return true;
		}
		PWRControlTE control = (PWRControlTE) entity;
		control.updateHeight();
		if (tool == ToolType.SCREWDRIVER) {
			if (!world.isRemote) {
				double ogPos = control.targetPosition;
				if (player.isSneaking()) {
					control.targetPosition = Math.max(control.targetPosition - 0.25 / control.height, 0);
				} else {
					control.targetPosition = Math.min(control.targetPosition + 0.25 / control.height, 1);
				}
				if (control.targetPosition == ogPos) {
					return false;
				}
				world.playSoundEffect(top.getX() + 0.5, top.getY() + 0.5, top.getZ() + 0.5, "hbm:block.lockOpen", 0.5F, 1.0F);
			}
			return true;
		}
		return false;
	}
}
