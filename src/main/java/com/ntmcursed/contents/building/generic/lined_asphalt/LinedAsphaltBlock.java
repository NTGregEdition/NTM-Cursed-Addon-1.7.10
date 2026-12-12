package com.ntmcursed.contents.building.generic.lined_asphalt;

import com.hbm.blocks.ModBlocks;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Consolidated single lined-asphalt block backed by {@link LinedAsphaltTE}. */
public class LinedAsphaltBlock extends BlockContainer {

	public static final Map<String, String> REPLACEMENT_MAP = new HashMap<String, String>();
	public static final List<String> CANONICAL_PATTERNS = new ArrayList<String>();
	private static final Map<String, Integer> PATTERN_TO_INDEX = new HashMap<String, Integer>();

	static {
		REPLACEMENT_MAP.put("xzns", "xns");
		REPLACEMENT_MAP.put("xzwe", "zwe");
		REPLACEMENT_MAP.put("xnswe", "xznswe");
		REPLACEMENT_MAP.put("znswe", "xznswe");
		REPLACEMENT_MAP.put("xznse", "xnse");
		REPLACEMENT_MAP.put("xzswe", "zswe");
		REPLACEMENT_MAP.put("xznwe", "znwe");
		REPLACEMENT_MAP.put("xznsw", "xnsw");

		for (int x = 0; x < 2; x++) {
			for (int z = 0; z < 2; z++) {
				for (int n = 0; n < 2; n++) {
					for (int s = 0; s < 2; s++) {
						for (int w = 0; w < 2; w++) {
							for (int e = 0; e < 2; e++) {
								StringBuilder sb = new StringBuilder();
								if (x == 1) sb.append('x');
								if (z == 1) sb.append('z');
								if (n == 1) sb.append('n');
								if (s == 1) sb.append('s');
								if (w == 1) sb.append('w');
								if (e == 1) sb.append('e');
								String str = sb.toString();
								if (str.isEmpty() || REPLACEMENT_MAP.containsKey(str)) continue;
								PATTERN_TO_INDEX.put(str, CANONICAL_PATTERNS.size());
								CANONICAL_PATTERNS.add(str);
							}
						}
					}
				}
			}
		}
	}

	@SideOnly(Side.CLIENT)
	private IIcon sideIcon;

	@SideOnly(Side.CLIENT)
	private IIcon[] topIcons;

	public LinedAsphaltBlock(String name) {
		super(Material.rock);
		this.setBlockName(name);
		this.setBlockTextureName("hbm:asphalt");
		this.setHarvestLevel("pickaxe", 0);
		this.setHardness(15.0F);
		this.setResistance(84.0F * 5.0F / 3.0F);
		this.setCreativeTab(null);
	}

	public static String canonicalPattern(String raw) {
		if (raw == null || raw.isEmpty()) return "";
		String canonical = REPLACEMENT_MAP.getOrDefault(raw, raw);
		return PATTERN_TO_INDEX.containsKey(canonical) ? canonical : "";
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new LinedAsphaltTE();
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		return AsphaltBlock.paintBlock(world, x, y, z, player, side, hitX, hitY, hitZ);
	}

	@Override
	public Item getItemDropped(int meta, Random rand, int fortune) {
		return Item.getItemFromBlock(ModBlocks.asphalt);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(ModBlocks.asphalt);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		sideIcon = reg.registerIcon("hbm:asphalt");
		this.blockIcon = sideIcon;
		topIcons = new IIcon[CANONICAL_PATTERNS.size()];
		for (int i = 0; i < CANONICAL_PATTERNS.size(); i++) {
			topIcons[i] = reg.registerIcon(CursedAddon.MODID + ":leafia/sellacity/lined_asphalt/" + CANONICAL_PATTERNS.get(i));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		if (side == 1 && topIcons != null && topIcons.length > 0) {
			return topIcons[0];
		}
		return sideIcon != null ? sideIcon : this.blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
		if (side == 1 && topIcons != null) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof LinedAsphaltTE) {
				Integer idx = PATTERN_TO_INDEX.get(((LinedAsphaltTE) te).pattern);
				if (idx != null && idx >= 0 && idx < topIcons.length) {
					return topIcons[idx];
				}
			}
		}
		return sideIcon != null ? sideIcon : this.blockIcon;
	}

	public static class AsphaltLine {
		public boolean x = false;
		public boolean z = false;
		public boolean n = false;
		public boolean s = false;
		public boolean w = false;
		public boolean e = false;

		public AsphaltLine() { }

		public AsphaltLine(String texture) {
			if (texture == null) return;
			x = texture.contains("x");
			z = texture.contains("z");
			n = texture.contains("n");
			s = texture.contains("s");
			w = texture.contains("w");
			e = texture.contains("e");
		}

		public AsphaltLine rotate() {
			AsphaltLine line = new AsphaltLine();
			line.z = x;
			line.x = z;
			line.e = n;
			line.s = e;
			line.w = s;
			line.n = w;
			return line;
		}

		@Override
		public String toString() {
			StringBuilder builder = new StringBuilder();
			if (x) builder.append('x');
			if (z) builder.append('z');
			if (n) builder.append('n');
			if (s) builder.append('s');
			if (w) builder.append('w');
			if (e) builder.append('e');
			return builder.toString();
		}

		public static List<String> allPatterns() {
			return Collections.unmodifiableList(CANONICAL_PATTERNS);
		}
	}
}
