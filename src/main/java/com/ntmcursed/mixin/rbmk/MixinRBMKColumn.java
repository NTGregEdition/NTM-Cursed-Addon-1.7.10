package com.ntmcursed.mixin.rbmk;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole.ColumnType;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole.RBMKColumn;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = RBMKColumn.class, remap = false)
public class MixinRBMKColumn {

	@Shadow public ColumnType type;
	@Shadow public NBTTagCompound data;

	@SideOnly(Side.CLIENT)
	@Inject(method = "getFancyStats", at = @At("RETURN"), require = 1, remap = false)
	private void leafia$onGetFancyStats(CallbackInfoReturnable<List<String>> cir) {
		if (this.type == ColumnType.CONTROL_AUTO && this.data != null && this.data.getBoolean("leafia_scrammed")) {
			List<String> stats = cir.getReturnValue();
			if (stats != null) {
				stats.add(EnumChatFormatting.GOLD + "Rod is shut off");
			}
		}
	}
}
