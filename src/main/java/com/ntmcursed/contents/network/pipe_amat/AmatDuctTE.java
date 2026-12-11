package com.ntmcursed.contents.network.pipe_amat;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.lib.Library;
import com.hbm.tileentity.network.TileEntityPipeBaseNT;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.ntmcursed.contents.network.pipe_amat.uninos.AmatNet;
import com.ntmcursed.contents.network.pipe_amat.uninos.AmatNode;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class AmatDuctTE extends TileEntityPipeBaseNT implements LeafiaPacketReceiver {

	protected AmatNode amatNode;
	public long ductPower = -1L;
	private int timeout = 0;

	@Override
	public boolean canConnect(FluidType type, ForgeDirection dir) {
		TileEntity te = worldObj.getTileEntity(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);
		if (te instanceof TileEntityPipeBaseNT && !(te instanceof AmatDuctTE)) {
			return false;
		}
		return super.canConnect(type, dir);
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) {
			return;
		}
		if (!worldObj.isRemote && canUpdate()) {
			if (this.lastType != this.type) {
				if (this.lastType != null) {
					UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, AmatNet.getProvider(this.lastType));
				}
				this.amatNode = null;
				worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
				this.lastType = this.type;
			}
			if (this.amatNode == null || this.amatNode.expired) {
				if (this.shouldCreateNode()) {
					this.amatNode = (AmatNode) UniNodespace.getNode(worldObj, xCoord, yCoord, zCoord, AmatNet.getProvider(type));
					if (this.amatNode == null || this.amatNode.expired) {
						this.amatNode = this.createNodeAmat(type);
						UniNodespace.createNode(worldObj, this.amatNode);
					}
				}
			}
		} else if (worldObj.isRemote) {
			timeout++;
			if (timeout > 5) {
				ductPower = -1L;
			}
		}
	}

	public AmatNode createNodeAmat(FluidType type) {
		return new AmatNode(AmatNet.getProvider(type), new BlockPos(xCoord, yCoord, zCoord)).setConnections(
				new DirPos(xCoord + 1, yCoord, zCoord, Library.POS_X),
				new DirPos(xCoord - 1, yCoord, zCoord, Library.NEG_X),
				new DirPos(xCoord, yCoord + 1, zCoord, Library.POS_Y),
				new DirPos(xCoord, yCoord - 1, zCoord, Library.NEG_Y),
				new DirPos(xCoord, yCoord, zCoord + 1, Library.POS_Z),
				new DirPos(xCoord, yCoord, zCoord - 1, Library.NEG_Z)
		);
	}

	@Override
	public void setType(FluidType type) {
		FluidType prev = this.type;
		this.type = type != null ? type : Fluids.NONE;
		this.markDirty();
		if (worldObj != null && !worldObj.isRemote) {
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
			UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, AmatNet.getProvider(prev));
		}
		this.amatNode = null;
	}

	@Override
	public void invalidate() {
		if (worldObj != null && !worldObj.isRemote) {
			if (this.amatNode != null) {
				UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, AmatNet.getProvider(type));
			}
		}
		super.invalidate();
	}

	@Override
	public String getPacketIdentifier() {
		return "AMAT_DUCT";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 31) {
			ductPower = ((Long) value).longValue();
			timeout = 0;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		long power = 0L;
		if (amatNode != null && amatNode.net != null) {
			power = amatNode.net.power;
		}
		LeafiaPacket._start(this).__write(31, Long.valueOf(power)).__sendToClient(plr);
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) { }

	@Override
	public double affectionRange() {
		return 64.0D;
	}
}
