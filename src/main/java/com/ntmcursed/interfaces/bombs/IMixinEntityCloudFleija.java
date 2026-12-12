package com.ntmcursed.interfaces.bombs;

import com.ntmcursed.contents.effects.folkvangr.EntityNukeFolkvangr;

public interface IMixinEntityCloudFleija {
	boolean getIsAntischrab();

	IMixinEntityCloudFleija setAntischrab();

	float getScale();

	void setScale(float value);

	EntityNukeFolkvangr getBound();

	void setBound(EntityNukeFolkvangr value);

	float getTickrate();

	boolean isFinished();

	int getMaxSize();
}
