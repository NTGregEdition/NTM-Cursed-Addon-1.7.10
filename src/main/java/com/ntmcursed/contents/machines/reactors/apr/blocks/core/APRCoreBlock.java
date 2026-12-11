package com.ntmcursed.contents.machines.reactors.apr.blocks.core;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.inventory.RecipesCommon.MetaBlock;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.apr.blocks.APRComponentBlock.APRComponentType;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockDummyable;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.dev.math.FiaMatrix.RotationOrder;
import com.ntmcursed.init.Wave3AprRegistrar;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Map;

public class APRCoreBlock extends AddonBlockDummyable implements ITooltipProvider {
	public APRCoreBlock(Material materialIn, String s) {
		super(materialIn, s);
		setStepSound(soundTypeMetal);
		setCreativeTab(MainRegistry.controlTab);
		setBlockTextureName(CursedAddon.MODID + ":apr/apr_plating_dark");
	}

	public static void generateTorus(BlockPos pos, double radius, Map<BlockPos, MetaBlock> poses) {
		BlockPos down = pos.add(0, -1, 0);
		generateCircle(down, radius + 0.5D, poses, 3, false);
		generateCircle(down, radius - 0.5D, poses, 3, false);
		generateCircle(down, radius + 1.0D, poses, 3, false);
		generateCircle(down, radius - 1.0D, poses, 3, false);
		generateCircle(pos, radius, poses, 5, true);
	}

	public static void generateCircle(BlockPos center, double radius, Map<BlockPos, MetaBlock> poses, int depth, boolean isInner) {
		double subdivs = Math.floor(radius * 2.0D * Math.PI / 4.0D);
		if (subdivs <= 0) {
			return;
		}
		FiaMatrix mat = new FiaMatrix(Vec3.createVectorHelper(0.5D, 0.5D, 0.5D));
		MetaBlock hull = new MetaBlock(Wave3AprRegistrar.apr_component, APRComponentType.HULL_ASSEMBLED.ordinal());
		MetaBlock support = new MetaBlock(Wave3AprRegistrar.apr_component, APRComponentType.SUPPORT.ordinal());
		MetaBlock inner = new MetaBlock(Wave3AprRegistrar.apr_component, APRComponentType.BLADES.ordinal());
		for (int i = 0; i <= subdivs; i++) {
			double ratio = i / subdivs;
			FiaMatrix rot = mat.rotate(RotationOrder.XYZ, 0.0D, ratio * 90.0D, 0.0D);
			Vec3 translated = rot.translate(0.0D, 0.0D, -radius + 0.25D).position;
			int ox = MathHelper.floor_double(translated.xCoord);
			int oz = MathHelper.floor_double(translated.zCoord);
			MetaBlock state = (ox == 0 || oz == 0) ? support : hull;
			for (int y = 0; y >= -depth; y--) {
				MetaBlock layer = (isInner && y < 0 && y > -depth) ? inner : state;
				poses.put(center.add(ox, y, oz), layer);
				poses.put(center.add(-ox, y, oz), layer);
				poses.put(center.add(ox, y, -oz), layer);
				poses.put(center.add(-ox, y, -oz), layer);
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		MachineTooltip.addMultiblock(tooltip);
		MachineTooltip.addCore(tooltip);
		addStandardInfo(stack, player, tooltip, ext);
	}

	@Override
	public int[] getDimensions() {
		return new int[] { 0, 0, 2, 2, 1, 1 };
	}

	@Override
	public int getOffset() {
		return 2;
	}

	@Override
	protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
		super.fillSpace(world, x, y, z, dir, o);
		x += dir.offsetX * o;
		z += dir.offsetZ * o;
		MultiblockHandlerXR.fillSpace(world, x, y, z, new int[] { 0, 0, 1, 1, 2, -2 }, this, dir);
		MultiblockHandlerXR.fillSpace(world, x, y, z, new int[] { 0, 0, 1, 1, -2, 2 }, this, dir);
		MultiblockHandlerXR.fillSpace(world, x, y, z, new int[] { 1, -1, 0, 0, 0, 0 }, this, dir);
		makeExtra(world, x, y + 1, z);
	}

	@Override
	public boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
		x += dir.offsetX * o;
		z += dir.offsetZ * o;
		if (!MultiblockHandlerXR.checkSpace(world, x, y, z, new int[] { 0, 0, 1, 1, 2, -2 }, x, y, z, dir)) {
			return false;
		}
		if (!MultiblockHandlerXR.checkSpace(world, x, y, z, new int[] { 0, 0, 1, 1, -2, 2 }, x, y, z, dir)) {
			return false;
		}
		if (!MultiblockHandlerXR.checkSpace(world, x, y, z, new int[] { 1, -1, 0, 0, 0, 0 }, x, y, z, dir)) {
			return false;
		}
		return MultiblockHandlerXR.checkSpace(world, x, y, z, getDimensions(), x, y, z, dir);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		if (meta >= 12) {
			return new APRCoreTE();
		} else if (meta >= BlockDummyable.extra) {
			return new TileEntityProxyCombo(false, false, true);
		}
		return null;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (player.isSneaking()) {
			return false;
		}
		int[] core = findCore(world, x, y, z);
		if (core != null) {
			TileEntity tile = world.getTileEntity(core[0], core[1], core[2]);
			if (tile instanceof APRCoreTE) {
				APRCoreTE te = (APRCoreTE) tile;
				boolean canAssemble = te.checkAssembled();
				if (world.isRemote) {
					if (!te.assembled && !canAssemble) {
						FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, core[0], core[1], core[2]);
					}
					return true;
				} else {
					if (!te.assembled) {
						te.assembled = canAssemble;
						if (canAssemble) {
							te.onAssemble();
						}
						return true;
					}
					FMLNetworkHandler.openGui(player, CursedAddon.instance, 0, world, core[0], core[1], core[2]);
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (!world.isRemote) {
			int[] core = findCore(world, x, y, z);
			if (core != null) {
				TileEntity tile = world.getTileEntity(core[0], core[1], core[2]);
				if (tile instanceof APRCoreTE) {
					((APRCoreTE) tile).disassemble(new BlockPos(core[0], core[1], core[2]));
				}
			}
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	public void onBlockExploded(World world, int x, int y, int z, Explosion explosion) {
		if (!world.isRemote) {
			int[] core = findCore(world, x, y, z);
			if (core != null) {
				TileEntity tile = world.getTileEntity(core[0], core[1], core[2]);
				if (tile instanceof APRCoreTE) {
					((APRCoreTE) tile).disassemble(new BlockPos(core[0], core[1], core[2]));
				}
			}
		}
		super.onBlockExploded(world, x, y, z, explosion);
	}
}
