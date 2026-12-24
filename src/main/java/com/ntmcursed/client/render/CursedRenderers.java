package com.ntmcursed.client.render;

import com.hbm.items.machine.ItemCatalyst;
import com.hbm.tileentity.machine.TileEntityCore;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.tileentity.machine.TileEntityCoreInjector;
import com.hbm.tileentity.machine.TileEntityCoreReceiver;
import com.hbm.tileentity.machine.TileEntityCoreStabilizer;
import com.ntmcursed.controlpanel.TileEntityControlPanel;
import com.ntmcursed.controlpanel.client.RenderControlPanel;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.debris.AbsorberShrapnelEntity;
import com.ntmcursed.dfc.tile.TileCEmitter;
import com.ntmcursed.dfc.tile.TileExchanger;
import com.ntmcursed.dfc.tile.TilePulser;
import com.ntmcursed.render.LCERenderSpinnyLight;
import com.ntmcursed.spk.SPKCableTE;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.MinecraftForgeClient;

/** Binds the addon's renderers. Must run after NTM bound its own, which are kept for when the DFC rework is switched off. */
@SideOnly(Side.CLIENT)
public final class CursedRenderers {

	private CursedRenderers() { }

	public static void register() {

		bindOptionalSpinnyLight();

		replaceComponent(TileEntityCoreEmitter.class);
		replaceComponent(TileEntityCoreReceiver.class);
		replaceComponent(TileEntityCoreInjector.class);
		replaceComponent(TileEntityCoreStabilizer.class);

		ClientRegistry.bindTileEntitySpecialRenderer(TilePulser.class, new DfcComponentRender(null));
		ClientRegistry.bindTileEntitySpecialRenderer(TileExchanger.class, new DfcComponentRender(null));
		ClientRegistry.bindTileEntitySpecialRenderer(TileCEmitter.class, new DfcComponentRender(null));

		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCore.class, new DfcCoreRender(original(TileEntityCore.class)));

		ClientRegistry.bindTileEntitySpecialRenderer(SPKCableTE.class, new SPKCableRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(CursedBlocks.spk_cable), new SPKCableRender.ItemRender());

		RenderingRegistry.registerEntityRenderingHandler(AbsorberShrapnelEntity.class, new AbsorberShrapnelRender());
		RenderingRegistry.registerBlockHandler(new DiverterRender());
		RenderingRegistry.registerBlockHandler(new ControlTorchRender());

		CatalystBarRender catalysts = new CatalystBarRender();
		for(Object item : Item.itemRegistry) if(item instanceof ItemCatalyst) MinecraftForgeClient.registerItemRenderer((Item) item, catalysts);

		DfcItemRender items = new DfcItemRender();
		for(Block block : items.blocks()) MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(block), items);

		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityControlPanel.class, new RenderControlPanel());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(CursedBlocks.control_panel_custom), new RenderControlPanel.ItemRender());
	}

	@SuppressWarnings("unchecked")
	private static void bindOptionalSpinnyLight() {
		// Stock HBM 1.7.10 lacks TileEntitySpinnyLight; bind lazily if a fork/addon provides it at runtime.
		try {
			Class<?> cls = Class.forName("com.hbm.tileentity.deco.TileEntitySpinnyLight");
			if(TileEntity.class.isAssignableFrom(cls)) {
				ClientRegistry.bindTileEntitySpecialRenderer((Class<? extends TileEntity>) cls, new LCERenderSpinnyLight());
			}
		} catch(ClassNotFoundException ignored) {
		}
	}

	private static void replaceComponent(Class<? extends TileEntity> type) {
		ClientRegistry.bindTileEntitySpecialRenderer(type, new DfcComponentRender(original(type)));
	}

	private static TileEntitySpecialRenderer original(Class<? extends TileEntity> type) {
		return (TileEntitySpecialRenderer) TileEntityRendererDispatcher.instance.mapSpecialRenderers.get(type);
	}
}
