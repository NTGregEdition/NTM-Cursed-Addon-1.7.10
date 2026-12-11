package com.ntmcursed.mixin.bombs;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.bomb.Balefire;
import com.hbm.blocks.fluid.CoriumFinite;
import com.hbm.blocks.gas.BlockGasMeltdown;
import com.hbm.blocks.gas.BlockGasRadon;
import com.hbm.blocks.gas.BlockGasRadonDense;
import com.hbm.blocks.gas.BlockGasRadonTomb;
import com.hbm.blocks.generic.BlockFallout;
import com.hbm.blocks.machine.rbmk.RBMKDebris;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.ntmcursed.contents.bomb.balefire.AshBalefire;
import com.ntmcursed.contents.bomb.balefire.BaleoniteBlock;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreckEntity;
import com.ntmcursed.init.Wave2BombsRegistrar.LegacyBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(value = ExplosionNukeGeneric.class, remap = false)
public class MixinExplosionNukeGeneric {
	@Shadow
	@Final
	private static Random random;

	@Inject(
			method = "solinium",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getMaterial()Lnet/minecraft/block/material/Material;", shift = At.Shift.AFTER, remap = false),
			cancellable = true,
			require = 0
	)
	private static void leafia$onSoliniumDev(World world, int x, int y, int z, CallbackInfo ci) {
		leafia$handleSolinium(world, x, y, z, ci);
	}

	@Inject(
			method = "solinium",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;func_149688_o()Lnet/minecraft/block/material/Material;", shift = At.Shift.AFTER, remap = false),
			cancellable = true,
			require = 0
	)
	private static void leafia$onSoliniumSrg(World world, int x, int y, int z, CallbackInfo ci) {
		leafia$handleSolinium(world, x, y, z, ci);
	}

	@Unique
	private static void leafia$handleSolinium(World world, int x, int y, int z, CallbackInfo ci) {
		Block b = world.getBlock(x, y, z);
		if (b == LegacyBlocks.waste_dirt || b == LegacyBlocks.scorched_earth) {
			if (random.nextInt(5) < 2) {
				world.setBlock(x, y, z, Blocks.dirt, 1, 3);
			} else {
				world.setBlock(x, y, z, Blocks.dirt, 0, 3);
			}
			ci.cancel();
			return;
		}
		if (b == LegacyBlocks.waste_gravel) {
			world.setBlock(x, y, z, Blocks.gravel);
			ci.cancel();
			return;
		}
		if (b == LegacyBlocks.waste_ice) {
			world.setBlock(x, y, z, Blocks.ice);
			ci.cancel();
			return;
		}
		if (b == LegacyBlocks.waste_sand) {
			world.setBlock(x, y, z, Blocks.sand, 0, 3);
			ci.cancel();
			return;
		}
		if (b == LegacyBlocks.waste_sandstone || b == LegacyBlocks.waste_red_sandstone) {
			world.setBlock(x, y, z, Blocks.sandstone);
			ci.cancel();
			return;
		}
		if (b == LegacyBlocks.waste_sand_red) {
			world.setBlock(x, y, z, Blocks.sand, 1, 3);
			ci.cancel();
			return;
		}
		if (b == LegacyBlocks.waste_snow) {
			world.setBlock(x, y, z, Blocks.snow_layer);
			ci.cancel();
			return;
		}
		if (b == LegacyBlocks.waste_snow_block) {
			world.setBlock(x, y, z, Blocks.snow);
			ci.cancel();
			return;
		}
		if (b == LegacyBlocks.waste_terracotta) {
			world.setBlock(x, y, z, Blocks.hardened_clay);
			ci.cancel();
			return;
		}
		if (b instanceof CoriumFinite || b == ModBlocks.block_corium || b == ModBlocks.block_corium_cobble || b == ModBlocks.sellafield) {
			world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
			ci.cancel();
			return;
		}
		if (b instanceof BlockGasRadon || b instanceof BlockGasRadonDense || b instanceof BlockGasRadonTomb || b instanceof BlockGasMeltdown) {
			world.setBlockToAir(x, y, z);
			ci.cancel();
			return;
		}
		if (b != ModBlocks.pribris && b != ModBlocks.pribris_digamma && b instanceof RBMKDebris) {
			world.setBlock(x, y, z, ModBlocks.pribris);
			ci.cancel();
			return;
		}
		if (b instanceof PWRMeshedWreck) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof PWRMeshedWreckEntity) {
				((PWRMeshedWreckEntity) te).scorch = 0;
				te.markDirty();
			}
		}
		if (b instanceof BlockFallout || b instanceof AshBalefire) {
			world.setBlockToAir(x, y, z);
		} else if (b instanceof Balefire) {
			world.setBlock(x, y, z, Blocks.fire);
		} else if (b instanceof BaleoniteBlock) {
			world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
		}
	}
}
