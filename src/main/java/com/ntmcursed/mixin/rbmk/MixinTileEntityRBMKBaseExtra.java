package com.ntmcursed.mixin.rbmk;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.reactors.rbmk.RBMKConstants;
import com.ntmcursed.dev.LeafiaUtil;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket.JumpingRBMKParticle;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket.RBMKJetParticle;
import com.ntmcursed.hooks.rbmk.RBMKServerHooks;
import com.ntmcursed.init.Wave1CRegistrar;
import com.ntmcursed.interfaces.rbmk.IMixinTileEntityRBMKBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;

@Mixin(value = TileEntityRBMKBase.class, remap = false)
public abstract class MixinTileEntityRBMKBaseExtra extends TileEntityLoadedBase implements IMixinTileEntityRBMKBase {

	@Shadow public double heat;
	@Shadow public static HashSet<TileEntityRBMKBase> columns;

	@Shadow public abstract double maxHeat();
	@Shadow public abstract void meltdown();

	@Unique public double leafia$jumpHeight;
	@Unique public boolean leafia$falling;
	@Unique public float leafia$downwardSpeed;
	@Unique public int leafia$damage = 0;
	@Unique public double leafia$lastHeat = 20.0D;

	@Override
	public int leafia$getDamage() {
		return leafia$damage;
	}

	@Override
	public double leafia$jumpHeight() {
		return leafia$jumpHeight;
	}

	@Inject(method = "serialize", at = @At("TAIL"), require = 1, remap = false)
	private void leafia$onSerialize(ByteBuf buf, CallbackInfo ci) {
		buf.writeDouble(leafia$jumpHeight);
	}

	@Inject(method = "deserialize", at = @At("TAIL"), require = 1, remap = false)
	private void leafia$onDeserialize(ByteBuf buf, CallbackInfo ci) {
		leafia$jumpHeight = buf.readDouble();
	}

	@Inject(method = {"writeToNBT", "func_145841_b"}, at = @At("HEAD"), require = 1, remap = false)
	private void leafia$onWriteToNBT(NBTTagCompound nbt, CallbackInfo ci) {
		nbt.setInteger("leafia_damage", leafia$damage);
	}

	@Inject(method = {"readFromNBT", "func_145839_a"}, at = @At("HEAD"), require = 1, remap = false)
	private void leafia$onReadFromNBT(NBTTagCompound nbt, CallbackInfo ci) {
		leafia$damage = nbt.getInteger("leafia_damage");
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At("HEAD"), require = 1, remap = false)
	private void leafia$onUpdate(CallbackInfo ci) {
		if (worldObj != null && !worldObj.isRemote) {
			if (heat > maxHeat() && !RBMKDials.getMeltdownsDisabled(worldObj)) {
				if (heat >= leafia$lastHeat || heat >= 2000.0D) {
					leafia$damage += IMixinTileEntityRBMKBase.dmgIncrement + (int) (Math.max(0.0D, heat - 3000.0D) / 2000.0D);
				}
			} else {
				leafia$damage = Math.max(leafia$damage - 1, 0);
			}
			if (leafia$damage > IMixinTileEntityRBMKBase.maxDamage) {
				meltdown();
			}
			leafia$lastHeat = heat;
			leafia$jump();
		}
	}

	@Unique
	private boolean leafia$checkSurrounding(int x, int y, int z) {
		ForgeDirection[] horizontals = new ForgeDirection[]{
			ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST
		};
		for (int i = 0; i < horizontals.length; i++) {
			ForgeDirection facing = horizontals[i];
			int nx = x + facing.offsetX;
			int nz = z + facing.offsetZ;
			Block neighbor = worldObj.getBlock(nx, y, nz);
			if (!LeafiaUtil.isSolidVisibleCube(worldObj, nx, y, nz) && !(neighbor instanceof com.hbm.blocks.machine.rbmk.RBMKBase)) {
				return false;
			}
		}
		return true;
	}

	@Unique
	private void leafia$jump() {
		if (leafia$damage <= 0 && !leafia$falling && leafia$jumpHeight <= 0.0D) {
			return;
		}

		// Do not jump if exposed sides would reveal Z-fighting of jumping columns
		int topY = yCoord;
		Block baseBlock = worldObj.getBlock(xCoord, yCoord, zCoord);
		while (worldObj.getBlock(xCoord, topY + 1, zCoord) == baseBlock) {
			topY++;
		}
		if (!leafia$checkSurrounding(xCoord, yCoord, zCoord)
			|| !leafia$checkSurrounding(xCoord, yCoord + 1, zCoord)
			|| !leafia$checkSurrounding(xCoord, topY, zCoord)) {
			return;
		}

		if (!leafia$falling) {
			if (leafia$damage > 0) {
				int rand = worldObj.rand.nextInt(Math.max(1, (IMixinTileEntityRBMKBase.maxDamage - leafia$damage) / 3 + 5));
				if (this.leafia$jumpHeight > 0.0D || rand == 0) {
					if (this.leafia$jumpHeight == 0.0D) {
						RBMKJetParticle particle = new RBMKJetParticle(20 + worldObj.rand.nextInt(10));
						particle.emit(
							Vec3.createVectorHelper(
								xCoord + 0.5D,
								yCoord + RBMKDials.getColumnHeight(worldObj) - 1,
								zCoord + 0.5D
							),
							Vec3.createVectorHelper(0.0D, 1.0D, 0.0D),
							worldObj.provider.dimensionId,
							1000.0D
						);
						new JumpingRBMKParticle(new BlockPos(xCoord, yCoord, zCoord)).emitServer(worldObj);
					}
					int dmg = (int) (Math.pow(leafia$damage / (double) IMixinTileEntityRBMKBase.maxDamage, 0.5D) * 100.0D);
					double change = dmg * 0.0005D;
					double heightLimit = dmg * 0.005D;

					this.leafia$jumpHeight = this.leafia$jumpHeight + change;

					if (this.leafia$jumpHeight > heightLimit) {
						this.leafia$jumpHeight = heightLimit;
						this.leafia$falling = true;
					}
				}
			} else {
				this.leafia$falling = true;
			}
		} else {
			if (this.leafia$jumpHeight > 0.0D) {
				this.leafia$downwardSpeed = this.leafia$downwardSpeed + RBMKConstants.gravity * 0.05F;
				this.leafia$jumpHeight = Math.max(this.leafia$jumpHeight - this.leafia$downwardSpeed, 0.0D);
			} else {
				this.leafia$jumpHeight = 0.0D;
				this.leafia$downwardSpeed = 0.0F;
				this.leafia$falling = false;
				worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 4.0D, zCoord + 0.5D, "hbm:block.metalImpact", 2.0F, 1.0F);
			}
		}
	}

	@Inject(
		method = "meltdown",
		at = @At(
			value = "FIELD",
			target = "Lcom/hbm/blocks/machine/rbmk/RBMKBase;dropLids:Z",
			opcode = Opcodes.PUTSTATIC,
			ordinal = 1,
			remap = false
		),
		require = 1,
		remap = false
	)
	private void leafia$onMeltdown(CallbackInfo ci) {
		RBMKServerHooks.onRBMKMeltdown(worldObj, (TileEntityRBMKBase) (Object) this, columns, Wave1CRegistrar.pribris_smoke);
	}
}
