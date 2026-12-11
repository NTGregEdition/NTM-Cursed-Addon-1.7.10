package com.ntmcursed.contents.machines.reactors.apr.blocks;

import api.hbm.block.IToolable;
import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.InventoryUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import com.ntmcursed.dev.machine.MachineTooltip;
import com.ntmcursed.init.Wave1ARegistrar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class APRComponentBlock extends AddonBlockBase implements IBlockMulti, IToolable, ILookOverlay, ITooltipProvider {

	public enum APRComponentType {
		SUPPORT("apr_support"),
		HULL("apr_empty"),
		HULL_ASSEMBLED("apr_hull"),
		PLATING("apr_plating"),
		PLATING_DARK("apr_plating_dark"),
		BLADES("apr_blades"),
		MECHANICAL("apr_parts"),
		COIL("hadron_coil_gold");

		public final String iconName;

		APRComponentType(String iconName) {
			this.iconName = iconName;
		}

		public String getName() {
			return name().toLowerCase(Locale.ROOT);
		}

		public static APRComponentType byMeta(int meta) {
			APRComponentType[] values = values();
			return values[Math.abs(meta % values.length)];
		}
	}

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public APRComponentBlock(String s) {
		super(Material.iron, s);
		setStepSound(soundTypeMetal);
		setCreativeTab(MainRegistry.controlTab);
		setBlockTextureName(CursedAddon.MODID + ":apr/apr_support");
	}

	@Override
	public int getSubCount() {
		return APRComponentType.values().length;
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		return this.getUnlocalizedName() + "." + APRComponentType.byMeta(stack.getItemDamage()).getName();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		APRComponentType[] values = APRComponentType.values();
		icons = new IIcon[values.length];
		for (int i = 0; i < values.length; i++) {
			icons[i] = reg.registerIcon(CursedAddon.MODID + ":apr/" + values[i].iconName);
		}
		this.blockIcon = icons[0];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		if (icons == null) {
			return this.blockIcon;
		}
		return icons[rectify(meta)];
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		MachineTooltip.addMultiblock(list);
		addStandardInfo(stack, player, list, ext);
	}

	@Override
	public boolean canCreatureSpawn(net.minecraft.entity.EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	public int damageDropped(int meta) {
		return rectify(meta);
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return new ItemStack(this, 1, rectify(world.getBlockMetadata(x, y, z)));
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
		APRComponentType variant = APRComponentType.byMeta(metadata);
		if (variant == APRComponentType.HULL_ASSEMBLED) {
			ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
			drops.add(new ItemStack(Item.getItemFromBlock(this), 1, APRComponentType.HULL.ordinal()));
			drops.add(new ItemStack(ModItems.bolt, 1, Mats.MAT_STEEL.id));
			drops.add(new ItemStack(Wave1ARegistrar.blanket_mysticite));
			return drops;
		}
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		drops.add(new ItemStack(Item.getItemFromBlock(this), 1, variant.ordinal()));
		return drops;
	}

	@Override
	public boolean onScrew(World world, EntityPlayer entityPlayer, int x, int y, int z, int side, float fX, float fY, float fZ, ToolType toolType) {
		if (toolType == ToolType.TORCH) {
			if (world.getBlock(x, y, z) == this && APRComponentType.byMeta(world.getBlockMetadata(x, y, z)) == APRComponentType.HULL) {
				if (InventoryUtil.doesPlayerHaveAStacks(entityPlayer, Arrays.asList(new OreDictStack(OreDictManager.STEEL.bolt()), new ComparableStack(Wave1ARegistrar.blanket_mysticite)), true)) {
					if (!world.isRemote) {
						world.setBlockMetadataWithNotify(x, y, z, APRComponentType.HULL_ASSEMBLED.ordinal(), 3);
					}
					return true;
				}
			}
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {
		if (Minecraft.getMinecraft().thePlayer == null) {
			return;
		}
		ItemStack held = Minecraft.getMinecraft().thePlayer.getHeldItem();
		ToolType tool = ToolType.getType(held);
		if (tool != ToolType.TORCH) {
			return;
		}
		if (world.getBlock(x, y, z) != this) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		if (APRComponentType.byMeta(meta) != APRComponentType.HULL) {
			return;
		}

		List<String> text = new ArrayList<String>();
		text.add(EnumChatFormatting.GOLD + "Requires:");

		ItemStack bolt = new OreDictStack(OreDictManager.STEEL.bolt()).extractForCyclingDisplay(20);
		text.add("- " + bolt.getDisplayName() + " x1");
		text.add("- " + new ItemStack(Wave1ARegistrar.blanket_mysticite).getDisplayName() + " x1");

		String blockName = new ItemStack(this, 1, rectify(meta)).getDisplayName();
		ILookOverlay.printGeneric(event, blockName, 0xffff00, 0x404000, text);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void getSubBlocks(Item item, CreativeTabs tab, List items) {
		for (APRComponentType value : APRComponentType.values()) {
			items.add(new ItemStack(this, 1, value.ordinal()));
		}
	}
}
