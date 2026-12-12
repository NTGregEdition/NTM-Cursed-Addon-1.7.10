package com.ntmcursed.contents.cannery.actors;

import com.hbm.wiaj.JarScene;
import com.hbm.wiaj.JarScript;
import com.hbm.wiaj.WorldInAJar;
import com.hbm.wiaj.actors.ISpecialActor;
import com.ntmcursed.transformer.LeafiaGls;
import com.ntmcursed.transformer.LeafiaGls.DestFactor;
import com.ntmcursed.transformer.LeafiaGls.SourceFactor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;

@SideOnly(Side.CLIENT)
public abstract class ActorVisBase implements ISpecialActor {
	protected final JarScript script;
	protected final int x;
	protected final int y;
	protected final int z;
	protected final int color;

	public ActorVisBase(JarScript script, int x, int y, int z, int color) {
		this.script = script;
		this.x = x;
		this.y = y;
		this.z = z;
		this.color = color;
	}

	@Override
	public void drawForegroundComponent(int w, int h, int ticks, float interp) {
	}

	@Override
	public void drawBackgroundComponent(WorldInAJar world, int ticks, float interp) {
		LeafiaGls.pushMatrix();
		LeafiaGls._push();
		LeafiaGls.resetEffects();
		LeafiaGls.enableDepth();
		LeafiaGls.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		LeafiaGls.translate(x, y, z);
		renderContents();
		LeafiaGls._pop();
		LeafiaGls.popMatrix();
	}

	public abstract void renderContents();

	@Override
	public void updateActor(JarScene scene) {
	}

	@Override
	public void setActorData(NBTTagCompound data) {
	}

	@Override
	public void setDataPoint(String s, Object o) {
	}
}
