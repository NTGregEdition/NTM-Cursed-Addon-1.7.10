package com.ntmcursed.dev.gui;

import com.hbm.inventory.gui.GuiInfoContainer;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiLabel;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import javax.annotation.Nullable;
import java.util.Iterator;

@SideOnly(Side.CLIENT)
public abstract class GuiContainerLeafia extends GuiInfoContainer {
	protected Slot hoveredSlot;
	protected Slot clickedSlot;
	protected boolean isRightMouseClick;
	protected ItemStack draggedStack = null;
	protected int touchUpX;
	protected int touchUpY;
	protected Slot returningStackDestSlot;
	protected long returningStackTime;
	protected ItemStack returningStack = null;
	protected Slot currentDragTargetSlot;
	protected long dragItemDropDelay;
	protected int dragSplittingLimit;
	protected int dragSplittingButton;
	protected boolean ignoreMouseUp;
	protected int dragSplittingRemnant;
	public long lastClickTime;
	protected Slot lastClickSlot;
	public int lastClickButton;
	public boolean clickDown = false;
	public boolean doubleClick;
	protected ItemStack shiftClickedSlot = null;
	protected GuiButton leafiaSelectedButton;

	protected void drawTexturedModalByFiaRect(FiaUIRect rect, int tx, int ty) {
		drawTexturedModalRect(rect.guiLeft + rect.x, rect.guiTop + rect.y, tx, ty, rect.w, rect.h);
	}

	public GuiContainerLeafia(Container inventorySlotsIn) {
		super(inventorySlotsIn);
		this.ignoreMouseUp = true;
	}

	protected void superDrawScreen(int mouseX, int mouseY, float partialTicks) {
		for (int i = 0; i < this.buttonList.size(); ++i) {
			((GuiButton) this.buttonList.get(i)).drawButton(this.mc, mouseX, mouseY);
		}
		for (int j = 0; j < this.labelList.size(); ++j) {
			((GuiLabel) this.labelList.get(j)).func_146159_a(this.mc, mouseX, mouseY);
		}
	}

	protected Slot preDrawSlot(int i) {
		return (Slot) this.inventorySlots.inventorySlots.get(i);
	}

	protected void postDrawSlot(int i, Slot slot) {
	}

	protected void detectSlotHover(Slot slot, int mouseX, int mouseY) {
		if (this.isMouseOverSlot(slot, mouseX, mouseY) && slot.func_111238_b()) {
			this.hoveredSlot = slot;
			drawSlotHighlight(slot);
		}
	}

	protected void drawSlotHighlight(Slot slot) {
		int slotX = slot.xDisplayPosition;
		int slotY = slot.yDisplayPosition;
		LeafiaGls._push();
		LeafiaGls.disableLighting();
		LeafiaGls.disableDepth();
		LeafiaGls.colorMask(true, true, true, false);
		this.drawGradientRect(slotX, slotY, slotX + 16, slotY + 16, -2130706433, -2130706433);
		LeafiaGls.colorMask(true, true, true, true);
		LeafiaGls._pop();
	}

