package com.ntmcursed.hooks.rbmk;

import com.hbm.items.ModItems;
import com.hbm.particle.ParticleRBMKMush;
import com.hbm.render.tileentity.RenderRBMKFuelChannel;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControlAuto;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;
import com.ntmcursed.contents.machines.reactors.rbmk.columns.control_auto.container.RBMKControlAutoGUI;
import com.ntmcursed.contents.machines.reactors.rbmk.columns.realersim.RBMKRealerSimTE;
import com.ntmcursed.contents.machines.reactors.rbmk.effects.ParticleJumpingRBMK;
import com.ntmcursed.contents.machines.reactors.rbmk.effects.ParticleRBMKJet;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket;
import com.ntmcursed.interfaces.rbmk.IMixinParticleRBMKMush;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import java.util.function.BiConsumer;

/** Client-thread hooks for RBMK jumping render suppression, Cherenkov coloring, GUI, and particles. */
@SideOnly(Side.CLIENT)
public final class RBMKRenderHooks {

	private static boolean renderingJumping = false;
	private static TileEntity currentFuelChannelTE = null;

	private RBMKRenderHooks() {
	}

	public static boolean isRenderingJumping() {
		return renderingJumping;
	}

	public static void setRenderingJumping(boolean value) {
		renderingJumping = value;
	}

	public static void setCurrentFuelChannelTE(TileEntity te) {
		currentFuelChannelTE = te;
	}

	public static Object createControlAutoGui(EntityPlayer player, TileEntityRBMKControlAuto rod) {
		return new RBMKControlAutoGUI(player.inventory, rod);
	}

	public static void initClient() {
		ClientRegistry.bindTileEntitySpecialRenderer(RBMKRealerSimTE.class, new RenderRBMKFuelChannel());

		LeafiaParticlePacket.ClientHandlers.registerHandler(
			LeafiaParticlePacket.PinkRBMK.class,
			new BiConsumer<LeafiaParticlePacket.PinkRBMK, NBTTagCompound>() {
				@Override
				public void accept(LeafiaParticlePacket.PinkRBMK p, NBTTagCompound nbt) {
					Minecraft mc = Minecraft.getMinecraft();
					if (mc.theWorld != null) {
						double x = nbt.getDouble("posX");
						double y = nbt.getDouble("posY");
						double z = nbt.getDouble("posZ");
						ParticleRBMKMush mush = new ParticleRBMKMush(mc.getTextureManager(), mc.theWorld, x, y, z, 12.0F);
						((IMixinParticleRBMKMush) mush).setPink(true);
						mc.effectRenderer.addEffect(mush);
					}
				}
			}
		);

		LeafiaParticlePacket.ClientHandlers.registerHandler(
			LeafiaParticlePacket.RBMKJetParticle.class,
			new BiConsumer<LeafiaParticlePacket.RBMKJetParticle, NBTTagCompound>() {
				@Override
				public void accept(LeafiaParticlePacket.RBMKJetParticle p, NBTTagCompound nbt) {
					Minecraft mc = Minecraft.getMinecraft();
					if (mc.theWorld != null) {
						double x = nbt.getDouble("posX");
						double y = nbt.getDouble("posY");
						double z = nbt.getDouble("posZ");
						mc.effectRenderer.addEffect(new ParticleRBMKJet(mc.theWorld, x, y, z, p.maxAge));
					}
				}
			}
		);

		LeafiaParticlePacket.ClientHandlers.registerHandler(
			LeafiaParticlePacket.JumpingRBMKParticle.class,
			new BiConsumer<LeafiaParticlePacket.JumpingRBMKParticle, NBTTagCompound>() {
				@Override
				public void accept(LeafiaParticlePacket.JumpingRBMKParticle p, NBTTagCompound nbt) {
					Minecraft mc = Minecraft.getMinecraft();
					if (mc.theWorld != null && p.rbmkPos != null) {
						mc.effectRenderer.addEffect(new ParticleJumpingRBMK(mc.theWorld, p.rbmkPos));
					}
				}
			}
		);
	}

	public static void applyCherenkovColor(Tessellator tessellator, float r, float g, float b, float a) {
		TileEntity te = currentFuelChannelTE;
		if (te instanceof TileEntityRBMKRod) {
			TileEntityRBMKRod rod = (TileEntityRBMKRod) te;
			ItemStack stack = rod.slots != null && rod.slots.length > 0 ? rod.slots[0] : null;
			if (stack != null) {
				Item item = stack.getItem();
				if (item == ModItems.rbmk_fuel_leaus || item == ModItems.rbmk_fuel_heaus) {
					r = 1.0F;
					g = 0.9F;
					b = 0.0F;
				} else if (item == ModItems.rbmk_fuel_balefire_gold || item == ModItems.rbmk_fuel_flashlead) {
					r = 0.6F;
					g = 0.0F;
					b = 1.0F;
				} else if (item == ModItems.rbmk_fuel_balefire) {
					r = 0.25F;
					g = 1.0F;
					b = 0.0F;
				} else if (item == ModItems.rbmk_fuel_drx) {
					r = 1.0F;
					g = 0.25F;
					b = 0.0F;
				}
			}
		}
		tessellator.setColorRGBA_F(r, g, b, a);
	}
}
