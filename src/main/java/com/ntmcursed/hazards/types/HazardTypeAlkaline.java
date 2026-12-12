package com.ntmcursed.hazards.types;

import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class HazardTypeAlkaline extends HazardTypeBase {
	public static final HazardTypeAlkaline INSTANCE = new HazardTypeAlkaline();
	private static final int HAZARD_RATE = 1;

	@Override
	public void onUpdate(EntityLivingBase entity, float v, ItemStack held) {
		if (!entity.worldObj.isRemote && entity.isInWater()) {
			int damage = reactAlkaline(entity.worldObj, held, entity.posX, entity.posY, entity.posZ, (int) v);
			if (damage > 200 && entity instanceof EntityPlayer) {
				EntityPlayer player = (EntityPlayer) entity;
				held.stackSize = 0;
				player.inventoryContainer.detectAndSendChanges();
			}
		}
		if (tickAlkaline(entity.worldObj, held, entity.posX, entity.posY, entity.posZ, (int) v))
			entity.setFire(3);
	}

	@Override
	public void updateEntity(EntityItem item, float v) {
		ItemStack stack = item.getEntityItem();
		if (stack == null) return;
		int x = MathHelper.floor_double(item.posX);
		int y = MathHelper.floor_double(item.posY);
		int z = MathHelper.floor_double(item.posZ);
		if (item.isInWater() || item.worldObj.canLightningStrikeAt(x, y, z) || item.worldObj.getBlock(x, y, z).getMaterial() == Material.water) {
			int damage = reactAlkaline(item.worldObj, stack, item.posX, item.posY, item.posZ, (int) v);
			if (damage > 200) {
				item.setDead();
				return;
			}
		} else {
			getNBT(stack).removeTag("damage");
		}
		tickAlkaline(item.worldObj, stack, item.posX, item.posY, item.posZ, (int) v);
	}

	@Override
	public void addHazardInformation(EntityPlayer entityPlayer, List list, float v, ItemStack itemStack, List<HazardModifier> modifiers) {
		if (v == (int) v)
			list.add(EnumChatFormatting.RED + "[" + I18nUtil.resolveKey("trait._hazarditem.hydro") + " " + (int) v + "]");
		else
			list.add(EnumChatFormatting.RED + "[" + I18nUtil.resolveKey("trait._hazarditem.hydro") + " " + v + "]");
	}

	private static NBTTagCompound getNBT(ItemStack stack) {
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt == null) {
			nbt = new NBTTagCompound();
			stack.setTagCompound(nbt);
		}
		return nbt;
	}

	private boolean tickAlkaline(World world, ItemStack stack, double x, double y, double z, int alkaline) {
		NBTTagCompound nbt = getNBT(stack);
		int flaming = nbt.getInteger("flaming");
		if (flaming > 0) {
			if (world.isRemote) {
				world.spawnParticle("flame", x, y + 0.25, z, 0, 0.05, 0);
			} else {
				new LeafiaParticlePacket.AlkaliFire(alkaline).emit(
					Vec3.createVectorHelper(x, y, z),
					Vec3.createVectorHelper(0.0D, 0.0D, 0.0D),
					world.provider.dimensionId
				);
				Random prand = new Random(Math.floorDiv((int) (x + y * 200 + z * 40000), 100000));
				int bx0 = MathHelper.floor_double(x);
				int by0 = MathHelper.floor_double(y);
				int bz0 = MathHelper.floor_double(z);
				for (int i = 0; i <= alkaline - 1; i++) {
					int bx = bx0;
					int by = by0;
					int bz = bz0;
					if (i > 0) {
						int range = (int) (i * 0.52) + 1;
						bx += prand.nextInt(range * 2) - range;
						by += prand.nextInt(range * 2) - range;
						bz += prand.nextInt(range * 2) - range;
					}
					if (by >= 0 && by < 256 && world.blockExists(bx, by, bz) && world.rand.nextBoolean()) {
						Block block = world.getBlock(bx, by, bz);
						if ((block.getMaterial().isReplaceable() || block.isReplaceable(world, bx, by, bz)) && !block.getMaterial().isLiquid())
							world.setBlock(bx, by, bz, Blocks.fire);
					}
				}
			}
			if (flaming > 1)
				nbt.setInteger("flaming", Math.max(flaming - HAZARD_RATE, 0));
			else
				nbt.removeTag("flaming");
			return true;
		}
		return false;
	}

	private int reactAlkaline(World world, ItemStack stack, double x, double y, double z, int alkaline) {
		NBTTagCompound nbt = getNBT(stack);
		int damage = nbt.getInteger("damage");
		int flaming = nbt.getInteger("flaming");
		int add = 0;
		switch (alkaline) {
			case 1:
				if (flaming > 0 || world.rand.nextInt(20) == 0) {
					flaming = 240;
					add = 1;
				}
				break;
			case 2:
				flaming = 240;
				add = 5;
				break;
			case 3:
				flaming = 240;
				add = 2;
				break;
			case 4:
				world.newExplosion(null, x, y, z, 1, true, false);
				add = 1000;
				break;
			case 5:
				world.newExplosion(null, x, y, z, 3, true, true);
				add = 1000;
				break;
			case 6:
				world.newExplosion(null, x, y, z, 6, true, true);
				ChunkRadiationManager.proxy.incrementRad(world, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z), 40.0F);
				add = 1000;
				break;
		}
		if (damage + add > 0)
			nbt.setInteger("damage", damage + add);
		else
			nbt.removeTag("damage");
		if (flaming > 1)
			nbt.setInteger("flaming", Math.max(flaming - 1, 0));
		else
			nbt.removeTag("flaming");
		return damage + add;
	}
}