	protected void drawSlots(int mouseX, int mouseY) {
		this.hoveredSlot = null;
		for (int index = 0; index < this.inventorySlots.inventorySlots.size(); ++index) {
			Slot slot = preDrawSlot(index);

			if (slot.func_111238_b()) {
				this.drawSlot(slot, slot.xDisplayPosition, slot.yDisplayPosition);
			}

			detectSlotHover(slot, mouseX, mouseY);
			postDrawSlot(index, slot);
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		int i = this.guiLeft;
		int j = this.guiTop;
		this.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		superDrawScreen(mouseX, mouseY, partialTicks);
		RenderHelper.enableGUIStandardItemLighting();
		GL11.glPushMatrix();
		GL11.glTranslatef((float) i, (float) j, 0.0F);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

		drawSlots(mouseX, mouseY);

		GL11.glDisable(GL11.GL_LIGHTING);
		this.drawGuiContainerForegroundLayer(mouseX, mouseY);
		GL11.glEnable(GL11.GL_LIGHTING);
		InventoryPlayer inventoryplayer = this.mc.thePlayer.inventory;
		ItemStack itemstack = this.draggedStack == null ? inventoryplayer.getItemStack() : this.draggedStack;

		if (itemstack != null) {
			int offsetX = 8;
			int offsetY = this.draggedStack == null ? 8 : 16;
			String s = null;

			if (this.draggedStack != null && this.isRightMouseClick) {
				itemstack = itemstack.copy();
				itemstack.stackSize = MathHelper.ceiling_float_int((float) itemstack.stackSize / 2.0F);
			} else if (this.field_147007_t && this.field_147008_s.size() > 1) {
				itemstack = itemstack.copy();
				itemstack.stackSize = this.dragSplittingRemnant;

				if (itemstack.stackSize == 0) {
					s = "" + EnumChatFormatting.YELLOW + "0";
				}
			}

			this.drawItemStack(itemstack, mouseX - i - offsetX, mouseY - j - offsetY, s);
		}

		if (this.returningStack != null) {
			float f = (float) (Minecraft.getSystemTime() - this.returningStackTime) / 100.0F;

			if (f >= 1.0F) {
				f = 1.0F;
				this.returningStack = null;
			}

			int dx = this.returningStackDestSlot.xDisplayPosition - this.touchUpX;
			int dy = this.returningStackDestSlot.yDisplayPosition - this.touchUpY;
			int drawX = this.touchUpX + (int) ((float) dx * f);
			int drawY = this.touchUpY + (int) ((float) dy * f);
			this.drawItemStack(this.returningStack, drawX, drawY, null);
		}

		GL11.glPopMatrix();
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		RenderHelper.enableStandardItemLighting();
	}

	protected void renderHoveredToolTip(int mouseX, int mouseY) {
		if (this.mc.thePlayer.inventory.getItemStack() == null && this.hoveredSlot != null && this.hoveredSlot.getHasStack()) {
			this.renderToolTip(this.hoveredSlot.getStack(), mouseX, mouseY);
		}
	}

	@Override
	protected void drawItemStack(ItemStack stack, int x, int y, String altText) {
		GL11.glTranslatef(0.0F, 0.0F, 32.0F);
		this.zLevel = 200.0F;
		itemRender.zLevel = 200.0F;
		FontRenderer font = null;
		if (stack != null) {
			font = stack.getItem().getFontRenderer(stack);
		}
		if (font == null) {
			font = this.fontRendererObj;
		}
		itemRender.renderItemAndEffectIntoGUI(font, this.mc.getTextureManager(), stack, x, y);
		itemRender.renderItemOverlayIntoGUI(font, this.mc.getTextureManager(), stack, x, y - (this.draggedStack == null ? 0 : 8), altText);
		this.zLevel = 0.0F;
		itemRender.zLevel = 0.0F;
	}

	protected void drawSlot(Slot slotIn, int x, int y) {
		ItemStack itemstack = slotIn.getStack();
		boolean flag = false;
		boolean flag1 = slotIn == this.clickedSlot && this.draggedStack != null && !this.isRightMouseClick;
		ItemStack itemstack1 = this.mc.thePlayer.inventory.getItemStack();
		String s = null;

		if (slotIn == this.clickedSlot && this.draggedStack != null && this.isRightMouseClick && itemstack != null) {
			itemstack = itemstack.copy();
			itemstack.stackSize /= 2;
		} else if (this.field_147007_t && this.field_147008_s.contains(slotIn) && itemstack1 != null) {
			if (this.field_147008_s.size() == 1) {
				return;
			}

			if (Container.func_94527_a(slotIn, itemstack1, true) && this.inventorySlots.canDragIntoSlot(slotIn)) {
				itemstack = itemstack1.copy();
				flag = true;
				Container.func_94525_a(this.field_147008_s, this.dragSplittingLimit, itemstack, slotIn.getStack() == null ? 0 : slotIn.getStack().stackSize);
				int k = Math.min(itemstack.getMaxStackSize(), slotIn.getSlotStackLimit());

				if (itemstack.stackSize > k) {
					s = EnumChatFormatting.YELLOW.toString() + k;
					itemstack.stackSize = k;
				}
			} else {
				this.field_147008_s.remove(slotIn);
				this.updateDragSplitting();
			}
		}

		this.zLevel = 100.0F;
		itemRender.zLevel = 100.0F;

		if (itemstack == null && slotIn.func_111238_b()) {
			IIcon iicon = slotIn.getBackgroundIconIndex();

			if (iicon != null) {
				GL11.glDisable(GL11.GL_LIGHTING);
				GL11.glEnable(GL11.GL_BLEND);
				this.mc.getTextureManager().bindTexture(slotIn.getBackgroundIconTexture());
				this.drawTexturedModelRectFromIcon(x, y, iicon, 16, 16);
				GL11.glDisable(GL11.GL_BLEND);
				GL11.glEnable(GL11.GL_LIGHTING);
				flag1 = true;
			}
		}

		if (!flag1) {
			if (flag) {
				drawRect(x, y, x + 16, y + 16, -2130706433);
			}

			GL11.glEnable(GL11.GL_DEPTH_TEST);
			itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), itemstack, x, y);
			itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), itemstack, x, y, s);
		}

		itemRender.zLevel = 0.0F;
		this.zLevel = 0.0F;
	}

	protected void updateDragSplitting() {
		ItemStack itemstack = this.mc.thePlayer.inventory.getItemStack();

		if (itemstack != null && this.field_147007_t) {
			if (this.dragSplittingLimit == 2) {
				this.dragSplittingRemnant = itemstack.getMaxStackSize();
			} else {
				this.dragSplittingRemnant = itemstack.stackSize;

				for (Iterator it = this.field_147008_s.iterator(); it.hasNext(); ) {
					Slot slot = (Slot) it.next();
					ItemStack itemstack1 = itemstack.copy();
					ItemStack itemstack2 = slot.getStack();
					int i = itemstack2 == null ? 0 : itemstack2.stackSize;
					Container.func_94525_a(this.field_147008_s, this.dragSplittingLimit, itemstack1, i);
					int j = Math.min(itemstack1.getMaxStackSize(), slot.getSlotStackLimit());

					if (itemstack1.stackSize > j) {
						itemstack1.stackSize = j;
					}

					this.dragSplittingRemnant -= itemstack1.stackSize - i;
				}
			}
		}
	}

	@Override
	public Slot getSlotAtPosition(int x, int y) {
		for (int i = 0; i < this.inventorySlots.inventorySlots.size(); ++i) {
			Slot slot = (Slot) this.inventorySlots.inventorySlots.get(i);

			if (this.isMouseOverSlot(slot, x, y) && slot.func_111238_b()) {
				return slot;
			}
		}

		return null;
	}

	protected void superMouseClicked(int mouseX, int mouseY, int mouseButton) {
		if (mouseButton == 0) {
			for (int i = 0; i < this.buttonList.size(); ++i) {
				GuiButton guibutton = (GuiButton) this.buttonList.get(i);

				if (guibutton.mousePressed(this.mc, mouseX, mouseY)) {
					GuiScreenEvent.ActionPerformedEvent.Pre event = new GuiScreenEvent.ActionPerformedEvent.Pre(this, guibutton, this.buttonList);
					if (MinecraftForge.EVENT_BUS.post(event)) {
						break;
					}
					guibutton = event.button;
					this.leafiaSelectedButton = guibutton;
					guibutton.func_146113_a(this.mc.getSoundHandler());
					this.actionPerformed(guibutton);
					if (this.equals(this.mc.currentScreen)) {
						MinecraftForge.EVENT_BUS.post(new GuiScreenEvent.ActionPerformedEvent.Post(this, event.button, this.buttonList));
					}
				}
			}
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		clickDown = true;
		superMouseClicked(mouseX, mouseY, mouseButton);
		boolean flag = mouseButton == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100;
		Slot slot = this.getSlotAtPosition(mouseX, mouseY);
		long i = Minecraft.getSystemTime();
		this.doubleClick = this.lastClickSlot == slot && i - this.lastClickTime < 250L && this.lastClickButton == mouseButton;
		this.ignoreMouseUp = false;

		if (mouseButton == 0 || mouseButton == 1 || flag) {
			int j = this.guiLeft;
			int k = this.guiTop;
			boolean flag1 = this.hasClickedOutside(mouseX, mouseY, j, k);
			if (slot != null) {
				flag1 = false;
			}
			int l = -1;

			if (slot != null) {
				l = slot.slotNumber;
			}

			if (flag1) {
				l = -999;
			}

			if (this.mc.gameSettings.touchscreen && flag1 && this.mc.thePlayer.inventory.getItemStack() == null) {
				this.mc.displayGuiScreen((GuiScreen) null);
				return;
			}

			if (l != -1) {
				if (this.mc.gameSettings.touchscreen) {
					if (slot != null && slot.getHasStack()) {
						this.clickedSlot = slot;
						this.draggedStack = null;
						this.isRightMouseClick = mouseButton == 1;
					} else {
						this.clickedSlot = null;
					}
				} else if (!this.field_147007_t) {
					if (this.mc.thePlayer.inventory.getItemStack() == null) {
						if (mouseButton == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
							this.handleMouseClick(slot, l, mouseButton, 3);
						} else {
							boolean flag2 = l != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));
							int clicktype = 0;

							if (flag2) {
								this.shiftClickedSlot = slot != null && slot.getHasStack() ? slot.getStack().copy() : null;
								clicktype = 1;
							} else if (l == -999) {
								clicktype = 4;
							}

							this.handleMouseClick(slot, l, mouseButton, clicktype);
						}

						this.ignoreMouseUp = true;
					} else {
						this.field_147007_t = true;
						this.dragSplittingButton = mouseButton;
						this.field_147008_s.clear();

						if (mouseButton == 0) {
							this.dragSplittingLimit = 0;
						} else if (mouseButton == 1) {
							this.dragSplittingLimit = 1;
						} else if (mouseButton == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
							this.dragSplittingLimit = 2;
						}
					}
				}
			}
		}

		this.lastClickSlot = slot;
		this.lastClickTime = i;
		this.lastClickButton = mouseButton;
	}

	protected boolean hasClickedOutside(int mouseX, int mouseY, int left, int top) {
		return mouseX < left || mouseY < top || mouseX >= left + this.xSize || mouseY >= top + this.ySize;
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
		Slot slot = this.getSlotAtPosition(mouseX, mouseY);
		ItemStack itemstack = this.mc.thePlayer.inventory.getItemStack();

		if (this.clickedSlot != null && this.mc.gameSettings.touchscreen) {
			if (clickedMouseButton == 0 || clickedMouseButton == 1) {
				if (this.draggedStack == null) {
					if (slot != this.clickedSlot && this.clickedSlot.getStack() != null) {
						this.draggedStack = this.clickedSlot.getStack().copy();
					}
				} else if (this.draggedStack.stackSize > 1 && slot != null && Container.func_94527_a(slot, this.draggedStack, false)) {
					long i = Minecraft.getSystemTime();

					if (this.currentDragTargetSlot == slot) {
						if (i - this.dragItemDropDelay > 500L) {
							this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, 0);
							this.handleMouseClick(slot, slot.slotNumber, 1, 0);
							this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, 0);
							this.dragItemDropDelay = i + 750L;
							--this.draggedStack.stackSize;
						}
					} else {
						this.currentDragTargetSlot = slot;
						this.dragItemDropDelay = i;
					}
				}
			}
		} else if (this.field_147007_t && slot != null && itemstack != null && (itemstack.stackSize > this.field_147008_s.size() || this.dragSplittingLimit == 2) && Container.func_94527_a(slot, itemstack, true) && slot.isItemValid(itemstack) && this.inventorySlots.canDragIntoSlot(slot)) {
			this.field_147008_s.add(slot);
			this.updateDragSplitting();
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
		if (state >= 0) {
			this.mouseReleased(mouseX, mouseY, state);
		}
	}

	protected void superMouseReleased(int mouseX, int mouseY, int state) {
		if (this.leafiaSelectedButton != null && state == 0) {
			this.leafiaSelectedButton.mouseReleased(mouseX, mouseY);
			this.leafiaSelectedButton = null;
		}
	}

	protected void mouseReleased(int mouseX, int mouseY, int state) {
		clickDown = false;
		superMouseReleased(mouseX, mouseY, state);
		Slot slot = this.getSlotAtPosition(mouseX, mouseY);
		int i = this.guiLeft;
		int j = this.guiTop;
		boolean flag = this.hasClickedOutside(mouseX, mouseY, i, j);
		if (slot != null) {
			flag = false;
		}
		int k = -1;

		if (slot != null) {
			k = slot.slotNumber;
		}

		if (flag) {
			k = -999;
		}

		if (this.doubleClick && slot != null && state == 0 && this.inventorySlots.func_94530_a(null, slot)) {
			if (isShiftKeyDown()) {
				if (this.shiftClickedSlot != null) {
					for (int idx = 0; idx < this.inventorySlots.inventorySlots.size(); idx++) {
						Slot slot2 = (Slot) this.inventorySlots.inventorySlots.get(idx);
						if (slot2 != null && slot2.canTakeStack(this.mc.thePlayer) && slot2.getHasStack() && slot2.inventory == slot.inventory && Container.func_94527_a(slot2, this.shiftClickedSlot, true)) {
							this.handleMouseClick(slot2, slot2.slotNumber, state, 1);
						}
					}
				}
			} else {
				this.handleMouseClick(slot, k, state, 6);
			}

			this.doubleClick = false;
			this.lastClickTime = 0L;
		} else {
			if (this.field_147007_t && this.dragSplittingButton != state) {
				this.field_147007_t = false;
				this.field_147008_s.clear();
				this.ignoreMouseUp = true;
				return;
			}

			if (this.ignoreMouseUp) {
				this.ignoreMouseUp = false;
				return;
			}

			if (this.clickedSlot != null && this.mc.gameSettings.touchscreen) {
				if (state == 0 || state == 1) {
					if (this.draggedStack == null && slot != this.clickedSlot) {
						this.draggedStack = this.clickedSlot.getStack();
					}

					boolean flag2 = Container.func_94527_a(slot, this.draggedStack, false);

					if (k != -1 && this.draggedStack != null && flag2) {
						this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, state, 0);
						this.handleMouseClick(slot, k, 0, 0);

						if (this.mc.thePlayer.inventory.getItemStack() == null) {
							this.returningStack = null;
						} else {
							this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, state, 0);
							this.touchUpX = mouseX - i;
							this.touchUpY = mouseY - j;
							this.returningStackDestSlot = this.clickedSlot;
							this.returningStack = this.draggedStack;
							this.returningStackTime = Minecraft.getSystemTime();
						}
					} else if (this.draggedStack != null) {
						this.touchUpX = mouseX - i;
						this.touchUpY = mouseY - j;
						this.returningStackDestSlot = this.clickedSlot;
						this.returningStack = this.draggedStack;
						this.returningStackTime = Minecraft.getSystemTime();
					}

					this.draggedStack = null;
					this.clickedSlot = null;
				}
			} else if (this.field_147007_t && !this.field_147008_s.isEmpty()) {
				this.handleMouseClick(null, -999, Container.func_94534_d(0, this.dragSplittingLimit), 5);

				for (Iterator it = this.field_147008_s.iterator(); it.hasNext(); ) {
					Slot slot1 = (Slot) it.next();
					this.handleMouseClick(slot1, slot1.slotNumber, Container.func_94534_d(1, this.dragSplittingLimit), 5);
				}

				this.handleMouseClick(null, -999, Container.func_94534_d(2, this.dragSplittingLimit), 5);
			} else if (this.mc.thePlayer.inventory.getItemStack() != null) {
				if (state == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
					this.handleMouseClick(slot, k, state, 3);
				} else {
					boolean flag1 = k != -999 && (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54));

					if (flag1) {
						this.shiftClickedSlot = slot != null && slot.getHasStack() ? slot.getStack().copy() : null;
					}

					this.handleMouseClick(slot, k, state, flag1 ? 1 : 0);
				}
			}
		}

		if (this.mc.thePlayer.inventory.getItemStack() == null) {
			this.lastClickTime = 0L;
		}

		this.field_147007_t = false;
	}

	@Override
	public boolean isMouseOverSlot(Slot slotIn, int mouseX, int mouseY) {
		return this.isPointInRegion(slotIn.xDisplayPosition, slotIn.yDisplayPosition, 16, 16, mouseX, mouseY);
	}

	protected boolean isPointInRegion(int rectX, int rectY, int rectWidth, int rectHeight, int pointX, int pointY) {
		return this.func_146978_c(rectX, rectY, rectWidth, rectHeight, pointX, pointY);
	}

	@Override
	protected boolean func_146978_c(int rectX, int rectY, int rectWidth, int rectHeight, int pointX, int pointY) {
		int i = this.guiLeft;
		int j = this.guiTop;
		pointX -= i;
		pointY -= j;
		return pointX >= rectX - 1 && pointX < rectX + rectWidth + 1 && pointY >= rectY - 1 && pointY < rectY + rectHeight + 1;
	}

	@Override
	protected void handleMouseClick(Slot slotIn, int slotId, int mouseButton, int type) {
		if (slotIn != null) {
			slotId = slotIn.slotNumber;
		}
		this.mc.playerController.windowClick(this.inventorySlots.windowId, slotId, mouseButton, type, this.mc.thePlayer);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			this.mc.thePlayer.closeScreen();
		}

		this.checkHotbarKeys(keyCode);

		if (this.hoveredSlot != null && this.hoveredSlot.getHasStack()) {
			if (keyCode == this.mc.gameSettings.keyBindPickBlock.getKeyCode()) {
				this.handleMouseClick(this.hoveredSlot, this.hoveredSlot.slotNumber, 0, 3);
			} else if (keyCode == this.mc.gameSettings.keyBindDrop.getKeyCode()) {
				this.handleMouseClick(this.hoveredSlot, this.hoveredSlot.slotNumber, isCtrlKeyDown() ? 1 : 0, 4);
			}
		}
	}

	@Override
	protected boolean checkHotbarKeys(int keyCode) {
		if (this.mc.thePlayer.inventory.getItemStack() == null && this.hoveredSlot != null) {
			for (int i = 0; i < 9; ++i) {
				if (keyCode == this.mc.gameSettings.keyBindsHotbar[i].getKeyCode()) {
					this.handleMouseClick(this.hoveredSlot, this.hoveredSlot.slotNumber, i, 2);
					return true;
				}
			}
		}

		return false;
	}

	@Nullable
	public Slot getSlotUnderMouse() {
		return this.hoveredSlot;
	}
}
