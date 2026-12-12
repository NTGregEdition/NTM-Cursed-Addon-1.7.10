package com.ntmcursed.contents.machines.reactors.pwr.debris;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.PWRMeshedWreck;
import com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage.RenderPWRMeshedWreck;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisEntity.DebrisType;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderPWRDebris extends Render {

	public static class Meshes {
		static ResourceLocation res(String s) {
			return new ResourceLocation(CursedAddon.MODID, s);
		}

		static final ResourceLocation channelTop = res("textures/blocks/pwr/pwr_channel_top.png");
		static final ResourceLocation channelSide = res("textures/blocks/pwr/pwr_channel_side.png");
		static final HFRWavefrontObject channel3x = new HFRWavefrontObject(res("models/leafia/pwrdebris/channel3x.obj"));
		static final HFRWavefrontObject channel1x = new HFRWavefrontObject(res("models/leafia/pwrdebris/channel1x.obj"));

		static final ResourceLocation controlTop = res("textures/blocks/pwr/pwr_control_top.png");
		static final ResourceLocation controlSide = res("textures/blocks/pwr/pwr_control_side.png");
		static final HFRWavefrontObject control_frame = new HFRWavefrontObject(res("models/leafia/pwrdebris/control_frame.obj"));
		static final HFRWavefrontObject control_rod = new HFRWavefrontObject(res("models/leafia/pwrdebris/control_rod.obj"));

		static final HFRWavefrontObject concrete = new HFRWavefrontObject(res("models/leafia/pwrdebris/concrete_unwrap.obj"));
		static final HFRWavefrontObject blank = new HFRWavefrontObject(res("models/leafia/pwrdebris/blank_unwrap.obj"));
		static final HFRWavefrontObject shrap = new HFRWavefrontObject(res("models/leafia/pwrdebris/shrapnel.obj"));
	}

	public RenderPWRDebris() {
	}

	public void drawModel(DebrisType type, String blockRsc, int meta) {
		Block block = PWRMeshedWreck.resolveBlock(blockRsc);
		if (block == null) {
			block = ModBlocks.brick_concrete;
		}
		switch (type) {
			case BLANK:
				drawAll(Meshes.blank, block, meta);
				break;
			case CONCRETE:
				drawAll(Meshes.concrete, block, meta);
				break;
			case GRAPHITE:
				drawAll(ResourceManager.deb_graphite, block, meta);
				break;
			case SHRAPNEL:
				drawAll(Meshes.shrap, block, meta);
				break;
			case CHANNEL_1X:
				draw(Meshes.channel1x, block, meta);
				break;
			case CHANNEL_3X:
				draw(Meshes.channel3x, block, meta);
				break;
			case CONTROL_FRAME:
				draw(Meshes.control_frame, block, meta);
				break;
			case CONTROL_ROD:
				draw(Meshes.control_rod, block, meta);
				break;
		}
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
		if (!(entity instanceof PWRDebrisEntity)) {
			return;
		}
		GL11.glPushMatrix();
		GL11.glTranslated(x, y + 0.125D, z);

		PWRDebrisEntity debris = (PWRDebrisEntity) entity;

		GL11.glRotatef(debris.getEntityId() % 360, 0.0F, 1.0F, 0.0F);
		GL11.glRotatef(debris.lastRot + (debris.rot - debris.lastRot) * partialTicks, 1.0F, 1.0F, 1.0F);

		drawModel(debris.getType(), debris.getBlockResource(), debris.getBlockMeta());

		GL11.glPopMatrix();
	}

	private static void bindTex(ResourceLocation loc) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
	}

	private void draw(IModelCustom mesh, Block block, int meta) {
		bindTex(RenderPWRMeshedWreck.getBlockSideTexture(block, meta, 2));
		mesh.renderPart("SIDE");
		bindTex(RenderPWRMeshedWreck.getBlockSideTexture(block, meta, 1));
		mesh.renderPart("TOP");
	}

	private void drawAll(IModelCustom mesh, Block block, int meta) {
		bindTex(RenderPWRMeshedWreck.getBlockSideTexture(block, meta, 2));
		mesh.renderAll();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return Meshes.channelTop;
	}
}
