package com.ntmcursed.contents.building.doors;

import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe.IType;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.render.tileentity.door.IRenderDoors;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import com.ntmcursed.CursedAddon;
import com.ntmcursed.contents.building.doors.renderers.CrimsonDoorLargeRender;
import com.ntmcursed.contents.building.doors.renderers.CrimsonDoorSmallRender;
import com.ntmcursed.contents.building.doors.renderers.ReactorDoorRender;
import com.ntmcursed.net.CursedSoundNames;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;

public abstract class AddonDoorDecl extends DoorDecl {

	public static class AddonDefaultSkins {
		private static final String BASE = "textures/models/decoration/doors/reactordoor/";
		public static final ResourceLocation reactordoor_normal = new ResourceLocation(CursedAddon.MODID, BASE + "reactordoor.png");
		public static final ResourceLocation reactordoor_plain = new ResourceLocation(CursedAddon.MODID, BASE + "reactordoor_trefoilless.png");
		public static final ResourceLocation reactordoor_yellow = new ResourceLocation(CursedAddon.MODID, BASE + "reactordoor_yellow.png");
		public static final ResourceLocation reactordoor_gray = new ResourceLocation(CursedAddon.MODID, BASE + "reactordoor_gray.png");
		public static final ResourceLocation reactordoor_gray_plain = new ResourceLocation(CursedAddon.MODID, BASE + "reactordoor_gray_trefoilless.png");
		public static final ResourceLocation reactordoor_dark_gray = new ResourceLocation(CursedAddon.MODID, BASE + "reactordoor_but_grayer.png");
		public static final ResourceLocation reactordoor_green_plain = new ResourceLocation(CursedAddon.MODID, BASE + "reactordoor_geen_trefoilless.png");

		private static final ResourceLocation[] REACTOR_SKINS = new ResourceLocation[] {
				reactordoor_normal,
				reactordoor_plain,
				reactordoor_yellow,
				reactordoor_gray,
				reactordoor_gray_plain,
				reactordoor_dark_gray,
				reactordoor_green_plain
		};
	}

	public String shakeIntensityOpen() {
		return null;
	}

	public String shakeIntensityClose() {
		return null;
	}

	public String shakeRange() {
		return "12";
	}

	public static final DoorDecl REACTOR_DOOR = new DoorDecl() {
		public static final int HANDLE_LOCK_DURATION = 3;
		public static final double HANDLE_LOCK_AMOUNT = 0.25D;

		@Override
		@SideOnly(Side.CLIENT)
		public IRenderDoors getSEDNARenderer() {
			return ReactorDoorRender.INSTANCE;
		}

		@Override
		public ResourceLocation[] getSEDNASkins() {
			return AddonDefaultSkins.REACTOR_SKINS;
		}

		@Override
		public int getSkinCount() {
			return AddonDefaultSkins.REACTOR_SKINS.length;
		}

		@Override
		public boolean hasSkins() {
			return true;
		}

		@Override
		public BusAnimation getBusAnimation(byte state, byte skinIndex) {
			if (state == TileEntityDoorGeneric.STATE_OPENING) {
				return new BusAnimation()
						.addBus("HANDLE", new BusAnimationSequence()
								.setPos(0, 0, 0)
								.addPos(0, HANDLE_LOCK_AMOUNT, 0, HANDLE_LOCK_DURATION * 50, IType.SIN_FULL)
								.addPos(0, 1 - HANDLE_LOCK_AMOUNT, 0, (20 - HANDLE_LOCK_DURATION * 2) * 50)
								.addPos(0, 1, 0, HANDLE_LOCK_DURATION * 50, IType.SIN_FULL))
						.addBus("DOOR", new BusAnimationSequence()
								.setPos(0, 0, 0)
								.addPos(0, 0, 0, 43 * 50)
								.addPos(0, 1, 0, 44 * 50, IType.SIN_FULL));
			}
			if (state == TileEntityDoorGeneric.STATE_CLOSING) {
				return new BusAnimation()
						.addBus("DOOR", new BusAnimationSequence()
								.setPos(0, 1, 0)
								.addPos(0, 0, 0, 44 * 50, IType.SIN_UP))
						.addBus("HANDLE", new BusAnimationSequence()
								.setPos(0, 1, 0)
								.addPos(0, 1, 0, (23 + 43) * 50)
								.addPos(0, 1 - HANDLE_LOCK_AMOUNT, 0, HANDLE_LOCK_DURATION * 50, IType.SIN_FULL)
								.addPos(0, HANDLE_LOCK_AMOUNT, 0, (20 - HANDLE_LOCK_DURATION * 2) * 50)
								.addPos(0, 0, 0, HANDLE_LOCK_DURATION * 50, IType.SIN_FULL));
			}
			return null;
		}

		@Override
		public int timeToOpen() {
			return 86 + 23;
		}

		@Override
		public int[][] getDoorOpenRanges() {
			return new int[][] { { 0, 0, 1, -2, 2, 0 } };
		}

		@Override
		public int[] getDimensions() {
			return new int[] { 2, 0, 1, 0, 1, 1 };
		}
	};

