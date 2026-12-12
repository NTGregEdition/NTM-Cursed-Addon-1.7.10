package com.ntmcursed.contents.gear.combat.guns.am_rifle;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.render.item.weapon.sedna.ItemRenderWeaponBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.transformer.LeafiaGls;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * 1.7.10 Sedna item renderer for {@link AMRifle} with lazy OBJ loading.
 */
@SideOnly(Side.CLIENT)
public class AMRifleRender extends ItemRenderWeaponBase {
	private static final ResourceLocation MODEL_LOC = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/weapons/am_rifle/am_rifle.obj");
	public static final ResourceLocation tex = new ResourceLocation(CursedAddon.MODID, "textures/_integrated/weapons/am_rifle/am_rifle.png");
	private static HFRWavefrontObject mdl;

	public static HFRWavefrontObject getModel() {
		if (mdl == null) {
			mdl = new HFRWavefrontObject(MODEL_LOC);
		}
		return mdl;
	}

	@Override
	protected float getTurnMagnitude(ItemStack stack) {
		return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.25F;
	}

	@Override
	public float getViewFOV(ItemStack stack, float fov) {
		float aimingProgress = ItemGunBaseNT.prevAimingProgress
				+ (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
		AMRifle.isADS = aimingProgress == 1.0F;
		return fov * (1.0F - aimingProgress * (hasScope(stack) ? 7.0F / 8.0F : 0.2F));
	}

	@Override
	public void setupFirstPerson(ItemStack stack) {
		LeafiaGls.translate(0.0F, 0.0F, 0.875F);

		float offset = 0.8F;
		if (hasScope(stack)) {
			standardAimingTransform(stack,
					-1.5F * offset, -1.5F * offset, 2.5F * offset,
					0.0D, -8.375D / 8.0D, 1.2D);
		} else {
			standardAimingTransform(stack,
					-1.5F * offset, -1.5F * offset, 2.5F * offset,
					0.0D, -7.25D / 8.0D, 1.0D);
		}
	}

	@Override
	public void renderFirstPerson(ItemStack stack) {
		if (hasScope(stack) && ItemGunBaseNT.prevAimingProgress == 1.0F && ItemGunBaseNT.aimingProgress == 1.0F) {
			return;
		}
		HFRWavefrontObject model = getModel();
		ItemGunBaseNT gun = (ItemGunBaseNT) stack.getItem();
		Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
		double scale = 0.3125D;
		LeafiaGls.scale(scale, scale, scale);

		double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
		double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
		double[] charge = HbmAnimations.getRelevantTransformation("CHARGE");

		LeafiaGls.translate(0.0F, -1.0F, -6.0F);
		LeafiaGls.rotate((float) equip[0], 1.0F, 0.0F, 0.0F);
		LeafiaGls.translate(0.0F, 1.0F, 6.0F);

		LeafiaGls.translate(0.0F, 0.0F, (float) recoil[2]);

		LeafiaGls.shadeModel(GL11.GL_SMOOTH);

		LeafiaGls.translate(0.0F, 0.5F, -1.5F);
		model.renderPart("Gun");
		LeafiaGls.pushMatrix();
		NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
		double ang = tag.getDouble("leafia_prev_rot") + (tag.getDouble("leafia_rot") - tag.getDouble("leafia_prev_rot")) * interp;
		LeafiaGls.rotate((float) ang, 0.0F, 0.0F, 1.0F);
		model.renderPart("Fan");
		LeafiaGls.popMatrix();

		if (hasScope(stack)) {
			Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lilmac_scope_tex);
			LeafiaGls.pushMatrix();
			LeafiaGls.translate(0.0F, -0.85F, -1.25F);
			LeafiaGls.rotate(90.0F, 0.0F, 1.0F, 0.0F);
			LeafiaGls.scale(0.75D);
			ResourceManager.lilmac.renderPart("Scope");
			LeafiaGls.popMatrix();
		}

		Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lasrifle_tex);
		model.renderPart("Grip");
		LeafiaGls.translate(0.0F, 0.0F, (float) charge[2]);
		model.renderPart("BarrelBase");
		LeafiaGls.translate(0.0F, 0.0F, (float) -charge[2]);
		if (!hasRefractor(stack)) {
			model.renderPart("Barrel");
		}

