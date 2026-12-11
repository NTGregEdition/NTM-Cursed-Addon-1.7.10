package com.ntmcursed.hooks.wave1b;

import com.hbm.blocks.BlockDummyable;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.client.fx.particles.ParticleArcWelder;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket.FiaSpark;
import com.ntmcursed.dev.optimization.LeafiaParticlePacket.FlashParticle;
import com.ntmcursed.sound.LCEAudioWrapper;
import com.ntmcursed.sound.LCEAudioWrapperClientStartStop;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class Wave1BClientHooks implements Wave1BClientBridge.IWave1BClientHook {

	private static IModelCustom chemDestroyedModel;

	public static IModelCustom getChemDestroyedModel() {
		if (chemDestroyedModel == null) {
			chemDestroyedModel = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/firestorm/chem_destroyed.obj"));
		}
		return chemDestroyedModel;
	}

	@Override
	public LCEAudioWrapper createStartStopLoop(World world, String loop, String start, String stop, float x, float y, float z, float vol, float pitch) {
		return new LCEAudioWrapperClientStartStop(world, loop, start, stop, vol)
			.updatePosition(x, y, z)
			.updatePitch(pitch);
	}

	@Override
	public void spawnArcWelderParticles(World world, int x, int y, int z, int meta) {
		ForgeDirection dir = ForgeDirection.getOrientation(meta - BlockDummyable.offset);
		Vec3 vec = Vec3.createVectorHelper(
			x + 0.5D - dir.offsetX * 0.5D,
			y + 1.25D,
			z + 0.5D - dir.offsetZ * 0.5D
		);
		Vec3 up = Vec3.createVectorHelper(0.0D, 1.0D, 0.0D);
		if (world.getTotalWorldTime() % 2L == world.rand.nextInt(2)) {
			FiaSpark spark = new FiaSpark();
			spark.color = 0xFFEE80;
			spark.count = world.rand.nextInt(3) + 1;
			spark.thickness = 0.014F;
			spark.speedMin = 0.25F;
			spark.speedMax = 0.5F;
			spark.emitLocal(vec, up);
		}
		if (world.getTotalWorldTime() % 2L == 0L || world.rand.nextInt(3) == 0) {
			FlashParticle flash = new FlashParticle();
			flash.scale = world.rand.nextFloat() * 0.015F + 0.15F;
			flash.ticksIn = 2;
			flash.ticksOut = world.rand.nextInt(2) + 2;
			flash.emitLocal(vec, up);
		}
		int amt = world.rand.nextInt(2) + 1;
		for (int i = 0; i < amt; i++) {
			ParticleArcWelder smoke = new ParticleArcWelder(world, vec.xCoord, vec.yCoord, vec.zCoord);
			Minecraft.getMinecraft().effectRenderer.addEffect(smoke);
		}
	}

	@Override
	public void spawnSolderingParticles(World world, int x, int y, int z, int meta) {
		ForgeDirection dir = ForgeDirection.getOrientation(meta - BlockDummyable.offset);
		ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
		Vec3 vec = Vec3.createVectorHelper(
			x + 0.5D - dir.offsetX * 0.5D + rot.offsetX * 0.5D,
			y + 1.125D,
			z + 0.5D - dir.offsetZ * 0.5D + rot.offsetZ * 0.5D
		);
		Vec3 up = Vec3.createVectorHelper(0.0D, 1.0D, 0.0D);
		if (world.getTotalWorldTime() % 4L == world.rand.nextInt(4)) {
			FiaSpark spark = new FiaSpark();
			spark.color = 0xFFEE80;
			spark.count = world.rand.nextInt(3) + 1;
			spark.thickness = 0.014F;
			spark.emitLocal(vec, up);
		}
	}

	@Override
	public void renderChemDestroyed() {
		GL11.glDisable(GL11.GL_CULL_FACE);
		getChemDestroyedModel().renderAll();
		GL11.glEnable(GL11.GL_CULL_FACE);
	}
}
