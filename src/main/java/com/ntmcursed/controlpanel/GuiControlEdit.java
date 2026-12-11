package com.ntmcursed.controlpanel;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

@SideOnly(Side.CLIENT)
public class GuiControlEdit extends GuiContainer {

	public static final ResourceLocation texture = new ResourceLocation(CursedAddon.MODID, "textures/gui/control_panel/gui_placement_back.png");
	public static final List<GuiControlEditHook> EXTRA_HOOKS = new ArrayList<GuiControlEditHook>();

	public float mouseX, mouseY;

	public TileEntityControlPanel control;
	public ContainerControlEdit container;

	public Deque<SubElement> subElementStack = new ArrayDeque<SubElement>();
	public SubElementPlacement placement;
	public SubElementItemChoice choice;
	public SubElementLinker linker;
	public SubElementEventEditor eventEditor;
	public SubElementNodeEditor nodeEditor;
	public SubElementPanelResize panelResize;
	public SubElementItemConfig itemConfig;
	public SubElementVariables variables;

	public Control currentEditControl;
	public ScaledResolution res;

	public boolean isEditMode = false;

	public GuiControlEdit(InventoryPlayer invPlayer, TileEntityControlPanel te) {
		super(new ContainerControlEdit(invPlayer, te));
		this.container = (ContainerControlEdit) this.inventorySlots;
		this.control = te;
		this.xSize = 256;
		this.ySize = 256;
		Minecraft mc = Minecraft.getMinecraft();
		this.res = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
	}

	@Override
	public void onGuiClosed() {
		if (placement != null) placement.onClose();
		if (choice != null) choice.onClose();
		if (linker != null) linker.onClose();
		if (eventEditor != null) eventEditor.onClose();
		if (nodeEditor != null) nodeEditor.onClose();
		if (panelResize != null) panelResize.onClose();
		if (itemConfig != null) itemConfig.onClose();
		if (variables != null) variables.onClose();

		NBTTagCompound tag = new NBTTagCompound();
		control.panel.writeToNBT(tag);
		tag.setString("full_set", "");
		PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(tag, control.xCoord, control.yCoord, control.zCoord));
		control.updateTransform();
		isEditMode = false;
		super.onGuiClosed();
	}

	@Override
	public void setWorldAndResolution(Minecraft mc, int width, int height) {
		this.res = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
		super.setWorldAndResolution(mc, width, height);
	}

	@Override
	public void initGui() {
		super.initGui();
		this.res = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
		this.subElementStack.clear();
		if (this.container != null) {
			this.container.setSlotsEnabled(false);
		}

		placement = new SubElementPlacement(this);
		choice = new SubElementItemChoice(this);
		linker = new SubElementLinker(this);
		eventEditor = new SubElementEventEditor(this);
		nodeEditor = new SubElementNodeEditor(this);
		panelResize = new SubElementPanelResize(this);
		itemConfig = new SubElementItemConfig(this);
		variables = new SubElementVariables(this);

		placement.initGui();
		choice.initGui();
		linker.initGui();
		eventEditor.initGui();
		nodeEditor.initGui();
		panelResize.initGui();
		itemConfig.initGui();
		variables.initGui();

		for (int i = 0; i < EXTRA_HOOKS.size(); i++) {
			EXTRA_HOOKS.get(i).onInitGui(this);
		}

		subElementStack.addFirst(placement);
		placement.enableButtons(true);
	}

	public FontRenderer getFontRenderer() {
		return this.fontRendererObj;
	}

	public void drawHoveringText(List<String> text, int x, int y) {
		this.func_146283_a(text, x, y);
	}

	public int getGuiLeft() {
		return this.guiLeft;
	}

	public int getGuiTop() {
		return this.guiTop;
	}

	public int getXSize() {
		return this.xSize;
	}

	public int getYSize() {
		return this.ySize;
	}

	@SuppressWarnings("unchecked")
	public <T extends GuiButton> T addButton(T buttonIn) {
		this.buttonList.add(buttonIn);
		return buttonIn;
	}

	public int currentButtonId() {
		return this.buttonList.size();
	}

	@SuppressWarnings("unchecked")
	public List<GuiButton> getButtons() {
		return this.buttonList;
	}

	public void returnControlInputToPlayerInventory() {
		if (container.input.getHasStack()) {
			handleMouseClick(container.input, container.input.slotNumber, 0, 1);
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (!subElementStack.isEmpty()) {
			subElementStack.getFirst().drawScreen();
		}
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		int sWidth = res.getScaledWidth();
		int sHeight = res.getScaledHeight();
		this.mouseX = Mouse.getX() * sWidth / (float) this.mc.displayWidth;
		this.mouseY = sHeight - Mouse.getY() * sHeight / (float) this.mc.displayHeight - 1;
		GL11.glColor4f(1F, 1F, 1F, 1F);
		this.mc.getTextureManager().bindTexture(texture);

		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		if (!subElementStack.isEmpty()) {
			subElementStack.getFirst().renderBackground();
		}
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (!subElementStack.isEmpty() && !subElementStack.getFirst().lock) {
			subElementStack.getFirst().actionPerformed(button);
		}
	}

	public void pushElement(SubElement e) {
		if (!subElementStack.isEmpty()) {
			subElementStack.getFirst().enableButtons(false);
			subElementStack.getFirst().onElementClose();
		}
		e.lock = true;
		e.enableButtons(true);
		e.onElementOpen();
		subElementStack.addFirst(e);
	}

	public void popElement() {
		if (subElementStack.isEmpty()) return;
		SubElement e = subElementStack.removeFirst();
		e.enableButtons(false);
		e.onElementClose();
		if (!subElementStack.isEmpty()) {
			subElementStack.getFirst().enableButtons(true);
			subElementStack.getFirst().onElementOpen();
		}
	}

	protected void resetStack() {
		if (!subElementStack.isEmpty()) {
			subElementStack.getFirst().enableButtons(false);
			subElementStack.getFirst().onElementClose();
		}
		subElementStack.clear();
		subElementStack.addFirst(placement);
		placement.enableButtons(true);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode != this.mc.gameSettings.keyBindInventory.getKeyCode()) {
			super.keyTyped(typedChar, keyCode);
		}
		if (!subElementStack.isEmpty()) {
			subElementStack.getFirst().keyTyped(typedChar, keyCode);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		if (!subElementStack.isEmpty()) {
			subElementStack.getFirst().lock = false;
			subElementStack.getFirst().mouseClicked(mouseX, mouseY, mouseButton);
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
		super.mouseMovedOrUp(mouseX, mouseY, state);
		if (state != -1 && !subElementStack.isEmpty()) {
			subElementStack.getFirst().mouseReleased(mouseX, mouseY, state);
		}
	}

	@Override
	public void handleMouseInput() {
		for (int i = 0; i < EXTRA_HOOKS.size(); i++) {
			EXTRA_HOOKS.get(i).onHandleMouseInput(this);
		}
		if (!subElementStack.isEmpty()) {
			subElementStack.getFirst().handleMouseInput();
		}
		super.handleMouseInput();
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (!subElementStack.isEmpty()) {
			subElementStack.getFirst().update();
		}
	}
}
