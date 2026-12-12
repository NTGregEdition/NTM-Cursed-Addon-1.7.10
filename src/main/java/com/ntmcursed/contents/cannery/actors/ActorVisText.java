package com.ntmcursed.contents.cannery.actors;

import com.hbm.wiaj.JarScript;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

@SideOnly(Side.CLIENT)
public class ActorVisText extends ActorVisBase {
	final String[] texts;
	final float scale;
	final int forceUnicode;

	public ActorVisText(JarScript script, int x, int y, int z, int color, float scale, String... texts) {
		super(script, x, y, z, color);
		this.forceUnicode = -1;
		this.texts = texts;
		this.scale = scale;
	}

	public ActorVisText(JarScript script, int x, int y, int z, int color, float scale, boolean setUnicode, String... texts) {
		super(script, x, y, z, color);
		this.texts = texts;
		this.forceUnicode = setUnicode ? 1 : 0;
		this.scale = scale;
	}

	@Override
	public void renderContents() {
		LeafiaGls.pushMatrix();
		LeafiaGls.translate(0.5F, 0.5F, 0.5F);
		LeafiaGls.rotate((float) script.yaw(), 0, -1, 0);
		LeafiaGls.rotate((float) script.pitch(), -1, 0, 0);
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		boolean unicode = font.getUnicodeFlag();
		if (forceUnicode >= 0) {
			font.setUnicodeFlag(forceUnicode == 1);
		}
		LeafiaGls.scale(1.0D / 16.0D / 2.0D * scale);
		LeafiaGls.rotate(180, 0, 0, 1);
		int lineHeight = 9;
		for (int i = 0; i < texts.length; i++) {
			LeafiaGls.pushMatrix();
			String s = texts[i];
			double offset = (i - (texts.length - 1) / 2.0D) * lineHeight;
			LeafiaGls.translate(-font.getStringWidth(s) / 2.0D, -7.0D / 2.0D + offset, 0);
			font.drawString(s, 0, 0, color);
			LeafiaGls.popMatrix();
		}
		if (forceUnicode >= 0) {
			font.setUnicodeFlag(unicode);
		}
		LeafiaGls.popMatrix();
	}
}