	public static final AddonDoorDecl CRIMSON_DOOR_SMALL = new AddonDoorDecl() {
		@Override
		public String shakeIntensityClose() {
			return "0.2";
		}

		@Override
		public String shakeRange() {
			return "20";
		}

		@Override
		public String getOpenSoundLoop() {
			return CursedSoundNames.CRIM_DOOR_OPEN_START;
		}

		@Override
		public String getOpenSoundEnd() {
			return CursedSoundNames.CRIM_DOOR_OPEN_END;
		}

		@Override
		public String getCloseSoundLoop() {
			return CursedSoundNames.CRIM_DOOR_CLOSE_START;
		}

		@Override
		public String getCloseSoundEnd() {
			return CursedSoundNames.CRIM_DOOR_CLOSE_END;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public IRenderDoors getSEDNARenderer() {
			return CrimsonDoorSmallRender.INSTANCE;
		}

		@Override
		public BusAnimation getBusAnimation(byte state, byte skinIndex) {
			if (state == TileEntityDoorGeneric.STATE_OPENING) {
				return new BusAnimation().addBus("DOOR", new BusAnimationSequence()
						.setPos(0, 0, 0)
						.addPos(0, 1, 0, 50 * 40, IType.SIN_FULL));
			}
			if (state == TileEntityDoorGeneric.STATE_CLOSING) {
				return new BusAnimation().addBus("DOOR", new BusAnimationSequence()
						.setPos(0, 1, 0)
						.addPos(0, 0, 0, 50 * 40, IType.SIN_UP));
			}
			return null;
		}

		@Override
		public int timeToOpen() {
			return 40;
		}

		@Override
		public int[][] getDoorOpenRanges() {
			return new int[][] { { 0, 0, 0, -2, 3, 2 }, { 0, 0, 0, 2, 3, 2 } };
		}

		@Override
		public int[] getDimensions() {
			return new int[] { 2, 0, 0, 0, 1, 1 };
		}

		@Override
		public AxisAlignedBB getBlockBound(int relX, int relY, int relZ, boolean open, boolean isOuter) {
			if (!open) {
				return super.getBlockBound(relX, relY, relZ, open, isOuter);
			}
			if (relZ == 1) {
				return AxisAlignedBB.getBoundingBox(1.0D - 0.0625D * 9.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
			}
			if (relZ == -1) {
				return AxisAlignedBB.getBoundingBox(0.0D, 0.0D, 0.0D, 0.0625D * 9.0D, 1.0D, 1.0D);
			}
			if (relY == 2) {
				return AxisAlignedBB.getBoundingBox(0.0D, 1.0D - 0.0625D * 5.0D, 0.0D, 1.0D, 1.0D, 1.0D);
			}
			return super.getBlockBound(relX, relY, relZ, open, isOuter);
		}
	};

	public static final AddonDoorDecl CRIMSON_DOOR_LARGE = new AddonDoorDecl() {
		@Override
		public String shakeIntensityClose() {
			return "0.4";
		}

		@Override
		public String shakeRange() {
			return "30";
		}

		@Override
		public String getOpenSoundLoop() {
			return CursedSoundNames.CRIM_DOOR_OPEN_START;
		}

		@Override
		public String getOpenSoundEnd() {
			return CursedSoundNames.CRIM_DOOR_OPEN_END;
		}

		@Override
		public String getCloseSoundLoop() {
			return CursedSoundNames.CRIM_DOOR_CLOSE_START;
		}

		@Override
		public String getCloseSoundEnd() {
			return CursedSoundNames.CRIM_DOOR_CLOSE_END;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public IRenderDoors getSEDNARenderer() {
			return CrimsonDoorLargeRender.INSTANCE;
		}

		@Override
		public BusAnimation getBusAnimation(byte state, byte skinIndex) {
			if (state == TileEntityDoorGeneric.STATE_OPENING) {
				return new BusAnimation().addBus("DOOR", new BusAnimationSequence()
						.setPos(0, 0, 0)
						.addPos(0, 1, 0, 50 * 54, IType.SIN_FULL));
			}
			if (state == TileEntityDoorGeneric.STATE_CLOSING) {
				return new BusAnimation().addBus("DOOR", new BusAnimationSequence()
						.setPos(0, 1, 0)
						.addPos(0, 0, 0, 50 * 54, IType.SIN_UP));
			}
			return null;
		}

		@Override
		public int timeToOpen() {
			return 54;
		}

		@Override
		public int[][] getDoorOpenRanges() {
			return new int[][] { { 0, 0, 0, -4, 3, 2 }, { 0, 0, 0, 4, 3, 2 } };
		}

		@Override
		public int[] getDimensions() {
			return new int[] { 2, 0, 0, 0, 3, 3 };
		}

		@Override
		public AxisAlignedBB getBlockBound(int relX, int relY, int relZ, boolean open, boolean isOuter) {
			if (!open) {
				return super.getBlockBound(relX, relY, relZ, open, isOuter);
			}
			if (relZ == 3) {
				return AxisAlignedBB.getBoundingBox(1.0D - 0.0625D * 9.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
			}
			if (relZ == -3) {
				return AxisAlignedBB.getBoundingBox(0.0D, 0.0D, 0.0D, 0.0625D * 9.0D, 1.0D, 1.0D);
			}
			if (relY == 2) {
				return AxisAlignedBB.getBoundingBox(0.0D, 1.0D - 0.0625D * 5.0D, 0.0D, 1.0D, 1.0D, 1.0D);
			}
			return super.getBlockBound(relX, relY, relZ, open, isOuter);
		}
	};
}
