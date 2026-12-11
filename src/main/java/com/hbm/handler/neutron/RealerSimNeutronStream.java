package com.hbm.handler.neutron;

import com.hbm.handler.neutron.NeutronNodeWorld.StreamWorld;
import com.hbm.handler.neutron.RBMKNeutronHandler.RBMKNeutronNode;
import com.hbm.handler.neutron.RBMKNeutronHandler.RBMKNeutronStream;
import com.hbm.handler.neutron.RBMKNeutronHandler.RBMKType;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.interfaces.Spaghetti;
import com.hbm.tileentity.machine.rbmk.IRBMKFluxReceiver;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKAbsorber;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBase;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControl;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKOutgasser;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.dev.LeafiaDebug;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class RealerSimNeutronStream extends RBMKNeutronStream {

	private int i;
	private int j;
	private final List<BlockPos> blockedPositions = new ArrayList<BlockPos>();
	private BlockPos basePos;
	public static int absorptionRadius = 1;

	public RealerSimNeutronStream(NeutronNode origin, Vec3 vector) {
		super(origin, vector);
	}

	public RealerSimNeutronStream(NeutronNode origin, Vec3 vector, double flux, double ratio) {
		super(origin, vector, flux, ratio);
	}

	private static TileEntity blockPosToTE(World worldObj, BlockPos pos) {
		return Compat.getTileStandard(worldObj, pos.getX(), pos.getY(), pos.getZ());
	}

	public Vec3 lookAt(double x0, double z0, double x1, double z1) {
		Vec3 vec = Vec3.createVectorHelper(x1 - x0, 0.0D, z1 - z0);
		if (vec.lengthVector() > 0.0D) {
			vec = vec.normalize();
		}
		return vec;
	}

	@Override
	public Iterator<BlockPos> getBlocks(final int range) {
		i = 1;
		j = 0;
		blockedPositions.clear();
		basePos = new BlockPos(origin.tile);

		return new Iterator<BlockPos>() {
			@Override
			public boolean hasNext() {
				return i <= range * 2;
			}

			@Override
			public BlockPos next() {
				double xd0 = vector.xCoord * j;
				double zd0 = vector.zCoord * j;
				int x0 = (int) Math.floor(0.5D + xd0);
				int z0 = (int) Math.floor(0.5D + zd0);
				j++;
				int x1 = (int) Math.floor(0.5D + vector.xCoord * j);
				int z1 = (int) Math.floor(0.5D + vector.zCoord * j);
				i++;

				BlockPos p1 = new BlockPos(basePos.getX() + x1, basePos.getY(), basePos.getZ() + z1);
				for (int xo = -absorptionRadius; xo <= absorptionRadius; xo++) {
					for (int zo = -absorptionRadius; zo <= absorptionRadius; zo++) {
						BlockPos pa = p1.add(xo, 0, zo);
						if (!blockedPositions.contains(pa)) {
							blockedPositions.add(pa);
							TileEntity te = blockPosToTE(origin.tile.getWorldObj(), pa);
							if (te instanceof TileEntityRBMKAbsorber || te instanceof TileEntityRBMKControl) {
								vector = lookAt(
									basePos.getX() + 0.5D + xd0,
									basePos.getZ() + 0.5D + zd0,
									pa.getX() + 0.5D,
									pa.getZ() + 0.5D
								);
								basePos = new BlockPos(basePos.getX() + x0, basePos.getY(), basePos.getZ() + z0);
								j = 1;
								x1 = (int) Math.floor(0.5D + vector.xCoord * j);
								z1 = (int) Math.floor(0.5D + vector.zCoord * j);
								p1 = new BlockPos(basePos.getX() + x1, basePos.getY(), basePos.getZ() + z1);
								return p1;
							}
						}
					}
				}
				return p1;
			}
		};
	}

	@Override
	@Spaghetti("What the fuck bob")
	public void runStreamInteraction(World worldObj, StreamWorld streamWorld) {
		if (fluxQuantity == 0D) {
			return;
		}

		BlockPos pos = new BlockPos(origin.tile);
		TileEntityRBMKBase originTE;

		NeutronNode node = streamWorld.getNode(pos);
		if (node != null) {
			originTE = (TileEntityRBMKBase) node.tile;
		} else {
			TileEntity te = blockPosToTE(worldObj, pos);
			if (!(te instanceof TileEntityRBMKBase)) {
				return;
			}
			originTE = (TileEntityRBMKBase) te;
			streamWorld.addNode(new RBMKNeutronNode(originTE, originTE.getRBMKType(), originTE.hasLid()));
		}

		int moderatedCount = 0;
		Iterator<BlockPos> iterator = getBlocks(RBMKNeutronHandler.fluxRange);

		while (iterator.hasNext()) {
			BlockPos targetPos = iterator.next();

			if (fluxQuantity == 0D) {
				return;
			}

			NeutronNode targetNode = streamWorld.getNode(targetPos);
			if (targetNode == null) {
				TileEntity te = blockPosToTE(worldObj, targetPos);
				if (te instanceof TileEntityRBMKBase) {
					targetNode = RBMKNeutronHandler.makeNode(streamWorld, (TileEntityRBMKBase) te);
					streamWorld.addNode(targetNode);
				} else {
					int hits = getHits(targetPos);
					if (hits == RBMKNeutronHandler.columnHeight) {
						return;
					} else if (hits > 0) {
						LeafiaDebug.debugPos(worldObj, pos, 0.05F, 0xFF0000, "RAD LEAK");
						irradiateFromFlux(pos, hits);
						fluxQuantity *= 1.0D - ((double) hits / RBMKNeutronHandler.columnHeight);
						continue;
					} else {
						LeafiaDebug.debugPos(worldObj, pos, 0.05F, 0xFF0000, "RAD LEAK");
						irradiateFromFlux(pos, 0);
						continue;
					}
				}
			}

			RBMKType type = (RBMKType) targetNode.data.get("type");
			if (type == RBMKType.OTHER || type == null) {
				continue;
			}

			TileEntityRBMKBase nodeTE = (TileEntityRBMKBase) targetNode.tile;

			if (!((Boolean) targetNode.data.get("hasLid")).booleanValue()) {
				ChunkRadiationManager.proxy.incrementRad(
					worldObj,
					targetPos.getX(),
					targetPos.getY(),
					targetPos.getZ(),
					(float) (this.fluxQuantity * 0.05F)
				);
			}

			if (type == RBMKType.MODERATOR || nodeTE.isModerated()) {
				if (worldObj.rand.nextInt(4) == 0) {
					moderatedCount++;
					moderateStream();
				}
			}

			if (nodeTE instanceof IRBMKFluxReceiver) {
				if (moderatedCount > 0 || this.fluxRatio == 0) {
					IRBMKFluxReceiver column = (IRBMKFluxReceiver) nodeTE;

					if (type == RBMKType.ROD) {
						TileEntityRBMKRod rod = (TileEntityRBMKRod) column;
						if (rod.hasRod) {
							rod.receiveFlux(this);
							return;
						}
					} else if (type == RBMKType.OUTGASSER) {
						TileEntityRBMKOutgasser outgasser = (TileEntityRBMKOutgasser) column;
						if (outgasser.canProcess()) {
							column.receiveFlux(this);
							return;
						}
					}
				}
			} else if (type == RBMKType.CONTROL_ROD) {
				TileEntityRBMKControl rod = (TileEntityRBMKControl) nodeTE;
				if (rod.level > 0.0D) {
					this.fluxQuantity *= rod.getMult();
					continue;
				}
				return;
			} else if (type == RBMKType.REFLECTOR) {
				if (((TileEntityRBMKBase) this.origin.tile).isModerated()) {
					moderatedCount++;
				}
				if (this.fluxRatio > 0 && moderatedCount > 0) {
					for (int k = 0; k < moderatedCount; k++) {
						moderateStream();
					}
				}
				if (moderatedCount > 0 || this.fluxRatio == 0) {
					if (RBMKNeutronHandler.reflectorEfficiency != 1.0D) {
						this.fluxQuantity *= RBMKNeutronHandler.reflectorEfficiency;
						continue;
					}
					((TileEntityRBMKRod) originTE).receiveFlux(this);
				}
				return;
			} else if (type == RBMKType.ABSORBER) {
				((TileEntityRBMKAbsorber) nodeTE).heat += RBMKDials.getAbsorberHeatConversion(worldObj) * this.fluxQuantity;
				if (RBMKNeutronHandler.absorberEfficiency == 1.0D) {
					return;
				}
				this.fluxQuantity *= RBMKNeutronHandler.absorberEfficiency;
			}
		}

		NeutronNode[] nodes = getNodes(streamWorld, true);
		NeutronNode lastNode = nodes[nodes.length - 1];

		if (lastNode == null) {
			return;
		}

		RBMKType lastNodeType = (RBMKType) lastNode.data.get("type");

		if (lastNodeType == RBMKType.CONTROL_ROD) {
			TileEntityRBMKControl rod = (TileEntityRBMKControl) lastNode.tile;
			if (rod.getMult() > 0.0D) {
				this.fluxQuantity *= rod.getMult();
				BlockPos posAfter = new BlockPos(lastNode.tile).add(this.vector.xCoord, 0.0D, this.vector.zCoord);

				if (NeutronNodeWorld.getNode(worldObj, pos) == null) {
					TileEntity te = blockPosToTE(worldObj, posAfter);
					if (te instanceof TileEntityRBMKBase) {
						RBMKNeutronNode nodeAfter = RBMKNeutronHandler.makeNode(
							NeutronNodeWorld.getOrAddWorld(worldObj),
							(TileEntityRBMKBase) te
						);
						NeutronNodeWorld.getOrAddWorld(worldObj).addNode(nodeAfter);
					} else {
						LeafiaDebug.debugPos(worldObj, posAfter, 0.05F, 0xFF0000, "RAD LEAK");
						irradiateFromFlux(posAfter);
					}
				}
			}
		}
	}
}
