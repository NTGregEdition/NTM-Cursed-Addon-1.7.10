package com.ntmcursed.contents.machines.elevators.weight;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.contents.machines.elevators.EvShaftNeo;
import com.ntmcursed.dev.math.FiaMatrix;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EvWeightEntity extends Entity {
	public static final int PULLEY_X = 10;
	public static final int PULLEY_Y = 11;
	public static final int PULLEY_Z = 12;

	public EvPulleyTE pulley = null;

	public EvWeightEntity(World worldIn) {
		super(worldIn);
		this.setSize(0.6F, 1.8F);
	}

	@Override
	protected void entityInit() {
		this.dataWatcher.addObject(PULLEY_X, 0);
		this.dataWatcher.addObject(PULLEY_Y, -1);
		this.dataWatcher.addObject(PULLEY_Z, 0);
	}

	public void findPulley(BlockPos basePos) {
		if (worldObj.isRemote) {
			int py = this.dataWatcher.getWatchableObjectInt(PULLEY_Y);
			if (py >= 0) {
				TileEntity synced = worldObj.getTileEntity(
						this.dataWatcher.getWatchableObjectInt(PULLEY_X),
						py,
						this.dataWatcher.getWatchableObjectInt(PULLEY_Z)
				);
				if (synced instanceof EvPulleyTE) {
					pulley = (EvPulleyTE) synced;
					return;
				}
			}
		}
		for (int i = MathHelper.floor_double(posY); i < 255; i++) {
			TileEntity te = worldObj.getTileEntity(basePos.getX(), i, basePos.getZ());
			if (te instanceof EvPulleyTE) {
				pulley = (EvPulleyTE) te;
				if (!worldObj.isRemote) {
					this.dataWatcher.updateObject(PULLEY_X, te.xCoord);
					this.dataWatcher.updateObject(PULLEY_Y, te.yCoord);
					this.dataWatcher.updateObject(PULLEY_Z, te.zCoord);
				}
				break;
			}
		}
	}

	public void setPos(Vec3 pos) {
		setPosition(pos.xCoord, pos.yCoord, pos.zCoord);
	}

	public void kms() {
		if (!isEntityAlive()) return;
		if (worldObj.isRemote) return;
		entityDropItem(new ItemStack(Wave3ElevatorRegistrar.weight_spawn), 0.0F);
		setDead();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean isInRangeToRender3d(double camX, double camY, double camZ) {
		double dx = this.posX - camX;
		double dy = this.posY - camY;
		double dz = this.posZ - camZ;
		return dx * dx + dy * dy + dz * dz < 128.0D * 128.0D;
	}

	@Override
	public void onEntityUpdate() {
		super.onEntityUpdate();
		int bx = MathHelper.floor_double(posX);
		int by = MathHelper.floor_double(posY);
		int bz = MathHelper.floor_double(posZ);
		if (!(worldObj.getBlock(bx, by, bz) instanceof EvShaftNeo)) {
			kms();
			return;
		}
		Vec3 pos = Vec3.createVectorHelper(posX, posY, posZ);
		FiaMatrix mat = new FiaMatrix(pos).rotateY(-rotationYaw);
		Vec3 bpVec = mat.translate(-1.5D, 0.0D, 0.0D).position;
		BlockPos bp = new BlockPos(bpVec.xCoord, bpVec.yCoord, bpVec.zCoord);
		if (pulley != null && pulley.isInvalid()) pulley = null;
		if (pulley == null) {
			findPulley(bp);
			if (pulley == null) {
				motionY -= 9.8D / 400.0D;
			}
		}
		moveEntity(motionX, motionY, motionZ);
		if (pulley == null) {
			if (this.onGround) {
				kms();
			}
		} else {
			ForgeDirection dir = ForgeDirection.getOrientation(pulley.getBlockMetadata() - 10).getOpposite();
			float angle = horizontalAngle(dir);
			FiaMatrix mat2 = new FiaMatrix(Vec3.createVectorHelper(pulley.xCoord + 0.5D, posY, pulley.zCoord + 0.5D)).rotateY(-angle);
			setPos(mat2.translate(1.40625D, 0.0D, 0.0D).position);
			rotationYaw = angle;
			if (pulley.setupDistWeight < 0) {
				pulley.setupDistWeight = pulley.yCoord - posY;
			}
			pulley.counterweight = this;
		}
	}

	public static float horizontalAngle(ForgeDirection dir) {
		switch (dir) {
			case WEST:
				return 90.0F;
			case NORTH:
				return 180.0F;
			case EAST:
				return 270.0F;
			case SOUTH:
			default:
				return 0.0F;
		}
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound) {
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound) {
	}
}
