package com.ntmcursed.contents.network;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.ntmcursed.dev.NTMFNBT;
import com.ntmcursed.fluids.traits.FT_LFTRCoolant;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

/**
 * Forge {@link FluidTank} / {@link FluidStack} NBT compatibility and LFTR mixture/heat blending helpers.
 * Also delegates to {@link NTMFNBT} for HBM {@link com.hbm.inventory.fluid.tank.FluidTank} helpers.
 */
public final class FFNBT {

	private FFNBT() { }

	/**
	 * Checks whether {@code sending} fluid stack tags are compatible with {@code receiving} tank contents.
	 */
	public static boolean areTagsCompatible(FluidStack sending, FluidTank receiving) {
		if (sending == null || receiving == null || receiving.getFluid() == null) {
			return true;
		}
		NBTTagCompound sendingTag = sending.tag;
		NBTTagCompound receivingTag = receiving.getFluid().tag;
		if (receivingTag == null) {
			return true;
		}
		if (receivingTag.equals(sendingTag)) {
			return true;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(sending.getFluid());
		if (ntmf != null && ntmf != Fluids.NONE && ntmf.hasTrait(FT_LFTRCoolant.class)) {
			return true;
		}
		return false;
	}

	/**
	 * Transfers/blends NBT tags (including LFTR fuel mixture and heat) from {@code sending} to {@code receiving}.
	 */
	public static void transferTags(FluidTank sending, FluidTank receiving) {
		if (sending == null || receiving == null) {
			return;
		}
		FluidStack src = sending.getFluid();
		FluidStack dst = receiving.getFluid();
		if (src == null || dst == null) {
			return;
		}
		NBTTagCompound sendingTag = src.tag;
		if (sendingTag == null) {
			return;
		}
		NBTTagCompound receivingTag = dst.tag;
		if (receivingTag == null) {
			receivingTag = new NBTTagCompound();
			CursedFluidCompat.copyTagEntries(sendingTag, receivingTag);
			dst.tag = receivingTag;
		}
		FluidType ntmf = CursedFluidCompat.fromFF(src.getFluid());
		if (ntmf != null && ntmf != Fluids.NONE && ntmf.hasTrait(FT_LFTRCoolant.class)) {
			CursedFluidCompat.transferStats(src, dst, 1.0D);
		}
	}

	public static NBTTagCompound getNBT(com.hbm.inventory.fluid.tank.FluidTank tank) {
		return NTMFNBT.getNBT(tank);
	}

	public static void setNBT(com.hbm.inventory.fluid.tank.FluidTank tank, NBTTagCompound nbt) {
		NTMFNBT.setNBT(tank, nbt);
	}
}
