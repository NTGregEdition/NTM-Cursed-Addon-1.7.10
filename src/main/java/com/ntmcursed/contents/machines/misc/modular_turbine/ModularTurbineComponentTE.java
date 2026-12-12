package com.ntmcursed.contents.machines.misc.modular_turbine;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.ntmcursed.contents.machines.misc.modular_turbine.ModularTurbineBlockBase.TurbineComponentType;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE;
import com.ntmcursed.contents.machines.misc.modular_turbine.core.MTCoreTE.TurbineAssembly;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class ModularTurbineComponentTE extends TileEntityLoadedBase implements IMTStageUpgradeContributor, IMTMachineUpgradeContributor {
	public MTCoreTE core;
	public TurbineAssembly assembly;

	public void setBlockType(Block block) {
		this.blockType = block;
	}

	@Override
	public boolean canUpdate() {
		return false;
	}

	protected ModularTurbineComponentTE getTEFromShaftPos(int px, int py, int pz, ForgeDirection myDir) {
		if (worldObj == null) {
			return null;
		}
		Block b = worldObj.getBlock(px, py, pz);
		if (b instanceof ModularTurbineBlockBase) {
			ModularTurbineBlockBase other = (ModularTurbineBlockBase) b;
			int[] coreCoords = other.findCore(worldObj, px, py, pz);
			if (coreCoords != null) {
				TileEntity te = worldObj.getTileEntity(coreCoords[0], coreCoords[1], coreCoords[2]);
				if (te instanceof ModularTurbineComponentTE) {
					ModularTurbineComponentTE mte = (ModularTurbineComponentTE) te;
					int meta = worldObj.getBlockMetadata(coreCoords[0], coreCoords[1], coreCoords[2]);
					ForgeDirection facing = ModularTurbineBlockBase.getAssemblyFacingFromMeta(meta);
					if (ModularTurbineBlockBase.sameAxis(facing, myDir)) {
						return mte;
					}
				}
			}
		}
		return null;
	}

	AxisAlignedBB local$renderAABB;

	@SideOnly(Side.CLIENT)
	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		if (local$renderAABB == null) {
			local$renderAABB = AxisAlignedBB.getBoundingBox(
				xCoord - 5, yCoord - 1, zCoord - 5,
				xCoord + 6, yCoord + 10, zCoord + 6
			);
		}
		return local$renderAABB;
	}

	public boolean local$firstRender = true;
	public ModularTurbineComponentTE local$nextBlade;

	public void local$checkForBlades(boolean rebuild) {
		ForgeDirection face = ModularTurbineBlockBase.getAssemblyFacingFromMeta(getBlockMetadata());
		boolean valid = false;
		Block block = getBlockType();
		if (block instanceof ModularTurbineBlockBase) {
			ModularTurbineBlockBase base = (ModularTurbineBlockBase) block;
			valid = true;
			if (local$nextBlade != null && local$nextBlade.isInvalid()) {
				local$nextBlade = null;
				rebuild = true;
			}
			if (rebuild && local$nextBlade == null && face != ForgeDirection.UNKNOWN) {
				int sy = yCoord + base.shaftHeight();
				ModularTurbineComponentTE te = getTEFromShaftPos(xCoord + face.offsetX, sy + face.offsetY, zCoord + face.offsetZ, face);
				if (te != null && te.getBlockType() instanceof ModularTurbineBlockBase) {
					ModularTurbineBlockBase other = (ModularTurbineBlockBase) te.getBlockType();
					if (other.componentType() == TurbineComponentType.BLADES) {
						local$nextBlade = te;
					}
				}
			}
		}
		if (!valid) {
			local$nextBlade = null;
		}
	}

	@Override
	public void invalidate() {
		if (core != null) {
			core.disassemble();
		}
		super.invalidate();
	}
}
