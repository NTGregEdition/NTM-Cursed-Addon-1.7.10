package com.ntmcursed.fluids;

import com.hbm.blocks.ModBlocks;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidFinite;
import net.minecraftforge.fluids.Fluid;

import java.util.Random;

public class ConcreteFluid extends Fluid {
	public ConcreteFluid(String name) {
		super(name);
	}

	@Override
	public String getUnlocalizedName() {
		return "hbmfluid.concrete";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon() {
		return ConcreteFluidBlock.stillIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getStillIcon() {
		return ConcreteFluidBlock.stillIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getFlowingIcon() {
		return ConcreteFluidBlock.flowingIcon;
	}

	public static class ConcreteFluidBlock extends BlockFluidFinite {
		@SideOnly(Side.CLIENT) public static IIcon stillIcon;
		@SideOnly(Side.CLIENT) public static IIcon flowingIcon;

		public ConcreteFluidBlock(Fluid fluid, Material material) {
			super(fluid, material);
			this.tickRate = 40;
			this.setTickRandomly(true);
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
			stillIcon = register.registerIcon(CursedAddon.MODID + ":forgefluid/concrete_static");
			flowingIcon = register.registerIcon(CursedAddon.MODID + ":forgefluid/concrete_flow");
		}

		@Override
		public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
			return quantaPerBlock - 1;
		}

		@Override
		public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
			if (entity instanceof EntityPlayerMP && ((EntityPlayerMP) entity).theItemInWorldManager.isCreative())
				return;
			entity.setInWeb();
			if (entity instanceof EntityLivingBase) {
				int eyeX = MathHelper.floor_double(entity.posX);
				int eyeY = MathHelper.floor_double(entity.posY + entity.getEyeHeight());
				int eyeZ = MathHelper.floor_double(entity.posZ);
				if (eyeX == x && eyeY == y && eyeZ == z)
					entity.attackEntityFrom(DamageSource.inWall, 1.0F);
			}
		}

		@Override
		public void updateTick(World world, int x, int y, int z, Random random) {
			super.updateTick(world, x, y, z, random);
			if (!world.isRemote && random.nextInt(10) == 0)
				world.setBlock(x, y, z, ModBlocks.concrete_smooth);
		}
	}
}
