package com.ntmcursed.mixin.early;
import com.ntmcursed.hooks.EarlyMixinHooks;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.ntmcursed.CursedConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;

@SideOnly(Side.CLIENT)
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_AcidRain {

	@Shadow
	@Final
	private static ResourceLocation locationRainPng;

	@Shadow
	private Minecraft mc;

	@Unique
	private BiomeGenBase leafia$currentRainBiome;

	@Unique
	private boolean leafia$lastAcidRain;

	@Redirect(
		method = "addRainParticles()V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/EffectRenderer;addEffect(Lnet/minecraft/client/particle/EntityFX;)V", ordinal = 1)
	)
	private void leafia$spawnAcidRainParticles(EffectRenderer effectRenderer, EntityFX fx) {
		if (CursedConfig.enableAcidRainRender && EarlyMixinHooks.Client.hasAcidRainHooks() && fx != null && fx.worldObj != null) {
			BiomeGenBase biome = fx.worldObj.getBiomeGenForCoords(MathHelper.floor_double(fx.posX), MathHelper.floor_double(fx.posZ));
			if (!EarlyMixinHooks.Client.onAcidRainParticle(fx, biome)) {
				return;
			}
		}
		effectRenderer.addEffect(fx);
	}

	@Inject(method = "renderRainSnow(F)V", at = @At("HEAD"))
	private void leafia$resetAcidRainState(float partialTicks, CallbackInfo ci) {
		this.leafia$currentRainBiome = null;
		this.leafia$lastAcidRain = false;
	}

	@Redirect(
		method = "renderRainSnow(F)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;", ordinal = 0)
	)
	private BiomeGenBase leafia$captureRainBiome(WorldClient world, int x, int z) {
		BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
		this.leafia$currentRainBiome = biome;
		return biome;
	}

	@Redirect(
		method = "renderRainSnow(F)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V", ordinal = 0)
	)
	private void leafia$bindAcidRainTexture(TextureManager textureManager, ResourceLocation texture) {
		boolean acid = CursedConfig.enableAcidRainRender && EarlyMixinHooks.Client.isAcidRainBiome(this.leafia$currentRainBiome);
		this.leafia$lastAcidRain = acid;
		textureManager.bindTexture(acid ? EarlyMixinHooks.Client.getAcidRainTexture() : texture);
	}

	@Inject(
		method = "renderRainSnow(F)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;setBrightness(I)V", ordinal = 0)
	)
	private void leafia$switchAcidRainBatch(float partialTicks, CallbackInfo ci) {
		boolean acid = CursedConfig.enableAcidRainRender && EarlyMixinHooks.Client.isAcidRainBiome(this.leafia$currentRainBiome);
		if (acid != this.leafia$lastAcidRain) {
			Tessellator.instance.draw();
			this.mc.getTextureManager().bindTexture(acid ? EarlyMixinHooks.Client.getAcidRainTexture() : locationRainPng);
			Tessellator.instance.startDrawingQuads();
			this.leafia$lastAcidRain = acid;
		}
	}
}
