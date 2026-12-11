package com.ntmcursed.contents.machines.elevators.car.chips;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets;
import com.ntmcursed.contents.machines.elevators.ElevatorNetPackets.ElevatorClientPacket;
import com.ntmcursed.contents.machines.elevators.car.ElevatorEntity;
import com.ntmcursed.llib.technical.LeafiaEase;
import com.ntmcursed.llib.technical.LeafiaEase.Direction;
import com.ntmcursed.llib.technical.LeafiaEase.Ease;
import com.ntmcursed.net.CursedSoundNames;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;

public class EvChipSkylift extends EvChipBase {
	private int doorOpenTimer = 0;
	private final int doorOpenTime = 20;
	private int closeTimer = 0;
	private final int closeTime = 100;
	private float doorLevel = 0;
	private boolean closing = false;
	private boolean dinged = false;
	private boolean shouldOpen = false;

	public EvChipSkylift(ElevatorEntity entity) {
		super(entity);
		if (entity.doorOpen) doorLevel = 1;
		accelerateTime = 3;
		brakeDistance = 8;
	}

	@Override
	public String getType() {
		return "skylift";
	}

	@Override
	public void onButtonServer(String id, @Nullable EntityPlayer player) {
		if (id.startsWith("floor") && !entity.enabledButtons.contains(id)) {
			int floor = Integer.parseInt(id.substring(5));
			if (entity.parkFloor == floor) {
				shouldOpen = true;
				return;
			}

			entity.enabledButtons.add(id);
			entity.targetFloors = entity.getTargetFloorsFromEnabledButtons();
		} else if (id.equals("close")) {
			if (entity.doorOpen) {
				closeTimer = closeTime;
				shouldOpen = false;
			}
		} else if (id.equals("open") && closing) {
			shouldOpen = true;
			closing = false;
			closeTimer = 0;
		}
	}

	@Override
	public void passiveTick() {
	}

	private void openingDoor() {
		entity.doorOpen = true;
		if (entity.targetFloors.contains(entity.parkFloor)) {
			entity.targetFloors.remove(entity.parkFloor);
			entity.enabledButtons.remove("floor" + entity.parkFloor);
			ElevatorNetPackets.sendToDimensionOrAll(ElevatorClientPacket.buttonEnable(entity), entity);
		}
		if (doorOpenTimer < doorOpenTime) {
			doorOpenTimer++;
		} else {
			LeafiaEase ease = new LeafiaEase(Ease.SINE, Direction.IO);
			if (doorLevel < 1) {
				doorLevel = Math.min(1, doorLevel + 1 / 20.0F);
				float v = (float) ease.get(doorLevel);
				entity.setDataFloat(ElevatorEntity.DOOR_IN, v);
				entity.setDataFloat(ElevatorEntity.DOOR_OUT, v);
			} else {
				shouldOpen = false;
			}
			if (!dinged) {
				entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, CursedSoundNames.SKYLIFT_ARRIVE, 0.35F, 1.0F);
				dinged = true;
			}
		}
	}

	private void closingDoor() {
		LeafiaEase ease = new LeafiaEase(Ease.SINE, Direction.IO);
		if (doorLevel > 0) {
			doorLevel = Math.max(0, doorLevel - 1 / 20.0F);
			float v = (float) ease.get(doorLevel);
			entity.setDataFloat(ElevatorEntity.DOOR_OUT, v);
			entity.setDataFloat(ElevatorEntity.DOOR_IN, v);
		} else {
			entity.timeSinceStart = 0;
			entity.braking = false;
			entity.doorOpen = false;
			closing = false;
			doorOpenTimer = 0;
			dinged = false;
			entity.targetHeight = -1;
		}
	}

	@Override
	public void onUpdate() {
		Integer floor = entity.getFloorAtPos(new BlockPos(entity.posX, entity.posY + 0.5, entity.posZ));
		Integer nextFloor = entity.getNextFloor();
		if (nextFloor == null && entity.isFloorOnReverseDirection()) {
			nextFloor = entity.getNextFloor(!entity.down);
			if (!entity.doorOpen) entity.down = !entity.down;
		}
		if (nextFloor != null && !entity.doorOpen) {
			if (!nextFloor.equals(floor) && entity.targetHeight < -0.5) {
				entity.parkFloor = nextFloor;
			}
		}

		double ratio = getSpeedRatio();
		if (entity.pulley != null) {
			entity.setMotion(0, entity.doorOpen ? 0 : ratio, 0);
		}
		if (!entity.doorOpen && !entity.targetFloors.isEmpty()) {
			if (entity.timeSinceStart == 0) {
				entity.setDataInteger(ElevatorEntity.ARROW, entity.down ? -1 : 1);
				shouldOpen = true;
			}
			entity.timeSinceStart++;
		}
		if (nextFloor != null && floor != null && !shouldOpen) {
			entity.setDataInteger(ElevatorEntity.MUSIC, nextFloor > floor ? entity.getMusic().getX() : entity.getMusic().getY());
		} else if (nextFloor == null) {
			entity.setDataInteger(ElevatorEntity.MUSIC, entity.getMusic().getZ());
		}
		if (entity.doorOpen && !closing) {
			if (closeTimer < closeTime) {
				closeTimer++;
			} else {
				closing = true;
				closeTimer = 0;
			}
		}

		// DOOR CONTROL
		if (floor != null) {
			if (floor.equals(entity.parkFloor) && ratio == 0 && !closing && shouldOpen) {
				openingDoor();
			}
		}
		if (entity.doorOpen && closing) {
			closingDoor();
		}

		// FLOOR PASS CONTROL
		if (floor != null) {
			if (!floor.equals(entity.getDataInteger(ElevatorEntity.FLOOR))) {
				entity.setDataInteger(ElevatorEntity.FLOOR, floor);
				entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, CursedSoundNames.ELECTRONIC_PING_SHORT, 0.35F, 2.0F);
			}
		}
	}
}
