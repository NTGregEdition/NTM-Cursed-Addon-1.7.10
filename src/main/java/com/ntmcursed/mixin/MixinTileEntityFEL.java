package com.ntmcursed.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.items.machine.ItemFELCrystal.EnumWavelengths;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityFEL;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.DfcCoreState;
import com.ntmcursed.dfc.IDfcCore;
import com.ntmcursed.net.FxSender;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * A free electron laser beam that ends in a DFC core is absorbed by it: it feeds the core SPK and heats it, the harder wavelengths also
 * radiate. Port of the addon's FEL mixin, which hooks the spot where the beam looks up the resistance of the block it ended on.
 */
@Mixin(value = TileEntityFEL.class, remap = false)
public abstract class MixinTileEntityFEL extends TileEntityMachineBase {

	/** The addon cuts the heat of every wavelength down to this share. */
	private static final double HEAT_SCALE = 0.4D;
	private static final double DIGAMMA_RANGE = 64.0D;

	@Shadow public EnumWavelengths mode;
	@Shadow public int distance;

	protected MixinTileEntityFEL(int slotCount) {
		super(slotCount);
	}

	// NTM's beam has just stored how far it got when it asks for the resistance of that block. The call is named differently in a development environment and in a built game, only one of the two matches.
	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getExplosionResistance(Lnet/minecraft/entity/Entity;)F", remap = false), cancellable = true, remap = false, require = 0)
	private void dfc$absorbBeam(CallbackInfo ci) {
		if(dfc$absorb()) ci.cancel();
	}

	@Inject(method = {"updateEntity", "func_145845_h"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;func_149638_a(Lnet/minecraft/entity/Entity;)F", remap = false), cancellable = true, remap = false, require = 0)
	private void dfc$absorbBeamObf(CallbackInfo ci) {
		if(dfc$absorb()) ci.cancel();
	}

	/** @return true when the beam ended in a core, which then ends this tick like the original would after its own network sync */
	@Unique
	private boolean dfc$absorb() {

		if(CursedConfig.disableAddonDFC) return false;

		ForgeDirection dir = ForgeDirection.getOrientation(getBlockMetadata() - BlockDummyable.offset);
		int x = xCoord + dir.offsetX * distance;
		int y = yCoord + 1;
		int z = zCoord + dir.offsetZ * distance;

		if(worldObj.getBlock(x, y, z) != ModBlocks.dfc_core) return false;

		TileEntity te = worldObj.getTileEntity(x, y, z);
		if(te instanceof TileEntityCore) {

			DfcCoreState state = ((IDfcCore) te).dfcState();
			// The addon computes the energy of the beam with CE's wavelength steps
			double power = TileEntityFEL.powerReq * (mode.ordinal() == 0 ? 0.0D : Math.pow(4.0D, mode.ordinal())) / 5000.0D;
			state.incomingSpk += power;

			double cx = x + 0.5D;
			double cy = y + 0.5D;
			double cz = z + 0.5D;

			// No switch on the enum here: it would make the compiler add a helper class inside the mixin package, which cannot be loaded
			if(mode == EnumWavelengths.IR) {
				state.temperature += 15.0D * HEAT_SCALE;
			} else if(mode == EnumWavelengths.VISIBLE) {
				state.temperature += 7.0D * HEAT_SCALE;
			} else if(mode == EnumWavelengths.UV) {
				state.temperature += 8.5D * HEAT_SCALE;
			} else if(mode == EnumWavelengths.GAMMA) {
				state.temperature += 32.5D * HEAT_SCALE;
				FxSender.blast(worldObj, cx, cy, cz, 0x66FF33, 5, 200.0D);
				// Capped like the addon's call: no more than 5 per beam tick and never above 50 in the chunk
				float current = ChunkRadiationManager.proxy.getRadiation(worldObj, x, y, z);
				float add = Math.min(5.0F, Math.max(50.0F - current, 0.0F));
				if(add > 0.0F) ChunkRadiationManager.proxy.incrementRad(worldObj, x, y, z, add);
			} else if(mode == EnumWavelengths.DRX) {
				state.temperature += 75.5D * HEAT_SCALE;
				FxSender.blast(worldObj, cx, cy, cz, 0xFF3333, 10, 200.0D);
				dfc$radiateDigamma(cx, cy, cz, 15.0F);
			}
		}

		networkPackNT(250);
		return true;
	}

	/** What NTM CE's ContaminationUtil.radiate does with only the digamma part set: living things in range take digamma that falls off with the cube of the distance. */
	@Unique
	@SuppressWarnings("unchecked")
	private void dfc$radiateDigamma(double x, double y, double z, float dig3d) {

		List<Entity> entities = worldObj.getEntitiesWithinAABB(Entity.class, AxisAlignedBB.getBoundingBox(x - DIGAMMA_RANGE, y - DIGAMMA_RANGE, z - DIGAMMA_RANGE, x + DIGAMMA_RANGE, y + DIGAMMA_RANGE, z + DIGAMMA_RANGE));

		for(Entity e : entities) {

			if(!(e instanceof EntityLivingBase)) continue;

			double dx = e.posX - x;
			double dy = e.posY + e.getEyeHeight() - y;
			double dz = e.posZ - z;
			double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
			if(len > DIGAMMA_RANGE) continue;

			double dmgLen = Math.max(len, DIGAMMA_RANGE * 0.05D);
			ContaminationUtil.contaminate((EntityLivingBase) e, HazardType.DIGAMMA, ContaminationType.DIGAMMA, (float) (dig3d / (dmgLen * dmgLen * dmgLen)));
		}
	}
}
