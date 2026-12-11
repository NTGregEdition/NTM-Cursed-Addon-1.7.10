package com.ntmcursed.dfc;

import com.hbm.tileentity.machine.TileEntityCore;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Aim of a DFC component plus the last beam result, so renderers need no ray search of their own. */
public final class DfcAim {

	public boolean set;
	public int tx;
	public int ty;
	public int tz;

	public double dirX;
	public double dirY;
	public double dirZ;

	public boolean beamActive;
	public float beamLength;
	public boolean beamHitCore;

	/** Distance from the last findCore call: to the core, to the blocking voxel, or the range when nothing was hit. */
	public double lastDistance;

	/** Core found by the last findCore call, null when the beam does not reach one. Valid on both sides. */
	public TileEntityCore core;

	/** Client-only looping sound owned by com.ntmcursed.client.fx.ComponentSounds; null on the server. */
	public Object sound;

	private final CoreSearch search = new CoreSearch();

	public void aimAt(TileEntity te, int x, int y, int z) {
		set = true;
		tx = x;
		ty = y;
		tz = z;
		resolve(te);
	}

	/** Recomputes the unit direction from the target, or from block metadata while no target was designated. */
	public void resolve(TileEntity te) {

		if(set) {
			double x = tx - te.xCoord;
			double y = ty - te.yCoord;
			double z = tz - te.zCoord;
			double len = Math.sqrt(x * x + y * y + z * z);
			if(len > 1.0E-4D) {
				dirX = x / len;
				dirY = y / len;
				dirZ = z / len;
				return;
			}
		}

		ForgeDirection dir = ForgeDirection.getOrientation(te.getBlockMetadata());
		dirX = dir.offsetX;
		dirY = dir.offsetY;
		dirZ = dir.offsetZ;
	}

	/**
	 * Searches along the aim for a core. Registers the component with the core when found.
	 * Any block the ray can collide with stops the search, so lasers cannot pass through walls.
	 */
	public TileEntityCore findCore(TileEntity te, int range) {

		resolve(te);
		search.core = null;
		search.originX = te.xCoord;
		search.originY = te.yCoord;
		search.originZ = te.zCoord;
		double hit = DfcRay.march(te.getWorldObj(), te.xCoord, te.yCoord, te.zCoord, dirX, dirY, dirZ, range, search);
		lastDistance = hit < 0 ? range : hit;

		core = search.core;
		search.core = null;
		setBeam(lastDistance, core != null);
		if(core != null) ((IDfcCore) core).dfcState().components.add(te.xCoord, te.yCoord, te.zCoord);
		return core;
	}

	/** Records the beam result that is mirrored to clients for rendering. */
	public void setBeam(double distance, boolean hitCore) {
		lastDistance = distance;
		beamLength = (float) distance;
		beamHitCore = hitCore;
	}

	public void writeToNBT(NBTTagCompound nbt) {
		nbt.setBoolean("aimSet", set);
		nbt.setInteger("aimX", tx);
		nbt.setInteger("aimY", ty);
		nbt.setInteger("aimZ", tz);
	}

	public void readFromNBT(NBTTagCompound nbt) {
		set = nbt.getBoolean("aimSet");
		tx = nbt.getInteger("aimX");
		ty = nbt.getInteger("aimY");
		tz = nbt.getInteger("aimZ");
	}

	public void serialize(ByteBuf buf) {
		buf.writeBoolean(set);
		buf.writeInt(tx);
		buf.writeInt(ty);
		buf.writeInt(tz);
		buf.writeBoolean(beamActive);
		buf.writeFloat(beamLength);
		buf.writeBoolean(beamHitCore);
	}

	public void deserialize(ByteBuf buf) {
		set = buf.readBoolean();
		tx = buf.readInt();
		ty = buf.readInt();
		tz = buf.readInt();
		beamActive = buf.readBoolean();
		beamLength = buf.readFloat();
		beamHitCore = buf.readBoolean();
	}

	/** The addon's core search: the first block the ray collides with ends it, and it counts only when it is the core. */
	private static final class CoreSearch implements DfcRay.Visitor {

		TileEntityCore core;
		int originX;
		int originY;
		int originZ;

		@Override
		public boolean visit(World world, int x, int y, int z, DfcRay.Step step) {

			if(x == originX && y == originY && z == originZ) return false;

			Block block = world.getBlock(x, y, z);
			MovingObjectPosition result = DfcRay.collide(world, x, y, z, block, step);
			if(result == null) return false;

			TileEntity te = world.getTileEntity(x, y, z);

			if(te instanceof TileEntityCore) {
				core = (TileEntityCore) te;
				step.stopAt(x + 0.5D, y + 0.5D, z + 0.5D);
			} else {
				step.stopAt(result.hitVec.xCoord, result.hitVec.yCoord, result.hitVec.zCoord);
			}

			return true;
		}
	}
}
