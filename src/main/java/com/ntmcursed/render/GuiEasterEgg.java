package com.ntmcursed.render;

import com.ntmcursed.net.CursedSoundNames;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Random;

@SideOnly(Side.CLIENT)
public class GuiEasterEgg extends GuiScreen {

	public ISound music;
	private long startTimestamp;
	private long timeRemaining;
	private final Random rand = new Random();

	public static final ResourceLocation bg = new ResourceLocation("textures/blocks/bedrock.png");

	public static ISound loopedMusic(String soundLoc) {
		return new LoopedMusicSound(new ResourceLocation(soundLoc));
	}

	private static final class LoopedMusicSound extends MovingSound {
		LoopedMusicSound(ResourceLocation location) {
			super(location);
			this.repeat = true;
			this.field_147665_h = 0;
			this.volume = 1.0F;
			this.field_147663_c = 1.0F;
			this.field_147666_i = ISound.AttenuationType.NONE;
		}

		@Override
		public void update() {
		}
	}

	public GuiEasterEgg() {
		this.startTimestamp = System.currentTimeMillis();
	}

	@Override
	public void onGuiClosed() {
		if (music != null) {
			mc.getSoundHandler().stopSound(music);
		}
		super.onGuiClosed();
	}

	@Override
	public void initGui() {
		if (music == null) {
			music = loopedMusic(CursedSoundNames.BGM013_50);
			mc.getSoundHandler().playSound(music);
		}
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		// Intentionally blocks ESC dismissal until the 22s timer expires
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		super.drawScreen(mouseX, mouseY, partialTicks);
		String msg = "remove1.7.10";
		int leng = fontRendererObj.getStringWidth(msg);
		if (leng > 0) {
			for (int i = 0; i <= width / leng; i++) {
				for (int j = 0; j <= height / 10; j++) {
					int brightness = 100 + rand.nextInt(156);
					fontRendererObj.drawString(msg, i * leng, j * 10, brightness << 16);
				}
			}
		}
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(width / 2.0D, height / 2.0D, 0);
		LeafiaGls.scale(2);
		timeRemaining = (startTimestamp + 22000L) - System.currentTimeMillis();
		String countdown = Integer.toString((int) Math.ceil(timeRemaining / 1000.0D));
		LeafiaGls.translate(-fontRendererObj.getStringWidth(countdown) / 2.0D, -4, 0);
		LeafiaGls.translate(rand.nextGaussian(), rand.nextGaussian(), 0);
		fontRendererObj.drawStringWithShadow(countdown, 0, 0, 0xFF0000);
		LeafiaGls.popMatrix();
		if (timeRemaining <= 0) {
			mc.displayGuiScreen(null);
		}
	}

	@Override
	public void drawBackground(int tint) {
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		Tessellator tessellator = Tessellator.instance;
		this.mc.getTextureManager().bindTexture(bg);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		float f = 32.0F;
		tessellator.startDrawingQuads();
		tessellator.setColorRGBA(64, 64, 64, 255);
		tessellator.addVertexWithUV(0.0D, this.height, 0.0D, 0.0D, this.height / f + tint);
		tessellator.addVertexWithUV(this.width, this.height, 0.0D, this.width / f, this.height / f + tint);
		tessellator.addVertexWithUV(this.width, 0.0D, 0.0D, this.width / f, tint);
		tessellator.addVertexWithUV(0.0D, 0.0D, 0.0D, 0.0D, tint);
		tessellator.draw();
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		super.actionPerformed(button);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}
}
