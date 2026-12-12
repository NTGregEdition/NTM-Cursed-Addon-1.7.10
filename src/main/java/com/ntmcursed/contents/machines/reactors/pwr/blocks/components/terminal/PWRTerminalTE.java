package com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.pwr.PWRData;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRAssignableEntity;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.init.Wave2PwrCoreRegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.world.World;

public class PWRTerminalTE extends PWRAssignableEntity implements LeafiaPacketReceiver, IGUIProvider, IFluidStandardReceiverMK2, IFluidStandardSenderMK2 {
	public PWRData getLinkedCoreDiagnosis() {
		PWRData data = getCoreByCorePos();
		if (data == null && worldObj != null) {
			Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
			if (block instanceof PWRComponentBlock) {
				BlockPos pos = new BlockPos(xCoord, yCoord, zCoord);
				((PWRComponentBlock) block).beginDiagnosis(worldObj, pos, pos);
				data = getCoreByCorePos();
			}
		}
		return data;
	}

	@Override
	public void onDiagnosis() {
		LeafiaPacket._start(this).__write(0, corePos).__sendToAffectedClients();
	}

	@Override
	public void validate() {
		super.validate();
		if (worldObj != null && worldObj.isRemote) {
			LeafiaPacket._validate(this);
		}
	}

	@Override
	public String getPacketIdentifier() {
		return "PWR_TERMINAL";
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		super.onReceivePacketLocal(key, value);
		if (key == 0) {
			corePos = (BlockPos) value;
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
		addDataToPacket(LeafiaPacket._start(this).__write(0, corePos)).__sendToClient(plr);
	}

	@Override
	public boolean canAssignCore() {
		return false;
	}

	@Override
	public Container provideContainer(int i, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		PWRData core = getLinkedCoreDiagnosis();
		if (core != null && Wave2PwrCoreRegistrar.uiBridge != null) {
			return Wave2PwrCoreRegistrar.uiBridge.provideTerminalContainer(entityPlayer.inventory, this, core);
		}
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Object provideGUI(int i, EntityPlayer entityPlayer, World world, int x, int y, int z) {
		com.ntmcursed.passive.LeafiaPassiveLocal.onTick(world);
		PWRData core = getLinkedCoreDiagnosis();
		if (core != null && Wave2PwrCoreRegistrar.uiBridge != null) {
			return Wave2PwrCoreRegistrar.uiBridge.provideTerminalGui(entityPlayer.inventory, this, core);
		}
		return null;
	}

	@Override
	public FluidTank[] getReceivingTanks() {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return new FluidTank[]{
				core.tanks[0],
				core.tanks[3]
			};
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public FluidTank[] getSendingTanks() {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return new FluidTank[]{
				core.tanks[1],
				core.tanks[4]
			};
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public FluidTank[] getAllTanks() {
		PWRData core = getCoreByCorePos();
		if (core != null) {
			return core.tanks;
		}
		return FluidTank.EMPTY_ARRAY;
	}

	@Override
	public void updateEntity() {
		super.updateEntity();
		if (worldObj != null && !worldObj.isRemote) {
			updateFluidConnections(getCoreByCorePos());
		}
	}
}
