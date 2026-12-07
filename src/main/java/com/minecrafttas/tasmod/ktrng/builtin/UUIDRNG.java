package com.minecrafttas.tasmod.ktrng.builtin;

import com.minecrafttas.tasmod.TASmod;
import com.minecrafttas.tasmod.ktrng.RandomBase;

import net.minecraft.entity.Entity;

/**
 * Custom RNG making {@link Entity#entityUniqueID} deterministic
 * 
 * @author Scribble
 */
public class UUIDRNG extends RandomBase {

	public UUIDRNG() {
		super(TASmod.globalRandomness.getCurrentSeed());
	}

	@Override
	public void fireRNGEvent(String eventType, long seed, String value, int stackTraceOffset) {
//		super.fireRNGEvent(eventType, seed, value, stackTraceOffset);
	}

	@Override
	public String getExtensionName() {
		return "UUIDRNG";
	}

}
