package com.ntmcursed.contents.building.doors.renderers;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.tileentity.door.IRenderDoors;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.building.doors.AddonDoorDecl;
import com.ntmcursed.contents.building.doors.special.reactor_door.ReactorDoorTE;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

import java.nio.DoubleBuffer;
import java.util.HashMap;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class ReactorDoorRender implements IRenderDoors {

	public static final ReactorDoorRender INSTANCE = new ReactorDoorRender();
	public static final HFRWavefrontObject MDL = new HFRWavefrontObject(
			new ResourceLocation(CursedAddon.MODID, "models/decoration/doors/reactordoor/reactordoorfinal.obj"));
	public static final ResourceLocation FALLBACK_TEX = new ResourceLocation("hbm", "textures/blocks/brick_concrete.png");
	private static final Map<String, ResourceLocation> BLOCK_TEX_CACHE = new HashMap<String, ResourceLocation>();

	public static ResourceLocation getBlockTextureLocation(Block block, int meta) {
		if (block == null) return FALLBACK_TEX;
		IIcon icon = block.getIcon(2, meta);
		if (icon == null) icon = block.getIcon(0, meta);
		if (icon == null) return FALLBACK_TEX;

		String iconName = icon.getIconName();
		if (iconName == null || iconName.isEmpty()) return FALLBACK_TEX;

		ResourceLocation cached = BLOCK_TEX_CACHE.get(iconName);
		if (cached != null) return cached;

		String domain = "minecraft";
		String path = iconName;
		int colon = iconName.indexOf(':');
		if (colon >= 0) {
			domain = iconName.substring(0, colon);
			path = iconName.substring(colon + 1);
		}
		ResourceLocation candidate = new ResourceLocation(domain, "textures/blocks/" + path + ".png");
		try {
			Minecraft.getMinecraft().getResourceManager().getResource(candidate);
			BLOCK_TEX_CACHE.put(iconName, candidate);
			return candidate;
		} catch (Exception ignored) {
			BLOCK_TEX_CACHE.put(iconName, FALLBACK_TEX);
			return FALLBACK_TEX;
		}
	}

	public static class ReactorDoorItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -3.5D, 0.0D);
			GL11.glScaled(3.5D, 3.5D, 3.5D);
		}

		@Override
		public void renderCommon() {
			GL11.glRotated(90.0D, 0.0D, 1.0D, 0.0D);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			Minecraft.getMinecraft().getTextureManager().bindTexture(FALLBACK_TEX);
			MDL.renderPart("FrameA");
			MDL.renderPart("FrameB");
			Minecraft.getMinecraft().getTextureManager().bindTexture(AddonDoorDecl.REACTOR_DOOR.getCyclingSkins());
			MDL.renderAllExcept("FrameA", "FrameB");
			GL11.glShadeModel(GL11.GL_FLAT);
		}
	}

	@Override
	public void render(TileEntityDoorGeneric te, DoubleBuffer bufForClipping) {
		GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
		GL11.glTranslated(0.0D, 0.0D, -0.5D);

		if (te instanceof ReactorDoorTE) {
			ReactorDoorTE reac = (ReactorDoorTE) te;
			ForgeDirection face = ForgeDirection.getOrientation(te.getBlockMetadata() - 10);

			int lightA = te.getWorldObj().getLightBrightnessForSkyBlocks(
					te.xCoord + face.offsetX, te.yCoord + face.offsetY, te.zCoord + face.offsetZ, 0);
			int lxA = lightA & 0xFFFF;
			int lyA = (lightA >> 16) & 0xFFFF;

			int lightB = te.getWorldObj().getLightBrightnessForSkyBlocks(
					te.xCoord - face.offsetX * 2, te.yCoord - face.offsetY * 2, te.zCoord - face.offsetZ * 2, 0);
			int lxB = lightB & 0xFFFF;
			int lyB = (lightB >> 16) & 0xFFFF;

			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lxA, lyA);
			Minecraft.getMinecraft().getTextureManager().bindTexture(getBlockTextureLocation(reac.skinA, reac.metaA));
			MDL.renderPart("FrameA");

			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lxB, lyB);
			Minecraft.getMinecraft().getTextureManager().bindTexture(getBlockTextureLocation(reac.skinB, reac.metaB));
			MDL.renderPart("FrameB");
		} else {
			Minecraft.getMinecraft().getTextureManager().bindTexture(FALLBACK_TEX);
			MDL.renderPart("FrameA");
			MDL.renderPart("FrameB");
		}

		Minecraft.getMinecraft().getTextureManager().bindTexture(AddonDoorDecl.REACTOR_DOOR.getSkinFromIndex(te.getSkinIndex()));
		MDL.renderPart("Wall");

		double handleRatio = 0.0D;
		double doorRatio = 0.0D;
		if (te.state == TileEntityDoorGeneric.STATE_OPEN) {
			handleRatio = 1.0D;
			doorRatio = 1.0D;
		}
		if (te.currentAnimation != null) {
			handleRatio = IRenderDoors.getRelevantTransformation("HANDLE", te.currentAnimation)[1];
			doorRatio = IRenderDoors.getRelevantTransformation("DOOR", te.currentAnimation)[1];
		}

		GL11.glTranslated(-0.625D, 0.0D, 0.5D);
		GL11.glRotatef((float) (-140.0D * doorRatio), 0.0F, 1.0F, 0.0F);
		GL11.glTranslated(0.625D, 0.0D, -0.5D);
		MDL.renderPart("Door");

		GL11.glTranslated(0.0D, 1.0625D, 0.0D);
		GL11.glRotatef((float) (-90.0D * handleRatio), 0.0F, 0.0F, 1.0F);
		GL11.glTranslated(0.0D, -1.0625D, 0.0D);
		MDL.renderPart("Handle");
	}
}
