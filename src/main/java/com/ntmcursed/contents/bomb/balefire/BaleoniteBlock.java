package com.ntmcursed.contents.bomb.balefire;

import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.potion.HbmPotion;
import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.hbm.render.icon.TextureAtlasSpriteMutatable;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockMeta;
import com.ntmcursed.llib.math.LeafiaColor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BaleoniteBlock extends AddonBlockMeta {
	public static final int LEVELS = 6;
	public static final int TEXTURE_VARIANTS = 4;
	public static final float rad = 5.0F;
	public static final int[][] colors;

	@SideOnly(Side.CLIENT)
	protected IIcon[][] variantIcons;

	private static LeafiaColor transformColor(LeafiaColor col) {
		double delta = col.green - col.red;
		return new LeafiaColor(col.red + delta * 0.75D, col.green, col.blue);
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

	public BaleoniteBlock(Material mat, SoundType type, String s) {
		super(mat, type, s, (short) LEVELS);
		this.setBlockTextureName(CursedAddon.MODID + ":sellafield_slaked");
		this.setTickRandomly(true);
	}

	@Override
	public String getTranslationKey(int meta) {
		return this.getUnlocalizedName() + "_" + MathHelper.clamp_int(meta, 0, LEVELS - 1);
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
		int level = world.getBlockMetadata(x, y, z);
		if (entity instanceof EntityLivingBase) {
			EntityLivingBase livingBase = (EntityLivingBase) entity;
			livingBase.addPotionEffect(new PotionEffect(HbmPotion.radiation.id, 30 * 20, level < 5 ? level + 2 : level * 4 + 2));
			if (level >= 3) {
				entity.setFire(level);
			}
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if (world.isRemote) return;
		int level = MathHelper.clamp_int(world.getBlockMetadata(x, y, z), 0, LEVELS - 1);
		float netRad = rad * (level + 1);
		ChunkRadiationManager.proxy.incrementRad(world, x, y, z, netRad);

		if (level > 0 && rand.nextInt(30) == 0) {
			world.setBlockMetadataWithNotify(x, y, z, level - 1, 2);
		}
	}

	public static int getVariantForPos(int x, int y, int z) {
		long l = (long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y;
		l = l * l * 42317861L + l * 11L;
		return Math.abs((int) ((l >> 16) & 3L)) % TEXTURE_VARIANTS;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		this.variantIcons = new IIcon[LEVELS][TEXTURE_VARIANTS];
		String[] names = new String[]{
				CursedAddon.MODID + ":sellafield_slaked",
				CursedAddon.MODID + ":sellafield_slaked_1",
				CursedAddon.MODID + ":sellafield_slaked_2",
				CursedAddon.MODID + ":sellafield_slaked_3"
		};
		if (reg instanceof TextureMap) {
			TextureMap map = (TextureMap) reg;
			for (int level = 0; level < LEVELS; level++) {
				int[] tint = colors[level];
				for (int variant = 0; variant < TEXTURE_VARIANTS; variant++) {
					String texName = names[variant] + "-" + level + "-" + variant + "-bale";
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
