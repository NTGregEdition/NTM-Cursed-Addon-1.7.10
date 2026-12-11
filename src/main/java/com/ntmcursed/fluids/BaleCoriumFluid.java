package com.ntmcursed.fluids;

import com.hbm.blocks.fluid.CoriumFinite;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import java.util.Random;

public class BaleCoriumFluid extends Fluid {
	public BaleCoriumFluid(String name) {
		super(name);
	}

	@Override
	public String getUnlocalizedName() {
		return "hbmfluid.balecorium";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon() {
		return BaleCoriumFluidBlock.stillIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getStillIcon() {
		return BaleCoriumFluidBlock.stillIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getFlowingIcon() {
		return BaleCoriumFluidBlock.flowingIcon;
	}

	public static class BaleCoriumFluidBlock extends CoriumFinite {
		@SideOnly(Side.CLIENT) public static IIcon stillIcon;
		@SideOnly(Side.CLIENT) public static IIcon flowingIcon;

		private final Random rand = new Random();

		public BaleCoriumFluidBlock(Fluid fluid, Material material) {
			super(fluid, material);
			this.tickRate = 20;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public IIcon getIcon(int side, int meta) {
			return side == 0 || side == 1 ? stillIcon : flowingIcon;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public void registerBlockIcons(IIconRegister register) {
			stillIcon = register.registerIcon(CursedAddon.MODID + ":forgefluid/corium_bale_still");
			flowingIcon = register.registerIcon(CursedAddon.MODID + ":forgefluid/corium_bale_flow");
		}

		@Override
		public boolean canDisplace(IBlockAccess world, int x, int y, int z) {
			if (rand.nextInt(3) == 0)
				return false;
			Block block = world.getBlock(x, y, z);
			if (block.getMaterial().isLiquid()) return true;
			float scaled = (float) Math.pow(block.getExplosionResistance(null), 0.35D);
			if (scaled < 1.0F) return true;
			return rand.nextInt(Math.max(1, (int) scaled)) == 0;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
			if (rand.nextInt(5) == 0) {
				if (rand.nextInt(20) == 0)
					world.playSound(x + 0.5, y + 0.5, z + 0.5, "liquid.lavapop", 0.2F + rand.nextFloat() * 0.2F, 0.7F + rand.nextFloat() * 0.25F, false);
				int amt = rand.nextInt(2) + 1;
				for (int i = 0; i < amt; i++)
					world.spawnParticle("lava", x + rand.nextFloat(), y + rand.nextFloat(), z + rand.nextFloat(), 0, 0, 0);
				int smoke = rand.nextInt(3);
				for (int i = 0; i < smoke; i++)
					world.spawnParticle("smoke", x + rand.nextFloat(), y + rand.nextFloat(), z + rand.nextFloat(),
						rand.nextDouble() / 2 - 0.25, rand.nextDouble() / 2 - 0.25, rand.nextDouble() / 2 - 0.25);
				int large = rand.nextInt(3);
				for (int i = 0; i < large; i++)
					world.spawnParticle("largesmoke", x + rand.nextFloat(), y + rand.nextFloat(), z + rand.nextFloat(),
						rand.nextDouble() / 2 - 0.25, rand.nextDouble() / 2 - 0.25, rand.nextDouble() / 2 - 0.25);
			}
			if (rand.nextInt(100) == 0)
				world.playSound(x + 0.5, y + 0.5, z + 0.5, "liquid.lava", 0.2F + rand.nextFloat() * 0.2F, 0.7F + rand.nextFloat() * 0.25F, false);
		}
	}
}
