package com.ntmcursed.controlpanel.instruments.types.starbound;

import com.hbm.render.loader.HFRWavefrontObjectVBO;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.controlpanel.*;
import com.ntmcursed.controlpanel.controls.ControlType;
import com.ntmcursed.controlpanel.instruments.AddonInstrumentModels;
import com.ntmcursed.controlpanel.nodes.NodeGetVar;
import com.ntmcursed.controlpanel.nodes.NodeMath;
import com.ntmcursed.controlpanel.nodes.NodeMath.Operation;
import com.ntmcursed.controlpanel.nodes.NodeSetVar;
import com.ntmcursed.controlpanel.types.DataValueFloat;
import com.ntmcursed.dev.custompacket.LeafiaCustomPacket;
import com.ntmcursed.dev.optimization.bitbyte.LeafiaBuf;
import com.ntmcursed.net.CursedSoundNames;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class LargeSwitch extends Control {

	private static final ResourceLocation PALETTE = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/largeswitch_palette.png");
	private static final ResourceLocation GUI_RL = new ResourceLocation(CursedAddon.MODID, "textures/models/control_panel/instruments/starboundswitchlol.png");

	float curLevel = 50;
	static final float increment = 200F / 7F;

	public LargeSwitch(String name, String registryName, ControlPanel panel) {
		super(name, registryName, panel);
		vars.put("position", new DataValueFloat(0));
	}

	@Override
	public ControlType getControlType() {
		return ControlType.SWITCH;
	}

	@Override
	public float[] getSize() {
		return new float[] { 6F, 6F, 0.5F };
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IModelCustom getModel() {
		return AddonInstrumentModels.large_switch;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render() {
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		TextureManager texmg = Minecraft.getMinecraft().getTextureManager();
		HFRWavefrontObjectVBO mdl = (HFRWavefrontObjectVBO) getModel();
		texmg.bindTexture(PALETTE);
		GL11.glPushMatrix();
		GL11.glTranslatef(posX, 0F, posY);
		GL11.glScalef(3F, 3F, 3F);
		mdl.renderAllExcept("Switch");
		GL11.glTranslatef(0F, 0.125F, 0F);
		GL11.glRotatef(-65F * (1F - curLevel / 50F), 1F, 0F, 0F);
		GL11.glTranslatef(0F, -0.125F, 0F);
		mdl.renderPart("Switch");
		GL11.glPopMatrix();
		GL11.glShadeModel(GL11.GL_FLAT);
	}

	@Override
	public void receiveEvent(ControlEvent evt) {
		if (panel != null && panel.parent != null) {
			World world = panel.parent.getControlWorld();
			if (world != null && !world.isRemote) {
				if ("ctrl_press".equals(evt.name)) {
					BlockPos pos = panel.parent.getControlPos();
					world.playSoundEffect(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, CursedSoundNames.SB_WALL_SWITCH, 0.5F, 1.0F);
				} else if ("tick".equals(evt.name)) {
					vars.put("position", new DataValueFloat(Math.max(Math.min(vars.get("position").getNumber(), 100), 0)));
					float tgtLevel = vars.get("position").getNumber();
					float delta = tgtLevel - curLevel;
					float difference = Math.abs(delta);
					if (difference > 0) {
						if (difference <= increment) {
							curLevel = tgtLevel;
						} else {
							curLevel += Math.signum(delta) * increment;
						}
					}
					BlockPos pos = panel.parent.getControlPos();
					CCPLargeSwitchSyncPacket packet = new CCPLargeSwitchSyncPacket(pos, panel.controls.indexOf(this), curLevel);
					LeafiaCustomPacket.__start(packet).__sendToAllAround(world.provider.dimensionId, pos, 256);
				}
			}
		}
		super.receiveEvent(evt);
	}

	public static class CCPLargeSwitchSyncPacket extends CCPSyncPacketBase {
		float level = 0;

		public CCPLargeSwitchSyncPacket() {
		}

		public CCPLargeSwitchSyncPacket(BlockPos pos, int idx, float level) {
			super(pos, idx);
			this.level = level;
		}

		@Override
		public void encode(LeafiaBuf buf) {
			super.encode(buf);
			buf.writeFloat(level);
		}

		@Override
		@Nullable
		public Consumer<MessageContext> decode(LeafiaBuf buf) {
			readHeader(buf);
			final float level = buf.readFloat();
			return new Consumer<MessageContext>() {
				@Override
				public void accept(MessageContext ctx) {
					Control instrument = resolveControl();
					if (instrument instanceof LargeSwitch) {
						((LargeSwitch) instrument).curLevel = level;
					}
				}
			};
		}
	}

	@Override
	public List<String> getOutEvents() {
		return Collections.singletonList("ctrl_press");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public ResourceLocation getGuiTexture() {
		return GUI_RL;
	}

	@Override
	public Control newControl(ControlPanel controlPanel) {
		return new LargeSwitch(name, registryName, controlPanel);
	}

	@Override
	public void populateDefaultNodes(List<ControlEvent> list) {
		NodeSystem ctrl_press = new NodeSystem(this);
		{
			NodeGetVar node0 = new NodeGetVar(170, 100, this).setData("position", false);
			ctrl_press.addNode(node0);

			NodeMath node1 = new NodeMath(230, 120).setData(Operation.SUB);
			node1.inputs.get(0).setDefault(new DataValueFloat(100));
			node1.inputs.get(1).setData(node0, 0, true);
			ctrl_press.addNode(node1);

			NodeSetVar node2 = new NodeSetVar(290, 130, this).setData("position", false);
			node2.inputs.get(0).setData(node1, 0, true);
			ctrl_press.addNode(node2);
		}
		receiveNodeMap.put("ctrl_press", ctrl_press);
	}
}
