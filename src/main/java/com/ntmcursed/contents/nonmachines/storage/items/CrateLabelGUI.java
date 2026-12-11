package com.ntmcursed.contents.nonmachines.storage.items;

import com.hbm.tileentity.machine.storage.TileEntityCrateBase;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.dev.gui.LCEGuiInfoContainer;
import com.ntmcursed.interfaces.building.IMixinTileEntityCrate;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class CrateLabelGUI extends LCEGuiInfoContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation(CursedAddon.MODID, "textures/gui/crate_labelling.png");
	private static final ResourceLocation SOLID = new ResourceLocation(CursedAddon.MODID, "textures/solid.png");

	private final TileEntityCrateBase entity;
	private final Block crateBlock;
	private final int crateMeta;
	private final GuiTextField[] fields = new GuiTextField[4];
	private final int horizontalIndex;

	public CrateLabelGUI(InventoryPlayer invPlayer, TileEntityCrateBase entity, Block crateBlock, int crateMeta, int horizontalIndex) {
		super(new CrateLabelContainer(invPlayer, entity));
		this.entity = entity;
		this.xSize = 176;
		this.ySize = 185;
		this.crateBlock = crateBlock;
		this.crateMeta = crateMeta;
		this.horizontalIndex = Math.floorMod(horizontalIndex, 4);
	}

	private int verticalIndex() {
		return Math.floorMod(1 - horizontalIndex, 4);
	}

	@Override
	public void initGui() {
		super.initGui();
		IMixinTileEntityCrate mixin = (IMixinTileEntityCrate) entity;
		fields[0] = new GuiTextField(fontRendererObj, guiLeft + 61, guiTop + 26 - 5, 54, 5);
		fields[0].setText(mixin.leafia$verticalLabels()[verticalIndex()]);
		fields[1] = new GuiTextField(fontRendererObj, guiLeft + 61, guiTop + 16 + (70 - 16) / 2 - 9 - 2, 54, 5);
		fields[1].setText(mixin.leafia$upperLabel());
		fields[3] = new GuiTextField(fontRendererObj, guiLeft + 61, guiTop + 16 + (70 - 16) / 2 + 9 - 2, 54, 5);
		fields[3].setText(mixin.leafia$lowerLabel());
		fields[2] = new GuiTextField(fontRendererObj, guiLeft + 61 + 18, guiTop + 16 + (70 - 16) / 2 - 2, 54 - 18, 5);
		fields[2].setMaxStringLength(2);
		fields[2].setText(mixin.leafia$middleLabel());
	}

	@Override
	protected void mouseClicked(int x, int y, int button) {
		super.mouseClicked(x, y, button);
		for (GuiTextField field : fields) {
			field.mouseClicked(x, y, button);
		}
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		boolean handled = false;
		IMixinTileEntityCrate mixin = (IMixinTileEntityCrate) entity;
		int maxW = fontRendererObj.getStringWidth("handle with care");
		for (int index = 0; index < fields.length; index++) {
			GuiTextField field = fields[index];
			if (field.textboxKeyTyped(typedChar, keyCode)) {
				handled = true;
			}
			while (fontRendererObj.getStringWidth(field.getText()) > maxW && !field.getText().isEmpty()) {
				field.setText(field.getText().substring(0, field.getText().length() - 1));
			}
			if (index == 0) {
				mixin.leafia$verticalLabels()[verticalIndex()] = field.getText();
			} else if (index == 1) {
				mixin.leafia$setUpperLabel(field.getText());
			} else if (index == 2) {
				mixin.leafia$setMiddleLabel(field.getText());
			} else if (index == 3) {
				mixin.leafia$setLowerLabel(field.getText());
			}
		}
		if (!handled) {
			super.keyTyped(typedChar, keyCode);
		} else {
			mixin.generateSyncPacket().__sendToServer();
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String name = I18nUtil.resolveKey("gui.label_crate");
		this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
		this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		this.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (crateBlock != null) {
			IIcon icon = crateBlock.getIcon(2, crateMeta);
			if (icon != null) {
				Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
				Tessellator tess = Tessellator.instance;
				tess.startDrawingQuads();
				tess.addVertexWithUV(guiLeft + 71, guiTop + 26 + 34, zLevel, icon.getMinU(), icon.getMaxV());
				tess.addVertexWithUV(guiLeft + 71 + 34, guiTop + 26 + 34, zLevel, icon.getMaxU(), icon.getMaxV());
				tess.addVertexWithUV(guiLeft + 71 + 34, guiTop + 26, zLevel, icon.getMaxU(), icon.getMinV());
				tess.addVertexWithUV(guiLeft + 71, guiTop + 26, zLevel, icon.getMinU(), icon.getMinV());
				tess.draw();
			}
		}

		for (int index = 0; index < fields.length; index++) {
			GuiTextField field = fields[index];
			if (mouseX >= field.xPosition && mouseX < field.xPosition + field.width
					&& mouseY >= field.yPosition && mouseY < field.yPosition + field.height) {
				Minecraft.getMinecraft().getTextureManager().bindTexture(SOLID);
				LeafiaGls.enableBlend();
				LeafiaGls.color(1.0F, 1.0F, 1.0F, 0.35F);
				drawTexturedModalRect(field.xPosition, field.yPosition, 0, 0, field.width, field.height);
				LeafiaGls.disableBlend();
			}

			LeafiaGls.color(1.0F, 1.0F, 1.0F, 1.0F);
			LeafiaGls.pushMatrix();
			LeafiaGls.translate(field.xPosition + field.width / 2.0F, field.yPosition + field.height / 2.0F, 0.0F);
			LeafiaGls.scale(0.5D, 0.5D, 1.0D);
			fontRendererObj.drawString(
					field.getText(),
					-fontRendererObj.getStringWidth(field.getText()) / 2,
					-4,
					index == 0 ? 4210752 : 0xFFFFFF
			);
			LeafiaGls.popMatrix();
		}
	}
}
