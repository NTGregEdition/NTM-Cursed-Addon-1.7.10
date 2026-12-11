package com.ntmcursed.mixin.bombs;

import com.hbm.blocks.fluid.CoriumFinite;
import com.hbm.blocks.fluid.GenericFiniteFluid;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

@SideOnly(Side.CLIENT)
@Mixin(value = CoriumFinite.class, remap = false)
public class MixinCoriumFiniteClient extends GenericFiniteFluid {
	public MixinCoriumFiniteClient(Fluid fluid, Material material, String still, String flowing) {
		super(fluid, material, still, flowing);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
		super.randomDisplayTick(world, x, y, z, rand);
		if (rand.nextInt(5) == 0) {
			if (rand.nextInt(20) == 0) {
				world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, "liquid.lavapop", 0.2F + rand.nextFloat() * 0.2F, 0.7F + rand.nextFloat() * 0.25F, false);
			}
			int lavaAmt = rand.nextInt(2) + 1;
			for (int i = 0; i < lavaAmt; i++) {
				world.spawnParticle("lava", x + rand.nextFloat(), y + rand.nextFloat(), z + rand.nextFloat(), 0.0D, 0.0D, 0.0D);
			}
			int smokeAmt = rand.nextInt(3);
			for (int i = 0; i < smokeAmt; i++) {
				world.spawnParticle("smoke", x + rand.nextFloat(), y + rand.nextFloat(), z + rand.nextFloat(),
						rand.nextDouble() / 2.0D - 0.25D, rand.nextDouble() / 2.0D - 0.25D, rand.nextDouble() / 2.0D - 0.25D);
			}
			int largeSmokeAmt = rand.nextInt(3);
			for (int i = 0; i < largeSmokeAmt; i++) {
				world.spawnParticle("largesmoke", x + rand.nextFloat(), y + rand.nextFloat(), z + rand.nextFloat(),
						rand.nextDouble() / 2.0D - 0.25D, rand.nextDouble() / 2.0D - 0.25D, rand.nextDouble() / 2.0D - 0.25D);
			}
		}
		if (rand.nextInt(100) == 0) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, "liquid.lava", 0.2F + rand.nextFloat() * 0.2F, 0.7F + rand.nextFloat() * 0.25F, false);
		}
	}
}
