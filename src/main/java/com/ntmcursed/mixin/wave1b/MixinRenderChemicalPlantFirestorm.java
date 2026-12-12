package com.ntmcursed.mixin.wave1b;

import com.hbm.render.tileentity.RenderChemicalPlant;
import com.ntmcursed.dev.firestorm.IFirestormTE;
import com.ntmcursed.hooks.wave1b.Wave1BClientBridge;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(value = RenderChemicalPlant.class, remap = false)
public class MixinRenderChemicalPlantFirestorm {
	@Inject(
		method = {"renderTileEntityAt", "func_147500_a"},
		at = @At(
			value = "FIELD",
			target = "Lcom/hbm/main/ResourceManager;chemical_plant:Lnet/minecraftforge/client/model/IModelCustom;",
			opcode = Opcodes.GETSTATIC,
			ordinal = 0,
			shift = At.Shift.BEFORE,
			remap = false
		),
		cancellable = true,
		require = 1
	)
	private void leafia$onRenderDestroyed(TileEntity tile, double x, double y, double z, float partialTicks, CallbackInfo ci) {
		if (tile instanceof IFirestormTE && ((IFirestormTE) tile).isDestroyed()) {
			Wave1BClientBridge.INSTANCE.renderChemDestroyed();
			GL11.glShadeModel(GL11.GL_FLAT);
			GL11.glPopMatrix();
			ci.cancel();
		}
	}
}
