package com.ntmcursed.contents.bomb.digamma;

import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.hbm.render.icon.TextureAtlasSpriteMutatable;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockMeta;
import com.ntmcursed.llib.math.LeafiaColor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class DigammititeBlock extends AddonBlockMeta {
	public static final int LEVELS = 6;
	public static final int TEXTURE_VARIANTS = 4;
	public static final float rad = 5.0F;
	public static final int[][] colors;

	@SideOnly(Side.CLIENT)
	protected IIcon[][] variantIcons;

	private static LeafiaColor transformColor(LeafiaColor col) {
		return new LeafiaColor(col.green, col.blue, col.blue);
	}

	static {
		int[][] sellafieldColors = new int[][]{
				{0x4C7939, 0x41463F},
				{0x418223, 0x3E443B},
				{0x338C0E, 0x3B5431},
				{0x1C9E00, 0x394733},
				{0x02B200, 0x37492F},
				{0x00D300, 0x324C26}
		};
		for (int i = 0; i < sellafieldColors.length; i++) {
			LeafiaColor colorA = transformColor(new LeafiaColor(sellafieldColors[i][0]));
			LeafiaColor colorB = transformColor(new LeafiaColor(sellafieldColors[i][1]));
			sellafieldColors[i][0] = colorA.toInARGB();
			sellafieldColors[i][1] = colorB.toInARGB();
		}
		colors = sellafieldColors;
	}

	public DigammititeBlock(Material mat, SoundType type, String s) {
		super(mat, type, s, (short) LEVELS);
		this.setBlockTextureName(CursedAddon.MODID + ":sellafield_slaked_copy");
		this.setTickRandomly(true);
	}

	@Override
	public String getTranslationKey(int meta) {
		return this.getUnlocalizedName() + "_" + MathHelper.clamp_int(meta, 0, LEVELS - 1);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if (world.isRemote) return;
		int level = MathHelper.clamp_int(world.getBlockMetadata(x, y, z), 0, LEVELS - 1);
		if (level > 0 && rand.nextInt(50) == 0) {
			world.setBlockMetadataWithNotify(x, y, z, level - 1, 2);
		}
		if (level == 0) return;

		float netRad = rad * (level + 1);
		List<EntityLivingBase> entities = world.getEntitiesWithinAABB(
				EntityLivingBase.class,
				AxisAlignedBB.getBoundingBox(x + 0.5 - 32.0, y + 0.5 - 32.0, z + 0.5 - 32.0, x + 0.5 + 32.0, y + 0.5 + 32.0, z + 0.5 + 32.0)
		);
		for (EntityLivingBase living : entities) {
			double dx = living.posX - (x + 0.5);
			double dy = living.posY + living.getEyeHeight() - (y + 0.5);
			double dz = living.posZ - (z + 0.5);
			double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
			if (len <= 32.0) {
				float amount = (float) (netRad / Math.pow(Math.max(len, 1.6D), 3.0D));
				ContaminationUtil.contaminate(living, HazardType.DIGAMMA, ContaminationType.DIGAMMA, amount);
			}
		}
	}

	public static int getVariantForPos(int x, int y, int z) {
		long l = (long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y;
		l = l * l * 42317861L + l * 11L;
		int variant = Math.abs((int) ((l >> 16) & 3L)) % TEXTURE_VARIANTS;
		// Variant #2 has some weird green dots on it
		if (variant == 2) {
			variant--;
		}
		return variant;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		this.variantIcons = new IIcon[LEVELS][TEXTURE_VARIANTS];
		String[] names = new String[]{
				CursedAddon.MODID + ":sellafield_slaked_copy",
				CursedAddon.MODID + ":sellafield_slaked_1_copy",
				CursedAddon.MODID + ":sellafield_slaked_2_copy",
				CursedAddon.MODID + ":sellafield_slaked_3_copy"
		};
		if (reg instanceof TextureMap) {
			TextureMap map = (TextureMap) reg;
			for (int level = 0; level < LEVELS; level++) {
				int[] tint = colors[level];
				for (int variant = 0; variant < TEXTURE_VARIANTS; variant++) {
					String texName = names[variant] + "-" + level + "-" + variant + "-digamma";
					TextureAtlasSpriteMutatable sprite = new TextureAtlasSpriteMutatable(
							texName,
							new RGBMutatorInterpolatedComponentRemap(0x858384, 0x434343, tint[0], tint[1])
					).setBlockAtlas();
					map.setTextureEntry(texName, sprite);
					this.variantIcons[level][variant] = sprite;
				}
			}
			this.blockIcon = this.variantIcons[0][0];
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
		if (variantIcons == null) return this.blockIcon;
		int level = MathHelper.clamp_int(world.getBlockMetadata(x, y, z), 0, LEVELS - 1);
		int variant = getVariantForPos(x, y, z);
		return variantIcons[level][variant];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		if (variantIcons == null) return this.blockIcon;
		int level = MathHelper.clamp_int(meta, 0, LEVELS - 1);
		return variantIcons[level][0];
	}
}
