package com.ntmcursed.contents.machines.processing.solblaster;

import com.hbm.blocks.BlockDummyable;
import com.hbm.items.ModItems;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class SolBlasterRender extends TileEntitySpecialRenderer {
	public static final HFRWavefrontObject mdl = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/crafting/solblaster/solblaster.obj"));
	public static final ResourceLocation charge = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/crafting/solblaster/charge.png");
	public static final ResourceLocation door = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/crafting/solblaster/door.png");
	public static final ResourceLocation alt = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/decoration/doors/reactordoor/reactordoor.png");
	public static final ResourceLocation stain = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/crafting/solblaster/stain.png");
	public static final ResourceLocation solid = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");
	public static final ResourceLocation chem = new ResourceLocation("hbm", "textures/models/machines/chemical_plant.png");
	public static final ResourceLocation conc = new ResourceLocation("hbm", "textures/blocks/brick_concrete.png");
	public static final ResourceLocation ducr = new ResourceLocation("hbm", "textures/blocks/brick_ducrete.png");

	private static void bind(ResourceLocation loc) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(loc);
	}

	public static class SolBlasterItemRender extends ItemRenderBase {
		@Override
		public void renderInventory() {
			GL11.glTranslated(0.0D, -2.5D, 0.0D);
			GL11.glScaled(2.2D, 2.2D, 2.2D);
		}

		@Override
		public void renderNonInv() {
			GL11.glTranslated(0.0D, -0.5D, 0.0D);
			GL11.glScaled(0.5D, 0.5D, 0.5D);
		}

		@Override
		public void renderCommon() {
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			bind(chem);
			mdl.renderPart("Base");
			mdl.renderPart("Frame");
			bind(door);
			mdl.renderPart("Door");
			bind(alt);
			mdl.renderPart("DoorAlt");
			mdl.renderPart("Handle");
			bind(conc);
			mdl.renderPart("Containment");
			bind(ducr);
			mdl.renderPart("ContainmentInside");
			bind(stain);
			boolean prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
			GL11.glEnable(GL11.GL_BLEND);
			OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
			mdl.renderPart("Stain");
			if (!prevBlend) {
				GL11.glDisable(GL11.GL_BLEND);
			}
			bind(solid);
			GL11.glColor3f(0.0F, 0.0F, 0.0F);
			mdl.renderPart("SolidBlack");
			GL11.glColor3f((float) Math.pow(0.104514, 0.5), (float) Math.pow(0.110955F, 0.5), (float) Math.pow(0.108075F, 0.5));
			mdl.renderPart("Hemisphere");
			mdl.renderPart("Tower");
			GL11.glColor3f(1.0F, 1.0F, 1.0F);
			bind(charge);
			mdl.renderPart("Charge1");
			mdl.renderPart("Charge2");
			mdl.renderPart("Charge3");
			mdl.renderPart("Charge4");
		}
	}

	private boolean checkForItem(SolBlasterTE te, Item item, int slot) {
		return te.slots[slot] != null && te.slots[slot].getItem() == item;
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile instanceof SolBlasterTE)) return;
		SolBlasterTE te = (SolBlasterTE) tile;

		GL11.glPushMatrix();
		boolean prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		switch (te.getBlockMetadata() - BlockDummyable.offset) {
			case 2:
				GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 4:
				GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 3:
				GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
				break;
			case 5:
				GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
				break;
		}
		bindTexture(chem);
		mdl.renderPart("Base");
		mdl.renderPart("Frame");
		{
			float r = (te.prevDoorPos + (te.doorPos - te.prevDoorPos) * partialTicks) / (float) SolBlasterTE.doorDuration;
			GL11.glPushMatrix();
			GL11.glTranslated(-0.625D, 1.125D, 1.0D);
			GL11.glRotatef(-135.0F * r, 0.0F, 1.0F, 0.0F);
			GL11.glTranslated(0.625D, -1.125D, -1.0D);
			bindTexture(door);
			mdl.renderPart("Door");
			bindTexture(alt);
			mdl.renderPart("DoorAlt");
			GL11.glTranslated(0.0D, 1.688D, 0.0D);
			GL11.glRotatef(1080.0F * r, 0.0F, 0.0F, 1.0F);
			GL11.glTranslated(0.0D, -1.688D, 0.0D);
			mdl.renderPart("Handle");
			GL11.glPopMatrix();
		}
		bindTexture(conc);
		mdl.renderPart("Containment");
		bindTexture(ducr);
		mdl.renderPart("ContainmentInside");
		bindTexture(solid);
		GL11.glColor3f(0.0F, 0.0F, 0.0F);
		mdl.renderPart("SolidBlack");
		GL11.glColor3f((float) Math.pow(0.104514, 0.5), (float) Math.pow(0.110955F, 0.5), (float) Math.pow(0.108075F, 0.5));
		mdl.renderPart("Hemisphere");
		mdl.renderPart("Tower");
		for (int i = 1; i <= 4; i++) {
			if (checkForItem(te, ModItems.early_explosive_lenses, i) || checkForItem(te, ModItems.explosive_lenses, i)) {
				mdl.renderPart("Cover" + i);
			}
		}
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
		bindTexture(charge);
		for (int i = 1; i <= 4; i++) {
			if (checkForItem(te, ModItems.early_explosive_lenses, i) || checkForItem(te, ModItems.explosive_lenses, i)) {
				mdl.renderPart("Charge" + i);
			}
		}
		bindTexture(stain);
		{
			GL11.glEnable(GL11.GL_BLEND);
			OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
			mdl.renderPart("Stain");
			if (!prevBlend) {
				GL11.glDisable(GL11.GL_BLEND);
			}
		}
		GL11.glPopMatrix();
	}
}
