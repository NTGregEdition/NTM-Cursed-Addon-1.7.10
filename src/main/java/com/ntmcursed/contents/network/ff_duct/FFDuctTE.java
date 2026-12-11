package com.ntmcursed.contents.network.ff_duct;

import api.hbm.fluidmk2.IFluidPipeSingle;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.ntmcursed.contents.network.ff_duct.uninos.FFNet;
import com.ntmcursed.contents.network.ff_duct.uninos.FFNode;
import com.ntmcursed.contents.network.ff_duct.uninos.IFFConductor;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.unsorted.fluids.CursedFluidCompat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

/**
 * Tile entity for Forge Fluid ducts participating in {@link FFNet}.
 */
public class FFDuctTE extends TileEntity implements IFFConductor, IFluidPipeSingle, LeafiaPacketReceiver {

	public FluidType type = Fluids.NONE;
	protected FFNode node;

	@Override
	public void updateEntity() {
		if (!worldObj.isRemote) {
			if (CursedFluidCompat.toFF(type) != null) {
				if (this.node == null || this.node.expired) {
					if (this.shouldCreateNode()) {
						GenNode existing = UniNodespace.getNode(worldObj, xCoord, yCoord, zCoord, FFNet.PROVIDER);
						if (existing instanceof FFNode && !existing.expired) {
							this.node = (FFNode) existing;
						} else {
							this.node = this.createNode();
							UniNodespace.createNode(worldObj, this.node);
						}
					}
				}
			}
		}
	}

	public boolean shouldCreateNode() {
		return true;
	}

	@Override
	public void invalidate() {
		super.invalidate();
		if (worldObj != null && !worldObj.isRemote && node != null) {
			UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, FFNet.PROVIDER);
			node = null;
		}
	}

	@Override
	public void onChunkUnload() {
		super.onChunkUnload();
		if (worldObj != null && !worldObj.isRemote && node != null) {
			UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, FFNet.PROVIDER);
			node = null;
		}
	}

	@Override
	public FluidType getType() {
		return this.type;
	}

	@Override
	public void setType(FluidType type) {
		this.type = type != null ? type : Fluids.NONE;
		this.markDirty();

		if (worldObj != null && !worldObj.isRemote) {
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
			worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
			sendTypeUpdatePacket();
			UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, FFNet.PROVIDER);
		}
		this.node = null;
	}

	@Override
	public boolean canConnect(@Nullable FluidStack stack, ForgeDirection dir) {
		Fluid ff = CursedFluidCompat.toFF(type);
		return dir != ForgeDirection.UNKNOWN
			&& (stack == null || (ff == null ? stack.getFluid() == null : ff.equals(stack.getFluid())));
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		FluidType loaded = Fluids.fromID(compound.getInteger("fluid"));
		this.type = loaded != null ? loaded : Fluids.NONE;
		if (worldObj != null && !worldObj.isRemote) {
			UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, FFNet.PROVIDER);
			this.node = null;
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setInteger("fluid", type.getID());
		super.writeToNBT(compound);
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound compound = new NBTTagCompound();
		writeToNBT(compound);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, compound);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
		readFromNBT(pkt.func_148857_g());
		if (worldObj != null) {
			worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "FF_DUCT";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 31) {
			type = Fluids.fromID((Integer) value);
			if (worldObj != null) {
				worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
			}
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		LeafiaPacket._start(this).__write(31, type.getID()).__sendToClient(plr);
	}

	public void sendTypeUpdatePacket() {
		if (worldObj != null && !worldObj.isRemote) {
			LeafiaPacket._start(this).__write(31, type.getID()).__sendToAffectedClients();
		}
	}
}
