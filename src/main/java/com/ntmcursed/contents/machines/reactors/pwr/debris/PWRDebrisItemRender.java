package com.ntmcursed.contents.machines.reactors.pwr.debris;

import com.hbm.render.item.ItemRenderBase;
import com.ntmcursed.contents.machines.reactors.pwr.debris.PWRDebrisEntity.DebrisType;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class PWRDebrisItemRender extends ItemRenderBase {

	private RenderPWRDebris associate = null;

	@Override
	public void renderInventory() {
		GL11.glTranslated(0.0D, 2.0D, 0.0D);
		GL11.glScaled(18.0D, 18.0D, 18.0D);
	}

	@Override
	public void renderNonInv() {
		GL11.glScaled(2.5D, 2.5D, 2.5D);
	}

	@Override
	public void renderCommonWithStack(ItemStack itemStackIn) {
		if (itemStackIn == null || !(itemStackIn.getItem() instanceof PWRDebrisItem)) {
			return;
		}
		if (associate == null) {
			associate = new RenderPWRDebris();
		}
		DebrisType type = ((PWRDebrisItem) itemStackIn.getItem()).type;

		LeafiaGls._push();
		LeafiaGls.pushMatrix();
		LeafiaGls.enableCull();

		LeafiaGls.rotate(180.0F, 0.0F, 1.0F, 0.0F);
		LeafiaGls.rotate(30.0F, 1.0F, 0.0F, 1.0F);

		NBTTagCompound nbt = itemStackIn.getTagCompound();
		if (nbt != null && nbt.hasKey("block")) {
			associate.drawModel(type, nbt.getString("block"), nbt.getInteger("meta"));
		} else {
			String fallbackBlock;
			switch (type) {
				case SHRAPNEL:
					fallbackBlock = "hbm:tile.block_thorium";
					break;
				case BLANK:
					fallbackBlock = "minecraft:glass";
					break;
				case CONCRETE:
				default:
					fallbackBlock = "hbm:tile.brick_concrete";
					break;
			}
			associate.drawModel(type, fallbackBlock, 0);
		}

		LeafiaGls.popMatrix();
		LeafiaGls._pop();
	}
}
