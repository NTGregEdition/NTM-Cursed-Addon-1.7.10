package com.ntmcursed.contents.machines.reactors.rbmk.debris;

import com.ntmcursed.dev.container_utility.LeafiaPacket;
import com.ntmcursed.dev.container_utility.LeafiaPacketReceiver;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class RBMKDebrisSmokeTE extends TileEntity implements LeafiaPacketReceiver {

	float scale = 0.0F;
	int timer = 0;
	boolean firstTick = true;

	public void setScale(float scale) {
		this.scale = scale;
		if (worldObj != null) {
			LeafiaPacket._start(this).__write(0, this.scale).__sendToClients(4096);
		} else {
			LeafiaPassiveServer.queueFunction(new Runnable() {
				@Override
				public void run() {
					if (!isInvalid() && worldObj != null) {
						LeafiaPacket._start(RBMKDebrisSmokeTE.this).__write(0, RBMKDebrisSmokeTE.this.scale).__sendToClients(4096);
					}
				}
			});
		}
	}

	@SideOnly(Side.CLIENT)
	void addSmoke() {
		double t = Math.pow(scale, 0.5D);
		if (timer++ > t) {
			timer = 0;
			ParticleRBMKSmoke smoke = new ParticleRBMKSmoke(worldObj, xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D);
			smoke.setBaseScale(scale);
			smoke.setMaxScale(scale * 3.0F);
			double sc = Math.pow(scale, 0.75D);
			smoke.setLife((int) (100.0D * sc) + worldObj.rand.nextInt(Math.max(1, (int) (50.0D * sc))) + 1);
			smoke.setLift(0.65F);
			Minecraft.getMinecraft().effectRenderer.addEffect(smoke);
		}
	}

	@Override
	public void updateEntity() {
		if (worldObj == null) {
			return;
		}
		if (worldObj.isRemote) {
			if (firstTick) {
				firstTick = false;
				LeafiaPacket._start(this).__write(0, true).__sendToServer();
			}
			if (scale > 0.0F) {
				addSmoke();
			}
		} else {
			LeafiaPacket._start(this).__write(0, scale).__sendToClients(4096);
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		setScale(compound.getFloat("scale"));
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setFloat("scale", scale);
	}

	@Override
	public String getPacketIdentifier() {
		return "PRIBRIS_SMOKE";
	}

	@Override
	public void onReceivePacketLocal(byte key, Object value) {
		if (key == 0 && value instanceof Float) {
			scale = ((Float) value).floatValue();
		}
	}

	@Override
	public void onReceivePacketServer(byte key, Object value, EntityPlayer plr) {
		if (key == 0) {
			LeafiaPacket._start(this).__write(0, scale).__sendToClient(plr);
		}
	}

	@Override
	public void onPlayerValidate(EntityPlayer plr) {
	}

	@Override
	public double affectionRange() {
		return 0.0D;
	}
}
