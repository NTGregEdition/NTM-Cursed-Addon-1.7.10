// SPDX-FileCopyrightText: 2025-2026 Leafia
// SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
// SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0

package com.ntmcursed.client.render;

import org.lwjgl.opengl.GL11;

import com.hbm.blocks.ModBlocks;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.dfc.block.CursedBlocks;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Inventory and hand model of every DFC component: the same OBJ model as the placed block, with all frames and arms. Backport of the addon's item renderer. */
public class DfcItemRender extends ItemRenderBase {

	private static final int ATTRIB_BITS = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT;

	private final Item[] items = new Item[8];

	public DfcItemRender() {
		items[DfcComponentRender.KIND_CEMITTER] = Item.getItemFromBlock(CursedBlocks.dfc_cemitter);
		items[DfcComponentRender.KIND_EMITTER] = Item.getItemFromBlock(ModBlocks.dfc_emitter);
		items[DfcComponentRender.KIND_ABSORBER] = Item.getItemFromBlock(ModBlocks.dfc_receiver);
		items[DfcComponentRender.KIND_REINFORCED] = Item.getItemFromBlock(CursedBlocks.dfc_reinforced);
		items[DfcComponentRender.KIND_INJECTOR] = Item.getItemFromBlock(ModBlocks.dfc_injector);
		items[DfcComponentRender.KIND_STABILIZER] = Item.getItemFromBlock(ModBlocks.dfc_stabilizer);
		items[DfcComponentRender.KIND_EXCHANGER] = Item.getItemFromBlock(CursedBlocks.dfc_exchanger);
		items[DfcComponentRender.KIND_PULSER] = Item.getItemFromBlock(CursedBlocks.dfc_pulser);
	}

	/** Every block this renderer draws, for registration. */
	public Block[] blocks() {
		return new Block[] {
				CursedBlocks.dfc_cemitter, ModBlocks.dfc_emitter, ModBlocks.dfc_receiver, CursedBlocks.dfc_reinforced,
				ModBlocks.dfc_injector, ModBlocks.dfc_stabilizer, CursedBlocks.dfc_exchanger, CursedBlocks.dfc_pulser
		};
	}

	@Override
	public void renderInventory() {
		GL11.glTranslated(0.0D, -2.5D, 0.0D);
		GL11.glScaled(5.0D, 5.0D, 5.0D);
	}

	@Override
	public void renderCommonWithStack(ItemStack stack) {

		int kind = -1;
		for(int i = 0; i < items.length; i++) {
			if(items[i] == stack.getItem()) kind = i;
		}
		if(kind < 0) return;

		HFRWavefrontObject model = DfcComponentRender.modelOf(kind);

		GL11.glPushAttrib(ATTRIB_BITS);
		GL11.glScaled(2.0D, 2.0D, 2.0D);
		GL11.glRotated(270.0D, 0.0D, 1.0D, 0.0D);
		GL11.glTranslated(0.0D, 0.5D, 0.0D);
		GL11.glDisable(GL11.GL_CULL_FACE);
		DfcModels.bind(DfcComponentRender.textureOf(kind));

		model.renderPart("Core");
		DfcComponentRender.renderGlow(model, kind, "Core");
		if(kind == DfcComponentRender.KIND_REINFORCED) model.renderPart("Fan");

		if(kind == DfcComponentRender.KIND_STABILIZER) {
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glEnable(GL11.GL_LIGHTING);
			GL11.glAlphaFunc(GL11.GL_ALWAYS, 0.0F);
			model.renderPart("Glass");
			GL11.glDisable(GL11.GL_BLEND);
			DfcComponentRender.renderGlow(model, kind, "Glass");
		}

		if(kind == DfcComponentRender.KIND_PULSER) {
			GL11.glColor3f(0.0F, 0.0F, 0.0F);
			model.renderPart("Neon");
			GL11.glColor3f(1.0F, 1.0F, 1.0F);
		}

		GL11.glPushMatrix();
		for(int i = 0; i < 4; i++) {
			model.renderPart("Arm");
			DfcComponentRender.renderGlow(model, kind, "Arm");
			GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
			if(kind == DfcComponentRender.KIND_PULSER) model.renderPart("ArmLaser");
		}
		GL11.glPopMatrix();

		model.renderPart("Frame");
		GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
		model.renderPart("Frame");
		GL11.glRotatef(-180.0F, 0.0F, 1.0F, 0.0F);
		model.renderPart("Frame");
		GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
		GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
		model.renderPart("Frame");
		GL11.glRotatef(-180.0F, 1.0F, 0.0F, 0.0F);
		model.renderPart("Frame");

		GL11.glPopAttrib();
	}
}
