package com.ntmcursed.contents.machines.processing.solblaster.container;

import com.hbm.items.ModItems;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.machines.processing.solblaster.SolBlasterTE;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class SolBlasterGUI extends LCEGuiInfoContainer {
	private final SolBlasterTE te;
	public static final ResourceLocation rsc = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/machines/crafting/solblaster/gui.png");

	public SolBlasterGUI(EntityPlayer player, SolBlasterTE te) {
		super(new SolBlasterContainer(player, te));
		this.xSize = 176;
		this.ySize = 227;
		this.te = te;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		super.renderHoveredToolTip(mouseX, mouseY);
	}

	private boolean checkForItem(Item item, int slot) {
		return te.slots[slot] != null && te.slots[slot].getItem() == item;
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = this.te.hasCustomInventoryName() ? this.te.getInventoryName() : I18n.format(this.te.getName());
		this.fontRendererObj.drawString(name, 124 - this.fontRendererObj.getStringWidth(name) / 2, 47, 4210752);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(rsc);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		boolean core = checkForItem(ModItems.solinium_core, 0);
		boolean[] lens = new boolean[4];
		for (int i = 0; i < 4; i++) {
			lens[i] = checkForItem(ModItems.early_explosive_lenses, i + 1) || checkForItem(ModItems.explosive_lenses, i + 1);
			int x = (i % 2) * 23;
			int y = (i / 2) * 23;
			if (lens[i]) {
				drawTexturedModalRect(guiLeft + 8 + x, guiTop + 8 + y, 176 + x, y, 23, 23);
			}
		}
		if (core && lens[0] && lens[1] && lens[2] && lens[3]) {
			drawTexturedModalRect(guiLeft + 53, guiTop + 86, 176, 46, 16, 16);
		}
	}
}
