package com.minecrafttas.tasmod.ktrng.lists;

import java.util.UUID;

import com.minecrafttas.tasmod.util.SortedList;

import net.minecraft.entity.Entity;

public class SortedEntityList extends SortedList<Entity> {

	public SortedEntityList() {
		super((entity, entity2) -> {
			if (entity == null || entity2 == null)
				return 0;

			UUID uuid = entity.getUniqueID();
			UUID uuid2 = entity.getUniqueID();

			if (uuid == null || uuid2 == null)
				return 0;
			return uuid.compareTo(uuid2);
		});
	}

}
