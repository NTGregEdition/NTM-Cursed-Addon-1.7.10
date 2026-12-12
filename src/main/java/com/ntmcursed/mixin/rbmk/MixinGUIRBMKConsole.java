package com.ntmcursed.mixin.rbmk;

import com.hbm.inventory.gui.GUIRBMKConsole;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole.ColumnType;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole.RBMKColumn;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(value = GUIRBMKConsole.class, remap = false)
public class MixinGUIRBMKConsole extends GuiScreen {

	@Shadow @Final private TileEntityRBMKConsole console;
	@Shadow protected int guiLeft;
	@Shadow protected int guiTop;
	@Shadow @Final private static ResourceLocation texture;

	@Unique private static final ResourceLocation leafia$additions =
		new ResourceLocation(CursedAddon.MODID, "textures/gui/reactors/rbmk_console_additions.png");

	@Inject(
		method = {"mouseClicked", "func_73864_a"},
		at = @At(
			value = "FIELD",
			target = "Lcom/hbm/inventory/gui/GUIRBMKConsole;lastPress:J",
			opcode = Opcodes.PUTFIELD,
			remap = false
		),
		require = 1,
		remap = false
	)
	private void leafia$onMouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
		NBTTagCompound control = new NBTTagCompound();
		control.setBoolean("fuckingstopalldamnautocontrolrods", true);
		PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(control, console.xCoord, console.yCoord, console.zCoord));
	}

	@Inject(method = "drawGuiContainerBackgroundLayer", at = @At("TAIL"), require = 1, remap = false)
	private void leafia$onDrawGuiContainerBackgroundLayer(float interp, int mX, int mY, CallbackInfo ci) {
		final int bX = 86;
		final int bY = 11;
		final int size = 10;
		LeafiaGls.color(1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(leafia$additions);
		for (int i = 0; i < console.columns.length; i++) {
			RBMKColumn col = console.columns[i];
			if (col == null) {
				continue;
			}
			int x = bX + size * (i % 15);
			int y = bY + size * (i / 15);
			if (col.type == ColumnType.CONTROL_AUTO && col.data != null && col.data.getBoolean("leafia_scrammed")) {
				drawTexturedModalRect(guiLeft + x, guiTop + y, 0, 0, size, size);
			}
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
	}
}
