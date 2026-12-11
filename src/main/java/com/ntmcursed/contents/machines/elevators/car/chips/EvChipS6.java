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

public class EvChipS6 extends EvChipBase {
	private int bellTimer = 0;
	private int doorOpenTimer = 0;
	private final int doorOpenTime = 10;
	private float doorLevelIn = 0;
	private float doorLevelOut = 0;
	private int pingpongTimer = 0;
	private int cooldown = 0;
	private boolean closing = false;
	private int closeTimer = 0;
	private final int closeTime = 60;
	private int moveCooldown = 0;

	public EvChipS6(ElevatorEntity entity) {
		super(entity);
		if (entity.doorOpen) {
			doorLevelIn = 1;
			doorLevelOut = 1;
		}
	}

	@Override
	public String getType() {
		return "s6";
	}

	@Override
	public void onButtonServer(String id, @Nullable EntityPlayer player) {
		if (id.startsWith("floor") && !entity.enabledButtons.contains(id)) {
			int floor = Integer.parseInt(id.substring(5));
			if (entity.parkFloor == floor) return;

			entity.enabledButtons.add(id);
			entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, CursedSoundNames.S6_BEEP, 0.35F, 1.0F);
			entity.targetFloors = entity.getTargetFloorsFromEnabledButtons();
		} else if (id.equals("close")) {
			if (entity.doorOpen && !entity.targetFloors.isEmpty()) {
				closeTimer = closeTime;
				cooldown = 0;
			}
		} else if (id.equals("open") && closing) {
			closing = false;
			closeTimer = 0;
			cooldown = 20;
		} else if (id.equals("bell") && bellTimer <= 0) {
			bellTimer = 65;
			entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, CursedSoundNames.S6_BELL, 5.0F, 1.0F);
		}
	}

	@Override
	public void passiveTick() {
		if (bellTimer > 0) bellTimer--;
	}

	private void openingDoor() {
		if (entity.isEnd(entity.down)) {
			entity.down = !entity.down;
		}
		entity.doorOpen = true;
		if (entity.targetFloors.contains(entity.parkFloor)) {
			entity.targetFloors.remove(entity.parkFloor);
			entity.enabledButtons.remove("floor" + entity.parkFloor);
			ElevatorNetPackets.sendToDimensionOrAll(ElevatorClientPacket.buttonEnable(entity), entity);
		}
		if (doorOpenTimer < doorOpenTime) {
			doorOpenTimer++;
		} else {
			entity.setDataInteger(ElevatorEntity.ARROW, entity.down ? -1 : 1);
			LeafiaEase ease = new LeafiaEase(Ease.EXPO, Direction.O);
			if (doorLevelIn < 1) {
				doorLevelIn = Math.min(1, doorLevelIn + 1 / 20.0F);
				entity.setDataFloat(ElevatorEntity.DOOR_IN, (float) ease.get(doorLevelIn));
			}
			if (doorLevelOut < 1) {
				doorLevelOut = Math.min(1, doorLevelOut + 1 / 20.0F);
				entity.setDataFloat(ElevatorEntity.DOOR_OUT, (float) ease.get(doorLevelOut));
				cooldown = 3 * 20;
			}
			if (pingpongTimer < 6) {
				if (pingpongTimer == 0) {
					entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, CursedSoundNames.ELECTRONIC_PING_SHORT, 0.35F, 1.7F);
				}
				pingpongTimer++;
				if (entity.down && pingpongTimer == 6) {
					entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, CursedSoundNames.ELECTRONIC_PING_SHORT, 0.35F, 1.45F);
				}
			}
		}
	}

	private void closingDoor() {
		LeafiaEase ease = new LeafiaEase(Ease.SINE, Direction.IO);
		if (doorLevelOut > 0) {
			doorLevelOut = Math.max(0, doorLevelOut - 1 / 20.0F);
			entity.setDataFloat(ElevatorEntity.DOOR_OUT, (float) ease.get(doorLevelOut));
		} else if (doorLevelIn > 0) {
			doorLevelIn = Math.max(0, doorLevelIn - 1 / 20.0F);
			entity.setDataFloat(ElevatorEntity.DOOR_IN, (float) ease.get(doorLevelIn));
		} else {
			moveCooldown = 10;
			entity.timeSinceStart = 0;
			entity.braking = false;
			entity.doorOpen = false;
			entity.setDataInteger(ElevatorEntity.ARROW, 0);
			closing = false;
			doorOpenTimer = 0;
			pingpongTimer = 0;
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
		if (cooldown > 0) cooldown--;

		double ratio = getSpeedRatio();
		if (entity.pulley != null) {
			entity.setMotion(0, entity.doorOpen ? 0 : ratio * 0.08, 0);
		}

		// MAIN CONTROL
		if (nextFloor != null && !entity.doorOpen) {
			if (moveCooldown > 0) {
				moveCooldown--;
				if (moveCooldown <= 0 && floor != null) {
					entity.setDataInteger(ElevatorEntity.MUSIC, nextFloor > floor ? entity.getMusic().getX() : entity.getMusic().getY());
				}
			} else {
				entity.timeSinceStart++;
			}
		}
		if (nextFloor != null && entity.doorOpen && !closing && cooldown <= 0) {
			if (closeTimer < closeTime) {
				closeTimer++;
			} else {
				closing = true;
				closeTimer = 0;
			}
		}

		// DOOR CONTROL
		if (floor != null) {
			if (floor.equals(entity.parkFloor) && !closing) {
				entity.setDataInteger(ElevatorEntity.MUSIC, entity.getMusic().getZ());
				if (ratio == 0) {
					openingDoor();
					entity.timeSinceStart = 0;
				}
			}
		}
		if (entity.doorOpen && closing) {
			closingDoor();
		}

		// FLOOR PASS CONTROL
		if (floor != null) {
			if (!floor.equals(entity.getDataInteger(ElevatorEntity.FLOOR))) {
				entity.setDataInteger(ElevatorEntity.FLOOR, floor);
				entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, CursedSoundNames.S6_BEEP, 0.35F, 1.0F);
			}
		}
	}
}
