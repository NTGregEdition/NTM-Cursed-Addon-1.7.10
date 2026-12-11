package com.ntmcursed.mixin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.machine.CoreComponent;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.util.i18n.I18nUtil;
import com.ntmcursed.CursedConfig;
import com.ntmcursed.dfc.IDfcCoolant;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

/** Shows the coolant tanks of boosters and absorbers when looking at them. */
@Mixin(value = CoreComponent.class, remap = false)
public abstract class MixinCoreComponent implements ILookOverlay {

	@Override
	@SideOnly(Side.CLIENT)
	public void printHook(RenderGameOverlayEvent.Pre event, World world, int x, int y, int z) {

		if(CursedConfig.disableAddonDFC) return;

		TileEntity te = world.getTileEntity(x, y, z);
		if(!(te instanceof IDfcCoolant)) return;

		IDfcCoolant coolant = (IDfcCoolant) te;
		List<String> text = new ArrayList<>();
		text.add(dfc$tankLine(EnumChatFormatting.GREEN + "-> ", coolant.dfcCoolantIn()));
		text.add(dfc$tankLine(EnumChatFormatting.RED + "<- ", coolant.dfcCoolantOut()));
		text.addAll(Arrays.asList(I18nUtil.resolveKey("info.dfc.cooling").split("\\$")));

		ILookOverlay.printGeneric(event, I18nUtil.resolveKey(((CoreComponent) (Object) this).getUnlocalizedName() + ".name"), 0xFFFF00, 0x404000, text);
	}

	@SideOnly(Side.CLIENT)
	private static String dfc$tankLine(String arrow, FluidTank tank) {
		return arrow + EnumChatFormatting.RESET + tank.getTankType().getLocalizedName() + ": " + tank.getFill() + "/" + tank.getMaxFill() + "mB";
	}
}
