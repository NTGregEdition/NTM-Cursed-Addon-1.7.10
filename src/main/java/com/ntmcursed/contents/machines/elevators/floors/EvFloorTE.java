package com.ntmcursed.contents.machines.elevators.floors;

import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.elevators.EvPulleyTE;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.init.Wave3ElevatorRegistrar;
import com.ntmcursed.llib.technical.FiaLatch;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EvFloorTE extends TileEntity implements LeafiaPacketReceiver, IGUIProvider {
	public int floor = 1;
	public FiaLatch<Float> open = new FiaLatch<Float>(0.0F);
	public Block paintBlock = null;
	public int paintMeta = 0;

	public static final byte idFloor = 0;
	public static final byte idOpen = 2;

	private AxisAlignedBB renderAABB;
	public EvPulleyTE pulley;

	private LeafiaPacket writePaint(LeafiaPacket packet) {
		if (paintBlock != null) {
			Object reg = Block.blockRegistry.getNameForObject(paintBlock);
			if (reg != null) {
				packet.__write(25, reg.toString()).__write(26, paintMeta);
			}
		}
		return packet;
	}

	public void syncPaint() {
		writePaint(LeafiaPacket._start(this)).__sendToAffectedClients();
	}

	public void openGui(EntityPlayer player) {
		player.openGui(CursedAddon.instance, Wave3ElevatorRegistrar.guiIdFloor, worldObj, xCoord, yCoord, zCoord);
	}

	@Override
	public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return new EvFloorGUI(this);
	}

	@Override
	public String getPacketIdentifier() {
		return "EV_FLOOR";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void onReceivePacketLocal(byte key, Object value) {
		switch (key) {
			case idFloor:
				floor = (Integer) value;
				break;
			case idOpen:
				open.set((Float) value).update();
				break;
			case 25:
				paintBlock = Block.getBlockFromName((String) value);
				break;
			case 26:
				paintMeta = (Integer) value;
				markDirty();
				if (worldObj != null) {
					worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
					worldObj.markBlockRangeForRenderUpdate(xCoord - 1, yCoord - 1, zCoord - 1, xCoord + 1, yCoord + 1, zCoord + 1);
				}
				break;
			default:
				break;
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (key == 0) {
			floor = (Integer) value;
			markDirty();
			LeafiaPacket._start(this).__write(idFloor, floor).__sendToAffectedClients();
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		writePaint(LeafiaPacket._start(this).__write(idOpen, open.cur)).__sendToClient(plr);
	}

	@Override
	public double affectionRange() {
		return 1024;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		if (renderAABB == null) {
			renderAABB = AxisAlignedBB.getBoundingBox(
					xCoord - 1.0D, yCoord, zCoord - 1.0D,
					xCoord + 2.0D, yCoord + 3.0D, zCoord + 2.0D
			);
		}
		return renderAABB;
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) return;
		if (open.needsUpdate()) {
			LeafiaPacket._start(this).__write(idOpen, open.update()).__sendToAffectedClients();
		}
		if (worldObj.isRemote) {
			if (pulley != null && pulley.isInvalid()) pulley = null;
			if (pulley == null) {
				ForgeDirection back = ForgeDirection.getOrientation(getBlockMetadata() - 10).getOpposite();
				BlockPos centerPos = new BlockPos(xCoord + back.offsetX, yCoord, zCoord + back.offsetZ);
				pulley = EvFloor.getPulley(worldObj, centerPos);
			}
		} else {
			LeafiaPacket._start(this).__write(idFloor, floor).__sendToClients(32);
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		compound.setByte("floor", (byte) floor);
		if (paintBlock != null) {
			Object reg = Block.blockRegistry.getNameForObject(paintBlock);
			if (reg != null) {
				compound.setString("paintBlock", reg.toString());
				compound.setByte("paintMeta", (byte) paintMeta);
			}
		}
		super.writeToNBT(compound);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		this.floor = compound.getByte("floor");
		if (compound.hasKey("paintBlock")) {
			this.paintBlock = Block.getBlockFromName(compound.getString("paintBlock"));
			this.paintMeta = compound.getByte("paintMeta");
		}
	}
}
