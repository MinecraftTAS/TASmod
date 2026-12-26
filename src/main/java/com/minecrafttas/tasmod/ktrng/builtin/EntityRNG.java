package com.minecrafttas.tasmod.ktrng.builtin;

import com.minecrafttas.tasmod.ktrng.RandomBase;
import com.minecrafttas.tasmod.ktrng.monitor.RNGMonitor;

import net.minecraft.entity.Entity;

/**
 * Custom RNG making {@link Entity#rand} deterministic
 * 
 * @author Scribble
 */
public class EntityRNG extends RandomBase {

	private Entity entity;

	public EntityRNG(Entity entity) {
		super();
		this.entity = entity;
	}

	public EntityRNG(long seed, Entity entity) {
		super(seed);
		this.entity = entity;
	}

	public void monitor(String eventType, long seed, String value) {
		String rngType = String.format("%s(%s)", entity.getClass().getSimpleName(), entity.getUniqueID());
		for (RNGMonitor rngMonitor : rngMonitors) {
			rngMonitor.onRNGCall(side, eventType, seed, value, rngType);
		}
	}

	@Override
	public String getExtensionName() {
		return "EntityRNG";
	}
}
