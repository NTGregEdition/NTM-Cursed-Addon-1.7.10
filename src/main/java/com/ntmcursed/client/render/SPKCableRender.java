package com.ntmcursed.client.render;

import org.lwjgl.opengl.GL11;

import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.spk.ISPKConnector;
import com.ntmcursed.spk.SPKCableTE;
import com.ntmcursed.spk.SPKCableTE.EffectLink;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Draws the SPK cable: straight pieces, or a core with arms and an arc to the next corner or receiver in line. Backport of SPKCableRender. */
public class SPKCableRender extends TileEntitySpecialRenderer {

	private static final HFRWavefrontObject MODEL = new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, "models/leafia/cable_spk.obj"));
	private static final ResourceLocation TEX = new ResourceLocation(CursedAddon.MODID, "textures/blocks/leafia/cable_spk.png");
	private static final double OFFSET = 3.0D / 16.0D;

	public static class ItemRender extends ItemRenderBase {

		@Override
		public void renderInventory() {
			GL11.glScaled(30.0D / 1.4D, 30.0D / 1.4D, 30.0D / 1.4D);
		}

		@Override
		public void renderNonInv() {
			GL11.glScaled(4.0D, 4.0D, 4.0D);
		}

		@Override
		public void renderCommon() {
			GL11.glScaled(0.5D, 0.5D, 0.5D);
			Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
			MODEL.renderPart("Core");
			MODEL.renderPart("posX");
			MODEL.renderPart("posZ");
			MODEL.renderPart("negX");
			MODEL.renderPart("negZ");
			int seed = (int) (Minecraft.getMinecraft().theWorld.getTotalWorldTime() % 1000L);
			ForgeDirection[] horizontals = {ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH, ForgeDirection.WEST};
			for(ForgeDirection look : horizontals) {
				GL11.glPushMatrix();
				GL11.glTranslated(look.offsetX * OFFSET, 0.0D, look.offsetZ * OFFSET);
				double length = 0.5D - OFFSET;
				DfcBeam.draw(look.offsetX * length, 0.0D, look.offsetZ * length, DfcBeam.Wave.RANDOM, DfcBeam.Type.SOLID, 0x64001e, 0x9A9A9A, seed, (int) (length * 5), 1.0F / 16.0F, 2, 0.666F / 16.0F);
				GL11.glPopMatrix();
			}
		}
	}

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {

		SPKCableTE te = (SPKCableTE) tile;
		World world = te.getWorldObj();
		if(te.getBlockType() != CursedBlocks.spk_cable) return;

		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_CULL_FACE);
		bindTexture(TEX);

		boolean pX = world.getTileEntity(te.xCoord + 1, te.yCoord, te.zCoord) instanceof ISPKConnector;
		boolean nX = world.getTileEntity(te.xCoord - 1, te.yCoord, te.zCoord) instanceof ISPKConnector;
		boolean pY = world.getTileEntity(te.xCoord, te.yCoord + 1, te.zCoord) instanceof ISPKConnector;
		boolean nY = world.getTileEntity(te.xCoord, te.yCoord - 1, te.zCoord) instanceof ISPKConnector;
		boolean pZ = world.getTileEntity(te.xCoord, te.yCoord, te.zCoord + 1) instanceof ISPKConnector;
		boolean nZ = world.getTileEntity(te.xCoord, te.yCoord, te.zCoord - 1) instanceof ISPKConnector;
		te.pX = pX;
		te.pY = pY;
		te.pZ = pZ;
		te.nX = nX;
		te.nY = nY;
		te.nZ = nZ;
		te.isCorner = false;

		if(pX && nX && !pY && !nY && !pZ && !nZ)
			MODEL.renderPart("CX");
		else if(!pX && !nX && pY && nY && !pZ && !nZ)
			MODEL.renderPart("CY");
		else if(!pX && !nX && !pY && !nY && pZ && nZ)
			MODEL.renderPart("CZ");
		else {
			te.isCorner = true;
			MODEL.renderPart("Core");
			if(pX) MODEL.renderPart("posX");
			if(nX) MODEL.renderPart("negX");
			if(pY) MODEL.renderPart("posY");
			if(nY) MODEL.renderPart("negY");
			if(pZ) MODEL.renderPart("negZ");
			if(nZ) MODEL.renderPart("posZ");

			int seed = (int) (world.getTotalWorldTime() % 1000L);
			for(EffectLink link : te.links) {
				if(link.link == null || !link.emit) continue;
				double dx = link.link.getX() - te.xCoord;
				double dy = link.link.getY() - te.yCoord;
				double dz = link.link.getZ() - te.zCoord;
				double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
				ForgeDirection look = link.direction;
				double length = distance - OFFSET * (link.nonCable ? 1 : 2);
				GL11.glPushMatrix();
				GL11.glTranslated(look.offsetX * OFFSET, look.offsetY * OFFSET, look.offsetZ * OFFSET);
				DfcBeam.draw(look.offsetX * length, look.offsetY * length, look.offsetZ * length, DfcBeam.Wave.RANDOM, DfcBeam.Type.SOLID, 0x64001e, 0x9A9A9A, seed, (int) (distance * 5), 1.0F / 16.0F, 2, 0.666F / 16.0F);
				GL11.glPopMatrix();
			}
		}

		GL11.glPopMatrix();
	}
}
