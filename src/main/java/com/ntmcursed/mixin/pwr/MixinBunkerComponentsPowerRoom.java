package com.ntmcursed.mixin.pwr;

import com.hbm.world.gen.component.BunkerComponents.PowerRoom;
import com.hbm.world.gen.component.Component;
import com.ntmcursed.hooks.pwr.PWRHooks;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PowerRoom.class, remap = false)
public abstract class MixinBunkerComponentsPowerRoom extends Component {
	@Redirect(
		method = {"addComponentParts", "func_74875_a"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/world/gen/component/BunkerComponents$PowerRoom;placeBlockAtCurrentPosition(Lnet/minecraft/world/World;Lnet/minecraft/block/Block;IIIILnet/minecraft/world/gen/structure/StructureBoundingBox;)V",
			remap = false
		),
		remap = false,
		require = 0
	)
	private void ntmcursed$replacePowerRoomBlockDev(PowerRoom instance, World world, Block block, int meta, int x, int y, int z, StructureBoundingBox box) {
		this.placeBlockAtCurrentPosition(world, PWRHooks.replaceBunkerBlock(block), meta, x, y, z, box);
	}

	@Redirect(
		method = {"addComponentParts", "func_74875_a"},
		at = @At(
			value = "INVOKE",
			target = "Lcom/hbm/world/gen/component/BunkerComponents$PowerRoom;func_151550_a(Lnet/minecraft/world/World;Lnet/minecraft/block/Block;IIIILnet/minecraft/world/gen/structure/StructureBoundingBox;)V",
			remap = false
		),
		remap = false,
		require = 0
	)
	private void ntmcursed$replacePowerRoomBlockSrg(PowerRoom instance, World world, Block block, int meta, int x, int y, int z, StructureBoundingBox box) {
		this.placeBlockAtCurrentPosition(world, PWRHooks.replaceBunkerBlock(block), meta, x, y, z, box);
	}
}