		LeafiaGls.translate(0.0F, -0.5F, 1.5F);
		Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lasrifle_mods_tex);
		if (hasRefractor(stack)) {
			ResourceManager.lasrifle_mods.renderPart("BarrelShotgun");
		}

		long shot = gun.lastShot[0] + 550L;
		if (System.currentTimeMillis() >= shot) {
			LeafiaGls.pushMatrix();
			LeafiaGls.translate(0.0F, 1.5F, 12.0F);
			LeafiaGls.rotate(90.0F, 0.0F, 1.0F, 0.0F);
			renderLaserFlash(gun.lastShot[0], 150, 1.5D, 0xff0000);
			LeafiaGls.translate(0.0F, 0.0F, -0.25F);
			renderLaserFlash(gun.lastShot[0], 150, 0.75D, 0xff8000);
			LeafiaGls.popMatrix();
		}

		LeafiaGls.shadeModel(GL11.GL_FLAT);
	}

	@Override
	public void setupThirdPerson(ItemStack stack) {
		super.setupThirdPerson(stack);
		double scale = 1.25D;
		LeafiaGls.scale(scale, scale, scale);
		LeafiaGls.translate(0.0F, 0.0F, 4.0F);
	}

	@Override
	public void setupInv(ItemStack stack) {
		super.setupInv(stack);
		double scale = 1.03125D;
		LeafiaGls.scale(scale, scale, scale);
		LeafiaGls.rotate(25.0F, 1.0F, 0.0F, 0.0F);
		LeafiaGls.rotate(45.0F, 0.0F, 1.0F, 0.0F);
		LeafiaGls.translate(0.75F, 0.0F, 0.0F);
	}

	@Override
	public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
		HFRWavefrontObject model = getModel();
		LeafiaGls.enableLighting();

		LeafiaGls.translate(0.0F, 0.5F, -1.5F);
		LeafiaGls.shadeModel(GL11.GL_SMOOTH);
		Minecraft.getMinecraft().renderEngine.bindTexture(tex);
		model.renderPart("Gun");
		LeafiaGls.pushMatrix();
		NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
		double ang = tag.getDouble("leafia_prev_rot") + (tag.getDouble("leafia_rot") - tag.getDouble("leafia_prev_rot")) * interp;
		LeafiaGls.rotate((float) ang, 0.0F, 0.0F, 1.0F);
		model.renderPart("Fan");
		LeafiaGls.popMatrix();

		if (hasScope(stack)) {
			Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lilmac_scope_tex);
			LeafiaGls.pushMatrix();
			LeafiaGls.translate(0.0F, -0.85F, -1.25F);
			LeafiaGls.rotate(90.0F, 0.0F, 1.0F, 0.0F);
			LeafiaGls.scale(0.75D);
			ResourceManager.lilmac.renderPart("Scope");
			LeafiaGls.popMatrix();
		}

		Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lasrifle_tex);
		model.renderPart("Grip");
		model.renderPart("BarrelBase");
		if (!hasRefractor(stack)) {
			model.renderPart("Barrel");
		}

		LeafiaGls.translate(0.0F, -0.5F, 1.5F);
		Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.lasrifle_mods_tex);
		if (hasRefractor(stack)) {
			ResourceManager.lasrifle_mods.renderPart("BarrelShotgun");
		}
		LeafiaGls.shadeModel(GL11.GL_FLAT);
	}

	public boolean hasScope(ItemStack stack) {
		return XWeaponModManager.hasUpgrade(stack, 0, XWeaponModManager.ID_SCOPE);
	}

	public boolean hasRefractor(ItemStack stack) {
		return XWeaponModManager.hasUpgrade(stack, 0, XWeaponModManager.ID_LAS_SHOTGUN);
	}
}
