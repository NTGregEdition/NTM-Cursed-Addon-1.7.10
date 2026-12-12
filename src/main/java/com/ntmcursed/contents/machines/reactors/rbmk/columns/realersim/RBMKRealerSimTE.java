package com.ntmcursed.contents.machines.reactors.rbmk.columns.realersim;

import com.hbm.handler.neutron.NeutronNodeWorld;
import com.hbm.handler.neutron.NeutronNodeWorld.StreamWorld;
import com.hbm.handler.neutron.RBMKNeutronHandler;
import com.hbm.handler.neutron.RBMKNeutronHandler.RBMKNeutronNode;
import com.hbm.handler.neutron.RealerSimNeutronStream;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRodReaSim;
import com.hbm.util.Vec3NT;
import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class RBMKRealerSimTE extends TileEntityRBMKRodReaSim {

	private static final String DIAL_REASIM_COUNT = "dialReasimCount";
	private static final int DEFAULT_REASIM_COUNT = 6;

	private BlockPos realerPos;

	@Override
	public String getName() {
		return "tile.rbmk_rod_realersim.name";
	}

	private static int parseIntOrDefault(String s, int def) {
		try {
			return Integer.parseInt(s);
		} catch (Exception ignored) {
			return def;
		}
	}

	public static int getReaSimCount(World world) {
		String raw = world.getGameRules().getGameRuleStringValue(DIAL_REASIM_COUNT);
		return MathHelper.clamp_int(parseIntOrDefault(raw, DEFAULT_REASIM_COUNT), 1, 24);
	}

	@Override
	public void spreadFlux(double flux, double ratio) {
		if (realerPos == null) {
			realerPos = new BlockPos(this);
		}
		if (flux == 0.0D) {
			NeutronNodeWorld.removeNode(worldObj, realerPos);
			return;
		}
		StreamWorld streamWorld = NeutronNodeWorld.getOrAddWorld(worldObj);
		RBMKNeutronNode node = (RBMKNeutronNode) streamWorld.getNode(realerPos);

		if (node == null) {
			node = RBMKNeutronHandler.makeNode(streamWorld, this);
			streamWorld.addNode(node);
		}

		int count = getReaSimCount(worldObj);

		for (int i = 0; i < count; i++) {
			Vec3NT neutronVector = new Vec3NT(1.0D, 0.0D, 0.0D);
			neutronVector.rotateAroundYRad((float) (Math.PI * 2.0D * worldObj.rand.nextDouble()));
			new RealerSimNeutronStream(RBMKNeutronHandler.makeNode(streamWorld, this), neutronVector, flux * 0.75D, ratio);
		}
	}
}
