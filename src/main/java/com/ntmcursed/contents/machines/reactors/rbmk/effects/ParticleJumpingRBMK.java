package com.ntmcursed.contents.machines.reactors.rbmk.effects;

import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.hooks.rbmk.RBMKRenderHooks;
import com.ntmcursed.interfaces.rbmk.IMixinTileEntityRBMKBase;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleJumpingRBMK extends EntityFX {

	private final Block block;
	private Block topBlock;
	private TileEntityRBMKBase rbmk;
	private final BlockPos pos;
	private BlockPos topPos;
	private TileEntitySpecialRenderer renderer;
	private IMixinTileEntityRBMKBase mixin;
	private boolean jumped = false;
	private double lastJump = 0.0D;
	private double newJump = 0.0D;

	public ParticleJumpingRBMK(World world, BlockPos rbmkPos) {
		super(
			world,
			rbmkPos.getX() + 0.5D,
			rbmkPos.getY() + RBMKDials.getColumnHeight(world) - 1,
			rbmkPos.getZ() + 0.5D
		);
		this.pos = rbmkPos;
		this.block = world.getBlock(rbmkPos.getX(), rbmkPos.getY(), rbmkPos.getZ());
		this.topPos = this.pos;
		while (true) {
			Block above = world.getBlock(this.topPos.getX(), this.topPos.getY() + 1, this.topPos.getZ());
			if (above == this.block) {
				this.topPos = new BlockPos(this.topPos.getX(), this.topPos.getY() + 1, this.topPos.getZ());
			} else {
				break;
			}
		}
		this.topBlock = world.getBlock(this.topPos.getX(), this.topPos.getY(), this.topPos.getZ());
		TileEntity te = world.getTileEntity(rbmkPos.getX(), rbmkPos.getY(), rbmkPos.getZ());
		if (te instanceof TileEntityRBMKBase) {
			this.rbmk = (TileEntityRBMKBase) te;
			this.mixin = (IMixinTileEntityRBMKBase) this.rbmk;
			this.renderer = TileEntityRendererDispatcher.instance.getSpecialRenderer(this.rbmk);
		} else {
			this.setDead();
		}
		this.particleMaxAge = 20 * 3;
	}

	@Override
	public int getFXLayer() {
		return 3;
	}

	@Override
	public void onUpdate() {
		if (this.mixin == null || this.rbmk == null || this.rbmk.isInvalid()) {
			this.setDead();
			return;
		}
		this.lastJump = this.newJump;
		this.newJump = this.mixin.leafia$jumpHeight();
		if (!this.jumped) {
			this.particleAge++;
			if (this.particleAge > this.particleMaxAge) {
				this.setDead();
			}
		} else if (this.lastJump <= 0.0D && this.newJump <= 0.0D) {
			this.setDead();
		}
	}

	@Override
	public void renderParticle(Tessellator tes, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
		if (!(this.worldObj.getBlock(this.pos.getX(), this.pos.getY(), this.pos.getZ()) instanceof RBMKBase) || this.rbmk == null || this.rbmk.isInvalid()) {
			this.setDead();
		}
		if (this.isDead) {
			return;
		}
		double jump = this.lastJump + (this.newJump - this.lastJump) * (double) partialTicks;
		if (jump > 0.0D) {
			this.jumped = true;
		}

		Minecraft mc = Minecraft.getMinecraft();
		EntityLivingBase viewer = mc.renderViewEntity;
		double viewX = viewer != null ? viewer.prevPosX + (viewer.posX - viewer.prevPosX) * partialTicks : interpPosX;
		double viewY = viewer != null ? viewer.prevPosY + (viewer.posY - viewer.prevPosY) * partialTicks : interpPosY;
		double viewZ = viewer != null ? viewer.prevPosZ + (viewer.posZ - viewer.prevPosZ) * partialTicks : interpPosZ;

		mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		int height = this.topPos.getY() - this.pos.getY();

		LeafiaGls.pushMatrix();
		LeafiaGls._push();
		LeafiaGls.translate(
			this.pos.getX() - viewX,
			this.pos.getY() - viewY + jump,
			this.pos.getZ() - viewZ
		);
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

		RenderBlocks renderBlocks = new RenderBlocks(this.worldObj);
		try {
			// Render the jumping column top section + lid at world coordinates translated back into local frame.
			LeafiaGls.pushMatrix();
			LeafiaGls.translate(-this.topPos.getX(), -this.topPos.getY() + height, -this.topPos.getZ());
			tes.startDrawingQuads();
			renderBlocks.renderBlockByRenderType(this.topBlock, this.topPos.getX(), this.topPos.getY(), this.topPos.getZ());
			tes.draw();
			LeafiaGls.popMatrix();
		} finally {
			RBMKBase.renderLid = RBMKBase.LID_NONE;
		}

		RenderHelper.enableStandardItemLighting();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		if (this.renderer != null) {
			RBMKRenderHooks.setRenderingJumping(true);
			try {
				this.renderer.renderTileEntityAt(this.rbmk, 0.0D, 0.0D, 0.0D, partialTicks);
			} finally {
				RBMKRenderHooks.setRenderingJumping(false);
			}
		}

		GL11.glDisable(GL11.GL_BLEND);
		LeafiaGls._pop();
		LeafiaGls.popMatrix();
	}
}
