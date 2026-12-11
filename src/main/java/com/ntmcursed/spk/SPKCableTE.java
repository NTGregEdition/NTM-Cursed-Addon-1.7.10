package com.ntmcursed.spk;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.BlockPos;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

/** Copy of TileEntityCableBaseNT. */
public class SPKCableTE extends TileEntityLoadedBase implements ISPKConductor {

	protected SPKNode node;

	public boolean pX = false;
	public boolean pY = false;
	public boolean pZ = false;
	public boolean nX = false;
	public boolean nY = false;
	public boolean nZ = false;
	public boolean isCorner = false;

	public final EffectLink[] links = new EffectLink[ForgeDirection.VALID_DIRECTIONS.length];

	public SPKCableTE() {
		for(int i = 0; i < links.length; i++)
			links[i] = new EffectLink(this, ForgeDirection.VALID_DIRECTIONS[i]);
	}

	@Override
	public void updateEntity() {
		if(!worldObj.isRemote) {

			if(this.node == null || this.node.expired) {

				if(this.shouldCreateNode()) {
					this.node = (SPKNode) UniNodespace.getNode(worldObj, xCoord, yCoord, zCoord, SPKNet.THE_NETWORK_PROVIDER);

					if(this.node == null || this.node.expired) {
						this.node = this.createNode();
						UniNodespace.createNode(worldObj, node);
					}
				}
			}
		} else if(isCorner) {
			for(EffectLink link : links) {
				boolean allow = getFromFacing(link.direction);
				if(link.link != null) {
					if(!allow) link.reset();
					else {
						TileEntity te = worldObj.getTileEntity(link.link.getX(), link.link.getY(), link.link.getZ());
						if(te != null && !te.isInvalid()) {
							if(te instanceof SPKCableTE && !link.nonCable) {
								BlockPos back = ((SPKCableTE) te).links[link.direction.getOpposite().ordinal()].link;
								if(back == null || !back.compare(xCoord, yCoord, zCoord))
									link.reset();
							} else if(!link.nonCable)
								link.reset();
						} else
							link.reset();
					}
				}
				for(int d = 1; true; d++) {
					int x = xCoord + link.direction.offsetX * d;
					int y = yCoord + link.direction.offsetY * d;
					int z = zCoord + link.direction.offsetZ * d;
					TileEntity te = worldObj.getTileEntity(x, y, z);
					if(te instanceof SPKCableTE && !te.isInvalid()) {
						SPKCableTE cab = (SPKCableTE) te;
						if(!cab.isCorner) continue;
						if(link.link != null && link.link.compare(x, y, z) && !link.nonCable) break;
						if(cab.getFromFacing(link.direction.getOpposite())) {
							link.setLink(cab);
							break;
						}
					} else if(te instanceof ISPKReceiver && !te.isInvalid()) {
						if(link.link != null && link.link.compare(x, y, z) && link.nonCable) break;
						link.setLinkNonCable(new BlockPos(x, y, z));
						break;
					} else break;
				}
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		// Beams to the next corner reach far outside the block, so the default box would cull them
		return isCorner ? INFINITE_EXTENT_AABB : super.getRenderBoundingBox();
	}

	public boolean shouldCreateNode() {
		return true;
	}

	@Override
	public void invalidate() {
		super.invalidate();

		if(!worldObj.isRemote) {
			if(this.node != null) {
				UniNodespace.destroyNode(worldObj, xCoord, yCoord, zCoord, SPKNet.THE_NETWORK_PROVIDER);
			}
		}
	}

	@SideOnly(Side.CLIENT)
	protected boolean getFromFacing(ForgeDirection facing) {
		switch(facing) {
		case EAST: return pX;
		case UP: return pY;
		case SOUTH: return pZ;
		case WEST: return nX;
		case DOWN: return nY;
		case NORTH: return nZ;
		default: return false;
		}
	}

	public static class EffectLink {
		public BlockPos link = null;
		public boolean emit = false;
		public boolean nonCable = false;
		public final ForgeDirection direction;
		final SPKCableTE self;

		EffectLink(SPKCableTE self, ForgeDirection direction) {
			this.self = self;
			this.direction = direction;
		}

		public void reset() {
			link = null;
			emit = false;
			nonCable = false;
		}

		public void setLink(SPKCableTE other) {
			reset();
			link = new BlockPos(other.xCoord, other.yCoord, other.zCoord);
			EffectLink lnk = other.links[direction.getOpposite().ordinal()];
			if(lnk.link == null || !lnk.link.compare(self.xCoord, self.yCoord, self.zCoord)) {
				lnk.reset();
				lnk.link = new BlockPos(self.xCoord, self.yCoord, self.zCoord);
				emit = true;
			}
		}

		public void setLinkNonCable(BlockPos pos) {
			reset();
			link = pos;
			nonCable = true;
			emit = true;
		}
	}
}
