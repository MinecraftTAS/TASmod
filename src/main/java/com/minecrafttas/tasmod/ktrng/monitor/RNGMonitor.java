package com.minecrafttas.tasmod.ktrng.monitor;

import com.minecrafttas.tasmod.ktrng.RandomBase.RNGSide;

public interface RNGMonitor {
	public void onRNGCall(RNGSide side, String eventType, long seed, String value, String rngClass);
}
