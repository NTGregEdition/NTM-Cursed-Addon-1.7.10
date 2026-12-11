package com.ntmcursed.fluids;

import com.ntmcursed.CursedAddon;
import com.ntmcursed.dfc.CursedDamage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

public class LOXFluid extends Fluid {
	public LOXFluid(String name) {
		super(name);
	}

	@Override
	public String getUnlocalizedName() {
		return "hbmfluid.oxygen";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon() {
		return LOXFluidBlock.stillIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getStillIcon() {
		return LOXFluidBlock.stillIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getFlowingIcon() {
		return LOXFluidBlock.flowingIcon;
	}

	public static class LOXFluidBlock extends BlockFluidClassic {
		@SideOnly(Side.CLIENT) public static IIcon stillIcon;
		@SideOnly(Side.CLIENT) public static IIcon flowingIcon;

		public LOXFluidBlock(Fluid fluid, Material material) {
			super(fluid, material);
			this.setCreativeTab(null);
			this.displacements.put(this, false);
		}

		@Override
		@SideOnly(Side.CLIENT)
		public IIcon getIcon(int side, int meta) {
			return side == 0 || side == 1 ? stillIcon : flowingIcon;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public void registerBlockIcons(IIconRegister register) {
			stillIcon = register.registerIcon(CursedAddon.MODID + ":forgefluid/lox_still");
			flowingIcon = register.registerIcon(CursedAddon.MODID + ":forgefluid/lox_flow");
		}

		@Override
		public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
			if (entity instanceof EntityLivingBase) {
				entity.attackEntityFrom(CursedDamage.CRYO, 1.0F);
			}
		}

		@Override
		public int tickRate(World world) {
			return 30;
		}
	}
}
