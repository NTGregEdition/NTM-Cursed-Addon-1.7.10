package com.ntmcursed.dfc.block;

import java.util.Random;

import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.ntmcursed.CursedAddon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidFinite;
import net.minecraftforge.fluids.Fluid;

/** What a DFC component turns into when it runs out of coolant. */
public class OsmiridiumFluid extends Fluid {

	public OsmiridiumFluid() {
		super("osmiridium");
	}

	@Override
	public String getUnlocalizedName() {
		return "hbmfluid.corecomponent";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon() {
		return OsmiridiumFluidBlock.stillIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getStillIcon() {
		return OsmiridiumFluidBlock.stillIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getFlowingIcon() {
		return OsmiridiumFluidBlock.flowingIcon;
	}

	public static class OsmiridiumFluidBlock extends BlockFluidFinite {

		@SideOnly(Side.CLIENT) public static IIcon stillIcon;
		@SideOnly(Side.CLIENT) public static IIcon flowingIcon;

		private final Random rand = new Random();

		public OsmiridiumFluidBlock(Fluid fluid, Material material) {
			super(fluid, material);
			this.tickRate = 30;
			setTickRandomly(true);
			displacements.put(this, false);
		}

		@Override
		@SideOnly(Side.CLIENT)
		public IIcon getIcon(int side, int meta) {
			return side == 0 || side == 1 ? stillIcon : flowingIcon;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public void registerBlockIcons(IIconRegister register) {
			stillIcon = register.registerIcon(CursedAddon.MODID + ":forgefluid/osmiridium_still");
			flowingIcon = register.registerIcon(CursedAddon.MODID + ":forgefluid/osmiridium_flow");
		}

		@Override
		public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
			return quantaPerBlock - 1;
		}

		@Override
		public boolean canDisplace(IBlockAccess world, int x, int y, int z) {

			Block block = world.getBlock(x, y, z);
			if(block.getMaterial().isLiquid()) return true;

			float scaled = (float) (Math.sqrt(block.getExplosionResistance(null)) * 1.2D);
			if(scaled < 1.0F) return true;
			return rand.nextInt(Math.max(1, (int) scaled)) == 0;
		}

		@Override
		public boolean displaceIfPossible(World world, int x, int y, int z) {
			if(world.getBlock(x, y, z).getMaterial().isLiquid()) return false;
			return canDisplace(world, x, y, z);
		}

		@Override
		public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {

			if(entity instanceof EntityPlayerMP && ((EntityPlayerMP) entity).capabilities.isCreativeMode) return;

			entity.setInWeb();
			entity.setFire(3);
			entity.attackEntityFrom(DamageSource.inFire, 4.0F);

			if(entity instanceof EntityLivingBase)
				ContaminationUtil.contaminate((EntityLivingBase) entity, HazardType.DIGAMMA, ContaminationType.CREATIVE, 1.0F / 200.0F);
		}

		@Override
		public void updateTick(World world, int x, int y, int z, Random random) {
			super.updateTick(world, x, y, z, random);
			if(!world.isRemote && random.nextInt(10) == 0) world.setBlockToAir(x, y, z);
		}
	}
}
