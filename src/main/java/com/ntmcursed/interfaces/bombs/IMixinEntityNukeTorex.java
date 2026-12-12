package com.ntmcursed.interfaces.bombs;

import net.minecraft.entity.Entity;

public interface IMixinEntityNukeTorex {
	double getInitPosX();

	void setInitPosX(double value);

	double getInitPosY();

	void setInitPosY(double value);

	double getInitPosZ();

	void setInitPosZ(double value);

	boolean getValid();

	void setValid(boolean value);

	Entity getBoundEntity();

	void setBoundEntity(Entity entity);

	boolean getCalculationFinished();

	void setCalculationFinished(boolean value);
}
