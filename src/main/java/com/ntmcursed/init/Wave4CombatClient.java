package com.ntmcursed.init;

import com.hbm.render.entity.projectile.RenderBeam;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.bomb.missile.AddonMissileItemRender;
import com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItem;
import com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItem.CustomNukeMissileInventory;
import com.ntmcursed.contents.bomb.missile.customnuke.CustomNukeMissileItemRender;
import com.ntmcursed.contents.bomb.missile.customnuke.container.CustomNukeMissileUI;
import com.ntmcursed.contents.bomb.missile.customnuke.entity.CustomNukeMissileEntity;
import com.ntmcursed.contents.bomb.missile.customnuke.entity.CustomNukeMissileEntityRender;
import com.ntmcursed.client.fx.particles.ParticleRedstoneLight;
import com.ntmcursed.contents.gear.IADSWeapon;
import com.ntmcursed.contents.gear.ILockonWeapon.GetLockonRequestPacket;
import com.ntmcursed.contents.gear.ILockonWeapon.GetLockonResponsePacket;
import com.ntmcursed.contents.gear.combat.LockonClientHandler;
import com.ntmcursed.contents.gear.combat.guns.GunInitLocal;
import com.ntmcursed.contents.gear.combat.guns.am_rifle.AMRifleBeam;
import com.ntmcursed.contents.gear.combat.guns.am_rifle.AMRifleRender;
import com.ntmcursed.contents.gear.combat.shields.AddonShieldRender;
import com.ntmcursed.eventbuses.LeafiaClientListener.HandlerClient;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.overwrite_contents.packets.LaserDetonatorPacket;
import com.ntmcursed.passive.TopRender;
import com.ntmcursed.passive.TopRender.LockonStateProvider;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;

import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Client-only renderers, HUD hooks, packet effects, and lock-on tick registration for Wave 4A combat content.
 */
@SideOnly(Side.CLIENT)
public final class Wave4CombatClient {
	private static boolean inited = false;

	private Wave4CombatClient() {
	}

	public static void initClient() {
		if (inited) {
			return;
		}
		inited = true;

		Wave4CombatRegistrar.clientGuiBridge = new Wave4CombatRegistrar.ClientGuiBridge() {
			@Override
			public Object provideClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
				if (id == Wave4CombatRegistrar.guiIdCustomNukeMissile && player != null) {
					ItemStack held = player.getHeldItem();
					if (held != null && held.getItem() instanceof CustomNukeMissileItem) {
						return new CustomNukeMissileUI(player.inventory, new CustomNukeMissileInventory(player, held));
					}
				}
				return null;
			}
		};

		LaserDetonatorPacket.clientBeamRenderer = new Consumer<LaserDetonatorPacket>() {
			@Override
			public void accept(LaserDetonatorPacket message) {
				World world = Minecraft.getMinecraft().theWorld;
				if (world == null || message.startPoint == null || message.direction == null) {
					return;
				}
				double length = message.direction.lengthVector();
				if (length <= 1.0E-6D) {
					return;
				}
				Vec3 unit = Vec3.createVectorHelper(
						message.direction.xCoord / length,
						message.direction.yCoord / length,
						message.direction.zCoord / length
				);
				Random rand = world.rand;
				for (int i = 0; i <= 1; i++) {
					for (double p = 0.0D; p < length / 2.0D;) {
						p += (Math.pow(p / 30.0D, 1.5D) + 1.0D) * 0.2D;
						double d = (length - p) * i + p * (1 - i);
						double px = message.startPoint.xCoord + unit.xCoord * d;
						double py = message.startPoint.yCoord + unit.yCoord * d;
						double pz = message.startPoint.zCoord + unit.zCoord * d;
						NBTTagCompound particle = new NBTTagCompound();
						particle.setString("type", "rslight");
						particle.setDouble("posX", px);
						particle.setDouble("posY", py);
						particle.setDouble("posZ", pz);
						particle.setDouble("mX", (rand.nextDouble() - 0.5D) * 0.05D);
						particle.setDouble("mY", (rand.nextDouble() - 0.5D) * 0.05D);
						particle.setDouble("mZ", (rand.nextDouble() - 0.5D) * 0.05D);
						particle.setFloat("red", 1.0F);
						particle.setFloat("green", 0.0F);
						particle.setFloat("blue", 0.0F);
						particle.setFloat("scale", 0.5F);
						ParticleRedstoneLight.spawnFromNBT(world, px, py, pz, particle);
					}
				}
			}
		};

		GetLockonRequestPacket.clientRequestHandler = new Runnable() {
			@Override
			public void run() {
				Entity tgt = LockonClientHandler.timer >= 32 ? LockonClientHandler.target : null;
				CursedNet.wrapper.sendToServer(new GetLockonResponsePacket(tgt));
			}
		};

		AddonMissileItemRender.init();
		MinecraftForgeClient.registerItemRenderer(Wave4CombatRegistrar.missile_customnuke, new CustomNukeMissileItemRender());
		RenderingRegistry.registerEntityRenderingHandler(CustomNukeMissileEntity.class, new CustomNukeMissileEntityRender());

		GunInitLocal.init();
		MinecraftForgeClient.registerItemRenderer(Wave4CombatRegistrar.am_rifle, new AMRifleRender());
		RenderingRegistry.registerEntityRenderingHandler(AMRifleBeam.class, new RenderBeam());

		MinecraftForgeClient.registerItemRenderer(Wave4CombatRegistrar.mysticite_shield, new AddonShieldRender(integrated("items/shields/mysticite.png")));
		MinecraftForgeClient.registerItemRenderer(Wave4CombatRegistrar.fissite_shield, new AddonShieldRender(integrated("items/shields/fissite.png")));
		MinecraftForgeClient.registerItemRenderer(Wave4CombatRegistrar.steel_shield, new AddonShieldRender(integrated("items/shields/steel_shield.png")));
		MinecraftForgeClient.registerItemRenderer(Wave4CombatRegistrar.titanium_shield, new AddonShieldRender(integrated("items/shields/titanium_shield.png")));
		MinecraftForgeClient.registerItemRenderer(Wave4CombatRegistrar.elec_shield, new AddonShieldRender(integrated("items/shields/elec_shield.png")));
		MinecraftForgeClient.registerItemRenderer(Wave4CombatRegistrar.pu238_shield, new AddonShieldRender(integrated("items/shields/pu238.png")));

		TopRender.lockonStateProvider = new LockonStateProvider() {
			@Override
			public Entity getTarget() {
				return LockonClientHandler.target;
			}

			@Override
			public int getTimer() {
				return LockonClientHandler.timer;
			}
		};

		HandlerClient.CLIENT_TICK_HOOKS.add(new Runnable() {
			@Override
			public void run() {
				Minecraft mc = Minecraft.getMinecraft();
				if (mc.thePlayer != null && mc.theWorld != null && !mc.isGamePaused()) {
					LockonClientHandler.handleLockon(mc.thePlayer, mc.theWorld);
				}
			}
		});

		HandlerClient.adsFovMultiplier = new Function<EntityPlayer, Float>() {
			@Override
			public Float apply(EntityPlayer player) {
				if (player != null) {
					ItemStack held = player.getHeldItem();
					if (held != null && held.getItem() instanceof IADSWeapon) {
						return Float.valueOf(((IADSWeapon) held.getItem()).getADS());
					}
				}
				return Float.valueOf(0.0F);
			}
		};
	}

	private static ResourceLocation integrated(String path) {
		return new ResourceLocation(CursedAddon.MODID, "textures/_integrated/" + path);
	}
}
