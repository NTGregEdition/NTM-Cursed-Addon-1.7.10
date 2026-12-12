package com.ntmcursed.contents.machines.reactors.pwr;

import com.ntmcursed.contents.machines.reactors.pwr.blocks.components.terminal.PWRTerminalTE;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

import javax.annotation.Nullable;

/**
 * Decouples {@link PWRTerminalTE} GUI/Container opening from {@code PWRTerminalContainer} and
 * {@code PWRTerminalUI} owned by Worker 2C ({@code pwr/container/*}).
 */
public interface IPWRUiBridge {

	@Nullable
	Container provideTerminalContainer(InventoryPlayer playerInventory, PWRTerminalTE terminal, PWRData core);

	@Nullable
	@SideOnly(Side.CLIENT)
	Object provideTerminalGui(InventoryPlayer playerInventory, PWRTerminalTE terminal, PWRData core);
}
