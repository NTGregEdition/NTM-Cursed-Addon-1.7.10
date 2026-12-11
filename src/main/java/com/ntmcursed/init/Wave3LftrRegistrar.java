package com.ntmcursed.init;

import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.main.MainRegistry;
import com.hbm.main.NEIConfig;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.contents.machines.reactors.lftr.components.arbitrary.MSRArbitraryBlock;
import com.ntmcursed.contents.machines.reactors.lftr.components.arbitrary.MSRArbitraryRender;
import com.ntmcursed.contents.machines.reactors.lftr.components.arbitrary.MSRArbitraryTE;
import com.ntmcursed.contents.machines.reactors.lftr.components.control.MSRControlBlock;
import com.ntmcursed.contents.machines.reactors.lftr.components.control.MSRControlExtension;
import com.ntmcursed.contents.machines.reactors.lftr.components.control.MSRControlExtensionRender;
import com.ntmcursed.contents.machines.reactors.lftr.components.control.MSRControlRender;
import com.ntmcursed.contents.machines.reactors.lftr.components.control.MSRControlTE;
import com.ntmcursed.contents.machines.reactors.lftr.components.ejector.MSREjectorBlock;
import com.ntmcursed.contents.machines.reactors.lftr.components.ejector.MSREjectorTE;
import com.ntmcursed.contents.machines.reactors.lftr.components.element.MSRElementBlock;
import com.ntmcursed.contents.machines.reactors.lftr.components.element.MSRElementTE;
import com.ntmcursed.contents.machines.reactors.lftr.components.plug.MSRPlugBlock;
import com.ntmcursed.contents.machines.reactors.lftr.components.plug.MSRPlugTE;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.SaltSeparatorBlock;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.SaltSeparatorRender;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.SaltSeparatorTE;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.recipes.SaltSeparatorNEIHandler;
import com.ntmcursed.contents.machines.reactors.lftr.processing.separator.recipes.SaltSeparatorRecipes;
import com.ntmcursed.eventbuses.LeafiaClientListener;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.function.BiConsumer;

/** Registrar for Wave 2E / Early Wave 3A LFTR (MSR) reactor components and the Salt Fuel Separation Plant. */
public final class Wave3LftrRegistrar {
	public static Block element;
	public static Block plug;
	public static Block control;
	public static Block extension;
	public static Block arbitrary;
	public static Block ejector;
	public static Block salt_separator;

	private static boolean tooltipHookRegistered = false;

	private Wave3LftrRegistrar() {
	}

	public static void preInit() {
		float generalHardness = 5.0F;

		element = new MSRElementBlock(Material.iron, "msr_element")
			.setCreativeTab(MainRegistry.machineTab)
			.setHardness(generalHardness);
		plug = new MSRPlugBlock(Material.iron, "msr_plug")
			.setCreativeTab(MainRegistry.machineTab)
			.setHardness(generalHardness);
		control = new MSRControlBlock(Material.iron, "msr_control")
			.setCreativeTab(MainRegistry.machineTab)
			.setHardness(generalHardness);
		extension = new MSRControlExtension(Material.iron, "msr_control_extension")
			.setCreativeTab(MainRegistry.machineTab)
			.setHardness(generalHardness);
		arbitrary = new MSRArbitraryBlock(Material.iron, "msr_arbitrary")
			.setCreativeTab(MainRegistry.machineTab)
			.setHardness(generalHardness);
		ejector = new MSREjectorBlock(Material.iron, "msr_ejector")
			.setCreativeTab(MainRegistry.machineTab)
			.setHardness(generalHardness);
		salt_separator = new SaltSeparatorBlock(Material.iron, "salt_separator")
			.setHardness(5.0F)
			.setResistance(20.0F)
			.setCreativeTab(MainRegistry.machineTab);

		GameRegistry.registerBlock(element, ItemBlockBase.class, "msr_element");
		GameRegistry.registerBlock(plug, ItemBlockBase.class, "msr_plug");
		GameRegistry.registerBlock(control, ItemBlockBase.class, "msr_control");
		GameRegistry.registerBlock(extension, ItemBlockBase.class, "msr_control_extension");
		GameRegistry.registerBlock(arbitrary, ItemBlockBase.class, "msr_arbitrary");
		GameRegistry.registerBlock(ejector, ItemBlockBase.class, "msr_ejector");
		GameRegistry.registerBlock(salt_separator, ItemBlockBase.class, "salt_separator");

		GameRegistry.registerTileEntity(SaltSeparatorTE.class, "salt_separator_te");
		GameRegistry.registerTileEntity(MSRArbitraryTE.class, "lftr_arbitrary_te");
		GameRegistry.registerTileEntity(MSRControlTE.class, "lftr_control_te");
		GameRegistry.registerTileEntity(MSREjectorTE.class, "lftr_ejector_te");
		GameRegistry.registerTileEntity(MSRElementTE.class, "lftr_element_te");
		GameRegistry.registerTileEntity(MSRPlugTE.class, "lftr_plug_te");
	}

	public static void init() {
		if (!SerializableRecipe.recipeHandlers.contains(SaltSeparatorRecipes.INSTANCE)) {
			SerializableRecipe.recipeHandlers.add(SaltSeparatorRecipes.INSTANCE);
		}
	}

	public static void postInit() {
		if (SaltSeparatorRecipes.INSTANCE.recipeOrderedList.isEmpty()) {
			SaltSeparatorRecipes.INSTANCE.registerDefaults();
		}
	}

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		MSRControlBlock.renderID = RenderingRegistry.getNextAvailableRenderId();
		RenderingRegistry.registerBlockHandler(MSRControlBlock.renderID, new MSRControlRender());

		MSRControlExtension.renderID = RenderingRegistry.getNextAvailableRenderId();
		RenderingRegistry.registerBlockHandler(MSRControlExtension.renderID, new MSRControlExtensionRender());

		ClientRegistry.bindTileEntitySpecialRenderer(MSRArbitraryTE.class, new MSRArbitraryRender());
		ClientRegistry.bindTileEntitySpecialRenderer(SaltSeparatorTE.class, new SaltSeparatorRender());
		MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(salt_separator), new SaltSeparatorRender.SaltSeparatorItemRender());

		if (!tooltipHookRegistered) {
			tooltipHookRegistered = true;
			LeafiaClientListener.HandlerClient.TOOLTIP_HOOKS.add(new BiConsumer<ItemTooltipEvent, Block>() {
				@Override
				public void accept(ItemTooltipEvent event, Block block) {
					if (block instanceof MSRArbitraryBlock
							|| block instanceof MSRPlugBlock
							|| block instanceof MSREjectorBlock
							|| block instanceof MSRElementBlock) {
						event.toolTip.add(EnumChatFormatting.GRAY + "[" + I18nUtil.resolveKey("trait.leafia.component.lftr") + "]");
						event.toolTip.add(EnumChatFormatting.GRAY + "-::" + EnumChatFormatting.WHITE + I18nUtil.resolveKey("trait.leafia.component.lftr.desc"));
					}
				}
			});
		}
	}

	@SideOnly(Side.CLIENT)
	@Optional.Method(modid = "NotEnoughItems")
	public static void registerNEI() {
		NEIConfig.registerHandler(new SaltSeparatorNEIHandler());
	}
}
