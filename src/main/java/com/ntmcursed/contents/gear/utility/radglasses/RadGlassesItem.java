package com.ntmcursed.contents.gear.utility.radglasses;

import com.hbm.util.ArmorUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.init.Wave4GearRegistrar;
import com.ntmcursed.render.model.RadGlassesModel;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.List;

public class RadGlassesItem extends ItemArmor {
	@SideOnly(Side.CLIENT)
	private RadGlassesModel mdl;

	public RadGlassesItem(ArmorMaterial armorMaterial, int renderIndex, int armorType, String s) {
		super(armorMaterial, renderIndex, armorType);
		this.setUnlocalizedName(s);
		this.setTextureName(CursedAddon.MODID + ":" + s);
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
		return CursedAddon.MODID + ":textures/armor/goggle_rad.png";
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
		if (this == Wave4GearRegistrar.radglasses && armorSlot == 0) {
			if (mdl == null) {
				mdl = new RadGlassesModel(0);
			}
			return mdl;
		}
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
		super.addInformation(stack, player, list, ext);
		list.add("Locates sources of chunk radiations");
	}

	/**
	 * Optional server hook invoked from ChunkRadiationHandlerNT.incrementRad when a late mixin is wired.
	 */
	public static void onChunkRadiationIncrement(World world, int x, int y, int z, float amount) {
		if (world == null || world.isRemote || Wave4GearRegistrar.radglasses == null) {
			return;
		}
		BlockPos radPos = new BlockPos(x, y, z);
		String text = String.format("+%01.1fRAD", amount);
		for (int i = 0; i < world.playerEntities.size(); i++) {
			Object raw = world.playerEntities.get(i);
			if (raw instanceof EntityPlayer) {
				EntityPlayer plr = (EntityPlayer) raw;
				if (ArmorUtil.checkArmorPiece(plr, Wave4GearRegistrar.radglasses, 3)) {
					double dy = (plr.posY + plr.getEyeHeight()) - (y + 0.5D);
					double dx = plr.posX - (x + 0.5D);
					double dz = plr.posZ - (z + 0.5D);
					if (dx * dx + dy * dy + dz * dz < 256.0D * 256.0D) {
						LeafiaDebug.debugPos(world, radPos, 10.0F, 0xAAFF11, text);
						break;
					}
				}
			}
		}
	}
}
