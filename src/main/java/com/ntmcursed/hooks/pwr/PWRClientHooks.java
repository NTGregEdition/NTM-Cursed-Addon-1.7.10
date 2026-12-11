package com.ntmcursed.hooks.pwr;

import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.client.fx.particles.ParticleBalefire;
import com.ntmcursed.client.fx.particles.ParticleBalefireLava;
import com.ntmcursed.contents.machines.reactors.pwr.IPWRClientBridge;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.PWRComponentBlock;
import com.ntmcursed.llib.exceptions.messages.TextWarningLeafia;
import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.sound.LCEAudioWrapper;
import com.ntmcursed.sound.LCEAudioWrapperClient;
import com.ntmcursed.sound.LCEAudioWrapperClientStartStop;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

@SideOnly(Side.CLIENT)
public final class PWRClientHooks implements IPWRClientBridge {

	public static final BiConsumer<ItemTooltipEvent, Block> PWR_COMPONENT_TOOLTIP_HOOK = new BiConsumer<ItemTooltipEvent, Block>() {
		@Override
		public void accept(ItemTooltipEvent event, Block block) {
			if (block instanceof PWRComponentBlock && event != null && event.toolTip != null) {
				event.toolTip.add(EnumChatFormatting.GRAY + "[" + I18nUtil.resolveKey("trait.leafia.component.pwr") + "]");
				event.toolTip.add(EnumChatFormatting.GRAY + "-::" + EnumChatFormatting.WHITE + I18nUtil.resolveKey("trait.leafia.component.pwr.desc"));
			}
		}
	};

	@Override
	public LCEAudioWrapper createControlAudioLoop(World world, float x, float y, float z) {
		return new LCEAudioWrapperClientStartStop(
			world,
			CursedSoundNames.PWR_ROD_LOOP,
			CursedSoundNames.PWR_ROD_START,
			CursedSoundNames.PWR_ROD_STOP,
			0.0175F
		).updatePosition(x, y, z).updatePitch(0.75F);
	}

	@Override
	public LCEAudioWrapper createElementAudioLoop(World world, float x, float y, float z) {
		return new LCEAudioWrapperClient(CursedSoundNames.PWR_ELEMENT)
			.updatePosition(x, y, z)
			.updateVolume(0.0175F)
			.updatePitch(1.0F);
	}

	@Override
	public void spawnBalefireParticles(World world, int x, int y, int z, Random rand) {
		if (world == null || rand == null) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			for (int rep = 0; rep < 2; rep += (rand.nextInt(2) + 1)) {
				double ix = x + 0.5D + dir.offsetX + rand.nextDouble() - 0.5D;
				double iy = y + 0.5D + dir.offsetY + rand.nextDouble() - 0.5D;
				double iz = z + 0.5D + dir.offsetZ + rand.nextDouble() - 0.5D;

				if (dir.offsetX != 0) {
					ix = x + 0.5D + dir.offsetX * 0.5D + rand.nextDouble() * 0.125D * dir.offsetX;
				}
				if (dir.offsetY != 0) {
					iy = y + 0.5D + dir.offsetY * 0.5D + rand.nextDouble() * 0.125D * dir.offsetY;
				}
				if (dir.offsetZ != 0) {
					iz = z + 0.5D + dir.offsetZ * 0.5D + rand.nextDouble() * 0.125D * dir.offsetZ;
				}

				if (mc != null && mc.effectRenderer != null) {
					mc.effectRenderer.addEffect(new ParticleBalefire(world, ix, iy, iz));
					if (rand.nextInt(2) == 0) {
						mc.effectRenderer.addEffect(new ParticleBalefireLava(world, ix, iy, iz));
					}
				}
				world.spawnParticle("smoke", ix, iy, iz, 0.0D, 0.0D, 0.0D);
				world.spawnParticle("smoke", ix, iy, iz, 0.0D, 0.1D, 0.0D);
			}
		}
	}

	@Override
	public void warnLocalPlayer(String message) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc != null && mc.thePlayer != null) {
			mc.thePlayer.addChatMessage(new TextWarningLeafia(message));
		}
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addElementOverlayItemInfo(ItemStack stack, @Nullable EntityPlayer player, List<String> texts) {
		if (stack == null || stack.getItem() == null || texts == null) {
			return;
		}
		EntityPlayer resolvedPlayer = player != null ? player : (Minecraft.getMinecraft() != null ? Minecraft.getMinecraft().thePlayer : null);
		stack.getItem().addInformation(stack, resolvedPlayer, texts, false);
	}
}
