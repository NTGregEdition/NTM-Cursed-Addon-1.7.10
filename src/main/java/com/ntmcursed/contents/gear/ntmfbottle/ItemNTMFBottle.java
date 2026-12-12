package com.ntmcursed.contents.gear.ntmfbottle;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.pollution.PollutionHandler.PollutionType;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Corrosive;
import com.hbm.inventory.fluid.trait.FT_Polluting;
import com.hbm.inventory.fluid.trait.FT_Toxin;
import com.hbm.inventory.fluid.trait.FT_Toxin.ToxinEffects;
import com.hbm.inventory.fluid.trait.FT_Toxin.ToxinEntry;
import com.hbm.inventory.fluid.trait.FT_VentRadiation;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Amat;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Delicious;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Viscous;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.dev.LeafiaDebug;
import com.ntmcursed.dev.items.itembase.AddonItemBase;
import com.ntmcursed.init.LeafiaDamageSource;
import com.ntmcursed.passive.LeafiaPassiveServer;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;
import java.util.Map.Entry;

public class ItemNTMFBottle extends AddonItemBase {
	@SideOnly(Side.CLIENT)
	private IIcon overlayIcon;

	public ItemNTMFBottle(String s) {
		super(s);
		this.setHasSubtypes(true);
		this.setMaxDamage(0);
		this.setMaxStackSize(1);
		this.setTextureName("potion_bottle_drinkable");
	}

	public static FluidType getFluidFromStack(ItemStack stack) {
		if (stack == null) {
			return Fluids.NONE;
		}
		FluidType type = Fluids.fromID(stack.getItemDamage());
		return type != null ? type : Fluids.NONE;
	}

	public static boolean isValidFluid(FluidType fluid) {
		if (fluid == null) {
			return false;
		}
		if (fluid.equals(Fluids.NONE)) {
			return false;
		}
		if (fluid.equals(Fluids.WATER)) {
			return false;
		}
		if (fluid.equals(Fluids.MERCURY)) {
			return false;
		}
		if (fluid.hasTrait(FT_Amat.class)) {
			return false;
		}
		return !fluid.hasTrait(FT_Gaseous.class);
	}

	@Override
	public EnumAction getItemUseAction(ItemStack stack) {
		return EnumAction.drink;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		if (getFluidFromStack(stack).hasTrait(FT_Viscous.class)) {
			return 96;
		}
		return 32;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
		return stack;
	}

	@Override
	public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			FluidType fluid = getFluidFromStack(stack);
			if (fluid.temperature > 60) {
				float damage = (fluid.temperature - 60) / 400.0F * 20.0F;
				player.attackEntityFrom(LeafiaDamageSource.drinkhot, damage);
				if (fluid.temperature > 300) {
					float duration = (fluid.temperature - 300) / 50.0F + 3.0F;
					player.setFire((int) duration);
				}
			} else if (fluid.temperature < -20) {
				float damage = -(fluid.temperature + 20) / 200.0F * 20.0F;
				player.attackEntityFrom(LeafiaDamageSource.drinkcryo, damage);
			}

			if (fluid.hasTrait(FT_Toxin.class)) {
				FT_Toxin toxin = fluid.getTrait(FT_Toxin.class);
				for (ToxinEntry entry : toxin.entries) {
					if (entry instanceof ToxinEffects) {
						ToxinEffects eff = (ToxinEffects) entry;
						for (PotionEffect effect : eff.effects) {
							player.addPotionEffect(new PotionEffect(effect.getPotionID(), effect.getDuration(), effect.getAmplifier()));
						}
					}
				}
			}

			if (fluid.hasTrait(FT_Corrosive.class)) {
				player.attackEntityFrom(LeafiaDamageSource.drinkacid, fluid.getTrait(FT_Corrosive.class).getRating() / 3.0F);
			}

			if (fluid.hasTrait(FT_VentRadiation.class)) {
				ContaminationUtil.contaminate(player, HazardType.RADIATION, ContaminationType.CREATIVE,
						fluid.getTrait(FT_VentRadiation.class).getRadPerMB() * 333.0F);
			}

			int fill = 2;
			if (fluid.hasTrait(FT_Delicious.class)) {
				fill = 5;
			}
			player.getFoodStats().addStats(fill, (float) fill);

			float damage = fluid.poison * 5.0F;
			if (fluid.hasTrait(FT_Polluting.class)) {
				float poisoning = 0.0F;
				float coal = 0.0F;
				float asbestos = 0.0F;
				FT_Polluting pollution = fluid.getTrait(FT_Polluting.class);
				for (Entry<PollutionType, Float> entry : pollution.releaseMap.entrySet()) {
					float value = entry.getValue() * 1000.0F;
					switch (entry.getKey()) {
						case POISON:
							poisoning += value * 50.0F;
							break;
						case SOOT:
							poisoning += value * 10.0F;
							coal += value * 20.0F;
							break;
						case FALLOUT:
							poisoning += value * 20.0F;
							asbestos += value * 20.0F;
							break;
						case HEAVYMETAL:
							poisoning += value * 70.0F;
							break;
						default:
							break;
					}
					LeafiaDebug.debugLog(player.worldObj, entry.getKey().name() + ": " + value);
				}
				if (coal >= 1.0F) {
					HbmLivingProps.incrementBlackLung(player, (int) coal);
				}
				if (asbestos >= 1.0F) {
					HbmLivingProps.incrementAsbestos(player, (int) asbestos);
				}
				damage = Math.max(damage, poisoning);
			}
			damage *= 1.5F;
			boolean isFatal = player.getHealth() <= damage / 1.5F;
			if (damage >= 12.5F && !isFatal) {
				damage /= 1.5F;
				int ix = MathHelper.floor_double(player.posX);
				int iy = MathHelper.floor_double(player.posY);
				int iz = MathHelper.floor_double(player.posZ);
				final int[] counter = {0};
				final EntityPlayer targetPlayer = player;
				Runnable vomit = new Runnable() {
					@Override
					public void run() {
						if (counter[0] < 10) {
							NBTTagCompound nbt = new NBTTagCompound();
							nbt.setString("type", "vomit");
							nbt.setString("mode", "normal");
							nbt.setInteger("count", 15);
							nbt.setInteger("entity", targetPlayer.getEntityId());
							PacketDispatcher.wrapper.sendToAllAround(
									new AuxParticlePacketNT(nbt, 0.0D, 0.0D, 0.0D),
									new TargetPoint(targetPlayer.dimension, targetPlayer.posX, targetPlayer.posY, targetPlayer.posZ, 25.0D)
							);
							LeafiaPassiveServer.queueFunction(this);
						}
						counter[0]++;
					}
				};
				LeafiaPassiveServer.queueFunction(vomit);
				world.playSoundEffect(ix + 0.5D, iy + 0.5D, iz + 0.5D, "hbm:player.vomit", 1.0F, 1.0F);
				player.addPotionEffect(new PotionEffect(Potion.hunger.id, 60, 19));
			}
			if (damage >= 0.05F) {
				player.attackEntityFrom(LeafiaDamageSource.poison, damage);
				player.addPotionEffect(new PotionEffect(Potion.poison.id, (int) (damage * 20.0F), (int) Math.max(0.0F, damage / 5.0F - 1.0F)));
			}
		}
		if (!player.capabilities.isCreativeMode) {
			return new ItemStack(Items.glass_bottle);
		}
		return stack;
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean ext) {
		getFluidFromStack(stack).addInfo(tooltip);
		super.addInformation(stack, player, tooltip, ext);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemStackDisplayName(ItemStack stack) {
		return I18nUtil.resolveKey("item.ntmfbottle.name", getFluidFromStack(stack).getLocalizedName());
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void getSubItems(Item item, CreativeTabs tab, List items) {
		if (tab == this.getCreativeTab() || tab == CreativeTabs.tabAllSearch) {
			FluidType[] order = Fluids.getInNiceOrder();
			for (FluidType fluidType : order) {
				if (isValidFluid(fluidType)) {
					items.add(new ItemStack(this, 1, fluidType.getID()));
				}
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean requiresMultipleRenderPasses() {
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getRenderPasses(int metadata) {
		return 2;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register) {
		this.itemIcon = register.registerIcon("potion_bottle_drinkable");
		this.overlayIcon = register.registerIcon("potion_overlay");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
		return pass == 0 ? this.overlayIcon : this.itemIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int pass) {
		if (pass == 0) {
			FluidType fluid = getFluidFromStack(stack);
			if (fluid != null) {
				int c = fluid.getColor();
				return c >= 0 ? c : 0xFFFFFF;
			}
		}
		return 0xFFFFFF;
	}
}
